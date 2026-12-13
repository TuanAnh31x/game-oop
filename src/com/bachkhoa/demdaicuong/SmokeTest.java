package com.bachkhoa.demdaicuong;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import java.io.File;

/** Headless tests of level connectivity, puzzles and renderer; run with java -ea. */
public final class SmokeTest {
    private static void check(boolean condition,String why){if(!condition)throw new AssertionError(why);}
    private static boolean reachable(TileMap m,TileMap.Spot goal){
        int step=12,w=m.pixelWidth()/step,h=m.pixelHeight()/step;
        boolean[][] v=new boolean[h][w];int sx=(int)(m.spawnX/step),sy=(int)(m.spawnY/step);
        var queue=new ArrayDeque<int[]>();queue.add(new int[]{sx,sy});v[sy][sx]=true;
        while(!queue.isEmpty()){
            int[] p=queue.removeFirst();double x=(p[0]+.5)*step,y=(p[1]+.5)*step;
            if(Math.hypot(x-goal.x,y-goal.y)<(goal.kind==TileMap.ObjectType.ITEM?35:64)&&m.clearPath(x,y,goal.x,goal.y))return true;
            for(int[] d:new int[][]{{0,1},{0,-1},{1,0},{-1,0}}){int nx=p[0]+d[0],ny=p[1]+d[1];if(nx<0||ny<0||nx>=w||ny>=h||v[ny][nx])continue;if(!m.canStand((nx+.5)*step,(ny+.5)*step))continue;v[ny][nx]=true;queue.add(new int[]{nx,ny});}
        }return false;
    }
    private static void call(GamePanel game,String method,int code)throws Exception{
        var m=GamePanel.class.getDeclaredMethod(method,int.class);
        m.setAccessible(true);m.invoke(game,code);
    }
    private static void at(GamePanel game,String spotId)throws Exception{
        var spot=game.getCurrentMap().spot(spotId);
        check(spot!=null,"Missing spot "+spotId);
        game.getGameState().playerX=spot.x;
        game.getGameState().playerY=spot.y;
        var action=GamePanel.class.getDeclaredMethod("interact");
        action.setAccessible(true);action.invoke(game);
    }
    private static void snap(GamePanel game,String name)throws Exception{
        ImageIO.write(game.screenshot(),"png",new File("preview/"+name+".png"));
    }
    private static void press(GamePanel game,int key)throws Exception{call(game,"handlePressed",key);}
    private static void tick(GamePanel game,double dt)throws Exception{
        var update=GamePanel.class.getDeclaredMethod("tickCombat",double.class);
        update.setAccessible(true);update.invoke(game,dt);
    }
    @SuppressWarnings("unchecked")
    private static void surviveLibrary(GamePanel game,int round)throws Exception{
        var f=GamePanel.class.getDeclaredField("volley");f.setAccessible(true);
        var v=(LibraryVolley)f.get(game);
        var field=GamePanel.class.getDeclaredField("keys");field.setAccessible(true);
        var keys=(java.util.Set<Integer>)field.get(game);
        var s=game.getGameState();var m=game.getCurrentMap();
        check(v.map==m&&!v.ready()&&m.canStand(s.playerX,s.playerY),"Titan stays on the library map");
        check(m.canStand(v.padX,v.padY),"Pad outside floor");
        press(game,'P');tick(game,1);check(v.number==0,"Pause volley");press(game,'P');
        boolean right=true,waiting=false,sawLaser=false;double safeX=0;
        for(int i=0;i<650&&!v.ready();i++){
            keys.clear();
            if(s.playerY<m.worldY(237))keys.add(83);
            else if(s.playerY>m.worldY(246))keys.add(87);
            else{
                if(s.playerX>m.worldX(989))right=false;
                if(s.playerX<m.worldX(900))right=true;
                keys.add(right?68:65);
            }
            if(v.remaining==0&&!v.orbs.isEmpty())waiting=true;
            if(v.beam!=null){
                keys.clear();
                if(safeX==0)safeX=s.playerX+(s.playerX<m.worldX(945)?78:-78);
                if(Math.abs(s.playerX-safeX)>4)keys.add(s.playerX<safeX?68:65);
                if(round==0&&v.beamTime<.03)snap(game,"titan_warning");
                if(v.firing()&&!sawLaser){
                    sawLaser=true;
                    if(round==0)snap(game,"titan_laser");
                }
            }
            press(game,'E');
            check(s.screen==GameState.Screen.DODGE,"Premature question");
            tick(game,.02);
            if(s.hp<65&&s.banhMiQue>0)press(game,'B');
            if(round==4&&i==153)snap(game,"titan_bullets");
        }
        keys.clear();
        check(waiting&&sawLaser&&v.ready()&&v.number==12+round*3,"Last projectile not resolved");
        if(round==0)snap(game,"titan_pad");
        for(int i=0;i<200&&!v.onPad(s);i++){
            keys.clear();
            if(Math.abs(s.playerX-v.padX)>4)keys.add(s.playerX<v.padX?68:65);
            if(Math.abs(s.playerY-v.padY)>4)keys.add(s.playerY<v.padY?83:87);
            tick(game,.02);
        }
        keys.clear();press(game,'E');
        check(s.screen==GameState.Screen.BOSS_QUESTION,"Library pad failed");
        if(round==1)snap(game,"titan_question");
        System.out.println("Library round "+(round+1)+" cleared "+v.number+" shots, HP "+s.hp);
    }
    private static void answerAll(GamePanel game,int map,int from,int to)throws Exception{
        for(int i=from;i<to;i++){
            if(map==3)surviveLibrary(game,i);
            else check(game.getGameState().screen==GameState.Screen.BOSS_QUESTION,"Teacher should ask directly");
            press(game,49+QuizBattle.bank(map).get(i).correctIndex());
        }
    }
    private static void testEndings()throws Exception{
        var game=new GamePanel();game.previewMap(1);
        var gs=game.getGameState();gs.matrixSolved=true;at(game,"mathBoss");
        snap(game,"teacher");press(game,27);
        check(gs.screen==GameState.Screen.PLAYING,"Decline");
        at(game,"mathBoss");press(game,10);
        check(gs.screen==GameState.Screen.BOSS_QUESTION,"Math quiz");
        press(game,'P');tick(game,22);check(gs.hp==100,"Pause");press(game,'P');
        gs.hp=58;gs.textbook=1;snap(game,"math_quiz");
        press(game,'B');check(gs.hp==83,"Heal during quiz");
        press(game,'G');press(game,'Q');check(gs.kepPhao==0&&gs.textbook==0,"Quiz helpers");
        gs.hp=15;tick(game,15.1);
        check(gs.ending==GameState.EndingType.RETAKE,"D3 must retake");snap(game,"ending_retake");
        call(game,"startTestMap",2);gs=game.getGameState();gs.hasSpectrumPrism=true;at(game,"physicsBoss");
        check(gs.screen==GameState.Screen.TEACHER,"Physics dialogue");snap(game,"physics_teacher");
        press(game,10);check(gs.screen==GameState.Screen.BOSS_QUESTION,"Physics quiz");
        snap(game,"physics_quiz");gs.hp=15;press(game,50);
        check(gs.ending==GameState.EndingType.RETAKE,"C9 must retake");snap(game,"physics_retake");
        var library=TileMap.buildMap(3);
        var target=new GameState();target.playerX=library.worldX(945);target.playerY=library.worldY(211);
        var attack=new LibraryVolley(library);attack.remaining=0;
        for(int i=0;i<50;i++)attack.tick(.02,target);
        check(target.hp==100&&!attack.ready(),"Warning must be safe");
        for(int i=0;i<23;i++)attack.tick(.02,target);
        check(target.hp==88&&attack.ready(),"Laser should damage once");
        call(game,"startTestMap",3);gs=game.getGameState();gs.codeSolved=gs.hasAncientRam=true;
        at(game,"boss");gs.hp=12;
        for(int i=0;i<90&&gs.hp>0;i++)tick(game,.025);
        check(gs.ending==GameState.EndingType.TRAPPED,"Library trapped");snap(game,"ending_trapped");
        System.out.println("V3.6.9 OK: both teacher quizzes, two retakes, Titan laser, pad and trapped ending");
    }
    private static void completeGame()throws Exception{
        var game=new GamePanel();game.previewMap(1);
        var state=game.getGameState();
        for(String item:new String[]{"epsilon","delta","studentcard"})at(game,item);
        check(state.hasEpsilon&&state.hasDelta&&state.hasStudentCard,"D3 prerequisites failed");
        at(game,"matrix");check(state.screen==GameState.Screen.MATRIX_PUZZLE,"No matrix popup");
        int[] moves={java.awt.event.KeyEvent.VK_LEFT,java.awt.event.KeyEvent.VK_UP,
                java.awt.event.KeyEvent.VK_UP,java.awt.event.KeyEvent.VK_DOWN,
                java.awt.event.KeyEvent.VK_RIGHT,java.awt.event.KeyEvent.VK_UP,
                java.awt.event.KeyEvent.VK_DOWN,java.awt.event.KeyEvent.VK_RIGHT,
                java.awt.event.KeyEvent.VK_UP};
        for(int move:moves)call(game,"matrixKey",move);
        check(state.matrixSolved&&state.hasDeterminantSeal,"Map1 no determinant seal");
        at(game,"mathBoss");press(game,10);answerAll(game,1,0,5);check(state.mathBossDefeated,"Math boss");
        at(game,"exit");check(state.currentMapId==2,"No transition to C9");
        for(String prism:new String[]{"leftA","leftB","rightA","rightB"})at(game,prism);
        check(state.laserSolved,"Optics puzzle did not open vault");
        at(game,"spectral");check(state.hasSpectrumPrism,"No prism obtained");
        at(game,"physicsBoss");press(game,10);answerAll(game,2,0,5);check(state.physicsBossDefeated,"Physics boss");
        at(game,"exit");check(state.currentMapId==3,"No transition to library");
        for(String code:new String[]{"codeWhile","codeIf","codeElse"})at(game,code);
        at(game,"terminal");check(state.screen==GameState.Screen.CODE_PUZZLE,"No code popup");
        for(int code:new int[]{java.awt.event.KeyEvent.VK_1,java.awt.event.KeyEvent.VK_2,
                 java.awt.event.KeyEvent.VK_3,java.awt.event.KeyEvent.VK_ENTER})call(game,"codeKey",code);
        check(state.codeSolved&&state.hasAncientRam,"Server puzzle did not grant RAM");
        at(game,"boss");
        answerAll(game,3,0,5);
        check(state.bossSealed,"The Grade Titan not sealed");
        at(game,"secret");
        at(game,"exit");
        check(state.ending==GameState.EndingType.TRUE_ENDING,"Final Cổng Parabol A+ ending incorrect");
        System.out.println("PLAYTHROUGH OK: D3-D5 -> C9 -> TQB -> Titan -> Parabol (A+)");
    }
    private static void testMapMenu()throws Exception{
        var game=new GamePanel();game.setSize(576,360);
        // Simulate clicking the third button with scaled window coordinates.
        game.dispatchEvent(new java.awt.event.MouseEvent(game,java.awt.event.MouseEvent.MOUSE_PRESSED,0,0,420,263,1,false));
        var state=game.getGameState();
        check(state.currentMapId==3&&state.screen==GameState.Screen.PLAYING,"Map3 button");
        check(state.hasDeterminantSeal&&state.hasSpectrumPrism&&!state.hasAncientRam&&!state.codeSolved,"Map3 prerequisites");
        state.hp=22;state.timeRemaining=7;state.collectedCode.add(GameState.CodeFragment.WHILE_LOOP);
        call(game,"handlePressed",java.awt.event.KeyEvent.VK_ESCAPE);
        call(game,"handlePressed",java.awt.event.KeyEvent.VK_2);
        state=game.getGameState();check(state.currentMapId==2&&state.hp==100&&state.timeRemaining==GameState.MAX_TIME_SECONDS,"Map2 reset");
        check(state.hasDeterminantSeal&&!state.laserSolved&&!state.hasSpectrumPrism&&state.collectedCode.isEmpty(),"Map2 prerequisites");
        for(String prism:new String[]{"leftA","leftB","rightA","rightB"})at(game,prism);
        at(game,"spectral");at(game,"physicsBoss");press(game,10);answerAll(game,2,0,5);at(game,"exit");
        check(state.currentMapId==2&&state.screen==GameState.Screen.PAUSED,"Test map stays independent");
        call(game,"handlePressed",java.awt.event.KeyEvent.VK_1);
        state=game.getGameState();check(state.currentMapId==1&&!state.hasDeterminantSeal&&!state.matrixSolved,"Map1 reset");
        call(game,"handlePressed",java.awt.event.KeyEvent.VK_ESCAPE);
        call(game,"handlePressed",java.awt.event.KeyEvent.VK_F2);
        check(game.getGameState().screen==GameState.Screen.TITLE,"Return to menu");
        ImageIO.write(game.screenshot(),"png",new File("preview/test_menu.png"));
        call(game,"handlePressed",java.awt.event.KeyEvent.VK_ENTER);
        check(game.getGameState().currentMapId==1&&game.getGameState().screen==GameState.Screen.PLAYING,"Normal start");
        System.out.println("MAP MENU OK: scaled click, keyboard, fresh state, prerequisites, test isolation, normal start");
    }
    public static void main(String[] args)throws Exception{
        for(int i=1;i<=3;i++){
            var map=TileMap.buildMap(i);
            check(map.canStand(map.spawnX,map.spawnY),"Invalid spawn for map "+i);
            for(var spot:map.spots){
                
                check(map.canStand(spot.x,spot.y),"Blocked interaction point "+spot.id);
                check(reachable(map,spot),"Unreachable map "+i+" spot "+spot.id);
            }
            System.out.println("Map "+i+" OK: "+map.spots.size()+" hotspots, "+map.width+"x"+map.height+" tiles");
        }
        var matrix=new PuzzleSystems.MatrixPuzzle();
        for(int[] step:new int[][]{{-1,0},{0,-1},{0,-1},{0,1},{1,0},{0,-1},{0,1},{1,0},{0,-1}}){
            check(matrix.move(step[0],step[1]),"Failed test move");
        }
        check(matrix.solved(),"Sokoban puzzle not solvable");
        var laser=new PuzzleSystems.LaserPuzzle();
        check(!laser.solved(),"C9 should start locked");
        laser.leftA.rotate();laser.leftB.rotate();laser.rightA.rotate();laser.rightB.rotate();
        check(laser.solved(),"Laser ray reflection incorrect");
        check(PuzzleSystems.validateJavaCodeSequence(List.of(GameState.CodeFragment.WHILE_LOOP,
                GameState.CodeFragment.IF_BRANCH,GameState.CodeFragment.ELSE_BRANCH)),"Code puzzle failed");
        var gs=new GameState();check(gs.evaluateEnding(false)==GameState.EndingType.NONE,"Bad ending at start");
        gs.bossSealed=true;gs.hasSecretExamKey=true;
        check(gs.evaluateEnding(true)==GameState.EndingType.TRUE_ENDING,"A+ ending failed");
        var bag=new GameState();while(bag.inventorySize()<6)check(bag.addSupply(GameState.Supply.BREAD),"Inventory add");
        check(!bag.addSupply(GameState.Supply.BOOK)&&bag.inventorySize()==6,"Inventory capacity");bag.hp=40;check(bag.useBanhMiQue()&&bag.hp==65&&bag.inventorySize()==5,"Bread recovery");
        var quiz=new QuizBattle(1);quiz.hideWrong();check(Integer.bitCount(quiz.hiddenMask)==2&&(quiz.hiddenMask&(1<<quiz.question().correctIndex()))==0,"Cheat mask");
        var guardMap=TileMap.buildMap(1);var guard=new EnemyAndBossAI.Guard(guardMap.wx(240),guardMap.wy(720),65);var target=new GameState();target.playerX=guard.x+90;target.playerY=guard.y;guard.angle=0;
        guard.update(.02,target,guardMap);check(guard.alertState==EnemyAndBossAI.AlertState.CHASE,"Guard detection");target.isHiding=true;guard.update(.02,target,guardMap);check(guard.alertState==EnemyAndBossAI.AlertState.SEARCH,"Guard search");for(int i=0;i<160;i++)guard.update(.02,target,guardMap);check(guard.alertState==EnemyAndBossAI.AlertState.PATROL,"Guard return");
        var physical=new GamePanel();physical.previewMap(1);var pm=physical.getCurrentMap();
        check(!pm.canStand(pm.worldX(150),pm.worldY(350)),"D3 wall must block");
        for(int i=1;i<=4;i++){var locker=pm.spot("locker"+i);check(locker!=null&&pm.isSolid(locker.hideX,locker.hideY),"Locker solid");at(physical,locker.id);check(physical.getGameState().isHiding,"Locker enter");at(physical,locker.id);check(!physical.getGameState().isHiding,"Locker exit");}
        at(physical,"desk00");check(physical.getGameState().isHiding,"Desk hide");at(physical,"desk00");check(!physical.getGameState().isHiding,"Desk exit");
        physical.previewMap(2);pm=physical.getCurrentMap();var ps=physical.getGameState();var trap=pm.electric.get(0);ps.playerX=trap.getCenterX();ps.playerY=trap.getCenterY();
        var update=GamePanel.class.getDeclaredMethod("updateGame",double.class);update.setAccessible(true);ps.elapsedSeconds=0;update.invoke(physical,.016);check(ps.hp==100,"Off trap damage");ps.elapsedSeconds=2.4;update.invoke(physical,.016);check(ps.hp==88&&ps.san==100,"Active trap HP damage");update.invoke(physical,.016);check(ps.hp==88,"Electric cooldown");
        System.out.println("PHYSICS OK: wall, four lockers, desk, active/off electric HP and cooldown");
        // V3.2: same sprite dimensions for the three human characters.
        check(ArtAssets.HUMAN_WIDTH==44&&ArtAssets.HUMAN_HEIGHT==58,"Human sprite scale");
        var d3=TileMap.buildMap(1);var c9=TileMap.buildMap(2);var library=TileMap.buildMap(3);
        for(int x:new int[]{255,776}){
            check(d3.canMove(d3.worldX(x),d3.worldY(460),d3.worldX(x),d3.worldY(328)),"Open classroom entry must be passable without E: "+x);
            check(d3.canMove(d3.worldX(x),d3.worldY(328),d3.worldX(x),d3.worldY(460)),"Open classroom exit: "+x);
        }
        for(int x:new int[]{200,308,737,812})check(!d3.canStand(d3.worldX(x),d3.worldY(405)),"Entry pillar must block: "+x);
        System.out.println("V3.4 OK: both open classroom passages and four solid entrance piers");
        // V3.5: all three column aisles and the cross aisle are walkable;
        // actual desk footprints stay solid, but only walls/tall furniture occlude sight.
        for(int x:new int[]{166,252,338}){
            check(d3.canMove(d3.worldX(x),d3.worldY(249),d3.worldX(x),d3.worldY(325)),"Desk column aisle "+x);
            check(d3.canMove(d3.worldX(x),d3.worldY(325),d3.worldX(x),d3.worldY(249)),"Reverse desk column aisle "+x);
        }
        check(d3.canMove(d3.worldX(91),d3.worldY(289),d3.worldX(407),d3.worldY(289)),"Desk cross aisle");
        for(int row=0;row<2;row++)for(int col=0;col<4;col++){
            var desk=d3.spot("desk"+row+col);
            check(d3.isSolid(desk.hideX,desk.hideY)&&!d3.blocksSight(desk.hideX,desk.hideY),"Desk low obstacle "+desk.id);
            check(!d3.canStand(desk.hideX,desk.hideY),"Desk body solid "+desk.id);
        }
        var sightGuard=new EnemyAndBossAI.Guard(d3.worldX(90),d3.worldY(264),65);sightGuard.angle=0;
        check(!d3.clearPath(sightGuard.x,sightGuard.y,d3.worldX(166),d3.worldY(264)),"Desk blocks physical path");
        check(sightGuard.inFlashlight(d3,d3.worldX(166),d3.worldY(264)),"Desk must not block flashlight sight");
        check(d3.blocksSight(d3.worldX(150),d3.worldY(350)),"Wall still blocks sight");
        var hiding=new GamePanel();hiding.previewMap(1);
        for(String id:new String[]{"desk00","desk01","desk02","desk03","desk10","desk11","desk12","desk13","locker1","locker2","locker3","locker4"}){
            var hs=hiding.getCurrentMap().spot(id);at(hiding,id);check(hiding.getGameState().isHiding,"Enter "+id);
            check(hiding.getGameState().playerX==hs.hideX&&hiding.getGameState().playerY==hs.hideY,"Marker anchor "+id);
            var image=hiding.screenshot();int green=0;
            for(int y=0;y<image.getHeight();y++)for(int x=0;x<image.getWidth();x++)if((image.getRGB(x,y)&0xffffff)==0x4bff73)green++;
            check(green>100,"Hidden green marker "+id);
            if(id.equals("desk00")||id.equals("locker1"))ImageIO.write(image,"png",new File("preview/hiding_"+id+".png"));
            at(hiding,id);check(!hiding.getGameState().isHiding,"Exit "+id);
        }
        System.out.println("V3.5 OK: 3 vertical aisles, cross aisle, low desk sight, walls, eight desks and four locker arrows");
        check(!d3.canStand(d3.worldX(250),d3.worldY(140)),"D3 teaching board collision");
        check(!d3.canStand(d3.worldX(390),d3.worldY(130)),"D3 side board collision");
        check(!d3.canStand(d3.worldX(970),d3.worldY(210)),"D5 matrix board collision");
        check(!d3.canStand(d3.worldX(320),d3.worldY(350)),"D3 wall base collision");
        check(!c9.canStand(c9.worldX(270),c9.worldY(95)),"C9 board collision");
        check(!c9.canStand(c9.worldX(210),c9.worldY(199)),"C9 partition collision");
        check(!library.canStand(library.worldX(420),library.worldY(145)),"Library pillar collision");
        check(!d3.canMove(d3.worldX(250),d3.worldY(212),d3.worldX(250),d3.worldY(100)),"Swept movement must block wall and board");
        var optics=new GamePanel();optics.previewMap(2);var ls=optics.getGameState();var lm=optics.getCurrentMap();
        ls.playerX=lm.worldX(200);ls.playerY=lm.worldY(255);ls.invulnerableFor=2;
        update.invoke(optics,.016);check(ls.hp==50&&ls.san==100,"Laser must remove exactly 50 HP, even with SAN immunity");
        for(int i=0;i<180;i++)update.invoke(optics,.016);
        check(ls.hp==50,"Continuous beam contact must not drain HP every frame");
        ls.playerX=lm.worldX(300);ls.playerY=lm.worldY(240);update.invoke(optics,.016);
        check(ls.hp==50,"Safe spot outside initial beam");
        ls.playerX=lm.worldX(200);ls.playerY=lm.worldY(255);update.invoke(optics,.016);
        check(ls.hp==0&&ls.ending==GameState.EndingType.BAD_HP,"Second laser contact must kill at 50 HP");
        // Prove the hazard follows the rotated beam rather than a static rectangle.
        var rotated=new GamePanel();rotated.previewMap(2);var rs=rotated.getGameState();var rm=rotated.getCurrentMap();
        var field=GamePanel.class.getDeclaredField("laser");field.setAccessible(true);
        var opticalPuzzle=(PuzzleSystems.LaserPuzzle)field.get(rotated);
        rs.playerX=rm.worldX(300);rs.playerY=rm.worldY(220);update.invoke(rotated,.016);
        check(rs.hp==100,"Unlit path must be safe");
        opticalPuzzle.leftA.rotate();opticalPuzzle.leftB.rotate();
        update.invoke(rotated,.016);check(rs.hp==50,"Rotated reflected beam must deal 50 HP");
        // V3.3: visual cone predicate and actual spotting use the same geometry.
        var testGuard=new EnemyAndBossAI.Guard(0,0,0);
        boolean checkedWall=false,checkedClear=false;
        outer: for(int y=30;y<c9.pixelHeight()-30;y+=15)for(int x=30;x<c9.pixelWidth()-30;x+=15){
            if(!c9.canStand(x,y))continue;
            testGuard.x=x;testGuard.y=y;testGuard.angle=0;
            for(int d=50;d<200;d+=10){
                if(c9.isSolid(x+d,y))continue;
                if(c9.clearPath(x,y,x+d,y)){
                    check(testGuard.inFlashlight(c9,x+d,y),"Visible floor inside cone");
                    check(!testGuard.inLightCone(x-d,y),"Behind flashlight");
                    check(!testGuard.inLightCone(x+206,y),"Beyond flashlight range");
                    var seen=new GameState();seen.playerX=x+d;seen.playerY=y;
                    testGuard.update(0,seen,c9);check(testGuard.alertState==EnemyAndBossAI.AlertState.CHASE,"AI sees lit player");
                    seen.isHiding=true;testGuard.update(0,seen,c9);check(testGuard.alertState==EnemyAndBossAI.AlertState.SEARCH,"Hidden player not seen");
                    checkedClear=true;
                }else{
                    check(!testGuard.inFlashlight(c9,x+d,y),"Wall blocks flashlight");checkedWall=true;
                }
                if(checkedWall&&checkedClear)break outer;
            }
        }
        check(checkedClear&&checkedWall,"Flashlight fixtures");
        check(new ArtAssets().get("guard_new.png").getColorModel().hasAlpha(),"Guard transparent sprite");
        System.out.println("V3.3 OK: light range, direction, wall occlusion, chase and hiding, transparent guard sprite");
        System.out.println("V3.2 OK: matching human sprites, boards and wall bases, swept collision, laser -50 HP, no per-frame damage, second contact lethal, rotated beam damage");

        // V3.6.2: independent table/chair and bookshelf hitboxes in all three maps.
        for(int x:new int[]{128,211,291,373})check(!library.canStand(library.worldX(x),library.worldY(185)),"Library shelf "+x);
        for(int x:new int[]{166,251,332})check(library.canMove(library.worldX(x),library.worldY(155),library.worldX(x),library.worldY(226)),"Library shelf aisle "+x);
        check(!library.canStand(library.worldX(151),library.worldY(246)),"Library tabletop solid");
        check(!library.canStand(library.worldX(155),library.worldY(263)),"Library chair solid");
        check(library.canStand(library.worldX(240),library.worldY(250)),"Library free floor between table groups");
        check(!library.canStand(library.worldX(865),library.worldY(270)),"Parabol left pier");
        check(!library.canStand(library.worldX(1022),library.worldY(270)),"Parabol right pier");
        check(library.canMove(library.worldX(945),library.worldY(280),library.worldX(945),library.worldY(337)),"Parabol opening");
        check(!library.canMove(library.worldX(400),library.worldY(145),library.worldX(435),library.worldY(145)),"Library striped wall cannot be crossed");
        check(library.vortices.size()==2,"Exactly two vortex hazards");
        for(var v:library.vortices)check(library.touchesVortex(v.getCenterX(),v.getCenterY()),"Vortex visual and damage agree");
        check(!library.touchesVortex(library.worldX(291),library.worldY(227)),"No invisible third vortex");
        check(!c9.canMove(c9.worldX(205),c9.worldY(181),c9.worldX(205),c9.worldY(220)),"C9 partition swept collision");
        check(!d3.canStand(d3.worldX(53),d3.worldY(675)),"D3 side furniture");
        System.out.println("V3.6.2 OK: shelves, free aisles, individual desk/chair, two Parabol piers, gate opening, partition, two vortex footprints");
        for(int[] p:new int[][]{{740,171},{853,172},{740,265},{905,310}})
            check(!d3.canStand(d3.worldX(p[0]),d3.worldY(p[1])),"D5 matrix object");
        check(d3.canMove(d3.worldX(785),d3.worldY(115),d3.worldX(785),d3.worldY(329)),"D5 matrix aisle");
        for(var room:List.of(c9,library))for(var r:room.thresholds){
            double y=r.getCenterY(),left=r.getMinX()-10,right=r.getMaxX()+9;
            if(room.mapId==3)y=room.worldY(251);
            check(room.canMove(left,y,right,y)&&room.canMove(right,y,left,y),"Blocked walkway "+r);
        }
        check(c9.canMove(c9.worldX(895),c9.worldY(148),c9.worldX(966),c9.worldY(148)),"C9 upper passage");
        check(!c9.canMove(c9.worldX(905),c9.worldY(275),c9.worldX(939),c9.worldY(275)),"C9 exit wall");
        check(!library.canStand(library.worldX(945),library.worldY(140)),"Titan platform");
        System.out.println("V3.6.3 OK: interaction anchors, D5 objects, two-way walkways and walls");
        completeGame();
        testMapMenu();
        var game=new GamePanel();
        new File("preview").mkdirs();
        game.previewMap(2);
        var inventory=game.getGameState();
        inventory.playerX=game.getCurrentMap().worldX(760);inventory.playerY=game.getCurrentMap().worldY(142);
        inventory.nuoc247=inventory.milkTea=inventory.textbook=1;
        var shot=game.screenshot();
        ImageIO.write(shot,"png",new File("preview/item_colors.png"));
        int[] leftColors={0xc84543,0x4c9a60,0x976cbc,0x976cbc,0x449dff,0xff8631};
        for(int i=0;i<6;i++){
            int x=GamePanel.VIEW_W/2-222+74*i,y=GamePanel.VIEW_H-87;
            check((shot.getRGB(x+1,y)&0xffffff)==leftColors[i],"Left inventory border "+i);
            check((shot.getRGB(x+65,y)&0xffffff)==(i==2?0x4c9a60:leftColors[i]),"Right inventory border "+i);
        }
        for(int id=1;id<=3;id++)for(var point:TileMap.buildMap(id).spots){
            if(point.kind!=TileMap.ObjectType.ITEM&&point.kind!=TileMap.ObjectType.CHEST)continue;
            var style=ItemStyle.pickup(point.id);
            var type=ItemStyle.supply(point.id);
            if(type==null)check(style.left().equals(ItemStyle.GOLD)&&style.right().equals(ItemStyle.GOLD),"Quest border "+point.id);
            else check(style.equals(ItemStyle.of(type)),"Mismatched pickup "+point.id);
        }
        System.out.println("V3.6.4 OK: six inventory borders, split energy colors, pickup and chest styles");
        for(int i=1;i<=3;i++){
            game.previewMap(i);
            ImageIO.write(game.screenshot(),"png",new File("preview/map"+i+"_gameplay.png"));
        }
        game.previewMap(3);
        game.getGameState().playerX=game.getCurrentMap().worldX(290);
        game.getGameState().playerY=game.getCurrentMap().worldY(226);
        ImageIO.write(game.screenshot(),"png",new File("preview/vortex_gameplay.png"));
        game.previewMap(1);var map=game.getCurrentMap();game.getGameState().playerX=map.wx(320);game.getGameState().playerY=map.wy(730);
        ImageIO.write(game.screenshot(),"png",new File("preview/guard_gameplay.png"));
        game.getGameState().playerX=map.wx(375);game.getGameState().playerY=map.wy(760);
        ImageIO.write(game.screenshot(),"png",new File("preview/garden_gameplay.png"));
        testEndings();
        var sounds=new Footsteps();
        for(int i=0;i<6;i++)try(var stream=Footsteps.sample(i)){
            check(stream.getFormat().getChannels()==1&&stream.getFormat().getSampleRate()==22050,"Step format");
            check(stream.getFrameLength()>3000&&stream.readAllBytes().length==stream.getFrameLength()*2,"Step PCM");
        }
        for(boolean run:new boolean[]{false,true}){
            int last=-1;
            for(int n=0;n<100;n++){
                int index=sounds.next(run);
                check(index!=last&&index/3==(run?1:0),"Footstep variation");
                last=index;
            }
        }
        System.out.println("V3.6.7 OK: 6 PCM samples and non-repeating walk/run sequences");
        System.out.println("All tests passed. Gameplay PNG previews saved.");
    }
}

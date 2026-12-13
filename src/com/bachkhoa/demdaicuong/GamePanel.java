package com.bachkhoa.demdaicuong;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;
import javax.swing.*;

/** MVC-style Swing view/controller: rendering, input and transitions. Models live in separate files. */
public final class GamePanel extends JPanel implements ActionListener {
    public static final int VIEW_W=1152, VIEW_H=720;
    private final ArtAssets art=new ArtAssets();
    private GameState state=new GameState();
    private TileMap map=TileMap.buildMap(1);
    private final PuzzleSystems.MatrixPuzzle matrix=new PuzzleSystems.MatrixPuzzle();
    private PuzzleSystems.LaserPuzzle laser=new PuzzleSystems.LaserPuzzle();
    private LibraryVolley volley;
    private boolean combatPaused;
    private final List<EnemyAndBossAI.Enemy> enemies=new ArrayList<>();
    private final Set<Integer> keys=new HashSet<>();
    private final List<GameState.CodeFragment> codeOrder=new ArrayList<>();
    private final javax.swing.Timer timer=new javax.swing.Timer(16,this);
    private long previousTime=System.nanoTime();
    private double movingTime,renderTime,toastTimer,enemyAlertTime,fogFrontX;
    private int questionIndex=0;
    private static final double ZOOM=2.0;
    private QuizBattle battle;
    private final Footsteps footsteps=new Footsteps();
    private double stepClock;
    private boolean mute, moving, laserContact;
    private double laserFlash;
    private int testMapId=0; // 0 = normal campaign; 1–3 = map test
    private String hint="";
    private boolean showHelp=true,showDebug=false, guideOpen=false;
    private TileMap.Spot hidingSpot;
    private double hideReturnX,hideReturnY;
    private String guidePathId=""; private double guidePathTime=-10; private List<double[]> guidePath=List.of();
    private String toast="";
    private final Font uiFont=new Font("SansSerif",Font.BOLD,17);
    private final Font tinyFont=new Font("SansSerif",Font.BOLD,14);

    public GamePanel(){
        setPreferredSize(new Dimension(VIEW_W,VIEW_H));
        setFocusable(true);setDoubleBuffered(true);setBackground(new Color(15,18,28));
        mapSpawn();initEnemies();
        addKeyListener(new KeyAdapter(){
            @Override public void keyPressed(KeyEvent e){
                if(keys.add(e.getKeyCode()))handlePressed(e.getKeyCode());
            }
            @Override public void keyReleased(KeyEvent e){keys.remove(e.getKeyCode());}
        });
        addMouseListener(new MouseAdapter(){@Override public void mousePressed(MouseEvent e){
            double x=e.getX()*VIEW_W/(double)getWidth(),y=e.getY()*VIEW_H/(double)getHeight();
            if(state.screen==GameState.Screen.TITLE||state.screen==GameState.Screen.PAUSED||state.screen==GameState.Screen.GAME_OVER){
                int top=state.screen==GameState.Screen.TITLE?500:state.screen==GameState.Screen.PAUSED?400:555;
                if(state.screen==GameState.Screen.TITLE&&new Rectangle(376,370,400,54).contains(x,y))newGame();
                else for(int i=1;i<=3;i++)if(testButton(i,top).contains(x,y)){startTestMap(i);break;}
                repaint();
            }else if(state.screen==GameState.Screen.PLAYING&&x>=VIEW_W-165&&y>=124&&y<=160){guideOpen=!guideOpen;repaint();}
            requestFocusInWindow();
        }});
        addFocusListener(new FocusAdapter(){@Override public void focusLost(FocusEvent e){keys.clear();if(fighting())combatPaused=true;}});
    }
    public void startGameThread(){if(!timer.isRunning()){previousTime=System.nanoTime();timer.start();requestFocusInWindow();}}
    public void stop(){timer.stop();footsteps.close();}
    public GameState getGameState(){return state;}
    public TileMap getCurrentMap(){return map;}
    private void mapSpawn(){state.playerX=map.spawnX;state.playerY=map.spawnY;state.isHiding=false;hidingSpot=null;laserContact=false;laserFlash=0;}
    private void newGame(){startRun(1,false);}
    private void startTestMap(int id){startRun(id,true);}
    private void startRun(int id,boolean test){
        if(id<1||id>3)throw new IllegalArgumentException("Map ID");
        testMapId=test?id:0;
        state=new GameState();map=TileMap.buildMap(id);state.currentMapId=id;
        matrix.reset();laser=new PuzzleSystems.LaserPuzzle();codeOrder.clear();
        volley=null;battle=null;questionIndex=0;keys.clear();
        movingTime=0;renderTime=0;toastTimer=0;enemyAlertTime=0;fogFrontX=0;stepClock=0;
        moving=false;hint="";toast="";guideOpen=false;guidePath=List.of();guidePathId="";guidePathTime=-10;
        // Give only prerequisites from earlier maps, never solve the selected map.
        if(id>=2){state.hasStudentCard=true;state.hasEpsilon=true;state.hasDelta=true;state.matrixSolved=true;state.hasDeterminantSeal=true;state.mathBossDefeated=true;}
        if(id>=3){state.laserSolved=true;state.hasSpectrumPrism=true;state.physicsBossDefeated=true;}
        mapSpawn();initEnemies();state.screen=GameState.Screen.PLAYING;
        message(test?"TEST MAP "+id+" • ESC để chọn lại map.":"Khởi đầu tại D3. Hãy tìm hai mảnh ε và δ!");
    }
    private void restartRun(){if(testMapId!=0)startTestMap(testMapId);else newGame();}
    private void returnToMenu(){state.screen=GameState.Screen.TITLE;keys.clear();}
    private Rectangle testButton(int id,int y){return new Rectangle(190+(id-1)*260,y,252,54);}
    private void completeMapOrAdvance(){
        if(testMapId!=0){message("Đã hoàn thành map test! Chọn map khác hoặc chơi lại.");state.screen=GameState.Screen.PAUSED;keys.clear();}
        else nextMap();
    }
    private void nextMap(){
        int n=state.currentMapId+1;
        if(n>3)return;
        map=TileMap.buildMap(n);state.currentMapId=n;mapSpawn();keys.clear();battle=null;volley=null;
        initEnemies();state.fogChasing=false;
        message(n==2?"Đã tới C9! Xoay cả 4 lăng kính để mở kho quang phổ.":
                    "Đã tới Thư viện! Thu thập while, if, else để mở phòng boss.");
    }
    private void initEnemies(){
        enemies.clear();
        if(map.mapId==1){
            var g=new EnemyAndBossAI.Guard(map.worldX(580),map.worldY(473),74);
            g.patrol(map.worldX(385),map.worldY(473),map.worldX(805),map.worldY(473));enemies.add(g);
            var near=new EnemyAndBossAI.Guard(map.worldX(205),map.worldY(520),62);near.patrol(map.worldX(205),map.worldY(520),map.worldX(205),map.worldY(690));enemies.add(near);
        } else if(map.mapId==2){
            var g=new EnemyAndBossAI.Proctor(map.worldX(955),map.worldY(247),72);
            g.patrol(map.worldX(950),map.worldY(247),map.worldX(1050),map.worldY(247));enemies.add(g);
            var p=new EnemyAndBossAI.Phantom(map.worldX(748),map.worldY(237),57);
            p.patrol(map.worldX(748),map.worldY(237),map.worldX(875),map.worldY(237));enemies.add(p);
        } else {
            var p=new EnemyAndBossAI.Phantom(map.worldX(475),map.worldY(225),60);
            p.patrol(map.worldX(475),map.worldY(225),map.worldX(690),map.worldY(225));enemies.add(p);
            var g=new EnemyAndBossAI.Proctor(map.worldX(535),map.worldY(235),70);g.patrol(map.worldX(535),map.worldY(235),map.worldX(690),map.worldY(235));enemies.add(g);
        }
    }
    private void message(String s){toast=s;toastTimer=4.5;}
    private void handlePressed(int k){
        if(state.screen==GameState.Screen.TITLE||state.screen==GameState.Screen.PAUSED||state.screen==GameState.Screen.GAME_OVER){
            if(k>=KeyEvent.VK_1&&k<=KeyEvent.VK_3){startTestMap(k-KeyEvent.VK_1+1);return;}
            if(k==KeyEvent.VK_F2&&state.screen!=GameState.Screen.TITLE){returnToMenu();return;}
            if(state.screen==GameState.Screen.TITLE){if(k==KeyEvent.VK_ENTER||k==KeyEvent.VK_SPACE)newGame();return;}
            if(state.screen==GameState.Screen.GAME_OVER){if(k==KeyEvent.VK_ENTER||k==KeyEvent.VK_SPACE)restartRun();return;}
        }
        if(state.screen==GameState.Screen.MATRIX_PUZZLE){matrixKey(k);return;}
        if(state.screen==GameState.Screen.CODE_PUZZLE){codeKey(k);return;}
        if(state.screen==GameState.Screen.TEACHER){
            if(k==KeyEvent.VK_ENTER)openBattle();
            else if(k==KeyEvent.VK_ESCAPE){state.screen=GameState.Screen.PLAYING;keys.clear();}
            return;
        }
        if(fighting()){combatKey(k);return;}
        if(k==KeyEvent.VK_ESCAPE||k==KeyEvent.VK_P||k==KeyEvent.VK_F2){
            state.screen=(state.screen==GameState.Screen.PAUSED)?GameState.Screen.PLAYING:GameState.Screen.PAUSED;
            return;
        }
        if(state.screen!=GameState.Screen.PLAYING)return;
        if(k==KeyEvent.VK_M){mute=!mute;message(mute?"Đã tắt âm bước chân":"Đã bật âm bước chân");return;}
        if(k==KeyEvent.VK_F1){guideOpen=!guideOpen;return;}
        if(k==KeyEvent.VK_H){showHelp=!showHelp;return;}
        if(k==KeyEvent.VK_F3){showDebug=!showDebug;return;}
        if(k==KeyEvent.VK_E){interact();return;}
        if(k==KeyEvent.VK_Q){useCheatSheet();return;}
        if(k>=KeyEvent.VK_1&&k<=KeyEvent.VK_6){useSlot(k-KeyEvent.VK_1);}
    }
    private void useSlot(int n){
        var item=state.supplyAt(n);if(item==null){message("Ô túi đồ trống.");return;}
        switch(item){
            case BREAD->message(state.useBanhMiQue()?"Bánh mì: +25 HP":"HP đã đầy.");
            case COFFEE->message(state.useCaPheDen()?"Cà phê: +30 thể lực":"Thể lực đã đầy.");
            case ENERGY->message(state.useNuoc247()?"247: hồi Tinh thần, thể lực và tăng tốc":"Không có 247.");
            case TEA->message(state.useTea()?"Trà sữa: +20 Tinh thần":"Tinh thần đã đầy.");
            case BOOK->message("Giáo trình: nhấn G khi trả lời câu hỏi.");
            case CHEAT->useCheatSheet();
        }
    }
    private void openBattle(){
        battle=new QuizBattle(map.mapId);
        combatPaused=false;
        if(map.mapId==3){
            volley=new LibraryVolley(map);
            moving=false;state.invulnerableFor=0;
            state.screen=GameState.Screen.DODGE;
        }else{
            volley=null;
            state.screen=GameState.Screen.BOSS_QUESTION;
        }
        hint="";toastTimer=0;keys.clear();
    }
    private boolean fighting(){
        return state.screen==GameState.Screen.DODGE||state.screen==GameState.Screen.BOSS_QUESTION;
    }
    private void combatKey(int k){
        if(k==KeyEvent.VK_ESCAPE||k==KeyEvent.VK_P){combatPaused=!combatPaused;return;}
        if(combatPaused){if(k==KeyEvent.VK_F2)returnToMenu();return;}
        if(k==KeyEvent.VK_B){state.useBanhMiQue();return;}
        if(k==KeyEvent.VK_C){state.useCaPheDen();return;}
        if(k==KeyEvent.VK_T){state.useTea();return;}
        if(k==KeyEvent.VK_R){state.useNuoc247();return;}
        if(state.screen==GameState.Screen.BOSS_QUESTION)questionKey(k);
        else if(k==KeyEvent.VK_E&&volley!=null&&volley.onPad(state)){
            state.screen=GameState.Screen.BOSS_QUESTION;
            keys.clear();hint="";battle.seconds=15;
        }
    }
    private void tickCombat(double dt){
        if(combatPaused)return;
        state.timeRemaining=Math.max(0,state.timeRemaining-dt);
        if(state.screen==GameState.Screen.BOSS_QUESTION){
            battle.seconds-=dt;
            if(battle.seconds<=0)wrongAnswer();
        }else if(volley!=null){
            double step=Math.min(.042,dt);
            state.speedBoostTimer=Math.max(0,state.speedBoostTimer-step);
            movePlayer(step);
            volley.tick(step,state);
        }
        if(fighting()){
            var end=state.evaluateEnding(false);
            if(end!=GameState.EndingType.NONE)finish(end);
        }
    }
    private void wrongAnswer(){
        state.loseHp(15);battle.seconds=15;hint="Sai hoặc hết giờ! -15 HP";
        if(state.hp<=0)finish(GameState.EndingType.BAD_HP);
    }
    private void matrixKey(int k){
        if(k==KeyEvent.VK_ESCAPE||k==KeyEvent.VK_E){state.screen=GameState.Screen.PLAYING;return;}
        if(k==KeyEvent.VK_R){matrix.reset();message("Đã đặt lại khối Vector.");return;}
        int dx=0,dy=0;
        if(k==KeyEvent.VK_UP||k==KeyEvent.VK_W)dy=-1;
        if(k==KeyEvent.VK_DOWN||k==KeyEvent.VK_S)dy=1;
        if(k==KeyEvent.VK_LEFT||k==KeyEvent.VK_A)dx=-1;
        if(k==KeyEvent.VK_RIGHT||k==KeyEvent.VK_D)dx=1;
        if(dx==0&&dy==0)return;
        matrix.move(dx,dy);
        if(matrix.solved()){
            state.matrixSolved=true;state.hasDeterminantSeal=true;state.screen=GameState.Screen.PLAYING;
            message("Hoàn thành ma trận! Nhận CON DẤU ĐỊNH THỨC. Cửa C9 đã mở.");
        }
    }
    private void codeKey(int k){
        if(k==KeyEvent.VK_ESCAPE){state.screen=GameState.Screen.PLAYING;return;}
        if(k==KeyEvent.VK_BACK_SPACE||k==KeyEvent.VK_R){codeOrder.clear();return;}
        GameState.CodeFragment fragment=null;
        if(k==KeyEvent.VK_1)fragment=GameState.CodeFragment.WHILE_LOOP;
        if(k==KeyEvent.VK_2)fragment=GameState.CodeFragment.IF_BRANCH;
        if(k==KeyEvent.VK_3)fragment=GameState.CodeFragment.ELSE_BRANCH;
        if(fragment!=null&&!codeOrder.contains(fragment)&&codeOrder.size()<3)codeOrder.add(fragment);
        if(k==KeyEvent.VK_ENTER){
            if(PuzzleSystems.validateJavaCodeSequence(codeOrder)){
                state.codeSolved=true;state.hasAncientRam=true;state.screen=GameState.Screen.PLAYING;
                message("Mã nguồn chính xác! Nhận THẺ NHỚ RAM CỔ, cửa boss đã mở.");
            }else{state.takeDamage(7);codeOrder.clear();message("Sai thứ tự code, bị mất 7 điểm Tinh thần. Hãy thử lại.");}
        }
    }
    private void questionKey(int k){
        if(state.screen!=GameState.Screen.BOSS_QUESTION||combatPaused)return;
        if(k==KeyEvent.VK_Q){if(state.kepPhao>0&&battle.hiddenMask==0){state.kepPhao--;battle.hideWrong();hint="Phao: đã loại hai đáp án sai.";}return;}
        if(k==KeyEvent.VK_G){if(state.textbook>0&&!battle.hintUsed){state.textbook--;battle.hintUsed=true;hint="Gợi ý: đáp án "+(battle.question().correctIndex()+1);}return;}
        int selected=k-KeyEvent.VK_1;if(selected<0||selected>3||(battle.hiddenMask&(1<<selected))!=0)return;
        if(selected!=battle.question().correctIndex()){wrongAnswer();return;}
        battle.advance();hint=map.mapId==3?"Chính xác! Titan mất 20 HP.":"Đúng rồi! Mời em làm câu tiếp theo.";
        if(battle.defeated()){
            if(map.mapId==1)state.mathBossDefeated=true;
            else if(map.mapId==2){state.physicsBossDefeated=true;state.fogChasing=true;fogFrontX=map.wx(280);}
            else state.bossSealed=true;
            state.screen=GameState.Screen.PLAYING;
            message(switch(map.mapId){
                case 1 -> "Thầy Giải tích: Em đạt rồi. Mang thẻ sinh viên sang C9 nhé!";
                case 2 -> "Thầy Vật lý: Em đã qua bài kiểm tra. Mau đến thư viện gặp Titan!";
                default -> "Đã phong ấn The Grade Titan! Cổng Parabol đã mở.";
            });
            volley=null;keys.clear();
        }else if(volley!=null){
            volley.begin(battle.correct);
            state.screen=GameState.Screen.DODGE;keys.clear();
        }
    }
    private void useCheatSheet(){
        if(state.kepPhao<=0){message("Bạn không còn kẹp phao.");return;}
        if(map.mapId==1&&!state.matrixSolved){
            if(!state.hasEpsilon||!state.hasDelta){message("Cần tìm ε và δ trước khi dùng phao cho ma trận.");return;}
            state.matrixSolved=state.hasDeterminantSeal=true;
            state.kepPhao--;message("Kẹp phao giải ma trận! Nhận Con Dấu Định Thức.");
        }else if(map.mapId==2&&!state.laserSolved){
            laser.leftA.orientation='/';laser.leftB.orientation='/';
            laser.rightA.orientation='\\';laser.rightB.orientation='\\';
            state.laserSolved=true;state.kepPhao--;
            message("Kẹp phao đã điều chỉnh đủ 4 lăng kính.");
        }else if(map.mapId==3&&!state.codeSolved&&state.collectedCode.size()==3){
            state.codeSolved=state.hasAncientRam=true;state.kepPhao--;
            message("Kẹp phao giải mã server thành công.");
        }else{message("Hiện chưa có câu đố đủ điều kiện để dùng phao.");return;}
        // Following the GDD, using a cheat sheet has a 30% risk of triggering an alarm.
        if(Math.random()<0.30){
            var guard=new EnemyAndBossAI.Proctor(state.playerX+125,state.playerY+90,92);
            enemies.add(guard);message("BÁO ĐỘNG! Kẹp phao gọi một Giám Thị tới!");
        }
    }
    private void interact(){
        if(state.isHiding){state.playerX=hideReturnX;state.playerY=hideReturnY;state.isHiding=false;hidingSpot=null;message("Đã rời khỏi chỗ ẩn nấp.");return;}
        TileMap.Spot nearest=nearestSpot(64);
        if(nearest==null){message("Không có vật thể tương tác gần đây.");return;}
        if(nearest.kind==TileMap.ObjectType.ITEM){collect(nearest);if(!nearest.consumed)message("Túi đồ đã đủ 6 ô. Hãy dùng vật phẩm trước.");return;}
        if(nearest.kind==TileMap.ObjectType.HIDING){
            hideReturnX=state.playerX;hideReturnY=state.playerY;hidingSpot=nearest;
            state.playerX=nearest.hideX;state.playerY=nearest.hideY;state.isHiding=true;
            message(nearest.desk?"Đã chui xuống gầm bàn. E để ra.":"Đã chui vào tủ. E để ra.");return;
        }
        switch(nearest.id){
            case "chest1","chest2"->{
                if(state.addSupply(ItemStyle.supply(nearest.id))){nearest.consumed=true;message("Đã mở rương bí mật!");}else message("Túi đồ đủ 6 ô. Dùng một món trước.");
            }
            case "secret"->{state.hasSecretExamKey=true;nearest.consumed=true;message("Đã mở rương A+ và lấy bí kíp đề thi!");}
            case "mathBoss"->{if(!state.matrixSolved)message("Giải ma trận trước!");else if(state.mathBossDefeated)message("Em đã qua bài kiểm tra Giải tích.");else {state.screen=GameState.Screen.TEACHER;keys.clear();}}
            case "physicsBoss"->{if(!state.hasSpectrumPrism)message("Lấy lăng kính trước!");else if(state.physicsBossDefeated)message("Em đã qua bài kiểm tra Vật lý.");else {state.screen=GameState.Screen.TEACHER;keys.clear();}}
            case "locker1","locker2"->{state.isHiding=true;message("Đang ẩn nấp. Nhấn E để ra ngoài.");}
            case "bridge"->{
                if(state.hasEpsilon&&state.hasDelta)message("Cân bằng giới hạn ε–δ thành công: lối D5 đã thông!");
                else message("Hãy tìm đủ ε và δ trong phòng Giải tích D3.");
            }
            case "matrix"->{
                if(!state.hasEpsilon||!state.hasDelta)message("Bạn cần nhặt cả ε và δ để giải ma trận.");
                else if(state.matrixSolved)message("Ma trận đã hoàn thành, Con Dấu đã được thu thập.");
                else{state.screen=GameState.Screen.MATRIX_PUZZLE;keys.clear();}
            }
            case "leftA","leftB","rightA","rightB"->{
                laser.get(nearest.id).rotate();
                state.laserSolved=laser.solved();
                message(state.laserSolved?"2 cảm biến đã sáng! Hãy mở Kho quang phổ.":
                        "Đã xoay lăng kính. Trái: "+(laser.leftSolved()?"BẬT":"TẮT")+" · Phải: "+(laser.rightSolved()?"BẬT":"TẮT"));
            }
            case "spectral"->{
                if(!state.laserSolved)message("Kho Quang Phổ đang khóa, phải chỉnh đủ 4 lăng kính.");
                else if(!state.hasSpectrumPrism){
                    state.hasSpectrumPrism=true;
                    message("Đã lấy lăng kính! Hãy đến gặp thầy Vật lý.");
                }else message("Lăng Kính Phổ Quang đã thuộc về bạn.");
            }
            case "terminal"->{
                if(state.codeSolved)message("Máy chủ đã mở khóa cửa phòng boss.");
                else if(state.collectedCode.size()<3)message("Cần đủ 3 đoạn mã: while, if, else để giải server.");
                else{codeOrder.clear();state.screen=GameState.Screen.CODE_PUZZLE;keys.clear();}
            }
            case "boss"->{
                if(!state.codeSolved||!state.hasAllRelics())message("Phòng boss cần giải server và thu thập đủ 3 Mảnh Tri Thức.");
                else if(state.bossSealed)message("Boss đã bị phong ấn. Hãy thoát qua Cổng Parabol!");
                else openBattle();
            }
            case "exit"->{
                if(map.mapId==1){
                    if(!state.matrixSolved)message("Hãy giải xong ma trận D5 để lấy Con Dấu Định Thức.");
                    else if(!state.mathBossDefeated)message("Hãy qua bài kiểm tra của thầy Giải tích trước!");
                    else if(!state.hasStudentCard)message("Chưa có Thẻ sinh viên để mở cửa C9.");
                    else completeMapOrAdvance();
                }else if(map.mapId==2){
                    if(!state.hasSpectrumPrism)message("Chưa nhặt Lăng Kính Phổ Quang trong kho C9.");
                    else if(!state.physicsBossDefeated)message("Hãy qua bài kiểm tra của thầy Vật lý trước!");
                    else completeMapOrAdvance();
                }else {
                    if(!state.bossSealed)message("Cổng Parabol chỉ mở khi đánh bại The Grade Titan!");
                    else finish(state.evaluateEnding(true));
                }
            }
            default ->message(nearest.name);
        }
    }
    private TileMap.Spot nearestSpot(double radius){
        TileMap.Spot best=null;double min=radius;
        for(var s:map.spots){
            if(s.consumed)continue;
            double d=Math.hypot(s.x-state.playerX,s.y-state.playerY);
            if(d<min&&map.clearPath(state.playerX,state.playerY,s.x,s.y)){min=d;best=s;}
        }
        return best;
    }
    private void collect(TileMap.Spot s){
        if(s.consumed)return;
        GameState.Supply supply=ItemStyle.supply(s.id);
        if(supply!=null){if(!state.addSupply(supply))return;s.consumed=true;message("Đã nhặt: "+s.name);return;}
        s.consumed=true;
        switch(s.id){
            case "epsilon"->state.hasEpsilon=true;
            case "delta"->state.hasDelta=true;
            case "studentcard"->state.hasStudentCard=true;
            case "codeWhile"->state.collectedCode.add(GameState.CodeFragment.WHILE_LOOP);
            case "codeIf"->state.collectedCode.add(GameState.CodeFragment.IF_BRANCH);
            case "codeElse"->state.collectedCode.add(GameState.CodeFragment.ELSE_BRANCH);
            case "secret"->state.hasSecretExamKey=true;
        }
        message("Đã nhặt: "+s.name);
    }
    private void finish(GameState.EndingType ending){
        if(fighting()&&(ending==GameState.EndingType.BAD_HP||ending==GameState.EndingType.BAD_TIME||ending==GameState.EndingType.BAD_SAN)){
            if(map.mapId==1||map.mapId==2)ending=GameState.EndingType.RETAKE;
            if(map.mapId==3)ending=GameState.EndingType.TRAPPED;
        }
        state.ending=ending;state.screen=GameState.Screen.GAME_OVER;keys.clear();
    }

    @Override public void actionPerformed(ActionEvent event){
        long now=System.nanoTime();
        double realDt=Math.max(0,(now-previousTime)/1_000_000_000.0);
        double dt=Math.min(.042,realDt);
        previousTime=now;renderTime+=dt;
        if(toastTimer>0)toastTimer-=dt;
        if(state.screen==GameState.Screen.PLAYING){state.timeRemaining=Math.max(0,state.timeRemaining-(realDt-dt));updateGame(dt);}
        else if(fighting())tickCombat(realDt);
        else if(state.screen==GameState.Screen.MATRIX_PUZZLE||state.screen==GameState.Screen.CODE_PUZZLE){
            state.timeRemaining=Math.max(0,state.timeRemaining-realDt);
            if(state.screen!=GameState.Screen.GAME_OVER){var ending=state.evaluateEnding(false);if(ending!=GameState.EndingType.NONE)finish(ending);}
        }
        repaint();
    }
    private void movePlayer(double dt){
        double x=0,y=0;state.running=false;moving=false;
        if(keys.contains(KeyEvent.VK_W)||keys.contains(KeyEvent.VK_UP))y--;
        if(keys.contains(KeyEvent.VK_S)||keys.contains(KeyEvent.VK_DOWN))y++;
        if(keys.contains(KeyEvent.VK_A)||keys.contains(KeyEvent.VK_LEFT))x--;
        if(keys.contains(KeyEvent.VK_D)||keys.contains(KeyEvent.VK_RIGHT))x++;
        if(!state.isHiding&&(x!=0||y!=0)){
            boolean running=keys.contains(KeyEvent.VK_SHIFT)&&state.stamina>2;
            state.running=running;double oldX=state.playerX,oldY=state.playerY;
            double speed=running?246:158;
            if(state.speedBoostTimer>0)speed*=1.24;
            double len=Math.hypot(x,y);x=x/len*speed*dt;y=y/len*speed*dt;
            if(y>0)state.facing=GameState.Facing.DOWN;
            if(y<0)state.facing=GameState.Facing.UP;
            if(x>0)state.facing=GameState.Facing.RIGHT;
            if(x<0)state.facing=GameState.Facing.LEFT;
            // Keep diagonal movement close to the intended line and slide along walls.
            int steps=Math.max(1,(int)Math.ceil(Math.max(Math.abs(x),Math.abs(y))/3));
            for(int i=0;i<steps;i++){
                if(x!=0)state.playerX=advanceAxis(state.playerX,state.playerY,x/steps,true);
                if(y!=0)state.playerY=advanceAxis(state.playerY,state.playerX,y/steps,false);
            }
            state.stamina=Math.max(0,Math.min(100,state.stamina+(running?-25:10)*dt));
            moving=Math.hypot(state.playerX-oldX,state.playerY-oldY)>.01;
            if(moving){
                movingTime+=dt;
                stepClock-=dt;
                if(stepClock<=0){
                    stepClock+=running?.245:.38;
                    if(!mute)footsteps.play(running);
                }
            }
        }else state.stamina=Math.min(100,state.stamina+20*dt);
    }
    private void updateGame(double dt){
        state.elapsedSeconds+=dt;
        state.timeRemaining=Math.max(0,state.timeRemaining-dt);
        state.invulnerableFor=Math.max(0,state.invulnerableFor-dt);
        state.speedBoostTimer=Math.max(0,state.speedBoostTimer-dt);
        laserFlash=Math.max(0,laserFlash-dt);
        double fromX=state.playerX,fromY=state.playerY;
        movePlayer(dt);
        for(var s:map.spots){
            if(!state.isHiding&&!s.consumed&&s.kind==TileMap.ObjectType.ITEM&&Math.hypot(state.playerX-s.x,state.playerY-s.y)<35&&map.clearPath(state.playerX,state.playerY,s.x,s.y)){
                collect(s);
            }
        }
        for(var enemy:enemies)enemy.update(dt,state,map);

        if(map.mapId==2){
            // Use the same beam segments as renderLaser. Contact is independent of SAN immunity.
            boolean contact=touchesLaser(state.playerX,state.playerY,state.playerX,state.playerY);
            boolean swept=touchesLaser(fromX,fromY,state.playerX,state.playerY);
            if(!laserContact&&swept){state.loseHp(50);laserFlash=.65;message("Chạm laser! -50 HP");}
            laserContact=contact;
            if(map.touchesElectric(state.playerX,state.playerY)&&PuzzleSystems.getElectricTrapPhase(state.elapsedSeconds)==PuzzleSystems.ElectricPhase.ACTIVE&&state.invulnerableFor<=0){
                state.loseHp(12);state.invulnerableFor=.85;message("Điện giật! -12 HP");
            }
            if(state.fogChasing){
                fogFrontX+=dt*68;
                if(state.playerX<fogFrontX)state.takeDamage(13);
            }
        }
        if(map.mapId==3&&map.touchesVortex(state.playerX,state.playerY)
                 && state.invulnerableFor==0){
            state.takeDamage(8);
            // Move only through valid swept positions, never jump across a wall.
            double startX=state.playerX,startY=state.playerY;
            double[][] dirs={{0,1},{-.65,.76},{.65,.76},{0,-1}};
            outer: for(var d:dirs){for(int k=70;k>=8;k-=4){double nx=startX+d[0]*k,ny=startY+d[1]*k;if(allowed(nx,ny)&&map.canMove(startX,startY,nx,ny)){state.playerX=nx;state.playerY=ny;break outer;}}}
            message("Lốc xoáy rớt môn! Bị cuốn lùi và mất 8 điểm Tinh thần.");
        }
        GameState.EndingType ending=state.evaluateEnding(false);
        if(ending!=GameState.EndingType.NONE)finish(ending);
    }
    // Each step is shorter than the footprint. Stop at contact even at sprint speed.
    private double advanceAxis(double start,double fixed,double delta,boolean horizontal){
        double end=start+delta;
        if(horizontal?allowed(end,fixed):allowed(fixed,end))return end;
        for(int i=0;i<7;i++){
            double mid=(start+end)*.5;
            if(horizontal?allowed(mid,fixed):allowed(fixed,mid))start=mid;
            else end=mid;
        }
        return start;
    }
    private boolean allowed(double x,double y){
        if(fighting()&&volley!=null&&x<volley.boundary+8)return false;
        if(!map.canStand(x,y))return false;
        // Boss chamber is locked until the server puzzle is complete.
        return map.mapId!=3||state.codeSolved||!(x>map.wx(1160)&&y<map.wy(265));
    }
    private int cameraX(){
        return Math.max(0,Math.min(map.pixelWidth()-(int)(VIEW_W/ZOOM),(int)(state.playerX-VIEW_W/(2*ZOOM))));
    }
    private int cameraY(){
        return Math.max(0,Math.min(map.pixelHeight()-(int)(VIEW_H/ZOOM),(int)(state.playerY-VIEW_H/(2*ZOOM))));
    }
    @Override protected void paintComponent(Graphics graphics){
        super.paintComponent(graphics);
        Graphics2D g=(Graphics2D)graphics.create();
        g.scale(getWidth()/(double)VIEW_W,getHeight()/(double)VIEW_H);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        if(fighting()){
            renderCombat(g);g.dispose();return;
        }
        renderWorld(g);
        renderHud(g);
        if(state.screen==GameState.Screen.TEACHER)renderTeacher(g);
        if(state.screen==GameState.Screen.TITLE)renderTitle(g);
        if(state.screen==GameState.Screen.PAUSED)renderPause(g);
        if(state.screen==GameState.Screen.MATRIX_PUZZLE)renderMatrix(g);
        if(state.screen==GameState.Screen.CODE_PUZZLE)renderCode(g);
        if(state.screen==GameState.Screen.GAME_OVER)renderEnding(g);
        g.dispose();
    }
    private void renderWorld(Graphics2D g){
        boolean titan=fighting()&&volley!=null;
        double zoom=titan?1:ZOOM;
        final int cx=titan?map.pixelWidth()-VIEW_W:cameraX(),cy=titan?122:cameraY();
        Graphics2D screen=g;g=(Graphics2D)g.create();g.scale(zoom,zoom);g.translate(-cx,-cy);
        art.drawMap(g,map);
        if(map.mapId==2){renderElectricity(g);renderLaser(g);}
        if(map.mapId==3)renderSegfault(g);
        if(map.mapId==2&&state.fogChasing){
            int front=(int)fogFrontX;
            g.setColor(new Color(112,68,159,101));g.fillRect(0,0,front,map.pixelHeight());
            for(int y=0;y<map.pixelHeight();y+=31){
                g.setColor(new Color(204,124,255,150));
                g.fillOval(front-15+(int)(Math.sin(renderTime*3+y)*11),y,18,22);
            }
        }
        // Lights are projected on the floor before objects/characters are painted.
        for(var enemy:enemies)if(enemy.kind!=EnemyAndBossAI.EnemyKind.F_PHANTOM)renderFlashlight(g,enemy);
        for(var spot:map.spots)if(!titan||spot.kind==TileMap.ObjectType.ITEM)renderSpot(g,spot);
        for(var enemy:enemies)if(enemy.lineOfSight(map,state.playerX,state.playerY))renderEnemy(g,enemy);
        if(titan){
            int px=(int)state.playerX,py=(int)state.playerY;
            if(volley.ready())drawVolley(g);
            g.setColor(new Color(6,25,48,170));g.fillOval(px-26,py-54,52,66);
            g.setColor(new Color(74,252,252));g.setStroke(new BasicStroke(3));
            g.drawOval(px-25,py-53,50,64);
            g.fillPolygon(new int[]{px-10,px+10,px},new int[]{py-71,py-71,py-59},3);
        }
        if(!state.isHiding){
            int frame=((int)(movingTime*8))%4;
            if(!moving)frame=0;
            g.setColor(new Color(20,11,19,95));g.fillOval((int)state.playerX-13,(int)state.playerY+2,26,7);
            if((state.invulnerableFor==0&&laserFlash==0)||((int)(renderTime*12))%2==0)
                art.drawPlayer(g,state.facing,frame,(int)state.playerX,(int)state.playerY+6);
        }
        if(titan){
            if(!volley.ready())drawVolley(g);
            int px=(int)state.playerX,py=(int)state.playerY;
            g.setColor(volley.hitTimer>0?Color.RED:Color.WHITE);g.setStroke(new BasicStroke(2));g.drawOval(px-9,py-9,18,18);
        }
        if(showDebug)renderDebugGrid(g);
        g.dispose();
        if(titan)return;
        float px=(float)((state.playerX-cx)*ZOOM),py=(float)((state.playerY-cy)*ZOOM);
        float radius=map.mapId==3?460:590;
        screen.setPaint(new RadialGradientPaint(px,py,radius,new float[]{0f,.58f,1f},new Color[]{new Color(12,18,21,0),new Color(12,18,21,0),new Color(12,18,21,195)}));
        screen.fillRect(0,0,VIEW_W,VIEW_H);
        if(guideOpen&&state.screen==GameState.Screen.PLAYING)renderGuideArrow(screen,cx,cy);
        if(state.isHiding&&hidingSpot!=null)renderHiddenMarker(screen,(int)px,(int)py);
    }
    private void renderHiddenMarker(Graphics2D g,int x,int y){
        // Only a green pixel arrow is visible; never paint a player sprite or fake locker.
        int a=y-37+(int)(Math.sin(renderTime*4)*4);
        int[] xs={x-6,x+6,x+6,x+16,x+16,x+8,x+8,x,x-8,x-8,x-16,x-16,x-6};
        int[] ys={a-15,a-15,a-2,a-2,a+5,a+5,a+12,a+20,a+12,a+5,a+5,a-2,a-2};
        g.setColor(new Color(13,45,29));g.setStroke(new BasicStroke(5));g.drawPolygon(xs,ys,xs.length);
        g.setColor(new Color(75,255,115));g.fillPolygon(xs,ys,xs.length);
        g.setColor(new Color(205,255,210));g.fillRect(x-4,a-13,3,11);
    }
    private boolean isWalking(){
        return keys.contains(KeyEvent.VK_W)||keys.contains(KeyEvent.VK_A)||
               keys.contains(KeyEvent.VK_S)||keys.contains(KeyEvent.VK_D)||
               keys.contains(KeyEvent.VK_UP)||keys.contains(KeyEvent.VK_DOWN)||
               keys.contains(KeyEvent.VK_LEFT)||keys.contains(KeyEvent.VK_RIGHT);
    }
    private void renderElectricity(Graphics2D g){
        var ph=PuzzleSystems.getElectricTrapPhase(state.elapsedSeconds);
        for(var r:map.electric){
            if(ph==PuzzleSystems.ElectricPhase.OFF)continue;
            if(ph==PuzzleSystems.ElectricPhase.WARNING){g.setColor(new Color(255,190,55,175));g.fillOval((int)r.x-5,(int)r.getCenterY()-5,10,10);g.fillOval((int)r.getMaxX()-5,(int)r.getCenterY()-5,10,10);continue;}
            var random=new Random((long)(renderTime*22)+((long)r.y)*101);
            for(int branch=0;branch<3;branch++){
                var path=new java.awt.geom.Path2D.Double();path.moveTo(r.x,r.getCenterY());
                for(int i=1;i<12;i++)path.lineTo(r.x+r.width*i/12,r.getCenterY()+(random.nextDouble()-.5)*r.height*.95);
                path.lineTo(r.getMaxX(),r.getCenterY());
                g.setStroke(new BasicStroke(10));g.setColor(new Color(35,151,255,45));g.draw(path);
                g.setStroke(new BasicStroke(4));g.setColor(new Color(64,192,255,155));g.draw(path);
                g.setStroke(new BasicStroke(1.6f));g.setColor(new Color(220,253,255));g.draw(path);
            }
        }
    }
    private java.awt.geom.Line2D.Double worldBeam(PuzzleSystems.Beam b){
        return new java.awt.geom.Line2D.Double(map.worldX(b.x1()),map.worldY(b.y1()),map.worldX(b.x2()),map.worldY(b.y2()));
    }
    private boolean touchesLaser(double x0,double y0,double x1,double y1){
        // Body rectangle aligned with the 44x58 sprite; sweep between the previous and current position.
        var body=new java.awt.geom.Rectangle2D.Double(Math.min(x0,x1)-14,Math.min(y0,y1)-43,Math.abs(x1-x0)+28,Math.abs(y1-y0)+50);
        for(boolean left:new boolean[]{true,false})for(var b:laser.trace(left).beams())if(worldBeam(b).intersects(body))return true;
        return false;
    }
    private void renderLaser(Graphics2D g){
        for(boolean left:new boolean[]{true,false}){
            var trace=laser.trace(left);
            for(var b:trace.beams()){
                var line=worldBeam(b);
                // Same trace determines the visible beam and whether the sensor lights.
                g.setStroke(new BasicStroke(9));g.setColor(new Color(255,56,38,50));g.draw(line);
                g.setStroke(new BasicStroke(3));g.setColor(new Color(255,90,65));g.draw(line);
                g.setStroke(new BasicStroke(1));g.setColor(new Color(255,236,200));g.draw(line);
            }
            int ex=(int)map.worldX(left?173:902),ey=(int)map.worldY(left?255:242);g.setColor(new Color(62,44,45));g.fillRect(ex-8,ey-8,16,16);g.setColor(new Color(255,104,68));g.fillOval(ex-5,ey-5,10,10);
            int x=(int)map.worldX(left?438:760),y=(int)map.worldY(left?220:214);
            g.setColor(new Color(58,54,62));g.fillRect(x-10,y-10,20,20);g.setColor(trace.hit()?new Color(98,255,137):new Color(113,63,57));g.fillOval(x-7,y-7,14,14);
        }
    }
    private void renderSegfault(Graphics2D g){
        for(var v:map.vortices){
            int x=(int)v.getCenterX(), y=(int)v.getCenterY();
            g.setColor(new Color(73,36,100,95));g.fill(v);
            // Layered tapered rotating ribbons, like the approved preview.
            for(int j=0;j<10;j++){
                double t=j/9.0, r=30*(1-t)+5, cy=y-50+t*48;
                double phase=renderTime*5+j*.75+x*.03;
                g.setStroke(new BasicStroke(4f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
                g.setColor(new Color(89,48,115,215));g.draw(new java.awt.geom.Ellipse2D.Double(x-r,cy-4,r*2,8));
                g.setColor(new Color(207,156,255,235));g.draw(new java.awt.geom.Arc2D.Double(x-r,cy-4,r*2,8,Math.toDegrees(phase)%360,165,java.awt.geom.Arc2D.OPEN));
                g.setStroke(new BasicStroke(2.4f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
                g.setColor(new Color(251,222,255,235));g.draw(new java.awt.geom.Arc2D.Double(x-r,cy-4,r*2,8,Math.toDegrees(phase)%360+20,80,java.awt.geom.Arc2D.OPEN));
            }
            for(int j=0;j<7;j++){double t=(renderTime*.9+j/7.0)%1,a=renderTime*5+j*2.4;int sx=x+(int)(Math.cos(a)*(7+25*t)),sy=y-(int)(50*t);g.setColor(new Color(236,197,255,210));g.fillRect(sx,sy,2,2);}
            g.setFont(new Font("SansSerif",Font.BOLD,11));String label="Lốc xoáy rớt môn";int w=g.getFontMetrics().stringWidth(label);
            g.setColor(new Color(24,18,42,175));g.fillRoundRect(x-w/2-7,y-69,w+14,18,7,7);g.setColor(new Color(255,226,251));g.drawString(label,x-w/2,y-56);
        }
    }
    private void renderSpot(Graphics2D g,TileMap.Spot s){
        if(s.consumed)return;
        int x=(int)s.x,y=(int)s.y;
        if(s.kind==TileMap.ObjectType.ITEM){
            var style=ItemStyle.pickup(s.id);
            int cy=y-3-(int)(3*Math.sin(renderTime*4));
            style.frame(g,x-20,cy-20,40,40,64+(int)(25*Math.sin(renderTime*6)));
            art.draw(g,style.image(),x-17,cy-17,34,34);
        } else if(s.kind==TileMap.ObjectType.CHEST){
            if(Math.hypot(s.x-state.playerX,s.y-state.playerY)<200){
                ItemStyle.pickup(s.id).frame(g,x-19,y-26,38,34,48);
                art.draw(g,"chest.png",x-16,y-23,32,28);
            }
        } else if(s.kind==TileMap.ObjectType.TEACHER){
            art.drawHuman(g,"professor.png",x,y+6);
        } else if(s.kind==TileMap.ObjectType.PRISM){
            char facing=laser.get(s.id).orientation;
            g.setColor(new Color(34,49,60));g.fillRoundRect(x-16,y-16,32,32,6,6);g.setColor(new Color(137,228,255,150));g.drawRoundRect(x-16,y-16,32,32,6,6);
            g.setColor(new Color(241,252,255));g.setStroke(new BasicStroke(4));
            if(facing=='/')g.drawLine(x-13,y+13,x+13,y-13);
            else g.drawLine(x-13,y-13,x+13,y+13);
        } else if(s.kind==TileMap.ObjectType.GATE){
            if((map.mapId==3&&!state.bossSealed)||(map.mapId==1&&!state.matrixSolved)||
                    (map.mapId==2&&!state.hasSpectrumPrism)){
                g.setColor(new Color(248,97,125,120));g.drawOval(x-27,y-27,54,54);
            }else{
                g.setColor(new Color(132,255,166,160));g.drawOval(x-28,y-28,56,56);
            }
            g.setColor(new Color(254,251,209));g.setFont(new Font("SansSerif",Font.BOLD,22));
            g.drawString("➜",x-10,y+7);
        }else if(s.kind==TileMap.ObjectType.HIDING){
            // Furniture is already painted in the correct location; no duplicate icon.
        }else if(s.kind==TileMap.ObjectType.TERMINAL&&!state.codeSolved){
            g.setColor(new Color(108,237,249,122));g.drawOval(x-32,y-25,64,50);
        }
        if(!fighting()&&Math.hypot(s.x-state.playerX,s.y-state.playerY)<64 && map.clearPath(state.playerX,state.playerY,s.x,s.y) &&
                s.kind!=TileMap.ObjectType.ITEM && !state.isHiding){
            g.setFont(tinyFont);int textW=g.getFontMetrics().stringWidth("[E] "+s.name);
            g.setColor(new Color(20,23,40,216));g.fillRoundRect(x-textW/2-9,y-56,textW+18,29,8,8);
            g.setColor(Color.WHITE);g.drawString("[E] "+s.name,x-textW/2,y-36);
        }
    }
    private void renderFlashlight(Graphics2D g,EnemyAndBossAI.Enemy e){
        // Discrete square pixels, no blurred triangle. The same line-of-sight predicate
        // drives the AI. The inset four corners prevent a cell spilling into a wall.
        final int cell=6;
        double range=e.lightRange();
        boolean chase=e.alertState==EnemyAndBossAI.AlertState.CHASE;
        boolean alert=e.alertState==EnemyAndBossAI.AlertState.SUSPICIOUS||e.alertState==EnemyAndBossAI.AlertState.SEARCH;
        int red=255,green=chase?62:alert?165:225,blue=chase?58:alert?54:92;
        Color[] bands=new Color[5];
        for(int i=0;i<bands.length;i++)bands[i]=new Color(red,green,blue,new int[]{60,83,110,140,168}[i]);
        int x0=(int)Math.floor((e.x-range)/cell)*cell,y0=(int)Math.floor((e.y-range)/cell)*cell;
        for(int yy=y0;yy<e.y+range;yy+=cell)for(int xx=x0;xx<e.x+range;xx+=cell){
            double px=xx+cell*.5,py=yy+cell*.5;
            if(!e.inFlashlight(map,px,py))continue;
            if(map.blocksSight(xx+.5,yy+.5)||map.blocksSight(xx+cell-.5,yy+.5)||map.blocksSight(xx+.5,yy+cell-.5)||map.blocksSight(xx+cell-.5,yy+cell-.5))continue;
            double dx=px-e.x,dy=py-e.y,d=Math.hypot(dx,dy);
            double a=Math.atan2(dy,dx)-e.angle;
            double off=Math.abs(Math.atan2(Math.sin(a),Math.cos(a)))/e.lightSpread();
            double intensity=(1-d/range)*.74+(1-off)*.26;
            int band=Math.max(0,Math.min(4,(int)(intensity*5)));
            g.setColor(bands[band]);g.fillRect(xx,yy,cell,cell);
        }
    }
    private void renderEnemy(Graphics2D g,EnemyAndBossAI.Enemy e){
        int x=(int)e.x,y=(int)e.y;
        if(e.kind!=EnemyAndBossAI.EnemyKind.F_PHANTOM){
            art.drawHuman(g,e.kind==EnemyAndBossAI.EnemyKind.GUARD?"guard_new.png":"professor.png",x,y+6);
        }else{
            g.setColor(new Color(171,89,249,76));g.fillOval(x-32,y-40,64,64);
            art.draw(g,"phantom.png",x-32,y-60-(int)(Math.sin(renderTime*4)*5),64,64);
        }
        if(e.alertState!=EnemyAndBossAI.AlertState.PATROL){g.setColor(e.alertState==EnemyAndBossAI.AlertState.CHASE?new Color(255,58,73):new Color(255,230,130));g.setFont(uiFont);g.drawString(e.alertState==EnemyAndBossAI.AlertState.CHASE?"!":"?",x-4,y-57);}
    }
    private void renderDebugGrid(Graphics2D g){
        g.setStroke(new BasicStroke(1));g.setColor(new Color(70,255,130,150));for(var r:map.floors)g.draw(r);
        if(!state.isHiding){
            g.setColor(Color.CYAN);
            g.setStroke(new BasicStroke(2));
            g.draw(map.footBox(state.playerX,state.playerY));
        }
        g.setColor(new Color(255,60,60,90));for(var r:map.solids)g.fill(r);
        g.setColor(new Color(80,185,255,100));for(var r:map.electric)g.fill(r);g.setColor(new Color(180,70,255,150));for(var v:map.vortices)g.draw(v);
    }
    private void renderHud(Graphics2D g){
        rounded(g,11,10,485,103,new Color(28,38,30,235),12);
        g.setFont(uiFont);g.setColor(new Color(255,243,205));g.drawString("BÁCH KHOA KÝ SỰ",23,32);
        g.setFont(tinyFont);g.drawString("Giờ thi: "+state.formatClock(),335,32);
        progressBar(g,23,41,220,17,state.hp,ItemStyle.HP,"HP");
        progressBar(g,255,41,228,17,state.san,ItemStyle.SAN,"Tinh thần");
        progressBar(g,23,64,220,17,state.stamina,ItemStyle.STAMINA,"Thể lực");
        g.setColor(new Color(236,230,207));g.setFont(tinyFont);g.drawString((testMapId!=0?"TEST ":"MAP ")+map.mapId+" • "+(map.mapId==1?"D3–D5":map.mapId==2?"C9":"Thư viện"),255,79);
        renderInventory(g);
        rounded(g,VIEW_W-296,10,284,106,new Color(18,24,41,235),16);
        g.setFont(uiFont);g.setColor(new Color(255,242,206));g.drawString("MẢNH TRI THỨC",VIEW_W-277,36);
        int x=VIEW_W-272;
        drawRelic(g,x,52,"det",state.hasDeterminantSeal);
        drawRelic(g,x+88,52,"Lăng kính",state.hasSpectrumPrism);
        drawRelic(g,x+181,52,"RAM",state.hasAncientRam);
        g.setColor(new Color(198,210,230));g.setFont(new Font("SansSerif",Font.PLAIN,12));
        g.drawString(state.hasSecretExamKey?"Đã lấy Bí kíp đề thi A+":"Bí kíp A+: bí mật ở thư viện",VIEW_W-275,103);
        if(toastTimer>0){
            rounded(g,95,VIEW_H-170,VIEW_W-190,47,new Color(21,26,47,228),12);
            g.setColor(new Color(255,241,193));g.setFont(uiFont);
            String line=toast;
            if(g.getFontMetrics().stringWidth(line)>VIEW_W-225)line=line.substring(0,Math.min(87,line.length()))+"…";
            g.drawString(line,112,VIEW_H-140);
        }
        if(state.screen==GameState.Screen.PLAYING){
            rounded(g,VIEW_W-165,124,150,36,new Color(37,65,76,240),9);g.setColor(Color.WHITE);g.setFont(tinyFont);g.drawString(guideOpen?"Đóng hướng dẫn":"? Hướng dẫn (F1)",VIEW_W-155,147);
            if(guideOpen)renderGuide(g);
            rounded(g,VIEW_W/2-367,VIEW_H-51,734,37,new Color(20,22,38,208),9);
            g.setFont(tinyFont);g.setColor(new Color(218,229,235));
            g.drawString(showHelp?"WASD: đi  •  SHIFT: chạy  •  E: tương tác  •  M: âm bước chân  •  ESC: dừng":
                              "Nhấn H để hiển thị hướng dẫn",VIEW_W/2-349,VIEW_H-27);
        }
    }
    private record Guide(String id,String text){}
    private Guide objective(){
        if(map.mapId==1){if(!state.hasEpsilon)return new Guide("epsilon","Nhặt mảnh ε trong phòng D3.");if(!state.hasDelta)return new Guide("delta","Nhặt mảnh δ trong phòng D3.");if(!state.hasStudentCard)return new Guide("studentcard","Nhặt thẻ sinh viên ở hành lang.");if(!state.matrixSolved)return new Guide("matrix","Nhấn E, đẩy 3 khối vào ô vàng.");if(!state.mathBossDefeated)return new Guide("mathBoss","Nhấn E và trả lời câu hỏi Toán.");return new Guide("exit","Đến cửa C9, nhấn E.");}
        if(map.mapId==2){if(!state.laserSolved){String id=!laser.leftSolved()?(laser.leftA.orientation=='\\'?"leftA":"leftB"):(laser.rightA.orientation=='/'?"rightA":"rightB");return new Guide(id,"Nhấn E xoay gương để tia tới cảm biến.");}if(!state.hasSpectrumPrism)return new Guide("spectral","Đến kho quang phổ, nhấn E.");if(!state.physicsBossDefeated)return new Guide("physicsBoss","Nhấn E và trả lời câu hỏi Vật lý.");return new Guide("exit","Đến cửa Thư viện, nhấn E.");}
        if(!state.collectedCode.contains(GameState.CodeFragment.WHILE_LOOP))return new Guide("codeWhile","Nhặt đoạn mã while.");if(!state.collectedCode.contains(GameState.CodeFragment.IF_BRANCH))return new Guide("codeIf","Nhặt đoạn mã if.");if(!state.collectedCode.contains(GameState.CodeFragment.ELSE_BRANCH))return new Guide("codeElse","Nhặt đoạn mã else.");if(!state.codeSolved)return new Guide("terminal","Nhấn E, xếp while → if → else.");if(!state.bossSealed)return new Guide("boss","Đến boss, nhấn E.");if(!state.hasSecretExamKey)return new Guide("secret","Mở rương A+ hoặc đi tới cổng ra.");return new Guide("exit","Thoát qua Cổng Parabol.");
    }
    private void renderGuide(Graphics2D g){var q=objective();var s=map.spot(q.id());if(s==null)return;rounded(g,VIEW_W-389,166,374,88,new Color(17,29,41,240),10);g.setFont(uiFont);g.setColor(new Color(255,228,140));g.drawString(s.name,VIEW_W-375,192);g.setFont(tinyFont);g.setColor(Color.WHITE);g.drawString(q.text(),VIEW_W-375,216);g.drawString("WASD: đi  •  E: lấy / tương tác / trốn",VIEW_W-375,239);}
    private List<double[]> routeTo(TileMap.Spot goal){
        int step=16,w=map.pixelWidth()/step,h=map.pixelHeight()/step,n=w*h;
        int sx=(int)(state.playerX/step),sy=(int)(state.playerY/step);if(sx<0||sx>=w||sy<0||sy>=h)return List.of();
        int start=sy*w+sx;int[] parent=new int[n];Arrays.fill(parent,-1);parent[start]=start;var q=new ArrayDeque<Integer>();q.add(start);int finish=-1;
        while(!q.isEmpty()){int v=q.removeFirst(),x=v%w,y=v/w;double wx=(x+.5)*step,wy=(y+.5)*step;
            if(Math.hypot(wx-goal.x,wy-goal.y)<(goal.kind==TileMap.ObjectType.ITEM?30:54)&&map.clearPath(wx,wy,goal.x,goal.y)){finish=v;break;}
            for(int[] d:new int[][]{{1,0},{-1,0},{0,1},{0,-1}}){int nx=x+d[0],ny=y+d[1];if(nx<0||ny<0||nx>=w||ny>=h)continue;int k=ny*w+nx;if(parent[k]!=-1||!allowed((nx+.5)*step,(ny+.5)*step))continue;parent[k]=v;q.add(k);}
        }
        if(finish<0)return List.of();List<double[]> result=new ArrayList<>();for(int v=finish;v!=start;v=parent[v])result.add(new double[]{(v%w+.5)*step,(v/w+.5)*step});Collections.reverse(result);return result;
    }
    private void renderGuideArrow(Graphics2D g,int cx,int cy){var s=map.spot(objective().id());if(s==null)return;
        String key=map.mapId+":"+s.id;if(!key.equals(guidePathId)||renderTime-guidePathTime>.45){guidePath=state.isHiding?List.of():routeTo(s);guidePathId=key;guidePathTime=renderTime;}
        g.setColor(new Color(255,220,86,165));for(int i=1;i<guidePath.size();i+=2){var p=guidePath.get(i);int xx=(int)((p[0]-cx)*ZOOM),yy=(int)((p[1]-cy)*ZOOM);if(xx>=0&&xx<VIEW_W&&yy>115&&yy<VIEW_H-135)g.fillOval(xx-3,yy-3,6,6);}
        double x=(s.x-cx)*ZOOM,y=(s.y-cy)*ZOOM-44;double ax=Math.max(30,Math.min(VIEW_W-30,x)),ay=Math.max(125,Math.min(VIEW_H-180,y));
        g.setColor(new Color(255,218,78));g.setStroke(new BasicStroke(3));if(Math.abs(x-ax)<1&&Math.abs(y-ay)<1){int yy=(int)(ay+6*Math.sin(renderTime*6));g.fillPolygon(new int[]{(int)ax-10,(int)ax+10,(int)ax},new int[]{yy-15,yy-15,yy},3);}else{double a=Math.atan2(y-ay,x-ax);int xx=(int)ax,yy=(int)ay;g.fillPolygon(new int[]{xx+(int)(Math.cos(a)*14),xx+(int)(Math.cos(a+2.5)*12),xx+(int)(Math.cos(a-2.5)*12)},new int[]{yy+(int)(Math.sin(a)*14),yy+(int)(Math.sin(a+2.5)*12),yy+(int)(Math.sin(a-2.5)*12)},3);}}
    private void renderInventory(Graphics2D g){
        int left=VIEW_W/2-222,y=VIEW_H-108;
        rounded(g,left-8,y-8,460,58,new Color(28,38,30,235),10);
        for(int i=0;i<6;i++){
            int x=left+i*74;
            var item=state.supplyAt(i);
            if(item==null)rounded(g,x,y,67,42,new Color(62,69,76),5);
            else {
                var style=ItemStyle.of(item);
                style.frame(g,x,y,67,42,0);
                art.draw(g,style.image(),x+18,y+3,36,36);
            }
            g.setColor(Color.WHITE);g.setFont(tinyFont);g.drawString(""+(i+1),x+6,y+17);
        }
    }
    private void drawRelic(Graphics2D g,int x,int y,String label,boolean obtained){
        if(obtained)rounded(g,x-2,y-2,86,34,ItemStyle.GOLD,9);
        rounded(g,x,y,82,30,obtained?new Color(56,50,34,255):new Color(72,76,93,165),7);
        g.setColor(obtained?new Color(255,228,148):new Color(166,170,178));g.setFont(new Font("SansSerif",Font.BOLD,12));
        g.drawString(label,x+5,y+20);
    }
    private void progressBar(Graphics2D g,int x,int y,int w,int h,double value,Color fill,String label){
        rounded(g,x,y,w,h,new Color(50,55,71),7);
        int filled=(int)((w-4)*Math.max(0,Math.min(100,value))/100.0);
        rounded(g,x+2,y+2,filled,h-4,fill,5);
        g.setColor(Color.WHITE);g.setFont(new Font("SansSerif",Font.BOLD,13));
        g.drawString(label+": "+(int)Math.ceil(value),x+8,y+14);
    }
    private void rounded(Graphics2D g,int x,int y,int w,int h,Color c,int r){
        g.setColor(c);g.fillRoundRect(x,y,Math.max(0,w),Math.max(0,h),r,r);
    }
    private void veil(Graphics2D g){g.setColor(new Color(9,13,27,200));g.fillRect(0,0,VIEW_W,VIEW_H);}
    private void center(Graphics2D g,String s,int y,Font font,Color color){
        g.setFont(font);g.setColor(color);
        g.drawString(s,(VIEW_W-g.getFontMetrics().stringWidth(s))/2,y);
    }
    private void menuButton(Graphics2D g,Rectangle r,String label,Color bg){
        rounded(g,r.x,r.y,r.width,r.height,bg,12);
        g.setColor(new Color(255,255,255,90));g.drawRoundRect(r.x,r.y,r.width,r.height,12,12);
        g.setFont(uiFont);g.setColor(Color.WHITE);FontMetrics fm=g.getFontMetrics();
        g.drawString(label,r.x+(r.width-fm.stringWidth(label))/2,r.y+(r.height-fm.getHeight())/2+fm.getAscent());
    }
    private void renderTestButtons(Graphics2D g,int top){
        String[] labels={"1  •  D3–D5","2  •  C9","3  •  Thư viện"};
        for(int i=1;i<=3;i++)menuButton(g,testButton(i,top),labels[i-1],new Color(43,76,91));
    }
    private void renderTitle(Graphics2D g){
        veil(g);rounded(g,135,105,882,515,new Color(19,24,40,240),22);
        center(g,"BÁCH KHOA KÝ SỰ",207,new Font("SansSerif",Font.BOLD,54),new Color(255,220,142));
        center(g,"VƯỢT ẢI ĐẠI CƯƠNG",253,new Font("SansSerif",Font.BOLD,29),Color.WHITE);
        center(g,"Game 2D Pixel Art • Java OOP • HUST",293,new Font("SansSerif",Font.PLAIN,19),new Color(189,218,228));
        center(g,"D3–D5  ➜  C9  ➜  Thư viện Tạ Quang Bửu  ➜  Cổng Parabol",335,uiFont,new Color(255,232,193));
        menuButton(g,new Rectangle(376,370,400,54),"CHƠI CHÍNH (ENTER)",new Color(39,104,72));
        center(g,"KIỂM THỬ TỪNG MAP",477,new Font("SansSerif",Font.BOLD,21),new Color(255,220,142));
        renderTestButtons(g,500);
        center(g,"Bấm nút hoặc phím 1–3 • Mỗi lần test bắt đầu lại map.",587,tinyFont,new Color(189,218,228));
    }
    private void renderPause(Graphics2D g){
        veil(g);rounded(g,135,170,882,360,new Color(19,24,40,240),22);
        center(g,"TẠM DỪNG",245,new Font("SansSerif",Font.BOLD,50),Color.WHITE);
        center(g,"ESC / P: tiếp tục    •    F2: menu chính",297,uiFont,new Color(255,225,171));
        center(g,"Chọn map để test lại từ đầu (thay thế lượt chơi hiện tại)",368,uiFont,Color.WHITE);
        renderTestButtons(g,400);
        center(g,"HP, Tinh thần, thời gian và câu đố của map được đặt lại.",489,tinyFont,new Color(189,218,228));
    }
    private void renderMatrix(Graphics2D g){
        veil(g);rounded(g,239,65,674,594,new Color(28,34,54,248),20);
        center(g,"MA TRẬN VECTOR – D5",129,new Font("SansSerif",Font.BOLD,29),new Color(248,228,165));
        center(g,"Đẩy 3 khối tới 3 ô sáng; dùng WASD hoặc phím mũi tên",165,uiFont,Color.WHITE);
        int tile=68,sx=406,sy=208;
        for(int y=0;y<5;y++)for(int x=0;x<5;x++){
            int px=sx+x*tile,py=sy+y*tile;
            rounded(g,px+3,py+3,tile-7,tile-7,(x+y)%2==0?new Color(102,116,149):new Color(86,100,133),6);
            if(matrix.goals[y][x]){
                rounded(g,px+10,py+10,tile-21,tile-21,new Color(219,174,76),5);
                g.setColor(new Color(255,246,186));g.setFont(new Font("SansSerif",Font.BOLD,25));g.drawString("◇",px+23,py+42);
            }
            if(matrix.blockAt(x,y)>=0){
                rounded(g,px+9,py+9,tile-19,tile-19,new Color(189,135,78),5);
                g.setColor(new Color(255,248,218));g.setFont(new Font("Serif",Font.BOLD,30));g.drawString("→",px+20,py+43);
            }
            if(matrix.playerX==x&&matrix.playerY==y)
                art.drawPlayer(g,GameState.Facing.DOWN,0,px+tile/2,py+tile-5);
        }
        center(g,"[R] Đặt lại   •   [ESC] Thoát bảng",616,uiFont,Color.WHITE);
    }
    private void renderCode(Graphics2D g){
        veil(g);rounded(g,161,117,830,480,new Color(28,34,54,248),20);
        center(g,"MÁY CHỦ TẠ QUANG BỬU",180,new Font("SansSerif",Font.BOLD,31),new Color(126,241,226));
        center(g,"Sắp xếp các đoạn mã theo thứ tự hợp lý bằng phím 1–3",220,uiFont,Color.WHITE);
        String[] opts={"[1] while (running) {","[2]     if (passed) {","[3]     else { ... }"};
        for(int i=0;i<3;i++){
            rounded(g,247,253+i*66,655,52,new Color(48,62,86),10);
            g.setFont(new Font("Monospaced",Font.BOLD,23));g.setColor(new Color(204,253,241));
            g.drawString(opts[i],270,287+i*66);
        }
        g.setFont(uiFont);g.setColor(new Color(255,227,172));
        StringBuilder sb=new StringBuilder("Đã chọn: ");
        for(GameState.CodeFragment f:codeOrder)sb.append(switch(f){case WHILE_LOOP->"while ";case IF_BRANCH->"if ";case ELSE_BRANCH->"else ";}).append("→ ");
        g.drawString(sb.toString(),253,491);
        center(g,"[ENTER] Kiểm tra   •   [BACKSPACE/R] Xóa   •   [ESC] Thoát",545,uiFont,Color.WHITE);
    }
    private void renderTeacher(Graphics2D g){
        veil(g);
        rounded(g,112,139,928,442,new Color(188,155,98),18);
        rounded(g,115,142,922,436,new Color(22,36,40),16);
        art.draw(g,"professor.png",152,216,153,203);
        g.setFont(new Font("SansSerif",Font.BOLD,26));
        boolean math=map.mapId==1;
        g.setColor(new Color(255,215,131));
        g.drawString(math?"THẦY GIẢI TÍCH   /   D3 – D5":"THẦY VẬT LÝ   /   C9",337,204);
        String[] lines=math?new String[]{
            "“Em ở lại đây với thầy đi. Qua C9 là thư viện,",
            "nơi The Grade Titan đang chờ. Ai thua nó",
            "sẽ bị nhốt trong thư viện mãi mãi.",
            "Em vẫn muốn đi sao? Vậy để thầy kiểm tra",
            "kiến thức Giải tích của em. Trả lời đúng cả",
            "năm câu, thầy sẽ cho em sang C9.”"
        }:new String[]{
            "“Em đã tìm được lăng kính rồi à? Giỏi lắm!",
            "Sau cánh cửa này là thư viện. Muốn mở cổng",
            "Parabol, em phải đánh bại The Grade Titan.",
            "Trước khi đi, cho thầy kiểm tra kiến thức Vật lý",
            "của em nhé. Trả lời đúng cả năm câu, thầy sẽ",
            "mở cửa thư viện cho em.”"
        };
        g.setFont(new Font("SansSerif",Font.PLAIN,20));g.setColor(Color.WHITE);
        for(int i=0;i<lines.length;i++)g.drawString(lines[i],337,248+31*i+(i>=3?14:0));
        center(g,"Nếu hết HP hoặc hết giờ thi, em sẽ trượt môn và phải thi lại.",474,uiFont,new Color(255,164,142));
        rounded(g,202,505,388,46,new Color(46,106,85),9);
        rounded(g,604,505,346,46,new Color(52,67,77),9);
        g.setColor(Color.WHITE);g.setFont(uiFont);
        g.drawString("[ENTER]   Em sẵn sàng, thưa thầy!",222,534);
        g.drawString("[ESC]   Cho em chuẩn bị thêm",641,534);
    }
    private void drawVolley(Graphics2D g){
        var v=volley;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        int wall=(int)v.boundary;
        g.setColor(new Color(9,10,32,153));g.fillRect(0,0,wall,map.pixelHeight());
        g.setColor(new Color(208,139,255,180));g.fillRect(wall-2,(int)map.worldY(146),4,(int)map.worldY(107));
        if(v.ready()){
            int x=(int)v.padX,y=(int)v.padY;
            g.setColor(new Color(10,52,57,220));g.fillOval(x-32,y-32,64,64);
            g.setColor(new Color(103,255,198));g.setStroke(new BasicStroke(4));g.drawOval(x-32,y-32,64,64);
            g.setFont(new Font("SansSerif",Font.BOLD,31));g.drawString("?",x-9,y+11);
            rounded(g,x-60,y-71,120,28,new Color(11,34,42),8);
            g.setFont(uiFont);g.setColor(Color.WHITE);g.drawString("[E] Trả lời",x-46,y-51);
        }
        if(v.beam!=null){
            Graphics2D fx=(Graphics2D)g.create();
            if(v.firing()){
                fx.setColor(new Color(255,28,91,125));fx.setStroke(new BasicStroke(28));fx.draw(v.beam);
                fx.setColor(new Color(255,36,78));fx.setStroke(new BasicStroke(16));fx.draw(v.beam);
                fx.setColor(Color.WHITE);fx.setStroke(new BasicStroke(5));fx.draw(v.beam);
            }else{
                fx.setColor(new Color(83,18,30,160));fx.setStroke(new BasicStroke(16));fx.draw(v.beam);
                fx.setColor(new Color(255,206,73));
                fx.setStroke(new BasicStroke(4,0,0,1,new float[]{11,7},0));fx.draw(v.beam);
            }
            fx.dispose();
        }
        for(var o:v.orbs){
            int x=(int)o.x(),y=(int)o.y();
            g.setColor(new Color(223,53,246,95));g.fillOval(x-15,y-15,30,30);
            g.setColor(new Color(58,8,90));g.fillOval(x-10,y-10,20,20);
            g.setColor(new Color(255,70,174));g.fillOval(x-8,y-8,16,16);
            g.setColor(new Color(255,248,180));g.fillOval(x-5,y-5,10,10);
        }

    }
    private void drawTitanStatus(Graphics2D g){
        var v=volley;
        rounded(g,34,45,438,222,new Color(17,16,38,234),14);
        g.setFont(new Font("SansSerif",Font.BOLD,24));g.setColor(new Color(235,195,255));
        g.drawString("THE GRADE TITAN",58,85);
        g.setFont(uiFont);g.setColor(Color.WHITE);g.drawString(state.formatClock(),380,83);
        progressBar(g,58,103,389,21,battle.hp(),ItemStyle.HP,"HP BOSS");
        g.setFont(uiFont);g.setColor(v.ready()?new Color(113,255,192):new Color(255,213,134));
        String status=v.ready()?"Bệ trả lời đã mở":v.beam!=null?(v.firing()?"Đang bắn laser!":"Né đường ngắm!"):v.remaining==0?"Né những viên đạn cuối!":"Còn "+v.remaining+" viên chưa bắn";
        g.drawString("Câu "+(battle.correct+1)+"/5    •    "+status,58,159);
        g.setFont(tinyFont);g.setColor(Color.WHITE);
        g.drawString(v.ready()?(v.onPad(state)?"Nhấn E để mở câu hỏi.":"Đến vòng sáng rồi nhấn E để trả lời."):v.beam!=null?"Tránh đường ngắm cho đến khi tia tắt.":"Di chuyển bằng WASD hoặc phím mũi tên.",58,199);
        g.drawString("Shift chạy nhanh    •    P tạm dừng",58,235);
        if(v.hitTimer>0){g.setColor(new Color(255,136,138));g.drawString("−12 HP",380,235);}
    }
    private void renderCombat(Graphics2D g){
        boolean quiz=state.screen==GameState.Screen.BOSS_QUESTION;
        renderWorld(g);
        g.setColor(new Color(12,15,29));g.fillRect(0,612,VIEW_W,108);
        if(quiz)renderQuestion(g);else drawTitanStatus(g);
        renderCombatBar(g,quiz);
        if(combatPaused){
            veil(g);rounded(g,304,287,544,131,new Color(20,33,46),16);
            center(g,"TẠM DỪNG",343,new Font("SansSerif",Font.BOLD,27),new Color(255,221,148));
            center(g,"P / Esc tiếp tục    •    F2 về menu chính",383,uiFont,Color.WHITE);
        }
    }
    private void renderCombatBar(Graphics2D g,boolean quiz){
        rounded(g,38,621,1076,86,new Color(9,16,27),13);
        progressBar(g,52,635,275,25,state.hp,ItemStyle.HP,"HP");
        progressBar(g,52,667,134,21,state.san,ItemStyle.SAN,"Tinh thần");
        progressBar(g,191,667,136,21,state.stamina,ItemStyle.STAMINA,"Thể lực");
        int pos=345;
        for(var item:GameState.Supply.values()){
            int count=state.count(item);
            if(count==0||(!quiz&&(item==GameState.Supply.BOOK||item==GameState.Supply.CHEAT)))continue;
            boolean usable=switch(item){
                case BREAD->state.hp<100;case COFFEE->state.stamina<100;case TEA->state.san<100;
                case ENERGY->true;case BOOK->!battle.hintUsed;case CHEAT->battle.hiddenMask==0;
            };
            String label=switch(item){
                case BREAD->"B • +25 HP";case COFFEE->"C • Cà phê";case ENERGY->"R • 247";
                case TEA->"T • Trà sữa";case BOOK->"G • Gợi ý";case CHEAT->"Q • Loại 2";
            };
            var style=ItemStyle.of(item);
            style.frame(g,pos,631,119,65,0);
            art.draw(g,style.image(),pos+23,636,31,31);
            g.setColor(Color.WHITE);g.setFont(tinyFont);g.drawString("×"+count,pos+65,657);
            g.drawString(label,pos+13,685);
            if(!usable)rounded(g,pos,631,119,65,new Color(8,14,25,103),9);
            pos+=127;
        }
        if(pos==345){g.setColor(Color.LIGHT_GRAY);g.setFont(uiFont);g.drawString("Không có vật phẩm cho lượt này",370,670);}
    }
    private void renderQuestion(Graphics2D g){
        veil(g);rounded(g,135,100,882,518,new Color(34,42,35,249),20);
        center(g,map.mapId==1?"KIỂM TRA GIẢI TÍCH":map.mapId==2?"KIỂM TRA VẬT LÝ":"THE GRADE TITAN",151,new Font("SansSerif",Font.BOLD,30),new Color(245,220,167));
        if(map.mapId==3)progressBar(g,265,170,400,22,battle.hp(),ItemStyle.HP,"HP TITAN");
        else{
            for(int i=0;i<5;i++)rounded(g,265+i*80,173,73,13,i<battle.correct?new Color(101,223,156):i==battle.correct?new Color(255,204,112):new Color(71,89,77),6);
        }
        g.setColor(Color.WHITE);g.setFont(uiFont);g.drawString("Còn "+(int)Math.ceil(battle.seconds)+" giây",710,187);
        var question=battle.question();center(g,question.prompt(),235,new Font("SansSerif",Font.BOLD,20),Color.WHITE);
        String[] answers=question.answers();
        for(int i=0;i<answers.length;i++){
            int col=i%2,row=i/2,x=174+col*410,y=275+row*100;
            boolean hidden=(battle.hiddenMask&(1<<i))!=0;
            rounded(g,x,y,391,76,hidden?new Color(53,57,51):new Color(76,93,68),10);
            g.setFont(new Font("SansSerif",Font.BOLD,19));g.setColor(new Color(255,239,212));g.drawString(hidden?"—":"["+(i+1)+"] "+answers[i],x+24,y+47);
        }
        center(g,hint,505,uiFont,new Color(255,227,172));
        center(g,"Phím 1–4 chọn đáp án   •   Q loại hai đáp án sai   •   G xem gợi ý",548,uiFont,Color.WHITE);
        center(g,map.mapId==3?"Sai hoặc hết giờ −15 HP   •   Đúng −20 HP Titan   •   P tạm dừng":"Sai hoặc hết 15 giây mất 15 HP   •   Đúng cả 5 câu để qua môn   •   P tạm dừng",580,tinyFont,Color.WHITE);
        center(g,"Giờ thi còn "+state.formatClock()+"     /     Câu "+(battle.correct+1)+" trên 5",72,uiFont,new Color(215,229,252));
    }
    private void renderEnding(Graphics2D g){
        veil(g);
        rounded(g,165,180,822,360,new Color(20,27,44,248),20);
        boolean bad=state.ending==GameState.EndingType.RETAKE||state.ending==GameState.EndingType.TRAPPED||state.ending==GameState.EndingType.BAD_HP||state.ending==GameState.EndingType.BAD_SAN||state.ending==GameState.EndingType.BAD_TIME;
        String headline=switch(state.ending){
            case RETAKE->map.mapId==1?"TRƯỢT MÔN GIẢI TÍCH":"TRƯỢT MÔN VẬT LÝ";
            case TRAPPED->"MẮC KẸT MÃI MÃI TRONG THƯ VIỆN";
            case BAD_HP->"ĐÌNH CHỈ THI – HẾT HP";
            case BAD_SAN->"ĐÌNH CHỈ THI – HẾT TINH THẦN";
            case BAD_TIME->"ĐÌNH CHỈ THI – HẾT GIỜ";
            case NORMAL->"VƯỢT VŨ MÔN THẦN KỲ";
            case TRUE_ENDING->"THỦ KHOA ĐẠI CƯƠNG – A+";
            default->"KẾT THÚC";
        };
        center(g,headline,260,new Font("SansSerif",Font.BOLD,34),bad?new Color(255,125,130):new Color(149,246,181));
        String sub=switch(state.ending){
            case RETAKE->"Thầy khép sổ điểm. “Lần này em chưa qua môn. Ôn kỹ rồi quay lại thi nhé!”";
            case TRAPPED->"Cổng Parabol khép lại. Tên bạn biến mất khỏi danh sách sinh viên.";
            case BAD_HP,BAD_SAN,BAD_TIME->"Bạn sẽ phải học lại các môn đại cương trong học kỳ hè.";
            case NORMAL->"Bạn đã thoát khỏi Cổng Parabol, trước giờ thi!";
            case TRUE_ENDING->"Đã tìm thấy Bí kíp đề thi, phá đảo hoàn hảo với bảng điểm A+!";
            default->"";
        };
        center(g,sub,325,uiFont,Color.WHITE);
        center(g,state.ending==GameState.EndingType.RETAKE?"Bạn phải thi lại môn "+(map.mapId==1?"Giải tích.":"Vật lý."):state.ending==GameState.EndingType.TRAPPED?"Từ giờ, cứ đến nửa đêm, bạn lại nghe tiếng lật sách của chính mình.":"Thời gian còn lại: "+state.formatClock(),388,uiFont,new Color(214,231,242));
        center(g,"ENTER: CHƠI LẠI   •   F2: MENU CHÍNH",481,new Font("SansSerif",Font.BOLD,22),new Color(255,229,171));
        renderTestButtons(g,555);
    }
    /** Off-screen image used by automated screenshot checks; no display server required. */
    public BufferedImage screenshot(){
        BufferedImage image=new BufferedImage(VIEW_W,VIEW_H,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=image.createGraphics();setSize(VIEW_W,VIEW_H);paint(g);g.dispose();return image;
    }
    public void previewMap(int id){
        map=TileMap.buildMap(id);state.currentMapId=id;mapSpawn();initEnemies();
        state.screen=GameState.Screen.PLAYING;
    }
}

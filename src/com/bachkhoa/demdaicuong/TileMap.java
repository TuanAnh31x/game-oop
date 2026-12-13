package com.bachkhoa.demdaicuong;

import java.util.ArrayList;
import java.util.List;
import java.awt.geom.Rectangle2D;

/** Level factory and collision grid. Each level's geometry follows one provided concept painting. */
public final class TileMap {
    public enum Tile { WALL, FLOOR, ELECTRIC_TRAP, SEGFAULT_TRAP, VOID_GAP }
    public enum ObjectType { ITEM, EVENT, PRISM, GATE, HIDING, TEACHER, BOSS, TERMINAL, CHEST }

    /** A static hotspot in world coordinates; actions are implemented by GamePanel. */
    public static final class Spot {
        public final String id, name;
        public final ObjectType kind;
        public final double x, y;
        public boolean consumed;
        public double hideX, hideY;
        public boolean desk;
        public Spot(String id, String name, ObjectType kind, double x, double y) {
            this.id=id; this.name=name; this.kind=kind; this.x=x; this.y=y;
        }
    }

    public final int mapId, width, height, sourceW, sourceH;
    public final String title, subject, asset;
    public final Tile[][] grid;
    public final List<Spot> spots = new ArrayList<>();
    public double spawnX, spawnY;
    public final List<Rectangle2D.Double> floors=new ArrayList<>(), solids=new ArrayList<>(), electric=new ArrayList<>();
    public final List<java.awt.geom.Ellipse2D.Double> vortices=new ArrayList<>();
    private void vortex(double x,double y){vortices.add(new java.awt.geom.Ellipse2D.Double(px(x)-27,py(y)-22,54,44));}
    public boolean touchesVortex(double x,double y){var b=footBox(x,y);for(var v:vortices)if(v.intersects(b))return true;return false;}
    private double px(double x){return x*pixelWidth()/(mapId==1?1067.0:1100.0);}
    private double py(double y){return y*pixelHeight()/(mapId==1?800.0:361.0);}
    private Rectangle2D.Double rect(double x1,double y1,double x2,double y2){return new Rectangle2D.Double(px(x1),py(y1),px(x2)-px(x1),py(y2)-py(y1));}
    private void floor(double x1,double y1,double x2,double y2){floors.add(rect(x1,y1,x2,y2));}
    private final List<Rectangle2D.Double> lowFurniture=new ArrayList<>();
    private void desk(double x1,double y1,double x2,double y2){var r=rect(x1,y1,x2,y2);solids.add(r);lowFurniture.add(r);}
    private void solid(double x1,double y1,double x2,double y2){solids.add(rect(x1,y1,x2,y2));}
    private void trap(double x1,double y1,double x2,double y2){electric.add(rect(x1,y1,x2,y2));}
    public double worldX(double x){return px(x);} public double worldY(double y){return py(y);}
    private void pos(String id,double x,double y){Spot old=spot(id);spots.remove(old);spots.add(new Spot(id,old.name,old.kind,px(x),py(y)));}
    private void hide(String id,String name,double x,double y,double hx,double hy,boolean desk){Spot old=spot(id);if(old!=null)spots.remove(old);Spot s=new Spot(id,name,ObjectType.HIDING,px(x),py(y));s.hideX=px(hx);s.hideY=py(hy);s.desk=desk;spots.add(s);}
    Rectangle2D.Double footBox(double x,double y){
        // The sprite anchors at the feet. Use a small footprint instead of a full body box
        // so tables, shelves and walls only block when the character's feet truly reach them.
        return new Rectangle2D.Double(x-8,y-4,16,8);
    }
    public boolean touchesElectric(double x,double y){var box=footBox(x,y);for(var r:electric)if(r.intersects(box))return true;return false;}
    public boolean clearPath(double x,double y,double tx,double ty){int n=Math.max(1,(int)Math.ceil(Math.hypot(tx-x,ty-y)/5));for(int i=1;i<n;i++){double t=(double)i/n;if(isSolid(x+(tx-x)*t,y+(ty-y)*t))return false;}return true;}


    private TileMap(int id, int width, int height, int sourceW, int sourceH,
                    String title, String subject, String asset) {
        this.mapId=id; this.width=width; this.height=height;
        this.sourceW=sourceW; this.sourceH=sourceH;
        this.title=title; this.subject=subject; this.asset=asset;
        grid = new Tile[height][width];
        for (int y=0;y<height;y++) for(int x=0;x<width;x++) grid[y][x]=Tile.WALL;
    }
    public int pixelWidth() { return width * GameState.TILE_SIZE; }
    public int pixelHeight(){ return height * GameState.TILE_SIZE; }
    public double wx(double sourceX) { return sourceX * pixelWidth() / sourceW; }
    public double wy(double sourceY) { return sourceY * pixelHeight() / sourceH; }
    private int tx(double sx) { return Math.max(0,Math.min(width-1,(int)(wx(sx)/GameState.TILE_SIZE))); }
    private int ty(double sy) { return Math.max(0,Math.min(height-1,(int)(wy(sy)/GameState.TILE_SIZE))); }
    public void spawn(double px, double py){ spawnX=wx(px);spawnY=wy(py); }
    public Spot add(String id,String name,ObjectType type,double x,double y){
        Spot s = new Spot(id,name,type,wx(x),wy(y)); spots.add(s); return s;
    }
    public Spot spot(String id) {
        for (Spot s:spots) if(s.id.equals(id))return s;
        return null;
    }
    public void carve(double x1,double y1,double x2,double y2){ rectangle(x1,y1,x2,y2,Tile.FLOOR); }
    public void rectangle(double x1,double y1,double x2,double y2,Tile tile) {
        for(int y=ty(y1);y<=ty(y2);y++)for(int x=tx(x1);x<=tx(x2);x++)grid[y][x]=tile;
    }
    public Tile tileAt(double x,double y) {
        if(x<0||y<0)return Tile.WALL;
        int col=(int)(x/GameState.TILE_SIZE),row=(int)(y/GameState.TILE_SIZE);
        if (col<0||row<0||col>=width||row>=height) return Tile.WALL;
        return grid[row][col];
    }
    public boolean isSolid(double x,double y){
        if(floors.isEmpty())return tileAt(x,y)==Tile.WALL||tileAt(x,y)==Tile.VOID_GAP;
        for(var r:solids)if(r.contains(x,y))return true;
        for(var r:floors)if(r.contains(x,y))return false;
        return true;
    }
    /** Low desks block feet, but not a standing character's line of sight. */
    public boolean blocksSight(double x,double y){
        if(floors.isEmpty())return isSolid(x,y);
        for(var r:solids)if(r.contains(x,y)&&!lowFurniture.contains(r))return true;
        for(var r:floors)if(r.contains(x,y))return false;
        return true;
    }
    public boolean clearSight(double x,double y,double tx,double ty){
        int n=Math.max(1,(int)Math.ceil(Math.hypot(tx-x,ty-y)/3));
        for(int i=1;i<n;i++){double t=(double)i/n;if(blocksSight(x+(tx-x)*t,y+(ty-y)*t))return false;}
        return true;
    }
    public boolean canStand(double x,double y) {
        var box=footBox(x,y);
        if(!walkable.contains(box))return false;
        for(var b:solids)if(b.intersects(box))return false;
        return true;
    }
    /** Swept foot collision: no skipping a narrow wall when sprinting. */
    public boolean canMove(double x,double y,double nx,double ny){
        int n=Math.max(1,(int)Math.ceil(Math.hypot(nx-x,ny-y)/3));
        for(int i=1;i<=n;i++){double t=(double)i/n;if(!canStand(x+(nx-x)*t,y+(ny-y)*t))return false;}
        return true;
    }
    // Merge adjacent rooms before checking the entire footprint, including inside corners.
    private final java.awt.geom.Area walkable=new java.awt.geom.Area();
    final List<Rectangle2D.Double> thresholds=new ArrayList<>();
    private void passage(int x,int y,int right,int bottom){
        floor(x,y,right,bottom);
        thresholds.add(rect(x,y,right,bottom));
    }
    public static TileMap buildMap(int id){
        TileMap map=switch(id){case 1->buildMap1();case 2->buildMap2();case 3->buildMap3();default->throw new IllegalArgumentException("Map "+id);};
        for(var floor:map.floors)map.walkable.add(new java.awt.geom.Area(floor));
        return map;
    }
    private static TileMap buildMap1(){
        TileMap m=new TileMap(1,40,30,1448,1086,"D3 – D5: Toán Đại Cương","Giải tích và Đại số","map_d3d5.png");
        // Buildings and hallways follow the illustrated D3–D5 complex (no campus overview).
        m.carve(90,80,585,450);   // D3 classroom
        m.carve(815,70,1360,460); // D5 matrix floor
        m.carve(80,465,1380,655);// through corridor
        m.carve(110,610,395,1010);// spawn hall
        m.carve(1120,600,1400,1000);// exit wing
        m.carve(280,400,405,560); m.carve(1010,405,1240,565);
        m.carve(1040,520,1370,730);m.carve(660,510,1120,630);
        m.rectangle(689,190,773,414,Tile.VOID_GAP);
        m.spawn(242,794);
        m.add("epsilon","Mảnh giới hạn ε",ObjectType.ITEM,260,207);
        m.add("delta","Mảnh giới hạn δ",ObjectType.ITEM,492,376);
        m.add("studentcard","Thẻ sinh viên cổ đại",ObjectType.ITEM,280,610);
        m.add("bread1","Bánh mì que",ObjectType.ITEM,350,760);
        m.add("coffee1","Cà phê đen",ObjectType.ITEM,550,530);
        m.add("locker1","Tủ đồ ẩn nấp",ObjectType.HIDING,120,770);
        m.add("locker2","Tủ đồ D5",ObjectType.HIDING,1260,535);
        m.add("matrix","Bàn cờ ma trận 5×5",ObjectType.EVENT,1070,280);
        m.add("bridge","Hố giới hạn ε–δ",ObjectType.EVENT,704,500);
        m.add("mathBoss","Thầy Giải tích",ObjectType.TEACHER,1120,720);
        m.add("chest1","Rương bí mật",ObjectType.CHEST,150,935);
        m.add("tea1","Trà sữa",ObjectType.ITEM,335,880);
        m.add("exit","Cửa sang C9",ObjectType.GATE,1278,870);
        // Geometry follows the painted interior floor, not the bounding box of each room.
        m.floor(58,175,435,337);m.floor(216,324,294,448);
        m.floor(646,98,1027,337);m.floor(750,323,802,450);
        m.floor(40,440,1020,493);m.floor(40,480,295,728);
        m.floor(840,480,963,630);m.floor(833,625,987,779);
        m.floor(465,101,516,365);m.floor(515,250,593,283);
        m.floor(465,365,504,449);
        m.floor(465,430,517,449);
        m.solid(487,79,512,113);
        m.solid(638,234,670,302);
        m.solid(931,122,954,161);
        m.desk(719,150,759,197);m.desk(838,148,879,196);
        m.desk(721,245,761,293);m.desk(885,293,927,333);
        m.solid(418,326,434,337);
        // Tables, chairs, shelving, benches, plants and lockers have independent footprints.
        m.solid(65,78,123,198);m.desk(110,198,181,240);
        for(int y:new int[]{246,298})for(int x:new int[]{100,181,272,354}){
            m.desk(x,y,x+50,y+20);
            m.desk(x+4,y+19,x+18,y+37);
            m.desk(x+32,y+19,x+46,y+37);
        }
        m.solid(50,214,70,250);m.solid(50,282,70,337);m.solid(416,218,436,326);m.solid(401,195,425,228);
        m.solid(643,97,674,163);m.solid(644,168,670,235);m.solid(967,81,1017,169);m.solid(934,178,1018,251);m.solid(948,269,1018,322);
        m.solid(59,495,119,533);m.solid(125,496,153,533);m.solid(39,543,71,652);m.solid(43,650,60,725);m.solid(76,610,100,645);m.solid(266,528,293,611);m.solid(279,611,295,689);
        m.solid(663,412,724,451);m.solid(68,406,95,451);m.solid(158,411,184,451);m.solid(341,406,374,451);m.solid(529,406,559,451);m.solid(823,405,858,448);m.solid(986,406,1016,450);
        for(int i=0;i<4;i++){int x=871+i*23;m.solid(x,387,x+23,444);m.hide("locker"+(i+1),"Tủ đồ D3–D5 số "+(i+1),x+11,458,x+11,419,false);}
        m.hide("lockerSide","Tủ đồ hành lang",83,585,55,620,false);
        for(int row=0;row<2;row++)for(int col=0;col<4;col++){int x=new int[]{100,181,272,354}[col],y=246+52*row;m.hide("desk"+row+col,"Gầm bàn D3",x-9,y+19,x+25,y+19,true);}
        // Painted teaching boards, wall bases, entrance pillars, and shaft boundaries.
        m.solid(133,78,360,181);m.solid(370,94,422,171);
        
        m.solid(58,335,215,364);m.solid(295,335,435,364);
        m.solid(645,335,748,366);m.solid(804,335,1027,366);
        // Open passages at D3/D5: retain both wall piers, never create a door action.
        m.solid(187,365,211,440);m.solid(297,365,321,440);
        m.solid(727,366,750,440);m.solid(801,366,824,440);
        m.solid(449,170,465,439);m.solid(593,170,620,439);
        m.solid(518,116,577,243);m.solid(518,296,592,364);m.solid(504,298,518,436);
        m.solid(295,493,842,522);m.solid(954,507,976,620);m.solid(838,646,853,757);m.solid(841,716,869,748);m.solid(952,713,987,747);
        m.pos("epsilon",252,212);m.pos("delta",325,289);m.pos("studentcard",265,467);m.pos("coffee1",550,477);m.pos("bridge",490,468);m.pos("matrix",795,280);m.pos("mathBoss",930,569);m.pos("exit",908,718);
        m.spawnX=m.px(182);m.spawnY=m.py(587);
        return m;
    }
    private static TileMap buildMap2(){
        TileMap m=new TileMap(2,48,16,1536,504,"Phòng thí nghiệm C9","Vật lý Đại cương","map_c9.png");
        m.carve(175,70,675,425); // left lab / optical chamber
        m.carve(695,94,900,470); // electric hallway
        m.carve(605,270,955,397); // side connections
        m.carve(915,70,1490,431); // right lab and exit wing
        m.carve(730,45,865,181); // spectral chamber
        m.carve(1300,275,1510,455);
        for (int y: new int[]{226,303,410}) m.rectangle(714,y,864,y+13,Tile.ELECTRIC_TRAP);
        m.spawn(794,370);
        m.add("leftA","Lăng kính trái A",ObjectType.PRISM,320,307);
        m.add("leftB","Lăng kính trái B",ObjectType.PRISM,520,315);
        m.add("rightA","Lăng kính phải A",ObjectType.PRISM,1085,319);
        m.add("rightB","Lăng kính phải B",ObjectType.PRISM,1150,275);
        m.add("spectral","Kho lăng kính phổ quang",ObjectType.EVENT,791,137);
        m.add("bread2","Xôi nóng",ObjectType.ITEM,520,170);
        m.add("coffee2","Cà phê đặc",ObjectType.ITEM,980,190);
        m.add("energy2","Nước tăng lực 247",ObjectType.ITEM,1260,164);
        m.add("physicsBoss","Thầy Vật lý",ObjectType.TEACHER,1320,355);
        m.add("chest2","Rương bí mật",ObjectType.CHEST,230,105);
        m.add("book2","Giáo trình",ObjectType.ITEM,600,115);
        m.add("exit","Cửa sang Thư viện",ObjectType.GATE,1435,365);
        // C9. Narrow crossings are painted from the same rectangles as the walkable floor.
        m.floor(41,250,145,317);m.floor(105,130,145,331);
        m.floor(96,74,346,183);m.floor(340,63,495,150);
        m.floor(490,102,654,138);m.floor(646,64,924,154);
        m.floor(919,85,1047,153);m.floor(952,150,1047,199);
        m.floor(158,204,466,302);m.floor(334,161,466,219);
        m.solid(358,270,468,303);
        m.floor(526,134,618,353);
        m.floor(678,166,914,302);m.floor(932,213,1076,316);
        m.floor(932,312,988,332);
        m.passage(466,220,526,252);m.passage(618,220,678,252);
        m.passage(914,213,932,245);
        m.solid(102,97,129,131);m.solid(130,88,187,130);m.solid(188,104,232,128);
        m.desk(173,132,281,165);
        for(int x:new int[]{187,234,253})m.desk(x,165,x+13,173);
        m.solid(236,74,305,113);m.desk(309,89,341,127);
        m.solid(345,62,359,137);m.solid(359,78,409,137);m.desk(412,84,469,122);
        m.solid(495,124,525,138);m.solid(618,124,648,138);
        m.solid(162,245,178,267);m.solid(890,233,914,256);
        m.solid(427,228,452,254);
        m.solid(501,91,515,111);m.solid(627,90,645,111);m.solid(674,87,695,115);
        m.solid(714,49,800,129);m.solid(806,50,869,137);m.solid(872,63,923,137);
        m.solid(923,68,936,138);m.solid(941,117,956,143);m.desk(975,97,1038,134);
        m.desk(975,145,1047,181);
        for(int x:new int[]{986,1006,1025})m.desk(x,181,x+12,192);
        m.solid(412,178,436,205);m.solid(436,160,465,202);
        m.solid(331,273,354,302);m.solid(249,285,265,302);
        m.solid(683,173,699,204);m.solid(700,173,742,204);m.solid(819,166,857,195);
        m.solid(860,166,875,227);m.solid(699,263,731,294);m.solid(840,274,883,302);
        m.solid(145,183,334,204);m.solid(320,149,334,193);
        m.solid(121,197,145,271);m.solid(110,253,133,273);m.solid(30,241,43,262);
        m.solid(74,242,94,262);m.solid(110,155,126,182);
        m.solid(942,270,966,286);m.solid(972,266,991,286);m.solid(897,278,918,302);
        m.solid(999,213,1076,256);m.solid(999,256,1055,289);m.solid(1062,298,1076,317);
        for(int yy:new int[]{149,221,304})m.trap(528,yy,618,yy+17);
        m.pos("leftA",230,255);m.pos("leftB",230,220);m.pos("rightA",813,242);m.pos("rightB",813,214);
        m.pos("spectral",572,117);m.pos("bread2",297,151);m.pos("coffee2",692,128);m.pos("energy2",881,145);m.pos("book2",449,138);m.pos("chest2",149,156);m.pos("physicsBoss",975,246);m.pos("exit",1036,300);
        m.spawnX=m.px(574);m.spawnY=m.py(268);
        return m;
    }
    private static TileMap buildMap3(){
        TileMap m=new TileMap(3,48,16,1536,504,"Thư viện Tạ Quang Bửu – Tầng 8","Tin đại cương và The Grade Titan","map_library.png");
        m.carve(82,65,1465,470);
        m.spawn(155,370);
        // Exactly two distinct tornadoes in the two bookshelf gaps.
        m.vortex(251,220);m.vortex(330,220);
        m.add("codeWhile","Đoạn mã while",ObjectType.ITEM,300,250);
        m.add("codeIf","Đoạn mã if",ObjectType.ITEM,475,375);
        m.add("codeElse","Đoạn mã else",ObjectType.ITEM,1020,352);
        m.add("secret","Rương bí mật A+",ObjectType.CHEST,220,438);
        m.add("coffee3","Cà phê đen",ObjectType.ITEM,450,180);
        m.add("energy3","Nước tăng lực 247",ObjectType.ITEM,1010,300);
        m.add("tea3","Trà sữa",ObjectType.ITEM,585,210);
        m.add("terminal","Máy chủ trung tâm",ObjectType.TERMINAL,780,186);
        m.add("boss","The Grade Titan",ObjectType.BOSS,1320,162);
        
        
        
        m.add("exit","Cổng Parabol (Cổng ra)",ObjectType.GATE,1320,388);
        // Reference image: 1100 x 361. Walkable regions exclude exterior wall tops.
        m.floor(32,246,86,318);m.passage(83,246,103,259);
        m.floor(70,137,411,319);m.floor(70,102,411,137);
        m.floor(411,165,431,307);m.floor(427,32,690,306);
        m.floor(690,160,714,305);m.floor(708,103,811,305);
        m.floor(811,146,1076,320);
        m.floor(880,305,1010,323);m.floor(914,320,977,348);
        // Left library: every cabinet, tabletop and seat is separately bounded.
        m.solid(76,68,112,136);
        m.solid(312,66,331,137);
        m.solid(425,105,431,164);m.solid(693,105,704,164);
        m.solid(813,105,826,146);
        m.solid(410,161,427,189);
        m.solid(694,160,704,190);
        m.solid(694,283,704,306);
        for(int x:new int[]{123,171,225}){m.desk(x,106,x+40,127);m.desk(x+12,123,x+28,137);}
        m.solid(335,96,391,137);m.solid(297,103,318,126);m.solid(388,67,410,94);
        for(int x:new int[]{108,191,271,353})m.solid(x,150,x+40,213);
        for(int x:new int[]{134,180,294,342}){m.desk(x,237,x+41,256);m.desk(x+12,252,x+29,269);}
        m.solid(125,276,230,319);m.solid(286,278,405,319);
        m.solid(245,282,260,319);m.solid(260,296,274,319);
        m.solid(78,187,99,220);m.solid(104,256,121,287);m.solid(411,264,436,291);
        // Central server room, three consoles, pillar and individual desks.
        m.solid(427,32,690,65);m.solid(428,39,509,117);m.solid(625,39,686,117);m.solid(524,69,596,127);
        for(int x:new int[]{470,543,614})m.solid(x,150,x+40,192);
        m.solid(421,190,445,222);m.solid(675,190,699,223);
        m.solid(439,246,488,307);
        m.desk(580,247,678,264);for(int x:new int[]{597,630,649})m.desk(x,260,x+13,277);
        m.solid(550,282,693,322);
        // Right wing: shelves, reading tables and boss stage.
        m.solid(716,102,794,144);m.solid(797,87,816,119);
        m.solid(722,169,774,213);m.solid(794,170,843,213);
        m.desk(719,247,817,265);for(int x:new int[]{736,765,788})m.desk(x,260,x+14,279);
        m.solid(712,282,830,322);m.solid(832,253,853,285);
        m.solid(1036,162,1076,221);m.solid(1055,239,1077,267);m.solid(1036,272,1059,304);
        // Structural wall strips (including caution-striped partitions).
        m.solid(410,99,427,164);m.solid(694,98,706,163);m.solid(809,83,825,146);
        m.solid(68,228,101,245);m.solid(86,259,101,313);
        m.solid(54,320,84,345);m.solid(104,307,125,345);m.solid(407,306,426,344);
        m.solid(534,306,550,349);m.solid(692,306,712,349);
        m.solid(825,31,881,146);m.solid(878,130,1017,159);m.solid(1028,30,1073,146);
        // Actual Parabol columns in the reference coordinates, not source-image units.
        m.solid(860,195,880,234);m.solid(851,232,878,306);m.solid(858,306,881,347);
        m.solid(1007,195,1029,234);m.solid(1010,232,1036,306);m.solid(1018,306,1039,348);
        m.solid(879,256,894,294);m.solid(997,256,1010,294);
        m.solid(880,321,911,347);m.solid(978,321,1017,347);
        m.pos("codeWhile",171,223);m.pos("codeIf",251,265);m.pos("codeElse",688,230);m.pos("secret",115,245);m.pos("coffee3",302,142);m.pos("energy3",665,225);m.pos("tea3",402,224);m.pos("terminal",560,144);m.pos("boss",945,165);m.pos("exit",946,284);
        m.spawnX=m.px(109);m.spawnY=m.py(230);
        return m;
    }
}

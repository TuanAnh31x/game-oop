package com.bachkhoa.demdaicuong;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Pure puzzle logic, testable without any Java Swing window. */
public final class PuzzleSystems {
    private PuzzleSystems() {}

    public static final class MatrixPuzzle {
        public static final int SIZE = 5;
        public final boolean[][] goals = new boolean[SIZE][SIZE];
        public final List<int[]> blocks = new ArrayList<>();
        public int playerX,playerY;
        public MatrixPuzzle(){ reset(); }
        public void reset(){
            blocks.clear(); blocks.add(new int[]{1,2});blocks.add(new int[]{2,2});blocks.add(new int[]{3,2});
            for(boolean[] row:goals)Arrays.fill(row,false);
            goals[1][1]=true;goals[1][2]=true;goals[1][3]=true;
            playerX=2;playerY=4;
        }
        public boolean move(int dx,int dy){
            int nx=playerX+dx,ny=playerY+dy;
            if(!inside(nx,ny)) return false;
            int bi=blockAt(nx,ny);
            if(bi>=0){
                int bx=nx+dx,by=ny+dy;
                if(!inside(bx,by)||blockAt(bx,by)>=0) return false;
                blocks.get(bi)[0]=bx;blocks.get(bi)[1]=by;
            }
            playerX=nx;playerY=ny;
            return true;
        }
        private boolean inside(int x,int y){return x>=0&&y>=0&&x<SIZE&&y<SIZE;}
        public int blockAt(int x,int y){
            for(int i=0;i<blocks.size();i++)if(blocks.get(i)[0]==x&&blocks.get(i)[1]==y)return i;
            return -1;
        }
        public boolean solved(){for(int[] b:blocks)if(!goals[b[1]][b[0]])return false;return true;}
    }

    public enum ElectricPhase { OFF, WARNING, ACTIVE }
    public static ElectricPhase getElectricTrapPhase(double elapsed) {
        double t=elapsed%3.0;
        return t<1.5?ElectricPhase.OFF:(t<2.2?ElectricPhase.WARNING:ElectricPhase.ACTIVE);
    }
    public enum Dir { UP, DOWN, LEFT, RIGHT }
    public static final class Prism {
        public final int x,y;
        public char orientation;
        public Prism(int x,int y,char orientation){this.x=x;this.y=y;this.orientation=orientation;}
        public void rotate(){orientation=(orientation=='/')?'\\':'/';}
    }
    public static Dir reflect(Dir d,char prism) {
        if(prism=='/') return switch(d){case RIGHT->Dir.UP;case UP->Dir.RIGHT;case LEFT->Dir.DOWN;case DOWN->Dir.LEFT;};
        return switch(d){case RIGHT->Dir.DOWN;case DOWN->Dir.RIGHT;case LEFT->Dir.UP;case UP->Dir.LEFT;};
    }
    public static boolean rayHitsSensor(int ex,int ey,Dir start,List<Prism> prisms,int sensorX,int sensorY){
        int x=ex,y=ey;Dir dir=start;
        Set<String> visited=new HashSet<>();
        for(int i=0;i<150;i++){
            switch(dir){case UP->y--;case DOWN->y++;case LEFT->x--;case RIGHT->x++;}
            if(x<0||y<0||x>=12||y>=8)return false;
            if(x==sensorX&&y==sensorY)return true;
            String k=x+":"+y+":"+dir;if(!visited.add(k))return false;
            for(Prism p:prisms)if(p.x==x&&p.y==y){dir=reflect(dir,p.orientation);break;}
        }
        return false;
    }
    public record Beam(double x1,double y1,double x2,double y2) {}
    public record Trace(List<Beam> beams,boolean hit) {}
    /** Orthogonal optical bench: ideal mirrored prisms, reflection angle equals incidence angle. */
    public static final class LaserPuzzle {
        public final Prism leftA=new Prism(230,255,'\\'),leftB=new Prism(230,220,'\\');
        public final Prism rightA=new Prism(813,242,'/'),rightB=new Prism(813,214,'/');
        public Trace trace(boolean left){
            int x=left?173:902,y=left?255:242,tx=left?438:760,ty=left?220:214;
            int lo=left?152:687,hi=left?464:918,top=left?205:175,bottom=300;
            Dir d=left?Dir.RIGHT:Dir.LEFT;var ps=left?List.of(leftA,leftB):List.of(rightA,rightB);
            List<Beam> out=new ArrayList<>();Set<String> seen=new HashSet<>();
            for(int i=0;i<12;i++){
                int dx=d==Dir.RIGHT?1:d==Dir.LEFT?-1:0,dy=d==Dir.DOWN?1:d==Dir.UP?-1:0;
                int dist=dx>0?hi-x:dx<0?x-lo:dy>0?bottom-y:y-top;
                Prism next=null;boolean hit=false;
                for(Prism q:ps){int vx=q.x-x,vy=q.y-y,k=vx*dx+vy*dy;if(k>0&&vx*dy==vy*dx&&k<dist){dist=k;next=q;}}
                int vx=tx-x,vy=ty-y,k=vx*dx+vy*dy;
                if(k>0&&vx*dy==vy*dx&&k<=dist){dist=k;hit=true;next=null;}
                int nx=x+dx*dist,ny=y+dy*dist;out.add(new Beam(x,y,nx,ny));
                if(hit)return new Trace(out,true);if(next==null)return new Trace(out,false);
                x=nx;y=ny;d=reflect(d,next.orientation);if(!seen.add(x+":"+y+":"+d))break;
            }return new Trace(out,false);
        }
        public boolean leftSolved(){return trace(true).hit();}
        public boolean rightSolved(){return trace(false).hit();}
        public boolean solved(){return leftSolved()&&rightSolved();}
        public Prism get(String id){return switch(id){case "leftA"->leftA;case "leftB"->leftB;case "rightA"->rightA;case "rightB"->rightB;default->throw new IllegalArgumentException(id);};}
    }
    public static boolean validateJavaCodeSequence(List<GameState.CodeFragment> result) {
        return result.equals(List.of(GameState.CodeFragment.WHILE_LOOP,GameState.CodeFragment.IF_BRANCH,GameState.CodeFragment.ELSE_BRANCH));
    }
    public record BossQuestion(String prompt,String[] answers,int correctIndex,String explanation) {}
    public static List<BossQuestion> questions(){
        return List.of(
            new BossQuestion("Giải tích: lim(x→0) sin(x)/x bằng bao nhiêu?",new String[]{"0","1","∞","Không tồn tại"},1,"Giới hạn cơ bản bằng 1."),
            new BossQuestion("Vật lý: tốc độ ánh sáng trong chân không xấp xỉ?",new String[]{"3×10⁶ m/s","3×10⁷ m/s","3×10⁸ m/s","3×10⁹ m/s"},2,"c ≈ 3×10⁸ m/s."),
            new BossQuestion("Java OOP: từ khóa nào tạo một đối tượng?",new String[]{"class","new","static","void"},1,"Dùng new để khởi tạo đối tượng.")
        );
    }
}

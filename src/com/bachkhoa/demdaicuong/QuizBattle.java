package com.bachkhoa.demdaicuong;
import java.util.List;
public final class QuizBattle {
    public boolean hintUsed;
    public int correct,hiddenMask; public double seconds=15;
    public final int mapId;
    public QuizBattle(int mapId){this.mapId=mapId;}
    public int hp(){return Math.max(0,100-20*correct);}
    public boolean defeated(){return correct>=5;}
    public void advance(){correct++;hintUsed=false;seconds=15;hiddenMask=0;}
    public void hideWrong(){int n=0;for(int i=0;i<4&&n<2;i++)if(i!=question().correctIndex()){hiddenMask|=1<<i;n++;}}
    public PuzzleSystems.BossQuestion question(){return bank(mapId).get(Math.min(correct,4));}
    private static PuzzleSystems.BossQuestion q(String t,int i,String... a){return new PuzzleSystems.BossQuestion(t,a,i,a[i]);}
    public static List<PuzzleSystems.BossQuestion> bank(int id){return switch(id){
      case 1->List.of(q("Đạo hàm của x² là gì?",1,"x","2x","2","x³"),q("lim x→0 sin(x)/x bằng bao nhiêu?",1,"0","1","∞","Không tồn tại"),q("Định thức ma trận đơn vị I₂ là?",2,"0","2","1","-1"),q("Tích phân của 2x theo x là?",0,"x² + C","2 + C","x + C","2x² + C"),q("Hạng của ma trận không là?",0,"0","1","2","Không xác định"));
      case 2->List.of(q("Đơn vị của lực trong hệ SI?",0,"Newton","Joule","Watt","Pascal"),q("Tốc độ ánh sáng trong chân không?",2,"3×10⁶ m/s","3×10⁷ m/s","3×10⁸ m/s","3×10⁹ m/s"),q("Công thức định luật Ohm?",1,"U = I/R","U = IR","U = R/I","U = I + R"),q("Gia tốc trọng trường gần mặt đất?",3,"1,6 m/s²","98 m/s²","0,98 m/s²","9,8 m/s²"),q("Động năng của vật là?",2,"mv","mgh","½mv²","mg"));
      default->List.of(q("Giải tích: lim x→0 sin(x)/x?",1,"0","1","∞","Không tồn tại"),q("Vật lý: tốc độ ánh sáng?",2,"3×10⁶ m/s","3×10⁷ m/s","3×10⁸ m/s","3×10⁹ m/s"),q("Java: từ khóa tạo đối tượng?",1,"class","new","static","void"),q("OOP: cơ chế che giấu dữ liệu là?",0,"Đóng gói","Kế thừa","Vòng lặp","Ép kiểu"),q("Java: từ khóa kế thừa lớp?",3,"implements","import","package","extends"));};}
}

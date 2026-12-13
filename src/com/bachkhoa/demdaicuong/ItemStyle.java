package com.bachkhoa.demdaicuong;

import java.awt.*;
import com.bachkhoa.demdaicuong.GameState.Supply;

/** Shared palette for status bars, pickups and inventory. */
record ItemStyle(String image, Color left, Color right) {
    static final Color HP=new Color(200,69,67), SAN=new Color(151,108,188),
            STAMINA=new Color(76,154,96), GOLD=new Color(255,204,68);
    private ItemStyle(String image, Color color){this(image,color,color);}

    static Supply supply(String id){
        return switch(id){
            case "bread1","bread2" -> Supply.BREAD;
            case "coffee1","coffee2","coffee3" -> Supply.COFFEE;
            case "energy2","energy3" -> Supply.ENERGY;
            case "tea1","tea3","chest1" -> Supply.TEA;
            case "book2","chest2" -> Supply.BOOK;
            default -> null;
        };
    }
    static ItemStyle of(Supply item){
        return switch(item){
            case BREAD -> new ItemStyle("item_food.png",HP);
            case COFFEE -> new ItemStyle("item_coffee.png",STAMINA);
            case ENERGY -> new ItemStyle("item_energy.png",SAN,STAMINA);
            case TEA -> new ItemStyle("item_tea.png",SAN);
            case BOOK -> new ItemStyle("item_book.png",new Color(68,157,255));
            case CHEAT -> new ItemStyle("item_cheat.png",new Color(255,134,49));
        };
    }
    static ItemStyle pickup(String id){
        Supply item=supply(id);
        if(item!=null)return of(item);
        return new ItemStyle(switch(id){
            case "epsilon" -> "item_epsilon.png";
            case "delta" -> "item_delta.png";
            case "studentcard" -> "item_student_card.png";
            case "codeWhile","codeIf" -> "item_code_if.png";
            case "codeElse" -> "item_code_else.png";
            default -> "chest.png";
        },GOLD);
    }

    void frame(Graphics2D g,int x,int y,int w,int h,int glow){
        Graphics2D b=(Graphics2D)g.create();
        b.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        b.setColor(new Color(12,17,28,220));
        b.fillRoundRect(x-1,y-1,w+2,h+2,11,11);
        for(int side=0;side<2;side++){
            Graphics2D half=(Graphics2D)b.create();
            Color c=side==0?left:right;
            int split=x+w/2;
            half.clipRect(side==0?x-12:split,y-12,side==0?w/2+12:w-w/2+12,h+24);
            if(glow>0){
                half.setColor(new Color(c.getRed(),c.getGreen(),c.getBlue(),glow));
                half.fillRoundRect(x-6,y-6,w+12,h+12,18,18);
            }
            half.setColor(c);
            half.fillRoundRect(x,y,w,h,9,9);
            half.dispose();
        }
        b.setColor(new Color(30,37,48));
        b.fillRoundRect(x+3,y+3,w-6,h-6,5,5);
        b.dispose();
    }
}

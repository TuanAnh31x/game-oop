package com.bachkhoa.demdaicuong;

import java.util.ArrayList;
import java.util.List;

/** The Titan fires in library world coordinates. No separate arena or player position. */
final class LibraryVolley {
    record Orb(double x,double y,double vx,double vy){}
    final List<Orb> orbs=new ArrayList<>();
    final TileMap map;
    final double sourceX,sourceY,boundary;
    double padX,padY,delay,hitTimer;
    int remaining,number,round;
    java.awt.geom.Line2D.Double beam;
    double beamTime;
    boolean laserDone;
    boolean firing(){return beam!=null&&beamTime>=1.05;}
    private void laser(double dt,GameState s){
        if(beam==null){
            double a=Math.atan2(s.playerY-sourceY,s.playerX-sourceX);
            double dx=Math.cos(a),dy=Math.sin(a);
            double x=sourceX,y=sourceY;
            while(x>=boundary&&x<map.pixelWidth()&&y<map.pixelHeight()){
                if(y>=map.worldY(159)&&map.isSolid(x,y))break;
                x+=dx*2;y+=dy*2;
            }
            beam=new java.awt.geom.Line2D.Double(sourceX,sourceY,x,y);
        }
        beamTime+=dt;
        if(firing()&&hitTimer<=0&&beam.ptSegDist(s.playerX,s.playerY)<=18){
            s.loseHp(12);hitTimer=.85;
        }
        if(beamTime>=1.40){beam=null;laserDone=true;}
    }

    LibraryVolley(TileMap map){
        this.map=map;
        sourceX=map.worldX(945);sourceY=map.worldY(102);
        boundary=map.worldX(831);
        begin(0);
    }
    void begin(int correct){
        round=correct;beam=null;beamTime=0;laserDone=false;
        remaining=12+3*round;
        number=0;delay=.85;hitTimer=0;
        padX=map.worldX(new int[]{904,982,945,904,982}[round]);
        padY=map.worldY(new int[]{203,219,253,225,196}[round]);
    }
    boolean ready(){return remaining==0&&orbs.isEmpty()&&laserDone;}
    boolean onPad(GameState s){
        return ready()&&Math.hypot(s.playerX-padX,s.playerY-padY)<43&&map.clearPath(s.playerX,s.playerY,padX,padY);
    }
    private void fire(GameState s){
        // Alternate a short fan with shots aimed at the current position.
        double angle=Math.atan2(s.playerY-sourceY,s.playerX-sourceX);
        int i=number%6;
        if(i==1||i==2)angle+=i==1?-.26:.26;
        if(i>=3)angle=Math.PI/2+(i-4)*.32;
        double speed=198+round*12;
        orbs.add(new Orb(sourceX,sourceY,Math.cos(angle)*speed,Math.sin(angle)*speed));
        remaining--;number++;
        delay=(number%6==0?.56:.205)-round*.014;
    }
    void tick(double dt,GameState s){
        hitTimer=Math.max(0,hitTimer-dt);
        if(remaining==0&&orbs.isEmpty()&&!laserDone){laser(dt,s);return;}
        if(remaining>0){
            delay-=dt;
            if(delay<=0)fire(s);
        }
        for(int i=orbs.size()-1;i>=0;i--){
            Orb o=orbs.get(i);
            double x=o.x+o.vx*dt,y=o.y+o.vy*dt;
            // Allow shots to leave the painted stage before testing shelves and pillars.
            if(x<boundary||x>map.pixelWidth()||y>map.pixelHeight()||
                    (y>=map.worldY(159)&&map.isSolid(x,y))){
                orbs.remove(i);continue;
            }
            if(Math.hypot(x-s.playerX,y-s.playerY)<=18){
                if(hitTimer<=0){s.loseHp(12);hitTimer=.85;}
                orbs.remove(i);
            }else orbs.set(i,new Orb(x,y,o.vx,o.vy));
        }
    }
}

package com.bachkhoa.demdaicuong;

import java.util.ArrayList;
import java.util.List;

/** Abstract base + subclass overrides: concrete inheritance and polymorphism for OOP assessment. */
public final class EnemyAndBossAI {
    private EnemyAndBossAI() {}
    public enum EnemyKind { GUARD, PROCTOR, F_PHANTOM }
    public enum AlertState { PATROL, SUSPICIOUS, CHASE, SEARCH }

    public static abstract class Enemy {
        public final EnemyKind kind;
        public double x,y,angle,speed,attackCooldown,windup,phaseAngle;
        public AlertState alertState=AlertState.PATROL;
        private final List<double[]> waypoints=new ArrayList<>();
        private int waypointIndex;
        protected Enemy(EnemyKind kind,double x,double y,double speed){
            this.kind=kind;this.x=x;this.y=y;this.speed=speed;
        }
        public void patrol(double x1,double y1,double x2,double y2){
            waypoints.add(new double[]{x1,y1});waypoints.add(new double[]{x2,y2});
            if(Math.hypot(x-x1,y-y1)<10){waypointIndex=1;angle=Math.atan2(y2-y,x2-x);}
        }
        /** Polymorphic behavior for enemy detection. */
        protected abstract boolean detects(GameState gs,double distance,double playerAngle);
        /** Polymorphic behavior for enemy damage and item theft. */
        protected abstract void attack(GameState gs);
        protected void chase(GameState gs,TileMap map,double dt){
            walkTo(gs.playerX,gs.playerY,speed*1.3,dt,map);
        }
        private double lastX,lastY,searchTime;
        public final void update(double dt,GameState gs,TileMap map){
            attackCooldown=Math.max(0,attackCooldown-dt);
            double dx=gs.playerX-x,dy=gs.playerY-y,dist=Math.hypot(dx,dy);
            boolean clear=lineOfSight(map,gs.playerX,gs.playerY);
            boolean spotted=!gs.isHiding && (kind==EnemyKind.F_PHANTOM ? clear && (detects(gs,dist,Math.atan2(dy,dx)) || (alertState==AlertState.CHASE&&dist<260)) : inFlashlight(map,gs.playerX,gs.playerY));
            boolean heard=!gs.isHiding&&gs.running&&dist<140&&clear;
            if(spotted){lastX=gs.playerX;lastY=gs.playerY;alertState=AlertState.CHASE;}
            else if(alertState==AlertState.CHASE){alertState=AlertState.SEARCH;searchTime=2.5;}
            else if(heard&&alertState==AlertState.PATROL){lastX=gs.playerX;lastY=gs.playerY;alertState=AlertState.SUSPICIOUS;searchTime=2;}
            switch(alertState){
                case CHASE -> chase(gs,map,dt);
                case SUSPICIOUS, SEARCH -> {searchTime-=dt;walkTo(lastX,lastY,speed*.85,dt,map);if(searchTime<=0)alertState=AlertState.PATROL;}
                case PATROL -> {if(!waypoints.isEmpty()){double[] t=waypoints.get(waypointIndex);if(walkTo(t[0],t[1],speed*.70,dt,map))waypointIndex=(waypointIndex+1)%waypoints.size();}}
            }
            if(!gs.isHiding&&clear&&dist<39&&attackCooldown==0){attack(gs);attackCooldown=2.2;}
        }
        // Both the AI and the pixel flashlight use these exact angular/range limits.
        public double lightRange(){return 205;}
        public double lightSpread(){return kind==EnemyKind.PROCTOR?.90:.72;}
        public boolean inLightCone(double px,double py){
            double dx=px-x,dy=py-y,dist=Math.hypot(dx,dy);
            if(dist>=lightRange())return false;
            double a=Math.atan2(dy,dx)-angle;
            return dist<1 || Math.abs(Math.atan2(Math.sin(a),Math.cos(a)))<lightSpread();
        }
        public boolean inFlashlight(TileMap map,double px,double py){
            return inLightCone(px,py)&&!map.blocksSight(px,py)&&lineOfSight(map,px,py);
        }
        public boolean lineOfSight(TileMap map,double px,double py){
            return map.clearSight(x,y,px,py);
        }
        protected final boolean walkTo(double px,double py,double spd,double dt,TileMap map){
            double dx=px-x,dy=py-y,dist=Math.hypot(dx,dy);
            if(dist<10)return true;
            angle=Math.atan2(dy,dx);
            double nx=x+dx/dist*spd*dt,ny=y+dy/dist*spd*dt;
            if(map.canMove(x,y,nx,y))x=nx;
            if(map.canMove(x,y,x,ny))y=ny;
            return false;
        }
    }
    public static final class Guard extends Enemy {
        public Guard(double x,double y,double speed){super(EnemyKind.GUARD,x,y,speed);}
        @Override protected boolean detects(GameState gs,double distance,double playerAngle){return distance<205&&Math.abs(Math.atan2(Math.sin(playerAngle-angle),Math.cos(playerAngle-angle)))<.72;}
        @Override protected void attack(GameState gs){gs.takeDamage(14);}
    }
    public static final class Proctor extends Enemy {
        public Proctor(double x,double y,double speed){super(EnemyKind.PROCTOR,x,y,speed);}
        @Override protected boolean detects(GameState gs,double distance,double playerAngle){
            double diff=Math.abs(Math.atan2(Math.sin(playerAngle-angle),Math.cos(playerAngle-angle)));
            return distance<205 && diff<.90;
        }
        @Override protected void attack(GameState gs){gs.takeDamage(16);}
    }
    public static final class Phantom extends Enemy {
        public Phantom(double x,double y,double speed){super(EnemyKind.F_PHANTOM,x,y,speed);}
        @Override protected boolean detects(GameState gs,double distance,double angle){return distance<240;}
        @Override protected void chase(GameState gs,TileMap map,double dt){
            phaseAngle+=dt*4;
            double tx=gs.playerX+Math.sin(phaseAngle)*35,ty=gs.playerY+Math.cos(phaseAngle)*35;
            walkTo(tx,ty,speed*1.25,dt,map);
        }
        @Override protected void attack(GameState gs){
            gs.takeDamage(21);
            if(gs.nuoc247>0)gs.nuoc247--;
            else if(gs.caPheDen>0)gs.caPheDen--;
            else if(gs.banhMiQue>0)gs.banhMiQue--;
        }
    }
    public static final class GradeTitanBoss {
        public boolean engaged,sealed;
        public int phase=1;
        public double attackTimer=1.45;
        public final List<Projectile> spells=new ArrayList<>();
        public void update(double dt,GameState gs,TileMap map){
            if(!engaged||sealed)return;
            attackTimer-=dt;
            if(attackTimer<=0){
                attackTimer=Math.max(.48,1.38-phase*.22);
                double x=map.wx(1325),y=map.wy(164);
                double a=Math.atan2(gs.playerY-y,gs.playerX-x);
                for(int i=-1;i<=1;i++)spells.add(new Projectile(x,y,Math.cos(a+i*.26)*215,Math.sin(a+i*.26)*215));
            }
            for(int i=spells.size()-1;i>=0;i--){
                Projectile p=spells.get(i);p.x+=p.dx*dt;p.y+=p.dy*dt;p.ttl-=dt;
                if(Math.hypot(p.x-gs.playerX,p.y-gs.playerY)<27){if(gs.invulnerableFor<=0){gs.loseHp(12);gs.invulnerableFor=1.25;}spells.remove(i);}
                else if(p.ttl<=0||map.isSolid(p.x,p.y))spells.remove(i);
            }
        }
        public void correctAnswer(){phase++;if(phase>3){sealed=true;spells.clear();}}
    }
    public static final class Projectile {
        public double x,y,dx,dy,ttl=4;
        public Projectile(double x,double y,double dx,double dy){this.x=x;this.y=y;this.dx=dx;this.dy=dy;}
    }
}

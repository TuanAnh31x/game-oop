package com.bachkhoa.demdaicuong;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

/** Caches the pixel art. Paths work both when launched in a folder and inside an executable JAR. */
public final class ArtAssets {
    public static final int HUMAN_WIDTH=44, HUMAN_HEIGHT=58;
    private final Map<String,BufferedImage> images=new HashMap<>();
    private final Map<String,BufferedImage> scaledMaps=new HashMap<>();
    public BufferedImage get(String filename){
        if(images.containsKey(filename))return images.get(filename);
        BufferedImage result=null;
        try {
            InputStream in=getClass().getResourceAsStream("/assets/"+filename);
            if(in!=null){try(in){result=ImageIO.read(in);}}
            if(result==null){Path p=Path.of("assets",filename);if(Files.exists(p))result=ImageIO.read(p.toFile());}
        }catch(IOException e){System.err.println("Unable to read asset " + filename+": "+e.getMessage());}
        images.put(filename,result);
        return result;
    }
    public void draw(Graphics2D g,String file,int x,int y,int w,int h){
        BufferedImage img=get(file);
        if(img==null)return;
        Object old=g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.drawImage(img,x,y,w,h,null);
        if(old!=null)g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,old);
    }
    /** Pre-scale painted maps only once; the camera clips to the visible region every frame. */
    public void drawMap(Graphics2D g,TileMap map) {
        String key=map.asset+":"+map.pixelWidth()+"x"+map.pixelHeight();
        BufferedImage scaled=scaledMaps.get(key);
        if(scaled==null){
            BufferedImage original=get(map.asset);
            if(original==null)return;
            scaled=new BufferedImage(map.pixelWidth(),map.pixelHeight(),BufferedImage.TYPE_INT_RGB);
            Graphics2D buffer=scaled.createGraphics();
            buffer.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            buffer.drawImage(original,0,0,map.pixelWidth(),map.pixelHeight(),null);
            // Draw the connecting walkways over the old painted wall sections.
            for(var r:map.thresholds){
                int x=(int)Math.round(r.x),y=(int)Math.round(r.y);
                int w=(int)Math.round(r.width),h=(int)Math.round(r.height);
                buffer.setColor(new java.awt.Color(0x493747));
                buffer.fillRect(x,y-3,w,h+6);
                buffer.setColor(new java.awt.Color(0xb69a92));
                buffer.fillRect(x,y,w,h);
                for(int j=0;j<h;j+=12){
                    buffer.setColor(new java.awt.Color(0x92797c));
                    buffer.drawLine(x,y+j,x+w-1,y+j);
                    buffer.setColor(new java.awt.Color(0xd5b5a6));
                    buffer.drawLine(x,y+j+1,x+w-1,y+j+1);
                }
                buffer.setColor(new java.awt.Color(0xffce64));
                for(int j=0;j<w;j+=12){
                    buffer.fillRect(x+j,y-3,Math.min(6,w-j),3);
                    buffer.fillRect(x+j,y+h,Math.min(6,w-j),3);
                }
            }
            buffer.dispose();
            scaledMaps.put(key,scaled);
        }
        g.drawImage(scaled,0,0,null);
    }
    public void drawHuman(Graphics2D g,String file,int centerX,int footY){
        draw(g,file,centerX-HUMAN_WIDTH/2,footY-HUMAN_HEIGHT,HUMAN_WIDTH,HUMAN_HEIGHT);
    }
    public void drawPlayer(Graphics2D g,GameState.Facing facing,int frame,int centerX,int footY) {
        String dir=facing==GameState.Facing.UP?"up":
                   facing==GameState.Facing.DOWN?"down":"left";
        BufferedImage img=get("player_"+dir+"_"+(frame%4)+".png");
        if(img==null)return;
        boolean flip=facing==GameState.Facing.RIGHT;
        int left=centerX-HUMAN_WIDTH/2,top=footY-HUMAN_HEIGHT;
        g.drawImage(img,flip?left+HUMAN_WIDTH:left,top,flip?-HUMAN_WIDTH:HUMAN_WIDTH,HUMAN_HEIGHT,null);
    }
}

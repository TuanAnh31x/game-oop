package com.bachkhoa.demdaicuong;

import java.io.*;
import java.util.concurrent.ThreadLocalRandom;
import javax.sound.sampled.*;

public final class Footsteps {
    private final Clip[] clips=new Clip[6];
    private final boolean[] attempted=new boolean[6];
    private final int[] last={-1,-1};

    static AudioInputStream sample(int index) throws IOException, UnsupportedAudioFileException {
        String path="assets/step"+(index==0?"":index)+".wav";
        InputStream input=Footsteps.class.getResourceAsStream("/"+path);
        if(input==null)input=new FileInputStream(path);
        var buffer=new BufferedInputStream(input);
        try{return AudioSystem.getAudioInputStream(buffer);}
        catch(IOException|UnsupportedAudioFileException ex){buffer.close();throw ex;}
    }

    int next(boolean running){
        int mode=running?1:0;
        int variant=ThreadLocalRandom.current().nextInt(last[mode]<0?3:2);
        if(last[mode]>=0&&variant>=last[mode])variant++;
        last[mode]=variant;
        return mode*3+variant;
    }

    public void play(boolean running){
        int index=next(running);
        if(!attempted[index]){
            attempted[index]=true;
            try(var stream=sample(index)){
                clips[index]=AudioSystem.getClip();
                clips[index].open(stream);
            }catch(IOException|UnsupportedAudioFileException|LineUnavailableException|IllegalArgumentException|SecurityException ex){
                if(clips[index]!=null)clips[index].close();
                clips[index]=null;
            }
        }
        Clip clip=clips[index];
        if(clip!=null&&!clip.isRunning()){
            clip.setFramePosition(0);
            clip.start();
        }
    }

    public void close(){
        for(Clip clip:clips)if(clip!=null)clip.close();
    }
}

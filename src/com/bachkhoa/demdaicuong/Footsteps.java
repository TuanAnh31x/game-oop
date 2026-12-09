package com.bachkhoa.demdaicuong;
import javax.sound.sampled.*;
import java.io.*;
public final class Footsteps {
    private Clip clip; private boolean attempted;
    public void play(){try{if(!attempted){attempted=true;var in=Footsteps.class.getResourceAsStream("/assets/step.wav");if(in==null)in=new FileInputStream("assets/step.wav");try(var a=AudioSystem.getAudioInputStream(new BufferedInputStream(in))){clip=AudioSystem.getClip();clip.open(a);}}if(clip!=null){clip.stop();clip.setFramePosition(0);clip.start();}}catch(Exception ignored){clip=null;}}
    public void close(){if(clip!=null){clip.close();clip=null;}}
}

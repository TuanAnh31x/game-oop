package com.bachkhoa.demdaicuong;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Dimension;
import java.awt.Toolkit;

/** Windows entry point: no Unity, JavaFX or third-party game engine required. */
public final class Main {
    private Main(){}
    public static void main(String[] args){
        SwingUtilities.invokeLater(()->{
            try{UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());}
            catch(Exception ignored){}
            JFrame frame=new JFrame("Bách Khoa Ký Sự – Vượt Ải Đại Cương | Java OOP HUST");
            GamePanel game=new GamePanel();
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            Dimension screen=Toolkit.getDefaultToolkit().getScreenSize();
            double scale=Math.min(1.0,Math.min((screen.width-80.0)/GamePanel.VIEW_W,(screen.height-105.0)/GamePanel.VIEW_H));
            game.setPreferredSize(new Dimension((int)(GamePanel.VIEW_W*scale),(int)(GamePanel.VIEW_H*scale)));
            frame.setContentPane(game);frame.pack();
            frame.setLocationRelativeTo(null);frame.setVisible(true);game.startGameThread();
        });
    }
}

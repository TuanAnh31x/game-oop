package com.bachkhoa.demdaicuong;

import java.util.EnumSet;
import java.util.Set;

/** Shared run state: kept separate from the graphical view for OOP and testing. */
public final class GameState {
    public static final int TILE_SIZE = 48;
    public static final double MAX_TIME_SECONDS = 30 * 60.0;

    public enum Screen { TITLE, PLAYING, PAUSED, MATRIX_PUZZLE, CODE_PUZZLE, TEACHER, DODGE, BOSS_QUESTION, GAME_OVER }
    public enum EndingType { NONE, BAD_SAN, BAD_HP, BAD_TIME, RETAKE, TRAPPED, NORMAL, TRUE_ENDING }
    public enum CodeFragment { WHILE_LOOP, IF_BRANCH, ELSE_BRANCH }
    public enum Facing { DOWN, LEFT, UP, RIGHT }

    public Screen screen = Screen.TITLE;
    public EndingType ending = EndingType.NONE;
    public int currentMapId = 1;
    public double playerX, playerY;
    public Facing facing = Facing.DOWN;
    public boolean isHiding = false;
    public double hp = 100, san = 100, stamina = 100;
    public boolean running, mathBossDefeated, physicsBossDefeated;
    public int milkTea, textbook;
    public enum Supply { BREAD, COFFEE, ENERGY, TEA, BOOK, CHEAT }
    public int count(Supply s){return switch(s){case BREAD->banhMiQue;case COFFEE->caPheDen;case ENERGY->nuoc247;case TEA->milkTea;case BOOK->textbook;case CHEAT->kepPhao;};}
    public int inventorySize(){int n=0;for(Supply s:Supply.values())n+=count(s);return n;}
    public boolean addSupply(Supply s){if(inventorySize()>=6)return false;switch(s){case BREAD->banhMiQue++;case COFFEE->caPheDen++;case ENERGY->nuoc247++;case TEA->milkTea++;case BOOK->textbook++;case CHEAT->kepPhao++;}return true;}
    public Supply supplyAt(int index){for(Supply s:Supply.values()){if(index<count(s))return s;index-=count(s);}return null;}
    public void loseHp(double n){hp=Math.max(0,hp-n);}
    public boolean useTea(){if(milkTea==0||san>=100)return false;milkTea--;san=Math.min(100,san+20);return true;}
    public double timeRemaining = MAX_TIME_SECONDS;
    public double elapsedSeconds, invulnerableFor, speedBoostTimer;
    public int banhMiQue = 1, caPheDen = 1, nuoc247 = 0, kepPhao = 1;
    public int energyDrinksUsed = 0;
    public boolean hasStudentCard, hasEpsilon, hasDelta, hasDeterminantSeal;
    public boolean hasSpectrumPrism, hasAncientRam, hasSecretExamKey;
    public boolean matrixSolved, codeSolved, laserSolved, bossSealed, fogChasing;
    public final Set<CodeFragment> collectedCode = EnumSet.noneOf(CodeFragment.class);

    public boolean useBanhMiQue() {
        if (banhMiQue == 0 || hp >= 100) return false;
        banhMiQue--;
        hp = Math.min(100, hp + 25);
        return true;
    }
    public boolean useCaPheDen() {
        if (caPheDen == 0 || stamina >= 100) return false;
        caPheDen--;
        stamina = Math.min(100, stamina + 30);
        return true;
    }
    public boolean useNuoc247() {
        if (nuoc247 == 0) return false;
        nuoc247--; energyDrinksUsed++;
        san = Math.min(100, san + 25);
        stamina = Math.min(100, stamina + 50);
        speedBoostTimer = 6;
        return true;
    }
    public void takeDamage(double amount) {
        if (invulnerableFor <= 0) {
            san = Math.max(0, san - amount);
            invulnerableFor = 1.25;
        }
    }
    public boolean hasAllRelics() {
        return hasDeterminantSeal && hasSpectrumPrism && hasAncientRam;
    }
    public EndingType evaluateEnding(boolean passedParabolicGate) {
        if (hp <= 0) return EndingType.BAD_HP;
        if (san <= 0) return EndingType.BAD_SAN;
        if (timeRemaining <= 0) return EndingType.BAD_TIME;
        if (passedParabolicGate && bossSealed) return hasSecretExamKey ? EndingType.TRUE_ENDING : EndingType.NORMAL;
        return EndingType.NONE;
    }
    public String formatClock() {
        int sec = (int)Math.ceil(Math.max(0, timeRemaining));
        return String.format("%02d:%02d", sec/60, sec%60);
    }
}

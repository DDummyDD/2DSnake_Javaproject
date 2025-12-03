package Snakegame;

import java.awt.event.KeyEvent;
import java.util.Arrays;

public class Snake {

    public enum Dir { UP, DOWN, LEFT, RIGHT }

    private final int dot;         
    private final int maxLen = 1000;

    private final int[] x = new int[maxLen];
    private final int[] y = new int[maxLen];
    private int length;
    private Dir dir = Dir.RIGHT;
    private Dir queuedDir = Dir.DOWN  ;  

    public Snake(int dotSize) {           
        this.dot = dotSize;
        
        length = 3;
        int startX = dot * 5;
        int startY = dot * 5;
        for (int i = 0; i < length; i++) {
            x[i] = startX - i * dot;
            y[i] = startY;
        }
    }

    public void move() {
       
        dir = queuedDir;

        for (int i = length - 1; i > 0; i--) {
            x[i] = x[i - 1];
            y[i] = y[i - 1];
        }

        switch (dir) {
            case UP -> y[0] -= dot;
            case DOWN -> y[0] += dot;
            case LEFT -> x[0] -= dot;
            case RIGHT -> x[0] += dot;
        }
    }

    public void grow() {
        if (length < maxLen) {
            x[length] = x[length - 1];
            y[length] = y[length - 1];
            length++;
        }
    }

    public boolean checkSelfCollision() {
        for (int i = 1; i < length; i++) {
            if (x[0] == x[i] && y[0] == y[i]) return true;
        }
        return false;
    }

    public void changeDirection(int keyCode) {
        
        if (keyCode == KeyEvent.VK_LEFT && dir != Dir.RIGHT) queuedDir = Dir.LEFT;
        else if (keyCode == KeyEvent.VK_RIGHT && dir != Dir.LEFT) queuedDir = Dir.RIGHT;
        else if (keyCode == KeyEvent.VK_UP && dir != Dir.DOWN) queuedDir = Dir.UP;
        else if (keyCode == KeyEvent.VK_DOWN && dir != Dir.UP) queuedDir = Dir.DOWN;
    }


    public int getLength() { return length; }
    public int getX(int i) { return x[i]; }
    public int getY(int i) { return y[i]; }
    public int getHeadX() { return x[0]; }
    public int getHeadY() { return y[0]; }
    public Dir getDir() { return dir; }

    
    public int[] getAllXs() { return Arrays.copyOf(x, length); }
    public int[] getAllYs() { return Arrays.copyOf(y, length); }
}

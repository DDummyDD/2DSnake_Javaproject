package Snakegame;

import java.util.Random;

public class Food {

    private final int dot;
    private final int maxW;
    private final int maxH;
    private final Random rnd = new Random();

    private int x, y;

    public Food(int dotSize, int boardW, int boardH) {   
        this.dot = dotSize;
        this.maxW = boardW;
        this.maxH = boardH;
        relocate(null, null, 0);
    }

    public void relocate(int[] snakeXs, int[] snakeYs, int snakeLen) {
      
        int cols = maxW / dot;
        int rows = maxH / dot;

        retry:
        while (true) {
            int cx = rnd.nextInt(cols);
            int cy = rnd.nextInt(rows);

            int nx = cx * dot;
            int ny = cy * dot;

           
            if (snakeXs != null && snakeYs != null) {
                for (int i = 0; i < snakeLen; i++) {
                    if (snakeXs[i] == nx && snakeYs[i] == ny) continue retry;
                }
            }

            this.x = nx;
            this.y = ny;
            return;
        }
    }

   
    public void relocate() {
        relocate(null, null, 0);
    }

    public int getX() { return x; }
    public int getY() { return y; }
}

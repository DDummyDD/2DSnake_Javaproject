package Snakegame;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class GamePanel extends JPanel implements ActionListener {

    
    private final int B_WIDTH = 962;
    private final int B_HEIGHT = 500;
    private final int DOT_SIZE = 26;
    private final int DELAY = 180;
    private final int BODY_SIZE_ONE = 26;
    private final int APPLE_SIZE_ONE = 40;

    
    private enum GameState { MENU, PLAYING, PAUSED, GAME_OVER }
    private GameState state = GameState.MENU;

    private Snake snake;
    private Food food;
    private Timer timer;
    private boolean inGame = true;
    private int score = 0;

    
    private Image apple, background;
    private Image bodyH, bodyV;
    private Image headUp, headDown, headLeft, headRight;

    
    private JButton startBtn, resumeBtn, quitBtn;

    public GamePanel() {
        initPanel();
    }

    private void initPanel() {
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
        setPreferredSize(new Dimension(B_WIDTH, B_HEIGHT));
        setBackground(Color.black);
        setLayout(null); 

        addKeyListener(new TAdapter());
        loadImages();
        buildUI();

       
        timer = new Timer(DELAY, this);
    }

    
    private void buildUI() {
        startBtn = new JButton("Start Game");
        startBtn.setFont(new Font("Helvetica", Font.BOLD, 22));
        startBtn.setFocusPainted(false);
        startBtn.setBounds(B_WIDTH/2 - 130, B_HEIGHT/2 - 30, 260, 60);
        startBtn.addActionListener(e -> startGame());
        add(startBtn);

        resumeBtn = new JButton("Resume");
        resumeBtn.setFont(new Font("Helvetica", Font.BOLD, 18));
        resumeBtn.setFocusPainted(false);
        resumeBtn.setVisible(false);
        resumeBtn.setBounds(B_WIDTH/2 - 100, B_HEIGHT/2 - 10, 200, 40);
        resumeBtn.addActionListener(e -> resumeGame());
        add(resumeBtn);

        quitBtn = new JButton("Back to Menu");
        quitBtn.setFont(new Font("Helvetica", Font.BOLD, 16));
        quitBtn.setFocusPainted(false);
        quitBtn.setVisible(false);
        quitBtn.setBounds(B_WIDTH/2 - 100, B_HEIGHT/2 + 40, 200, 36);
        quitBtn.addActionListener(e -> goToMenu());
        add(quitBtn);
    }

    private void loadImages() {
        background = new ImageIcon("src/assets/background.png").getImage();
        apple      = new ImageIcon("src/assets/apple.png").getImage();

        headUp     = new ImageIcon("src/assets/headup.png").getImage();
        headDown   = new ImageIcon("src/assets/headdown.png").getImage();
        headLeft   = new ImageIcon("src/assets/headleft.png").getImage();
        headRight  = new ImageIcon("src/assets/headright.png").getImage();

        bodyH      = new ImageIcon("src/assets/bodyslide.png").getImage();
        bodyV      = new ImageIcon("src/assets/bodyvertical.png").getImage();
    }

   
    private void initGame() {
        snake = new Snake(DOT_SIZE);
        food  = new Food(DOT_SIZE, B_WIDTH, B_HEIGHT);
        inGame = true;
        score = 0;
        requestFocusInWindow();
    }

    private void startGame() {
        initGame();
        state = GameState.PLAYING;
        startBtn.setVisible(false);
        resumeBtn.setVisible(false);
        quitBtn.setVisible(false);
        timer.start();
        repaint();
    }

    private void pauseGame() {
        if (state != GameState.PLAYING) return;
        state = GameState.PAUSED;
        timer.stop();
        resumeBtn.setVisible(true);
        quitBtn.setVisible(true);
        repaint();
    }

    private void resumeGame() {
        if (state != GameState.PAUSED) return;
        state = GameState.PLAYING;
        timer.start();
        resumeBtn.setVisible(false);
        quitBtn.setVisible(false);
        repaint();
    }

    private void goToMenu() {
        timer.stop();
        state = GameState.MENU;
        startBtn.setVisible(true);
        resumeBtn.setVisible(false);
        quitBtn.setVisible(false);
        repaint();
    }

    private void endGame() {
        timer.stop();
        inGame = false;
        state = GameState.GAME_OVER;
        resumeBtn.setVisible(false);
        quitBtn.setVisible(true);
        repaint();
    }

    private void restartFromGameOver() {
        startGame(); 
    }

    
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                            RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        
        g2.drawImage(background, 0, 0, B_WIDTH, B_HEIGHT, this);

        switch (state) {
            case MENU -> drawMenu(g2);
            case PLAYING, PAUSED -> {
                drawWorld(g2);
                if (state == GameState.PAUSED) drawPauseOverlay(g2);
            }
            case GAME_OVER -> {
                drawWorld(g2);
                gameOver(g2);
            }
        }
        g2.dispose();
    }

    private void drawMenu(Graphics2D g2) {
        String title = "SNAKE GAME PROJECT";
        g2.setColor(new Color(0,0,0,180));
        g2.fillRect(0, 0, B_WIDTH, B_HEIGHT);
        g2.setColor(Color.white);
        g2.setFont(new Font("Helvetica", Font.BOLD, 42));
        int tw = g2.getFontMetrics().stringWidth(title);
        g2.drawString(title, (B_WIDTH - tw)/2, B_HEIGHT/2 - 80);

        g2.setFont(new Font("Helvetica", Font.PLAIN, 16));
        g2.drawString("Space/Enter to Start • P to Pause • R to Restart", B_WIDTH/2 - 180, B_HEIGHT/2 + 50);
        g2.drawString("SAI THIHA AUNG (6736501)", B_WIDTH/2 - 180, B_HEIGHT/2 +100);
        g2.drawString("Sa Min Thant (6736577)", B_WIDTH/2 - 180, B_HEIGHT/2 + 120);
        g2.drawString("Nay Lin (6736575)", B_WIDTH/2 - 180, B_HEIGHT/2 + 140);
        startBtn.setVisible(true);
    }

    private void drawPauseOverlay(Graphics2D g2) {
        g2.setColor(new Color(0,0,0,140));
        g2.fillRect(0, 0, B_WIDTH, B_HEIGHT);
        g2.setColor(Color.white);
        g2.setFont(new Font("Helvetica", Font.BOLD, 28));
        String msg = "Paused (P to resume)";
        int w = g2.getFontMetrics().stringWidth(msg);
        g2.drawString(msg, (B_WIDTH - w)/2, B_HEIGHT/2 - 40);

        
        resumeBtn.setVisible(true);
        quitBtn.setVisible(true);
    }

    private void drawWorld(Graphics2D g2) {
        final int BODY_SIZE  = BODY_SIZE_ONE;
        final int HEAD_SIZE  = (int) (DOT_SIZE * 1.45);
        final int APPLE_SIZE = APPLE_SIZE_ONE;

        
        g2.drawImage(apple, food.getX(), food.getY(), APPLE_SIZE, APPLE_SIZE, this);

        
        for (int i = 0; i < snake.getLength(); i++) {
            if (i == 0) {
                Image h = switch (snake.getDir()) {
                    case UP    -> headUp;
                    case DOWN  -> headDown;
                    case LEFT  -> headLeft;
                    case RIGHT -> headRight;
                };
                int hx = snake.getX(i) - (HEAD_SIZE - DOT_SIZE) / 2;
                int hy = snake.getY(i) - (HEAD_SIZE - DOT_SIZE) / 2;
                g2.drawImage(h, hx, hy, HEAD_SIZE, HEAD_SIZE, this);
            } else {
                Image seg = isHorizontal(i) ? bodyH : bodyV;
                g2.drawImage(seg, snake.getX(i), snake.getY(i), BODY_SIZE, BODY_SIZE, this);
            }
        }

       
        g2.setColor(Color.white);
        g2.setFont(new Font("Helvetica", Font.BOLD, 16));
        g2.drawString("Score: " + score, 10, 22);
        Toolkit.getDefaultToolkit().sync();
    }

    private boolean isHorizontal(int i) {
        int xCur = snake.getX(i), yCur = snake.getY(i);
        int xPrev = snake.getX(i - 1), yPrev = snake.getY(i - 1);
        if (i == snake.getLength() - 1) return yCur == yPrev;
        int xNext = snake.getX(i + 1), yNext = snake.getY(i + 1);
        return (yPrev == yNext);
    }

    private void gameOver(Graphics g) {
        String msg = "Game Over";
        String finalScore = "Final Score: " + score;
        String restartMsg = "Press R to Restart • Esc to Menu";
        Font small = new Font("Helvetica", Font.BOLD, 18);
        FontMetrics metr = getFontMetrics(small);

        g.setColor(new Color(0,0,0,160));
        g.fillRect(0,0,B_WIDTH,B_HEIGHT);
        g.setColor(Color.white);
        g.setFont(small);
        g.drawString(msg, (B_WIDTH - metr.stringWidth(msg)) / 2, B_HEIGHT / 2 - 30);
        g.drawString(finalScore, (B_WIDTH - metr.stringWidth(finalScore)) / 2, B_HEIGHT / 2);
        g.drawString(restartMsg, (B_WIDTH - metr.stringWidth(restartMsg)) / 2, B_HEIGHT / 2 + 30);

        quitBtn.setVisible(true);
        quitBtn.setBounds(B_WIDTH/2 - 100, B_HEIGHT/2 + 60, 200, 36);
    }

    
    private void checkApple() {
        if (snake.getHeadX() == food.getX() && snake.getHeadY() == food.getY()) {
            snake.grow();
            food.relocate(snake.getAllXs(), snake.getAllYs(), snake.getLength());
            score += 2;
        }
    }

    private void checkCollision() {
        boolean out =
            snake.getHeadX() >= B_WIDTH || snake.getHeadX() < 0 ||
            snake.getHeadY() >= B_HEIGHT || snake.getHeadY() < 0;

        if (out || snake.checkSelfCollision()) {
            endGame();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (state == GameState.PLAYING) {
            checkApple();
            checkCollision();
            snake.move();
        }
        repaint();
    }

    private class TAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            int code = e.getKeyCode();

            switch (state) {
                case MENU -> {
                    if (code == KeyEvent.VK_SPACE || code == KeyEvent.VK_ENTER) startGame();
                }
                case PLAYING -> {
                    if (code == KeyEvent.VK_P || code == KeyEvent.VK_ESCAPE) { pauseGame(); return; }
                    snake.changeDirection(code);
                    if (code == KeyEvent.VK_R) startGame(); // quick restart
                }
                case PAUSED -> {
                    if (code == KeyEvent.VK_P || code == KeyEvent.VK_ESCAPE) resumeGame();
                    if (code == KeyEvent.VK_R) startGame();
                }
                case GAME_OVER -> {
                    if (code == KeyEvent.VK_R || code == KeyEvent.VK_ENTER) restartFromGameOver();
                    if (code == KeyEvent.VK_ESCAPE) goToMenu();
                }
            }
        }
    }
}

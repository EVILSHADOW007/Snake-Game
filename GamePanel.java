import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Random;

public class GamePanel extends JPanel implements ActionListener {

    // --- Game Constants ---
    final int SCREEN_WIDTH = 600;
    final int SCREEN_HEIGHT = 600;
    final int UNIT_SIZE = 25; // Size of one game cell (in pixels)
    final int DELAY = 100;    // Game speed (milliseconds per 'tick')

    // --- Game State Variables ---
    final ArrayList<Point> snake = new ArrayList<>(); // Stores (x, y) coordinates of the snake body
    Point food;
    char direction = 'R'; // R=Right, L=Left, U=Up, D=Down
    boolean running = false;
    Timer timer;
    int score = 0;

    // A simple class to hold X and Y coordinates (or use java.awt.Point)
    private class Point {
        int x, y;
        Point(int x, int y) { this.x = x; this.y = y; }
    }

    // --- Constructor & Initialization ---
    public GamePanel() {
        setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        setBackground(Color.black);
        setFocusable(true);
        addKeyListener(new MyKeyAdapter());
        startGame();
    }

    public void startGame() {
        // Initial snake position (Head)
        snake.add(new Point(5 * UNIT_SIZE, 5 * UNIT_SIZE));
        
        // Spawn first food
        newFood();
        
        running = true;
        
        // Start the game loop
        timer = new Timer(DELAY, this);
        timer.start();
    }
    
    // --- Food Spawning Logic ---
    public void newFood() {
        Random random = new Random();
        int foodX, foodY;

        // Generate coordinates that snap to the grid (multiples of UNIT_SIZE)
        foodX = random.nextInt((int)(SCREEN_WIDTH / UNIT_SIZE)) * UNIT_SIZE;
        foodY = random.nextInt((int)(SCREEN_HEIGHT / UNIT_SIZE)) * UNIT_SIZE;
        
        food = new Point(foodX, foodY);
    }
    
    // --- Drawing/Rendering Logic ---
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        if (running) {
            // Draw Food
            g.setColor(Color.red);
            g.fillOval(food.x, food.y, UNIT_SIZE, UNIT_SIZE);

            // Draw Snake
            for (int i = 0; i < snake.size(); i++) {
                Point p = snake.get(i);
                if (i == 0) {
                    g.setColor(Color.green.darker()); // Head
                } else {
                    g.setColor(Color.green.brighter()); // Body
                }
                g.fillRect(p.x, p.y, UNIT_SIZE, UNIT_SIZE);
            }

            // Draw Score
            g.setColor(Color.white);
            g.drawString("Score: " + score, 10, g.getFont().getSize());
        } else {
            gameOver(g);
        }
    }
    
    // --- Game Logic ---
    public void move() {
        Point head = snake.get(0);
        int newHeadX = head.x;
        int newHeadY = head.y;

        // 1. Calculate new head position based on direction
        switch (direction) {
            case 'U': newHeadY -= UNIT_SIZE; break;
            case 'D': newHeadY += UNIT_SIZE; break;
            case 'L': newHeadX -= UNIT_SIZE; break;
            case 'R': newHeadX += UNIT_SIZE; break;
        }

        // 2. Insert new head at the beginning of the list
        snake.add(0, new Point(newHeadX, newHeadY));

        // 3. Check if food was eaten
        if (newHeadX == food.x && newHeadY == food.y) {
            score++;
            newFood(); // Spawn new food
            // NOTE: Do NOT remove the tail, which makes the snake grow!
        } else {
            // 4. If no food, remove the tail (moves the snake)
            snake.remove(snake.size() - 1);
        }
    }

    public void checkCollisions() {
        Point head = snake.get(0);
        
        // Check for self-collision (head hits body)
        for (int i = 1; i < snake.size(); i++) {
            if (head.x == snake.get(i).x && head.y == snake.get(i).y) {
                running = false;
            }
        }

        // Check for wall collision
        if (head.x < 0 || head.x >= SCREEN_WIDTH || head.y < 0 || head.y >= SCREEN_HEIGHT) {
            running = false;
        }
        
        if (!running) {
            timer.stop();
        }
    }

    public void gameOver(Graphics g) {
        // Display Game Over text
        g.setColor(Color.red);
        g.drawString("Game Over! Score: " + score, SCREEN_WIDTH / 3, SCREEN_HEIGHT / 2);
    }

    // --- Game Loop Implementation ---
    @Override
    public void actionPerformed(ActionEvent e) {
        if (running) {
            move();
            checkCollisions();
        }
        repaint(); // Calls paintComponent() to redraw the game
    }

    // --- Input Handling ---
    public class MyKeyAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_LEFT:
                    if (direction != 'R') { direction = 'L'; }
                    break;
                case KeyEvent.VK_RIGHT:
                    if (direction != 'L') { direction = 'R'; }
                    break;
                case KeyEvent.VK_UP:
                    if (direction != 'D') { direction = 'U'; }
                    break;
                case KeyEvent.VK_DOWN:
                    if (direction != 'U') { direction = 'D'; }
                    break;
                case KeyEvent.VK_SPACE: // Pause/Restart feature (optional)
                    if (!running) {
                        snake.clear();
                        score = 0;
                        startGame();
                    }
                    break;
            }
        }
    }
}
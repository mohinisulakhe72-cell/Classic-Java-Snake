package playgame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Random;

/**
 * The main class for the Snake game, extending JFrame for the window.
 * The game logic is contained within an inner JPanel class called GameBoard.
 */
public class SnakeGame extends JFrame {

    // Constants for the game
    private static final int BOARD_WIDTH = 600;
    private static final int BOARD_HEIGHT = 600;
    private static final int UNIT_SIZE = 25; // Size of a single snake segment/food item
    private static final int GAME_UNITS = (BOARD_WIDTH * BOARD_HEIGHT) / UNIT_SIZE;
    private static final int DELAY = 150; // Game speed (lower is faster)

    public SnakeGame() {
        // Set up the main window (JFrame)
        add(new GameBoard());
        setTitle("Classic Java Snake Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        pack(); // Sizes the frame to fit the preferred size of its components
        setLocationRelativeTo(null); // Centers the window
        setVisible(true);
    }

    // --- Main Method ---
    public static void main(String[] args) {
        // Runs the game setup on the Event Dispatch Thread (Swing best practice)
        EventQueue.invokeLater(SnakeGame::new);
    }

    /**
     * Inner class representing the actual game board and logic.
     */
    private class GameBoard extends JPanel implements ActionListener {

        // Snake properties
        private final ArrayList<Point> snake = new ArrayList<>();
        private char direction = 'R'; // 'R'ight, 'L'eft, 'U'p, 'D'own

        // Food properties
        private Point food;

        // Game state
        private boolean isRunning = false;
        private Timer timer;
        private int score = 0;

        public GameBoard() {
            // Set up JPanel properties
            setPreferredSize(new Dimension(BOARD_WIDTH, BOARD_HEIGHT));
            setBackground(Color.DARK_GRAY);
            setFocusable(true);
            addKeyListener(new MyKeyAdapter());

            startGame();
        }

        private void startGame() {
            createSnake();
            locateFood();
            isRunning = true;
            // Initialize and start the game loop timer
            timer = new Timer(DELAY, this);
            timer.start();
        }

        private void createSnake() {
            // Start the snake with 3 segments at the top-left corner
            snake.add(new Point(UNIT_SIZE * 3, 0));
            snake.add(new Point(UNIT_SIZE * 2, 0));
            snake.add(new Point(UNIT_SIZE, 0));
        }

        private void locateFood() {
            Random random = new Random();
            int x = random.nextInt(BOARD_WIDTH / UNIT_SIZE) * UNIT_SIZE;
            int y = random.nextInt(BOARD_HEIGHT / UNIT_SIZE) * UNIT_SIZE;
            food = new Point(x, y);

            // Ensure food doesn't spawn on the snake
            for (Point p : snake) {
                if (p.equals(food)) {
                    locateFood(); // Recalculate if overlap occurs
                    return;
                }
            }
        }

        private void move() {
            // Get the current head position
            Point head = snake.get(0);
            Point newHead = new Point(head.x, head.y);

            // Update new head position based on direction
            switch (direction) {
                case 'U':
                    newHead.y -= UNIT_SIZE;
                    break;
                case 'D':
                    newHead.y += UNIT_SIZE;
                    break;
                case 'L':
                    newHead.x -= UNIT_SIZE;
                    break;
                case 'R':
                    newHead.x += UNIT_SIZE;
                    break;
            }

            // Add the new head to the front
            snake.add(0, newHead);

            // Check if food was eaten
            if (!checkFoodCollision()) {
                // If not, remove the tail to simulate movement
                snake.remove(snake.size() - 1);
            }
        }

        private boolean checkFoodCollision() {
            Point head = snake.get(0);
            if (head.equals(food)) {
                score++;
                locateFood(); // Generate new food
                return true;
            }
            return false;
        }

        private void checkCollisions() {
            Point head = snake.get(0);

            // 1. Check if head hits body (start check from the 2nd segment)
            for (int i = 1; i < snake.size(); i++) {
                if (head.equals(snake.get(i))) {
                    isRunning = false;
                    break;
                }
            }

            // 2. Check if head hits wall
            if (head.x < 0 || head.x >= BOARD_WIDTH || head.y < 0 || head.y >= BOARD_HEIGHT) {
                isRunning = false;
            }

            if (!isRunning) {
                timer.stop();
            }
        }

        // --- Painting / Drawing Methods ---

        @Override
        public void paintComponent(Graphics g) {
            super.paintComponent(g);
            draw(g);
        }

        public void draw(Graphics g) {
            if (isRunning) {
                // Draw the Food
                g.setColor(new Color(255, 69, 0)); // Bright Red-Orange
                g.fillOval(food.x, food.y, UNIT_SIZE, UNIT_SIZE);

                // Draw the Snake
                for (int i = 0; i < snake.size(); i++) {
                    Point p = snake.get(i);
                    if (i == 0) {
                        // Head
                        g.setColor(new Color(124, 252, 0)); // Lime Green
                        g.fillRect(p.x, p.y, UNIT_SIZE, UNIT_SIZE);
                    } else {
                        // Body
                        g.setColor(new Color(50, 205, 50)); // Green
                        g.fillRect(p.x, p.y, UNIT_SIZE, UNIT_SIZE);
                    }
                }

                // Draw Score
                g.setColor(Color.WHITE);
                g.setFont(new Font("Monospaced", Font.BOLD, 20));
                FontMetrics metrics = getFontMetrics(g.getFont());
                g.drawString("Score: " + score, (BOARD_WIDTH - metrics.stringWidth("Score: " + score)) / 2, g.getFont().getSize());
            } else {
                gameOver(g);
            }
        }

        private void gameOver(Graphics g) {
            // Draw Score
            g.setColor(Color.RED);
            g.setFont(new Font("Monospaced", Font.BOLD, 40));
            FontMetrics metrics1 = getFontMetrics(g.getFont());
            g.drawString("Game Over", (BOARD_WIDTH - metrics1.stringWidth("Game Over")) / 2, BOARD_HEIGHT / 2 - 40);

            // Final Score
            g.setColor(Color.WHITE);
            g.setFont(new Font("Monospaced", Font.BOLD, 25));
            FontMetrics metrics2 = getFontMetrics(g.getFont());
            String scoreText = "Final Score: " + score;
            g.drawString(scoreText, (BOARD_WIDTH - metrics2.stringWidth(scoreText)) / 2, BOARD_HEIGHT / 2 + 10);
        }

        // --- Game Loop (Timer Action) ---

        @Override
        public void actionPerformed(ActionEvent e) {
            if (isRunning) {
                move();
                checkCollisions();
            }
            repaint(); // Calls paintComponent to redraw the game state
        }

        // --- Input Handling ---

        public class MyKeyAdapter extends KeyAdapter {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_LEFT:
                        if (direction != 'R') {
                            direction = 'L';
                        }
                        break;
                    case KeyEvent.VK_RIGHT:
                        if (direction != 'L') {
                            direction = 'R';
                        }
                        break;
                    case KeyEvent.VK_UP:
                        if (direction != 'D') {
                            direction = 'U';
                        }
                        break;
                    case KeyEvent.VK_DOWN:
                        if (direction != 'U') {
                            direction = 'D';
                        }
                        break;
                }
            }
        }
    }
}
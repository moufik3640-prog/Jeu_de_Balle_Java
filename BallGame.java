
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class BallGame extends JPanel implements ActionListener, KeyListener {
    private final int WIDTH = 800, HEIGHT = 500;
    private double x = WIDTH / 2.0 - 12, y = HEIGHT / 2.0 - 12;
    private double dx = 4, dy = -4;
    private int playerX = WIDTH / 2 - 50;
    private final int playerY = HEIGHT - 45;
    private final int playerW = 100, playerH = 15;
    private boolean left, right, running = true;
    private int score = 0, lives = 3;
    private final Timer timer = new Timer(12, this);
    private final Random random = new Random();

    public BallGame() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(18, 18, 35));
        setFocusable(true);
        addKeyListener(this);
        timer.start();
    }

    private void resetBall() {
        x = WIDTH / 2.0 - 10;
        y = HEIGHT / 2.0;
        dx = (random.nextBoolean() ? 1 : -1) * (3.5 + random.nextDouble() * 1.5);
        dy = -(3.5 + random.nextDouble() * 1.5);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!running) return;

        if (left) playerX -= 7;
        if (right) playerX += 7;
        playerX = Math.max(0, Math.min(WIDTH - playerW, playerX));

        x += dx;
        y += dy;

        if (x <= 0 || x >= WIDTH - 24) dx = -dx;
        if (y <= 0) dy = -dy;

        Rectangle ball = new Rectangle((int)x, (int)y, 24, 24);
        Rectangle paddle = new Rectangle(playerX, playerY, playerW, playerH);

        if (ball.intersects(paddle) && dy > 0) {
            y = playerY - 24;
            dy = -Math.abs(dy);
            score++;

            // Increase difficulty gradually
            if (score % 5 == 0) {
                dx *= 1.08;
                dy *= 1.08;
            }
        }

        if (y > HEIGHT) {
            lives--;
            if (lives <= 0) {
                running = false;
                timer.stop();
            } else {
                resetBall();
            }
        }

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Decorative stars
        g2.setColor(new Color(45, 45, 75));
        for (int i = 0; i < 35; i++) {
            int sx = (i * 137) % WIDTH;
            int sy = (i * 71) % HEIGHT;
            g2.fillOval(sx, sy, 2, 2);
        }

        // Top information
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 20));
        g2.drawString("BALL GAME", 20, 30);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 16));
        g2.drawString("Score : " + score, 600, 28);
        g2.drawString("Vies : " + lives, 700, 28);

        // Paddle
        g2.setColor(new Color(70, 210, 255));
        g2.fillRoundRect(playerX, playerY, playerW, playerH, 12, 12);
        g2.setColor(new Color(180, 245, 255));
        g2.fillRoundRect(playerX + 8, playerY + 3, playerW - 16, 4, 8, 8);

        // Ball
        g2.setColor(new Color(255, 105, 120));
        g2.fillOval((int)x, (int)y, 24, 24);
        g2.setColor(Color.WHITE);
        g2.fillOval((int)x + 6, (int)y + 5, 6, 6);

        // Bottom instruction
        g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
        g2.setColor(new Color(190, 190, 210));
        g2.drawString("← → pour déplacer la barre", 20, HEIGHT - 12);

        if (!running) {
            g2.setColor(new Color(0, 0, 0, 150));
            g2.fillRect(0, 0, WIDTH, HEIGHT);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 42));
            String msg = "GAME OVER";
            int mw = g2.getFontMetrics().stringWidth(msg);
            g2.drawString(msg, (WIDTH - mw) / 2, HEIGHT / 2 - 20);

            g2.setFont(new Font("SansSerif", Font.PLAIN, 20));
            String msg2 = "Score final : " + score + "   |   Appuie sur R pour rejouer";
            int mw2 = g2.getFontMetrics().stringWidth(msg2);
            g2.drawString(msg2, (WIDTH - mw2) / 2, HEIGHT / 2 + 25);
        }

        g2.dispose();
    }

    @Override public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_LEFT) left = true;
        if (e.getKeyCode() == KeyEvent.VK_RIGHT) right = true;
        if (e.getKeyCode() == KeyEvent.VK_R && !running) {
            score = 0;
            lives = 3;
            running = true;
            resetBall();
            timer.start();
            requestFocusInWindow();
        }
    }

    @Override public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_LEFT) left = false;
        if (e.getKeyCode() == KeyEvent.VK_RIGHT) right = false;
    }

    @Override public void keyTyped(KeyEvent e) {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Ball Game - Java");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            frame.setContentPane(new BallGame());
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}

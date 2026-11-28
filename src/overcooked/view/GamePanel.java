package overcooked.view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.util.Random;

import javax.swing.JPanel;
import javax.swing.Timer;

import overcooked.input.KeyScheme;
import overcooked.input.KeyboardInput;
import overcooked.model.GameWorld;

/** Vòng lặp game và chuyển màn hình. Chạy hoàn toàn trên luồng giao diện Swing. */
public class GamePanel extends JPanel {
    private final KeyboardInput keys = new KeyboardInput();
    private final Timer timer = new Timer(16, e -> tick());

    private GameWorld world;
    private GameRenderer renderer;
    private Screen screen = Screen.TITLE;
    private long lastNanos;
    private double clock;

    public GamePanel() {
        setBackground(Color.BLACK);
        setPreferredSize(fitToDisplay());
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
        enableInputMethods(false); // tránh bộ gõ chen vào phím WASD
        addKeyListener(keys);
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                keys.releaseAll();
                if (screen == Screen.PLAYING) {
                    screen = Screen.PAUSED;
                }
            }
        });
        newGame();
    }

    /** Thu nhỏ cửa sổ trên màn hình laptop thấp. */
    private static Dimension fitToDisplay() {
        Rectangle usable = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        double scale = Math.min(1, Math.min((usable.width - 40.0) / GameRenderer.WIDTH,
                (usable.height - 60.0) / GameRenderer.HEIGHT));
        return new Dimension((int) (GameRenderer.WIDTH * scale), (int) (GameRenderer.HEIGHT * scale));
    }

    public void start() {
        lastNanos = System.nanoTime();
        timer.start();
        requestFocusInWindow();
    }

    private void newGame() {
        world = new GameWorld(new Random());
        renderer = new GameRenderer();
        renderer.attach(world);
    }

    private void tick() {
        long now = System.nanoTime();
        double dt = Math.min(0.05, (now - lastNanos) / 1e9);
        lastNanos = now;
        clock += dt;

        switch (screen) {
            case TITLE -> {
                if (keys.wasPressed(KeyEvent.VK_ENTER, KeyEvent.VK_SPACE)) {
                    screen = Screen.PLAYING;
                }
            }
            case PLAYING -> {
                if (keys.wasPressed(KeyEvent.VK_P, KeyEvent.VK_ESCAPE)) {
                    screen = Screen.PAUSED;
                } else {
                    world.update(dt, keys.read(KeyScheme.PLAYER_ONE), keys.read(KeyScheme.PLAYER_TWO));
                    renderer.update(dt);
                    if (world.isOver()) {
                        screen = Screen.OVER;
                    }
                }
            }
            case PAUSED -> {
                if (keys.wasPressed(KeyEvent.VK_P, KeyEvent.VK_ESCAPE)) {
                    screen = Screen.PLAYING;
                } else if (keys.wasPressed(KeyEvent.VK_R)) {
                    newGame();
                    screen = Screen.PLAYING;
                }
            }
            case OVER -> {
                // cố ý không dùng Enter để P2 đang bấm dở không vô tình chơi lại
                if (keys.wasPressed(KeyEvent.VK_R)) {
                    newGame();
                    screen = Screen.PLAYING;
                } else if (keys.wasPressed(KeyEvent.VK_ESCAPE)) {
                    newGame();
                    screen = Screen.TITLE;
                }
            }
        }
        keys.endFrame();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        double scale = Math.min((double) getWidth() / GameRenderer.WIDTH,
                (double) getHeight() / GameRenderer.HEIGHT);
        g2.translate((getWidth() - GameRenderer.WIDTH * scale) / 2,
                (getHeight() - GameRenderer.HEIGHT * scale) / 2);
        g2.scale(scale, scale);
        renderer.render(g2, world, screen, clock);
        g2.dispose();
    }
}

package overcooked.view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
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
    private final BufferedImage canvas = new BufferedImage(
            GameRenderer.WIDTH, GameRenderer.HEIGHT, BufferedImage.TYPE_INT_RGB);
    private BufferedImage enlarged;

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
        double scale = Math.min(3, Math.min((usable.width - 40.0) / GameRenderer.WIDTH,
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

        renderer.update(screen == Screen.PLAYING ? dt : 0, world);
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
        Graphics2D frame = canvas.createGraphics();
        renderer.render(frame, world, screen, clock);
        frame.dispose();
        present((Graphics2D) g.create());
    }

    /**
     * Phóng khung hình pixel lên cửa sổ sao cho cạnh vẫn sắc: nhân số nguyên lần
     * (nearest neighbor) trước, rồi mới co mượt về đúng kích thước.
     */
    private void present(Graphics2D g) {
        double scale = Math.min((double) getWidth() / GameRenderer.WIDTH,
                (double) getHeight() / GameRenderer.HEIGHT);
        double devicePixels = scale * g.getTransform().getScaleX(); // màn hình HiDPI
        int factor = Math.max(1, (int) Math.ceil(devicePixels - 0.01));
        if (enlarged == null || enlarged.getWidth() != GameRenderer.WIDTH * factor) {
            enlarged = new BufferedImage(GameRenderer.WIDTH * factor,
                    GameRenderer.HEIGHT * factor, BufferedImage.TYPE_INT_RGB);
        }
        Graphics2D big = enlarged.createGraphics();
        big.drawImage(canvas, 0, 0, enlarged.getWidth(), enlarged.getHeight(), null);
        big.dispose();

        int width = (int) Math.round(GameRenderer.WIDTH * scale);
        int height = (int) Math.round(GameRenderer.HEIGHT * scale);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(enlarged, (getWidth() - width) / 2, (getHeight() - height) / 2, width, height, null);
        g.dispose();
    }
}

package overcooked.view;

import java.awt.Graphics2D;

import overcooked.model.GameConfig;
import overcooked.model.GameWorld;

/**
 * Ghép các lớp vẽ thành một khung hình pixel kích thước cố định
 * {@link #WIDTH} x {@link #HEIGHT}; việc phóng to do nơi hiển thị đảm nhận.
 */
public class GameRenderer {
    public static final int WIDTH = Theme.WIDTH;
    public static final int HEIGHT = Theme.HEIGHT;

    private final DecorPainter decor = new DecorPainter();
    private final KitchenPainter kitchen = new KitchenPainter();
    private final HudPainter hud = new HudPainter();
    private final OverlayPainter overlay = new OverlayPainter();
    private final PopupFeed popups = new PopupFeed();
    private final Effects effects = new Effects();

    /** Đăng ký nghe sự kiện của một ván mới. */
    public void attach(GameWorld world) {
        world.getOrders().addListener(popups);
        world.getOrders().addListener(effects);
    }

    /** Cập nhật hoạt ảnh; không đụng tới trạng thái game. */
    public void update(double dt, GameWorld world) {
        popups.update(dt);
        kitchen.update(dt, world);
        effects.update(dt, world);
    }

    public void render(Graphics2D g, GameWorld world, Screen screen, double clock) {
        if (screen == Screen.TITLE) {
            overlay.paintTitle(g, clock);
            return;
        }
        double day = 1 - world.getTimeLeft() / GameConfig.ROUND_SECONDS;

        hud.paintTop(g, world, clock);
        decor.paintWall(g, clock, day);
        decor.paintSides(g);

        Graphics2D area = (Graphics2D) g.create();
        area.translate(Theme.KITCHEN_X, Theme.KITCHEN_Y);
        decor.paintFloor(area);
        kitchen.paint(area, world, clock);
        effects.paint(area);
        decor.paintNight(area, day);
        area.dispose();

        hud.paintFooter(g);
        popups.paint(g);

        if (screen == Screen.PAUSED) {
            overlay.paintPause(g);
        } else if (screen == Screen.OVER) {
            overlay.paintGameOver(g, world.getScoreBoard(), clock);
        }
    }
}

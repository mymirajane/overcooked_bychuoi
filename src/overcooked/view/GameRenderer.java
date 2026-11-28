package overcooked.view;

import java.awt.Graphics2D;

import overcooked.model.GameWorld;

/** Ghép các lớp vẽ thành một khung hình kích thước logic cố định. */
public class GameRenderer {
    public static final int WIDTH = Theme.WIDTH;
    public static final int HEIGHT = Theme.HEIGHT;

    private final KitchenPainter kitchen = new KitchenPainter();
    private final HudPainter hud = new HudPainter();
    private final OverlayPainter overlay = new OverlayPainter();
    private final PopupFeed popups = new PopupFeed();

    /** Đăng ký nghe sự kiện của một ván mới. */
    public void attach(GameWorld world) {
        world.getOrders().addListener(popups);
    }

    public void update(double dt) {
        popups.update(dt);
    }

    public void render(Graphics2D g, GameWorld world, Screen screen, double clock) {
        Theme.enableSmoothing(g);
        hud.paintTop(g, world);

        Graphics2D kitchenArea = (Graphics2D) g.create();
        kitchenArea.translate(0, Theme.HUD_HEIGHT);
        kitchen.paint(kitchenArea, world, clock);
        kitchenArea.dispose();

        hud.paintFooter(g);
        popups.paint(g);

        switch (screen) {
            case TITLE -> overlay.paintTitle(g);
            case PAUSED -> overlay.paintPause(g);
            case OVER -> overlay.paintGameOver(g, world.getScoreBoard());
            case PLAYING -> {
            }
        }
    }
}

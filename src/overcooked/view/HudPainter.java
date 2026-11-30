package overcooked.view;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import overcooked.model.GameWorld;
import overcooked.model.item.IngredientKey;
import overcooked.model.item.Stage;
import overcooked.model.order.Order;
import overcooked.model.order.Recipe;
import overcooked.view.pixel.PixelFont;
import overcooked.view.pixel.Pixels;
import overcooked.view.pixel.Sprite;

/** Thanh trên (khách gọi món, điểm, giờ) và thanh dưới (hướng dẫn phím). */
final class HudPainter {
    private static final int CARD_WIDTH = 62;
    private static final int CARD_HEIGHT = 44;

    /** Mỗi đơn được gán một khách theo lượt; đơn xong thì tự được dọn. */
    private final Map<Order, Integer> customers = new WeakHashMap<>();
    private int nextCustomer;

    void paintTop(Graphics2D g, GameWorld world, double clock) {
        Pixels.fill(g, 0x3D2B45, 0, 0, Theme.WIDTH, Theme.HUD_HEIGHT);
        Pixels.fill(g, 0x553C5E, 0, 0, Theme.WIDTH, 1);

        List<Order> orders = world.getOrders().getActive();
        for (int i = 0; i < 4; i++) {
            int x = 2 + i * (CARD_WIDTH + 2);
            if (i < orders.size()) {
                paintOrder(g, orders.get(i), x, 2, clock);
            } else {
                Pixels.panel(g, x, 2, CARD_WIDTH, CARD_HEIGHT, 0x3D2B45, 0x5E466A);
            }
        }

        int panel = 260;
        Pixels.panel(g, panel, 2, Theme.WIDTH - panel - 2, CARD_HEIGHT, 0x2A1B2E, 0x5E466A);
        Sprites.COIN.draw(g, panel + 4, 8);
        PixelFont.draw(g, String.valueOf(world.getScoreBoard().getScore()), panel + 15, 5, Theme.ACCENT, 2);

        int seconds = (int) Math.ceil(world.getTimeLeft());
        boolean hurry = seconds <= 30;
        Color time = hurry && Math.sin(clock * 8) > 0 ? Theme.BAD : Theme.CREAM;
        Sprites.CLOCK.draw(g, panel + 4, 30);
        PixelFont.draw(g, String.format("%d:%02d", seconds / 60, seconds % 60), panel + 15, 27, time, 2);
    }

    private void paintOrder(Graphics2D g, Order order, int x, int y, double clock) {
        double ratio = order.timeRatio();
        boolean angry = ratio <= 0.25;
        Pixels.panel(g, x, y, CARD_WIDTH, CARD_HEIGHT, angry ? 0xFFD9D2 : 0xFFF3DA, 0x2A1B2E);
        int shake = angry && Math.sin(clock * 30) > 0 ? 1 : 0;
        paintCustomer(g, customers.computeIfAbsent(order, o -> nextCustomer++), ratio, x + 3 + shake, y + 2);
        ItemPainter.paintPlate(g, order.getRecipe().ingredients(), x + 45, y + 8);
        paintIngredients(g, order.getRecipe(), x + CARD_WIDTH / 2, y + 22);

        Pixels.fill(g, 0xCDBA98, x + 3, y + CARD_HEIGHT - 5, CARD_WIDTH - 6, 3);
        Color bar = ratio > 0.5 ? Theme.GOOD : ratio > 0.25 ? Theme.WARN : Theme.BAD;
        Pixels.fill(g, bar, x + 3, y + CARD_HEIGHT - 5, (int) ((CARD_WIDTH - 6) * ratio), 3);
    }

    /** Khách đổi sắc mặt theo thời gian chờ: vui, hơi chán, rồi cáu. */
    private void paintCustomer(Graphics2D g, int id, double ratio, int x, int y) {
        Sprites.CUSTOMERS[Math.floorMod(id, Sprites.CUSTOMERS.length)].draw(g, x, y);
        int mouth = y + 8;
        if (ratio > 0.5) {
            Pixels.fill(g, Theme.INK, x + 4, mouth, 1, 1);
            Pixels.fill(g, Theme.INK, x + 7, mouth, 1, 1);
            Pixels.fill(g, Theme.INK, x + 5, mouth + 1, 2, 1);
        } else if (ratio > 0.25) {
            Pixels.fill(g, Theme.INK, x + 4, mouth, 4, 1);
        } else {
            Pixels.fill(g, Theme.INK, x + 5, mouth, 2, 1);
            Pixels.fill(g, Theme.INK, x + 4, mouth + 1, 1, 1);
            Pixels.fill(g, Theme.INK, x + 7, mouth + 1, 1, 1);
            // dấu giận
            Pixels.fill(g, Theme.BAD, x + 13, y + 1, 1, 3);
            Pixels.fill(g, Theme.BAD, x + 15, y + 1, 1, 3);
            Pixels.fill(g, Theme.BAD, x + 12, y + 2, 5, 1);
        }
    }

    /** Dãy nguyên liệu, bên dưới có dao (cần thái) và lửa (cần nấu). */
    private void paintIngredients(Graphics2D g, Recipe recipe, int cx, int y) {
        List<IngredientKey> keys = recipe.ingredients();
        int step = 14;
        int x = cx - keys.size() * step / 2;
        for (IngredientKey key : keys) {
            Sprite icon = ItemPainter.sprite(key);
            icon.drawCentered(g, x + step / 2, y + 5);
            if (key.stage() == Stage.CHOPPED) {
                Sprites.KNIFE_ICON.draw(g, x + 4, y + 12);
            } else if (key.stage() == Stage.COOKED) {
                Sprites.KNIFE_ICON.draw(g, x, y + 12);
                Sprites.FLAME_ICON.draw(g, x + 8, y + 12);
            }
            x += step;
        }
    }

    /** Thẻ công thức dùng ở màn tiêu đề. */
    void paintRecipe(Graphics2D g, Recipe recipe, int x, int y, int width) {
        Pixels.panel(g, x, y, width, 57, 0xFFF3DA, 0x2A1B2E);
        PixelFont.centered(g, recipe.label(), x + width / 2, y + 6, Theme.INK, 1);
        ItemPainter.paintPlate(g, recipe.ingredients(), x + width / 2, y + 27);
        paintIngredients(g, recipe, x + width / 2, y + 36);
    }

    void paintFooter(Graphics2D g) {
        int top = Theme.KITCHEN_Y + Theme.KITCHEN_HEIGHT;
        Pixels.fill(g, 0x3D2B45, 0, top, Theme.WIDTH, Theme.FOOTER_HEIGHT);
        Pixels.fill(g, 0x2A1B2E, 0, top, Theme.WIDTH, 1);
        int y = top + 5;
        legend(g, 0, "P1 WASD · E CẦM · F THÁI", 4, y);
        legend(g, 1, "P2 ←↑↓→ · ENTER · SHIFT", 158, y);
        PixelFont.draw(g, "ESC", Theme.WIDTH - 20, y, Theme.MUTED);
    }

    private void legend(Graphics2D g, int player, String text, int x, int y) {
        Pixels.panel(g, x, y, 7, 7, Theme.PLAYER_COLORS[player].getRGB(), 0x2A1B2E);
        PixelFont.draw(g, text, x + 10, y, Theme.CREAM);
    }
}

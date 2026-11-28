package overcooked.view;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

import overcooked.model.GameWorld;
import overcooked.model.item.IngredientKey;
import overcooked.model.order.Order;
import overcooked.model.order.Recipe;

/** Thanh trên (đơn hàng, điểm, giờ) và thanh dưới (hướng dẫn phím). */
final class HudPainter {
    static final int CARD_WIDTH = 172;
    static final int CARD_HEIGHT = 112;

    void paintTop(Graphics2D g, GameWorld world) {
        g.setColor(Theme.BAR_DARK);
        g.fillRect(0, 0, Theme.WIDTH, Theme.HUD_HEIGHT);

        List<Order> orders = world.getOrders().getActive();
        for (int i = 0; i < orders.size(); i++) {
            Order order = orders.get(i);
            paintCard(g, order.getRecipe(), order.timeRatio(), 8 + i * (CARD_WIDTH + 8), 8);
        }

        int panelCenter = Theme.WIDTH - 102;
        g.setColor(new Color(0xBFB4C9));
        g.setFont(Theme.font(13));
        Theme.centerText(g, "ĐIỂM", panelCenter, 24);
        g.setColor(Theme.ACCENT);
        g.setFont(Theme.font(34));
        Theme.centerText(g, String.valueOf(world.getScoreBoard().getScore()), panelCenter, 60);

        int seconds = (int) Math.ceil(world.getTimeLeft());
        g.setColor(new Color(0xBFB4C9));
        g.setFont(Theme.font(13));
        Theme.centerText(g, "THỜI GIAN", panelCenter, 82);
        g.setColor(seconds <= 30 ? Theme.BAD : Color.WHITE);
        g.setFont(Theme.font(30));
        Theme.centerText(g, String.format("%d:%02d", seconds / 60, seconds % 60), panelCenter, 114);
    }

    /** Phiếu đơn hàng; {@code ratio} âm nghĩa là không vẽ thanh thời gian. */
    void paintCard(Graphics2D g, Recipe recipe, double ratio, int x, int y) {
        g.setColor(Theme.PAPER);
        g.fillRoundRect(x, y, CARD_WIDTH, CARD_HEIGHT, 14, 14);
        g.setColor(Theme.INK);
        g.setFont(Theme.font(14));
        Theme.centerText(g, recipe.label(), x + CARD_WIDTH / 2.0, y + 20);

        List<IngredientKey> keys = recipe.ingredients();
        double step = 40;
        double cx = x + CARD_WIDTH / 2.0 - step * (keys.size() - 1) / 2;
        for (IngredientKey key : keys) {
            ItemPainter.paintIngredient(g, key, cx, y + 50, 32);
            g.setColor(new Color(0x7A6A55));
            g.setFont(Theme.font(11));
            Theme.centerText(g, hint(key), cx, y + 84);
            cx += step;
        }

        if (ratio >= 0) {
            g.setColor(new Color(0xD8CBB0));
            g.fillRoundRect(x + 10, y + CARD_HEIGHT - 18, CARD_WIDTH - 20, 9, 8, 8);
            g.setColor(ratio > 0.5 ? Theme.GOOD : ratio > 0.25 ? new Color(0xF59E0B) : Theme.BAD);
            g.fillRoundRect(x + 10, y + CARD_HEIGHT - 18, (int) ((CARD_WIDTH - 20) * ratio), 9, 8, 8);
        }
    }

    private static String hint(IngredientKey key) {
        return switch (key.stage()) {
            case CHOPPED -> "thái";
            case COOKED -> "thái+nấu";
            default -> "lấy";
        };
    }

    void paintFooter(Graphics2D g) {
        int top = Theme.HUD_HEIGHT + Theme.KITCHEN_HEIGHT;
        g.setColor(Theme.BAR_DARK);
        g.fillRect(0, top, Theme.WIDTH, Theme.FOOTER_HEIGHT);
        g.setFont(Theme.font(14));

        legend(g, 0, "P1:  WASD đi  ·  E cầm/đặt  ·  giữ F thái", 14, top);
        legend(g, 1, "P2:  ↑↓←→ đi  ·  Enter cầm/đặt  ·  giữ Shift thái", 382, top);

        g.setColor(new Color(0xBFB4C9));
        g.drawString("P / Esc: dừng", Theme.WIDTH - 110, top + 29);
    }

    private void legend(Graphics2D g, int player, String text, int x, int top) {
        g.setColor(Theme.PLAYER_COLORS[player]);
        g.fillOval(x, top + 18, 12, 12);
        g.setColor(Color.WHITE);
        g.drawString(text, x + 20, top + 29);
    }
}

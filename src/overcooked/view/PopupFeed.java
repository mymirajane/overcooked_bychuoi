package overcooked.view;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

import overcooked.model.order.Order;
import overcooked.model.order.OrderListener;

/** Observer phía giao diện: hiện thông báo bay lên khi có biến động đơn hàng. */
final class PopupFeed implements OrderListener {
    private static final double LIFETIME = 1.8;

    private static final class Popup {
        final String text;
        final Color color;
        double age;

        Popup(String text, Color color) {
            this.text = text;
            this.color = color;
        }
    }

    private final List<Popup> popups = new ArrayList<>();

    @Override
    public void onOrderCompleted(Order order, int points) {
        popups.add(new Popup("+" + points + "  Giao " + order.getRecipe().label() + "!", Theme.GOOD));
    }

    @Override
    public void onOrderExpired(Order order, int penalty) {
        popups.add(new Popup("-" + penalty + "  Hết giờ đơn " + order.getRecipe().label(), Theme.BAD));
    }

    @Override
    public void onWrongDish(int penalty) {
        popups.add(new Popup("-" + penalty + "  Không có đơn nào như vậy!", Theme.BAD));
    }

    void update(double dt) {
        popups.forEach(p -> p.age += dt);
        popups.removeIf(p -> p.age > LIFETIME);
    }

    void paint(Graphics2D g) {
        g.setFont(Theme.font(22));
        int y = Theme.HUD_HEIGHT + 130;
        for (Popup popup : popups) {
            int width = g.getFontMetrics().stringWidth(popup.text) + 32;
            int top = (int) (y - popup.age * 24);
            g.setColor(popup.color);
            g.fillRoundRect((Theme.WIDTH - width) / 2, top, width, 36, 18, 18);
            g.setColor(Color.WHITE);
            Theme.centerText(g, popup.text, Theme.WIDTH / 2.0, top + 26);
            y += 42;
        }
    }
}

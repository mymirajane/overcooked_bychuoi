package overcooked.view;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

import overcooked.model.order.Order;
import overcooked.model.order.OrderListener;
import overcooked.view.pixel.PixelFont;
import overcooked.view.pixel.Pixels;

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
        popups.add(new Popup("+" + points + " · NGON QUÁ!", Theme.GOOD));
    }

    @Override
    public void onOrderExpired(Order order, int penalty) {
        popups.add(new Popup("-" + penalty + " · KHÁCH BỎ VỀ!", Theme.BAD));
    }

    @Override
    public void onWrongDish(int penalty) {
        popups.add(new Popup("-" + penalty + " · SAI MÓN RỒI!", Theme.BAD));
    }

    void update(double dt) {
        popups.forEach(p -> p.age += dt);
        popups.removeIf(p -> p.age > LIFETIME);
        while (popups.size() > 3) {
            popups.remove(0); // không để thông báo che kín bếp
        }
    }

    void paint(Graphics2D g) {
        int y = Theme.KITCHEN_Y + 40;
        for (Popup popup : popups) {
            int width = PixelFont.width(popup.text, 1) + 12;
            int top = (int) (y - popup.age * 8);
            Pixels.panel(g, (Theme.WIDTH - width) / 2, top, width, 17, popup.color.getRGB(), 0x2A1B2E);
            PixelFont.centered(g, popup.text, Theme.WIDTH / 2, top + 6, Theme.CREAM, 1);
            y += 20;
        }
    }
}

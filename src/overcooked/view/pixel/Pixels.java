package overcooked.view.pixel;

import java.awt.Color;
import java.awt.Graphics2D;

/** Vài thao tác vẽ khối thẳng hàng với lưới pixel. */
public final class Pixels {

    public static void fill(Graphics2D g, int rgb, int x, int y, int w, int h) {
        fill(g, new Color(rgb), x, y, w, h);
    }

    public static void fill(Graphics2D g, Color color, int x, int y, int w, int h) {
        g.setColor(color);
        g.fillRect(x, y, w, h);
    }

    /** Khung có viền tối, bốn góc khuyết 1 pixel. */
    public static void panel(Graphics2D g, int x, int y, int w, int h, int fill, int border) {
        fill(g, border, x + 1, y, w - 2, h);
        fill(g, border, x, y + 1, w, h - 2);
        fill(g, fill, x + 1, y + 1, w - 2, h - 2);
    }

    /** Hình bầu dục đặc, không khử răng cưa. */
    public static void oval(Graphics2D g, Color color, int cx, int cy, int rx, int ry) {
        g.setColor(color);
        for (int dy = -ry; dy <= ry; dy++) {
            double t = (double) dy / (ry + 0.5);
            int half = (int) Math.round(rx * Math.sqrt(Math.max(0, 1 - t * t)));
            g.fillRect(cx - half, cy + dy, half * 2 + 1, 1);
        }
    }

    private Pixels() {
    }
}

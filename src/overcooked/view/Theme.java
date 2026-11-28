package overcooked.view;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Kích thước, màu sắc, phông chữ dùng chung. */
final class Theme {
    static final int TILE = 72;
    static final int HUD_HEIGHT = 128;
    static final int FOOTER_HEIGHT = 48;
    static final int WIDTH = 13 * TILE;
    static final int KITCHEN_HEIGHT = 8 * TILE;
    static final int HEIGHT = HUD_HEIGHT + KITCHEN_HEIGHT + FOOTER_HEIGHT;

    static final Color FLOOR_A = new Color(0xE9DCC3);
    static final Color FLOOR_B = new Color(0xDECDAE);
    static final Color COUNTER_TOP = new Color(0xC08A55);
    static final Color COUNTER_EDGE = new Color(0x8A5C36);
    static final Color BAR_DARK = new Color(0x2B2430);
    static final Color PAPER = new Color(0xFFF6E0);
    static final Color INK = new Color(0x2B2430);
    static final Color ACCENT = new Color(0xFFC93C);
    static final Color GOOD = new Color(0x3FB950);
    static final Color BAD = new Color(0xE5484D);
    static final Color[] PLAYER_COLORS = {new Color(0x2F7DE1), new Color(0xE0533D)};

    static Font font(int size) {
        return new Font("Segoe UI", Font.BOLD, size);
    }

    static void enableSmoothing(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    static void centerText(Graphics2D g, String text, double cx, double baseline) {
        int width = g.getFontMetrics().stringWidth(text);
        g.drawString(text, (float) (cx - width / 2.0), (float) baseline);
    }

    private Theme() {
    }
}

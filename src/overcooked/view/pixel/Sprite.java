package overcooked.view.pixel;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Map;

/** Ảnh pixel được "vẽ" bằng các chuỗi ký tự; dấu chấm là trong suốt. */
public final class Sprite {
    private final BufferedImage image;

    private Sprite(BufferedImage image) {
        this.image = image;
    }

    public static Sprite of(String... rows) {
        return recolored(Map.of(), rows);
    }

    /** Như {@link #of} nhưng đổi màu vài ký tự (ví dụ áo của từng người chơi). */
    public static Sprite recolored(Map<Character, Color> overrides, String... rows) {
        int width = rows[0].length();
        BufferedImage image = new BufferedImage(width, rows.length, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < rows.length; y++) {
            if (rows[y].length() != width) {
                throw new IllegalArgumentException("Sprite lệch độ rộng ở hàng " + y + ": " + rows[y]);
            }
            for (int x = 0; x < width; x++) {
                char key = rows[y].charAt(x);
                if (key != '.') {
                    Color color = overrides.containsKey(key) ? overrides.get(key) : Palette.get(key);
                    image.setRGB(x, y, color.getRGB());
                }
            }
        }
        return new Sprite(image);
    }

    /** Bản lật ngang. */
    public Sprite mirrored() {
        int w = width();
        int h = height();
        BufferedImage flipped = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                flipped.setRGB(w - 1 - x, y, image.getRGB(x, y));
            }
        }
        return new Sprite(flipped);
    }

    public void draw(Graphics2D g, int x, int y) {
        g.drawImage(image, x, y, null);
    }

    public void drawCentered(Graphics2D g, int cx, int cy) {
        draw(g, cx - width() / 2, cy - height() / 2);
    }

    public void drawScaled(Graphics2D g, int x, int y, int scale) {
        g.drawImage(image, x, y, width() * scale, height() * scale, null);
    }

    public int width() {
        return image.getWidth();
    }

    public int height() {
        return image.getHeight();
    }
}

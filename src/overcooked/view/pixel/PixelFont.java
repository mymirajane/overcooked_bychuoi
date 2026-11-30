package overcooked.view.pixel;

import java.awt.Color;
import java.awt.Graphics2D;
import java.text.Normalizer;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Font pixel 5x7 chữ hoa, hỗ trợ tiếng Việt: tách mỗi ký tự thành chữ gốc +
 * dấu (Unicode NFD) rồi vẽ dấu lên trên / xuống dưới chữ gốc.
 * Toạ độ y là đỉnh chữ hoa; dấu chiếm thêm 4 pixel phía trên, 2 phía dưới.
 */
public final class PixelFont {
    private static final int HEIGHT = 7;
    private static final Map<Character, String[]> GLYPHS = new HashMap<>();

    private static final char GRAVE = 0x0300;
    private static final char ACUTE = 0x0301;
    private static final char CIRCUMFLEX = 0x0302;
    private static final char TILDE = 0x0303;
    private static final char BREVE = 0x0306;
    private static final char HOOK = 0x0309;
    private static final char HORN = 0x031B;
    private static final char DOT_BELOW = 0x0323;

    static {
        glyph('A', ".###.|#...#|#...#|#####|#...#|#...#|#...#");
        glyph('B', "####.|#...#|#...#|####.|#...#|#...#|####.");
        glyph('C', ".###.|#...#|#....|#....|#....|#...#|.###.");
        glyph('D', "####.|#...#|#...#|#...#|#...#|#...#|####.");
        glyph('E', "#####|#....|#....|####.|#....|#....|#####");
        glyph('F', "#####|#....|#....|####.|#....|#....|#....");
        glyph('G', ".###.|#...#|#....|#.###|#...#|#...#|.###.");
        glyph('H', "#...#|#...#|#...#|#####|#...#|#...#|#...#");
        glyph('I', "###|.#.|.#.|.#.|.#.|.#.|###");
        glyph('J', "..###|...#.|...#.|...#.|...#.|#..#.|.##..");
        glyph('K', "#...#|#..#.|#.#..|##...|#.#..|#..#.|#...#");
        glyph('L', "#....|#....|#....|#....|#....|#....|#####");
        glyph('M', "#...#|##.##|#.#.#|#.#.#|#...#|#...#|#...#");
        glyph('N', "#...#|##..#|##..#|#.#.#|#..##|#..##|#...#");
        glyph('O', ".###.|#...#|#...#|#...#|#...#|#...#|.###.");
        glyph('P', "####.|#...#|#...#|####.|#....|#....|#....");
        glyph('Q', ".###.|#...#|#...#|#...#|#.#.#|#..#.|.##.#");
        glyph('R', "####.|#...#|#...#|####.|#.#..|#..#.|#...#");
        glyph('S', ".####|#....|#....|.###.|....#|....#|####.");
        glyph('T', "#####|..#..|..#..|..#..|..#..|..#..|..#..");
        glyph('U', "#...#|#...#|#...#|#...#|#...#|#...#|.###.");
        glyph('V', "#...#|#...#|#...#|#...#|#...#|.#.#.|..#..");
        glyph('W', "#...#|#...#|#...#|#.#.#|#.#.#|#.#.#|.#.#.");
        glyph('X', "#...#|#...#|.#.#.|..#..|.#.#.|#...#|#...#");
        glyph('Y', "#...#|#...#|.#.#.|..#..|..#..|..#..|..#..");
        glyph('Z', "#####|....#|...#.|..#..|.#...|#....|#####");
        glyph('Đ', "####.|.#..#|.#..#|###.#|.#..#|.#..#|####.");
        glyph('0', ".###.|#...#|#..##|#.#.#|##..#|#...#|.###.");
        glyph('1', "..#..|.##..|..#..|..#..|..#..|..#..|.###.");
        glyph('2', ".###.|#...#|....#|...#.|..#..|.#...|#####");
        glyph('3', "####.|....#|....#|.###.|....#|....#|####.");
        glyph('4', "...#.|..##.|.#.#.|#..#.|#####|...#.|...#.");
        glyph('5', "#####|#....|####.|....#|....#|#...#|.###.");
        glyph('6', ".###.|#....|#....|####.|#...#|#...#|.###.");
        glyph('7', "#####|....#|...#.|..#..|.#...|.#...|.#...");
        glyph('8', ".###.|#...#|#...#|.###.|#...#|#...#|.###.");
        glyph('9', ".###.|#...#|#...#|.####|....#|....#|.###.");
        glyph(' ', "...|...|...|...|...|...|...");
        glyph('.', ".|.|.|.|.|.|#");
        glyph(',', "..|..|..|..|..|.#|#.");
        glyph(':', ".|.|#|.|.|#|.");
        glyph('!', "#|#|#|#|#|.|#");
        glyph('?', ".###.|#...#|....#|...#.|..#..|.....|..#..");
        glyph('+', ".....|..#..|..#..|#####|..#..|..#..|.....");
        glyph('-', "....|....|....|####|....|....|....");
        glyph('/', "....#|....#|...#.|..#..|.#...|#....|#....");
        glyph('(', ".#|#.|#.|#.|#.|#.|.#");
        glyph(')', "#.|.#|.#|.#|.#|.#|#.");
        glyph('·', ".|.|.|#|.|.|.");
        glyph('←', ".....|..#..|.#...|#####|.#...|..#..|.....");
        glyph('→', ".....|..#..|...#.|#####|...#.|..#..|.....");
        glyph('↑', "..#..|.###.|#.#.#|..#..|..#..|..#..|..#..");
        glyph('↓', "..#..|..#..|..#..|..#..|#.#.#|.###.|..#..");
    }

    private static void glyph(char c, String rows) {
        GLYPHS.put(c, rows.split("\\|"));
    }

    public static int width(String text, int scale) {
        int width = 0;
        for (char c : decompose(text).toCharArray()) {
            if (!isMark(c)) {
                width += rowsOf(c)[0].length() + 1;
            }
        }
        return Math.max(0, width - 1) * scale;
    }

    public static void draw(Graphics2D g, String text, int x, int y, Color color, int scale) {
        g.setColor(color);
        int cursor = x;
        int baseX = x;
        int baseWidth = 0;
        boolean hasHat = false;
        for (char c : decompose(text).toCharArray()) {
            if (isMark(c)) {
                hasHat |= c == CIRCUMFLEX || c == BREVE;
                mark(g, c, baseX, y, baseWidth, hasHat, scale);
                continue;
            }
            String[] rows = rowsOf(c);
            baseX = cursor;
            baseWidth = rows[0].length();
            hasHat = false;
            bitmap(g, rows, cursor, y, scale);
            cursor += (baseWidth + 1) * scale;
        }
    }

    public static void draw(Graphics2D g, String text, int x, int y, Color color) {
        draw(g, text, x, y, color, 1);
    }

    public static void centered(Graphics2D g, String text, int cx, int y, Color color, int scale) {
        draw(g, text, cx - width(text, scale) / 2, y, color, scale);
    }

    /** Chữ căn giữa có bóng đổ, dùng cho tiêu đề. */
    public static void shadowed(Graphics2D g, String text, int cx, int y, Color color, int scale) {
        centered(g, text, cx + Math.max(1, scale / 2), y + Math.max(1, scale / 2), new Color(0x2A1B2E), scale);
        centered(g, text, cx, y, color, scale);
    }

    private static String decompose(String text) {
        // NFD đặt dấu nặng trước dấu mũ; chuyển mũ lên trước để dấu thanh xếp đúng tầng
        String nfd = Normalizer.normalize(text.toUpperCase(Locale.ROOT), Normalizer.Form.NFD);
        return nfd.replaceAll("(\\u0323)([\\u0302\\u0306])", "$2$1");
    }

    private static boolean isMark(char c) {
        return c >= 0x0300 && c <= 0x036F;
    }

    private static String[] rowsOf(char c) {
        String[] rows = GLYPHS.get(c);
        return rows != null ? rows : GLYPHS.get('?');
    }

    private static void bitmap(Graphics2D g, String[] rows, int x, int y, int scale) {
        for (int row = 0; row < rows.length; row++) {
            for (int col = 0; col < rows[row].length(); col++) {
                if (rows[row].charAt(col) == '#') {
                    g.fillRect(x + col * scale, y + row * scale, scale, scale);
                }
            }
        }
    }

    private static void mark(Graphics2D g, char mark, int x, int y, int width, boolean hasHat, int scale) {
        int center = x + (width / 2) * scale;
        int toneY = y - (hasHat ? 4 : 3) * scale;
        switch (mark) {
            case CIRCUMFLEX -> bitmap(g, new String[] {".#.", "#.#"}, center - scale, y - 2 * scale, scale);
            case BREVE -> bitmap(g, new String[] {"#.#", ".#."}, center - scale, y - 2 * scale, scale);
            case ACUTE -> bitmap(g, new String[] {".#", "#."}, center, toneY, scale);
            case GRAVE -> bitmap(g, new String[] {"#.", ".#"}, center - scale, toneY, scale);
            case HOOK -> bitmap(g, new String[] {"##", ".#"}, center, toneY, scale);
            case TILDE -> bitmap(g, new String[] {".#.#", "#.#."}, center - scale, toneY, scale);
            case HORN -> bitmap(g, new String[] {"#", "#"}, x + width * scale, y - scale, scale);
            case DOT_BELOW -> g.fillRect(center, y + (HEIGHT + 1) * scale, scale, scale);
            default -> {
            }
        }
    }

    private PixelFont() {
    }
}

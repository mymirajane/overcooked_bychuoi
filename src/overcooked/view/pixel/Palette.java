package overcooked.view.pixel;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;

/** Bảng màu chung: mỗi ký tự trong sprite ứng với một màu. */
public final class Palette {
    private static final Map<Character, Color> COLORS = new HashMap<>();

    static {
        put('k', 0x2A1B2E); // viền
        put('w', 0xFFFAF0);
        put('g', 0xC8CCD8);
        put('G', 0x6E7488);
        put('r', 0xD9434E);
        put('R', 0x9C2A3F);
        put('p', 0xF59AA5);
        put('o', 0xF28C38);
        put('y', 0xFFD447);
        put('Y', 0xD9A032);
        put('b', 0xA9643A);
        put('B', 0x6B3B28);
        put('t', 0xE8A75C);
        put('T', 0xFFDCA8);
        put('l', 0xA8E05F);
        put('e', 0x5CB843);
        put('E', 0x2F7D46);
        put('c', 0x8FD8F0);
        put('u', 0x3D7FD9);
        put('U', 0x34406B);
        put('s', 0xFFD0A8);
        put('S', 0xDC9A74);
        put('m', 0x8E5BB5);
        put('x', 0x45394A);
        put('X', 0x1F1A22);
        put('1', 0x3D7FD9); // màu áo, được thay theo người chơi
        put('2', 0xFFD447); // màu khăn
    }

    private static void put(char key, int rgb) {
        COLORS.put(key, new Color(rgb));
    }

    public static Color get(char key) {
        Color color = COLORS.get(key);
        if (color == null) {
            throw new IllegalArgumentException("Không có màu cho ký tự: " + key);
        }
        return color;
    }

    private Palette() {
    }
}

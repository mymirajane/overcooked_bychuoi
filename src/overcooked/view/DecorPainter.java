package overcooked.view;

import static overcooked.view.Theme.TILE;

import java.awt.Color;
import java.awt.Graphics2D;

import overcooked.view.pixel.PixelFont;
import overcooked.view.pixel.Pixels;

/**
 * Phần trang trí: tường, cửa sổ đổi từ ngày sang đêm theo đồng hồ ván chơi,
 * biển hiệu, sàn nhà, thảm và chú chuột chạy ngang.
 *
 * <p>Tham số {@code day} chạy từ 0 (đầu ván) đến 1 (hết giờ).
 */
final class DecorPainter {
    private static final Color DAY = new Color(0x8FD8F0);
    private static final Color SUNSET = new Color(0xF59E6B);
    private static final Color NIGHT = new Color(0x2B2F66);

    // ---------- tường ----------

    void paintWall(Graphics2D g, double clock, double day) {
        int top = Theme.HUD_HEIGHT;
        int height = Theme.WALL_HEIGHT;
        Pixels.fill(g, 0xF4E1C1, 0, top, Theme.WIDTH, height);
        for (int row = 0; row < 3; row++) {
            int y = top + 8 + row * 7;
            Pixels.fill(g, 0xE2C9A0, 0, y, Theme.WIDTH, 1);
            for (int x = (row % 2) * 7; x < Theme.WIDTH; x += 14) {
                Pixels.fill(g, 0xE2C9A0, x, y - 6, 1, 6);
            }
        }
        Pixels.fill(g, 0x8F5A36, 0, top + height - 4, Theme.WIDTH, 4);
        Pixels.fill(g, 0x2A1B2E, 0, top + height - 1, Theme.WIDTH, 1);
        Pixels.fill(g, 0x2A1B2E, 0, top, Theme.WIDTH, 1);

        paintWindow(g, 14, top + 6, clock, day);
        paintUtensils(g, 62, top + 4, clock);
        paintClock(g, 110, top + 15, day);
        paintSign(g, 125, top + 5, clock);
        paintHood(g, Theme.KITCHEN_X + 8 * TILE, top);
        paintWindow(g, 280, top + 6, clock, day);
        paintBunting(g, top + 1);
        paintMouse(g, top + height - 11, clock);
    }

    private void paintWindow(Graphics2D g, int x, int y, double clock, double day) {
        int w = 28;
        int h = 18;
        Pixels.fill(g, 0x2A1B2E, x - 2, y - 2, w + 4, h + 4);
        Pixels.fill(g, 0x8F5A36, x - 1, y - 1, w + 2, h + 2);
        Color sky = day < 0.65 ? mix(DAY, SUNSET, Math.max(0, (day - 0.35) / 0.3))
                : mix(SUNSET, NIGHT, Math.min(1, (day - 0.65) / 0.25));
        Pixels.fill(g, sky, x, y, w, h);

        if (day < 0.75) {
            int sunY = y + 2 + (int) (day * 16);
            Pixels.oval(g, Theme.ACCENT, x + 19, sunY + 3, 3, 3);
            int cloud = (int) (clock * 3) % 20;
            Pixels.fill(g, Theme.CREAM, x + cloud, y + 4, 7, 2);
            Pixels.fill(g, Theme.CREAM, x + cloud + 2, y + 3, 3, 1);
        } else {
            Pixels.oval(g, Theme.CREAM, x + 20, y + 5, 3, 3);
            Pixels.oval(g, sky, x + 18, y + 4, 2, 2);
            int[][] stars = {{4, 3}, {9, 8}, {14, 2}, {25, 11}};
            for (int i = 0; i < stars.length; i++) {
                if (Math.sin(clock * 3 + i * 2) > -0.5) {
                    Pixels.fill(g, Theme.CREAM, x + stars[i][0], y + stars[i][1], 1, 1);
                }
            }
        }
        // đồi cây phía xa
        Pixels.oval(g, new Color(0x2F7D46), x + 7, y + h - 1, 7, 3);
        Pixels.oval(g, new Color(0x256339), x + 20, y + h - 1, 7, 4);
        Pixels.fill(g, 0x8F5A36, x, y + h, w, 1);
        Pixels.fill(g, 0x8F5A36, x + w / 2, y, 1, h);
        // rèm
        Pixels.fill(g, Theme.BAD, x, y, 3, h - 5);
        Pixels.fill(g, Theme.BAD, x + w - 3, y, 3, h - 5);
        Pixels.fill(g, Theme.ACCENT, x, y + h - 9, 3, 1);
        Pixels.fill(g, Theme.ACCENT, x + w - 3, y + h - 9, 3, 1);
    }

    private void paintUtensils(Graphics2D g, int x, int y, double clock) {
        Pixels.fill(g, 0x6E7488, x - 6, y + 4, 40, 2);
        int swing = Math.sin(clock * 1.5) > 0.6 ? 1 : 0;
        // chảo
        Pixels.fill(g, 0x2A1B2E, x, y + 6, 1, 4);
        Pixels.oval(g, new Color(0x2A1B2E), x + swing, y + 15, 6, 5);
        Pixels.oval(g, new Color(0x6E7488), x + swing, y + 15, 4, 3);
        // vá
        Pixels.fill(g, 0x6E7488, x + 14, y + 6, 1, 10);
        Pixels.oval(g, new Color(0x6E7488), x + 14, y + 17, 3, 2);
        // phới đánh trứng
        Pixels.fill(g, 0x8F5A36, x + 25, y + 6, 2, 7);
        Pixels.fill(g, 0x6E7488, x + 23, y + 13, 1, 7);
        Pixels.fill(g, 0x6E7488, x + 28, y + 13, 1, 7);
        Pixels.fill(g, 0x6E7488, x + 24, y + 20, 4, 1);
        Pixels.fill(g, 0x6E7488, x + 26, y + 13, 1, 7);
    }

    private void paintClock(Graphics2D g, int cx, int cy, double day) {
        Pixels.oval(g, Theme.INK, cx, cy, 9, 9);
        Pixels.oval(g, Theme.CREAM, cx, cy, 7, 7);
        double angle = -Math.PI / 2 + day * Math.PI * 2;
        for (int i = 0; i <= 5; i++) {
            Pixels.fill(g, Theme.BAD, cx + (int) Math.round(Math.cos(angle) * i),
                    cy + (int) Math.round(Math.sin(angle) * i), 1, 1);
        }
        Pixels.fill(g, Theme.INK, cx, cy, 1, 1);
    }

    private void paintSign(Graphics2D g, int x, int y, double clock) {
        int w = 66;
        Pixels.fill(g, 0x2A1B2E, x + 8, y - 5, 1, 6);
        Pixels.fill(g, 0x2A1B2E, x + w - 9, y - 5, 1, 6);
        Pixels.panel(g, x, y, w, 20, 0x6B3B28, 0x2A1B2E);
        Pixels.panel(g, x + 2, y + 2, w - 4, 16, 0x34574A, 0x2A1B2E);
        PixelFont.centered(g, "BẾP CHUỐI", x + w / 2, y + 8, Theme.ACCENT, 1);
        // đèn quanh biển nhấp nháy luân phiên
        int frame = (int) (clock * 3);
        for (int i = 0; i < 9; i++) {
            Color bulb = (i + frame) % 2 == 0 ? Theme.ACCENT : Theme.CREAM;
            Pixels.fill(g, bulb, x + 3 + i * 7, y, 2, 2);
            Pixels.fill(g, bulb, x + 3 + i * 7, y + 18, 2, 2);
        }
    }

    /** Máy hút mùi phía trên ba bếp nấu. */
    private void paintHood(Graphics2D g, int x, int top) {
        int w = 3 * TILE;
        Pixels.fill(g, 0x2A1B2E, x + w / 2 - 9, top, 18, 14);
        Pixels.fill(g, 0xAAB0C0, x + w / 2 - 8, top, 16, 14);
        for (int i = 0; i < 12; i++) {
            Pixels.fill(g, 0x2A1B2E, x + 12 - i, top + 13 + i, w - 24 + 2 * i, 1);
            if (i > 0 && i < 11) {
                Pixels.fill(g, i < 3 ? 0xE4E7EF : 0xAAB0C0, x + 13 - i, top + 13 + i, w - 26 + 2 * i, 1);
            }
        }
        for (int i = 0; i < 9; i++) {
            Pixels.fill(g, 0x6E7488, x + 12 + i * 6, top + 19, 3, 2);
        }
    }

    private void paintBunting(Graphics2D g, int y) {
        Color[] colors = {Theme.BAD, Theme.ACCENT, new Color(0x3D7FD9), Theme.GOOD};
        for (int i = 0; i * 10 < Theme.WIDTH; i++) {
            int x = i * 10;
            if (x > 112 && x < 276) {
                continue; // chừa chỗ cho biển hiệu và máy hút mùi
            }
            int sag = i % 4 == 1 || i % 4 == 2 ? 1 : 0;
            Pixels.fill(g, Theme.INK, x, y + sag, 10, 1);
            for (int row = 0; row < 4; row++) {
                Pixels.fill(g, colors[i % colors.length], x + 1 + row, y + 1 + sag + row, 7 - 2 * row, 1);
            }
        }
    }

    /** Cứ 17 giây một chú chuột chạy dọc chân tường. */
    private void paintMouse(Graphics2D g, int y, double clock) {
        double t = (clock % 17) / 5.0;
        if (t < 1) {
            int x = (int) (t * (Theme.WIDTH + 24)) - 12;
            Sprites.MOUSE.draw(g, x, y + ((int) (clock * 12) % 2));
        }
    }

    // ---------- viền hai bên ----------

    void paintSides(Graphics2D g) {
        for (int x : new int[] {0, Theme.WIDTH - Theme.SIDE}) {
            Pixels.fill(g, 0x8F5A36, x, Theme.KITCHEN_Y, Theme.SIDE, Theme.KITCHEN_HEIGHT);
            for (int y = Theme.KITCHEN_Y; y < Theme.KITCHEN_Y + Theme.KITCHEN_HEIGHT; y += 8) {
                Pixels.fill(g, 0x6E4229, x, y, Theme.SIDE, 1);
            }
        }
    }

    // ---------- sàn (toạ độ trong khu bếp) ----------

    void paintFloor(Graphics2D g) {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 13; col++) {
                int x = col * TILE;
                int y = row * TILE;
                boolean prepSide = col <= 6; // bên sơ chế gạch ấm, bên nấu gạch mát
                int a = prepSide ? 0xEBCB9C : 0xCBE4DE;
                int b = prepSide ? 0xDDB783 : 0xB4D4CE;
                int half = TILE / 2;
                for (int i = 0; i < 4; i++) {
                    int tx = x + (i % 2) * half;
                    int ty = y + (i / 2) * half;
                    boolean even = (i % 2 + i / 2) % 2 == 0;
                    Pixels.fill(g, even ? a : b, tx, ty, half, half);
                    Pixels.fill(g, 0x00000000 | (prepSide ? 0xF5DDB6 : 0xE2F2EE), tx, ty, half, 1);
                }
                int speck = (col * 31 + row * 17) % 19;
                Pixels.fill(g, prepSide ? 0xC99F6C : 0x97BCB6, x + 3 + speck, y + 4 + (speck * 7) % 16, 2, 1);
            }
        }
        paintRug(g, 3 * TILE + 12, 4 * TILE, 0xD9434E, 0xF59AA5);
        paintRug(g, 9 * TILE + 12, 4 * TILE, 0x3D7FD9, 0x8FD8F0);
    }

    private void paintRug(Graphics2D g, int cx, int cy, int outer, int inner) {
        Pixels.oval(g, new Color(outer), cx, cy, 36, 25);
        Pixels.oval(g, Theme.CREAM, cx, cy, 32, 21);
        Pixels.oval(g, new Color(inner), cx, cy, 29, 18);
        // hoa văn quả trám: nhìn là biết thảm, không bị nhầm là đồ vật nhặt được
        for (int dx = -16; dx <= 16; dx += 16) {
            int size = dx == 0 ? 7 : 4;
            for (int row = -size; row <= size; row++) {
                int half = size - Math.abs(row);
                Pixels.fill(g, Theme.CREAM, cx + dx - half, cy + row, half * 2 + 1, 1);
            }
            Pixels.fill(g, new Color(outer), cx + dx - 1, cy - 1, 3, 3);
        }
    }

    // ---------- ánh sáng ----------

    /** Trời tối dần: phủ lớp xanh đêm và bật đèn vàng. */
    void paintNight(Graphics2D g, double day) {
        double night = Math.max(0, Math.min(1, (day - 0.6) / 0.3));
        if (night <= 0) {
            return;
        }
        Pixels.fill(g, new Color(30, 25, 90, (int) (60 * night)), 0, 0, Theme.KITCHEN_WIDTH, Theme.KITCHEN_HEIGHT);
        Color glow = new Color(255, 200, 80, (int) (22 * night));
        for (int cx : new int[] {3 * TILE + 12, 9 * TILE + 12}) {
            Pixels.oval(g, glow, cx, 4 * TILE, 52, 44);
            Pixels.oval(g, glow, cx, 4 * TILE, 34, 28);
        }
    }

    private static Color mix(Color a, Color b, double t) {
        double k = Math.max(0, Math.min(1, t));
        return new Color(
                (int) (a.getRed() + (b.getRed() - a.getRed()) * k),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * k),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * k));
    }
}

package overcooked.view;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;

import overcooked.model.order.Recipe;
import overcooked.model.order.ScoreBoard;
import overcooked.view.pixel.PixelFont;
import overcooked.view.pixel.Pixels;

/** Các màn phủ lên trên: tiêu đề, tạm dừng, kết thúc. */
final class OverlayPainter {
    private static final int MID = Theme.WIDTH / 2;
    private final HudPainter hud = new HudPainter();

    void paintTitle(Graphics2D g, double clock) {
        backdrop(g, clock);

        // logo nhiều lớp
        PixelFont.centered(g, "OVERCOOKED", MID + 3, 17, Theme.INK, 4);
        PixelFont.centered(g, "OVERCOOKED", MID, 16, Theme.BAD, 4);
        PixelFont.centered(g, "OVERCOOKED", MID - 1, 14, Theme.ACCENT, 4);
        PixelFont.shadowed(g, "BY CHUOI · 2 NGƯỜI 1 BÀN PHÍM", MID, 50, Theme.CREAM, 1);

        Recipe[] menu = Recipe.values();
        int x = 10;
        for (Recipe recipe : menu) {
            hud.paintRecipe(g, recipe, x, 64, 96);
            x += 102;
        }

        controls(g, 0, 10, "DI CHUYỂN: W A S D", "CẦM / ĐẶT: E", "THÁI: GIỮ F");
        controls(g, 1, 163, "DI CHUYỂN: ←↑↓→", "CẦM / ĐẶT: ENTER", "THÁI: GIỮ SHIFT");

        int hop = (int) Math.abs(Math.sin(clock * 4) * 5);
        Sprites.BANANA_CHEF.drawScaled(g, 14, 192 - hop, 2);
        Sprites.BANANA_CHEF.mirrored().drawScaled(g, Theme.WIDTH - 50, 192 - (5 - hop), 2);
        PixelFont.shadowed(g, "P1 SƠ CHẾ · P2 NẤU VÀ GIAO", MID, 200, Theme.CREAM, 1);
        PixelFont.shadowed(g, "CHUYỀN ĐỒ QUA BÀN GIỮA", MID, 215, Theme.CREAM, 1);

        if (Math.sin(clock * 4) > -0.6) {
            PixelFont.shadowed(g, "NHẤN ENTER ĐỂ NẤU", MID, 240, Theme.ACCENT, 2);
        }
        PixelFont.centered(g, "PHÍM KHÔNG ĂN? HÃY TẮT UNIKEY", MID, 269, Theme.MUTED, 1);
    }

    /** Nền sọc chéo trôi chậm. */
    private void backdrop(Graphics2D g, double clock) {
        Pixels.fill(g, 0x4A3157, 0, 0, Theme.WIDTH, Theme.HEIGHT);
        int shift = (int) (clock * 8) % 32;
        Color stripe = new Color(0x55395F);
        for (int y = 0; y < Theme.HEIGHT; y += 2) {
            for (int x = -64 + (y + shift) % 32; x < Theme.WIDTH; x += 32) {
                Pixels.fill(g, stripe, x, y, 14, 2);
            }
        }
    }

    private void controls(Graphics2D g, int player, int x, String... lines) {
        Pixels.panel(g, x, 124, 147, 58, Theme.PLAYER_COLORS[player].getRGB(), 0x2A1B2E);
        Sprites.CHEFS[player].down[0].drawScaled(g, x + 3, 130, 1);
        PixelFont.draw(g, "NGƯỜI CHƠI " + (player + 1), x + 24, 130, Theme.ACCENT);
        for (int i = 0; i < lines.length; i++) {
            PixelFont.draw(g, lines[i], x + 24, 144 + i * 13, Theme.CREAM);
        }
    }

    void paintPause(Graphics2D g) {
        dim(g, 150);
        Pixels.panel(g, MID - 90, 100, 180, 84, 0x4A3157, 0x2A1B2E);
        PixelFont.shadowed(g, "TẠM DỪNG", MID, 114, Theme.ACCENT, 3);
        PixelFont.centered(g, "P / ESC: CHƠI TIẾP", MID, 148, Theme.CREAM, 1);
        PixelFont.centered(g, "R: CHƠI LẠI TỪ ĐẦU", MID, 164, Theme.CREAM, 1);
    }

    void paintGameOver(Graphics2D g, ScoreBoard board, double clock) {
        dim(g, 170);
        Pixels.panel(g, MID - 110, 56, 220, 180, 0x4A3157, 0x2A1B2E);
        PixelFont.shadowed(g, "HẾT GIỜ!", MID, 70, Theme.CREAM, 3);

        for (int i = 0; i < 3; i++) {
            int x = MID - 52 + i * 38;
            if (i < board.stars()) {
                int hop = Math.sin(clock * 5 - i) > 0.8 ? 2 : 0;
                Sprites.STAR.drawScaled(g, x, 102 - hop, 2);
            } else {
                Graphics2D faded = (Graphics2D) g.create();
                faded.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.25f));
                Sprites.STAR.drawScaled(faded, x, 102, 2);
                faded.dispose();
            }
        }
        PixelFont.shadowed(g, board.getScore() + " ĐIỂM", MID, 142, Theme.ACCENT, 2);
        PixelFont.centered(g, "MÓN ĐÃ GIAO: " + board.getCompleted(), MID, 170, Theme.CREAM, 1);
        PixelFont.centered(g, "ĐƠN BỊ LỠ: " + board.getMissed(), MID, 185, Theme.CREAM, 1);
        PixelFont.centered(g, "R: CHƠI LẠI · ESC: MÀN CHÍNH", MID, 214, Theme.MUTED, 1);
        Sprites.BANANA_CHEF.drawScaled(g, MID - 106, 142, 2);
    }

    private void dim(Graphics2D g, int alpha) {
        Pixels.fill(g, new Color(22, 18, 28, alpha), 0, 0, Theme.WIDTH, Theme.HEIGHT);
    }
}

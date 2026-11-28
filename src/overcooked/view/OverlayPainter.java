package overcooked.view;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;

import overcooked.model.order.Recipe;
import overcooked.model.order.ScoreBoard;

/** Các màn phủ lên trên: tiêu đề, tạm dừng, kết thúc. */
final class OverlayPainter {
    private final HudPainter hud = new HudPainter();

    void paintTitle(Graphics2D g) {
        dim(g, 240);
        double mid = Theme.WIDTH / 2.0;
        g.setColor(Theme.ACCENT);
        g.setFont(Theme.font(58));
        Theme.centerText(g, "OVERCOOKED", mid, 120);
        g.setColor(Color.WHITE);
        g.setFont(Theme.font(22));
        Theme.centerText(g, "by chuoi  ·  2 người chơi chung một bàn phím", mid, 158);

        Recipe[] menu = Recipe.values();
        int total = menu.length * HudPainter.CARD_WIDTH + (menu.length - 1) * 24;
        int x = (Theme.WIDTH - total) / 2;
        for (Recipe recipe : menu) {
            hud.paintCard(g, recipe, -1, x, 196);
            x += HudPainter.CARD_WIDTH + 24;
        }

        controls(g, 0, "NGƯỜI CHƠI 1", new String[] {"Di chuyển:  W A S D", "Cầm / đặt:  E", "Thái:  giữ F"}, 150);
        controls(g, 1, "NGƯỜI CHƠI 2", new String[] {"Di chuyển:  ↑ ↓ ← →", "Cầm / đặt:  Enter", "Thái:  giữ Shift"}, 510);

        g.setColor(new Color(0xE9DCC3));
        g.setFont(Theme.font(16));
        Theme.centerText(g, "P1 lấy và thái nguyên liệu bên trái, chuyền qua bàn giữa.", mid, 524);
        Theme.centerText(g, "P2 nướng thịt, xếp đĩa và giao món bên phải. Đừng để cháy!", mid, 550);

        g.setColor(Theme.ACCENT);
        g.setFont(Theme.font(26));
        Theme.centerText(g, "Nhấn ENTER để bắt đầu", mid, 620);
        g.setColor(new Color(0xBFB4C9));
        g.setFont(Theme.font(13));
        Theme.centerText(g, "Nếu phím không ăn, hãy tắt bộ gõ tiếng Việt (Unikey) rồi thử lại.", mid, 656);
    }

    private void controls(Graphics2D g, int player, String title, String[] lines, int x) {
        g.setColor(Theme.PLAYER_COLORS[player]);
        g.fillRoundRect(x, 346, 276, 140, 18, 18);
        g.setColor(Color.WHITE);
        g.setFont(Theme.font(18));
        Theme.centerText(g, title, x + 138, 376);
        g.setFont(Theme.font(15));
        for (int i = 0; i < lines.length; i++) {
            g.drawString(lines[i], x + 40, 408 + i * 26);
        }
    }

    void paintPause(Graphics2D g) {
        dim(g, 170);
        g.setColor(Color.WHITE);
        g.setFont(Theme.font(46));
        Theme.centerText(g, "TẠM DỪNG", Theme.WIDTH / 2.0, 360);
        g.setFont(Theme.font(20));
        Theme.centerText(g, "P / Esc: chơi tiếp      R: chơi lại từ đầu", Theme.WIDTH / 2.0, 410);
    }

    void paintGameOver(Graphics2D g, ScoreBoard board) {
        dim(g, 215);
        double mid = Theme.WIDTH / 2.0;
        g.setColor(Color.WHITE);
        g.setFont(Theme.font(48));
        Theme.centerText(g, "HẾT GIỜ!", mid, 220);

        for (int i = 0; i < 3; i++) {
            g.setColor(i < board.stars() ? Theme.ACCENT : new Color(0x5A5160));
            g.fill(star(mid + (i - 1) * 100, 300, 42));
        }

        g.setColor(Theme.ACCENT);
        g.setFont(Theme.font(40));
        Theme.centerText(g, board.getScore() + " điểm", mid, 405);
        g.setColor(Color.WHITE);
        g.setFont(Theme.font(20));
        Theme.centerText(g, "Món đã giao: " + board.getCompleted() + "      Đơn bị lỡ: " + board.getMissed(), mid, 450);
        Theme.centerText(g, "R: chơi lại      Esc: về màn hình chính", mid, 530);
    }

    private static Path2D star(double cx, double cy, double radius) {
        Path2D path = new Path2D.Double();
        for (int i = 0; i < 10; i++) {
            double angle = -Math.PI / 2 + i * Math.PI / 5;
            double r = i % 2 == 0 ? radius : radius * 0.45;
            double x = cx + Math.cos(angle) * r;
            double y = cy + Math.sin(angle) * r;
            if (i == 0) {
                path.moveTo(x, y);
            } else {
                path.lineTo(x, y);
            }
        }
        path.closePath();
        return path;
    }

    private void dim(Graphics2D g, int alpha) {
        g.setColor(new Color(22, 18, 28, alpha));
        g.fillRect(0, 0, Theme.WIDTH, Theme.HEIGHT);
    }
}

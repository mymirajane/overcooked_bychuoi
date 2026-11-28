package overcooked.view;

import static overcooked.view.Theme.TILE;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import overcooked.model.GameWorld;
import overcooked.model.KitchenMap;
import overcooked.model.Player;
import overcooked.model.item.IngredientKey;
import overcooked.model.item.IngredientType;
import overcooked.model.item.Item;
import overcooked.model.item.Stage;
import overcooked.model.station.Station;
import overcooked.model.station.StationKind;

/** Vẽ khu bếp: sàn, quầy, đồ trên quầy, đầu bếp, thanh tiến độ. */
final class KitchenPainter {

    void paint(Graphics2D g, GameWorld world, double clock) {
        KitchenMap map = world.getMap();
        paintFloor(g, map);
        for (Station station : map.getStations()) {
            paintStation(g, station, clock);
        }
        paintTargets(g, world);

        List<Player> players = world.getPlayers();
        List<Player> backToFront = new ArrayList<>(players);
        backToFront.sort(Comparator.comparingDouble(Player::getY));
        for (Player player : backToFront) {
            paintPlayer(g, player, players.indexOf(player), clock);
        }
        // vẽ sau cùng để không bị quầy hay đầu bếp che mất
        for (Station station : map.getStations()) {
            paintStatus(g, station, clock);
        }
    }

    private void paintFloor(Graphics2D g, KitchenMap map) {
        for (int row = 0; row < map.getRows(); row++) {
            for (int col = 0; col < map.getCols(); col++) {
                g.setColor((row + col) % 2 == 0 ? Theme.FLOOR_A : Theme.FLOOR_B);
                g.fillRect(col * TILE, row * TILE, TILE, TILE);
            }
        }
    }

    private void paintStation(Graphics2D g, Station station, double clock) {
        int x = station.getCol() * TILE;
        int y = station.getRow() * TILE;
        double cx = x + TILE / 2.0;
        double cy = y + TILE / 2.0;

        g.setColor(Theme.COUNTER_EDGE);
        g.fill(new RoundRectangle2D.Double(x + 1, y + 1, TILE - 2, TILE - 2, 12, 12));
        g.setColor(Theme.COUNTER_TOP);
        g.fill(new RoundRectangle2D.Double(x + 3, y + 3, TILE - 6, TILE - 11, 10, 10));

        switch (station.kind()) {
            case CRATE -> paintCrate(g, station.supplies(), x, y);
            case CHOPPING -> paintBoard(g, x, y, station.getItem() == null);
            case STOVE -> paintStove(g, station.getItem() != null, cx, cy, x, y, clock);
            case PLATES -> paintPlateStack(g, cx, cy);
            case DELIVERY -> paintDelivery(g, x, y, clock);
            case TRASH -> paintTrash(g, cx, cy);
            case COUNTER -> {
            }
        }
        if (station.getItem() != null) {
            ItemPainter.paint(g, station.getItem(), cx, cy - 4, TILE * 0.52);
        }
    }

    private void paintCrate(Graphics2D g, IngredientType type, int x, int y) {
        g.setColor(new Color(0x7A4E2B));
        g.fillRoundRect(x + 6, y + 5, TILE - 12, TILE - 14, 8, 8);
        g.setColor(new Color(0xA9743F));
        g.setStroke(new BasicStroke(5f));
        g.drawRoundRect(x + 9, y + 8, TILE - 18, TILE - 20, 6, 6);
        ItemPainter.paintIngredient(g, new IngredientKey(type, Stage.RAW), x + TILE / 2.0, y + TILE * 0.4, TILE * 0.46);
        g.setColor(new Color(0, 0, 0, 170));
        g.fillRoundRect(x + 5, y + TILE - 24, TILE - 10, 18, 8, 8);
        g.setColor(Color.WHITE);
        g.setFont(Theme.font(12));
        Theme.centerText(g, type.label(), x + TILE / 2.0, y + TILE - 11);
    }

    private void paintBoard(Graphics2D g, int x, int y, boolean empty) {
        g.setColor(new Color(0xF2D9A6));
        g.fillRoundRect(x + 9, y + 12, TILE - 18, TILE - 28, 10, 10);
        g.setColor(new Color(0xC9A56B));
        g.setStroke(new BasicStroke(2f));
        g.drawRoundRect(x + 9, y + 12, TILE - 18, TILE - 28, 10, 10);
        // con dao: nằm giữa khi thớt trống, dạt sang mép khi có đồ
        double kx = empty ? x + TILE * 0.52 : x + TILE * 0.8;
        g.setColor(new Color(0xB8C2CC));
        g.fill(new RoundRectangle2D.Double(kx - 5, y + 14, 10, 26, 8, 8));
        g.setColor(new Color(0x3A2A20));
        g.fill(new RoundRectangle2D.Double(kx - 4, y + 38, 8, 18, 4, 4));
    }

    private void paintStove(Graphics2D g, boolean busy, double cx, double cy, int x, int y, double clock) {
        g.setColor(new Color(0x4A4E57));
        g.fillRoundRect(x + 4, y + 4, TILE - 8, TILE - 12, 10, 10);
        g.setColor(new Color(0x1E2025));
        g.fill(new Ellipse2D.Double(cx - 25, cy - 29, 50, 50));
        if (busy) {
            double pulse = 2 * Math.sin(clock * 12);
            g.setColor(new Color(0xFF7A1A));
            g.fill(new Ellipse2D.Double(cx - 23 - pulse / 2, cy - 27 - pulse / 2, 46 + pulse, 46 + pulse));
            g.setColor(new Color(0x2C2E34));
            g.fill(new Ellipse2D.Double(cx - 18, cy - 22, 36, 36));
        } else {
            g.setColor(new Color(0x6B707B));
            g.setStroke(new BasicStroke(3f));
            g.draw(new Ellipse2D.Double(cx - 17, cy - 21, 34, 34));
            g.draw(new Ellipse2D.Double(cx - 8, cy - 12, 16, 16));
        }
        g.setColor(new Color(0xE5484D));
        g.fillOval(x + 16, y + TILE - 20, 8, 8);
        g.fillOval(x + TILE - 24, y + TILE - 20, 8, 8);
    }

    private void paintPlateStack(Graphics2D g, double cx, double cy) {
        for (int i = 2; i >= 0; i--) {
            g.setColor(new Color(0x9FB0BC));
            g.fill(new Ellipse2D.Double(cx - 26, cy - 22 + i * 7, 52, 36));
            g.setColor(Color.WHITE);
            g.fill(new Ellipse2D.Double(cx - 25, cy - 23 + i * 7, 50, 33));
        }
        g.setColor(new Color(0xC9D3DA));
        g.setStroke(new BasicStroke(2f));
        g.draw(new Ellipse2D.Double(cx - 17, cy - 18, 34, 22));
    }

    private void paintDelivery(Graphics2D g, int x, int y, double clock) {
        g.setColor(new Color(0x2E9E5B));
        g.fillRect(x + 4, y + 2, TILE - 8, TILE - 4);
        g.setColor(new Color(255, 255, 255, 200));
        double shift = (clock * 24) % 12;
        Path2D arrow = new Path2D.Double();
        double ax = x + 14 + shift;
        double ay = y + TILE * 0.4;
        arrow.moveTo(ax, ay - 7);
        arrow.lineTo(ax + 18, ay - 7);
        arrow.lineTo(ax + 18, ay - 15);
        arrow.lineTo(ax + 34, ay);
        arrow.lineTo(ax + 18, ay + 15);
        arrow.lineTo(ax + 18, ay + 7);
        arrow.lineTo(ax, ay + 7);
        arrow.closePath();
        g.fill(arrow);
        g.setFont(Theme.font(13));
        Theme.centerText(g, "GIAO", x + TILE / 2.0, y + TILE - 10);
    }

    private void paintTrash(Graphics2D g, double cx, double cy) {
        g.setColor(new Color(0x5C6672));
        Path2D bin = new Path2D.Double();
        bin.moveTo(cx - 19, cy - 16);
        bin.lineTo(cx + 19, cy - 16);
        bin.lineTo(cx + 14, cy + 24);
        bin.lineTo(cx - 14, cy + 24);
        bin.closePath();
        g.fill(bin);
        g.setColor(new Color(0x3E4651));
        g.fill(new RoundRectangle2D.Double(cx - 23, cy - 24, 46, 9, 6, 6));
        g.fill(new RoundRectangle2D.Double(cx - 7, cy - 29, 14, 7, 4, 4));
        g.setColor(new Color(0xAEB8C4));
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = -1; i <= 1; i++) {
            g.draw(new Line2D.Double(cx + i * 9, cy - 9, cx + i * 7.5, cy + 16));
        }
    }

    /** Viền màu quanh quầy mà mỗi người đang nhắm tới. */
    private void paintTargets(Graphics2D g, GameWorld world) {
        List<Player> players = world.getPlayers();
        for (int i = 0; i < players.size(); i++) {
            Station target = players.get(i).targetStation(world.getMap());
            if (target == null) {
                continue;
            }
            g.setColor(Theme.PLAYER_COLORS[i]);
            g.setStroke(new BasicStroke(4f));
            g.drawRoundRect(target.getCol() * TILE + 3, target.getRow() * TILE + 3, TILE - 6, TILE - 6, 12, 12);
        }
    }

    private void paintPlayer(Graphics2D g, Player player, int index, double clock) {
        double cx = player.getX() * TILE;
        double cy = player.getY() * TILE;
        int dx = player.getFacing().dx;
        int dy = player.getFacing().dy;
        Color color = Theme.PLAYER_COLORS[index];

        g.setColor(new Color(0, 0, 0, 50));
        g.fill(new Ellipse2D.Double(cx - 23, cy + 8, 46, 18));

        if (player.getHeld() != null && dy < 0) {
            paintHeld(g, player.getHeld(), cx, cy, dx, dy); // quay lưng: đồ nằm phía sau
        }

        g.setColor(color);
        g.fill(new Ellipse2D.Double(cx - 22, cy - 12, 44, 36));
        g.setColor(color.darker());
        g.setStroke(new BasicStroke(2f));
        g.draw(new Ellipse2D.Double(cx - 22, cy - 12, 44, 36));

        // đầu
        g.setColor(new Color(0xF5C9A0));
        g.fill(new Ellipse2D.Double(cx - 15, cy - 27, 30, 29));
        if (dy >= 0) {
            g.setColor(Theme.INK);
            g.fill(new Ellipse2D.Double(cx - 8 + dx * 6, cy - 14, 4.5, 6));
            g.fill(new Ellipse2D.Double(cx + 4 + dx * 6, cy - 14, 4.5, 6));
        }
        // mũ đầu bếp
        g.setColor(Color.WHITE);
        g.fill(new Ellipse2D.Double(cx - 19, cy - 45, 20, 18));
        g.fill(new Ellipse2D.Double(cx - 10, cy - 50, 20, 20));
        g.fill(new Ellipse2D.Double(cx - 1, cy - 45, 20, 18));
        g.fill(new RoundRectangle2D.Double(cx - 13, cy - 36, 26, 14, 6, 6));
        g.setColor(new Color(0xC9D3DA));
        g.draw(new Line2D.Double(cx - 12, cy - 25, cx + 12, cy - 25));

        if (player.getHeld() != null && dy >= 0) {
            paintHeld(g, player.getHeld(), cx, cy, dx, dy);
        }
        if (player.isWorking()) {
            double bob = Math.abs(Math.sin(clock * 18)) * 8;
            g.setColor(new Color(0xB8C2CC));
            g.fill(new RoundRectangle2D.Double(cx + dx * 34 - 4, cy + dy * 30 - 18 - bob, 8, 20, 6, 6));
        }

        // nhãn P1 / P2 (đặt thấp hơn đồ đang cầm để không bị che)
        g.setColor(color);
        g.fillRoundRect((int) cx - 13, (int) cy + 26, 26, 15, 8, 8);
        g.setColor(Color.WHITE);
        g.setFont(Theme.font(11));
        Theme.centerText(g, player.getName(), cx, cy + 38);
    }

    private void paintHeld(Graphics2D g, Item item, double cx, double cy, int dx, int dy) {
        double hx = cx + dx * 26;
        double hy = cy + (dy > 0 ? 14 : dy < 0 ? -34 : 4);
        ItemPainter.paint(g, item, hx, hy, TILE * 0.4);
        paintBadges(g, item, cx, cy - 62);
    }

    /** Dãy biểu tượng nhỏ cho biết trong đĩa đang có gì. */
    private void paintBadges(Graphics2D g, Item item, double cx, double cy) {
        List<IngredientKey> keys = item.contents();
        if (!item.isServable() || keys.isEmpty()) {
            return;
        }
        double step = 19;
        double x = cx - step * (keys.size() - 1) / 2;
        for (IngredientKey key : keys) {
            g.setColor(Color.WHITE);
            g.fill(new Ellipse2D.Double(x - 10, cy - 10, 20, 20));
            g.setColor(Theme.INK);
            g.setStroke(new BasicStroke(1.2f));
            g.draw(new Ellipse2D.Double(x - 10, cy - 10, 20, 20));
            ItemPainter.paintIngredient(g, key, x, cy, 15);
            x += step;
        }
    }

    private void paintStatus(Graphics2D g, Station station, double clock) {
        Item item = station.getItem();
        if (item == null) {
            return;
        }
        double x = station.getCol() * TILE;
        double y = station.getRow() * TILE;
        paintBadges(g, item, x + TILE / 2.0, y + TILE - 12);

        boolean onStove = station.kind() == StationKind.STOVE;
        List<IngredientKey> keys = item.contents();
        Stage stage = keys.isEmpty() ? null : keys.get(0).stage();

        if (onStove && stage == Stage.BURNT) {
            for (int i = 0; i < 3; i++) {
                double rise = (clock * 30 + i * 14) % 42;
                g.setColor(new Color(60, 60, 60, (int) (190 - rise * 4)));
                g.fill(new Ellipse2D.Double(x + 20 + i * 12, y + 30 - rise, 18, 18));
            }
            return;
        }

        boolean burning = onStove && stage == Stage.COOKED;
        double progress = item.progress();
        if (progress > 0 || burning) {
            g.setColor(Theme.INK);
            g.fill(new RoundRectangle2D.Double(x + 7, y + 3, TILE - 14, 11, 8, 8));
            g.setColor(burning ? Theme.BAD : onStove ? Theme.GOOD : Theme.ACCENT);
            g.fill(new RoundRectangle2D.Double(x + 9, y + 5, (TILE - 18) * Math.min(1, progress), 7, 5, 5));
        }
        // chín thì hiện dấu tích; sắp cháy thì dấu chấm than nhấp nháy nhanh dần
        if (burning) {
            double speed = progress > 0.55 ? 16 : 0;
            if (speed == 0) {
                checkMark(g, x + TILE - 14, y + 24);
            } else if (Math.sin(clock * speed) > -0.2) {
                g.setColor(Theme.BAD);
                g.fill(new Ellipse2D.Double(x + TILE - 26, y + 14, 22, 22));
                g.setColor(Color.WHITE);
                g.setFont(Theme.font(16));
                Theme.centerText(g, "!", x + TILE - 15, y + 31);
            }
        }
    }

    private void checkMark(Graphics2D g, double cx, double cy) {
        g.setColor(Theme.GOOD);
        g.fill(new Ellipse2D.Double(cx - 11, cy - 11, 22, 22));
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(cx - 5, cy, cx - 1, cy + 4));
        g.draw(new Line2D.Double(cx - 1, cy + 4, cx + 6, cy - 4));
    }
}

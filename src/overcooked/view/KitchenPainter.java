package overcooked.view;

import static overcooked.view.Theme.TILE;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import overcooked.model.Direction;
import overcooked.model.GameWorld;
import overcooked.model.KitchenMap;
import overcooked.model.Player;
import overcooked.model.item.IngredientKey;
import overcooked.model.item.IngredientType;
import overcooked.model.item.Item;
import overcooked.model.item.Stage;
import overcooked.model.station.Station;
import overcooked.model.station.StationKind;
import overcooked.view.pixel.PixelFont;
import overcooked.view.pixel.Pixels;
import overcooked.view.pixel.Sprite;

/** Vẽ các quầy, đồ trên quầy, đầu bếp và thanh tiến độ (toạ độ tính trong khu bếp). */
final class KitchenPainter {

    /** Trạng thái hoạt ảnh của một đầu bếp. */
    private static final class Walk {
        double x;
        double y;
        double time;
    }

    private final Map<Player, Walk> walks = new IdentityHashMap<>();

    /** Suy ra ai đang bước đi bằng cách so vị trí giữa hai khung hình. */
    void update(double dt, GameWorld world) {
        for (Player player : world.getPlayers()) {
            Walk walk = walks.computeIfAbsent(player, p -> new Walk());
            boolean moved = Math.abs(player.getX() - walk.x) + Math.abs(player.getY() - walk.y) > 1e-3;
            walk.time = moved ? walk.time + dt : 0;
            walk.x = player.getX();
            walk.y = player.getY();
        }
    }

    void paint(Graphics2D g, GameWorld world, double clock) {
        KitchenMap map = world.getMap();
        int decoration = 0;
        for (Station station : map.getStations()) {
            paintStation(g, station, clock);
            if (station.kind() == StationKind.COUNTER && !reachable(map, station)) {
                paintDecoration(g, station, decoration++, clock);
            }
        }
        paintTargets(g, world, clock);

        List<Player> players = world.getPlayers();
        List<Player> backToFront = new ArrayList<>(players);
        backToFront.sort(Comparator.comparingDouble(Player::getY));
        for (Player player : backToFront) {
            paintPlayer(g, player, players.indexOf(player), clock);
        }
        // vẽ sau cùng để không bị đầu bếp che mất
        for (Station station : map.getStations()) {
            paintStatus(g, station, clock);
        }
    }

    // ---------- quầy ----------

    private void paintStation(Graphics2D g, Station station, double clock) {
        int x = station.getCol() * TILE;
        int y = station.getRow() * TILE;
        paintCounter(g, x, y);

        switch (station.kind()) {
            case CRATE -> paintCrate(g, station.supplies(), x, y);
            case CHOPPING -> paintBoard(g, x, y, station.getItem() == null);
            case STOVE -> paintStove(g, x, y, station.getItem() != null, clock);
            case PLATES -> {
                for (int i = 0; i < 3; i++) {
                    Sprites.PLATE.draw(g, x + 3, y + 10 - i * 3);
                }
            }
            case DELIVERY -> paintDelivery(g, x, y, clock);
            case TRASH -> Sprites.TRASH.draw(g, x + 5, y + 4);
            case COUNTER -> {
            }
        }
        if (station.getItem() != null) {
            ItemPainter.paint(g, station.getItem(), x + 12, y + 9);
        }
    }

    private void paintCounter(Graphics2D g, int x, int y) {
        Pixels.fill(g, Theme.INK, x, y, TILE, TILE);
        Pixels.fill(g, 0xC98D55, x + 1, y + 1, 22, 17);
        Pixels.fill(g, 0xE5B077, x + 1, y + 1, 22, 2);
        Pixels.fill(g, 0xB87C48, x + 1, y + 8, 22, 1);
        Pixels.fill(g, 0xB87C48, x + 1, y + 14, 22, 1);
        Pixels.fill(g, 0x8F5A36, x + 1, y + 18, 22, 5);
        Pixels.fill(g, 0x6E4229, x + 1, y + 22, 22, 1);
        Pixels.fill(g, 0xE5B077, x + 10, y + 20, 4, 1);
    }

    private void paintCrate(Graphics2D g, IngredientType type, int x, int y) {
        Pixels.panel(g, x + 2, y + 2, 20, 18, 0x7A4A2C, 0x2A1B2E);
        Pixels.fill(g, 0xB9803F, x + 3, y + 3, 18, 2);
        Pixels.fill(g, 0xB9803F, x + 3, y + 17, 18, 2);
        Pixels.fill(g, 0xB9803F, x + 3, y + 3, 2, 16);
        Pixels.fill(g, 0xB9803F, x + 19, y + 3, 2, 16);
        ItemPainter.sprite(new IngredientKey(type, Stage.RAW)).drawCentered(g, x + 12, y + 11);
        Pixels.fill(g, 0xFFD447, x + 4, y + 4, 1, 1);
        Pixels.fill(g, 0xFFD447, x + 19, y + 4, 1, 1);
    }

    private void paintBoard(Graphics2D g, int x, int y, boolean empty) {
        Pixels.panel(g, x + 3, y + 3, 18, 14, 0xF6DFAE, 0x6E4229);
        Pixels.fill(g, 0xE2C183, x + 4, y + 14, 16, 2);
        if (empty) {
            Sprites.KNIFE.draw(g, x + 10, y + 4);
        } else {
            Sprites.KNIFE.draw(g, x + 18, y + 6);
        }
    }

    private void paintStove(Graphics2D g, int x, int y, boolean busy, double clock) {
        Pixels.panel(g, x + 1, y + 1, 22, 18, 0x8B91A3, 0x2A1B2E);
        Pixels.fill(g, 0xC8CCD8, x + 2, y + 2, 20, 1);
        Pixels.oval(g, new Color(0x2A1B2E), x + 12, y + 10, 8, 7);
        Pixels.oval(g, new Color(0x45394A), x + 12, y + 10, 5, 4);
        if (busy) {
            int frame = (int) (clock * 10);
            for (int i = 0; i < 12; i++) {
                double angle = i * Math.PI / 6;
                int fx = x + 12 + (int) Math.round(Math.cos(angle) * 8);
                int fy = y + 10 + (int) Math.round(Math.sin(angle) * 7);
                int height = (i + frame) % 3 + 2;
                Pixels.fill(g, 0xF28C38, fx - 1, fy - height + 1, 2, height);
                Pixels.fill(g, 0xFFD447, fx - 1, fy, 1, 1);
            }
        }
        // núm vặn ở mặt trước
        Pixels.fill(g, busy ? Theme.BAD : new Color(0x45394A), x + 5, y + 19, 3, 3);
        Pixels.fill(g, 0x45394A, x + 16, y + 19, 3, 3);
    }

    private void paintDelivery(Graphics2D g, int x, int y, double clock) {
        Pixels.fill(g, 0x2F7D6E, x + 1, y + 1, 22, 22);
        int shift = (int) (clock * 10) % 6;
        for (int i = 0; i < 4; i++) {
            int ax = x + 2 + i * 6 + shift;
            for (int k = 0; k < 4; k++) {
                if (ax + k < x + 22) {
                    Pixels.fill(g, 0x7FD1B9, ax + k, y + 11 + k, 2, 1);
                    Pixels.fill(g, 0x7FD1B9, ax + k, y + 18 - k, 2, 1);
                }
            }
        }
        // mái hiên sọc
        for (int i = 0; i < 6; i++) {
            Color stripe = i % 2 == 0 ? Theme.BAD : Theme.CREAM;
            Pixels.fill(g, stripe, x + i * 4, y, 4, 5);
            Pixels.fill(g, stripe, x + i * 4 + 1, y + 5, 2, 1);
        }
        Sprites.BELL.draw(g, x + 8, y + 6);
    }

    /** Quầy không ai với tới được thì đem trang trí. */
    private static boolean reachable(KitchenMap map, Station station) {
        for (Direction d : Direction.values()) {
            int col = station.getCol() + d.dx;
            int row = station.getRow() + d.dy;
            boolean inside = col >= 0 && row >= 0 && col < map.getCols() && row < map.getRows();
            if (inside && map.stationAt(col, row) == null) {
                return true;
            }
        }
        return false;
    }

    private void paintDecoration(Graphics2D g, Station station, int index, double clock) {
        int x = station.getCol() * TILE;
        int y = station.getRow() * TILE;
        Sprite[] decorations = {Sprites.PLANT, Sprites.BANANA_BUNCH, Sprites.CAT,
            Sprites.PLANT, Sprites.VASE, Sprites.CAKE};
        Sprite sprite = decorations[index % decorations.length];
        int breathe = sprite == Sprites.CAT && Math.sin(clock * 2) > 0 ? 1 : 0;
        sprite.draw(g, x + 12 - sprite.width() / 2, y + 17 - sprite.height() + breathe);
        if (sprite == Sprites.CAT) {
            int rise = (int) (clock * 5) % 10;
            PixelFont.draw(g, "z", x - 2 + rise / 3, y + 6 - rise, Theme.INK);
        }
    }

    // ---------- người chơi ----------

    /** Bốn góc ngoặc quanh quầy mà mỗi người đang nhắm tới. */
    private void paintTargets(Graphics2D g, GameWorld world, double clock) {
        List<Player> players = world.getPlayers();
        int pulse = Math.sin(clock * 8) > 0 ? 0 : 1;
        for (int i = 0; i < players.size(); i++) {
            Station target = players.get(i).targetStation(world.getMap());
            if (target == null) {
                continue;
            }
            int x0 = target.getCol() * TILE + pulse;
            int y0 = target.getRow() * TILE + pulse;
            int size = TILE - 2 * pulse;
            corner(g, Theme.PLAYER_COLORS[i], x0, y0, 1, 1);
            corner(g, Theme.PLAYER_COLORS[i], x0 + size - 1, y0, -1, 1);
            corner(g, Theme.PLAYER_COLORS[i], x0, y0 + size - 1, 1, -1);
            corner(g, Theme.PLAYER_COLORS[i], x0 + size - 1, y0 + size - 1, -1, -1);
        }
    }

    private void corner(Graphics2D g, Color color, int x, int y, int dx, int dy) {
        for (int i = 0; i < 6; i++) {
            Pixels.fill(g, color, x + i * dx, y, 1, 1);
            Pixels.fill(g, color, x, y + i * dy, 1, 1);
            Pixels.fill(g, color, x + i * dx, y + dy, 1, 1);
            Pixels.fill(g, color, x + dx, y + i * dy, 1, 1);
        }
    }

    private void paintPlayer(Graphics2D g, Player player, int index, double clock) {
        int px = (int) Math.round(player.getX() * TILE);
        int py = (int) Math.round(player.getY() * TILE);
        Direction facing = player.getFacing();
        Walk walk = walks.get(player);
        int frame = walk == null ? 0 : (int) (walk.time * 9) % 4;
        Sprites.Chef chef = Sprites.CHEFS[index];
        Sprite[] frames = switch (facing) {
            case UP -> chef.up;
            case DOWN -> chef.down;
            case LEFT -> chef.left;
            case RIGHT -> chef.right;
        };

        Pixels.oval(g, new Color(0, 0, 0, 60), px, py + 7, 8, 2);
        int bob = player.isWorking() && Math.sin(clock * 20) > 0 ? 1 : 0;

        Item held = player.getHeld();
        if (held != null && facing == Direction.UP) {
            paintHeld(g, held, px, py, facing); // quay lưng: đồ nằm phía sau
        }
        frames[frame].draw(g, px - 8, py - 14 + bob);
        if (held != null && facing != Direction.UP) {
            paintHeld(g, held, px, py, facing);
        }
        if (player.isWorking()) {
            int chop = Math.sin(clock * 20) > 0 ? 0 : 4;
            Sprites.KNIFE.draw(g, px + facing.dx * 12 - 2, py + facing.dy * 10 - 10 + chop);
        }

        Pixels.panel(g, px - 7, py + 9, 15, 11, Theme.PLAYER_COLORS[index].getRGB(), 0x2A1B2E);
        PixelFont.draw(g, player.getName(), px - 5, py + 11, Theme.CREAM);
        if (held != null && held.isServable()) {
            ItemPainter.badges(g, held.contents(), px, py - 25);
        }
    }

    private void paintHeld(Graphics2D g, Item item, int px, int py, Direction facing) {
        int hx = px + facing.dx * 9;
        int hy = py + (facing == Direction.DOWN ? 3 : facing == Direction.UP ? -14 : 0);
        ItemPainter.paint(g, item, hx, hy);
    }

    // ---------- trạng thái ----------

    private void paintStatus(Graphics2D g, Station station, double clock) {
        Item item = station.getItem();
        if (item == null) {
            return;
        }
        int x = station.getCol() * TILE;
        int y = station.getRow() * TILE;
        if (item.isServable()) {
            ItemPainter.badges(g, item.contents(), x + 12, y + 17);
        }

        boolean onStove = station.kind() == StationKind.STOVE;
        List<IngredientKey> keys = item.contents();
        Stage stage = keys.isEmpty() ? null : keys.get(0).stage();
        if (onStove && stage == Stage.BURNT) {
            return; // khói do Effects lo
        }

        boolean cooked = onStove && stage == Stage.COOKED;
        double progress = item.progress();
        if (progress > 0 || cooked) {
            Pixels.panel(g, x + 2, y - 1, 20, 5, 0x45394A, 0x2A1B2E);
            Color color = cooked ? Theme.BAD : onStove ? Theme.GOOD : Theme.ACCENT;
            Pixels.fill(g, color, x + 3, y, (int) (18 * Math.min(1, progress)), 3);
        }
        // chín thì hiện dấu tích; sắp cháy thì dấu chấm than nhấp nháy
        if (cooked) {
            if (progress < 0.5) {
                Sprites.CHECK.draw(g, x + 17, y + 3);
            } else if (Math.sin(clock * 16) > -0.2) {
                Sprites.WARNING.draw(g, x + 17, y + 3);
            }
        }
    }
}

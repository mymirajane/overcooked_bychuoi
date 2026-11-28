package overcooked.view;

import static overcooked.view.Theme.TILE;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import overcooked.model.GameWorld;
import overcooked.model.Player;
import overcooked.model.item.IngredientKey;
import overcooked.model.item.IngredientType;
import overcooked.model.item.Stage;
import overcooked.model.order.Order;
import overcooked.model.order.OrderListener;
import overcooked.model.station.Station;
import overcooked.model.station.StationKind;
import overcooked.view.pixel.Pixels;

/** Hạt hiệu ứng: vụn thái, hơi nước, khói, tim bay khi giao đúng món. */
final class Effects implements OrderListener {

    private static final class Particle {
        double x;
        double y;
        double vx;
        double vy;
        double gravity;
        double life;
        int size;
        Color color;
        boolean heart;
    }

    private final List<Particle> particles = new ArrayList<>();
    private final Random random = new Random(7);
    private double sinceEmit;
    private List<Station> deliveries = List.of();

    @Override
    public void onOrderCompleted(Order order, int points) {
        for (Station station : deliveries) {
            for (int i = 0; i < 6; i++) {
                Particle p = add(station.getCol() * TILE + random.nextInt(18),
                        station.getRow() * TILE + random.nextInt(16),
                        -8 - random.nextInt(24), -10 - random.nextInt(20), 1.2, Theme.ACCENT, 2);
                p.heart = i < 2;
            }
        }
    }

    void update(double dt, GameWorld world) {
        deliveries = world.getMap().getStations().stream()
                .filter(s -> s.kind() == StationKind.DELIVERY).toList();

        for (Particle p : particles) {
            p.x += p.vx * dt;
            p.y += p.vy * dt;
            p.vy += p.gravity * dt;
            p.life -= dt;
        }
        particles.removeIf(p -> p.life <= 0);

        sinceEmit += dt;
        if (sinceEmit < 0.08) {
            return;
        }
        sinceEmit = 0;
        emitChopping(world);
        emitStoves(world);
    }

    private void emitChopping(GameWorld world) {
        for (Player player : world.getPlayers()) {
            Station target = player.targetStation(world.getMap());
            if (!player.isWorking() || target == null || target.getItem() == null) {
                continue;
            }
            IngredientType type = target.getItem().contents().get(0).type();
            Color color = switch (type) {
                case LETTUCE -> new Color(0xA8E05F);
                case TOMATO -> new Color(0xD9434E);
                case MEAT -> new Color(0xF59AA5);
                case BREAD -> new Color(0xE8A75C);
            };
            for (int i = 0; i < 2; i++) {
                Particle p = add(target.getCol() * TILE + 8 + random.nextInt(8),
                        target.getRow() * TILE + 8, random.nextInt(60) - 30, -25 - random.nextInt(35),
                        0.45, color, 2);
                p.gravity = 150;
            }
        }
    }

    private void emitStoves(GameWorld world) {
        for (Station station : world.getMap().getStations()) {
            if (station.kind() != StationKind.STOVE || station.getItem() == null) {
                continue;
            }
            List<IngredientKey> keys = station.getItem().contents();
            boolean burnt = !keys.isEmpty() && keys.get(0).stage() == Stage.BURNT;
            if (!burnt && random.nextInt(3) != 0) {
                continue;
            }
            Color color = burnt ? new Color(50, 45, 55, 190) : new Color(255, 255, 255, 150);
            add(station.getCol() * TILE + 5 + random.nextInt(12), station.getRow() * TILE + 4,
                    random.nextInt(10) - 5, -14 - random.nextInt(8), 1.0, color, burnt ? 4 : 2);
        }
    }

    private Particle add(double x, double y, double vx, double vy, double life, Color color, int size) {
        Particle p = new Particle();
        p.x = x;
        p.y = y;
        p.vx = vx;
        p.vy = vy;
        p.life = life;
        p.color = color;
        p.size = size;
        particles.add(p);
        return p;
    }

    void paint(Graphics2D g) {
        for (Particle p : particles) {
            if (p.heart) {
                Sprites.HEART.draw(g, (int) p.x, (int) p.y);
            } else {
                Pixels.fill(g, p.color, (int) p.x, (int) p.y, p.size, p.size);
            }
        }
    }
}

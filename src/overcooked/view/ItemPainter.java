package overcooked.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

import overcooked.model.item.Ingredient;
import overcooked.model.item.IngredientKey;
import overcooked.model.item.IngredientType;
import overcooked.model.item.Item;
import overcooked.model.item.ItemVisitor;
import overcooked.model.item.Plate;
import overcooked.model.item.Stage;

/**
 * Vẽ nguyên liệu và đĩa hoàn toàn bằng Java2D. Muốn đổi sang pixel art chỉ cần
 * thay lớp này, không đụng tới logic game.
 */
final class ItemPainter {

    static void paint(Graphics2D g, Item item, double cx, double cy, double size) {
        item.accept(new ItemVisitor() {
            @Override
            public void visit(Ingredient ingredient) {
                paintIngredient(g, new IngredientKey(ingredient.getType(), ingredient.getStage()), cx, cy, size);
            }

            @Override
            public void visit(Plate plate) {
                paintPlate(g, plate.contents(), cx, cy, size);
            }
        });
    }

    static void paintIngredient(Graphics2D g, IngredientKey key, double cx, double cy, double size) {
        switch (key.type()) {
            case LETTUCE -> lettuce(g, key.stage(), cx, cy, size);
            case TOMATO -> tomato(g, key.stage(), cx, cy, size);
            case BREAD -> bread(g, cx, cy, size);
            case MEAT -> meat(g, key.stage(), cx, cy, size);
        }
    }

    static void paintPlate(Graphics2D g, List<IngredientKey> keys, double cx, double cy, double size) {
        double w = size * 1.35;
        g.setColor(new Color(0, 0, 0, 40));
        g.fill(ellipse(cx, cy + size * 0.12, w, w * 0.78));
        g.setColor(Color.WHITE);
        g.fill(ellipse(cx, cy + size * 0.06, w, w * 0.78));
        g.setColor(new Color(0xC9D3DA));
        g.setStroke(new BasicStroke(2f));
        g.draw(ellipse(cx, cy + size * 0.06, w * 0.72, w * 0.54));

        if (keys.isEmpty()) {
            return;
        }
        if (has(keys, IngredientType.BREAD) && keys.size() > 1) {
            burger(g, keys, cx, cy, size);
        } else if (keys.size() == 1) {
            paintIngredient(g, keys.get(0), cx, cy, size * 0.75);
        } else {
            double step = size * 0.42;
            double x = cx - step * (keys.size() - 1) / 2;
            for (IngredientKey key : keys) {
                paintIngredient(g, key, x, cy, size * 0.62);
                x += step;
            }
        }
    }

    private static boolean has(List<IngredientKey> keys, IngredientType type) {
        return keys.stream().anyMatch(k -> k.type() == type);
    }

    /** Xếp tầng: đế bánh, thịt, rau, cà chua, nắp bánh. */
    private static void burger(Graphics2D g, List<IngredientKey> keys, double cx, double cy, double s) {
        g.setColor(new Color(0xD99A4E));
        g.fill(new RoundRectangle2D.Double(cx - s * 0.4, cy + s * 0.1, s * 0.8, s * 0.18, s * 0.16, s * 0.16));
        if (has(keys, IngredientType.MEAT)) {
            g.setColor(new Color(0x7A4524));
            g.fill(new RoundRectangle2D.Double(cx - s * 0.43, cy - s * 0.04, s * 0.86, s * 0.18, s * 0.16, s * 0.16));
        }
        if (has(keys, IngredientType.LETTUCE)) {
            g.setColor(new Color(0x6CC24A));
            for (int i = 0; i < 5; i++) {
                g.fill(ellipse(cx - s * 0.34 + i * s * 0.17, cy - s * 0.06, s * 0.22, s * 0.14));
            }
        }
        if (has(keys, IngredientType.TOMATO)) {
            g.setColor(new Color(0xE2453C));
            g.fill(new RoundRectangle2D.Double(cx - s * 0.37, cy - s * 0.17, s * 0.74, s * 0.1, s * 0.1, s * 0.1));
        }
        bunTop(g, cx, cy - s * 0.15, s * 0.82, s * 0.62);
    }

    private static void bunTop(Graphics2D g, double cx, double baseY, double w, double h) {
        g.setColor(new Color(0xE8AC5C));
        g.fill(new Arc2D.Double(cx - w / 2, baseY - h / 2, w, h, 0, 180, Arc2D.CHORD));
        g.setColor(new Color(0xFFF1CF));
        g.fill(ellipse(cx - w * 0.18, baseY - h * 0.22, w * 0.08, w * 0.05));
        g.fill(ellipse(cx + w * 0.05, baseY - h * 0.34, w * 0.08, w * 0.05));
        g.fill(ellipse(cx + w * 0.2, baseY - h * 0.18, w * 0.08, w * 0.05));
    }

    private static void bread(Graphics2D g, double cx, double cy, double s) {
        g.setColor(new Color(0xC8873E));
        g.fill(new RoundRectangle2D.Double(cx - s / 2, cy, s, s * 0.28, s * 0.2, s * 0.2));
        bunTop(g, cx, cy + s * 0.04, s, s * 0.82);
    }

    private static void lettuce(Graphics2D g, Stage stage, double cx, double cy, double s) {
        if (stage == Stage.RAW) {
            g.setColor(new Color(0x3F9B3A));
            g.fill(ellipse(cx, cy, s * 0.96, s * 0.9));
            g.setColor(new Color(0x6CC24A));
            for (int i = 0; i < 6; i++) {
                double a = i * Math.PI / 3;
                g.fill(ellipse(cx + Math.cos(a) * s * 0.24, cy + Math.sin(a) * s * 0.22, s * 0.4, s * 0.38));
            }
            g.setColor(new Color(0xB5E58B));
            g.fill(ellipse(cx, cy, s * 0.36, s * 0.34));
        } else {
            double[][] shreds = {{-0.26, -0.14}, {0.04, -0.24}, {0.26, -0.06}, {-0.12, 0.12}, {0.16, 0.18}, {-0.3, 0.18}};
            for (int i = 0; i < shreds.length; i++) {
                g.setColor(i % 2 == 0 ? new Color(0x4FAE3F) : new Color(0x8FD667));
                g.fill(ellipse(cx + shreds[i][0] * s, cy + shreds[i][1] * s, s * 0.36, s * 0.24));
            }
        }
    }

    private static void tomato(Graphics2D g, Stage stage, double cx, double cy, double s) {
        if (stage == Stage.RAW) {
            g.setColor(new Color(0xD93B34));
            g.fill(ellipse(cx, cy + s * 0.04, s * 0.9, s * 0.82));
            g.setColor(new Color(0xFF8A80));
            g.fill(ellipse(cx - s * 0.18, cy - s * 0.1, s * 0.18, s * 0.12));
            g.setColor(new Color(0x2F7D32));
            g.setStroke(new BasicStroke((float) (s * 0.09), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = -1; i <= 1; i++) {
                g.draw(new Line2D.Double(cx, cy - s * 0.32, cx + i * s * 0.18, cy - s * (i == 0 ? 0.5 : 0.28)));
            }
        } else {
            double[][] slices = {{-0.22, -0.1}, {0.22, -0.08}, {0.0, 0.18}};
            for (double[] p : slices) {
                double x = cx + p[0] * s;
                double y = cy + p[1] * s;
                g.setColor(new Color(0xD93B34));
                g.fill(ellipse(x, y, s * 0.46, s * 0.42));
                g.setColor(new Color(0xFF7A6B));
                g.fill(ellipse(x, y, s * 0.32, s * 0.28));
                g.setColor(new Color(0xFFE08A));
                g.fill(ellipse(x - s * 0.06, y, s * 0.06, s * 0.06));
                g.fill(ellipse(x + s * 0.06, y + s * 0.03, s * 0.06, s * 0.06));
            }
        }
    }

    private static void meat(Graphics2D g, Stage stage, double cx, double cy, double s) {
        switch (stage) {
            case RAW -> {
                g.setColor(new Color(0xE0626F));
                g.fill(new RoundRectangle2D.Double(cx - s * 0.46, cy - s * 0.3, s * 0.92, s * 0.62, s * 0.4, s * 0.4));
                g.setColor(new Color(0xFFD9DC));
                g.setStroke(new BasicStroke((float) (s * 0.07), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(new Line2D.Double(cx - s * 0.24, cy - s * 0.1, cx, cy + s * 0.06));
                g.draw(new Line2D.Double(cx + s * 0.08, cy - s * 0.14, cx + s * 0.26, cy + s * 0.02));
            }
            case CHOPPED -> {
                g.setColor(new Color(0xCF4F5E));
                g.fill(ellipse(cx, cy, s * 0.88, s * 0.72));
                g.setColor(new Color(0xF39AA3));
                double[][] bits = {{-0.2, -0.1}, {0.1, -0.18}, {0.22, 0.08}, {-0.06, 0.14}, {-0.26, 0.1}, {0.04, -0.02}};
                for (double[] p : bits) {
                    g.fill(ellipse(cx + p[0] * s, cy + p[1] * s, s * 0.13, s * 0.11));
                }
            }
            case COOKED -> {
                g.setColor(new Color(0x8A4B25));
                g.fill(ellipse(cx, cy, s * 0.9, s * 0.74));
                g.setColor(new Color(0x4A2511));
                g.setStroke(new BasicStroke((float) (s * 0.08), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for (int i = -1; i <= 1; i++) {
                    g.draw(new Line2D.Double(cx + i * s * 0.2 - s * 0.1, cy + s * 0.18, cx + i * s * 0.2 + s * 0.1, cy - s * 0.18));
                }
            }
            case BURNT -> {
                g.setColor(new Color(0x1F1A18));
                g.fill(ellipse(cx, cy, s * 0.9, s * 0.74));
                g.setColor(new Color(0x6B625E));
                g.setStroke(new BasicStroke((float) (s * 0.06), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(new Line2D.Double(cx - s * 0.24, cy - s * 0.08, cx - s * 0.02, cy + s * 0.04));
                g.draw(new Line2D.Double(cx - s * 0.02, cy + s * 0.04, cx + s * 0.2, cy - s * 0.12));
                g.draw(new Line2D.Double(cx - s * 0.02, cy + s * 0.04, cx + s * 0.04, cy + s * 0.22));
            }
        }
    }

    private static Ellipse2D.Double ellipse(double cx, double cy, double w, double h) {
        return new Ellipse2D.Double(cx - w / 2, cy - h / 2, w, h);
    }

    private ItemPainter() {
    }
}

package overcooked.view;

import java.awt.Graphics2D;
import java.util.List;

import overcooked.model.item.Ingredient;
import overcooked.model.item.IngredientKey;
import overcooked.model.item.IngredientType;
import overcooked.model.item.Item;
import overcooked.model.item.ItemVisitor;
import overcooked.model.item.Plate;
import overcooked.model.item.Stage;
import overcooked.view.pixel.Pixels;
import overcooked.view.pixel.Sprite;

/** Vẽ nguyên liệu, đĩa và các biểu tượng món ăn. */
final class ItemPainter {

    /** Vẽ vật phẩm có tâm tại (cx, cy). */
    static void paint(Graphics2D g, Item item, int cx, int cy) {
        item.accept(new ItemVisitor() {
            @Override
            public void visit(Ingredient ingredient) {
                sprite(new IngredientKey(ingredient.getType(), ingredient.getStage())).drawCentered(g, cx, cy);
            }

            @Override
            public void visit(Plate plate) {
                paintPlate(g, plate.contents(), cx, cy);
            }
        });
    }

    static Sprite sprite(IngredientKey key) {
        Stage stage = key.stage();
        return switch (key.type()) {
            case LETTUCE -> stage == Stage.RAW ? Sprites.LETTUCE : Sprites.LETTUCE_CHOPPED;
            case TOMATO -> stage == Stage.RAW ? Sprites.TOMATO : Sprites.TOMATO_CHOPPED;
            case BREAD -> Sprites.BREAD;
            case MEAT -> switch (stage) {
                case RAW -> Sprites.MEAT;
                case CHOPPED -> Sprites.MEAT_CHOPPED;
                case COOKED -> Sprites.MEAT_COOKED;
                case BURNT -> Sprites.MEAT_BURNT;
            };
        };
    }

    static void paintPlate(Graphics2D g, List<IngredientKey> keys, int cx, int cy) {
        Sprites.PLATE.drawCentered(g, cx, cy + 2);
        if (keys.isEmpty()) {
            return;
        }
        if (has(keys, IngredientType.BREAD) && keys.size() > 1) {
            burger(g, keys, cx, cy + 5);
        } else if (keys.size() == 1) {
            sprite(keys.get(0)).drawCentered(g, cx, cy);
        } else {
            // salad: rau lót dưới, phần còn lại rải lên trên
            for (int i = 0; i < keys.size(); i++) {
                sprite(keys.get(i)).drawCentered(g, cx - 3 + i * 6, cy - i);
            }
        }
    }

    /** Xếp tầng từ dưới lên; {@code bottom} là mép dưới của đế bánh. */
    private static void burger(Graphics2D g, List<IngredientKey> keys, int cx, int bottom) {
        int x = cx - 6;
        int y = bottom - Sprites.BUN_BOTTOM.height();
        Sprites.BUN_BOTTOM.draw(g, x, y);
        if (has(keys, IngredientType.MEAT)) {
            y -= 2;
            Sprites.LAYER_PATTY.draw(g, x, y);
        }
        if (has(keys, IngredientType.LETTUCE)) {
            y -= 2;
            Sprites.LAYER_LETTUCE.draw(g, x, y);
        }
        if (has(keys, IngredientType.TOMATO)) {
            y -= 2;
            Sprites.LAYER_TOMATO.draw(g, x, y);
        }
        Sprites.BUN_TOP.draw(g, x, y - Sprites.BUN_TOP.height());
    }

    private static boolean has(List<IngredientKey> keys, IngredientType type) {
        return keys.stream().anyMatch(k -> k.type() == type);
    }

    /** Bong bóng nhỏ cho biết trong đĩa đang có gì. */
    static void badges(Graphics2D g, List<IngredientKey> keys, int cx, int y) {
        int x = cx - keys.size() * 9 / 2;
        for (IngredientKey key : keys) {
            Pixels.panel(g, x, y, 9, 8, 0xFFFAF0, 0x2A1B2E);
            mini(key.type()).draw(g, x + 1, y + 1);
            x += 9;
        }
    }

    private static Sprite mini(IngredientType type) {
        return switch (type) {
            case LETTUCE -> Sprites.MINI_LETTUCE;
            case TOMATO -> Sprites.MINI_TOMATO;
            case BREAD -> Sprites.MINI_BREAD;
            case MEAT -> Sprites.MINI_MEAT;
        };
    }

    private ItemPainter() {
    }
}

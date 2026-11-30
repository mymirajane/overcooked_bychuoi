import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Random;

import javax.imageio.ImageIO;

import overcooked.model.Direction;
import overcooked.model.GameWorld;
import overcooked.model.Player;
import overcooked.model.PlayerInput;
import overcooked.model.item.Ingredient;
import overcooked.model.item.IngredientType;
import overcooked.model.item.Item;
import overcooked.model.item.Plate;
import overcooked.view.GameRenderer;
import overcooked.view.Screen;

/** Dựng một cảnh đang chơi dở rồi xuất ảnh layout vào thư mục docs/. */
public class Screenshots {

    public static void main(String[] args) throws IOException {
        new File("docs").mkdirs();
        GameRenderer renderer = new GameRenderer();
        GameWorld world = new GameWorld(new Random(11));
        save(renderer, world, Screen.TITLE, "docs/title.png");

        for (int i = 0; i < 640; i++) {
            world.update(0.05); // để vài đơn hàng xuất hiện
        }
        world.getOrders().deliver(world.getOrders().getActive().get(0).getRecipe().ingredients());
        renderer.attach(world);

        put(world, 0, 2, new Ingredient(IngredientType.LETTUCE));
        put(world, 8, 0, chopped(IngredientType.MEAT));
        put(world, 9, 0, chopped(IngredientType.MEAT));
        world.getMap().stationAt(9, 0).update(5);   // chín
        world.getMap().stationAt(9, 0).update(4.2); // sắp cháy
        put(world, 6, 2, chopped(IngredientType.TOMATO));
        put(world, 6, 4, chopped(IngredientType.MEAT));
        put(world, 6, 5, new Ingredient(IngredientType.BREAD));
        Plate waiting = new Plate();
        waiting.absorb(chopped(IngredientType.LETTUCE));
        waiting.absorb(chopped(IngredientType.TOMATO));
        put(world, 12, 3, waiting);

        Player p1 = world.getPlayers().get(0);
        Player p2 = world.getPlayers().get(1);
        p1.placeAt(1.33, 2.5, Direction.LEFT);
        p2.placeAt(10.5, 3.4, Direction.DOWN);
        Plate carried = new Plate();
        carried.absorb(new Ingredient(IngredientType.BREAD));
        carried.absorb(chopped(IngredientType.LETTUCE));
        p2.setHeld(carried);

        PlayerInput chopping = new PlayerInput(false, false, false, false, false, true);
        for (int i = 0; i < 24; i++) {
            world.update(0.05, chopping, PlayerInput.NONE);
            renderer.update(0.05, world);
        }
        save(renderer, world, Screen.PLAYING, "docs/gameplay.png");
        save(renderer, world, Screen.OVER, "docs/gameover.png");
        while (world.getTimeLeft() > 12) {
            world.update(0.05);
        }
        renderer.update(5, world); // cho thông báo cũ tan hết
        save(renderer, world, Screen.PLAYING, "docs/night.png");
    }

    private static Ingredient chopped(IngredientType type) {
        Ingredient ingredient = new Ingredient(type);
        ingredient.chop(10);
        return ingredient;
    }

    private static void put(GameWorld world, int col, int row, Item item) {
        Player helper = new Player("", 0, 0);
        helper.setHeld(item);
        world.getMap().stationAt(col, row).interact(helper);
    }

    private static void save(GameRenderer renderer, GameWorld world, Screen screen, String path) throws IOException {
        BufferedImage frame = new BufferedImage(GameRenderer.WIDTH, GameRenderer.HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = frame.createGraphics();
        renderer.render(g, world, screen, 0.3);
        g.dispose();

        BufferedImage image = new BufferedImage(GameRenderer.WIDTH * 3, GameRenderer.HEIGHT * 3,
                BufferedImage.TYPE_INT_RGB);
        Graphics2D big = image.createGraphics();
        big.drawImage(frame, 0, 0, image.getWidth(), image.getHeight(), null);
        big.dispose();
        ImageIO.write(image, "png", new File(path));
        System.out.println("Đã lưu " + path);
    }
}

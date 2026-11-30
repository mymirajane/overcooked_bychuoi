package overcooked;

import java.awt.event.KeyEvent;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import javax.swing.JPanel;

import overcooked.input.KeyScheme;
import overcooked.input.KeyboardInput;
import overcooked.model.Direction;
import overcooked.model.GameConfig;
import overcooked.model.GameWorld;
import overcooked.model.KitchenMap;
import overcooked.model.Player;
import overcooked.model.PlayerInput;
import overcooked.model.item.Ingredient;
import overcooked.model.item.IngredientType;
import overcooked.model.item.Plate;
import overcooked.model.item.Stage;
import overcooked.model.order.Order;
import overcooked.model.order.Recipe;
import overcooked.model.station.Station;
import overcooked.model.station.StationKind;

/** Kiểm thử logic không cần thư viện ngoài: chạy test.bat hoặc ./test.sh */
public class GameTests {
    private static int passed;
    private static int failed;

    public static void main(String[] args) {
        ingredientStates();
        plateRules();
        stationRules();
        movement();
        kitchenIsSplit();
        saladAndBurgerPlaythrough();
        ordersAndPenalties();
        keyboard();

        System.out.println(passed + " đạt, " + failed + " lỗi");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void check(boolean condition, String what) {
        if (condition) {
            passed++;
        } else {
            failed++;
            System.out.println("LỖI: " + what);
        }
    }

    private static void ingredientStates() {
        Ingredient meat = new Ingredient(IngredientType.MEAT);
        meat.cook(100);
        check(meat.getStage() == Stage.RAW, "thịt chưa thái thì không nấu được");
        meat.chop(GameConfig.CHOP_SECONDS / 2);
        check(meat.getStage() == Stage.RAW && meat.progress() == 0.5, "thái dở giữ tiến độ");
        meat.chop(GameConfig.CHOP_SECONDS / 2);
        check(meat.getStage() == Stage.CHOPPED, "thái đủ giờ -> đã thái");
        meat.cook(GameConfig.COOK_SECONDS);
        check(meat.getStage() == Stage.COOKED, "nấu đủ giờ -> chín");
        meat.cook(GameConfig.BURN_SECONDS);
        check(meat.getStage() == Stage.BURNT, "để lâu -> cháy");
        check(!meat.isCookable() && !meat.isChoppable() && !meat.isPlateable(), "đồ cháy chỉ còn bỏ đi");

        Ingredient bread = new Ingredient(IngredientType.BREAD);
        check(!bread.isChoppable() && bread.isPlateable(), "bánh mì dùng ngay");
    }

    private static void plateRules() {
        Plate plate = new Plate();
        Ingredient lettuce = new Ingredient(IngredientType.LETTUCE);
        check(!plate.absorb(lettuce), "xà lách chưa thái không lên đĩa");
        lettuce.chop(10);
        check(plate.absorb(lettuce), "xà lách đã thái lên đĩa");
        Ingredient again = new Ingredient(IngredientType.LETTUCE);
        again.chop(10);
        check(!plate.absorb(again), "không bỏ trùng loại");
        check(!plate.absorb(new Plate()), "không bỏ đĩa vào đĩa");
        check(plate.contents().size() == 1, "composite liệt kê đúng thành phần");
        check(plate.discard() == plate && plate.isEmpty(), "đổ rác vẫn giữ đĩa");
    }

    private static void stationRules() {
        GameWorld world = new GameWorld(new Random(1));
        Station stove = world.getMap().stationAt(8, 0);
        Player p = new Player("T", 0, 0);

        p.setHeld(new Ingredient(IngredientType.MEAT));
        stove.interact(p);
        check(stove.getItem() == null && p.getHeld() != null, "bếp không nhận thịt sống");

        p.getHeld().chop(10);
        stove.interact(p);
        check(stove.getItem() != null && p.getHeld() == null, "bếp nhận thịt đã thái");

        p.setHeld(new Plate());
        stove.interact(p);
        check(stove.getItem() != null && p.getHeld().contents().isEmpty(), "thịt chưa chín không múc ra đĩa");

        stove.update(GameConfig.COOK_SECONDS);
        stove.interact(p);
        check(stove.getItem() == null && p.getHeld().contents().size() == 1, "thịt chín múc thẳng ra đĩa");

        world.getMap().stationAt(9, 7).interact(p); // thùng rác
        check(p.getHeld() != null && p.getHeld().contents().isEmpty(), "thùng rác đổ sạch đĩa");
        world.getMap().stationAt(12, 4).interact(p); // chồng đĩa
        check(p.getHeld() == null, "trả đĩa trống về chồng đĩa");
    }

    private static void movement() {
        GameWorld world = new GameWorld(new Random(1));
        Player p1 = world.getPlayers().get(0);
        PlayerInput left = new PlayerInput(false, false, true, false, false, false);
        PlayerInput right = new PlayerInput(false, false, false, true, false, false);

        for (int i = 0; i < 120; i++) {
            world.update(1.0 / 60, left);
        }
        check(Math.abs(p1.getX() - (1 + GameConfig.PLAYER_RADIUS)) < 0.01, "dừng sát quầy trái");
        check(p1.targetStation(world.getMap()).getCol() == 0, "nhắm đúng quầy trước mặt");

        for (int i = 0; i < 240; i++) {
            world.update(1.0 / 60, right);
        }
        check(p1.getX() < 6, "không đi xuyên bàn giữa");
    }

    /** Hai người phải ở hai vùng sàn tách biệt, và quầy chức năng nào cũng với tới được. */
    private static void kitchenIsSplit() {
        KitchenMap map = new GameWorld(new Random(1)).getMap();
        Set<Integer> left = floorFrom(map, 2, 3);
        Set<Integer> right = floorFrom(map, 10, 3);
        check(left.stream().noneMatch(right::contains), "bếp phải bị chia đôi");

        for (Station s : map.getStations()) {
            if (s.kind() == StationKind.COUNTER) {
                continue;
            }
            boolean reachable = false;
            for (Direction d : Direction.values()) {
                int key = (s.getRow() + d.dy) * 100 + s.getCol() + d.dx;
                reachable |= left.contains(key) || right.contains(key);
            }
            check(reachable, "không với tới " + s.kind() + " tại " + s.getCol() + "," + s.getRow());
        }
    }

    private static Set<Integer> floorFrom(KitchenMap map, int col, int row) {
        Set<Integer> seen = new HashSet<>();
        Deque<int[]> queue = new ArrayDeque<>();
        queue.add(new int[] {col, row});
        while (!queue.isEmpty()) {
            int[] c = queue.poll();
            boolean outside = c[0] < 0 || c[1] < 0 || c[0] >= map.getCols() || c[1] >= map.getRows();
            if (outside || map.stationAt(c[0], c[1]) != null || !seen.add(c[1] * 100 + c[0])) {
                continue;
            }
            for (Direction d : Direction.values()) {
                queue.add(new int[] {c[0] + d.dx, c[1] + d.dy});
            }
        }
        return seen;
    }

    /** Chơi trọn 2 món qua đúng đường lệnh của người chơi (cầm/đặt, giữ phím thái, chờ bếp). */
    private static void saladAndBurgerPlaythrough() {
        GameWorld w = new GameWorld(new Random(1));
        w.getOrders().add(new Order(Recipe.SALAD));
        w.getOrders().add(new Order(Recipe.BURGER));

        // Salad: P1 lấy + thái xà lách và cà chua, chuyền qua bàn giữa
        press(w, 0, 1, 0);      // lấy xà lách
        press(w, 0, 0, 2);      // đặt lên thớt
        hold(w, 0, 0, 2);       // thái
        press(w, 0, 0, 2);      // nhấc lên
        press(w, 0, 6, 2);      // đặt lên bàn giữa
        press(w, 0, 2, 0);      // lấy cà chua
        press(w, 0, 0, 4);
        hold(w, 0, 0, 4);
        press(w, 0, 0, 4);
        press(w, 0, 6, 3);

        press(w, 1, 12, 4);     // P2 lấy đĩa
        press(w, 1, 6, 2);      // hứng xà lách
        press(w, 1, 6, 3);      // hứng cà chua
        check(held(w, 1) == 2, "đĩa salad có 2 thành phần");
        press(w, 1, 12, 1);     // giao
        check(w.getScoreBoard().getCompleted() >= 1, "giao salad được tính");
        check(w.getPlayers().get(1).getHeld() == null, "giao xong hết cầm đĩa");

        // Burger: thịt thái (trái) -> nướng (phải)
        press(w, 0, 4, 0);      // lấy thịt
        press(w, 0, 0, 2);
        hold(w, 0, 0, 2);
        press(w, 0, 0, 2);
        press(w, 0, 6, 2);
        press(w, 1, 6, 2);      // P2 lấy thịt băm
        press(w, 1, 9, 0);      // lên bếp
        wait(w, GameConfig.COOK_SECONDS + 0.2);

        press(w, 0, 1, 0);
        press(w, 0, 0, 2);
        hold(w, 0, 0, 2);
        press(w, 0, 0, 2);
        press(w, 0, 6, 4);
        press(w, 1, 12, 4);     // đĩa
        press(w, 1, 9, 0);      // múc thịt chín
        press(w, 1, 6, 4);      // hứng xà lách
        press(w, 0, 3, 0);      // P1 lấy bánh mì
        press(w, 0, 6, 5);
        press(w, 1, 6, 5);      // hứng bánh mì
        check(held(w, 1) == 3, "đĩa burger có 3 thành phần");
        int before = w.getScoreBoard().getScore();
        press(w, 1, 12, 2);
        check(w.getScoreBoard().getScore() >= before + Recipe.BURGER.points(), "giao burger được cộng điểm");
    }

    private static void ordersAndPenalties() {
        GameWorld w = new GameWorld(new Random(1));
        wait(w, 0.1);
        check(w.getOrders().getActive().size() == 1, "có đơn ngay khi bắt đầu");
        wait(w, GameConfig.ORDER_INTERVAL_SECONDS * 3);
        check(w.getOrders().getActive().size() == GameConfig.MAX_ORDERS, "sinh thêm đơn theo thời gian");
        wait(w, 120);
        check(w.getScoreBoard().getMissed() > 0, "đơn quá hạn bị tính lỡ");
        check(w.getScoreBoard().getScore() == 0, "điểm không âm");
        wait(w, GameConfig.ROUND_SECONDS);
        check(w.isOver() && w.getTimeLeft() == 0, "hết giờ thì kết thúc ván");

        check(Recipe.SALAD.matches(java.util.List.of(
                Recipe.SALAD.ingredients().get(1), Recipe.SALAD.ingredients().get(0))), "không phân biệt thứ tự");
        check(!Recipe.BURGER.matches(Recipe.DELUXE_BURGER.ingredients()), "thừa nguyên liệu là sai món");
    }

    private static void keyboard() {
        KeyboardInput keys = new KeyboardInput();
        JPanel source = new JPanel();
        keys.keyPressed(event(source, KeyEvent.VK_E));
        keys.keyPressed(event(source, KeyEvent.VK_UP));
        check(keys.read(KeyScheme.PLAYER_ONE).interact(), "P1 bấm E");
        check(!keys.read(KeyScheme.PLAYER_ONE).up() && keys.read(KeyScheme.PLAYER_TWO).up(), "hai bộ phím độc lập");
        keys.endFrame();
        keys.keyPressed(event(source, KeyEvent.VK_E)); // hệ điều hành lặp phím
        check(!keys.read(KeyScheme.PLAYER_ONE).interact(), "giữ phím không cầm/đặt liên tục");
        keys.releaseAll();
        check(!keys.read(KeyScheme.PLAYER_TWO).up(), "mất focus thì nhả hết phím");
    }

    private static KeyEvent event(JPanel source, int code) {
        return new KeyEvent(source, KeyEvent.KEY_PRESSED, 0, 0, code, KeyEvent.CHAR_UNDEFINED);
    }

    // ---- tiện ích điều khiển ----

    private static int held(GameWorld w, int player) {
        return w.getPlayers().get(player).getHeld().contents().size();
    }

    /** Đưa người chơi tới ô sàn cạnh quầy (đúng nửa bếp của mình) và quay mặt vào quầy. */
    private static void stand(GameWorld w, int player, int col, int row) {
        for (Direction d : Direction.values()) {
            int fx = col - d.dx;
            int fy = row - d.dy;
            boolean mySide = player == 0 ? fx >= 1 && fx <= 5 : fx >= 7 && fx <= 11;
            if (mySide && fy >= 1 && fy <= 6) {
                Player p = w.getPlayers().get(player);
                p.placeAt(fx + 0.5, fy + 0.5, d);
                check(p.targetStation(w.getMap()) == w.getMap().stationAt(col, row), "đứng đúng trước quầy");
                return;
            }
        }
        throw new IllegalStateException("Không đứng được cạnh quầy " + col + "," + row);
    }

    private static void press(GameWorld w, int player, int col, int row) {
        stand(w, player, col, row);
        step(w, player, new PlayerInput(false, false, false, false, true, false), 0.02);
    }

    private static void hold(GameWorld w, int player, int col, int row) {
        stand(w, player, col, row);
        for (double t = 0; t < GameConfig.CHOP_SECONDS + 0.1; t += 0.05) {
            step(w, player, new PlayerInput(false, false, false, false, false, true), 0.05);
        }
    }

    private static void step(GameWorld w, int player, PlayerInput input, double dt) {
        w.update(dt, player == 0 ? input : PlayerInput.NONE, player == 1 ? input : PlayerInput.NONE);
    }

    private static void wait(GameWorld w, double seconds) {
        for (double t = 0; t < seconds; t += 0.05) {
            w.update(0.05);
        }
    }
}

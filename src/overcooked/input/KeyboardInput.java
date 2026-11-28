package overcooked.input;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.HashSet;
import java.util.Set;

import overcooked.model.PlayerInput;

/** Dịch bàn phím dùng chung thành lệnh của từng người chơi. */
public class KeyboardInput extends KeyAdapter {
    private final Set<Integer> held = new HashSet<>();
    private final Set<Integer> justPressed = new HashSet<>();

    @Override
    public void keyPressed(KeyEvent e) {
        // hệ điều hành tự lặp phím khi giữ: chỉ lần đầu mới tính là "vừa bấm"
        if (held.add(e.getKeyCode())) {
            justPressed.add(e.getKeyCode());
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        held.remove(e.getKeyCode());
    }

    public PlayerInput read(KeyScheme keys) {
        return new PlayerInput(
                any(held, keys.up()),
                any(held, keys.down()),
                any(held, keys.left()),
                any(held, keys.right()),
                any(justPressed, keys.interact()),
                any(held, keys.work()));
    }

    public boolean wasPressed(int... codes) {
        return any(justPressed, codes);
    }

    /** Gọi ở cuối mỗi khung hình. */
    public void endFrame() {
        justPressed.clear();
    }

    /** Khi cửa sổ mất focus sẽ không nhận được sự kiện nhả phím. */
    public void releaseAll() {
        held.clear();
        justPressed.clear();
    }

    private static boolean any(Set<Integer> keys, int[] codes) {
        for (int code : codes) {
            if (keys.contains(code)) {
                return true;
            }
        }
        return false;
    }
}

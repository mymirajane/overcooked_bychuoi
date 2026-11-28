package overcooked.input;

import java.awt.event.KeyEvent;

/** Bộ phím của một người chơi. Mỗi hành động có thể gán nhiều phím. */
public record KeyScheme(int[] up, int[] down, int[] left, int[] right, int[] interact, int[] work) {

    public static final KeyScheme PLAYER_ONE = new KeyScheme(
            new int[] {KeyEvent.VK_W},
            new int[] {KeyEvent.VK_S},
            new int[] {KeyEvent.VK_A},
            new int[] {KeyEvent.VK_D},
            new int[] {KeyEvent.VK_E},
            new int[] {KeyEvent.VK_F});

    public static final KeyScheme PLAYER_TWO = new KeyScheme(
            new int[] {KeyEvent.VK_UP},
            new int[] {KeyEvent.VK_DOWN},
            new int[] {KeyEvent.VK_LEFT},
            new int[] {KeyEvent.VK_RIGHT},
            new int[] {KeyEvent.VK_ENTER, KeyEvent.VK_PERIOD},
            new int[] {KeyEvent.VK_SHIFT, KeyEvent.VK_SLASH});
}

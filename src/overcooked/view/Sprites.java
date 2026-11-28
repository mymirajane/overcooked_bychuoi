package overcooked.view;

import java.awt.Color;
import java.util.Map;

import overcooked.view.pixel.Sprite;

/** Toàn bộ hình pixel của game. Muốn vẽ lại nhân vật hay món ăn thì sửa ở đây. */
final class Sprites {

    // ---------- nguyên liệu ----------

    static final Sprite LETTUCE = Sprite.of(
            "....kkkk....",
            "..kkellekk..",
            ".kelllellek.",
            ".keleeleelk.",
            "kellllllllek",
            "keleellleelk",
            "kEllEelleElk",
            "kEellllllEEk",
            ".kEeelleeEk.",
            "..kkEEEEkk..",
            "....kkkk....");

    static final Sprite LETTUCE_CHOPPED = Sprite.of(
            "..kk....kk..",
            ".klek..keek.",
            ".keek.kllek.",
            "..kkkkkeekk.",
            ".kllek.kkllk",
            "kleelkkleEek",
            ".kEEk.keeEk.",
            "..kk...kkk..");

    static final Sprite TOMATO = Sprite.of(
            ".....kk.....",
            "...kkEEkk...",
            "..keEeeEek..",
            ".krkEeeEkrk.",
            "krwwrEErrrrk",
            "krwrrrrrrrrk",
            "krrrrrrrrrRk",
            "kRrrrrrrrRRk",
            ".kRRrrrRRRk.",
            "..kkRRRRkk..",
            "....kkkk....");

    static final Sprite TOMATO_CHOPPED = Sprite.of(
            "...kkkk.....",
            "..krrrrk....",
            ".krpypprk...",
            ".krppyprkk..",
            ".krypppkrrk.",
            "..krrrkrpprk",
            "...kkkrpypRk",
            ".....krppyRk",
            "......kRRRk.",
            ".......kkk..");

    static final Sprite BREAD = Sprite.of(
            "....kkkkkk....",
            "..kkttTtttkk..",
            ".kttTwttttwtk.",
            "kttttttwtttttk",
            "kttwtttttttwtk",
            "kbbbbbbbbbbbbk",
            "kTTTTTTTTTTTTk",
            "kttttttttttttk",
            ".kbbbbbbbbbbk.",
            "..kkkkkkkkkk..");

    static final Sprite MEAT = Sprite.of(
            "....kkkkk...",
            "..kkppppprk.",
            ".kppwppppprk",
            "kppwwppwpprk",
            "kpppppwwpprk",
            "kpppwppppprk",
            "krppwwpprrRk",
            ".krrpppprRk.",
            "..kRRRRRRk..",
            "...kkkkkk...");

    static final Sprite MEAT_CHOPPED = Sprite.of(
            "...kkkkkk...",
            ".kkrprrprkk.",
            "krpprrprpprk",
            "krrrprrrrprk",
            "kprprrpprrrk",
            "kRrrrprrrrRk",
            ".kRRrrrrRRk.",
            "..kkkkkkkk..");

    static final Sprite MEAT_COOKED = Sprite.of(
            "...kkkkkk...",
            ".kkbbbbbbkk.",
            "kbbBbbBbbBbk",
            "kbBbbBbbBbbk",
            "kBbbBbbBbbbk",
            "kbbbbbbbbbBk",
            ".kBBbbbbBBk.",
            "..kkkkkkkk..");

    static final Sprite MEAT_BURNT = Sprite.of(
            "...kkkkkk...",
            ".kkxxxxXxkk.",
            "kxxXxxGxxxXk",
            "kxXxxxxXxxxk",
            "kxxxGxxxxGxk",
            "kXxxxxXxxxXk",
            ".kXXxxxxXXk.",
            "..kkkkkkkk..");

    // ---------- đĩa và các tầng burger ----------

    static final Sprite PLATE = Sprite.of(
            ".....kkkkkkkk.....",
            "..kkkwwwwwwwwkkk..",
            ".kwwwgggggggwwwwk.",
            "kwwggwwwwwwwwggwwk",
            "kwgwwwwwwwwwwwwgwk",
            "kwwggwwwwwwwwggwwk",
            ".kwwwgggggggggwwk.",
            "..kkgwwwwwwwwgkk..",
            "....kkkkkkkkkk....");

    static final Sprite BUN_TOP = Sprite.of(
            "...kkkkkk...",
            ".kktTwttwkk.",
            "kttwttttwttk",
            "kttttwtttttk",
            "kbbbbbbbbbbk");

    static final Sprite LAYER_TOMATO = Sprite.of(
            "krrrprrprrrk",
            ".kRRRRRRRRk.");

    static final Sprite LAYER_LETTUCE = Sprite.of(
            "kllellellelk",
            ".kekkeekkek.");

    static final Sprite LAYER_PATTY = Sprite.of(
            "kbbBbbBbbBbk",
            "kBBBBBBBBBBk");

    static final Sprite BUN_BOTTOM = Sprite.of(
            "kttttttttttk",
            ".kbbbbbbbbk.",
            "..kkkkkkkk..");

    // ---------- biểu tượng nhỏ ----------

    static final Sprite MINI_LETTUCE = Sprite.of(
            ".kkkkk.",
            "klelelk",
            "kellelk",
            "klleelk",
            ".keEek.",
            "..kkk..");

    static final Sprite MINI_TOMATO = Sprite.of(
            "..kEk..",
            ".kEEEk.",
            "krwrrrk",
            "krrrrrk",
            ".krrRk.",
            "..kkk..");

    static final Sprite MINI_BREAD = Sprite.of(
            "..kkk..",
            ".ktttk.",
            "ktwtwtk",
            "kbbbbbk",
            "kTTTTTk",
            ".kkkkk.");

    static final Sprite MINI_MEAT = Sprite.of(
            "..kkk..",
            ".kbbbk.",
            "kbBbBbk",
            "kBbBbbk",
            ".kbbbk.",
            "..kkk..");

    static final Sprite KNIFE_ICON = Sprite.of(
            "....gg",
            "...ggg",
            "..ggg.",
            ".Bg...",
            "BB....");

    static final Sprite FLAME_ICON = Sprite.of(
            "..r..",
            ".rr..",
            ".ror.",
            "royor",
            ".ryr.");

    static final Sprite KNIFE = Sprite.of(
            ".kk.",
            "kwgk",
            "kwgk",
            "kwgk",
            "kwgk",
            "kwgk",
            "kkkk",
            "kBBk",
            "kbBk",
            "kBBk",
            ".kk.");

    static final Sprite TRASH = Sprite.of(
            ".....kkkk.....",
            ".kkkkkGGkkkkk.",
            "kggggggggggggk",
            "kkkkkkkkkkkkkk",
            ".kGgGGgGGgGGk.",
            ".kGgGGgGGgGGk.",
            ".kGgGGgGGgGGk.",
            ".kGgGGgGGgGGk.",
            ".kGgGGgGGgGGk.",
            ".kGgGGgGGgGGk.",
            "..kGGGGGGGGk..",
            "..kkkkkkkkkk..");

    static final Sprite BELL = Sprite.of(
            "...kk...",
            "..kyyk..",
            ".kywyyk.",
            ".kywyYk.",
            "kyyyyyYk",
            "kYYYYYYk",
            "kkkkkkkk");

    static final Sprite WARNING = Sprite.of(
            ".kkkkk.",
            "krrwrrk",
            "krrwrrk",
            "krrwrrk",
            "krrwrrk",
            "krrrrrk",
            "krrwrrk",
            "krrrrrk",
            ".kkkkk.");

    static final Sprite CHECK = Sprite.of(
            ".kkkkkkk.",
            "keeeeeeek",
            "keeeeeewk",
            "keeeeewek",
            "keweeweek",
            "keewweeek",
            "keeeeeeek",
            ".kkkkkkk.");

    static final Sprite COIN = Sprite.of(
            "..kkkk..",
            ".kyyyyk.",
            "kyywyyYk",
            "kywyyyYk",
            "kywyyyYk",
            "kyyyyyYk",
            ".kYYYYk.",
            "..kkkk..");

    static final Sprite CLOCK = Sprite.of(
            "..kkkk..",
            ".kwwwwk.",
            "kwwkwwwk",
            "kwwkwwwk",
            "kwwkkkwk",
            "kwwwwwwk",
            ".kwwwwk.",
            "..kkkk..");

    static final Sprite HEART = Sprite.of(
            ".rr.rr.",
            "rprrrrr",
            "rrrrrrr",
            ".rrrrr.",
            "..rrr..",
            "...r...");

    static final Sprite STAR = Sprite.of(
            "......kk......",
            ".....kyyk.....",
            ".....kywk.....",
            "....kyywyk....",
            "kkkkkyyyyykkkk",
            "kyyyyyyyyyyyYk",
            ".kyywyyyyyyYk.",
            "..kyyyyyyyYk..",
            "...kyyyyyYk...",
            "..kyyyyyyYYk..",
            "..kyyYkkYYYk..",
            ".kyYk....kYYk.",
            ".kkk......kkk.");

    // ---------- trang trí ----------

    static final Sprite BANANA_CHEF = Sprite.of(
            "......kkkkkk......",
            "....kkwwwwwwkk....",
            "...kwwwwwwwwwwk...",
            "...kgwwwwwwwwgk...",
            "....kggggggggk....",
            "....kyyyyyyyk.....",
            "...kyyyyyyyyYk....",
            "...kykyyyykyYk....",
            "...kyyyyyyyyYk....",
            "...kpyykkyypYk....",
            "...kyyyyyyyyYk....",
            "...kyyyyyyyYk.....",
            "....kyyyyyYYk.....",
            "....kyyyyyYk......",
            ".....kyyyYYk......",
            "......kYYYk.......",
            ".......kBk........");

    static final Sprite BANANA_BUNCH = Sprite.of(
            "......kBk.......",
            ".....kBBBk......",
            "....kykykyk.....",
            "...kyykyykyk....",
            "..kyyYkyyYkyk...",
            "..kyYk.kyYkyyk..",
            ".kyyk..kyykyyYk.",
            ".kBk...kBk.kYBk.",
            "..k.....k...kk..");

    static final Sprite CAT = Sprite.of(
            "..........k...k.",
            ".........kok.kok",
            "....kkkkkkoooook",
            "..kkoYoYokoooook",
            ".koooYoYokkokkok",
            "kookoooookoopook",
            "kokkkkooookooook",
            "koooooookkkkkkk.",
            ".kkkkkkkk.......");

    static final Sprite PLANT = Sprite.of(
            "......kk......",
            "..kk.kllk.kk..",
            ".kllkkeekkllk.",
            ".keeekeekeeek.",
            "..kEeekekeEk..",
            ".kkkkEeeEkkkk.",
            "klllekEEkellek",
            ".kEEEkEEkEEEk.",
            "..kkkkkkkkkk..",
            "..koooooooRk..",
            "...kooooooRk..",
            "...kooooooRk..",
            "....kkkkkkk...");

    static final Sprite VASE = Sprite.of(
            "..kk...kk...",
            ".kppk.kyyk..",
            ".kpyk.kyok..",
            "..kk.kkkk...",
            "..kEkkppk...",
            "...kEkpykk..",
            "...kEEkkEk..",
            "..kkkkkkkk..",
            "..kcccccuk..",
            "..kccccuuk..",
            "...kuuuuk...",
            "....kkkk....");

    static final Sprite CAKE = Sprite.of(
            "......kk......",
            ".....krrk.....",
            "......kk......",
            "..kkkkkkkkkk..",
            ".kwwwwwwwwwwk.",
            ".kwpwwpwwpwwk.",
            ".kppppppppppk.",
            ".kTTTTTTTTTTk.",
            ".kpppppppppwk.",
            "kggggggggggggk",
            ".kkkkkkkkkkkk.");

    static final Sprite JARS = Sprite.of(
            ".kkkk...kkkk..",
            ".kbbk...kbbk..",
            "kkkkkk.kkkkkk.",
            "kcrrrk.kceeek.",
            "krrrrk.keeeek.",
            "kwwwwk.kwwwwk.",
            "krrrrk.keeeek.",
            "krrrRk.keeeEk.",
            "kkkkkk.kkkkkk.");

    static final Sprite MOUSE = Sprite.of(
            "......kk....",
            ".....kpgk...",
            "...kkkggkk..",
            "..kgggggkgk.",
            ".kgggggggggk",
            "kkGggggggkk.",
            "p.kkpkkkpk..",
            ".pp.........");

    // ---------- khách hàng (miệng vẽ thêm theo tâm trạng) ----------

    static final Sprite[] CUSTOMERS = {
        Sprite.of( // gấu
                ".kk......kk.",
                "kbbk....kbbk",
                "kbpbkkkkbpbk",
                ".kbbbbbbbbk.",
                "kbbbbbbbbbbk",
                "kbbkbbbbkbbk",
                "kbbbTkkTbbbk",
                "kbbTTTTTTbbk",
                "kbbTTTTTTbbk",
                ".kbbTTTTbbk.",
                "..kkkkkkkk.."),
        Sprite.of( // thỏ
                "..kk....kk..",
                ".kwpk..kpwk.",
                ".kwpk..kpwk.",
                ".kwpkkkkpwk.",
                "kwwwwwwwwwwk",
                "kwwkwwwwkwwk",
                "kpwwwppwwwpk",
                "kwwwwwwwwwwk",
                "kwwwwwwwwwwk",
                ".kwwwwwwwwk.",
                "..kkkkkkkk.."),
        Sprite.of( // ếch
                "............",
                ".kkk....kkk.",
                "kwwwk..kwwwk",
                "kwkwkkkkwkwk",
                "kwwweeeewwwk",
                "keeeeeeeeeek",
                "kpeeeeeeeepk",
                "keeeeeeeeeek",
                "keeeeeeeeeek",
                ".keeeeeeeek.",
                "..kkkkkkkk.."),
        Sprite.of( // mèo
                ".k........k.",
                "kok......kok",
                "kopk....kpok",
                "koookkkkoook",
                "kooYooooYook",
                "kookooookook",
                "kooooppooook",
                "koowwwwwwook",
                "koowwwwwwook",
                ".kooooooook.",
                "..kkkkkkkk..")
    };

    // ---------- đầu bếp ----------

    private static final String[] HAT = {
        ".....kkkkkk.....",
        "...kkwwwwwwkk...",
        "..kwwwwwwwwwwk..",
        "..kwwwwwwwwgwk..",
        "..kgwwwwwwwwgk..",
        "...kwwwwwwwwk...",
        "...kggggggggk..."
    };

    private static final String[] FRONT = {
        "..kBBssssssBBk..",
        "..kBssssssssBk..",
        "..ksskssssksSk..",
        "..kpsssssssspk..",
        "...kssskksssk...",
        "....kk2222kk....",
        "..kk11122111kk..",
        ".k111111111111k.",
        ".ks11wwwwww11sk.",
        ".kk1kwwwwwwk1kk.",
        "...kkwwwwwwkk..."
    };

    private static final String[] BACK = {
        "..kBBBBBBBBBBk..",
        "..kBBBBBBBBBBk..",
        "..ksBBBBBBBBsk..",
        "..kssBBBBBBssk..",
        "...kssssssssk...",
        "....kk2222kk....",
        "..kk11111111kk..",
        ".k111111111111k.",
        ".ks111w11w111sk.",
        ".kk1k11ww11k1kk.",
        "...kk111111kk..."
    };

    private static final String[] SIDE = {
        "...ksssssBBBk...",
        "..kssssssBBBk...",
        "..kskssssssBk...",
        "..kspssssssBk...",
        "...kkssssssk....",
        "....k2222kk.....",
        "....k211111k....",
        "...k11111111k...",
        "...kw11ss111k...",
        "...kww1kk111k...",
        "...kwwww1111k..."
    };

    private static final String[] LEGS_STAND = {
        "...kUUUkkUUUk...",
        "...kUUk..kUUk...",
        "..kXXXk..kXXXk..",
        "..kkkkk..kkkkk.."
    };

    private static final String[] LEGS_STEP = {
        "...kUUUkkUUUk...",
        "..kXXXk..kUUk...",
        "..kkkkk..kXXXk..",
        ".........kkkkk.."
    };

    private static final String[] LEGS_STEP_MIRRORED = {
        "...kUUUkkUUUk...",
        "...kUUk..kXXXk..",
        "..kXXXk..kkkkk..",
        "..kkkkk........."
    };

    private static final String[] SIDE_LEGS_STAND = {
        "....kUUUUUUk....",
        ".....kUUUUk.....",
        "....kXXXXXk.....",
        "....kkkkkkk....."
    };

    private static final String[] SIDE_LEGS_STEP = {
        "...kUUUkkUUUk...",
        "..kUUk....kUUk..",
        "..kXXk....kXXk..",
        "..kkkk....kkkk.."
    };

    /** Bộ hình của một đầu bếp; mỗi hướng có 4 khung bước chân. */
    static final class Chef {
        final Sprite[] down;
        final Sprite[] up;
        final Sprite[] left;
        final Sprite[] right;

        private Chef(Map<Character, Color> colors) {
            down = walk(colors, FRONT, LEGS_STAND, LEGS_STEP, LEGS_STEP_MIRRORED);
            up = walk(colors, BACK, LEGS_STAND, LEGS_STEP, LEGS_STEP_MIRRORED);
            left = walk(colors, SIDE, SIDE_LEGS_STAND, SIDE_LEGS_STEP, SIDE_LEGS_STEP);
            right = new Sprite[left.length];
            for (int i = 0; i < left.length; i++) {
                right[i] = left[i].mirrored();
            }
        }

        private static Sprite[] walk(Map<Character, Color> colors, String[] body,
                                     String[] stand, String[] stepA, String[] stepB) {
            return new Sprite[] {
                compose(colors, body, stand), compose(colors, body, stepA),
                compose(colors, body, stand), compose(colors, body, stepB)
            };
        }

        private static Sprite compose(Map<Character, Color> colors, String[] body, String[] legs) {
            String[] rows = new String[HAT.length + body.length + legs.length];
            System.arraycopy(HAT, 0, rows, 0, HAT.length);
            System.arraycopy(body, 0, rows, HAT.length, body.length);
            System.arraycopy(legs, 0, rows, HAT.length + body.length, legs.length);
            return Sprite.recolored(colors, rows);
        }
    }

    static final Chef[] CHEFS = {
        new Chef(Map.of('1', new Color(0x3D7FD9), '2', new Color(0xFFD447))),
        new Chef(Map.of('1', new Color(0xD9434E), '2', new Color(0xFFFAF0), 'B', new Color(0xE07B2F)))
    };

    private Sprites() {
    }
}

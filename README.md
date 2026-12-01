# Overcooked by chuoi

Đồ án cuối kỳ môn OOP: game nấu ăn co-op 2 người chung một bàn phím, viết bằng Java Swing thuần, đồ họa pixel art (không cần thư viện hay file ảnh ngoài).

![Màn chơi](docs/gameplay.png)

| Màn tiêu đề | Trời tối cuối ván | Màn kết thúc |
|---|---|---|
| ![Tiêu đề](docs/title.png) | ![Buổi tối](docs/night.png) | ![Kết thúc](docs/gameover.png) |

## Đồ họa "Bếp Chuối"

- Sprite và font pixel tiếng Việt viết ngay trong code (`view/Sprites.java`, `view/pixel/`).
- Khách là gấu, thỏ, ếch, mèo; chờ lâu thì đổi sắc mặt và cáu.
- Cửa sổ chuyển từ ngày sang hoàng hôn rồi đêm theo đồng hồ ván chơi.
- Hiệu ứng vụn thái, hơi nước, khói cháy, tim bay khi giao đúng món.
- Trang trí: biển đèn nhấp nháy, cờ dây, mèo ngủ, chuột chạy ngang, thảm, chậu cây.

Mới vào repo: đọc [hướng dẫn đọc repo](docs/HUONG_DAN_REPO.md).

Nhóm làm chung: xem [phân công và quy trình Git check-in](docs/PHAN_CONG.md).

## Cách chạy

Cần JDK 17 trở lên.

- Windows: nhấp đúp `run.bat`
- macOS / Linux: `sh run.sh`
- IDE (IntelliJ, Eclipse, VS Code): đặt `src` làm thư mục mã nguồn rồi chạy `overcooked.Main`

Nếu phím không ăn, hãy tắt bộ gõ tiếng Việt (Unikey) trước khi chơi.

## Điều khiển

| Hành động | Người chơi 1 (xanh) | Người chơi 2 (đỏ) |
|---|---|---|
| Di chuyển | `W A S D` | `↑ ↓ ← →` |
| Cầm / đặt | `E` | `Enter` (hoặc `.`) |
| Thái (giữ phím) | `F` | `Shift` (hoặc `/`) |

`P` / `Esc`: tạm dừng. `R`: chơi lại.

## Luật chơi

Bếp bị bàn giữa chia đôi. P1 (trái) có thùng nguyên liệu và thớt, P2 (phải) có bếp nấu, đĩa và cửa giao món, nên hai người buộc phải chuyền đồ cho nhau.

| Món | Thành phần | Điểm | Thời hạn |
|---|---|---|---|
| Salad | xà lách thái + cà chua thái | 40 | 60s |
| Burger | bánh mì + thịt chín + xà lách thái | 70 | 80s |
| Burger đặc biệt | burger + cà chua thái | 100 | 100s |

- Thái mất 2s, nấu mất 5s, chín rồi để thêm 6s thì cháy.
- Thịt phải thái trước, sau đó mới đặt lên bếp được.
- Giao sớm được thưởng thêm tối đa 20 điểm. Đơn hết giờ trừ 15, giao sai món trừ 10.
- Một ván 3 phút, tối đa 4 đơn cùng lúc.

Các con số này nằm trong `GameConfig.java` và `Recipe.java`.

## Cấu trúc mã nguồn

```
src/overcooked/
├── Main.java
├── model/            logic game, không phụ thuộc đồ họa
│   ├── item/         Item, Ingredient, Plate
│   │   └── state/    Raw -> Chopped -> Cooked -> Burnt
│   ├── station/      các loại quầy
│   └── order/        công thức, đơn hàng, điểm
├── input/            bàn phím -> lệnh người chơi
└── view/             vẽ pixel art, hiệu ứng, vòng lặp game
    └── pixel/        sprite, bảng màu, font tiếng Việt
```

## OOP và Design Patterns (dùng cho báo cáo)

| Khái niệm | Nằm ở đâu | Ý nghĩa |
|---|---|---|
| Trừu tượng, kế thừa | `Station`, `Item` | lớp cha định nghĩa hành vi chung |
| Interface | `Interactable`, `FoodComponent`, `OrderListener` | hợp đồng giữa các phần |
| Đa hình | `Station.interact()`, `work()`, `update()` | mỗi quầy ghi đè phần của mình |
| Đóng gói | `Ingredient.state`, `OrderManager.getActive()` | chỉ đổi trạng thái qua hành vi |
| State | `IngredientState` và 4 lớp con | hành vi nguyên liệu đổi theo trạng thái |
| Composite | `FoodComponent`, `Plate`, `Ingredient` | đĩa gộp nhiều thành phần |
| Observer | `OrderManager` -> `ScoreBoard`, `PopupFeed` | tính điểm và thông báo tách khỏi quản lý đơn |
| Simple Factory | `OrderFactory`, `KitchenMap.createStation()` | gom nơi khởi tạo đối tượng |
| Visitor | `ItemVisitor` | vẽ vật phẩm mà model không biết về đồ họa |

```mermaid
classDiagram
    Interactable <|.. Station
    Station <|-- CounterStation
    Station <|-- CrateStation
    Station <|-- ChoppingStation
    Station <|-- StoveStation
    Station <|-- PlateStation
    Station <|-- DeliveryStation
    Station <|-- TrashStation
    FoodComponent <|.. Item
    Item <|-- Ingredient
    Item <|-- Plate
    Plate o-- FoodComponent
    Ingredient --> IngredientState
    IngredientState <|.. RawState
    IngredientState <|.. ChoppedState
    IngredientState <|.. CookedState
    IngredientState <|.. BurntState
    OrderListener <|.. ScoreBoard
    OrderManager --> OrderListener
    OrderManager --> OrderFactory
    DeliveryStation --> OrderManager
```

## Sửa bản đồ

Bản đồ là mảng chuỗi `SPLIT_KITCHEN` trong `KitchenMap.java`:

```
#LTBM###SSS##      .  sàn          #  quầy trống     C  thớt
#.....#.....D      S  bếp          P  chồng đĩa      D  giao món
C.....#.....D      X  thùng rác    L T B M  thùng nguyên liệu
#.1...#...2.#      1 2  chỗ xuất phát
C.....#.....P
#.....#.....#
#.....#.....#
##CX####PX###
```

Cửa sổ game đang cố định 13 x 8 ô (`Theme.java`), đổi kích thước bản đồ thì sửa cả ở đó.

## Kiểm thử và chụp layout

- Kiểm thử logic: `test.bat` hoặc `sh test.sh`
- Tạo lại ảnh trong `docs/`:

```
javac -encoding UTF-8 -d out -sourcepath src src/overcooked/Main.java
javac -encoding UTF-8 -d out -cp out tools/Screenshots.java
java -cp out Screenshots
```

## Chưa làm

Âm thanh, bình chữa cháy, rửa chén, nhiều màn chơi, chơi qua mạng.

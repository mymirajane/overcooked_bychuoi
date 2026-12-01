# Hướng dẫn đọc repo (bản tham khảo)

Repo này là **bản demo để tham khảo**. Nhóm sẽ viết code chính ở một repo khác. Đọc để hiểu ý tưởng và cách tổ chức, rồi tự viết lại theo cách mình hiểu.

## 1. Game làm gì

Hai người chơi chung một bàn phím trong một căn bếp bị chia đôi. P1 lấy và thái nguyên liệu, P2 nướng, xếp đĩa và giao món. Khách gọi món có thời hạn, hết 3 phút thì chấm sao.

Chạy thử trước khi đọc code: `run.bat` (Windows) hoặc `sh run.sh`, cần JDK 17 trở lên. Phím và công thức xem trong [README](../README.md).

## 2. Bức tranh tổng thể

Code chia làm ba tầng:

| Tầng | Trả lời câu hỏi | Được biết tới |
|---|---|---|
| `model/` | Luật game là gì? | không biết gì về bàn phím hay hình ảnh |
| `input/` | Người chơi đang bấm gì? | `model` |
| `view/` | Vẽ ra thế nào? | `model`, `input` |

```mermaid
flowchart LR
    BanPhim[Bàn phím] --> input
    input -- PlayerInput --> view
    view -- "update(dt, input)" --> model
    model -- trạng thái --> view
    view --> ManHinh[Màn hình]
```

Điểm quan trọng nhất: `model` không `import` gì từ `view`, `input`, AWT hay Swing. Nhờ vậy đổi toàn bộ đồ họa (đã làm một lần, từ hình trơn sang pixel art) không phải sửa luật chơi, và kiểm thử chạy được mà không cần mở cửa sổ.

## 3. Một khung hình chạy thế nào

`GamePanel` có một `Timer` gọi `tick()` khoảng 60 lần mỗi giây:

1. Tính `dt` (số giây từ khung trước, tối đa 0.05).
2. `renderer.update(...)` cập nhật hoạt ảnh.
3. Tùy màn hình (`TITLE`, `PLAYING`, `PAUSED`, `OVER`) mà xử lý phím.
4. Khi đang chơi: `world.update(dt, inputP1, inputP2)`, bên trong lần lượt là:
   - trừ thời gian ván,
   - mỗi người: di chuyển, tìm quầy trước mặt, cầm/đặt hoặc thái,
   - mỗi quầy: `update(dt)` (chỉ bếp nấu làm gì đó),
   - `orders.update(dt)`: đếm giờ đơn, sinh đơn mới.
5. `repaint()` để vẽ lại.

## 4. Đi theo một món Salad

Đọc đoạn này kèm code là hiểu gần hết phần luật chơi.

| Bước | Người chơi làm | Code chạy |
|---|---|---|
| 1 | P1 lấy xà lách | `CrateStation.interact()` tạo `new Ingredient(LETTUCE)` |
| 2 | Đặt lên thớt | `Station.interact()`: quầy trống nên nhận món |
| 3 | Giữ phím thái | `ChoppingStation.work()` → `Ingredient.chop()` → `RawState.chop()` → đủ 2s thì thành `ChoppedState` |
| 4 | Nhấc lên, đặt ở bàn giữa | `Station.interact()` |
| 5 | P2 lấy đĩa | `PlateStation.interact()` tạo `new Plate()` |
| 6 | P2 cầm đĩa bấm vào xà lách | `Station.interact()` → `Plate.absorb()` → `Ingredient.addTo()` → `Plate.add()` |
| 7 | Làm tương tự với cà chua, rồi giao | `DeliveryStation.interact()` → `OrderManager.deliver()` → `Recipe.matches()` |
| 8 | Cộng điểm, hiện thông báo | `OrderManager` báo cho `ScoreBoard`, `PopupFeed`, `Effects` |

## 5. Giải thích từng phần

Đường dẫn tính từ `src/overcooked/`. `Main.java` chỉ mở cửa sổ và gắn `GamePanel` vào.

### Thư mục gốc của repo

| Đường dẫn | Nội dung |
|---|---|
| `src/` | mã nguồn game |
| `test/` | `GameTests.java`, kiểm thử logic không cần thư viện |
| `tools/` | `Screenshots.java`, dựng cảnh và xuất ảnh |
| `docs/` | ảnh chụp và tài liệu |
| `run.*`, `test.*` | script biên dịch rồi chạy |

### `model/`: lõi game

| File | Vai trò |
|---|---|
| `GameWorld` | toàn bộ một ván: bản đồ, 2 người chơi, đơn hàng, điểm, thời gian |
| `Player` | vị trí, hướng nhìn, đồ đang cầm, di chuyển và va chạm |
| `KitchenMap` | đọc bản đồ từ mảng chuỗi, tạo quầy theo ký tự |
| `PlayerInput` | lệnh của một người trong một khung hình |
| `Direction` | bốn hướng |
| `GameConfig` | các con số cân bằng game |

### `model/item/`: đồ cầm được

| File | Vai trò |
|---|---|
| `Item` | lớp cha; hành vi mặc định là "không làm gì", lớp con ghi đè |
| `Ingredient` | một nguyên liệu, giữ loại, trạng thái và tiến độ |
| `Plate` | đĩa chứa nhiều thành phần |
| `FoodComponent` | interface chung của Composite |
| `IngredientType`, `Stage`, `IngredientKey` | loại, tên trạng thái, và cặp (loại, trạng thái) để so công thức |
| `ItemVisitor` | cho `view` vẽ từng loại đồ |
| `state/` | `RawState`, `ChoppedState`, `CookedState`, `BurntState` |

### `model/station/`: các quầy

| File | Cầm/đặt | Ghi chú |
|---|---|---|
| `Station` | logic chung: lấy, đặt, gộp vào đĩa | lớp cha trừu tượng |
| `CounterStation` | như lớp cha | để tạm, chuyền đồ |
| `CrateStation` | lấy nguyên liệu mới | không giới hạn |
| `ChoppingStation` | như lớp cha | ghi đè `work()` để thái |
| `StoveStation` | chỉ nhận đồ nấu được | ghi đè `update()` để nấu |
| `PlateStation` | lấy hoặc trả đĩa | đĩa không giới hạn |
| `DeliveryStation` | nhận đĩa để giao | gọi `OrderManager` |
| `TrashStation` | vứt đồ | đĩa được giữ lại, đổ sạch |

`Interactable` là interface `interact(Player)`; `StationKind` cho `view` biết vẽ quầy nào.

### `model/order/`: đơn hàng

| File | Vai trò |
|---|---|
| `Recipe` | enum thực đơn: tên, điểm, thời hạn, thành phần |
| `Order` | một đơn đang chờ |
| `OrderFactory` | tạo đơn ngẫu nhiên |
| `OrderManager` | giữ danh sách đơn, đếm giờ, chấm món được giao |
| `OrderListener` | ai muốn biết sự kiện đơn hàng thì cài đặt |
| `ScoreBoard` | điểm, số món đã giao, số đơn lỡ, số sao |

### `input/`

| File | Vai trò |
|---|---|
| `KeyScheme` | bộ phím của P1 và P2 |
| `KeyboardInput` | nhớ phím đang giữ và phím vừa bấm, đổi thành `PlayerInput` |

### `view/`: hình ảnh

| File | Vai trò |
|---|---|
| `GamePanel` | cửa sổ vẽ, vòng lặp, chuyển màn hình, phóng to |
| `GameRenderer` | gọi các lớp vẽ theo đúng thứ tự |
| `KitchenPainter` | quầy, đầu bếp, thanh tiến độ |
| `DecorPainter` | tường, cửa sổ ngày/đêm, sàn, thảm, chuột |
| `HudPainter` | phiếu đơn, điểm, đồng hồ, thanh phím |
| `OverlayPainter` | màn tiêu đề, tạm dừng, kết thúc |
| `ItemPainter` | nguyên liệu, đĩa, biểu tượng |
| `Effects`, `PopupFeed` | hạt hiệu ứng và thông báo |
| `Sprites` | toàn bộ hình pixel viết bằng ký tự |
| `Theme`, `Screen` | kích thước, màu; tên các màn hình |
| `pixel/` | `Sprite`, `Palette`, `PixelFont` (chữ có dấu tiếng Việt), `Pixels` |

## 6. Design Pattern: dùng để giải quyết gì

| Pattern | Ở đâu | Nếu không dùng thì sao |
|---|---|---|
| State | `IngredientState` và 4 lớp con | `Ingredient` đầy `if` kiểm tra đang sống, thái hay chín |
| Composite | `FoodComponent`, `Plate`, `Ingredient` | phải xử lý riêng đĩa và nguyên liệu khi so công thức |
| Observer | `OrderManager` → `OrderListener` | `OrderManager` phải gọi thẳng phần điểm và giao diện |
| Simple Factory | `OrderFactory`, `KitchenMap.createStation()` | việc `new` nằm rải rác nhiều nơi |
| Visitor | `ItemVisitor` | `view` phải dùng `instanceof` để biết đang vẽ gì |

Đa hình rõ nhất ở `Station`: `GameWorld` chỉ gọi `interact()`, `work()`, `update()` mà không cần biết đó là quầy gì. Sơ đồ lớp xem trong [README](../README.md).

## 7. Thứ tự đọc code

1. `GameWorld` (ngắn, thấy toàn cảnh)
2. `Station`, rồi `ChoppingStation` và `StoveStation`
3. `Item`, `Ingredient`, các `state/`, rồi `Plate`
4. `OrderManager`, `Recipe`, `ScoreBoard`
5. `Player`, `KitchenMap`
6. `KeyboardInput`, `GamePanel`
7. `view/` còn lại, chỉ cần khi làm đồ họa

`test/overcooked/GameTests.java` cho thấy mỗi luật chơi được mong đợi ra sao.

## 8. Gợi ý thứ tự dựng ở repo mới

Mỗi bước nên chạy được rồi mới sang bước sau.

| Bước | Làm | Xong khi |
|---|---|---|
| 1 | Cửa sổ và vòng lặp game | một ô vuông di chuyển bằng phím |
| 2 | Bản đồ lưới và va chạm | không đi xuyên quầy |
| 3 | Quầy trống, cầm và đặt | chuyền được một vật qua bàn |
| 4 | Thùng nguyên liệu, thớt, bếp, trạng thái | thái, nấu, cháy được |
| 5 | Đĩa và công thức | ghép được một món |
| 6 | Đơn hàng, giao món, điểm, thời gian | chơi trọn một ván |
| 7 | Hai người chơi, màn tiêu đề, tạm dừng | demo được |
| 8 | Đồ họa và hiệu ứng | làm sau cùng |

## 9. Những chỗ dễ sai

- Giữ phím thì hệ điều hành lặp sự kiện: cầm/đặt chỉ được tính lần bấm đầu.
- Cửa sổ mất focus thì không nhận được sự kiện nhả phím, nhân vật sẽ tự chạy mãi.
- Đi chéo phải chia tốc độ, nếu không sẽ nhanh hơn đi thẳng.
- Cầm đĩa bấm vào nguyên liệu và cầm nguyên liệu bấm vào đĩa đều phải gộp được.
- Tiến độ thái, nấu nên lưu trên nguyên liệu để nhấc lên đặt xuống không mất.
- Bộ gõ tiếng Việt chặn phím `W`.

## 10. Hạn chế của bản demo

Viết repo mới thì nên làm tốt hơn ở những chỗ này:

- `GameConfig` là hằng số tĩnh nên khó đổi theo level.
- Kích thước 13 x 8 và vị trí chia bếp bị viết cứng trong `Theme` và `DecorPainter`.
- `KitchenPainter` chọn cách vẽ bằng `switch` theo `StationKind`; có thể thay bằng đa hình hoặc Visitor.
- `KitchenMap` chỉ hỗ trợ đúng 2 người chơi.
- Chỉ thái được khi tay trống, nên thêm dụng cụ cầm tay sẽ phải sửa `GameWorld`.
- Kiểm thử là một class tự viết, chưa dùng JUnit.
- Chưa có level, âm thanh, rửa chén, bình chữa cháy.

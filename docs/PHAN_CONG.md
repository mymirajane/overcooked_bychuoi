# Phân công nhóm và lịch Git check-in

## 1. Thành viên

| Mã | Tài khoản GitHub | Mảng phụ trách | Thư mục chính (trong `src/overcooked/`) | Trình bày khi bảo vệ |
|---|---|---|---|---|
| TV1 | `mymirajane` | Level & Gameplay | `model/` (các file ngoài cùng) | vòng đời ván chơi, Simple Factory, đa hình `Goal` |
| TV2 | `phamdantam0611` | Bếp & Đơn hàng | `model/item/`, `model/station/`, `model/order/` | State, Composite, Observer |
| TV3 | _(điền tên, cần mời vào repo)_ | Giao diện & Âm thanh | `view/`, `input/` | Visitor, vòng lặp game, tách model và view |

Ai làm mảng nào có thể đổi cho nhau, đổi xong thì sửa bảng này.

## 2. Lịch theo ngày

Kế hoạch 7 ngày. Tên class và hàm chưa có trong code là đề xuất.

| Ngày | TV1 (Level & Gameplay) | TV2 (Bếp & Đơn hàng) | TV3 (Giao diện & Âm thanh) | Mục tiêu cuối ngày |
|---|---|---|---|---|
| **Ngày 1** | Mời TV3 vào repo. Đọc `GameWorld`, `Player`, `KitchenMap`. Tạo class `Level` (bản đồ, `menu`, `timeLimit`, `orderInterval`, `starScores`). | Chạy `test.bat`. Đọc `Station`, `Ingredient`, `IngredientState`, `OrderManager`. Thêm kiểm thử biên cho quầy và đĩa vào `GameTests`. | Chạy `run.bat`. Đọc `GamePanel`, `GameRenderer`, các `Painter`. Tạo khung `SoundPlayer implements OrderListener`. | Ba máy đều chạy được, mỗi người có commit đầu tiên. |
| **Ngày 2** | `GameWorld(Level, Random)`. Chuyển `ROUND_SECONDS`, `ORDER_INTERVAL_SECONDS` vào `Level`. `OrderFactory` chọn món theo `menu`. | Phô mai: `IngredientType.CHEESE`, thùng ký tự `K` trong `createStation()`, `Recipe.CHEESE_BURGER`, hình tạm. | `SoundPlayer`: tiếng thái, chín, giao đúng, sai món (tạo bằng `javax.sound`, không cần file). Phím `M` tắt tiếng. | Có `Level`, chơi được món phô mai, có âm thanh. |
| **Ngày 3** | Interface `Goal`: `describe()`, `isMet()`, `update(GameWorld)`. Code `DeliverCountGoal`, `NoMissedOrderGoal` và kiểm thử. | `Extinguisher extends Item`, `ExtinguisherStation`, thêm `visit(Extinguisher)` vào `ItemVisitor` kèm hình tạm. | Thêm `Screen.LEVEL_SELECT`, xử lý trong `GamePanel.tick()`, chọn level bằng phím. | **Merge lần 1** vào `main`. |
| **Ngày 4** | `NoBurnGoal`. Cấu hình 3 level: Salad; Salad + Burger; đủ món. Gắn `Goal` vào từng level. | `StoveStation.isOnFire()`: cháy lâu thì bốc lửa. Cầm bình và giữ phím thái để dập (sửa `GameWorld.control()`, báo TV1). | `HudPainter` hiện nhiệm vụ của level. Vẽ sprite phô mai. | Chơi được 3 level có nhiệm vụ. |
| **Ngày 5** | Bản đồ riêng cho Level 2 và 3. `LevelProgress`: đạt 1 sao thì mở level sau. | Kiểm thử phô mai, lửa, bình chữa cháy; sửa lỗi. | Sprite lửa và bình, hiệu ứng trong `Effects`. Màn chọn hiện khóa/mở, màn kết thúc hiện nhiệm vụ. | **Merge lần 2**, đủ tính năng. |
| **Ngày 6** | Chơi thử cả 3 level, chỉnh thời gian, điểm, mốc sao. | Viết sơ đồ lớp và phần Design Pattern trong báo cáo; sửa lỗi phần bếp. | Viết hướng dẫn chơi, chụp lại ảnh bằng `tools/Screenshots.java`; sửa lỗi giao diện. | Không còn lỗi làm hỏng ván chơi. |
| **Ngày 7** | Gộp PR cuối, thử clone mới rồi chạy, đánh tag `v1.0`. | Hoàn thiện báo cáo. | Quay video demo, làm slide. | Cả nhóm tập bảo vệ và nộp bài. |

Rửa chén là việc dự phòng, chỉ làm khi các tính năng trên đã xong.

## 3. Check-in mỗi ngày

Mỗi ô là nhánh và commit chính cần push trong ngày. Làm nhỏ hơn và commit nhiều lần càng tốt.

| Ngày | TV1 | TV2 | TV3 |
|---|---|---|---|
| 1 | `feature/level-class`<br>`feat: thêm class Level` | `test/station-edge-cases`<br>`test: thêm trường hợp biên của đĩa` | `feature/sound`<br>`feat: thêm khung SoundPlayer` |
| 2 | `feature/level-class`<br>`refactor: GameWorld nhận Level` | `feature/cheese`<br>`feat: thêm burger phô mai` | `feature/sound`<br>`feat: thêm âm thanh và phím tắt tiếng` |
| 3 | `feature/goals`<br>`feat: thêm interface Goal` | `feature/fire`<br>`feat: thêm bình chữa cháy` | `feature/level-select`<br>`feat: thêm màn chọn level` |
| 4 | `feature/goals`<br>`feat: cấu hình 3 level` | `feature/fire`<br>`feat: bếp bốc cháy và dập lửa` | `feature/goal-hud`<br>`feat: hiện nhiệm vụ trên HUD` |
| 5 | `feature/level-maps`<br>`feat: bản đồ mới và mở khóa level` | `test/fire-cheese`<br>`test: kiểm thử lửa và phô mai` | `feature/sprites-new`<br>`feat: sprite lửa và bình chữa cháy` |
| 6 | `fix/balance`<br>`fix: cân bằng 3 level` | `docs/report-oop`<br>`docs: sơ đồ lớp và design pattern` | `docs/guide`<br>`docs: hướng dẫn chơi và ảnh mới` |
| 7 | tag `v1.0` | `docs/report-oop`<br>`docs: hoàn thiện báo cáo` | `docs/demo`<br>`docs: slide và video demo` |

## 4. Thứ tự phụ thuộc

- TV1 phải xong `Level` (ngày 2) thì TV3 mới làm màn chọn level (ngày 3), nên PR này cần gộp sớm.
- Thêm nguyên liệu mới sẽ làm `view/` **không biên dịch được** cho tới khi bổ sung nhánh `switch` trong `ItemPainter` (2 chỗ) và `Effects` (1 chỗ). TV2 thêm hình tạm trong cùng PR, TV3 vẽ đẹp sau.
- Thêm hàm vào `ItemVisitor` cũng phải cài đặt trong `ItemPainter` ngay trong PR đó.
- Thêm loại quầy mới cần sửa `StationKind`, `KitchenMap.createStation()` và `KitchenPainter.paintStation()`.

File dễ đụng nhau: `KitchenMap`, `GameWorld`, `Recipe`, `Sprites`, `GameTests`, `README.md`. Trước khi sửa, nhắn vào nhóm chat một câu.

## 5. Quy trình Git

### Cài một lần

```
git clone https://github.com/mymirajane/overcooked_bychuoi.git
cd overcooked_bychuoi
git config user.name  "Tên của bạn"
git config user.email "email gắn với tài khoản GitHub của bạn"
```

Email phải đúng với tài khoản GitHub, nếu không commit sẽ không được tính cho bạn.

Mời thành viên: repo → **Settings** → **Collaborators** → **Add people**.

### Mỗi việc một nhánh

```
git switch main
git pull
git switch -c feature/ten-viec
```

Nếu ngày sau làm tiếp nhánh cũ thì `git switch feature/ten-viec`, không cần `-c`.

### Check-in

```
git status
git add <các file đã sửa>
git commit -m "feat: thêm class Level"
git push -u origin feature/ten-viec
```

Trước khi push, chạy kiểm thử: `test.bat` (Windows) hoặc `sh test.sh`.

### Mở PR và gộp

1. Trên GitHub chọn **Compare & pull request**.
2. Ghi rõ đã làm gì, đã thử thế nào, kèm ảnh nếu đổi giao diện.
3. Người review theo vòng: TV2 xem PR của TV1, TV3 xem của TV2, TV1 xem của TV3.
4. Được duyệt và kiểm thử đạt thì mới **Merge**.

### Khi bị xung đột

```
git switch feature/ten-viec
git fetch origin
git merge origin/main
```

Sửa các đoạn có `<<<<<<<`, chạy lại kiểm thử, rồi `git add` và `git commit`.

## 6. Quy ước commit

Dạng `loại: mô tả ngắn`.

| Loại | Dùng khi |
|---|---|
| `feat` | thêm tính năng |
| `fix` | sửa lỗi |
| `test` | thêm, sửa kiểm thử |
| `docs` | tài liệu |
| `refactor` | chỉnh code, không đổi hành vi |

## 7. Quy tắc chung

- Không push thẳng vào `main`.
- Ngày nào làm cũng push, kể cả việc còn dở (trên nhánh riêng).
- Mỗi người commit bằng tài khoản của chính mình. Không commit hộ, không sửa ngày commit.
- PR nhỏ, mỗi PR một việc.
- Mỗi ngày báo ngắn trong nhóm chat: đã xong gì, sắp làm gì, đang kẹt gì.

## 8. Xem đóng góp của từng người

```
git shortlog -sn --all --no-merges
git log --all --no-merges --date=short --pretty="%ad  %an  %s"
```

Trên GitHub: tab **Insights** → **Contributors** (chỉ tính commit đã vào `main`).

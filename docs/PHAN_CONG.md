# Phân công nhóm và quy trình Git check-in

## 1. Thành viên

| Mã | Tài khoản GitHub | Vai trò |
|---|---|---|
| TV1 | `mymirajane` | Trưởng nhóm · lõi game và level |
| TV2 | `phamdantam0611` | Bếp: nguyên liệu, quầy, đơn hàng |
| TV3 | _(điền tên, cần mời vào repo)_ | Giao diện, điều khiển, âm thanh |

Ai làm vai nào có thể đổi cho nhau, đổi xong thì sửa bảng này.

Mời thành viên: repo → **Settings** → **Collaborators** → **Add people**.

## 2. Phạm vi của từng người

| | TV1 | TV2 | TV3 |
|---|---|---|---|
| Thư mục chính | `model/` (các file ngoài cùng) | `model/item/`, `model/station/`, `model/order/` | `view/`, `input/` |
| Đang có sẵn, cần đọc hiểu | `GameWorld`, `Player`, `KitchenMap`, `GameConfig` | State, Composite, Observer, các quầy | `GamePanel`, `GameRenderer`, các `Painter`, `KeyboardInput` |
| Làm thêm | `Level`, `Goal`, mở khóa level, bản đồ mới | bình chữa cháy, món mới (phô mai), rửa chén | màn chọn level, âm thanh, hình cho tính năng mới |
| Trình bày khi bảo vệ | vòng đời ván chơi, Simple Factory, đa hình `Goal` | State, Composite, Observer | Visitor, vòng lặp game, tách model và view |

Đường dẫn tính từ `src/overcooked/`.

## 3. Kế hoạch và mốc check-in

Giả định có 4 tuần. Nếu hạn nộp khác thì dời ngày cho khớp. Mỗi dòng là một Pull Request (PR).

### Tuần 1 (01/12 - 07/12): đọc hiểu và thay đổi nhỏ

| Người | Việc | Nhánh | Xong khi |
|---|---|---|---|
| TV1 | Tạo class `Level` (bản đồ, thực đơn, thời gian, mốc sao), chuyển ván hiện tại thành Level 1 | `feature/level-class` | chơi như cũ, kiểm thử đạt |
| TV2 | Thêm kiểm thử cho các trường hợp biên của quầy và đĩa | `test/station-edge-cases` | thêm ít nhất 8 `check` |
| TV3 | Thêm âm thanh thái, chín, giao món (nghe qua `OrderListener`) | `feature/sound` | có tiếng, tắt được bằng một phím |

### Tuần 2 (08/12 - 14/12): tính năng chính

| Người | Việc | Nhánh | Xong khi |
|---|---|---|---|
| TV1 | Interface `Goal` và 3 nhiệm vụ: giao đủ số món, không để cháy, không lỡ khách | `feature/goals` | mỗi `Goal` có kiểm thử |
| TV2 | Thêm phô mai và món burger phô mai | `feature/cheese` | lấy, thái, lên đĩa, giao được |
| TV3 | Màn chọn level, hiện nhiệm vụ trên HUD | `feature/level-select` | chọn được level đã mở |

### Tuần 3 (15/12 - 21/12): hoàn thiện nội dung

| Người | Việc | Nhánh | Xong khi |
|---|---|---|---|
| TV1 | Bản đồ cho Level 2, 3 và mở khóa khi đạt 1 sao | `feature/level-maps` | chơi liền được 3 level |
| TV2 | Bếp bốc cháy và quầy bình chữa cháy | `feature/fire` | cháy lan được dập, có kiểm thử |
| TV3 | Hình pixel cho phô mai, lửa, bình chữa cháy | `feature/sprites-new` | không còn hình tạm |

Rửa chén là việc dự phòng của TV2, chỉ làm khi ba phần trên đã xong.

### Tuần 4 (22/12 - 28/12): chốt bản nộp

| Người | Việc | Nhánh |
|---|---|---|
| TV1 | Cân bằng thời gian, điểm, mốc sao; đánh tag `v1.0` | `fix/balance` |
| TV2 | Sơ đồ lớp và phần Design Pattern trong báo cáo | `docs/report-oop` |
| TV3 | Ảnh chụp, hướng dẫn chơi, slide demo | `docs/demo` |

Tuần này không thêm tính năng mới, chỉ sửa lỗi.

## 4. Thứ tự phụ thuộc

- TV1 gộp `Level` trước thì TV3 mới làm được màn chọn level.
- TV2 thêm nguyên liệu mới sẽ làm `view/` **không biên dịch được** cho tới khi bổ sung nhánh `switch` trong `ItemPainter` (2 chỗ) và `Effects` (1 chỗ). TV2 thêm hình tạm trong cùng PR, TV3 vẽ đẹp sau.
- Thêm loại quầy mới cần sửa `StationKind`, `KitchenMap.createStation()` và `KitchenPainter.paintStation()`.

File dễ đụng nhau: `KitchenMap`, `GameConfig`, `Recipe`, `Sprites`, `GameTests`, `README.md`. Trước khi sửa, nhắn vào nhóm chat một câu.

## 5. Quy trình Git

### Cài một lần

```
git clone https://github.com/mymirajane/overcooked_bychuoi.git
cd overcooked_bychuoi
git config user.name  "Tên của bạn"
git config user.email "email gắn với tài khoản GitHub của bạn"
```

Email phải đúng với tài khoản GitHub, nếu không commit sẽ không được tính cho bạn.

### Mỗi việc một nhánh

```
git switch main
git pull
git switch -c feature/ten-viec
```

### Check-in (làm xong một phần nhỏ chạy được là commit)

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

| Loại | Dùng khi | Ví dụ |
|---|---|---|
| `feat` | thêm tính năng | `feat: thêm quầy bình chữa cháy` |
| `fix` | sửa lỗi | `fix: đĩa trống không giao được` |
| `test` | thêm, sửa kiểm thử | `test: kiểm tra thịt cháy trên bếp` |
| `docs` | tài liệu | `docs: cập nhật sơ đồ lớp` |
| `refactor` | chỉnh code, không đổi hành vi | `refactor: tách hằng số level` |

## 7. Quy tắc chung

- Không push thẳng vào `main`.
- Mỗi người ít nhất 2 buổi check-in mỗi tuần; dừng làm là push, kể cả việc còn dở (trên nhánh riêng).
- Mỗi người commit bằng tài khoản của chính mình. Không commit hộ, không sửa ngày commit.
- PR nhỏ, mỗi PR một việc.
- Họp 15 phút mỗi tuần: đã xong gì, sắp làm gì, đang kẹt gì.

## 8. Xem đóng góp của từng người

```
git shortlog -sn --all --no-merges
git log --all --no-merges --date=short --pretty="%ad  %an  %s"
```

Trên GitHub: tab **Insights** → **Contributors** (chỉ tính commit đã vào `main`).

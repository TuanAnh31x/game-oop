# THUYẾT MINH OOP – BÁCH KHOA KÝ SỰ (HUST)

## Mục đích

Xây dựng game 2D top-down, 3 màn nối tiếp, dùng **Java 17**, `Swing`, `Graphics2D` mà không dùng engine ngoài. Game có bản đồ, nhân vật hoạt hình, AI, Tinh thần, Stamina, câu đố và trận boss.

## Danh sách các lớp và trách nhiệm

| Lớp | Trách nhiệm |
|---|---|
| `Main` | Entry point, khởi tạo JFrame; hỗ trợ nhiều kích thước màn hình |
| `GamePanel extends JPanel` | Điều khiển game loop, xử lý phím, camera, render map, HUD và popup |
| `GameState` | Quản lý vật phẩm, chỉ số, mảnh tri thức, thời gian và kết thúc |
| `TileMap` | Factory tạo 3 map và collision grid; `Spot` chứa địa điểm tương tác |
| `PuzzleSystems` | Tập hợp thuật toán thuần: Sokoban, phản xạ laser, ghép mã và câu hỏi boss |
| `EnemyAndBossAI.Enemy` | Lớp cơ sở trừu tượng cho kẻ địch và hành vi cập nhật chung |
| `EnemyAndBossAI.Proctor` | Giám thị: dùng đèn pin theo góc nhìn và tấn công Tinh thần |
| `EnemyAndBossAI.Phantom` | Bóng ma: truy đuổi khác kiểu, giảm Tinh thần và trộm vật phẩm |
| `QuizBattle` | Quản lý câu hỏi, thời gian, đáp án và tiến độ kiểm tra của hai thầy và Titan |
| `LibraryVolley` | Quản lý laser, từng viên đạn, va chạm trên bản đồ thư viện và thời điểm mở bệ trả lời |
| `ArtAssets` | Nạp/caching các PNG ảnh nhân vật, map, vật phẩm |
| `SmokeTest` | Kiểm tra logic, khả năng tiếp cận điểm nhiệm vụ và mô phỏng phá đảo |

## 4 tính chất hướng đối tượng

1. **Trừu tượng (abstraction):** `Enemy` là lớp `abstract` đưa ra `detects()`, `attack()` như những hành vi bắt buộc; vòng lặp game không cần biết mỗi đối tượng kẻ địch hoạt động ra sao.
2. **Kế thừa (inheritance):** `Proctor extends Enemy`, `Phantom extends Enemy`, `GamePanel extends JPanel`.
3. **Đa hình (polymorphism):** vòng `for (Enemy enemy : enemies) enemy.update(dt, state, map)` gọi phương thức thuộc các subclass khác nhau thông qua `detects()` / `attack()` / `chase()` được `override`.
4. **Đóng gói (encapsulation):** các lớp tập trung phương thức thao tác lên dữ liệu, ví dụ `GameState.useCaPheDen()` và `MatrixPuzzle.move()` thay vì xử lý thủ công ở màn vẽ. Một số trường trạng thái của prototype được để public để đơn giản hóa, nên chưa phải đóng gói tuyệt đối.

## Quan hệ UML tóm tắt

```mermaid
classDiagram
    JPanel <|-- GamePanel
    Enemy <|-- Proctor
    Enemy <|-- Phantom
    GamePanel --> GameState
    GamePanel --> TileMap
    GamePanel --> PuzzleSystems
    GamePanel --> Enemy
    GamePanel --> QuizBattle
    GamePanel --> LibraryVolley
    LibraryVolley --> TileMap
    GamePanel --> ArtAssets
    TileMap "1" o-- "n" Spot
    PuzzleSystems --> MatrixPuzzle
    PuzzleSystems --> LaserPuzzle
```

## Bất biến quan trọng

- `0 <= san <= 100`, `0 <= stamina <= 100`; tốc độ thay đổi phụ thuộc trạng thái và item.
- Không được chuyển map D3–D5 → C9 nếu chưa có Con Dấu Định Thức và Thẻ sinh viên.
- Không thể lấy Lăng Kính Phổ Quang khi hai ray laser chưa chạm cảm biến.
- Không thể kích hoạt Titan khi chưa đủ 3 Mảnh Tri Thức hoặc chưa giải máy chủ.
- Cổng Parabol chỉ là **lối ra cuối cùng** sau khi boss bị phong ấn.

## Kiểm thử

`SmokeTest` tự động kiểm tra:
- 3 map có spawn đi được và tất cả hotspot chính có đường đi tới.
- Lời giải Sokoban, đường ray-tracing cho 4 lăng kính, thứ tự while → if → else.
- Trạng thái Normal/True Ending.
- Một lượt chơi mô phỏng đầy đủ D3–D5 → C9 → Thư viện → Titan → Parabol (A+).
- Xuất 3 screenshot PNG từ chính `GamePanel` bằng chế độ headless.

## Lưu ý khi bảo vệ

Đây là bản demo MVP chạy được, sử dụng 3 ảnh concept làm map texture và lớp collision xấp xỉ. Nếu giảng viên hỏi vì sao chưa dùng TMX/Tiled, hãy trả lời: phiên bản này ưu tiên kết hợp Java OOP thuần với tài nguyên hình ảnh, có thể thay `TileMap` bằng dữ liệu TMX trong phiên bản tiếp theo mà không ảnh hưởng logic `PuzzleSystems` hay `Enemy`.

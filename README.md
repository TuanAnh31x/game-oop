# Bách Khoa Ký Sự V3.6.9 – Hai bài kiểm tra và trận cuối

Giải nén rồi mở run_windows.bat với Java 17 trở lên.

## Kiểm tra kiến thức

- Giải ma trận ở D3–D5 rồi gặp thầy Giải tích. Qua bài kiểm tra và có thẻ sinh viên, bạn có thể sang C9.
- Giải câu đố quang học ở C9, lấy lăng kính phổ quang rồi gặp thầy Vật lý. Qua bài kiểm tra, bạn có thể sang thư viện.
- Nhấn E để nói chuyện, Enter để bắt đầu hoặc Esc để chuẩn bị thêm. Hai thầy chỉ hỏi kiến thức. Mỗi môn có 5 câu liên tiếp, dùng phím 1–4 để chọn đáp án.
- Trả lời sai hoặc hết 15 giây mất 15 HP. Bạn được thử lại nếu còn HP và giờ thi. Khi hết HP hoặc hết giờ thi trong bài kiểm tra, bạn trượt môn đó và phải thi lại.

## The Grade Titan
- Đến gần The Grade Titan sau khi giải máy chủ và nhấn E. Nhân vật tiếp tục đứng tại vị trí hiện tại. Góc nhìn mở rộng để thấy khu vực chiến đấu và cổng Parabol.
- Dùng WASD hoặc phím mũi tên để né đạn. Giữ Shift để chạy. Vòng trắng ở chân là vị trí tính va chạm. Đạn biến mất khi chạm vật cản hoặc rời khu vực chiến đấu.
- Năm lượt lần lượt có 12, 15, 18, 21 và 24 viên đạn. Trúng đạn mất 12 HP và được miễn sát thương trong 0,85 giây. Đợt bắn vẫn tiếp tục.
- Khi hết đạn, Titan ngắm theo vị trí nhân vật trong 1,05 giây. Rời đường nét đứt và chờ tia đỏ tắt. Trúng tia mất 12 HP. Khi bệ xanh xuất hiện, đến gần rồi nhấn E. Mỗi đáp án đúng trừ 20 HP của Titan. Trả lời sai hoặc hết 15 giây mất 15 HP và có thể thử lại nếu còn máu và giờ thi.
- B dùng bánh mì hoặc xôi, C dùng cà phê, T dùng trà sữa, R uống 247. Khi trả lời, Q loại hai đáp án sai và G dùng giáo trình. P tạm dừng.
- Hạ Titan để mở cổng Parabol. Thua trận này sẽ bị nhốt trong thư viện mãi mãi.

## Lịch sử phiên bản

# Bách Khoa Ký Sự V3.6.7 – Tiếng bước chân

Giải nén, mở run_windows.bat với Java 17 trở lên. Nhấn M khi đi trên bản đồ để bật hoặc tắt tiếng bước chân. Đi bộ và chạy có ba mẫu âm thanh riêng cho mỗi kiểu di chuyển. Tốc độ nhân vật và các trận boss giữ nguyên.

# Bách Khoa Ký Sự V3.6.5 – Màu khung vật phẩm

Giải nén rồi chạy run_windows.bat với Java 17 trở lên. Xem preview/item_colors.png để đối chiếu màu khung.

| Màu khung | Vật phẩm | Tác dụng |
| --- | --- | --- |
| Đỏ | Bánh mì, xôi | +25 HP |
| Xanh lá | Cà phê | +30 thể lực |
| Tím và xanh lá | Nước 247 | +25 Tinh thần, +50 thể lực, tăng tốc 6 giây |
| Tím | Trà sữa | +20 Tinh thần |
| Xanh dương | Giáo trình | Hỗ trợ trả lời câu hỏi |
| Cam | Kẹp phao | Hỗ trợ giải đố hoặc loại đáp án sai |
| Vàng | Vật phẩm nhiệm vụ | Dùng cho tiến trình trò chơi |

Rương có viền theo phần thưởng. Ô trống có nền xám. Các mảnh tri thức đã nhận có viền vàng.

# Bách Khoa Ký Sự V3.6.3 – Va chạm và lối đi

Giải nén cả thư mục và mở run_windows.bat với Java 17 trở lên. Nhấn F3 khi chơi để xem viền chân màu xanh lam, sàn màu xanh lá và vật cản màu đỏ.

- Khung chân 16 × 8. Khi đi chéo hoặc chạy nhanh, nhân vật tiến theo từng bước nhỏ và trượt dọc vật cản.
- D3–D5 có khung riêng cho từng ghế, khối ma trận và nút đỏ. Giữ lối giữa các hàng bàn.
- C9 có ba lối nối kẻ viền vàng. Đã căn lại vách, máy móc, bàn ghế và cửa ra.
- Thư viện có lối vào bên trái, bệ boss và điểm tương tác tách khỏi bệ số 2.
- Xem preview/collision_map1.png đến collision_map3.png. Chấm vàng đánh dấu vị trí tương tác. Vùng tối nằm ngoài sàn.
- Kiểm tra tự động bằng Java 21 với lớp SmokeTest. Chi tiết trong preview/test_results.txt.

## Lịch sử phiên bản

# V3.6.2 – Rà soát va chạm cả ba map

- Căn lại vùng sàn và vật cản theo ảnh nền, dùng khung riêng cho bàn, ghế, tủ, kệ và cột. Hitbox chân 18 × 10 đơn vị thế giới.
- Sửa tọa độ trụ Parabol, giữ lối giữa mở; hai lốc xoáy tím ở hai khe kệ, vùng gây sát thương hình elip trùng vùng cảnh báo.
- Dời điểm tương tác tủ hành lang, giáo sư Vật lý, rương A+ và nước tăng lực để tránh khung vật cản. Dời điểm xuất hiện thư viện ra sàn.
- Khung va chạm căn thủ công; không phải mặt nạ pixel tuyệt đối. Kiểm thử tự động không thay thế chơi tay trên Windows.

## V3.6.1 – Hai vị trí lốc xoáy
- Giữ nguyên kiểu hiển thị lốc xoáy rớt môn như bản V3.6.
- Chỉ còn 2 lốc xoáy trong map 3, ở vị trí trái và phải theo yêu cầu.
- Loại bỏ lốc xoáy thừa ở giữa phía dưới.

# BÁCH KHOA KÝ SỰ – VƯỢT ẢI ĐẠI CƯƠNG | V3.6 – Tight Collision & Falling Vortex

Java OOP / Swing, JDK 17+, 3 map. Bản nâng cấp từ V2: giữ bố cục pixel art; bổ sung collider hình chữ nhật độc lập theo ảnh, đồng bộ kích thước nhân vật người 44×58. Va chạm được dựng thủ công theo vùng, không phải vật lý pixel-perfect.

## Chạy game
Giải nén toàn bộ ZIP. Cài Java/JDK 17+ rồi nhấp `run_windows.bat` (không cần biên dịch lại). Nếu muốn sửa nguồn, chạy `build_windows.bat`. Linux/macOS: `bash build_linux_mac.sh` hoặc `java -jar BachKhoaKySu.jar`.

## Điều khiển
- Enter: bắt đầu/chơi lại; WASD hoặc mũi tên: di chuyển; Shift: chạy, hao thể lực.
- E: tương tác, mở rương, trốn dưới bàn / trong tủ, nhấn lần nữa để ra, mở boss.
- 1–6: sử dụng vật phẩm ở 6 ô túi đồ (các ô tự dồn khi dùng). Trong câu hỏi boss, 1–4 chọn đáp án.
- Q: dùng phao (loại hai đáp án sai trong trận boss; cơ chế bỏ qua câu đố gốc vẫn có ngoài trận).
- G: dùng giáo trình trong trận boss để gợi ý đáp án.
- M: bật/tắt tiếng bước chân; H: ẩn/hiện phím điều khiển; F1 hoặc nút ? Hướng dẫn: mục tiêu + dấu đường + mũi tên; F3: debug va chạm thực.
- ESC/P: tạm dừng khi đang đi; ESC đóng bảng câu đố ngoài trận; R: reset ma trận/chuỗi mã.

## Cơ chế
Camera theo nhân vật zoom 2×, vùng xa tối, thư viện có vùng sáng nhỏ hơn. Bảo vệ áo xanh và giám thị có tuần tra, nghi ngờ tiếng chạy, truy đuổi và tìm kiếm rồi quay lại tuần tra; tường chặn tầm nhìn. F-Phantom và các bẫy gốc vẫn còn.

HP, Tinh thần, thể lực độc lập. Bánh mì +25 HP, cà phê +30 thể lực, trà sữa +20 Tinh thần, nước 247 hồi Tinh thần/thể lực và tăng tốc. 6 ô dành cho vật phẩm tiêu hao, mỗi món chiếm 1 ô; thẻ sinh viên, mảnh tri thức, mã nguồn và bí kíp A+ thuộc vật phẩm nhiệm vụ, không chiếm ô. Nhặt đồ tự động nếu còn ô, hoặc nhấn E. Rương bí mật mở bằng E khi ở gần.

Đồng hồ 30 phút chạy cả khi giải câu đố và đấu boss, dừng ở màn hình tạm dừng. Titan có 100 HP, 5 câu hỏi, 15 giây/câu. Đúng: boss -20 HP; sai/hết giờ: người chơi -15 HP. Mỗi câu sai có thể thử lại. Thắng khi trả lời đúng đủ 5 câu.

## Đường chơi
1. D3–D5: tìm epsilon, delta, thẻ sinh viên, giải ma trận, qua bài kiểm tra của thầy Giải tích rồi qua C9.
2. C9: xoay 4 lăng kính (trái `/`, phải `\`), lấy lăng kính phổ quang, qua bài kiểm tra của thầy Vật lý. Sau đó sương mù F xuất hiện; đi sang thư viện.
3. Thư viện Tạ Quang Bửu: thu thập while/if/else, ghép mã 1–2–3–Enter, mở phòng Titan, né tia và kích hoạt bệ sáng trước mỗi câu. Mở rương bí mật A+ nếu muốn kết thúc tốt nhất. Sau khi đánh bại Titan, ra bằng Cổng Parabol (cổng ra cuối game).

Kết thúc: HP/Tinh thần cạn hoặc hết giờ = thất bại; thắng và ra cổng = Normal; có bí kíp A+ = True Ending.

## Mã nguồn / kiểm thử
`src/` chứa mã Java; `assets/` chứa ảnh và âm thanh WAV; `preview/` chứa ảnh render từ game thật và kết quả kiểm thử; `docs/` giữ tài liệu thiết kế gốc để tham khảo. Tài liệu thiết kế gốc chưa cập nhật toàn bộ thay đổi V3; README này là hướng dẫn V3.

Kiểm thử headless:
```
mkdir -p out
javac --release 17 -encoding UTF-8 -d out src/com/bachkhoa/demdaicuong/*.java
java -Djava.awt.headless=true -ea -cp out com.bachkhoa.demdaicuong.SmokeTest
```
Đã chạy kiểm thử tự động về khả năng tiếp cận hotspot, puzzle, giới hạn túi đồ, AI, và logic đi qua 3 map, 2 bài kiểm tra và Titan đến A+. Kiểm thử playthrough dùng tương tác trực tiếp tại các hotspot, không phải chơi tay toàn bộ đường đi. Chưa kiểm tra loa thực tế và cửa sổ Windows. Không bổ sung save/load, minimap, nhiệm vụ phụ hoặc ngày/đêm.

## V3: Điện và quang học
Ba bẫy C9 có chu kỳ 3 giây (1,5 giây tắt, 0,7 giây cảnh báo, 0,8 giây hoạt động). Tia điện được dựng lại nhiều lần mỗi giây; chạm vùng hoạt động mất 12 HP, có 0,85 giây miễn sát thương. Laser và trạng thái cảm biến dùng cùng một đường tia tính toán; gương lăng kính lý tưởng xoay 90 độ giữa hai hướng, phản xạ theo định luật góc tới bằng góc phản xạ, không mô phỏng khúc xạ/Snell qua lăng kính thủy tinh. Ảnh nền C9 đã xóa phần lớn tia tĩnh, vùng chỉnh sửa có thể còn dấu ghép nền. D3 có 8 bàn có thể ẩn nấp và 4 tủ hàng ngang độc lập, thêm một tủ bên trái. Hướng dẫn hiển thị mục tiêu từng bước, mũi tên và đường chấm theo vùng có thể đi; đường không tính né kẻ địch/bẫy.

## V3.1 – Kiểm thử từng map
Menu chính có nút Chơi chính và ba nút test D3–D5, C9, Thư viện. Bấm chuột hoặc phím 1–3. Trong game, ESC/P/F2 mở bảng tạm dừng để chọn map mới; lựa chọn sẽ thay lượt chơi hiện tại. F2 khi tạm dừng hoặc kết thúc trở về menu chính. Enter khi thua sẽ khởi động lại map test hiện tại (hoặc chiến dịch nếu chơi chính). Mỗi lần test tạo map, HP, Tinh thần, thời gian, túi đồ, AI và câu đố mới; chỉ cấp các vật phẩm/tiến độ bắt buộc từ map trước. Hoàn thành lối ra map 1/2 trong test sẽ tạm dừng thay vì chuyển map; chơi chính vẫn chuyển map như V3.

## V3.2 – Tỷ lệ nhân vật, va chạm và laser
- Nhân vật chính, bảo vệ và giáo sư dùng chung khung sprite 44×58 (trước đây nhân vật chính là 62×82); giữ pixel art và chân cùng cao độ. Quái và boss giữ kích thước riêng.
- Bổ sung collider theo ảnh cho bảng D3, D5, C9, chân tường, vách ngăn và cột. Kiểm tra va chạm dọc đường di chuyển của người chơi và NPC để tránh xuyên qua vật cản mỏng khi chạy. Các collider vẫn là hình chữ nhật được căn thủ công theo ảnh nền, không phải mặt nạ từng pixel.
- Laser tại C9 dùng cùng đoạn tia để vẽ và kiểm tra giao với thân nhân vật. Chạm tia mất ngay 50 HP (nửa thanh đầy), không mất Tinh thần và không bị chặn bởi miễn sát thương Tinh thần. Một lần tiếp xúc liên tục chỉ trừ một lần; rời tia rồi chạm lại sẽ trừ thêm 50 HP. Tia vẫn gây sát thương khi cảm biến đã sáng. Điện giật vẫn -12 HP như V3.
- Giữ nút test từng map, F1 hướng dẫn và F3 hiện collider. Kiểm thử tự động đã kiểm tra các collider mới, tia trước/sau khi xoay, sát thương và kết thúc khi HP bằng 0, cùng toàn bộ bài kiểm thử trước. Chưa chơi tay toàn bộ trên Windows.

## V3.3 – Nền C9 và đèn pin pixel
- Phục hồi vùng sàn sau khi xóa tia tĩnh bằng họa tiết gạch lấy từ ảnh C9 gốc, giữ nguyên bố cục và dải cảnh báo; vùng bị che trong ảnh gốc là tái dựng, không thể khôi phục chính xác dữ liệu pixel bị mất.
- Sprite bảo vệ mới đồng phục xanh đậm, mũ, bộ đàm, cùng khung 44×58.
- Đèn pin pixel 6×6 ô thế giới, nhiều nấc sáng; vàng khi tuần tra, cam khi nghi ngờ/tìm kiếm, đỏ khi đuổi. Tường/vật cản chắn ánh sáng; hướng, khoảng cách và kiểm tra tầm nhìn dùng chung với AI. Bảo vệ/giám thị chuyển sang tìm kiếm khi mất dấu, tiếng chạy vẫn có thể gây nghi ngờ.
- Giữ laser -50 HP, tia điện động -12 HP, lăng kính, F1/F3 và menu test từng map.

## V3.4 – Lối vào D3 và D5
- Bỏ hai cánh cửa trang trí trước phòng D3 và D5, thay bằng nền gạch gốc; giữ biển phòng, khung phía trên và cột tường. Đi qua hai lối này không cần E.
- Bổ sung va chạm riêng cho bốn cột hai bên lối vào. Cửa chuyển map C9 và điều kiện nhiệm vụ không đổi.

## V3.5 – Ẩn nấp và lối đi phòng học
- Nhấn E để ẩn nấp: sprite nhân vật biến mất hoàn toàn, chỉ còn mũi tên pixel xanh trên vị trí ẩn nấp. Nhấn E lần nữa để ra.
- Căn lại vùng va chạm 8 bàn D3, giữ lối đi giữa các cột bàn và hai hàng bàn.
- Tách vật cản thấp khỏi vật cản tầm nhìn: bàn chặn chân nhưng không che tầm nhìn/đèn pin, tường và tủ vẫn che.


## V3.6 – Va chạm sát vật thể và Lốc xoáy rớt môn
- Thu nhỏ collider của người chơi về vùng bàn chân để không bị chặn quá sớm khi áp sát bàn, ghế, tủ và kệ.
- Bịt thêm các khoảng hở trang trí quanh khu boss thư viện và Cổng Parabol để không thể đi xuyên các mảng tường/trụ trắng.
- Thay vùng ERR ở map 3 bằng bẫy **Lốc xoáy rớt môn** có hiệu ứng xoáy tím động và nhãn tên hiển thị phía trên. Chạm bẫy vẫn mất 8 Tinh thần và bị đẩy lùi, nhưng nay có ưu tiên trượt chéo nếu phía sau bị kẹt.
- Các collider tiếp tục được căn thủ công theo ảnh nền, chưa phải va chạm pixel-perfect từng điểm.

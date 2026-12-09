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
- ESC/P: tạm dừng khi đang đi; ESC đóng bảng câu đố/boss; R: reset ma trận/chuỗi mã.

## Cơ chế
Camera theo nhân vật zoom 2×, vùng xa tối, thư viện có vùng sáng nhỏ hơn. Bảo vệ áo xanh và giám thị có tuần tra, nghi ngờ tiếng chạy, truy đuổi và tìm kiếm rồi quay lại tuần tra; tường chặn tầm nhìn. F-Phantom và các bẫy gốc vẫn còn.

HP, SAN, thể lực độc lập. Bánh mì +25 HP, cà phê +30 thể lực, trà sữa +20 SAN, nước 247 hồi SAN/thể lực và tăng tốc. 6 ô dành cho vật phẩm tiêu hao, mỗi món chiếm 1 ô; thẻ sinh viên, mảnh tri thức, mã nguồn và bí kíp A+ thuộc vật phẩm nhiệm vụ, không chiếm ô. Nhặt đồ tự động nếu còn ô, hoặc nhấn E. Rương bí mật mở bằng E khi ở gần.

Đồng hồ 30 phút chạy cả khi giải câu đố và đấu boss, dừng ở màn hình tạm dừng. Mỗi boss có 100 HP, 5 câu hỏi, 15 giây/câu. Đúng: boss -20 HP; sai/hết giờ: người chơi -15 HP. Mỗi câu sai có thể thử lại. Thắng khi trả lời đúng đủ 5 câu.

## Đường chơi
1. D3–D5: tìm epsilon, delta, thẻ sinh viên, giải ma trận, đánh Giáo sư Giải tích rồi qua C9.
2. C9: xoay 4 lăng kính (trái `/`, phải `\`), lấy lăng kính phổ quang, đánh Giáo sư Vật lý. Sau đó sương mù F xuất hiện; đi sang thư viện.
3. Thư viện Tạ Quang Bửu: thu thập while/if/else, ghép mã 1–2–3–Enter, mở phòng Titan, kích hoạt 3 bệ lần lượt (2+2+1 câu hỏi). Mở rương bí mật A+ nếu muốn kết thúc tốt nhất. Sau khi đánh bại Titan, ra bằng Cổng Parabol (cổng ra cuối game).

Kết thúc: HP/SAN cạn hoặc hết giờ = thất bại; thắng và ra cổng = Normal; có bí kíp A+ = True Ending.

## Mã nguồn / kiểm thử
`src/` chứa mã Java; `assets/` chứa ảnh và âm thanh WAV; `preview/` chứa ảnh render từ game thật và kết quả kiểm thử; `docs/` giữ tài liệu thiết kế gốc để tham khảo. Tài liệu thiết kế gốc chưa cập nhật toàn bộ thay đổi V3; README này là hướng dẫn V3.

Kiểm thử headless:
```
mkdir -p out
javac --release 17 -encoding UTF-8 -d out src/com/bachkhoa/demdaicuong/*.java
java -Djava.awt.headless=true -ea -cp out com.bachkhoa.demdaicuong.SmokeTest
```
Đã chạy kiểm thử tự động về khả năng tiếp cận hotspot, puzzle, giới hạn túi đồ, AI, và logic đi qua 3 map, 3 boss đến A+. Kiểm thử playthrough dùng tương tác trực tiếp tại các hotspot, không phải chơi tay toàn bộ đường đi. Chưa kiểm tra loa thực tế và cửa sổ Windows. Không bổ sung save/load, minimap, nhiệm vụ phụ hoặc ngày/đêm.

## V3: Điện và quang học
Ba bẫy C9 có chu kỳ 3 giây (1,5 giây tắt, 0,7 giây cảnh báo, 0,8 giây hoạt động). Tia điện được dựng lại nhiều lần mỗi giây; chạm vùng hoạt động mất 12 HP, có 0,85 giây miễn sát thương. Laser và trạng thái cảm biến dùng cùng một đường tia tính toán; gương lăng kính lý tưởng xoay 90 độ giữa hai hướng, phản xạ theo định luật góc tới bằng góc phản xạ, không mô phỏng khúc xạ/Snell qua lăng kính thủy tinh. Ảnh nền C9 đã xóa phần lớn tia tĩnh, vùng chỉnh sửa có thể còn dấu ghép nền. D3 có 8 bàn có thể ẩn nấp và 4 tủ hàng ngang độc lập, thêm một tủ bên trái. Hướng dẫn hiển thị mục tiêu từng bước, mũi tên và đường chấm theo vùng có thể đi; đường không tính né kẻ địch/bẫy.

## V3.1 – Kiểm thử từng map
Menu chính có nút Chơi chính và ba nút test D3–D5, C9, Thư viện. Bấm chuột hoặc phím 1–3. Trong game, ESC/P/F2 mở bảng tạm dừng để chọn map mới; lựa chọn sẽ thay lượt chơi hiện tại. F2 khi tạm dừng hoặc kết thúc trở về menu chính. Enter khi thua sẽ khởi động lại map test hiện tại (hoặc chiến dịch nếu chơi chính). Mỗi lần test tạo map, HP, SAN, thời gian, túi đồ, AI và câu đố mới; chỉ cấp các vật phẩm/tiến độ bắt buộc từ map trước. Hoàn thành lối ra map 1/2 trong test sẽ tạm dừng thay vì chuyển map; chơi chính vẫn chuyển map như V3.

## V3.2 – Tỷ lệ nhân vật, va chạm và laser
- Nhân vật chính, bảo vệ và giáo sư dùng chung khung sprite 44×58 (trước đây nhân vật chính là 62×82); giữ pixel art và chân cùng cao độ. Quái và boss giữ kích thước riêng.
- Bổ sung collider theo ảnh cho bảng D3, D5, C9, chân tường, vách ngăn và cột. Kiểm tra va chạm dọc đường di chuyển của người chơi và NPC để tránh xuyên qua vật cản mỏng khi chạy. Các collider vẫn là hình chữ nhật được căn thủ công theo ảnh nền, không phải mặt nạ từng pixel.
- Laser tại C9 dùng cùng đoạn tia để vẽ và kiểm tra giao với thân nhân vật. Chạm tia mất ngay 50 HP (nửa thanh đầy), không mất SAN và không bị chặn bởi miễn sát thương SAN. Một lần tiếp xúc liên tục chỉ trừ một lần; rời tia rồi chạm lại sẽ trừ thêm 50 HP. Tia vẫn gây sát thương khi cảm biến đã sáng. Điện giật vẫn -12 HP như V3.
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
- Thay vùng ERR ở map 3 bằng bẫy **Lốc xoáy rớt môn** có hiệu ứng xoáy tím động và nhãn tên hiển thị phía trên. Chạm bẫy vẫn mất 8 SAN và bị đẩy lùi, nhưng nay có ưu tiên trượt chéo nếu phía sau bị kẹt.
- Các collider tiếp tục được căn thủ công theo ảnh nền, chưa phải va chạm pixel-perfect từng điểm.

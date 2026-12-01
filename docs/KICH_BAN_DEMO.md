# Kịch bản demo BookHub

Dùng thiết bị/emulator đã cài app và có Internet. Trước buổi báo cáo, thêm google-services.json và bật Email/Password để demo tài khoản thật. Có thể dùng nút demo trong lúc tập thử, nhưng phải nói rõ đó là chế độ cục bộ.

## Trình tự khoảng 7–10 phút

1. Mở mã nguồn: chỉ ra `ui`, `data/local`, `data/remote`, View Binding và StateFlow.
2. Đăng ký tài khoản A → chụp màn hình và đối chiếu Firebase Authentication Users. Đăng xuất rồi đăng nhập lại; thử email/mật khẩu sai.
3. Mở danh mục → bấm Cập nhật danh mục → quan sát loading và dữ liệu API. Mở chi tiết, xem ảnh, tên tác giả và giá mô phỏng.
4. Nhập tên/tác giả; kết hợp bộ lọc; nhập chuỗi không có kết quả để hiện trạng thái rỗng.
5. Thêm yêu thích → mở tab Yêu thích; thêm/bỏ và quan sát danh sách tự đổi.
6. Thêm sách vào giỏ; tăng đến 10, kiểm tra nút tăng bị tắt; giảm về 1, kiểm tra nút giảm bị tắt; kiểm tra tổng. Xóa một dòng.
7. Tắt mạng sau khi đã tải → duyệt sách/tìm kiếm/sửa giỏ → đóng/mở lại app và kiểm tra dữ liệu vẫn còn. Thử Cập nhật khi offline: phải báo lỗi và giữ danh sách.
8. Bật mạng → Checkout; để trống thông tin, thử số điện thoại sai → điền hợp lệ → nhấn xác nhận → xem chi tiết đơn và giỏ đã trống.
9. Mở lịch sử; xem lại tên, đơn giá, số lượng, tổng. Xoay màn hình tại giỏ/checkout và kiểm tra trạng thái phù hợp.
10. Đăng xuất A → đăng ký/đăng nhập B → xác nhận không thấy giỏ/yêu thích/đơn của A. Quay lại A thấy dữ liệu cũ.
11. Trình bày APK release đã ký trên máy nhóm và kết quả kiểm tra bộ nhớ thực tế.

Nếu API lỗi tại buổi demo: thông báo đúng lỗi thực tế, trình bày dữ liệu offline và thử lại khi mạng ổn định. Không gọi đơn thất bại là đơn thành công.

## Ảnh minh chứng nên chụp

| Tên ảnh gợi ý | Nội dung |
|---|---|
| 01_firebase_login.png | Màn hình đăng nhập cấu hình thật |
| 02_firebase_users.png | Tài khoản thử xuất hiện trong Firebase; che thông tin không cần công khai |
| 03_catalog.png | Danh mục cập nhật API và ảnh sách |
| 04_search_filter.png | Tìm kiếm kết hợp lọc |
| 05_detail_favorite.png | Chi tiết và yêu thích |
| 06_cart.png | Số lượng và tổng tiền |
| 07_offline.png | Danh mục/giỏ dùng khi tắt mạng |
| 08_checkout_validation.png | Kiểm tra đầu vào không hợp lệ |
| 09_order_success.png | Chi tiết đơn thành công |
| 10_uid_isolation.png | Tài khoản B không có đơn A |
| 11_tests.png | Kết quả test thực chạy trong Android Studio |
| 12_release.png | APK release ký thành công |

Chỉ dùng ảnh do nhóm chụp sau khi chạy thật. Không cung cấp mật khẩu hoặc keystore trong ảnh/báo cáo.

# Thuyết minh kỹ thuật BookHub

BookHub hỗ trợ tìm kiếm sách, lưu yêu thích và tạo đơn mua sách mô phỏng. Đăng ký/đăng nhập sử dụng Firebase Email/Password khi nhóm cấu hình project riêng. Danh mục lấy từ Gutendex, Room giữ dữ liệu để xem offline. Giá do ứng dụng giả lập, đơn chỉ lưu cục bộ.

## Kiến trúc và luồng

Activity/Fragment nhận thao tác, hiển thị StateFlow và không truy vấn SQLite trực tiếp. MainViewModel xử lý trạng thái, gọi Repository. BookRepository phối hợp Retrofit với DAO. BookDatabase là Singleton trên Application Context. Màn hình quan sát dữ liệu Room thông qua Flow/StateFlow nên tự cập nhật khi yêu thích/giỏ hàng thay đổi.

Ví dụ tải danh mục: bấm Cập nhật → ViewModel bật loading → Repository gọi Retrofit GET → Gson chuyển JSON thành DTO → DTO chuyển BookEntity → Room cập nhật transaction → Flow phát danh sách → ListAdapter/DiffUtil cập nhật UI. Nếu API lỗi, loading kết thúc, hiển thị lỗi và giữ dữ liệu cũ.

Ví dụ thêm giỏ: bấm Thêm → ViewModel lấy UID → Repository transaction đọc số lượng → kiểm tra tối đa 10 → ghi CartEntity → DAO Flow phát danh sách → UI cập nhật tổng tiền và badge giỏ.

Ví dụ xác nhận đơn: kiểm tra họ tên/điện thoại/địa chỉ → kiểm tra phiên Firebase nếu là tài khoản thật → GET chi tiết các sách trong giỏ → tính lại giá theo công thức mô phỏng và so với giỏ → kiểm tra lại phiên → transaction kiểm tra giỏ chưa thay đổi → lưu OrderEntity và OrderItemEntity → xóa giỏ → mở chi tiết đơn. Không giữ transaction Room trong thời gian chờ mạng. Nút xác nhận bị khóa trong lúc xử lý.

## Dữ liệu

| Bảng | Khóa | Vai trò |
|---|---|---|
| books | id | Danh mục, URL ảnh, giá giả lập, trạng thái hiện trong danh mục |
| favorites | uid + bookId | Một sách chỉ được yêu thích một lần cho mỗi tài khoản |
| cart | uid + bookId | Một dòng mỗi sách/tài khoản; số lượng 1–10 |
| orders | orderId UUID | UID, thời gian, người nhận và tổng tiền |
| order_items | orderId + bookId | Tên, ảnh, giá tại lúc đặt và số lượng |

OrderItem có khóa ngoại đến Order và CASCADE khi xóa Order. OrderItem không khóa ngoại đến Book để lịch sử không phụ thuộc sự tồn tại của danh mục. Giá và tổng là Long đơn vị VND. Không lưu mật khẩu trong bất kỳ bảng nào.

File DB có tên `bookhub.db`, nằm trong sandbox ứng dụng: `/data/user/0/vn.edu.vlu.bookhub/databases/` (đường dẫn `/data/data/vn.edu.vlu.bookhub/databases/` thường trỏ cùng dữ liệu). Có thể kiểm tra bản debug qua Android Studio Device Explorer hoặc App Inspection → Database Inspector. Đóng app trước khi sao lưu file; nếu DB đang mở, phải chú ý cả file WAL/SHM hoặc dùng công cụ export phù hợp. Gỡ app sẽ xóa dữ liệu cục bộ.

## Vòng đời và bộ nhớ

ViewModel giữ trạng thái qua xoay màn hình. Các Fragment chỉ giữ binding trong vòng đời view và gán null trong onDestroyView. repeatOnLifecycle(STARTED) dừng quan sát khi view không hoạt động. Adapter được tháo khỏi RecyclerView khi hủy view. Retrofit/Database dùng instance chung. LeakCanary chỉ nằm ở debugImplementation.

## Bảo mật và phân quyền

UID lấy từ Session do Firebase cung cấp, hoặc UID demo được gắn nhãn riêng. Truy vấn favorites, cart, orders luôn lọc UID. Chi tiết Order chỉ được đọc sau khi tìm được Order theo cả UID và orderId. Ứng dụng không có backend đơn hàng, do đó không có cơ chế phân quyền server cho đơn. Firebase Auth không tự mã hóa hay đồng bộ Room.

EncryptedSharedPreferences mã hóa email khi người dùng chọn ghi nhớ; không mã hóa cả Room. Không lưu mật khẩu hoặc token thủ công. Không đưa keystore, mật khẩu hay service-account private key lên GitHub. google-services.json phải thuộc project của nhóm; app không có tài khoản Firebase mặc định.

## Các câu hỏi thường gặp

**Room khác SQLite thế nào?** Room là lớp trừu tượng trên SQLite, dùng Entity/DAO, kiểm tra truy vấn lúc biên dịch và hỗ trợ Flow/Coroutines.

**Vì sao có Room khi đã có API?** API cung cấp dữ liệu trực tuyến; Room giữ bản cục bộ cho offline và là nguồn dữ liệu giao diện đọc.

**Vì sao dùng Singleton?** Dùng chung database, connection pool và cấu hình; tránh tạo lại tốn tài nguyên.

**Vì sao transaction khi tạo đơn?** Đảm bảo lưu đơn, lưu các dòng đơn và xóa giỏ cùng thành công hoặc cùng rollback.

**Suspend có tự tạo thread không?** Không. Nó cho phép tạm dừng mà không chặn thread; Room suspend và Retrofit suspend có cơ chế thực thi phù hợp. Đọc asset được đưa sang Dispatchers.IO.

**StateFlow dùng làm gì?** Giữ trạng thái hiện tại và phát cập nhật cho UI. Fragment thu thập theo vòng đời để tránh cập nhật view đã hủy.

**Đơn có gửi đến cửa hàng không?** Không. Đây là đơn mô phỏng lưu trên thiết bị; chưa có server đơn hàng.

**Giá lấy ở đâu?** Là quy tắc mô phỏng `49000 + (id % 12) * 10000`, không phải giá thật của Gutenberg hay Gutendex.

**Firebase dùng cho gì?** Đăng ký/đăng nhập tài khoản thật và quản lý phiên. Demo cục bộ là một đường riêng để thử chức năng trước khi có cấu hình.

**Tại sao dùng EncryptedSharedPreferences dù deprecated?** Đề môn học yêu cầu minh họa công nghệ này; nhóm cần xác nhận với giảng viên nếu muốn thay bằng cách mã hóa khác.

**Tại sao có mạng vẫn chưa đặt được?** API có thể timeout/lỗi hoặc phiên Firebase không hợp lệ. Chỉ báo thành công khi thực sự lưu đơn xong. Giỏ được giữ nếu kiểm tra thất bại.

## Công việc nhóm cần làm trước khi nộp

Cấu hình và thử Firebase thật; kiểm tra máy/emulator; chụp ảnh minh chứng thực; kiểm tra rò rỉ bộ nhớ; ký release bằng keystore nhóm; cập nhật báo cáo theo kết quả chạy thật và đóng góp từng người. Không trình bày tài liệu này như biên bản kiểm thử đã hoàn thành.

Gutendex không có giá thương mại hay tồn kho. Bước GET khi checkout kiểm tra sách còn truy cập được; giá vẫn do công thức của BookHub quyết định, không phải xác nhận giá từ nhà bán sách.

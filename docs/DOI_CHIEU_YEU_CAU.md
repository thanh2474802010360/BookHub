# Đối chiếu yêu cầu môn học

| Yêu cầu | Phần triển khai | Việc cần hoàn tất trên máy nhóm |
|---|---|---|
| 100% Kotlin | Tất cả source ứng dụng là Kotlin | Giải thích luồng code cá nhân |
| Single Activity + Fragments, ConstraintLayout, RecyclerView, Material, Bottom Navigation | MainActivity, các Fragment, XML và ListAdapter | Kiểm tra màn hình nhỏ/lớn |
| MVVM, View Binding, LiveData/StateFlow | MainViewModel, Repository, StateFlow; không dùng findViewById | Hiểu cách dữ liệu đến UI |
| Room Entity/DAO/Singleton và offline | 5 bảng, BookDao, BookDatabase | Demo mất mạng và dữ liệu sau mở lại |
| Retrofit/Gson/Coroutines, Loading/Success/Error | BookApi GET, DTO, refresh trạng thái | Gọi API thật trên mạng báo cáo; xác nhận GET đủ với giảng viên |
| Firebase Auth thật và Glide | AuthRepository, Glide | Thêm cấu hình Firebase; bật Email/Password; thử tài khoản thật |
| EncryptedSharedPreferences, bộ nhớ, APK/AAB ký | Email mã hóa, LeakCanary debug, hướng dẫn ký | Kiểm tra bộ nhớ thực; tự tạo Keystore và ký Release |
| Phân công chiều dọc và commit cá nhân | Nguồn ban đầu dùng chung cho nhóm | Mỗi người tự phát triển/kiểm thử tính năng, commit đúng đóng góp; không dựng lại lịch sử giả |

## Phân công phát triển tiếp gợi ý

Tùng: tài khoản, hồ sơ/yêu thích; UI, ViewModel, Room phần yêu thích và Firebase. Vỹ: danh mục/chi tiết/tìm kiếm; UI, ViewModel, Retrofit và Room sách. Thành: giỏ/checkout/lịch sử; UI, ViewModel, Room đơn và GET đối chiếu giá. Mỗi người giải thích được tính năng của mình từ thao tác đến dữ liệu. Không giao một người chỉ viết XML hoặc chỉ Room.

Đề tiến độ có nhắc mỗi sinh viên viết Retrofit Service, còn phần cloud giao một người Firebase Auth. Nhóm cần chốt cách hiểu này với giảng viên. Nguồn ban đầu không tự chứng minh mọi thành viên đã làm đủ các mốc hay có đủ commit.

## Điều chỉnh so với ý tưởng ban đầu

Dùng Gutendex REST API thay file GitHub raw; danh mục tiếng Anh nguồn công khai, 32 sách mẫu. Giữ đơn mô phỏng cục bộ, không POST server. Giá được quy định bằng công thức mô phỏng. Chế độ demo bổ sung để mở dự án khi chưa cấu hình Firebase; khi báo cáo yêu cầu xác thực thật phải dùng Firebase.

Danh mục API có thể khác sách mẫu. Có cơ chế giữ các sách cũ để yêu thích/giỏ không mất khi cập nhật. Chỉ tải trang đầu, chưa phân trang.

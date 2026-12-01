# BookHub

Ứng dụng Android tìm sách và đặt đơn mô phỏng cho đồ án Lập trình ứng dụng di động. Giao diện tiếng Việt; danh mục sử dụng các tác phẩm tiếng Anh công khai từ Project Gutenberg qua Gutendex. Giá bán là dữ liệu giả lập, không phải giá do API cung cấp. Không thu tiền hoặc giao hàng.

## Mở và chạy trong Android Studio

1. Giải nén toàn bộ gói. Chọn **File → Open → thư mục BookHub** chứa `settings.gradle.kts`. Không mở riêng thư mục `app`.
2. Cho Gradle Sync hoàn tất, máy tính cần Internet để tải thư viện lần đầu.
3. Trong Settings → Build, Execution, Deployment → Build Tools → Gradle, chọn Gradle JDK **17** (JDK 21 cũng được Gradle 8.9 hỗ trợ; mã nguồn đặt JVM target 17). Có thể tải JDK 17 ngay trong hộp chọn của Android Studio.
4. Cài Android SDK Platform **35** nếu Android Studio đề nghị. SDK Android được Android Studio lưu tại máy bạn; không chép `local.properties` từ máy người khác.
5. Chọn một emulator hoặc điện thoại Android **7.0 / API 24 trở lên**, chọn cấu hình `app`, nhấn Run ▶.
6. Ở màn hình đầu, bấm **Trải nghiệm thử** để thử ngay. Chế độ này không kiểm chứng Firebase và không được dùng làm minh chứng đăng ký/đăng nhập thật.
7. Ứng dụng có 32 sách mẫu để mở ngay cả khi chưa tải mạng. Bấm **Cập nhật danh mục** để gọi API thật. Danh mục trực tuyến là trang đầu của Gutendex, thường 32 sách; số lượng có thể thay đổi theo API.

Cấu hình được ghim để nhóm dùng chung: AGP 8.7.3, Gradle 8.9, Kotlin 1.9.25, KSP 1.9.25-1.0.20, compileSdk 35, targetSdk 34, minSdk 24. Đây là lựa chọn cho bản demo môn học, không phải yêu cầu targetSdk của đề bài hay cam kết đủ điều kiện phát hành Google Play. Không nâng riêng lẻ Gradle/Kotlin/KSP khi chưa kiểm tra tương thích.

## Kết nối Firebase thật trước buổi bảo vệ

1. Vào https://console.firebase.google.com/ và tạo/chọn project của nhóm.
2. Thêm ứng dụng Android với package **`vn.edu.vlu.bookhub`**. Đây là applicationId, không phải tên thư mục giải nén.
3. Tải `google-services.json` của project đó, đặt trực tiếp trong **BookHub/app/google-services.json**.
4. Vào Authentication → Sign-in method → bật **Email/Password**.
5. Sync Gradle và chạy lại app. Trạng thái màn hình đầu sẽ chuyển sang đăng nhập/đăng ký Firebase.
6. Đăng ký bằng email của nhóm và mật khẩu từ 6 ký tự; kiểm tra tài khoản xuất hiện trong Firebase Console → Authentication → Users.
7. Thử đăng xuất, đăng nhập lại; thử tài khoản B để xác nhận giỏ hàng, yêu thích và lịch sử tách theo UID. Quên mật khẩu gửi email qua Firebase.

Không cần tự bật plugin Google Services: build script chỉ áp dụng plugin khi file JSON tồn tại. Nếu JSON thuộc package khác, Gradle sẽ báo lỗi; tải đúng ứng dụng thay vì sửa ngẫu nhiên nội dung file. Bản APK đóng gói sẵn khi chưa có cấu hình của nhóm sẽ chỉ mở được chế độ demo. Phải build lại APK sau khi thêm cấu hình.

Ứng dụng không lưu mật khẩu. Firebase quản lý phiên đăng nhập; tùy chọn ghi nhớ email dùng EncryptedSharedPreferences. Nếu thiết bị không tạo được kho mã hóa, app báo rõ và tắt tùy chọn ghi nhớ, không chuyển sang lưu email dạng thường. EncryptedSharedPreferences là công nghệ legacy đã deprecated; được giữ để minh họa yêu cầu cụ thể trong đề môn học. Tệp preference mã hóa và cơ sở dữ liệu không được Auto Backup vì `allowBackup=false`.

## Chức năng

- Đăng ký, đăng nhập, gửi yêu cầu đặt lại mật khẩu và đăng xuất Firebase khi có cấu hình.
- Chế độ khám phá demo có nhãn riêng, dùng UID cục bộ cố định.
- Danh sách RecyclerView + MaterialCardView; chi tiết sách; Glide tải bìa và hiển thị ảnh thay thế khi lỗi.
- Tìm theo tên/tác giả, không phân biệt hoa thường/dấu tiếng Việt; kết hợp bộ lọc 5 thể loại.
- Thêm/bỏ yêu thích theo UID.
- Giỏ hàng: thêm, tăng/giảm trong 1–10 cuốn, xóa, tính tổng bằng Long VND.
- Xác nhận thông tin nhận hàng, đối chiếu sách qua API và áp dụng giá mô phỏng, lưu đơn và xóa giỏ trong cùng Room transaction.
- Lịch sử và chi tiết đơn lưu tên, ảnh và giá tại thời điểm đặt; đơn không thay đổi theo giá danh mục.
- Room lưu dữ liệu qua các lần đóng/mở; mỗi tài khoản chỉ truy cập dữ liệu cá nhân của mình qua Repository/DAO.
- Trạng thái đang tải, rỗng, lỗi, thử lại; lỗi cập nhật không xóa danh mục đang có.

## Online và offline

| Thao tác | Khi mất mạng |
|---|---|
| Mở sách mẫu/lấy từ Room, tìm kiếm, lọc, xem chi tiết | Dùng được |
| Yêu thích, sửa giỏ, xem đơn đã lưu | Dùng được sau khi có phiên tài khoản hoặc chọn demo |
| Tải ảnh chưa cache | Hiện ảnh thay thế |
| Đăng ký/đăng nhập mới, đặt lại mật khẩu | Cần mạng |
| Cập nhật danh mục | Thất bại có thông báo; giữ dữ liệu trước đó |
| Xác nhận đơn | Cần mạng kiểm tra giá; thất bại thì giữ giỏ |

Danh mục được UI quan sát từ Room; Retrofit chỉ cập nhật vào Room. Khi cập nhật danh mục, sách không còn trong trang mới được ẩn khỏi mục Sách nhưng vẫn giữ để giỏ/yêu thích cũ hoạt động. Chế độ demo cần chọn lại sau khi tiến trình bị hệ điều hành kết thúc; dữ liệu của UID demo vẫn còn trong Room.

## API

- `GET https://gutendex.com/books/?page=1&languages=en`: trang danh mục.
- `GET https://gutendex.com/books/{id}/`: đối chiếu sách trước tạo đơn. Gutendex không cung cấp giá bán; bước này xác nhận sách còn truy cập được và áp dụng lại công thức giá mô phỏng của app.
- `formats["image/jpeg"]`: URL ảnh; lấy URL Gutenberg HTTPS dự phòng nếu thiếu.
- `subjects`: phân loại đơn giản thành Văn học, Thiếu nhi, Trinh thám, Khoa học viễn tưởng, Triết học; đây là quy tắc của BookHub, không phải phân loại thương mại chính xác.
- Giá mô phỏng: `49.000 + (id % 12) × 10.000 VND`, thống nhất giữa sách mẫu và API.

API công khai có thể chậm hoặc không sẵn sàng. Khi báo cáo nên tải danh mục trước; checkout có gọi mạng thật, không giả báo thành công khi API lỗi. Dự án hiện chỉ dùng GET và tạo đơn cục bộ; chưa có POST đơn lên server. Nếu giảng viên bắt buộc POST cho từng thành viên, cần thống nhất mở rộng trước khi nộp.

## Cấu trúc mã nguồn

```text
app/src/main/java/vn/edu/vlu/bookhub/
  BookHubApp.kt                  Khởi tạo các thành phần dùng chung
  data/
    AuthRepository.kt            Firebase và kho email mã hóa
    BookRepository.kt            Nghiệp vụ, API → Room, transaction đơn
    Rules.kt                     Kiểm tra thông tin, tìm kiếm và tổng tiền
    local/                       Entity, DAO, Database Singleton
    remote/BookApi.kt            Retrofit, DTO và chuyển đổi dữ liệu
  ui/
    MainActivity.kt              Điều hướng một Activity + Fragments
    MainViewModel.kt             StateFlow và sự kiện cho UI
    *Fragment.kt                 Màn hình với View Binding
    Adapters.kt                  ListAdapter và DiffUtil
app/src/main/res/layout/         Giao diện XML
app/src/main/assets/books_seed.json
app/schemas/                    Schema Room do KSP sinh khi build
```

Bản cơ sở dùng một MainViewModel chung cho luồng nhỏ để tránh phức tạp điều hướng. Thành viên cần đọc và hiểu phần mình phụ trách; có thể tách ViewModel theo tính năng khi nhóm phát triển tiếp. Không tạo ba RoomDatabase/RetrofitClient riêng cho ba người.

## Build, test và đóng gói

Windows Terminal tại thư mục BookHub:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug
```

macOS/Linux:

```bash
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

APK debug: `app/build/outputs/apk/debug/app-debug.apk`.

Kiểm thử tích hợp Room trên emulator/điện thoại đang kết nối:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

Kiểm thử này kiểm tra transaction đặt đơn, cách ly UID, giá chụp tại lúc đặt và giữ giỏ khi xác thực thất bại. Nó dùng Room in-memory và API giả có kiểm soát, không phải tài khoản Firebase thật.

Để đáp ứng bản Release ký Keystore của đề bài: Android Studio → Build → Generate Signed App Bundle / APK → APK → Create new Keystore → lưu Keystore riêng của nhóm, chọn release → Finish. Giữ mật khẩu ở nơi riêng, không commit Keystore. Bản debug có LeakCanary; bản release không có LeakCanary. Dùng Android Profiler/LeakCanary kiểm tra trên thiết bị trước buổi bảo vệ.

## Tài liệu báo cáo

- `docs/BAO_CAO_KY_THUAT.md`: kiến trúc, dữ liệu và câu hỏi phản biện.
- `docs/KICH_BAN_DEMO.md`: trình tự demo và danh sách ảnh cần chụp.
- `docs/DOI_CHIEU_YEU_CAU.md`: đối chiếu đề bài và các phần phải hoàn tất trên máy nhóm.
- `docs/KET_QUA_KIEM_TRA.md`: ghi nhận phạm vi kiểm tra thực tế, không thay thế kiểm tra trên điện thoại của nhóm.

## Nhóm

Phan Thanh Tùng — 2474802010537; Trần Nguyễn Kỳ Vỹ — 2474802010450; Ngô Vinh Thành — 2474802010360.

Đây là mã nguồn cơ sở được hỗ trợ tạo để nhóm học, kiểm tra và phát triển. Nhóm cần tuân thủ quy định sử dụng AI của học phần, tự thực hiện và ghi nhận phần đóng góp thực tế. Không tạo lịch sử commit hoặc kết quả chạy thử giả để chứng minh đóng góp.

## Nguồn và giới hạn

https://gutendex.com/ — API metadata; https://www.gutenberg.org/ — sách/bìa; https://firebase.google.com/docs/android/setup — cấu hình Firebase; https://developer.android.com/topic/architecture/data-layer/offline-first — luồng API → lưu cục bộ.

Chỉ làm danh mục/trang đầu; chưa phân trang, đồng bộ đa thiết bị, quản trị, tồn kho thực, thanh toán, vận chuyển hay đồng bộ đơn lên server. Thông tin nhận hàng và đơn nằm trong Room trên thiết bị, không được EncryptedSharedPreferences mã hóa toàn bộ; tùy chọn ghi nhớ email mới dùng kho mã hóa. Ảnh và nội dung bên thứ ba cần kiểm tra quyền sử dụng theo khu vực trước khi phát hành ngoài phạm vi lớp học.

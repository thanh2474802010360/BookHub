# Kết quả kiểm tra bản bàn giao

Ngày kiểm tra: 09/11/2026.

| Kiểm tra | Kết quả thực tế |
|---|---|
| Gradle assembleDebug | Thành công; có APK Debug |
| testDebugUnitTest | 9 test đạt, 0 lỗi, 0 bỏ qua |
| lintDebug | 0 lỗi, 2 cảnh báo |
| assembleDebugAndroidTest | Biên dịch thành công APK kiểm thử Room |
| Chữ ký APK Debug | apksigner verify thành công |
| API mẫu Gutendex GET /books/1342/ | Đã nhận JSON thật có ID, tên, tác giả và dữ liệu bìa |
| Tham chiếu XML/View Binding | Đã biên dịch thành công |

Lệnh kiểm tra cuối:

```bash
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest
```

Báo cáo test HTML: `verification/unit-tests/index.html`. Báo cáo lint: `verification/lint.html`. Các báo cáo phản ánh lần kiểm tra mã nguồn đã bàn giao, không phải kết quả chạy giao diện hoặc xác thực tài khoản Firebase của nhóm.

Các test đơn vị kiểm tra tìm kiếm bỏ dấu, số điện thoại, thông tin người nhận, tính tổng VND và giới hạn số lượng. Bộ kiểm thử tích hợp Room đã viết và biên dịch nhưng CHƯA chạy trên emulator/điện thoại. Chưa có thiết bị Android để thử trực tiếp giao diện, xoay màn hình và bộ nhớ. Chưa cấu hình project Firebase của nhóm, nên chưa xác minh đăng ký/đăng nhập thật hoặc tách dữ liệu giữa hai tài khoản Firebase bằng thao tác UI.

Cảnh báo lint còn lại: DataExtractionRules, OldTargetApi. Cấu hình targetSdk 34 được giữ cho bản đồ án; cần kiểm tra yêu cầu targetSdk hiện hành nếu phát hành lên Google Play. Lint không thay thế kiểm tra rò rỉ bộ nhớ khi chạy ứng dụng.

APK trong thư mục `APK` là bản Debug với tài khoản demo, được ký debug để cài thử. Nó không chứa google-services.json của nhóm và không thay thế APK Release ký Keystore riêng mà đề bài yêu cầu. Sau khi thêm Firebase, cần Sync và build/cài lại ứng dụng.

Trước khi báo cáo: chạy trên thiết bị nhóm, cấu hình và thử Firebase thật, chạy connectedDebugAndroidTest, chụp minh chứng thật, kiểm tra LeakCanary/Profiler và xuất Release có chữ ký riêng.

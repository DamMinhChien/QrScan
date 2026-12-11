# QrScan

Ứng dụng quét và tạo mã QR / mã vạch, tối giản, **chạy hoàn toàn offline, không quảng cáo**. Mở lên là bật camera quét ngay.

## Tính năng

- **Quét** bằng camera hoặc chọn ảnh từ thư viện, tự nhận diện: liên kết, Wi-Fi, chuyển khoản VietQR, số điện thoại, email, SMS, vị trí, danh bạ (vCard) và văn bản. Mỗi loại có hành động phù hợp (mở, sao chép, gọi, kết nối Wi-Fi, thêm danh bạ...).
- **An toàn:** liên kết có scheme nguy hiểm không có nút Mở; VietQR sai CRC có cảnh báo.
- **Lịch sử** các mã đã quét (xoá từng mục hoặc tất cả).
- **Tạo mã** văn bản/link, Wi-Fi, danh bạ, VietQR cá nhân; lưu vào "Của tôi" để dùng lại offline, lưu ảnh PNG hoặc chia sẻ.
- Tiếng Việt (mặc định) và tiếng Anh. Không có quyền Internet; xem [docs/PRIVACY.md](docs/PRIVACY.md).

## Cấu trúc

| Thư mục | Nội dung |
|---|---|
| `core/` | Logic thuần Kotlin Multiplatform: phân loại nội dung mã, Wi-Fi, VietQR, dựng vCard. Có test chạy trên JVM. |
| `androidApp/` | Ứng dụng Android (Jetpack Compose, CameraX, ML Kit, ZXing, Room, Koin, Voyager). |
| `iosApp/` | Giao diện iOS (SwiftUI) dùng lại `core`. Xem phần iOS bên dưới. |

## Phát triển (Android)

Cần JDK 21 và Android SDK (khai `sdk.dir` trong `local.properties`, không commit).

```
./gradlew :androidApp:assembleDebug
./gradlew detekt :core:testAndroidHostTest :androidApp:testDebugUnitTest
```

Trên Windows có cổng kiểm đầy đủ (phân tích tĩnh, test, build, kiểm manifest không có `INTERNET`):

```
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\verify.ps1
```

Quy ước nhánh và commit: xem `CLAUDE.md`.

## iOS

Mã SwiftUI ở `iosApp/` (xem `iosApp/README.md` để build trên Mac). **Phần iOS chưa từng được biên dịch hay chạy thử** vì dự án được viết trên Windows; CI có job macOS để kiểm ở lần đẩy đầu tiên.

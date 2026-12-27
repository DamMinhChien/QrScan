<div align="center">

**Tiếng Việt** | [English](README.en.md)

# QrScan

**Ứng dụng quét và tạo mã QR, mã vạch cho Android & iOS. Quét và tạo mã không cần mạng, không quảng cáo.**

[![Tải APK Android](https://img.shields.io/badge/%E2%AC%87%20T%E1%BA%A2I%20APK%20(ANDROID)-2457F5?style=for-the-badge&logo=android&logoColor=white)](https://github.com/DamMinhChien/QrScan/releases/latest)
[![Bản build iOS](https://img.shields.io/badge/B%E1%BA%A2N%20BUILD%20iOS%20(SIMULATOR)-000000?style=for-the-badge&logo=apple&logoColor=white)](https://github.com/DamMinhChien/QrScan/actions/workflows/ios-ci.yml)

Tệp `.apk` và mã SHA-256 nằm ở [bản phát hành mới nhất](https://github.com/DamMinhChien/QrScan/releases/latest). Bạn cũng có thể [tự build](#tự-build-từ-mã-nguồn).

[![Android CI](https://github.com/DamMinhChien/QrScan/actions/workflows/ci.yml/badge.svg)](https://github.com/DamMinhChien/QrScan/actions/workflows/ci.yml)
[![iOS CI](https://github.com/DamMinhChien/QrScan/actions/workflows/ios-ci.yml/badge.svg)](https://github.com/DamMinhChien/QrScan/actions/workflows/ios-ci.yml)
[![Bản phát hành](https://img.shields.io/github/v/release/DamMinhChien/QrScan?sort=semver&color=2457F5)](https://github.com/DamMinhChien/QrScan/releases)
[![Giấy phép: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
![Android 9+](https://img.shields.io/badge/Android-9%2B-3DDC84?logo=android&logoColor=white)
![iOS 16+](https://img.shields.io/badge/iOS-16%2B-000000?logo=apple&logoColor=white)
![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin-Multiplatform-7F52FF?logo=kotlin&logoColor=white)

[Tính năng](#tính-năng) ·
[Cài đặt](#cài-đặt) ·
[Quyền riêng tư](#quyền-riêng-tư) ·
[Tự build](#tự-build-từ-mã-nguồn) ·
[Đóng góp](#đóng-góp) ·
[Báo lỗi](https://github.com/DamMinhChien/QrScan/issues/new/choose)

</div>

QrScan là ứng dụng mã nguồn mở, viết bằng Kotlin Multiplatform, Jetpack Compose và SwiftUI. Mở lên là quét được ngay.
Ứng dụng nhận ra loại nội dung trong mã (liên kết, Wi-Fi, VietQR, danh bạ...) rồi đưa ra đúng việc bạn cần làm.
Không quảng cáo, không tài khoản. Ứng dụng chỉ dùng mạng để hỏi GitHub xem có bản mới không.

## Tính năng

**Quét**
- Quét bằng camera, có nút đèn flash, hoặc chọn một ảnh có sẵn trong thư viện.
- Mã hai chiều: QR, Data Matrix, Aztec, PDF417. Mã vạch: EAN-13, EAN-8, UPC-A, UPC-E, Code 39, Code 93, Code 128, Codabar, ITF.
- Mỗi loại nội dung có nút riêng, luôn kèm **Sao chép** và **Chia sẻ**:

| Nội dung | Việc làm được |
|---|---|
| Liên kết | Mở liên kết |
| Wi-Fi | Kết nối, sao chép mật khẩu |
| VietQR | Xem ngân hàng, số tài khoản, số tiền, nội dung; sao chép số tài khoản |
| Số điện thoại, SMS, email | Mở màn hình gọi, soạn tin hoặc soạn thư |
| Danh bạ (vCard) | Thêm liên hệ |
| Vị trí | Mở bản đồ |
| Văn bản, mã vạch | Sao chép, chia sẻ |

**An toàn**
- Ứng dụng không tự mở liên kết. Chỉ liên kết `http` và `https` có nút mở; các loại khác không có nút mở.
- VietQR có mã kiểm tra (CRC) sai thì hiện cảnh báo.

**Tạo mã**
- Văn bản hoặc liên kết, Wi-Fi, danh bạ, VietQR cá nhân (chọn ngân hàng, số tiền và nội dung không bắt buộc).
- Lưu vào **Của tôi** để mở lại khi không có mạng, lưu ảnh vào thư viện (Android 10 trở lên) hoặc chia sẻ ảnh PNG.

**Khác**
- Lịch sử quét (bản Android gom theo ngày), xóa từng mục hoặc xóa tất cả.
- Giao diện sáng và tối theo máy, tiếng Việt và tiếng Anh.

## Tình trạng hiện tại

- **Phiên bản đầu tiên là 1.0.0**, chỉ có APK cho Android.
- **Android:** đã chạy thử trên máy ảo. Máy ảo không có camera dùng được nên việc quét bằng camera cần được thử thêm trên điện thoại thật.
- **iOS:** chưa từng chạy trên iPhone thật. CI chỉ build cho simulator. Hãy coi bản iOS là thử nghiệm.

Gặp lỗi trên máy của bạn? [Mở một issue](https://github.com/DamMinhChien/QrScan/issues/new/choose), kèm tên máy và phiên bản hệ điều hành.

## Cài đặt

### Android
1. Tải tệp `qrscan-<phiên bản>.apk` ở [bản phát hành mới nhất](https://github.com/DamMinhChien/QrScan/releases/latest).
2. Mở tệp vừa tải và cho phép cài ứng dụng từ nguồn này nếu Android hỏi.
3. Mở QrScan và cấp quyền máy ảnh. Nếu không cấp, bạn vẫn xem được lịch sử và tạo mã.

Yêu cầu Android 9 (API 28) trở lên.

### iOS
Chưa có bản cài cho iPhone. Tệp `qrscan-ios-ipa` ở mục **Artifacts** của
[iOS CI](https://github.com/DamMinhChien/QrScan/actions/workflows/ios-ci.yml) là bản build cho simulator, **không cài được lên iPhone**.
Muốn thử trên máy thật, bạn cần máy Mac và tự build bằng Xcode theo [hướng dẫn iOS](iosApp/README.md).

Yêu cầu iOS 16.0 trở lên.

### Kiểm tra tệp tải về

Mỗi bản phát hành kèm tệp `.sha256`. Kiểm tra tệp và chữ ký bằng `apksigner` (đi kèm Android SDK build-tools):

```powershell
Get-FileHash qrscan-1.0.0.apk -Algorithm SHA256
apksigner verify --print-certs qrscan-1.0.0.apk
```

Trên Linux hoặc macOS:

```bash
sha256sum -c qrscan-1.0.0.apk.sha256        # Linux
shasum -a 256 -c qrscan-1.0.0.apk.sha256    # macOS
```

### Cập nhật

Trên Android, QrScan hỏi GitHub về bản mới khi mở ứng dụng (khi bật trong **Cài đặt**), hỗ trợ tùy chọn thông báo cập nhật chạy nền, và có nút **Kiểm tra cập nhật** trong tab **Cài đặt**.
Bản iOS cũng báo khi có bản mới nhưng không tự cài được từ GitHub. Nếu muốn nhận tin qua GitHub, bấm **Watch > Custom > Releases**.

## Quyền riêng tư

Bản đầy đủ: [docs/PRIVACY.md](docs/PRIVACY.md).

- Việc nhận diện mã chạy ngay trên máy. Hình từ camera không được lưu.
- Quét và tạo mã không cần mạng. Bản Android chỉ gọi mạng để hỏi GitHub số phiên bản mới nhất, không gửi thông tin về bạn hay các mã của bạn. Bản iOS không có mã gọi mạng. QrScan không có thống kê hay quảng cáo.
- Lịch sử và mã đã lưu chỉ nằm trên máy và **không được mã hóa riêng**. Nội dung mã Wi-Fi bạn quét có cả mật khẩu, hãy xóa mục đó nếu không muốn giữ.
- Trên Android, máy ảnh là quyền duy nhất ứng dụng hỏi bạn. Bản iOS hỏi thêm quyền thêm ảnh khi bạn lưu mã vào thư viện.

## Tự build từ mã nguồn

Cần JDK 21 và Android SDK (compileSdk theo `gradle/libs.versions.toml`; khai `sdk.dir` trong `local.properties`).

```powershell
./gradlew :androidApp:assembleDebug
```

APK nằm ở `androidApp/build/outputs/apk/debug/`.

| Việc | Lệnh |
|---|---|
| Unit test | `./gradlew :core:testAndroidHostTest :androidApp:testDebugUnitTest` |
| Phân tích tĩnh | `./gradlew detekt` |
| Kiểm tra đầy đủ trên Windows, gồm kiểm quyền trong manifest | `powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\verify.ps1` |
| Build bản release | `./gradlew :androidApp:assembleRelease` (cần khóa để ký, xem dưới) |

### Cấu trúc dự án

| Thư mục | Vai trò |
|---|---|
| `core/` | Logic thuần Kotlin Multiplatform: phân loại nội dung mã, Wi-Fi, VietQR, vCard. Có unit test. |
| `androidApp/` | Ứng dụng Android: Jetpack Compose, CameraX, ML Kit, ZXing, Room. |
| `iosApp/` | Ứng dụng iOS: SwiftUI, AVFoundation, Vision, dùng lại `core/`. Xem [hướng dẫn iOS](iosApp/README.md). |
| `site/` | Trang giới thiệu (HTML thuần), đăng lên GitHub Pages khi phát hành phiên bản mới. |

### Ký bản release

Sao chép `.env.example` thành `.env` rồi điền thông tin keystore (`.env` và `keystore/` đã nằm trong `.gitignore`),
hoặc đặt các giá trị đó làm biến môi trường. Thiếu `KEYSTORE_FILE` thì bản release không được ký.

## Phát hành phiên bản mới

Quy ước nhánh: làm trên `dev`, `main` chỉ nhận merge từ `dev`, tag chỉ đánh từ `main`.

1. Trên `dev`, sửa `android-versionName` (và tăng `android-versionCode`) trong `gradle/libs.versions.toml`, viết ghi chú "Có gì mới" (`whats_new_X_Y_Z_N`) trong `androidApp/src/main/res/values/whats_new.xml` và `values-en/whats_new.xml`, rồi commit.
2. Merge `dev` vào `main`, đánh tag trùng phiên bản và đẩy lên:

   ```powershell
   git checkout main
   git merge dev
   git push origin main
   git tag v1.0.0
   git push origin v1.0.0
   ```
3. Workflow [`release.yml`](.github/workflows/release.yml) kiểm tra commit của tag đã nằm trên `main` và tag khớp `versionName`, chạy detekt và test,
   build và ký APK, rồi tạo GitHub Release kèm APK, mã SHA-256 và ghi chú lấy từ "Có gì mới" (không có thì GitHub tự sinh), rồi đăng trang giới thiệu theo tag đó.
   Tag có hậu tố (`v1.1.0-beta.1`) được đánh dấu là bản tiền phát hành.

Cần đặt bốn secret ở **Settings, Secrets and variables, Actions** của repo:
`KEYSTORE_BASE64` (nội dung keystore mã hóa base64), `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.

## Đóng góp

Rất hoan nghênh issue và pull request. Đọc [CONTRIBUTING.md](CONTRIBUTING.md) và [quy tắc ứng xử](CODE_OF_CONDUCT.md).

1. Fork, tạo nhánh từ `dev`.
2. Giữ `./gradlew detekt` và test xanh (hook `.githooks/pre-commit` tự chạy detekt khi commit có thay đổi Kotlin).
3. Commit theo Conventional Commits (`feat:`, `fix:`, `chore:`...). Bật hook bằng `git config core.hooksPath .githooks`.
4. Mở pull request vào `dev`.

Phát hiện lỗ hổng bảo mật? Đừng mở issue công khai, làm theo [SECURITY.md](SECURITY.md).

## Giấy phép và ghi công

Phát hành theo giấy phép [MIT](LICENSE), bản quyền 2026 Đàm Minh Chiến.

Cảm ơn các dự án đã làm nên QrScan:
[Jetpack Compose](https://developer.android.com/jetpack/compose),
[CameraX](https://developer.android.com/training/camerax),
[ML Kit](https://developers.google.com/ml-kit/vision/barcode-scanning) (đọc mã; thư viện của Google, có điều khoản riêng),
[ZXing](https://github.com/zxing/zxing) (tạo mã QR),
[Room](https://developer.android.com/training/data-storage/room),
[Koin](https://insert-koin.io/), [Voyager](https://github.com/adrielcafe/voyager).

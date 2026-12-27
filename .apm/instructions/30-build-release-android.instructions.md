---
description: Luật build và phát hành bản release Android (R8, resources, kiểm APK), rút từ các lỗi thật của dự án Keyboard và cam kết quét và tạo mã offline của QrScan
applyTo: "**/*.gradle.kts,gradle/libs.versions.toml,**/proguard-rules.pro,.github/workflows/*.yml"
---

# Build và phát hành Android

## Bản release
1. **Bật R8 và shrink resources** cho `release` (`isMinifyEnabled = true`, `isShrinkResources = true` trong `androidApp/build.gradle.kts`). Không tắt lại để "cho chắc"; có lỗi thì thêm rule giữ lại.
2. **Lỗi chỉ có ở release thì nghi R8 trước**: reflection, serialization, class tìm theo tên. Sửa bằng `-keep` hẹp trong `androidApp/proguard-rules.pro`, mỗi rule một dòng chú thích vì sao. Không `-keep class **` hay tắt R8.
3. Thư viện tự mang consumer rule thì không chép lại rule của nó vào `proguard-rules.pro`.
4. Giữ `mapping.txt` của đúng bản đã phát hành để dịch ngược stacktrace; log crash từ máy người dùng sẽ bị làm rối tên.

## Offline
1. Quét và tạo mã không cần mạng. Quyền `INTERNET` chỉ để kiểm tra bản mới trên GitHub. Thêm hay nâng thư viện (nhất là ML Kit) thì kiểm lại manifest gộp và xem thư viện có tự gửi dữ liệu không; quyền thừa thì gỡ bằng `tools:node="remove"`.
2. ML Kit dùng bản đóng gói sẵn mô hình (`com.google.mlkit:barcode-scanning`), không đổi sang bản tải mô hình qua Google Play services.

## Kiểm trước khi báo xong
1. **Build xanh không chứng minh app chạy.** Đổi cấu hình build (R8, shrink, plugin Android, đóng gói resources, phiên bản thư viện lớn) thì phải cài APK lên máy ảo `Keyboard_Pixel`, mở app, quét một ảnh có mã, mở kết quả, tạo và lưu một mã. Không có thiết bị thì nói rõ là chưa kiểm.
2. Kiểm APK **release** chứ không chỉ debug khi đổi gì liên quan R8 hoặc resources.
3. Kiểm quyền trong APK (`aapt2` ở `%LOCALAPPDATA%\Android\Sdk\build-tools\<phiên bản>`):
   ```
   aapt2 dump permissions androidApp/build/outputs/apk/release/androidApp-release.apk
   ```
   Không được có quyền vị trí, danh bạ, micro hay mã quảng cáo (`AD_ID`).
4. Báo cáo ghi kích thước APK trước và sau khi đổi gì ảnh hưởng đóng gói.

## Phát hành
1. Tag `vX.Y.Z` chỉ đánh từ `main` sau khi merge `dev`; chạy theo skill `phat-hanh-qrscan`.
2. Mỗi lần nâng phiên bản sửa cùng lúc `android-versionCode` (tăng 1) và `android-versionName` ở `gradle/libs.versions.toml`; tag phải khớp `versionName`. `scripts/release.sh` tự làm việc này.
3. Không đè hay xóa tag đã đẩy. Bản lỗi thì phát hành bản vá mới, ghi cảnh báo ở release cũ.
4. Hook `.githooks/pre-commit` chỉ chạy detekt khi commit đụng `.kt`, `.kts`, `config/detekt/` hoặc `libs.versions.toml`; commit riêng docs, `site/` hay `iosApp/` không bị chạy.

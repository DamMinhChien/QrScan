---
description: Thông tin riêng dự án QrScan - stack, cấu trúc, CodeGraph, verify
---

# Dự án QrScan

## Tổng quan
- Tên: QrScan — ứng dụng Android và iOS quét, tạo mã QR/mã vạch; quét và tạo mã hoàn toàn offline.
- Stack: Kotlin + Jetpack Compose (Material3), Gradle Kotlin DSL, version catalog `gradle/libs.versions.toml`; bản iOS viết bằng SwiftUI, project sinh bằng XcodeGen.
- Package `com.damminhchien.qrscan`. Module `androidApp` (app Android) và `core` (logic thuần Kotlin, KMP: Android + iOS, test ở `core/src/androidHostTest`). `iosApp/` dùng `core` qua framework tĩnh `QrScanCore`, chỉ dựng được trên macOS.
- Quy ước chi tiết: `CLAUDE.md` ở gốc repo. Thiết kế: `docs/superpowers/specs/`. Tài liệu: `docs/`, `iosApp/README.md`.

## Offline
- Manifest chỉ khai `CAMERA` và `INTERNET`. `INTERNET` chỉ để kiểm tra bản mới trên GitHub (mở app nhiều nhất mỗi ngày một lần, và nút "Kiểm tra cập nhật"); không gọi mạng cho việc khác, không gửi mã hay thông tin người dùng. Quyền khác do thư viện tự kéo vào thì gỡ bằng `tools:node="remove"`. Sau khi thêm thư viện, kiểm manifest gộp ở `androidApp/build/intermediates/merged_manifests/`.
- iOS cũng có kiểm tra bản mới (chỉ hỏi GitHub), không tự cài được.

## CodeGraphContext
- Chỉ dùng `codegraphcontext` (`find_code`, `analyze_code_relationships`…).
- Đồ thị rỗng → kiểm tra lại `repo_path` (`D:\Project\QrScan`) trước khi kết luận code không tồn tại.

## Verify
- Build: `./gradlew :androidApp:assembleDebug`
- Phân tích tĩnh: `./gradlew detekt` (không dùng baseline).
- Test: `./gradlew :core:testAndroidHostTest :androidApp:testDebugUnitTest`.
- Trọn gói trên Windows: `.\scripts\verify.ps1` (thêm `-Quick` khi chỉ sửa `core`), phải in `VERIFY OK`; script kiểm cả quyền trong manifest gộp.
- iOS: chỉ build được trên macOS (`iosApp/README.md`). Sửa `iosApp/` hoặc API công khai của `core` mà không có Mac thì ghi rõ là chưa biên dịch.
- Có CI (`.github/workflows/ci.yml` cho Android, `ios-ci.yml` cho iOS, chạy trên push/PR vào `main`/`dev`). Vẫn chạy xanh ở máy trước khi đẩy; báo rõ phần chưa kiểm.

## Commit
- Tiếng Việt, tiền tố Conventional Commits (`feat:`, `fix:`…); hook `.githooks/commit-msg` kiểm tra. Làm trên `dev`, tag chỉ đánh từ `main`.

## Máy ảo để chạy thử
- Dùng chung AVD nhẹ `Keyboard_Pixel` đã tạo cho dự án Keyboard (Pixel 6, Android 36.1 Google Play, 2 GB RAM, 2 core), nằm ở `%USERPROFILE%\.android\avd`, không phụ thuộc Android Studio.
- `cmdline-tools` (`avdmanager`, `sdkmanager`) ở `%LOCALAPPDATA%\Android\Sdk\cmdline-tools\latest\bin`; cần `ANDROID_HOME` trỏ tới SDK khi chạy.
- Bật: `& "$env:LOCALAPPDATA\Android\Sdk\emulator\emulator.exe" -avd Keyboard_Pixel -no-snapshot-save -no-audio` (chạy nền). Chờ `adb shell getprop sys.boot_completed` = 1.
- `adb` ở `%LOCALAPPDATA%\Android\Sdk\platform-tools` (chưa có trong PATH). mobile-mcp dùng thiết bị này; chưa có thiết bị trong `adb devices` thì tự bật máy ảo trước khi kiểm UI.
- Máy ảo không có camera thật: thử quét bằng cách `adb push` ảnh có mã vào máy rồi chọn ảnh từ thư viện; phần quét bằng camera thì ghi là chưa kiểm.

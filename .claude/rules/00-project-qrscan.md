# Dự án QrScan

- Ứng dụng Android quét và tạo mã QR/mã vạch, offline hoàn toàn. Stack: Kotlin + Jetpack Compose (Material3), Gradle Kotlin DSL, version catalog `gradle/libs.versions.toml`.
- Package `com.damminhchien.qrscan`. Module `androidApp` (app), `core` (logic thuần Kotlin, test ở `core/src/androidHostTest`).
- Quy ước chi tiết: `CLAUDE.md`. Thiết kế: `docs/superpowers/specs/`.
- Manifest chỉ khai `CAMERA`; tuyệt đối không có `INTERNET`. Sau khi thêm thư viện, kiểm manifest gộp ở `androidApp/build/intermediates/merged_manifests/`.
- Verify: `./gradlew :androidApp:assembleDebug detekt :core:testAndroidHostTest :androidApp:testDebugUnitTest`.
- Commit tiếng Việt, Conventional Commits; làm trên `dev`, tag chỉ từ `main`.

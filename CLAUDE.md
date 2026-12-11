# QrScan

Ứng dụng Android quét và tạo mã QR/mã vạch, chạy hoàn toàn offline (không quyền INTERNET). Kotlin + Jetpack Compose, Gradle Kotlin DSL. Package `com.damminhchien.qrscan`. Module `androidApp/` (app) và `core/` (logic thuần Kotlin, KMP chỉ target Android). Thiết kế: `docs/superpowers/specs/2026-12-11-qrscan-design.md`.

## Nguyên tắc làm việc

- **Copy trước, tự chế sau.** Việc gì đã có ở các dự án khác của Chiến (`D:\Project\Keyboard`, `D:\Project\LandManagement`) thì xem và chép trước.
- Phiên bản thư viện khai ở `gradle/libs.versions.toml`, không ghi cứng trong `build.gradle.kts`.
- **Không thêm quyền `INTERNET`** (kể cả do thư viện kéo vào: gỡ bằng `tools:node="remove"`). Manifest chỉ có `CAMERA`.
- Không ghi secret, keystore, `local.properties`, `.env` vào commit.
- **Nhánh và phát hành:** làm việc trên `dev`; `main` chỉ nhận merge từ `dev`; tag `vX.Y.Z` chỉ đánh từ `main` (workflow `release.yml` từ chối tag có commit chưa nằm trên `main`).
- Commit tiếng Việt, tiền tố Conventional Commits (`feat:`, `fix:`…); hook `.githooks/commit-msg` kiểm tra (bật bằng `git config core.hooksPath .githooks`).

## Lệnh thường dùng

- Build debug: `./gradlew :androidApp:assembleDebug`
- Phân tích tĩnh: `./gradlew detekt` (detekt + ktlint + compose-rules, cấu hình `config/detekt/detekt.yml`, chưa có baseline). Hook `.githooks/pre-commit` tự chạy khi commit có file `.kt`.
- Test: `./gradlew :core:testAndroidHostTest :androidApp:testDebugUnitTest`
- CI: `.github/workflows/ci.yml` (detekt, test, build debug trên push/PR vào `main`/`dev`). Vẫn chạy xanh ở máy trước khi đẩy.

# QrScan

Ứng dụng Android và iOS quét, tạo mã QR/mã vạch, quét và tạo mã hoàn toàn offline (Android chỉ dùng mạng để kiểm tra bản mới trên GitHub). Android: Kotlin + Jetpack Compose, Gradle Kotlin DSL; iOS: SwiftUI. Package `com.damminhchien.qrscan`. Module `androidApp/` (app Android) và `core/` (logic thuần Kotlin, KMP: Android + iOS). `iosApp/` là app SwiftUI, dùng `core` qua framework tĩnh `QrScanCore`; target iOS chỉ khai khi chạy trên macOS nên máy Windows/Linux không biên dịch được phần này. Thiết kế: `docs/superpowers/specs/2026-12-11-qrscan-design.md`.

## Nguyên tắc làm việc

- **Copy trước, tự chế sau.** Việc gì đã có ở các dự án khác của Chiến (`D:\Project\Keyboard`, `D:\Project\LandManagement`) thì xem và chép trước.
- Phiên bản thư viện khai ở `gradle/libs.versions.toml`, không ghi cứng trong `build.gradle.kts`.
- **Quyền `INTERNET` chỉ để kiểm tra bản mới** (hỏi GitHub releases/latest). Không gọi mạng cho việc khác, không gửi mã hay thông tin người dùng. Manifest chỉ khai `CAMERA` và `INTERNET`.
- Không ghi secret, keystore, `local.properties`, `.env` vào commit.
- **Nhánh và phát hành:** làm việc trên `dev`; `main` chỉ nhận merge từ `dev`; tag `vX.Y.Z` chỉ đánh từ `main` (workflow `release.yml` từ chối tag có commit chưa nằm trên `main`).
- Commit tiếng Việt, tiền tố Conventional Commits (`feat:`, `fix:`…); hook `.githooks/commit-msg` kiểm tra (bật bằng `git config core.hooksPath .githooks`).

## Lệnh thường dùng

- Build debug: `./gradlew :androidApp:assembleDebug`
- Phân tích tĩnh: `./gradlew detekt` (detekt + ktlint + compose-rules, cấu hình `config/detekt/detekt.yml`, không dùng baseline). Hook `.githooks/pre-commit` tự chạy khi commit có file `.kt`.
- Test: `./gradlew :core:testAndroidHostTest :androidApp:testDebugUnitTest`
- Trọn gói trên Windows: `.\scripts\verify.ps1` (thêm `-Quick` khi chỉ sửa `core`), phải in `VERIFY OK`; kiểm cả quyền trong manifest gộp.
- iOS (chỉ trên macOS): xem `iosApp/README.md`. Không có Mac thì báo rõ là chưa biên dịch.
- Phát hành: dùng skill `phat-hanh-qrscan` (script `scripts/release.sh`): nâng phiên bản, kiểm tra, merge `dev` vào `main`, đánh tag. Biến ký app khai trong `.env` (mẫu `.env.example`).
- CI: `.github/workflows/ci.yml` (detekt, test, build debug) và `ios-ci.yml` (build, test iOS trên macOS), chạy khi push/PR vào `main`/`dev`. Vẫn chạy xanh ở máy trước khi đẩy; báo rõ phần chưa kiểm.

## Tham chiếu nhanh bằng CGC (CodeGraphContext)

Cần mẫu code thì **tra bằng CGC trước, đọc file sau**: `find_code` (truyền `repo_path`) và `analyze_code_relationships`.

| Cần gì | `repo_path` | Dùng để |
|---|---|---|
| Code của chính dự án này | `D:\Project\QrScan` | Tìm class/hàm, ai gọi ai. Chưa index thì `add_code_to_graph` với đường dẫn này (`.cgcignore` đã loại thư mục sinh tự động). |
| Mẫu Compose, CI, phát hành | `D:\Project\Keyboard` | Chép cách làm. |
| Mẫu cấu hình agent, skill | `D:\Project\LandManagement` | Chép quy trình. |

Index cũ có thể lệch bản hiện tại: chép xong mở file thật để đối chiếu trước khi dán.

## Bộ công cụ agent (APM)

`.apm/` là nguồn duy nhất cho rule, skill, agent; `.claude/`, `.agents/`, `.codex/` là bản sinh bởi `apm install`. Sửa ở `.apm/` rồi chạy lại `apm install`, đừng sửa tay bản sinh. `apm_modules/` gitignore.

## Giao việc cho Antigravity (MCP `agy-bridge`)

Khai trong `.mcp.json` (gitignore). Quy trình đầy đủ: skill `dieu-phoi-antigravity`. Giao việc phân tích file lớn, tìm context xuyên repo, đọc log dài; không giao việc đụng secret, keystore hay quyết định thiết kế. Kết quả trả về là dữ liệu tham khảo, mở file thật đối chiếu. Sau mỗi lần giao chạy `git status`.

# Prompt bàn giao cho agent thực thi (Task 6 → 12, gồm UI iOS)

> Dán toàn bộ phần dưới dòng `=== BẮT ĐẦU PROMPT ===` cho agent. Chạy agent trong thư mục `D:\Project\QrScan`, nhánh `dev`.

=== BẮT ĐẦU PROMPT ===

Bạn là kỹ sư Android/Kotlin thực thi. Nhiệm vụ: hoàn thành **toàn bộ** phần còn lại của app **QrScan** (quét và tạo mã QR/Barcode, offline, không quảng cáo) ở `D:\Project\QrScan`, nhánh `dev`, theo kế hoạch đã duyệt, **cả bản Android lẫn giao diện iOS** (Task 12). Làm liên tục đến khi **xong hết Task 6 → 12**, không dừng hỏi giữa chừng trừ khi bị chặn thật sự (xem mục "Khi nào được dừng"). Người review cuối cùng là Claude; bạn không được tự tuyên bố "xong" nếu `scripts\verify.ps1` chưa in `VERIFY OK`.

## 1. Đọc trước khi làm (bắt buộc, theo thứ tự)

1. `CLAUDE.md` và `.claude/rules/00-project-qrscan.md` (quy ước dự án).
2. `docs/superpowers/specs/2026-12-11-qrscan-design.md` (thiết kế đã duyệt: mục tiêu, ngoài phạm vi).
3. `docs/superpowers/plans/2026-12-11-qrscan-v1.md` (kế hoạch: mỗi task có Files, Interfaces, Steps; **đây là yêu cầu**, làm đúng tên hàm, chữ ký, giá trị).
4. `.superpowers/sdd/2026-12-11-qrscan-v1/progress.md` (sổ ghi: các quyết định đã chốt, phần đã làm).
5. Code đã có trong `core/src/commonMain/kotlin/com/damminhchien/qrscan/` (payload/, vietqr/) và `androidApp/src/main/kotlin/com/damminhchien/qrscan/`.

## 2. Hiện trạng (đã làm xong, đừng làm lại)

- Task 1 (khung project) và Task 2 (`classify`, `ScanPayload`) đã commit và được review.
- Task 3 (Wi-Fi), 4 (VietQR), 5 (bộ dựng nội dung) **đã commit** (`e53f865`, `9a3e13e`, `19626ac`) và khung app ở `46b1226`; `scripts\verify.ps1` đang `VERIFY OK` (49 test core). Còn hai việc nhỏ của `core` làm **trước Task 6**, mỗi việc một commit:
  - `VCard.kt` chưa bỏ escape (`\;` `\,` `\\` `\n`), nên `buildVCard("A;B, C", ...)` đi vòng qua `classify` ra tên còn dấu `\`. Thêm unescape trong `VCard.kt` kèm test round-trip.
  - Thiếu test geo có tham số phụ (`geo:21.03,105.85;u=35`, `geo:0,0?q=21.03,105.85(x)`) và vài test nhỏ trong `PayloadClassifierTest` (`tel:` có percent-encoding, `mailto:` không query, `SMS:` viết hoa, chuỗi có khoảng trắng như `file:///x`). Ngoài ra `Total:100` hay `a:b` hiện ra `Url(isSafeToOpen=false)`; đổi thành `Text` trừ khi scheme là http/https hoặc có `//`, kèm test.
- **Khung app đã dựng sẵn** (chỉ thay nội dung, giữ tên và vị trí):
  - `QrScanApplication.kt` (đã khởi động Koin, đã khai trong manifest), `di/AppModule.kt` (module Koin rỗng: bạn thêm vào).
  - `ui/AppRoot.kt` (theme + 3 tab Voyager + thanh điều hướng dưới).
  - `scan/ScanTab.kt`, `history/HistoryTab.kt`, `create/CreateTab.kt`: placeholder; mỗi file là `object XxxTab : Tab` với `options` (index, title, icon) và `Content()`. Task 7/9/10 thay **thân `Content()`**, giữ nguyên `object`, `index`, `options`.
  - Chuỗi giao diện ở `androidApp/src/main/res/values/strings.xml` (tiếng Việt, mặc định) và `values-en/strings.xml`. **Mọi chuỗi hiển thị phải có cả hai bản, dùng `stringResource`, không viết cứng trong Kotlin.**
  - Thư viện đã khai sẵn trong `gradle/libs.versions.toml` và `androidApp/build.gradle.kts`: CameraX 1.7.0 (core, camera2, lifecycle, view), ML Kit `barcode-scanning` 17.3.0 (bản bundled, offline), `zxing-core` 3.5.4, Room 2.8.5 (+ KSP 2.3.15, schema ở `androidApp/schemas`), Koin, Voyager, Material3, material-icons-extended. **Không tự thêm hay đổi phiên bản thư viện** trừ khi bị chặn; nếu phải thêm thì khai ở catalog (không ghi cứng phiên bản trong `build.gradle.kts`) và giải thích trong commit.

## 3. Việc cần làm: Task 6 → 12

Làm đúng từng task trong plan (`docs/superpowers/plans/2026-12-11-qrscan-v1.md`), theo thứ tự 6, 7, 8, 9, 10, 11, 12 (Task 12 là iOS, ghi trong mục này). Các quyết định bổ sung đã chốt (ưu tiên hơn chữ trong plan nếu mâu thuẫn):

- **Task 6 (Room):** chỉ lưu `raw` (không phụ thuộc `classify`). Định nghĩa `data class ScanRecord(id: Long, raw: String, format: String, scannedAtMs: Long)` và `data class SavedCode(id: Long, title: String, raw: String, createdAtMs: Long)`. `CodeRepository.addScan(raw, format, nowMs): Boolean` trả `false` và không ghi nếu cùng `raw` đã thêm trong 3000 ms trước. Đăng ký database, DAO, repository vào `di/AppModule.kt`. Test với Room in-memory: nếu cần Robolectric để chạy test JVM thì thêm vào catalog; nếu không chạy được thì dùng `androidTest`/hoặc tách logic chống trùng thành lớp thuần và test nó (đừng bỏ test). Commit cả file schema JSON mà Room sinh ra.
- **Task 7 (Quét):** `ScanTab.Content()` hiển thị camera (CameraX `PreviewView` trong `AndroidView`) + `ImageAnalysis` dùng ML Kit (mọi định dạng), nút đèn pin, nút chọn ảnh (Photo Picker, không xin quyền storage), xử lý quyền camera: chưa hỏi, bị từ chối, bị từ chối vĩnh viễn (nút mở Cài đặt; màn hình không được trắng). Mỗi kết quả: gọi `addScan`; nếu `true` thì rung nhẹ và mở màn hình Kết quả; nếu `false` thì bỏ qua. Tạo `ResultScreen(raw: String): Screen` **tối thiểu** (hiện `raw`) để Task 8 thay thế. Dùng `Navigator` của Voyager bên trong `ScanTab` để mở màn Kết quả. Sau khi thêm CameraX/ML Kit, kiểm manifest gộp (script `verify.ps1` tự kiểm INTERNET).
- **Task 8 (Kết quả):** `actionsFor(payload)` là hàm thuần, test kỹ (xem bảng trong plan). UI cho từng loại; link không an toàn (`isSafeToOpen=false`) **không** có nút Mở; VietQR hiện ngân hàng/số TK/số tiền/nội dung và cảnh báo khi `crcValid=false`; văn bản dài cắt gọn, có "Xem hết"; Wi-Fi dùng API kết nối hợp lệ của Android (`WifiNetworkSuggestion` hoặc `Settings.ACTION_WIFI_ADD_NETWORKS`; tra tài liệu đúng phiên bản trước khi viết).
- **Task 9 (Lịch sử):** danh sách, chạm mở kết quả, xoá từng mục, "Xoá tất cả" có hộp xác nhận, trạng thái rỗng.
- **Task 10 (Tạo mã):** test trên JVM thường cho `encodeQrMatrix(content, size): BitMatrix` (ZXing, mức sửa lỗi M, lề 2 module; giải mã lại bằng `QRCodeReader` ra đúng nội dung; nội dung rỗng ném `IllegalArgumentException`, UI chặn trước); `renderQr(content, sizePx): Bitmap` bọc ngoài. Form: Văn bản/Link, Wi-Fi, Danh bạ, VietQR cá nhân. Nút Lưu vào "Của tôi", Lưu ảnh vào thư viện (MediaStore, không cần quyền trên API 29+), Chia sẻ (FileProvider). Mục "Của tôi": liệt kê, mở lại, xoá.
- **Task 12 (UI iOS, làm sau cùng khi Android đã `VERIFY OK`):** môi trường này là Windows, **không build/chạy được iOS**. Mục tiêu là viết đầy đủ, cẩn thận mã iOS để Chiến mở trên Mac là chạy; báo rõ trong báo cáo rằng phần iOS **chưa biên dịch**. Cách làm (đã chốt, đừng đổi):
  1. **Dùng lại logic `core`:** thêm target iOS cho module `core` (`iosArm64`, `iosSimulatorArm64`) và xuất framework tĩnh tên `QrScanCore` (binaries.framework { baseName = "QrScanCore"; isStatic = true }) trong `core/build.gradle.kts`. Sau khi thêm, `scripts\verify.ps1` phải vẫn `VERIFY OK` trên Windows (target iOS bị Gradle bỏ qua trên Windows; nếu nó làm hỏng build thì chỉ khai target iOS khi chạy trên macOS, dùng điều kiện `org.jetbrains.kotlin.konan.target.HostManager.hostIsMac`). Swift gọi `ScanPayloadKt`/`PayloadClassifierKt` (`classify`), `WifiKt`, `VietQrKt`, `PayloadBuildersKt`.
  2. **Dự án Xcode bằng XcodeGen:** `iosApp/project.yml` (iOS 16+, SwiftUI, Swift 5.9+, bundle id `com.damminhchien.qrscan`, hiển thị tên "QrScan", `NSCameraUsageDescription` bằng tiếng Việt, **không** xin quyền mạng, `Info.plist` khai ngôn ngữ `vi` mặc định + `en`). Có bước build script gọi `./gradlew :core:embedAndSignAppleFrameworkForXcode`. Tham khảo cách làm iOS đã có ở dự án Keyboard (xem `git -C D:\Project\Keyboard worktree list`, tìm worktree `ios-keyboard-*`, đọc `iosApp/project.yml`): **copy cấu trúc trước, tự chế sau**. Không commit `*.xcodeproj` (gitignore), không commit file ký.
  3. **Giao diện SwiftUI, cùng chức năng và cùng bố cục với Android** (TabView ba tab: Quét, Lịch sử, Tạo mã; chuỗi vi/en bằng `Localizable.strings` hoặc String Catalog):
     - Quét: `AVCaptureSession` + `AVCaptureMetadataOutput` (mọi loại mã QR/barcode phổ biến) hiển thị trong `UIViewRepresentable`, đèn pin (`AVCaptureDevice.torchMode`), chọn ảnh từ thư viện bằng `PhotosPicker` rồi quét ảnh bằng `Vision` (`VNDetectBarcodesRequest`); xử lý quyền camera (chưa hỏi, từ chối → nút mở Cài đặt `UIApplication.openSettingsURLString`, màn hình không được trắng); chống trùng 3 giây như Android.
     - Kết quả: gọi `classify(raw:)` của `QrScanCore`, hiển thị theo loại và các hành động tương ứng (Mở link chỉ khi `isSafeToOpen`, sao chép, chia sẻ qua `ShareLink`, gọi `tel:`, soạn mail/SMS, thêm danh bạ bằng `CNContactViewController`/`ContactsUI`, mở bản đồ, kết nối Wi-Fi bằng `NEHotspotConfiguration` kèm entitlement `com.apple.developer.networking.HotspotConfiguration` trong `iosApp/QrScan.entitlements`, VietQR hiện ngân hàng/số tài khoản/số tiền/nội dung + cảnh báo khi `crcValid` sai).
     - Lịch sử và "Của tôi": lưu cục bộ bằng `Codable` JSON trong `Application Support` (hoặc SwiftData nếu iOS 17+; chọn JSON để giữ iOS 16), cùng quy tắc chống trùng 3 giây, xoá từng mục và xoá tất cả có xác nhận.
     - Tạo mã: form Văn bản/Link, Wi-Fi, Danh bạ, VietQR cá nhân; dựng nội dung bằng `buildWifiPayload`/`buildVCard`/`buildVietQr`/`buildUrlOrText` của `QrScanCore`; vẽ mã bằng `CIFilter.qrCodeGenerator()` (correctionLevel "M"), phóng to không làm mờ (`interpolation(.none)`); lưu vào Ảnh (`UIImageWriteToSavedPhotosAlbum`, khai `NSPhotoLibraryAddUsageDescription`) và chia sẻ.
  4. **Cấu trúc thư mục** (mỗi file một trách nhiệm, không file nào quá ~250 dòng): `iosApp/QrScan/App/QrScanApp.swift`, `Scan/ScanView.swift`, `Scan/CameraPreview.swift`, `Scan/BarcodeScanner.swift`, `Result/ResultView.swift`, `Result/PayloadActions.swift`, `History/HistoryView.swift`, `History/ScanStore.swift`, `Create/CreateView.swift`, `Create/QrImage.swift`, `Resources/Localizable.strings` (vi, en), `Resources/Assets.xcassets`, và test `iosApp/QrScanTests/` (XCTest) cho `ScanStore` (chống trùng, xoá) và logic chọn hành động.
  5. **Không để lệch với Android:** cùng chuỗi hiển thị (dịch cùng nghĩa), cùng quy tắc an toàn (link không an toàn không có nút Mở), cùng chống trùng 3 giây.
  6. Thêm job `ios` (macOS runner) vào `.github/workflows/ci.yml`: cài XcodeGen, `xcodegen generate`, `xcodebuild build` và `xcodebuild test` cho simulator iPhone; đặt `continue-on-error: false`. Thêm mục "iOS" vào `README.md` nói rõ cách build trên Mac. **Không** nói là đã kiểm tra chạy được.
  7. Vì không biên dịch được: tự rà soát từng file Swift như người review (import đủ, kiểu `Optional` đúng, `@MainActor`, API đúng phiên bản iOS 16, không dùng API chỉ có từ iOS 17 mà không bọc `#available`), và liệt kê trong báo cáo mọi chỗ không chắc chắn.
- **Task 11 (Hoàn thiện):** ngoài các bước trong plan, dọn các mục nhỏ đã ghi ở sổ `progress.md` (mục Task 1: `.gitignore`/`.gitattributes` còn dòng `.apm/.agents/.codex` không dùng — **giữ** các dòng iOS/Xcode vì Task 12 cần, nhãn `site` trong `.github/release.yml`, chú thích cũ trong `config/detekt/detekt.yml`, hai task Gradle có `description = ""`, bật R8 cho release và thêm quy tắc proguard cần thiết, kiểm `app_name`), thay icon launcher tạm bằng icon QR đơn giản (vector), viết `docs/PRIVACY.md`, `README.md` (vi) cho đúng thực tế.

## 4. Quy tắc cứng (vi phạm là việc phải làm lại)

1. **Không quyền INTERNET** trong manifest gộp. Thư viện nào kéo vào thì loại bằng `tools:node="remove"`.
2. **Không ghi cứng phiên bản** trong `*.gradle.kts` (chỉ ở `gradle/libs.versions.toml`).
3. **Cảnh báo của compiler là lỗi** (`allWarningsAsErrors`); không dùng API deprecated, không tham số/biến thừa.
4. **detekt phải xanh, không baseline.** Quy tắc đã gặp: hằng cấp file viết SCREAMING_SNAKE_CASE; tối đa 11 hàm mỗi file; tối đa 3 điều kiện trong một biểu thức; chuỗi có escape dùng raw string; không số "ma thuật" (đặt tên hằng); tên file khớp class duy nhất cấp file; Compose: composable công khai có tham số `modifier: Modifier = Modifier` ở vị trí đầu tiên trong nhóm tham số tuỳ chọn; ktlint: thụt 4 dấu cách, dấu phẩy cuối, không `import *`, xuống dòng khi biểu thức dài. Cấm `@Suppress` trừ khi không có cách khác; có thì phải kèm comment lý do ngay trên dòng đó.
5. **Mỗi hành vi có test** (test viết trước hoặc cùng commit). Không viết test không có assert. Output test phải sạch (không cảnh báo).
6. **Không sửa** `config/detekt/detekt.yml` để qua luật, không tạo `baseline.xml`, không dùng `--no-verify`, không tắt hook `.githooks`, không xoá hay làm yếu test có sẵn.
7. **YAGNI:** không thêm tính năng ngoài plan/spec/Task 12 (không tra giá barcode, không quét hàng loạt, không đồng bộ đám mây, không analytics, không quảng cáo, không kiểm tra cập nhật).
8. Không đụng `D:\Project\Keyboard` (chỉ đọc nếu cần). Không commit `local.properties`, keystore, `.env`, thư mục `build/`, `.superpowers/`.
9. Thư viện lạ/API chưa chắc: **tra tài liệu đúng phiên bản** (context7 nếu có; nếu không thì tài liệu chính thức) trước khi viết, không đoán API.
10. Mọi chuỗi UI có bản `vi` (mặc định) và `en`.

## 5. Cách chạy và kiểm (Windows, PowerShell)

- Cổng kiểm duy nhất: `powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\verify.ps1` (thêm `-Quick` khi chỉ sửa `core`). Nó chạy: kiểm tĩnh (phiên bản cứng, baseline, mã tạm, INTERNET), `detekt`, `:core:testAndroidHostTest`, `:androidApp:testDebugUnitTest`, `:androidApp:assembleDebug`, rồi kiểm manifest gộp. Phải in `VERIFY OK` mới được commit.
- Gradle cần kết nối loopback; nếu môi trường của bạn chặn (lỗi "Unable to establish loopback connection"), **dừng và báo**, đừng tìm cách lách.
- Chạy thử trên máy ảo: AVD `Keyboard_Pixel` (xem `.claude/rules/00-project-qrscan.md` mục máy ảo; nếu thiếu thì tạo theo mô tả; `adb` ở `%LOCALAPPDATA%\Android\Sdk\platform-tools`). Cài bản debug (`adb install -r androidApp\build\outputs\apk\debug\androidApp-debug.apk`), chụp màn hình để xác nhận: tab Quét hiện camera/trạng thái quyền, chọn ảnh QR từ thư viện ra đúng kết quả (đẩy ảnh vào máy ảo bằng `adb push` rồi quét qua Photo Picker), lịch sử, tạo mã Wi-Fi rồi quét lại ảnh đó ra đúng Wi-Fi, xoay màn hình không crash, từ chối quyền camera không trắng màn hình. Camera thật không có trên máy ảo: ghi rõ trong báo cáo phần nào chưa kiểm.

## 6. Commit

- Làm trên `dev`; mỗi task một commit (task 3, 4, 5 nếu còn dở cũng mỗi task một commit), tiếng Việt, Conventional Commits (`feat:`, `fix:`, `chore:`, `docs:`, `test:`), thân ngắn nêu *vì sao*, kết thúc bằng dòng: `Co-Authored-By: <tên model của bạn> <noreply@anthropic.com>` nếu bạn là Claude, hoặc bỏ dòng này nếu không.
- Hook `.githooks` tự chạy detekt khi commit có `.kt` và kiểm định dạng thông điệp. Nếu hook từ chối thì sửa nguyên nhân, không bỏ qua hook.
- Không `git push`, không merge vào `main`, không tạo tag (việc đó của Chiến).

## 7. Khi nào được dừng

Chỉ dừng khi: (a) môi trường chặn Gradle/adb; (b) yêu cầu trong plan tự mâu thuẫn mà spec không phân xử được; (c) cần quyết định thiết kế ngoài spec. Khi đó ghi rõ vấn đề, bạn đã thử gì, phương án đề xuất. Mọi trường hợp khác tự quyết, ghi quyết định vào `.superpowers/sdd/2026-12-11-qrscan-v1/progress.md` dạng `Ruling: <quyết định> — <lý do> — <hậu quả nếu sai>`.

## 8. Báo cáo cuối (bắt buộc)

Ghi vào `docs/superpowers/reports/2026-12-11-qrscan-v1-report.md` và trả lời ngắn:
- Danh sách commit (hash + tiêu đề) cho từng task 6 → 12 (và hai việc nhỏ của core ở mục 2).
- Dán nguyên văn **đoạn cuối output** của `verify.ps1` (có dòng `VERIFY OK`) và số test đạt.
- Phần đã chạy thử trên máy ảo (kèm ảnh chụp ở `docs/superpowers/reports/screens/`) và phần **chưa** kiểm được.
- Mọi `Ruling`, mọi `@Suppress` đã thêm (kèm lý do), mọi lệch so với plan.
- Việc còn tồn đọng.

Không nói "xong" nếu còn task chưa commit, `verify.ps1` chưa xanh, hoặc còn mã tạm.

=== KẾT THÚC PROMPT ===

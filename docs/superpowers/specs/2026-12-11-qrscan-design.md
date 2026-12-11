# QrScan — thiết kế v1

## Mục đích
App Android tối giản để quét và tạo mã QR/Barcode, thay các app nhiều quảng cáo pop-up. Mở lên là bật camera quét ngay. Offline hoàn toàn.
App scan tài liệu sang PDF là project riêng (làm sau), không gộp vào đây.

## Mục tiêu
- Mở app là quét, không màn hình chờ, không quảng cáo.
- Tự nhận diện: link, Wi-Fi, VietQR (EMV-QR, kiểm CRC), SĐT, email, SMS, danh bạ (vCard), vị trí, văn bản.
- Tab Lịch sử (lưu trong máy), tab Tạo mã (văn bản, link, Wi-Fi, danh bạ, VietQR cá nhân), danh sách "Của tôi" lưu offline, xuất PNG / chia sẻ.
- Không có quyền INTERNET trong manifest.

## Ngoài phạm vi v1
Tra giá barcode sản phẩm, quét hàng loạt, đồng bộ đám mây, quảng cáo, kiểm tra cập nhật.

## Các cách đã cân nhắc
- Quét: (A) ML Kit bundled + CameraX — chọn, vì quét mã mờ/nghiêng tốt, offline; (B) chỉ ZXing — nhẹ hơn nhưng quét kém. Sinh mã dùng `zxing-core` (ML Kit không sinh mã).
- Module: (A) `androidApp` + `core` — chọn; (B) giữ `shared` — thừa với app chỉ Android.

## Quyết định
- Thư mục `D:\Project\QrScan`, package `com.damminhchien.qrscan`, repo git mới, nhánh `dev`.
- Chép từ Keyboard: Gradle + version catalog, detekt/ktlint/compose-rules, CI, hook commit, release workflow, Koin, Voyager tab-navigator, template GitHub. Bỏ: IME, clipboard, sticker, emoji, iosApp, keystore, `.env`, lịch sử git, whatsnew/update.
- `core` (Kotlin thuần, test trên máy): phân loại payload, parse Wi-Fi, giải mã VietQR + CRC16, vCard/geo/SMS.
- `androidApp`: CameraX + ML Kit, Compose UI 3 tab (Quét, Lịch sử, Tạo mã), Room cho lịch sử và mã đã lưu. UI tiếng Việt + tiếng Anh.
- Chọn ảnh từ thư viện để quét; đèn pin.

## Kiểm tra
Test đơn vị cho `core`; `detekt`; build debug; cài lên máy ảo `Keyboard_Pixel`, thử quét qua ảnh trong thư viện. Nêu rõ phần chưa kiểm (camera thật).

## Để người làm quyết
Màu/giao diện chi tiết, bảng tên ngân hàng theo BIN (nhúng sẵn danh sách tĩnh), chi tiết schema Room.

## Nguyên tắc thư viện (Chiến yêu cầu: dùng mọi thư viện hỗ trợ)
Việc nào đã có thư viện được bảo trì tốt thì dùng thư viện, không tự viết: quét (ML Kit), sinh mã (ZXing), camera (CameraX), lưu trữ (Room), DI (Koin), điều hướng (Voyager), phân tích vCard/URI/Wi-Fi nếu có thư viện phù hợp, kiểm EMV-QR/VietQR nếu có thư viện đủ nhỏ và chạy offline. Mỗi thư viện kiểm doc đúng phiên bản bằng context7 trước khi dùng, khai ở `gradle/libs.versions.toml`. Ràng buộc: không kéo thư viện cần INTERNET, và không thêm thư viện chỉ để thay vài dòng code.

## Cập nhật phạm vi (2026-12-11, Chiến yêu cầu)
Thêm giao diện iOS (SwiftUI) dùng lại logic `core` qua framework Kotlin; viết trên Windows nên chưa biên dịch được, build và test trên Mac/CI macOS. Chi tiết ở `docs/HANDOFF-PROMPT.md` (Task 12).

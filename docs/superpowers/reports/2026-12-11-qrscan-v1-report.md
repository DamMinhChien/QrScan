# Báo cáo QrScan v1 (Android + iOS)

## Commit

| Việc | Commit |
|---|---|
| Core: bỏ escape vCard; test geo/scheme/URL | `f6c052a`, `e7bc523` |
| Task 6: Room (lịch sử, mã đã lưu, chống trùng 3 giây) | `130627f` |
| Task 7: màn quét camera và ảnh | `26b8b46` |
| Task 8 + sửa màn quét: màn Kết quả, hành động theo loại | `c4b1383` |
| Task 9, 10: Lịch sử; Tạo mã, Của tôi, lưu ảnh, chia sẻ | `30e8935` |
| Task 11: icon, R8, PRIVACY, README, dọn cấu hình | `80e2598` |
| Task 12: giao diện iOS (chưa biên dịch) | `2cd3b2a` |

Sau các commit này còn một commit sửa lỗi phát hiện khi chạy máy ảo (máy không có camera, chuỗi mất dấu ngoặc, giữ form khi đổi mục).

## Đã kiểm

- `scripts\verify.ps1` in `VERIFY OK` ở mỗi mốc: detekt (không baseline), test `core` và `androidApp`, `assembleDebug`, manifest gộp không có `INTERNET`.
- `assembleRelease` với R8 bật: build thành công (bản chưa ký). **Chưa chạy bản release** trên máy.
- Máy ảo `Keyboard_Pixel` (Android 16): mở app, xin quyền camera, đi qua ba tab, tạo mã văn bản, lưu vào "Của tôi", mục "Của tôi" liệt kê đúng, xoá được. Phát hiện và sửa: app crash khi máy không có camera.

## Chưa kiểm

- **Quét bằng camera thật**: máy ảo không có camera dùng được, nên đường quét → lưu lịch sử → mở Kết quả chưa chạy thật. Các phần của nó có test riêng (chống trùng, phân loại, hành động) nhưng chưa có test ghép cả luồng.
- Màn Kết quả, tab Lịch sử có dữ liệu, chọn ảnh từ thư viện, lưu ảnh vào thư viện, chia sẻ ảnh, kết nối Wi-Fi (hộp thoại hệ thống Android 11+): chưa mở trên máy.
- **Toàn bộ iOS chưa được biên dịch hay chạy** (xem `ios-report.md`, 22 điểm chưa chắc chắn).

## Quyết định (Ruling)

- Quét trùng trong 3 giây không mở lại Kết quả nhưng camera vẫn quét tiếp (trước đó camera đứng hẳn).
- Android 9 (API 28) không có nút "Lưu ảnh vào thư viện" (cần quyền ghi bộ nhớ mà app cố ý không xin); vẫn có Chia sẻ.
- Wi-Fi: Android 11+ dùng `ACTION_WIFI_ADD_NETWORKS`; máy cũ hoặc mạng WEP chép mật khẩu rồi mở Cài đặt Wi-Fi.
- Chuỗi có scheme lạ không có `//` (ví dụ `a:b`, `javascript:...`) là Văn bản, không phải liên kết.
- Core thêm `vietQrBankList()` công khai để chọn ngân hàng.

## `@Suppress`

Không thêm mới. Còn `@file:Suppress` cũ ở `core/.../payload/Wifi.kt` (tên file không khớp một lớp duy nhất).

## Lệch so với plan, tồn đọng

- iOS đang nhập mã BIN ngân hàng thủ công; nên đổi sang danh sách từ `vietQrBankList()` khi có Mac để kiểm.
- Tasks 3, 4, 5 chưa có review độc lập từng task (chỉ có `verify.ps1` và báo cáo của agent); hằng số CRC trong test VietQR do chính cài đặt sinh ra, nên nên đối chiếu với một mã VietQR ngân hàng thật.
- Bảng BIN ngân hàng có vài mục thêm từ trí nhớ, cần đối chiếu danh sách NAPAS.

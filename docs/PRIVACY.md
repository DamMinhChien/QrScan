# Chính sách quyền riêng tư của QrScan

QrScan chạy hoàn toàn trên máy của bạn. Ứng dụng **không có quyền Internet** (khai trong manifest và được kiểm khi build), nên không thể gửi dữ liệu đi đâu cả.

## Dữ liệu ứng dụng dùng

| Dữ liệu | Dùng để làm gì | Nơi lưu |
|---|---|---|
| Hình ảnh từ camera | Nhận diện mã QR/mã vạch ngay trên máy (ML Kit bản tích hợp sẵn, không tải gì về). Hình không được lưu. | Không lưu |
| Ảnh bạn chọn từ thư viện | Quét mã trong ảnh đó. Ứng dụng chỉ đọc đúng ảnh bạn chọn (trình chọn ảnh của hệ thống), không xin quyền truy cập thư viện. | Không lưu |
| Nội dung các mã đã quét | Hiển thị ở tab Lịch sử. | Cơ sở dữ liệu trên máy; xoá từng mục hoặc xoá tất cả ngay trong ứng dụng |
| Mã bạn tạo và chọn "Lưu vào Của tôi" | Mở lại mã khi cần. | Cơ sở dữ liệu trên máy; xoá được trong mục "Của tôi" |
| Ảnh mã QR bạn chọn "Lưu ảnh" | Lưu vào thư viện ảnh (thư mục Pictures/QrScan). | Thư viện ảnh của máy |

## Quyền hệ thống

- **Máy ảnh (CAMERA):** chỉ để quét mã. Nếu từ chối, bạn vẫn dùng được việc chọn ảnh, xem lịch sử và tạo mã.
- Không có quyền Internet, vị trí, danh bạ, micro hay bộ nhớ.

## Những điều ứng dụng không làm

Không quảng cáo, không phân tích (analytics), không theo dõi, không tài khoản, không đồng bộ đám mây, không tự kiểm tra cập nhật, không tự mở liên kết. Liên kết trong mã chỉ mở khi bạn bấm nút "Mở liên kết", và liên kết có scheme không an toàn (ví dụ `javascript:`, `intent:`) không có nút mở.

## Chia sẻ và sao chép

Khi bạn chọn Chia sẻ hoặc Sao chép, nội dung đi đến ứng dụng/khay nhớ tạm do bạn chọn; đó là quyết định của bạn, QrScan không gửi gì khác.

## Xoá dữ liệu

Gỡ ứng dụng hoặc chọn "Xoá dữ liệu" trong Cài đặt hệ thống sẽ xoá toàn bộ lịch sử và mã đã lưu. Ảnh đã lưu vào thư viện nằm ngoài ứng dụng nên cần xoá riêng.

# Chính sách quyền riêng tư của QrScan

**Tiếng Việt** | [English](#privacy-policy-english)

Việc quét và tạo mã chạy hoàn toàn trên máy của bạn, không cần mạng. QrScan không gửi mã, lịch sử hay thông tin về bạn đi đâu.

## Khi nào ứng dụng dùng mạng

- **Kiểm tra bản mới (chỉ Android):** ứng dụng hỏi GitHub (`api.github.com`) số phiên bản phát hành mới nhất, khi bạn mở ứng dụng (nhiều nhất mỗi ngày một lần) và khi bạn bấm "Kiểm tra cập nhật" trong tab Cài đặt. Yêu cầu này không kèm mã, lịch sử hay thông tin về bạn. Như với mọi kết nối mạng, GitHub thấy địa chỉ IP của bạn.
- **ML Kit (chỉ Android):** thư viện đọc mã này của Google có sẵn phần gửi số liệu kỹ thuật cho Google; QrScan đã gỡ phần gửi đó khỏi bản Android.
- **iOS:** cũng chỉ gọi mạng để hỏi GitHub xem có bản mới, không gửi mã hay thông tin về bạn.

## Dữ liệu ứng dụng dùng

| Dữ liệu | Dùng để làm gì | Nơi lưu |
|---|---|---|
| Hình ảnh từ camera | Nhận diện mã QR/mã vạch ngay trên máy (Android: ML Kit bản tích hợp sẵn, không tải gì về; iOS: thư viện của hệ thống). Hình không được lưu. | Không lưu |
| Ảnh bạn chọn từ thư viện | Quét mã trong ảnh đó. Ứng dụng chỉ đọc đúng ảnh bạn chọn (trình chọn ảnh của hệ thống), không xin quyền xem thư viện. | Không lưu |
| Nội dung các mã đã quét | Hiển thị ở tab Lịch sử. | Vùng riêng của ứng dụng trên máy; xoá từng mục hoặc xoá tất cả ngay trong ứng dụng |
| Mã bạn tạo và chọn "Lưu vào Của tôi" | Mở lại mã khi cần. | Vùng riêng của ứng dụng trên máy; xoá được trong mục "Của tôi" |
| Ảnh mã QR bạn chọn "Lưu ảnh" | Lưu vào thư viện ảnh (Android 10 trở lên: thư mục Pictures/QrScan; iOS: ứng dụng Ảnh). | Thư viện ảnh của máy |
| Ảnh mã QR bạn chọn "Chia sẻ" (Android) | Tạo tệp ảnh tạm để đưa cho ứng dụng bạn chọn. | Bộ nhớ đệm của ứng dụng; lần chia sẻ sau ghi đè |

**Lưu ý:** lịch sử giữ nguyên nội dung của mã, kể cả mật khẩu trong mã Wi-Fi hay số tài khoản trong mã VietQR, và ứng dụng không mã hoá riêng dữ liệu này. Hãy xoá mục bạn không muốn giữ.

**Sao lưu:** bản Android tắt sao lưu của hệ thống (`allowBackup="false"`). Bản iOS chưa loại dữ liệu này khỏi sao lưu, nên nó có thể nằm trong bản sao lưu iCloud hoặc máy tính nếu bạn bật sao lưu iPhone.

## Quyền hệ thống

- **Máy ảnh:** chỉ để quét mã. Nếu từ chối, bạn vẫn xem được lịch sử và tạo mã.
- **Thêm ảnh vào thư viện (chỉ iOS):** chỉ khi bạn lưu ảnh mã QR. Quyền này không cho ứng dụng xem ảnh của bạn.
- **Mạng (chỉ Android):** để kiểm tra bản mới như mô tả ở trên. Android tự cấp quyền này, không hỏi bạn.
- Không xin quyền vị trí, danh bạ, micro hay bộ nhớ. Khi thêm liên hệ, màn hình danh bạ của hệ thống mở ra và bạn là người bấm lưu.

## Những điều ứng dụng không làm

Không quảng cáo, không thống kê hành vi, không theo dõi, không tài khoản, không đồng bộ đám mây, không tự tải hay cài bản mới, không tự mở liên kết. Liên kết trong mã chỉ mở khi bạn bấm nút "Mở liên kết", và chỉ liên kết `http`, `https` mới có nút này (ví dụ `javascript:`, `intent:` thì không).

## Chia sẻ và sao chép

Khi bạn chọn Chia sẻ, Sao chép, Mở liên kết hoặc một hành động tương tự, nội dung đi đến ứng dụng hay khay nhớ tạm của hệ thống theo lựa chọn của bạn. Ứng dụng nhận nội dung xử lý theo chính sách của họ.

## Xoá dữ liệu

Gỡ ứng dụng, hoặc trên Android chọn "Xoá dữ liệu" trong Cài đặt hệ thống, sẽ xoá toàn bộ lịch sử và mã đã lưu. Ảnh đã lưu vào thư viện nằm ngoài ứng dụng nên cần xoá riêng.

## Liên hệ

Câu hỏi về chính sách này: mở một [issue trên GitHub](https://github.com/DamMinhChien/QrScan/issues). Lỗ hổng bảo mật: xem [SECURITY.md](../SECURITY.md).

---

# Privacy policy (English)

Scanning and creating codes happen entirely on your device, without a network. QrScan does not send your codes, your history or information about you anywhere.

## When the app uses the network

- **Checking for a new version (Android only):** the app asks GitHub (`api.github.com`) for the latest release version when you open it (at most once a day) and when you tap the check button in the Settings tab. The request carries no codes, history or information about you. As with any connection, GitHub sees your IP address.
- **ML Kit (Android only):** this code reader from Google ships with a component that sends technical usage data to Google; QrScan removes that component from the Android app.
- **iOS:** also only asks GitHub for the latest release, and sends no codes or information about you.

## Data the app uses

| Data | What it is for | Where it is kept |
|---|---|---|
| Camera images | Recognizing codes on the device (Android: the bundled ML Kit, nothing is downloaded; iOS: system frameworks). | Not stored |
| A picture you pick | Scanning the code in that picture. The app only reads the picture you choose through the system picker. | Not stored |
| Content of scanned codes | Shown in the History tab. | The app's private storage; delete one entry or all of them in the app |
| Codes you save to "Mine" | Reopening them later. | The app's private storage; can be deleted under "Mine" |
| QR images you save | Added to your photo library (Android 10 or later: Pictures/QrScan; iOS: Photos). | Your photo library |
| QR images you share (Android) | A temporary image file for the app you choose. | The app's cache; overwritten by the next share |

**Note:** history keeps the full content of a code, including the password in a Wi-Fi code or the account number in a VietQR code, and the app does not encrypt it separately. Delete entries you do not want to keep.

**Backups:** the Android app turns off system backup (`allowBackup="false"`). The iOS app does not yet exclude this data, so it may be part of your iCloud or computer backup if you back up your iPhone.

## System permissions

- **Camera:** only to scan codes. If you refuse, you can still see your history and create codes.
- **Add to photo library (iOS only):** only when you save a QR image. It does not let the app see your photos.
- **Network (Android only):** for the update check described above. Android grants it without asking you.
- The app does not ask for location, contacts, microphone or storage. Adding a contact opens the system contact screen, and you are the one who saves.

## What the app does not do

No ads, no usage analytics, no tracking, no account, no cloud sync, no automatic download or installation of updates, and links are never opened automatically. A link opens only when you tap the open button, and only `http` and `https` links have one.

## Sharing and copying

When you share, copy, open a link or use a similar action, the content goes to the app or system clipboard you chose. The receiving app handles it under its own policy.

## Deleting your data

Uninstalling the app, or on Android choosing "Clear data" in system settings, removes all history and saved codes. Images saved to your photo library are outside the app and must be deleted separately.

## Contact

Questions about this policy: open a [GitHub issue](https://github.com/DamMinhChien/QrScan/issues). Security problems: see [SECURITY.md](../SECURITY.md).

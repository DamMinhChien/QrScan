---
name: phat-hanh-qrscan
description: Dùng khi Chiến nói "đánh tag", "phát hành", "release", "ra bản mới", "deploy bản vX.Y.Z" hoặc muốn đưa một phiên bản QrScan lên GitHub Release. Chạy quy trình nâng phiên bản, kiểm tra, merge dev vào main và đẩy tag bằng scripts/release.sh.
---

# Phát hành QrScan

Tag `vX.Y.Z` kích hoạt `release.yml`: ký APK và tạo GitHub Release công khai. Chỉ làm khi Chiến yêu cầu phát hành. Mọi bước cơ học nằm trong `scripts/release.sh`; phần của Claude là chọn số phiên bản, kiểm điều kiện và báo kết quả.

## 1. Chốt số phiên bản

Lấy bản hiện tại: `android-versionName` trong `gradle/libs.versions.toml`, và tag gần nhất: `git tag --sort=-creatordate | head -1`. Chiến đã nói số thì dùng số đó. Chưa nói thì đề xuất tăng số cuối (patch) và hỏi lại, không tự quyết số minor hay major.

Đừng tự sửa `libs.versions.toml`; script tự nâng `versionName` và `versionCode`.

## 2. Xem lại thay đổi

1. Liệt kê thay đổi từ tag trước: `git log <tag-trước>..HEAD --oneline` (chưa có tag nào thì `git log --oneline`).
2. Viết ghi chú "Có gì mới" của bản mới thành chuỗi `whats_new_X_Y_Z_1`, `_2`... trong `androidApp/src/main/res/values/whats_new.xml` và `values-en/whats_new.xml`, mỗi chuỗi một dòng, rồi commit; thiếu thì script dừng. `release.yml` lấy các chuỗi này làm ghi chú GitHub Release và đăng trang giới thiệu theo tag.
3. Tóm tắt cho Chiến những thay đổi **người dùng app thấy được**. Không có gì đáng phát hành thì hỏi lại, đừng bịa.

## 3. Lần phát hành đầu tiên

- Repo ban đầu chỉ có `dev`. Script tự tạo `main` từ `dev` khi chạy lần đầu.
- Khi chưa có tag `v*` nào, script cho phát hành đúng số đang ghi trong `android-versionName` (`bash scripts/release.sh 1.0.0`), không nâng phiên bản.
- GitHub cần đủ secret `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` (Settings > Secrets and variables > Actions). Thiếu thì workflow đỏ. Việc tạo keystore và nhập secret là của Chiến; không đọc, không in giá trị. Keystore mất là không cập nhật đè được app đã cài.

## 4. Chạy script

Chạy qua Terminal của ứng dụng (`run_in_terminal`), không chạy bằng Bash của Claude: Gradle trong sandbox của Claude không kết nối được daemon, và hook pre-commit cũng gọi Gradle.

Dùng bash của Git for Windows (trên máy này: `D:\Apps\Git\bin\bash.exe`), cwd là gốc repo:

```powershell
& "D:\Apps\Git\bin\bash.exe" scripts/release.sh 1.0.1 --dry-run
& "D:\Apps\Git\bin\bash.exe" scripts/release.sh 1.0.1 --co-author "Claude Sonnet 5.5"
```

Chạy `--dry-run` trước: chỉ kiểm điều kiện, không sửa gì. Qua rồi mới chạy thật (bỏ `--dry-run`). `--co-author` lấy đúng tên model theo dòng Co-Authored-By trong chỉ dẫn đính kèm của phiên.

Script dừng thì đọc dòng `LỖI:` và sửa đúng nguyên nhân: sai nhánh, `dev` lệch `origin/dev`, `main` có commit mà `dev` chưa có, còn thay đổi chưa commit (hỏi Chiến, đừng tự commit hộ), tag đã tồn tại, hoặc detekt / test / build đỏ (sửa lỗi thật rồi chạy lại, không bỏ qua hook, không `--no-verify`).

## 5. Báo kết quả

Báo số phiên bản, commit, và rằng workflow Release đang chạy (`https://github.com/DamMinhChien/qrscan/actions/workflows/release.yml`). Chưa xem workflow xong thì nói rõ là chưa xem. Nếu Chiến gửi log đỏ: lỗi HTTP 429 từ Maven Central là tạm thời, `release.yml` đã tự thử lại 3 lần; chạy lại job lỗi trên GitHub.

Tag đã đẩy thì không xóa hay dời. Cần sửa gì thì phát hành số phiên bản kế tiếp. Bản phát hành chỉ có APK Android; bản iOS chưa phát hành qua quy trình này.

---
description: Quy tắc viết Kotlin + Compose cho QrScan, khớp với detekt (config/detekt/detekt.yml)
applyTo: "**/*.kt"
---

# Viết Kotlin / Compose

Luật máy kiểm là `./gradlew detekt` (detekt + ktlint + compose-rules). Code phải xanh; dự án không dùng baseline, đừng tạo `config/detekt/baseline.xml` để lách (`scripts/verify.ps1` chặn).

## Cấm / tránh
1. **Hard code số.** Số dùng lại hoặc có nghĩa thì đặt `const val` / `private val` có tên. Không rải `4242`, `300` (ms), `0.35f` trong thân hàm. `MagicNumber` bắt.
2. **Hard code kích thước.** Không viết `16.dp`, `14.sp` trong composable; lấy từ `Dimens` (`ui/Dimens.kt`: `ScreenPadding`, `GapSmall`…`GapXLarge`, `CardRadius`, `MinTouch`, `TitleSize`...). Cần số mới dùng nhiều nơi thì thêm vào `Dimens.kt`; chỉ riêng một màn thì đặt `private val` có tên trong file đó (`MagicNumber` bắt số trần, cả `.dp`/`.sp`).
3. **Hard code màu và độ trong suốt.** Không viết `Color(0xFF...)`, `Color.White/Black`, `alpha = 0.6f` trong composable. Màu cố định lấy từ `Palette`, độ trong suốt từ `Alpha` (`Alpha.SCRIM`...), cả hai ở `ui/Palette.kt`; màu giao diện theo `MaterialTheme.colorScheme` (khai ở `ui/Theme.kt`). Cần màu hoặc độ trong suốt mới thì thêm vào `Palette.kt`.
4. **Hard code tên app.** Tên hiển thị lấy từ `strings.xml` (`app_name`). Khóa lưu trữ, tên file dữ liệu và tên database giữ nguyên khi đổi tên app.
5. **Hard code chuỗi hiển thị.** Chuỗi người dùng thấy đặt trong `androidApp/src/main/res/values/strings.xml` (tiếng Việt, mặc định) và `values-en/strings.xml`, luôn đủ cả hai bản, dùng `stringResource`; không viết thẳng trong `Text("...")`. Thêm chuỗi mà bản iOS cũng có thì sửa cả `iosApp/QrScan/Resources/{vi,en}.lproj/Localizable.strings`.
6. **Nuốt exception.** Không `catch (e: Exception) {}` rỗng, không `catch` rồi bỏ `e`. Bắt đúng loại, log hoặc ném lại. `SwallowedException`, `TooGenericExceptionCaught` bắt.
7. **`!!`** chỉ khi có comment nói vì sao an toàn; ưu tiên `?.`, `?:`, `requireNotNull` có thông báo.
8. **Hàm dài, lồng sâu, nhiều return.** Tách hàm khi vượt `LongMethod`, `CyclomaticComplexMethod`; guard clause không tính vào `ReturnCount`.

## Compose
1. `@Composable` trả UI có tham số `modifier: Modifier = Modifier` đứng đầu nhóm tham số mặc định (`ModifierMissing`).
2. Không truyền `State<T>` / `MutableState<T>` làm tham số; truyền giá trị và lambda (`StateParam`).
3. Một composable chỉ phát ra một nút UI gốc (`MultipleEmitters`).
4. Dùng `mutableIntStateOf` / `mutableFloatStateOf` thay `mutableStateOf<Int|Float>` (`MutableStateAutoboxing`).
5. Tên `@Composable` PascalCase; hàm thường camelCase.

## Định dạng
1. **Dòng tối đa 140 ký tự** (`max_line_length` trong `.editorconfig`, khớp `MaxLineLength` của detekt). Vừa 140 thì để một dòng, vượt mới tách.
2. Thân hàm hoặc nhánh đúng một câu thì viết gọn, không thêm khối thừa. Có hàm sẵn thì dùng, không viết lại dài dòng (cùng tinh thần `02-code-gon-de-doc` của LandManagement).

## Khi sửa luật
- Muốn nới luật: sửa `config/detekt/detekt.yml` kèm một dòng lý do, không rải `@Suppress` rộng.
- Báo cáo task có sửa `.kt` phải kèm kết quả `./gradlew detekt`.

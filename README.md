# QrScan

Ứng dụng Android quét và tạo mã QR/mã vạch, chạy hoàn toàn offline (không xin quyền Internet, chỉ cần quyền Camera).

## Phát triển

```
./gradlew :androidApp:assembleDebug
./gradlew detekt :core:testAndroidHostTest :androidApp:testDebugUnitTest
```

Cần JDK 21 và Android SDK (khai `sdk.dir` trong `local.properties`, không commit). Xem `CLAUDE.md` về quy ước nhánh và commit.

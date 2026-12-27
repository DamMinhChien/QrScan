<div align="center">

[Tiếng Việt](README.md) | **English**

# QrScan

**Scan and create QR codes and barcodes on Android & iOS. Scanning and creating work offline, no ads.**

[![Download Android APK](https://img.shields.io/badge/%E2%AC%87%20DOWNLOAD%20APK%20(ANDROID)-2457F5?style=for-the-badge&logo=android&logoColor=white)](https://github.com/DamMinhChien/QrScan/releases/latest)
[![iOS build](https://img.shields.io/badge/iOS%20BUILD%20(SIMULATOR)-000000?style=for-the-badge&logo=apple&logoColor=white)](https://github.com/DamMinhChien/QrScan/actions/workflows/ios-ci.yml)

The `.apk` and its SHA-256 are in the [latest release](https://github.com/DamMinhChien/QrScan/releases/latest). You can also [build it yourself](#build-from-source).

[![Android CI](https://github.com/DamMinhChien/QrScan/actions/workflows/ci.yml/badge.svg)](https://github.com/DamMinhChien/QrScan/actions/workflows/ci.yml)
[![iOS CI](https://github.com/DamMinhChien/QrScan/actions/workflows/ios-ci.yml/badge.svg)](https://github.com/DamMinhChien/QrScan/actions/workflows/ios-ci.yml)
[![Release](https://img.shields.io/github/v/release/DamMinhChien/QrScan?sort=semver&color=2457F5)](https://github.com/DamMinhChien/QrScan/releases)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
![Android 9+](https://img.shields.io/badge/Android-9%2B-3DDC84?logo=android&logoColor=white)
![iOS 16+](https://img.shields.io/badge/iOS-16%2B-000000?logo=apple&logoColor=white)
![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin-Multiplatform-7F52FF?logo=kotlin&logoColor=white)

[Features](#features) ·
[Install](#install) ·
[Privacy](#privacy) ·
[Build](#build-from-source) ·
[Contribute](#contributing) ·
[Report a bug](https://github.com/DamMinhChien/QrScan/issues/new/choose)

</div>

QrScan is an open-source app written in Kotlin Multiplatform, Jetpack Compose and SwiftUI. Open it and it is ready to scan.
It recognizes what a code contains (a link, Wi-Fi, VietQR, a contact...) and offers the action you need.
No ads and no account. The Android app uses the network only to ask GitHub whether there is a new version.

## Features

**Scan**
- Scan with the camera, with a flash button, or pick a picture from your library.
- 2D codes: QR, Data Matrix, Aztec, PDF417. Barcodes: EAN-13, EAN-8, UPC-A, UPC-E, Code 39, Code 93, Code 128, Codabar, ITF.
- Each kind of content has its own actions, always with **Copy** and **Share**:

| Content | What you can do |
|---|---|
| Link | Open the link |
| Wi-Fi | Connect, copy the password |
| VietQR (Vietnamese bank transfer) | See bank, account, amount and memo; copy the account number |
| Phone number, SMS, email | Open the dialer, a new text or a new email |
| Contact (vCard) | Add the contact |
| Location | Open the map |
| Text, barcodes | Copy, share |

**Safety**
- The app never opens a link by itself. Only `http` and `https` links get an open button; other kinds do not.
- A VietQR code with a wrong checksum (CRC) shows a warning.

**Create**
- Text or links, Wi-Fi, contacts, and personal VietQR codes (pick a bank; amount and memo are optional).
- Save a code to **Mine** and reopen it without a network, save the image to your library (Android 10 or later), or share it as a PNG.

**More**
- Scan history (grouped by day on Android); delete one entry or all of them.
- Light and dark appearance following the device, in Vietnamese and English.

## Current status

- **The first version is 1.0.0**, with an APK for Android only.
- **Android:** tried on an emulator. The emulator had no usable camera, so camera scanning needs more testing on real phones.
- **iOS:** never run on a real iPhone. CI builds it for the simulator only. Treat the iOS app as experimental.

Something wrong on your device? [Open an issue](https://github.com/DamMinhChien/QrScan/issues/new/choose), with the device name and OS version.

## Install

### Android
1. Download `qrscan-<version>.apk` from the [latest release](https://github.com/DamMinhChien/QrScan/releases/latest).
2. Open the file and allow installing apps from this source if Android asks.
3. Open QrScan and allow the camera. Without it you can still see your history and create codes.

Requires Android 9 (API 28) or later.

### iOS
There is no build for iPhone yet. The `qrscan-ios-ipa` file under **Artifacts** in
[iOS CI](https://github.com/DamMinhChien/QrScan/actions/workflows/ios-ci.yml) is a simulator build and **cannot be installed on an iPhone**.
To try the app on a device you need a Mac and have to build it with Xcode, see the [iOS guide](iosApp/README.md) (in Vietnamese).

Requires iOS 16.0 or later.

### Verify the download

Every release includes a `.sha256` file. You can check the file and its signature with `apksigner`
(part of the Android SDK build-tools):

```powershell
Get-FileHash qrscan-1.0.0.apk -Algorithm SHA256
apksigner verify --print-certs qrscan-1.0.0.apk
```

On Linux or macOS:

```bash
sha256sum -c qrscan-1.0.0.apk.sha256        # Linux
shasum -a 256 -c qrscan-1.0.0.apk.sha256    # macOS
```

### Updates

On Android, QrScan asks GitHub about new versions when it opens (when enabled in **Settings**), with optional background update notifications, and a check button in the **Settings** tab.
The iOS app also notifies when a new version is available, though it cannot self-install from GitHub. To hear about releases through GitHub, choose **Watch > Custom > Releases**.

## Privacy

Full text: [docs/PRIVACY.md](docs/PRIVACY.md).

- Codes are recognized on the device. Camera images are not stored.
- Scanning and creating codes need no network. The app only asks GitHub for the latest version number, and sends nothing about you or your codes. QrScan has no analytics or ads.
- History and saved codes stay on the device and are **not separately encrypted**. A scanned Wi-Fi code includes its password, so delete that entry if you do not want to keep it.
- On Android the camera is the only permission the app asks you for. The iOS app also asks to add photos when you save a code to your library.

## Build from source

You need JDK 21 and the Android SDK (compileSdk as in `gradle/libs.versions.toml`; set `sdk.dir` in `local.properties`).

```powershell
./gradlew :androidApp:assembleDebug
```

The APK is in `androidApp/build/outputs/apk/debug/`.

| Task | Command |
|---|---|
| Unit tests | `./gradlew :core:testAndroidHostTest :androidApp:testDebugUnitTest` |
| Static analysis | `./gradlew detekt` |
| Full check on Windows, including the permissions in the manifest | `powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\verify.ps1` |
| Release build | `./gradlew :androidApp:assembleRelease` (needs a key to be signed, see below) |

### Project structure

| Folder | Role |
|---|---|
| `core/` | Pure Kotlin Multiplatform logic: content classification, Wi-Fi, VietQR, vCard. Unit tested. |
| `androidApp/` | The Android app: Jetpack Compose, CameraX, ML Kit, ZXing, Room. |
| `iosApp/` | The iOS app: SwiftUI, AVFoundation, Vision, reusing `core/`. See the [iOS guide](iosApp/README.md). |
| `site/` | Landing page (plain HTML), deployed to GitHub Pages when a version is released. |

### Signing a release

Copy `.env.example` to `.env` and fill in the keystore details (`.env` and `keystore/` are in `.gitignore`),
or set the same values as environment variables. Without `KEYSTORE_FILE` the release build is not signed.

## Releasing a new version

Branch convention: work on `dev`, `main` only receives merges from `dev`, and tags are created only from `main`.

1. On `dev`, edit `android-versionName` (and raise `android-versionCode`) in `gradle/libs.versions.toml`, write the "What's new" strings (`whats_new_X_Y_Z_N`) in `androidApp/src/main/res/values/whats_new.xml` and `values-en/whats_new.xml`, and commit.
2. Merge `dev` into `main`, tag the same version and push it:

   ```powershell
   git checkout main
   git merge dev
   git push origin main
   git tag v1.0.0
   git push origin v1.0.0
   ```
3. The [`release.yml`](.github/workflows/release.yml) workflow checks that the tag's commit is on `main` and that the tag matches `versionName`, runs detekt and tests,
   builds and signs the APK, and creates a GitHub Release with the APK, its SHA-256 and notes taken from the "What's new" strings (or generated by GitHub if there are none), then publishes the landing page from that tag.
   Tags with a suffix (`v1.1.0-beta.1`) are marked as pre-releases.

Set four secrets under **Settings, Secrets and variables, Actions** of the repository:
`KEYSTORE_BASE64` (the keystore encoded in base64), `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.

## Contributing

Issues and pull requests are welcome. Please read [CONTRIBUTING.md](CONTRIBUTING.md) and the [Code of Conduct](CODE_OF_CONDUCT.md).

1. Fork and branch from `dev`.
2. Keep `./gradlew detekt` and the tests green (the `.githooks/pre-commit` hook runs detekt when a commit changes Kotlin files).
3. Use Conventional Commits (`feat:`, `fix:`, `chore:`...). Enable the hooks with `git config core.hooksPath .githooks`.
4. Open a pull request against `dev`.

Found a security problem? Do not open a public issue; follow [SECURITY.md](SECURITY.md).

## License and credits

Released under the [MIT](LICENSE) license, copyright 2026 Đàm Minh Chiến.

Thanks to the projects behind QrScan:
[Jetpack Compose](https://developer.android.com/jetpack/compose),
[CameraX](https://developer.android.com/training/camerax),
[ML Kit](https://developers.google.com/ml-kit/vision/barcode-scanning) (reads codes; a Google library with its own terms),
[ZXing](https://github.com/zxing/zxing) (creates QR codes),
[Room](https://developer.android.com/training/data-storage/room),
[Koin](https://insert-koin.io/), [Voyager](https://github.com/adrielcafe/voyager).

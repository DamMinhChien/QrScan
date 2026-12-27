# Contributing to QrScan

Thanks for your interest. QrScan is a QR code and barcode app for Android (Kotlin, Jetpack Compose) and iOS (SwiftUI), sharing its logic through Kotlin Multiplatform.

By participating, you agree to follow the [Code of Conduct](CODE_OF_CONDUCT.md).

## Before you start

- Small bugs and typos: open a pull request directly.
- New features or larger changes: open an [issue](https://github.com/DamMinhChien/QrScan/issues/new/choose) to discuss it first, so no work is wasted.
- **Scanning and creating codes stay offline.** The `INTERNET` permission exists only to check GitHub for a new release. Changes that use the network for anything else, or add ads, analytics or accounts, will not be accepted.
- Trying the app on a real phone and reporting what you find is very welcome, especially on iPhone.

## Workflow

1. Fork the repository and create a branch from `dev`.
2. Make your change and run the checks below.
3. Open a pull request against **`dev`**. `main` only receives merges from `dev`, and release tags are only created from `main`.

## Setup

You need JDK 21 and the Android SDK (compileSdk is defined in `gradle/libs.versions.toml`).
Library versions live in `gradle/libs.versions.toml`; do not hard-code them in `build.gradle.kts`.

```powershell
git config core.hooksPath .githooks   # enables the commit-message and static-analysis hooks
./gradlew :androidApp:assembleDebug
./gradlew :core:testAndroidHostTest :androidApp:testDebugUnitTest
./gradlew detekt
```

On Windows, `scripts/verify.ps1` runs all of these and also checks the permissions in the merged manifest.

For iOS you need a Mac with Xcode and XcodeGen; see [iosApp/README.md](iosApp/README.md) (in Vietnamese).

## Commit messages

Use a [Conventional Commits](https://www.conventionalcommits.org) prefix: `feat:`, `fix:`, `docs:`, `refactor:`, `test:`, `build:`, `ci:`, `chore:`.
The description may be in English or Vietnamese (the project history is mostly Vietnamese).
The `.githooks/commit-msg` hook rejects messages without a valid prefix.

## Project structure

| Folder | Role |
|---|---|
| `core/` | Pure Kotlin logic (content classification, Wi-Fi, VietQR, vCard). Unit tested. |
| `androidApp/` | The Android app. Interface text is in `res/values` (Vietnamese) and `res/values-en`. |
| `iosApp/` | The iOS app. Interface text is in `vi.lproj` and `en.lproj`. |
| `site/` | Landing page (plain HTML), deployed to GitHub Pages when a version is released. |

## Never commit

Secrets, keystores, `.env`, `local.properties`, or QR codes with real passwords or bank accounts (in tests or screenshots).

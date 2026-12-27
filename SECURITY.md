# Security Policy

QrScan reads codes from untrusted sources and keeps a scan history that can contain Wi-Fi passwords and bank account numbers, so security reports are taken seriously.

## Reporting a vulnerability

**Please do not open a public issue.** Use GitHub's private vulnerability reporting: open the
[Security](https://github.com/DamMinhChien/QrScan/security) tab of the repository and choose **Report a vulnerability**.

Please include the app version (or commit), device and OS version, steps to reproduce, and the impact you observed.
If a specific code triggers the problem, attach one with made-up data.

## What the app does today

- The Android app has no `INTERNET` permission. `scripts/verify.ps1` checks the merged manifest for it.
- Links are never opened automatically, and only `http` and `https` links can be opened from the app.
- History and saved codes are stored in the app's private storage. QrScan does not add its own encryption. The Android app opts out of system backup.

## Supported versions

No version has been released yet. Once releases start, only the latest one ([Releases](https://github.com/DamMinhChien/QrScan/releases)) will receive security fixes.

## Verifying downloads

Every release will ship with a `.sha256` file and a signed APK. See
[Verify the download](README.en.md#verify-the-download) in the README for the steps.

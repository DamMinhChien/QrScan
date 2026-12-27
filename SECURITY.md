# Security Policy

QrScan reads codes from untrusted sources and keeps a scan history that can contain Wi-Fi passwords and bank account numbers, so security reports are taken seriously.

## Reporting a vulnerability

**Please do not open a public issue.** Use GitHub's private vulnerability reporting: open the
[Security](https://github.com/DamMinhChien/QrScan/security) tab of the repository and choose **Report a vulnerability**.

Please include the app version (or commit), device and OS version, steps to reproduce, and the impact you observed.
If a specific code triggers the problem, attach one with made-up data.

## What the app does today

- Scanning and creating codes work offline. The Android app has the `INTERNET` permission to ask GitHub for the latest release version (on start when enabled in Settings, via optional background update notifications, and from a button). It sends no codes, history or user information.
- Both apps use the network only to ask GitHub for the latest release.
- Links are never opened automatically, and only `http` and `https` links can be opened from the app.
- History and saved codes are stored in the app's private storage. QrScan does not add its own encryption. The Android app opts out of system backup.

## Supported versions

Only the latest release ([Releases](https://github.com/DamMinhChien/QrScan/releases)) receives security fixes.

## Verifying downloads

Every release ships with a `.sha256` file and a signed APK. See
[Verify the download](README.en.md#verify-the-download) in the README for the steps.

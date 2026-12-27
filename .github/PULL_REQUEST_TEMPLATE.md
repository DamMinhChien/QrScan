## What changed and why

<!-- Short description. If it fixes an issue, write "Closes #123". -->

## How it was tested

- [ ] `./gradlew :androidApp:assembleDebug`
- [ ] `./gradlew :core:testAndroidHostTest :androidApp:testDebugUnitTest`
- [ ] `./gradlew detekt`
- [ ] iOS changes: built on a Mac or by the iOS CI workflow
- [ ] Tried on an emulator or a real device (say which, or say so if not)

## Checklist

- [ ] The PR targets `dev` (only `dev` is merged into `main`)
- [ ] Commits use a Conventional Commits prefix (`feat:`, `fix:`, ...)
- [ ] No secrets, keystores or `.env` files
- [ ] No ads or analytics, and no network use beyond the update check (scanning and creating stay offline)

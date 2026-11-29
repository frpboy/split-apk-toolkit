# Building and releasing Split APK Toolkit

## Toolchain

Use JDK 17 or newer for current Android SDK command-line tools such as `sdkmanager`. Switch to JDK 8 for this repository's checked-in Gradle wrapper and Android Gradle Plugin build. The workflow deliberately performs SDK provisioning under JDK 17, then changes to JDK 8 before invoking Gradle.

The project currently uses:

- Gradle wrapper: 6.5
- Android Gradle Plugin: 4.1.2
- Compile SDK: 29
- Target SDK: 29
- Minimum SDK: 21
- Java source and target compatibility: 1.8

Install Android SDK Platform 29, Platform Tools, and Build Tools 29.0.3 using `sdkmanager` under JDK 17 or newer. Configure the SDK through `ANDROID_SDK_ROOT` (or `ANDROID_HOME`) or an untracked `local.properties`. After SDK setup, select JDK 8 for Gradle 6.5 / AGP 4.1.2. Do not upgrade the toolchain as part of a version-only release without a separate compatibility review.

## Flavors and application identity

The Android module defines `normal` and `fdroid` flavors. Both use application ID `in.frpboy.sat`; they cannot be installed side by side.

- `fdroid` does not apply the Google Services / Crashlytics plugins and is the local/CI verification flavor when Firebase configuration is unavailable.
- `normal` includes Firebase Analytics, Crashlytics, and Google Play Billing. It requires a valid `app/google-services.json` for `in.frpboy.sat`; do not fabricate or commit that file.

The Stable release channel is a distribution-track decision, not an additional Gradle flavor. The commands below use the existing F-Droid flavor and do not publish anything.

## Build and verification commands

Run from the repository root in PowerShell:

```powershell
.\gradlew.bat --version
.\gradlew.bat tasks --all
.\gradlew.bat clean
.\gradlew.bat testFdroidDebugUnitTest
.\gradlew.bat lintFdroidRelease
.\gradlew.bat assembleFdroidDebug
.\gradlew.bat assembleFdroidRelease
.\gradlew.bat bundleFdroidRelease
```

On macOS/Linux, use `./gradlew` in place of `./gradlew.bat`. The commands are recorded for reproducibility; they must be run in a configured Android environment before any artifact is described as built or verified.

Expected output directories:

- Debug APK: `app/build/outputs/apk/fdroid/debug/`
- Release APK: `app/build/outputs/apk/fdroid/release/`
- Release AAB: `app/build/outputs/bundle/fdroidRelease/`

The normal-flavor tasks additionally require `app/google-services.json`.

## Release signing

The tracked repository contains no application release keystore. The ignored `local-secrets/` directory is not visible from Git history, so inspect it on the developer workstation before creating or replacing any signing identity. Never overwrite an existing key.

The Gradle configuration uses these existing environment-variable names:

| Variable | Purpose |
| --- | --- |
| `SAT_KEYSTORE_PATH` | Path to the existing release keystore |
| `SAT_KEYSTORE_PASSWORD` | Keystore password |
| `SAT_KEY_ALIAS` | Alias of the app-signing key |
| `SAT_KEY_PASSWORD` | Key password |

Set all four variables through a protected shell/session or CI secret store. The configuration rejects partial values and verifies that the keystore file exists. It does not create, replace, or commit a keystore. Keep passwords out of source files, command logs, shell history, and Git. Do not print environment variables while diagnosing signing.

When all four variables are unset, release APK/AAB tasks can be used for unsigned local build verification. Unsigned artifacts are not ready for distribution or Google Play. Do not use the separate in-app **Sign APKs** PKCS#8 key as the application signing identity.

## Artifact validation and staging

After a successful build, inspect the actual artifacts rather than relying only on Gradle task success:

- Use `aapt dump badging` to inspect package name, version, SDK levels, and manifest metadata.
- Use `apksigner verify --print-certs` to verify APK integrity and certificate identity.
- Use `adb install` and a real app launch on a device/emulator when available.
- Inspect the AAB with a compatible bundletool before publication.
- Record file sizes and SHA-256 checksums from the actual generated files.

A suggested staging layout is:

```text
release/
├── README.md
├── checksums.txt
├── apk/
│   ├── split-apk-toolkit-1.0.0.apk
│   └── split-apk-toolkit-1.0.0-debug.apk
└── aab/
    └── split-apk-toolkit-1.0.0.aab
```

If the release APK/AAB is unsigned, include `-unsigned` in its filename and state that it is for verification only. Do not fabricate artifacts or checksums. The `release/` directory is ignored by Git.

## CI behavior

`.github/workflows/android-ci.yml` runs the F-Droid flavor's unit tests, lint, debug/release APK builds, and release AAB build on pull requests, pushes to `main`, and manual dispatch. It uploads short-lived workflow artifacts and checksums for verification. It does not load signing secrets, sign release outputs, create Git tags, publish GitHub Releases, or deploy to Google Play.

## Version codes and Play eligibility

Follow [VERSIONING.md](VERSIONING.md). The requested source baseline is `1.0.0` / code `1`, but the Play Console history is independent. Before uploading, inspect the app's Play Console release history for `in.frpboy.sat`. If version code `1` or any later code has ever been used, the next Play upload must use a code greater than the highest previously used value. Git tags and GitHub Releases cannot establish that Play history.

## Publication safeguards

Publishing requires a separate, reviewed action. Before a public release, verify legal/privacy URLs, donation destinations, billing product IDs, current store listing assets, permissions, signing certificate, and behavior on supported Android devices. Existing Fastlane screenshots show previous branding and need replacement with captures from the running app.

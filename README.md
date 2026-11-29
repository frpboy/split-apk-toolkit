# Split APK Toolkit

An Android toolkit for installing, exporting, backing up, and restoring APK and split APK packages.

## Features

- Installs APKs, split APK selections, `.apks`, `.apkm`, and ZIP archives containing APKs.
- Selects compatible ABI, language, density, and dynamic-feature splits.
- Supports standard Android package installation and optional root or Shizuku back ends.
- Indexes installed apps and exports split applications as `.apks` archives.
- Manages local backups and restores them through the installer.

## Install packages

Choose **Install APKs** and select a base APK with its required splits, or select an archive containing them. The installer can suggest matching architecture, language, and screen-density splits; review the selection before confirming. Choose the standard, root, or Shizuku installer in Settings. Root and Shizuku require device-side setup.

## Back up and restore

In **Backup**, select a local backup directory and choose installed apps to back up. Split packages are exported as `.apks` archives, and an individual APK part can be exported separately. Restoring a managed backup sends it to the installer for confirmation.

Backups contain APK files and metadata, not app data or OBB files. If backup files are changed outside the app, use **Reindex backups** in the Backup screen menu. Android may reject a restore when an installed version is newer or has a different signing certificate.

## Requirements and setup

- Android API 21 or newer; the project compiles against Android API 29.
- JDK 17 or newer for current Android SDK command-line tools such as `sdkmanager`.
- JDK 8 for the checked-in Gradle 6.5 wrapper and Android Gradle Plugin 4.1.2 build.
- Android SDK Platform 29 with Build Tools 29.0.3; use the repository wrapper rather than a separately installed Gradle.

Build and test the F-Droid flavor:

```powershell
.\gradlew.bat clean
.\gradlew.bat testFdroidDebugUnitTest lintFdroidRelease
.\gradlew.bat assembleFdroidDebug assembleFdroidRelease bundleFdroidRelease
```

The repository source baseline is version `1.0.0` / version code `1`. Increment the integer version code by exactly one for every subsequent release, regardless of semantic-version changes. See [VERSIONING.md](VERSIONING.md) for the release sequence. Resetting the source baseline does not reset Google Play's history: before uploading, confirm that the code is greater than every code previously uploaded for `in.frpboy.sat`.

The existing `fdroid` and `normal` flavors share application ID `in.frpboy.sat` and cannot be installed side by side. The F-Droid flavor is the reproducible local/CI verification variant when Firebase configuration is unavailable. The normal flavor additionally requires a valid `app/google-services.json` registered for this application ID; that file is intentionally not committed.

Release signing uses the existing `SAT_KEYSTORE_PATH`, `SAT_KEYSTORE_PASSWORD`, `SAT_KEY_ALIAS`, and `SAT_KEY_PASSWORD` environment variables. Set all four securely outside version control. With all four unset, release builds are unsigned for local verification; partial configuration or a missing keystore is rejected. Never use the in-app APK-signing key as the application release keystore. See [RELEASING.md](RELEASING.md) for the full procedure.

Before publishing, verify the existing legal URLs and F-Droid donation destination belong to this project, and configure the Play billing products for the new application ID.

The exported archive metadata format is documented in [META-FORMAT.md](META-FORMAT.md). New exports use `meta.sat_v1.json` and `meta.sat_v2.json`; the backup index recognizes only these SAT metadata filenames.

## Architecture and integrations

The application is a Java/AndroidX project with installer, backup, archive-resolution, and MVVM-oriented UI layers. Optional integrations include Shizuku, root installation, Firebase services for the normal flavor, and Google Play Billing for donations.

Storage and package-install permissions are used only for the corresponding user-requested operations. Installing files from untrusted sources can be unsafe; verify their origin and signatures.

The optional **Sign APKs** setting uses a PKCS#8 key selected through **Select APK signing key** in Settings. The key must match the bundled signing certificate. Supply the key to the device separately; it is not included in the app. The local development copy belongs in the ignored `local-secrets` directory. Re-signing changes the package signature and can prevent updates to an installation signed with another key. Do not use a release-signing key for this feature.

## Troubleshooting and limitations

- Android treats `in.frpboy.sat` as a separate app from builds using a previous application ID; it cannot update them in place.
- Root and Shizuku installation require the relevant device-side setup.
- Archive compatibility depends on the archive contents and the device configuration.
- Device, emulator, and signed-release verification are not represented by the source tree until those checks have actually been run.

## Development

Read [the contributing guide](CONTRIBUTING.md), [release instructions](RELEASING.md), and the [logo redesign plan](docs/branding/LOGO-REDESIGN-PLAN.md). GitHub Actions runs the F-Droid flavor unit tests, lint, and debug/release APK plus AAB build verification for pull requests and pushes to `main`. SDK setup runs under JDK 17; the Gradle build then uses JDK 8 for the existing Gradle 6.5 / AGP 4.1.2 toolchain. Workflow artifacts are unsigned verification outputs only; the workflow does not publish GitHub Releases or deploy to Google Play.

## Screenshots

Existing Fastlane screenshots under `fastlane/metadata/android` show the previous product name and artwork. They do not represent the current branding and must be replaced with captures from the running app before publishing.

## Roadmap

Maintenance priorities are tracked through repository issues; no delivery dates or feature commitments are implied here.

## Licence and acknowledgements

This repository does not currently include a top-level licence file. Third-party notices bundled with the application remain in `app/src/main/assets/licenses` and are available from the in-app Licenses screen.

## Developer

Split APK Toolkit is developed by FRPBOY.

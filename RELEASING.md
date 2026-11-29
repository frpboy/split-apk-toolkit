# Release builds

The source baseline is version name `1.0.0`, version code `1`, and application ID `in.frpboy.sat`. Increase the version code by one for each subsequent release regardless of the version-name change. Before a Play upload, check the highest previously uploaded code for this application ID and use a higher value; changing the source baseline does not reset Play history.

## Toolchain and variants

Use a JDK 8 installation, the checked-in Gradle 6.5 wrapper, and an Android SDK containing platform 29 and compatible build tools. Configure the SDK with `ANDROID_SDK_ROOT` or an untracked `local.properties`. The project uses Android Gradle Plugin 4.1.2 and the `fdroid` and `normal` flavors. The normal flavor additionally needs its own Firebase configuration for the application ID. These instructions use the `fdroid` flavor.

From the repository root on Windows:

```powershell
.\gradlew.bat :app:assembleFdroidDebug
.\gradlew.bat :app:testFdroidDebugUnitTest :app:lintFdroidDebug
.\gradlew.bat :app:assembleFdroidRelease
.\gradlew.bat :app:bundleFdroidRelease
```

On other platforms, use `./gradlew` in place of `./gradlew.bat`. Gradle normally writes artifacts under `app/build/outputs/`; confirm the actual paths and variant before distributing anything. These commands have not yet completed successfully in the current environment.

## Signing

Use the existing release keystore for this application identity. Do not create a replacement without resolving the consequences for updates. Set all four environment variables in your local environment or CI secret store: `SAT_KEYSTORE_PATH`, `SAT_KEYSTORE_PASSWORD`, `SAT_KEY_ALIAS`, and `SAT_KEY_PASSWORD`. The path can be absolute or relative to the app module. Do not commit credentials, private keys, or the keystore. If all four variables are absent, release builds are unsigned; partial configuration is rejected. Do not distribute an unsigned or debug-signed release. The separate in-app APK signing key is not a release keystore.

Before publishing, verify each artifact's package, versions, SDKs, permissions, ABIs, signature, size, and SHA-256 checksum with appropriate Android SDK tools. Test installation, launch, signing, backup and restore on representative devices. Resolve legal links, donation setup, old screenshots, and any findings from lint and shrinking tests. Release minification is currently disabled; do not enable shrinking until its effect on functionality is tested. No automatic publication or release tagging is configured by these instructions.

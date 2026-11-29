# Versioning policy

## Current source baseline

| Property | Value |
| --- | --- |
| Application | Split APK Toolkit |
| Application ID | `in.frpboy.sat` |
| Release channel | Stable |
| Build type | Release |
| Version name | `1.0.0` |
| Version code | `1` |

The version name and version code are maintained explicitly in `app/build.gradle`. Do not derive version codes from dates, timestamps, or semantic-version components.

## Release sequence

| Version name | Version code |
| --- | ---: |
| `1.0.0` | 1 |
| `1.0.1` | 2 |
| `1.0.2` | 3 |
| `1.1.0` | 4 |
| `1.2.0` | 5 |
| `2.0.0` | 6 |

For every subsequent release, increment `versionCode` by exactly one, regardless of whether `versionName` is a patch, minor, or major version. Never reuse a version code for a later release.

## Source baseline versus Google Play history

This is a reset of the repository's source baseline only. It does not reset Google Play's version-code history. Google Play does not allow a new artifact to reuse a version code already used by that application.

Before uploading to Google Play, inspect the Play Console release history for `in.frpboy.sat` and determine the highest previously used version code. If that value is greater than `1`, code `1` remains the requested local/source baseline but is not eligible for a Play upload. Select a Play-eligible version code higher than the historical maximum before uploading. Do not infer Play eligibility from Git tags or GitHub Releases.

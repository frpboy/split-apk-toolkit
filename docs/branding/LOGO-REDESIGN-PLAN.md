# Split APK Toolkit logo redesign plan

**Status:** Design plan prepared. No replacement logo artwork has been approved or committed.

**Product:** Split APK Toolkit  
**Application ID:** `in.frpboy.sat`  
**Developer identity:** FRPBOY

## 1. What exists today

The source tree already contains multiple brand surfaces, not one single logo file:

| Surface | Current resource / location | Notes |
| --- | --- | --- |
| Android launcher icon | `app/src/main/res/mipmap-anydpi-v26/frpboy_sat_launcher.xml` | Adaptive foreground + background |
| Adaptive foreground | `app/src/main/res/drawable/frpboy_sat_foreground.xml` | Vector artwork |
| Adaptive background | `frpboy_sat_icon_background` in `app/src/main/res/values/colors.xml` | Current color `#102A43` |
| Pre-adaptive launcher fallback | `app/src/main/res/mipmap-anydpi/frpboy_sat_launcher.xml` | Vector fallback |
| About screen logo | `app/src/main/res/drawable/frpboy_sat_logo.xml` | Shown at 96dp in `activity_about.xml` |
| Android TV banner | `app/src/main/res/drawable/frpboy_sat_tv_banner.xml` | Manifest banner resource |
| Flavor-specific banner/icon assets | `app/src/{normal,fdroid}/res/drawable-*` and `mipmap-xxxhdpi` | Includes `tv_banner.png`, `icon_f.png`, and `icon.png`; trace references before replacing |
| Google Play listing icon | `fastlane/metadata/android/en-US/images/icon.png` | Store asset, separate from launcher layers |
| Editable legacy artwork | `assets/icon/*.psd` | Includes icon, adaptive icon, banner, and logo sources |

The current vector identity uses a dark navy background (`#102A43`), mint/teal geometry (`#35C2A5`), and a pale highlight (`#E8FFFA`). The same isometric split-package motif is repeated across launcher, About, and TV vector resources. The repository also contains alternate flavor-specific bitmap assets, so the redesign must inventory actual runtime references rather than blindly overwrite every similarly named file.

## 2. Visual direction options

### Direction A — Split Stack (recommended)

A compact, geometric mark made from two or three offset package panels. The negative space between the panels can suggest an abstract **S**, while one separated tile communicates a package split being resolved into a whole.

- Strongest connection to the app's core job: handling base APKs and split APKs.
- Reads as a simple silhouette at launcher-icon size.
- Can be drawn as a clean Android VectorDrawable and scaled for About, TV, and store art.
- Retains a connection with the existing isometric motif without merely polishing the current mark.

### Direction B — SAT Monogram

A custom geometric **SAT** monogram constructed from modular right-angle strokes and a detachable tile.

- Builds a more ownable identity around the product initials.
- Works well for a developer/tooling product and small app icons.
- Needs careful simplification so the three letters do not collapse at 48dp.

### Direction C — Modular Grid

A distinctive 2x2 or 3x3 grid of package tiles with one tile separated, aligned, or snapping into place.

- Communicates toolkit, compatibility, and split selection.
- Very legible and system-like.
- Has a higher risk of looking like a generic file manager or QR/grid utility unless the tile geometry is distinctive.

**Recommendation:** Develop Direction A first, with one restrained Direction B alternative. Do not use the literal Android robot, a generic toolbox, tiny APK/file text, or a detailed illustration in the launcher icon.

## 3. Suggested visual system

- Keep the current deep navy + mint/teal family as the first exploration so the refresh evolves rather than abruptly discarding recognition.
- Test a brighter cyan accent against the navy and a near-white highlight. Final hex values should be selected from actual small-size and light/dark contrast previews.
- Use a flat, high-contrast silhouette for the icon. Reserve perspective, depth, and more expressive composition for the TV banner and store feature graphic.
- Do not bake rounded-square masks, drop shadows, or borders into the launcher or Play listing icon; the platform applies its own icon treatment.
- Keep the symbol independent of the wordmark. The full “Split APK Toolkit” name belongs beside or below the symbol on larger surfaces, not inside the launcher icon.

## 4. Asset package to produce

Create one editable master design, then derive the platform-specific assets from it. Keep source artwork in a clearly named folder such as `assets/branding/` and document export settings.

| Deliverable | Target / format | Destination |
| --- | --- | --- |
| Master mark | SVG, editable vector | `assets/branding/` |
| Wordmark lockup | SVG + transparent PNG | `assets/branding/` |
| Adaptive foreground | 108x108dp vector, transparent | `app/src/main/res/drawable/frpboy_sat_foreground.xml` |
| Adaptive background | Solid color resource | `app/src/main/res/values/colors.xml` |
| Adaptive launcher declaration | XML layers | `app/src/main/res/mipmap-anydpi-v26/frpboy_sat_launcher.xml` |
| Legacy launcher fallback | Vector or density PNGs as supported | `app/src/main/res/mipmap-anydpi/frpboy_sat_launcher.xml` and required density buckets |
| About logo | Transparent vector | `app/src/main/res/drawable/frpboy_sat_logo.xml` |
| Android TV banner | Vector master + density-specific raster exports | `app/src/main/res/drawable/frpboy_sat_tv_banner.xml` and any referenced flavor resources |
| Google Play listing icon | 512x512px, 32-bit PNG, sRGB, at most 1024KB | `fastlane/metadata/android/en-US/images/icon.png` |
| Optional Play feature graphic | 1024x500px, JPEG or 24-bit PNG without alpha | Fastlane listing images, if this listing uses it |
| Preview/contact sheet | PNG showing all variants and mask previews | `assets/branding/previews/` |

The adaptive icon design should use separate foreground and background layers at 108x108dp, with essential logo artwork confined to the centered 66x66dp safe zone. An optional monochrome layer should be considered for themed icons. These are platform requirements, not arbitrary padding. See the Android adaptive icon guidance: https://developer.android.com/develop/ui/compose/system/icon_design_adaptive.

The Play listing icon is not the same asset as the adaptive launcher icon. Google Play currently specifies a 512x512px 32-bit PNG in sRGB, up to 1024KB, with full-square artwork and no baked-in rounded mask or shadow. Confirm current Play Console requirements again at upload time: https://developer.android.com/distribute/google-play/resources/icon-design-specifications.

## 5. Implementation sequence

1. **Reference and cleanup audit:** trace every manifest/resource reference, identify which flavor-specific bitmap files are actually packaged, and mark unused legacy artwork. Do not delete old assets until references are proven absent.
2. **Concept exploration:** create three monochrome silhouettes, compare them at 48px, 64px, 96px, and 512px, then choose a direction before color/rendering.
3. **Master design:** finalize geometry, optical alignment, clear space, color tokens, and symbol/wordmark lockups in editable SVG.
4. **Android exports:** create adaptive layers, monochrome variant if supported by the target setup, legacy icon fallback, About logo, and TV artwork. Keep `normal` and `fdroid` flavors visually identical unless a real product requirement says otherwise.
5. **Store exports:** create the Play icon and optional feature graphic. Replace outdated Fastlane listing artwork only with approved final assets.
6. **Integration:** update the existing resource names and references where possible, preserving application ID, manifest behavior, and flavor functionality.
7. **Verification:** build both flavors; inspect APK resources; preview circle, squircle, rounded-square, and teardrop masks; check light/dark wallpaper contrast; inspect the monochrome themed icon; test on an Android phone and an Android TV target if TV support remains in scope.
8. **Screenshots and release:** capture new screenshots from the running app after the new identity is installed. Do not use mockups as if they were real application captures.

## 6. Acceptance checklist

- [ ] One approved core symbol and wordmark lockup.
- [ ] Recognizable at launcher size without text.
- [ ] Adaptive artwork stays within the 66dp safe area of 108dp layers.
- [ ] Foreground/background remain visually balanced across supported masks.
- [ ] Themed/monochrome icon is legible if implemented.
- [ ] Legacy launchers receive a correct fallback.
- [ ] About logo, TV banner, and store icon use the same visual system.
- [ ] Normal and F-Droid variants contain consistent branding.
- [ ] Play listing icon meets current format, size, and file-size requirements.
- [ ] All required resource references resolve in both flavors.
- [ ] New screenshots are real captures from the updated app.
- [ ] No app ID, package, or functionality changes are introduced by the branding update.

## 7. Out of scope for the logo-only change

Do not change the application ID, version code, installer/backup behavior, app name, package namespace, or signing identity as part of this work. Do not upload a Play listing or publish a release as part of a logo refresh.

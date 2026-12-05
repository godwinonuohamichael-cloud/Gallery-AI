# LUMORA AI v0.1.0 — First Preview

**Release type:** development preview  
**Application ID:** `com.lumora.galleryai`

## Highlights

- Native photo gallery with Pictures and Albums destinations.
- Full-screen viewer with zoom, pan, filmstrip, favourites, details and sharing.
- AI Studio for local enhancement and person/background isolation.
- Non-destructive editing and separate-copy export.
- LUMORA liquid-glass and frosted Compose design system.
- Theme Studio under Settings.
- Simplified Quick Access panel with Favourites and Settings.
- WorkManager foreground enhancement workflow with progress notification.
- Updated LUMORA launcher icon.

## Verification

The local debug build completed successfully on 4 December 2026. All 51 JVM unit tests passed across eight suites. The APK was installed and launched on the target A26 5G handset. Focused visual checks covered Pictures, Albums, album detail, Studio, Quick Access, viewer, Settings and Theme Studio.

This preview has not completed full button-by-button, real-photo AI, background-job, accessibility or long-session performance testing.

## Known limitations

- Real-ESRGAN uses CPU/XNNPACK; no GPU/NPU acceleration is claimed.
- The available super-resolution model is 4×; 2× export is derived from its result.
- External Real-ESRGAN weights are restored with `python tools/restore_model_assets.py`.
- Real-photo segmentation quality and thermal/memory behaviour need more validation.
- GIF enhancement, denoising, face restoration and object removal are not validated features.
- Background notification workflow needs an end-to-end test during actual processing.
- This is a debug/development preview, not a production-signed store package.
- A project-wide licence has not yet been selected.

## Build

Use JDK 17 and Android SDK Platform 36. Restore external model weights, then run:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug --no-daemon
```

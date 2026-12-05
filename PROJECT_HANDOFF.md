# LUMORA AI — Project Handoff

**Snapshot:** 4 December 2026 · **Version:** 0.1.0 · **App ID:** `com.lumora.galleryai`  
**Primary device:** A26 5G handset · Android 17 · 120 Hz

## Goal

Maintain a polished, offline-first Android photo gallery and local AI editor. Preserve originals, keep inference on-device and make model assets explicit and verifiable.

## Current implementation

- Kotlin / Jetpack Compose app with MediaStore gallery access and Android Photo Picker.
- Pictures, Albums, date-grouped photo grids, album cards and album detail browsing.
- Full-screen viewer with pinch zoom, pan, tap/double-tap controls, filmstrip, share, favourites and details.
- Dedicated AI Studio for photo enhancement and person/background isolation.
- Editor flow with crop presets, rotation, adjustments, compare and separate-copy export.
- Theme Studio under Settings with persisted theme preferences.
- LUMORA liquid-glass Compose components and four-destination floating navigation.
- WorkManager foreground enhancement task with progress notification.
- Local model registry, validation and Standard / Low-memory decode budgets.

## UI and performance work

The app uses original LUMORA ink/violet/aqua styling. Large floating surfaces use backdrop-glass effects; repeated controls, list cards and album tiles use lighter frosted layers to avoid expensive repeated captures. Enhancement progress now reports from the worker without a UI-thread hand-off per tile. These changes reduce avoidable overhead, but no quantified before/after benchmark is recorded.

Quick Access contains Favourites and Settings. The viewer action label is “Favorite” and remains on one line. The launcher foreground vector is LUMORA-owned.

## Build and test

Command:

`gradlew.bat :app:testDebugUnitTest :app:assembleDebug --no-daemon --max-workers=1 "-Pkotlin.incremental=false"`

Result on 4 December 2026: **BUILD SUCCESSFUL**. Eight test suites reported **51 passed, 0 failures, 0 errors and 0 skipped**.

The debug APK was installed over the existing app, launched and kept existing app data.

## Device smoke checks

Pictures, Albums, Camera album detail, AI Studio, Quick Access, photo viewer, Settings and Settings → Theme Studio were visually checked. Camera opened with its photo grid. A launch-log scan did not find a fatal app exception.

These checks are not a full regression of every button or processing flow.

## Models and limitations

- Real-ESRGAN General x4v3 uses ONNX Runtime CPU/XNNPACK. No GPU/NPU/NNAPI/Vulkan execution path is verified.
- 2× output is resampled from the 4× model; there is no native 2× checkpoint.
- MediaPipe Selfie Segmenter is local; varied real-photo mask quality remains to be evaluated.
- GIF enhancement, denoising, face restoration and object removal/inpainting are not validated features.
- Real-ESRGAN external weights are restored with `python tools/restore_model_assets.py`.

## Remaining validation

1. Function-test all visible controls in Pictures, Albums, Viewer, Studio, Editor, Background Isolation, Model Manager, Settings and Theme Studio.
2. Run a real enhancement while leaving the app; verify notification progress/completion, return to LUMORA and save the result.
3. Benchmark repeatable images before making speed claims.
4. Test real-photo segmentation, orientation, large files, memory pressure and cancellation.
5. Complete accessibility, large-font, landscape, reduced-motion and predictive-Back checks.
6. Build from a fresh public checkout after restoring external model weights.
7. Complete licence and release-signing decisions before store distribution.

## Repository hygiene

Do not commit SDK paths, credentials, signing keys, private device identifiers, personal photos, screenshots containing private content, build outputs or unverified model assets.

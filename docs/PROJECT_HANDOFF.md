# LUMORA AI — Project Handoff

**Reference snapshot:** 4 December 2026  
**Project:** LUMORA AI  
**Android application ID / namespace:** `com.lumora.galleryai`  
**Target device:** Samsung Galaxy A26 5G (reported model SM-A266B)

## Project goal

Maintain a polished, offline-first Android photo gallery and local AI editor. The app should keep original images unchanged, process photographs on the device, and make any model download explicit and verifiable.

## Repository state

The public repository includes application Kotlin source, Android tests, unit tests, Gradle configuration and wrapper, LUMORA-owned Android resources, model metadata and selected test utilities.

The app's working local project has a large set of imported Samsung Gallery resources. Those resource files and the reference APK have not been published because no independent permission to redistribute the complete Samsung Gallery resource pack was established. Current UI source still references some of those resource identifiers. A clean clone is therefore a source snapshot, not a fully reproducible build, until those references are replaced with LUMORA-owned resources.

See [Repository Sync Notes](REPOSITORY_SYNC_NOTES.md).

## Reported implementation

- Native Kotlin and Jetpack Compose app.
- MediaStore-backed Photos gallery, permission-aware access, Android Photo Picker import, and album grouping.
- Full-screen photo viewer with pinch zoom, pan, sharing, thumbnail filmstrip navigation, current-photo position, and favourites.
- DataStore-backed Theme Studio with eight presets, light/dark appearance, accent controls, glass treatment options and reduced-motion preference.
- AI Studio and Model Manager for local model state.
- Real-ESRGAN General x4v3 through ONNX Runtime Android; tiled CPU inference, progress/cancellation, before/after comparison and separate JPEG export.
- MediaPipe Selfie Segmenter for local person isolation; transparent cutout preview/PNG output and solid/photo background composition.
- Standard and Low-memory processing budgets.
- Source photos are preserved; outputs are exported separately.

These points are recorded implementation claims from the local project handoff and status docs. The fresh build below verifies compilation/tests, not all UI or runtime claims.

## Fresh local build verification — 4 December 2026

The full local Windows development project was rebuilt from clean outputs with:

`gradlew.bat clean :app:testDebugUnitTest :app:assembleDebug --no-daemon`

Result: **BUILD SUCCESSFUL** (46 actionable tasks; 45 executed, 1 from cache). The fresh JUnit XML files report **51 passed, 0 skipped, 0 failures, 0 errors** across eight test suites. A new local debug APK was generated at `app/build/outputs/apk/debug/app-debug.apk` (161,973,290 bytes).

This build used the full local project, including Samsung-derived resources that are not committed to GitHub and the locally restored Real-ESRGAN external weights. Therefore it does not make the public checkout independently buildable. The clean run did not install the APK or rerun connected-device tests on the Galaxy A26.

Build warnings: Gradle 8.14.3 is deprecated for a future Kotlin Gradle Plugin release, Compose `Divider` is deprecated in favour of `HorizontalDivider`, and some native libraries were packaged without stripping.

## Earlier recorded test and device evidence

The local project documentation records:
- A prior JVM test suite with 51 tests passing in a documented run.
- Connected Android tests for incoming image-share intents and MediaPipe segmentation on a Galaxy A26, including synthetic-fixture runs.
- Earlier debug builds installed/launched on the Galaxy A26.

These historical device test records are separate from the fresh clean JVM/assemble run above. Test timings and synthetic test outputs must not be presented as real-photo quality measurements.

## Technical environment snapshot

The local development notes record JDK 17, Android SDK Platform 36, Gradle 8.14.3, Android Gradle Plugin 8.13.0, and Kotlin Android/Compose plugin 2.4.21. These are project settings recorded for the current source; review compatibility before upgrading.

Do not include machine-specific SDK paths, personal device serials, LAN endpoints, signing credentials, or local environment configuration in public documentation.

## Models

See [AI Model Registry](AI_MODEL_REGISTRY.md) for sources, hashes, runtime and licence notes. The Real-ESRGAN graph and MediaPipe TFLite model are in the repository. The paired Real-ESRGAN external weights file is restored from the versioned Qualcomm AI Hub archive by `python tools/restore_model_assets.py`.

The recorded Real-ESRGAN backend is CPU. Do not claim GPU, NNAPI, NPU or Vulkan acceleration.

## Known limitations and next work

1. Replace all live Samsung-derived `sgr_*` resource dependencies with original LUMORA resources and layouts.
2. Restore external Real-ESRGAN weights using the verified script and validate a clean public checkout build.
3. Validate segmentation quality using appropriately sourced real photographs; the saved processor checks mainly use synthetic fixtures.
4. Add stronger memory-pressure/OOM handling and repeat large-image, EXIF-orientation, format and cancellation tests.
5. Recheck photo-background preview geometry against saved JPEG output on portrait and landscape images.
6. Complete UI, accessibility, large-font, landscape and back-navigation QA.
7. Evaluate native 2×, denoising, face restoration, object removal and GIF enhancement individually; do not show them as completed until tested.
8. Review third-party licences and add a project-wide license only after the owner selects one.

## Working rules

- Inspect existing source before modifying it.
- Distinguish implemented, built, installed, and runtime-tested states.
- Do not claim results from synthetic fixtures as real-photo performance.
- Keep image processing local and source photographs unchanged.
- Keep secrets, local config, personal media, Samsung reference materials, and build outputs out of the public repository.


## 2026-12-04 — Current handoff: LUMORA native liquid-glass rebuild

The earlier Samsung Gallery UI integration has now been reversed. LUMORA's app/src/main no longer uses Samsung Gallery layout trees, sgr_* resource IDs, Samsung widget adapters, Samsung motion resources or Samsung asset-pack files. 4,488 sgr_* resources and the sgr_samsung_gallery asset folder were removed; the three local AI model assets remain. Historical descriptions above of Samsung-backed UI are no longer current.

The replacement is a native Compose design system inspired by Aceternity's liquid-glass app chrome. Do not install the Aceternity React/TypeScript/Tailwind source into the native project. LUMORA now owns its palette, gradients, ambient backdrop, frosted panels, buttons, icon controls, chips, bottom nav, photo/albums grids, viewer and crop guides. Frosting is a translucent layered treatment; true live backdrop blur/refraction is not enabled.

Validation from 2026-12-04: testDebugUnitTest and assembleDebug — **BUILD SUCCESSFUL**; 51 JVM tests passed, 0 failures, 0 errors, 0 skipped. APK: app/build/outputs/apk/debug/app-debug.apk (204,485,342 bytes). The APK has not yet been freshly installed and visually QA'd on the Galaxy A26 after these UI changes.

Next: install on A26 and verify page layouts, nav, grid selection, viewer gestures, crop/adjust/export, background isolation, theme persistence, and predictive Back. Check performance and legibility with dark/light themes and font scaling. Update this handoff with actual device results only after testing.

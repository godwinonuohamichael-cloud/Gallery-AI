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

These points are recorded implementation claims from the local project handoff and status docs. They are not a fresh test run of the public checkout.

## Recorded test and build evidence

The local project documentation records:
- A JVM test suite with 51 tests passing (0 skipped, 0 failures, 0 errors) in a documented run.
- Connected Android tests for incoming image-share intents and MediaPipe segmentation on a Galaxy A26, including synthetic-fixture runs.
- A successful debug build and device installation in the November 2026 development history.

The exact tests were not rerun as part of the GitHub source synchronization. Test timings and synthetic test outputs must not be presented as real-photo quality measurements.

## Technical environment snapshot

The local development notes record JDK 17, Android SDK Platform 36, Gradle 8.14.3, Android Gradle Plugin 8.13.0, and Kotlin Android/Compose plugin 2.4.21. These are historical project settings; check the committed Gradle files rather than assuming they are the newest compatible versions.

Do not include machine-specific SDK paths, personal device serials, LAN endpoints, signing credentials, or local environment configuration in public documentation.

## Models

See [AI Model Registry](AI_MODEL_REGISTRY.md) for sources, hashes, runtime and licence notes. The Real-ESRGAN graph and MediaPipe TFLite model are in the repository. The paired Real-ESRGAN external weights file is restored from the versioned Qualcomm AI Hub archive by `python tools/restore_model_assets.py`.

The recorded Real-ESRGAN backend is CPU. Do not claim GPU, NNAPI, NPU or Vulkan acceleration.

## Known limitations and next work

1. Replace all live Samsung-derived `sgr_*` resource dependencies with original LUMORA resources and layouts.
2. Restore external Real-ESRGAN weights and validate a clean build from a fresh checkout.
3. Validate segmentation quality using appropriately sourced real photographs; the historical processor checks mainly use synthetic images.
4. Add stronger memory-pressure/OOM handling and repeat large-image, EXIF-orientation, format and cancellation tests.
5. Recheck photo-background preview geometry against saved JPEG output on portrait and landscape images.
6. Complete UI, accessibility, large-font, landscape and back-navigation QA.
7. Evaluate 2× checkpoint, denoising, face restoration, object removal and GIF enhancement individually; do not show them as completed until tested.
8. Review third-party licences and add a project-wide licence only after the owner selects one.

## Working rules

- Inspect existing source before modifying it.
- Distinguish implemented, built, installed, and runtime-tested states.
- Do not claim results from synthetic fixtures as real-photo performance.
- Keep image processing local and source photographs unchanged.
- Keep secrets, local config, personal media, Samsung reference materials, and build outputs out of the public repository.

# LUMORA AI

**See more. Restore more.**

LUMORA AI is a native Android gallery and local AI photo-editing project. It is designed around a privacy-first workflow and is currently optimized for the Samsung Galaxy A26 5G.

This GitHub repository is the public development home for the LUMORA AI product (repository name: **Gallery-AI**).

> **Important repository/build note:** The application source and tests have been synchronized from the Windows development project. The working local app also imports a large Samsung Gallery resource pack (4,487 resource files plus Samsung Gallery assets). Those imported resources and the reference APK are deliberately not redistributed in this repository because the project does not contain a separate license granting permission to publish those Samsung-owned files. Some current UI source files still reference that resource pack, so a clean checkout is **not yet independently buildable**. See [Repository Sync Notes](docs/REPOSITORY_SYNC_NOTES.md).

## Features reported in the development project

- Native Kotlin / Jetpack Compose gallery using MediaStore, permission-aware access, and Android Photo Picker.
- Photos and Albums navigation, date grouping, album filtering/search, multi-select, and sharing.
- Full-screen image viewer with pinch zoom, pan, filmstrip navigation, details, and favourites.
- DataStore-backed Theme Studio with eight presets, light/dark appearance, accent settings, glass treatment controls, and reduced-motion preference.
- Local Real-ESRGAN General x4v3 4× enhancement through ONNX Runtime Android.
- Local MediaPipe Selfie Segmenter for person isolation, transparent PNG export, solid-colour backgrounds, and photo backgrounds.
- Processing preferences with Standard and Low-memory decode budgets.
- Export to separate output files; source photographs are not overwritten automatically.

Feature state and evidence are detailed in [Implementation Status](docs/IMPLEMENTATION_STATUS.md). Planned or unvalidated tools must not be described as finished.

## Current source and repository contents

The repository contains the Kotlin application source, unit tests, connected Android tests, Gradle project configuration and wrapper, LUMORA-owned Android resources, model notices, and selected synthetic-image validation utilities.

Not included:
- Samsung Gallery reference APK, decoded APK tree, imported Samsung `sgr_*` Android resources, and the `sgr_samsung_gallery` asset pack.
- Gradle caches, generated build folders, APK/AAB outputs, local machine configuration, user photos, phone screenshots, and private network/device identifiers.
- The Real-ESRGAN external weight-data file (`.data`); restore it with the checksum-verifying script below.

## Restore the Real-ESRGAN external weight asset

The ONNX graph and MediaPipe TFLite model are committed. The Real-ESRGAN ONNX graph uses a separate external weights file. To restore the exact file from the recorded Qualcomm AI Hub archive:

```powershell
python tools/restore_model_assets.py
```

The script downloads the versioned upstream archive, validates its SHA-256, extracts the ONNX graph and external weights, checks both file hashes, and writes them under `app/src/main/assets/models/`. It does not upload photographs or call a cloud inference service.

See [AI Model Registry](docs/AI_MODEL_REGISTRY.md) for model details, provenance, checksums, runtime, and notices.

## Technology

- Kotlin
- Android Gradle Plugin and Gradle wrapper
- Jetpack Compose / Material 3
- Android MediaStore and Photo Picker
- DataStore Preferences
- ONNX Runtime Android
- MediaPipe Tasks Vision

Versions are pinned in the Gradle files. Review compatibility before upgrading.

## Build status and setup

**Fresh local verification — 4 December 2026:** The full Windows development project was rebuilt with `gradlew.bat clean :app:testDebugUnitTest :app:assembleDebug --no-daemon`. The build succeeded and all 51 unit tests passed (0 skipped, failures, or errors); a new debug APK was generated locally.

This verification used the full local workspace, including Samsung-derived resources that are intentionally excluded from this public repository. It is **not** a successful clean build of a fresh GitHub clone. Replacing those remaining references with original LUMORA resources is still required before the public checkout becomes independently buildable.

The historical Windows project used JDK 17, Android SDK Platform 36, Gradle 8.14.3, and Android Gradle Plugin 8.13.0.

After the Samsung-derived resource references have been replaced with LUMORA-owned equivalents, and after restoring the Real-ESRGAN external weights, build with:

```powershell
.\gradlew.bat --no-daemon :app:assembleDebug
```

The current public checkout is not expected to build until that resource migration is complete. Do not treat the saved historical build results as a fresh build of this repository.

## Privacy principles

1. Process photographs locally on the device.
2. Do not add cloud photo processing, accounts, analytics, advertising, or telemetry without a clear product decision and user disclosure.
3. Never overwrite original photographs automatically.
4. Request only the Android media permissions required by the selected feature.
5. Do not commit signing keys, credentials, local paths, personal media, or generated debug packages.
6. Validate every third-party library, model and asset license before redistribution.

## Project documentation

- [Master development requirements](docs/MASTER_DEVELOPMENT_PROMPT.md)
- [Master prompt completion matrix](docs/MASTER_PROMPT_COMPLETION_MATRIX.md) — historical checklist; use Implementation Status for current state
- [Next session start here](docs/NEXT_SESSION_START_HERE.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Galaxy A26 performance notes](docs/PERFORMANCE_A26.md)
- [Hybrid UI integration plan](docs/FIGMA_HYBRID_DESIGN_INTEGRATION_PLAN.md) — historical design research; recheck external-kit terms
- [UI / UX plan](docs/UI_PLAN.md)
- [Implementation status](docs/IMPLEMENTATION_STATUS.md)
- [AI model registry](docs/AI_MODEL_REGISTRY.md)
- [Project handoff](docs/PROJECT_HANDOFF.md)
- [Roadmap](docs/ROADMAP.md)
- [Repository sync notes](docs/REPOSITORY_SYNC_NOTES.md)
- [Contributing guide](CONTRIBUTING.md)

## License

No project-wide open-source license has been selected or committed yet. Until the project owner chooses and adds a license, do not assume that the LUMORA application code is licensed for unrestricted reuse. Third-party licenses listed in `licenses/` apply to their respective components only.

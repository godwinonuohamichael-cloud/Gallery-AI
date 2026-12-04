# LUMORA AI

**See more. Restore more.**

LUMORA AI is a native Android gallery and local AI photo-editing project. It is designed around a privacy-first workflow and is currently optimized for the Samsung Galaxy A26 5G.

This GitHub repository is the public development home for the LUMORA AI product (repository name: **Gallery-AI**).

> **Repository/build note:** LUMORA's Samsung Gallery-derived app UI, resource pack, compatibility adapters and animation bridge have been removed from `app/src/main` and replaced with original Kotlin/Jetpack Compose UI. The reference APK and decoded reference tree are not redistributed. The Real-ESRGAN external `.data` weights file remains excluded and can be restored using the checksum-verifying script below. The local project build is verified; a fresh public clone has not yet been independently built.

## Features reported in the development project

- Native Kotlin / Jetpack Compose gallery using MediaStore, permission-aware access, and Android Photo Picker.
- Photos and Albums navigation, date grouping, album filtering/search, multi-select, and sharing.
- Full-screen Compose image viewer with pinch zoom, pan, filmstrip navigation, details, favourites, and LUMORA liquid-glass controls.
- DataStore-backed Theme Studio with eight presets, light/dark appearance, accent settings, glass intensity/frost controls, and reduced-motion preference.
- Local Real-ESRGAN General x4v3 4× enhancement through ONNX Runtime Android.
- Local MediaPipe Selfie Segmenter for person isolation, transparent PNG export, solid-colour backgrounds, and photo backgrounds.
- Processing preferences with Standard and Low-memory decode budgets.
- Export to separate output files; source photographs are not overwritten automatically.

Feature state and evidence are detailed in [Implementation Status](docs/IMPLEMENTATION_STATUS.md). Planned or unvalidated tools must not be described as finished.

## Current source and repository contents

The repository contains the native Kotlin application source, unit tests, connected Android tests, Gradle project configuration and wrapper, LUMORA-owned Android resources, model notices, validation utilities and documentation.

Not included:
- Samsung Gallery reference APK, decoded APK tree, and third-party reference asset packs.
- Gradle caches, generated build folders, APK/AAB outputs, local machine configuration, user photos, phone screenshots, and private network/device identifiers.
- The Real-ESRGAN external weight-data file (.data); restore it with the checksum-verifying script below.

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

**Local verification — 4 December 2026:** the native Compose rebuild was tested after Samsung UI/resource removal with testDebugUnitTest and assembleDebug. Gradle reported **BUILD SUCCESSFUL**; 51 tests passed, 0 skipped, 0 failures, and 0 errors. The local debug APK was regenerated.

This was a build of the updated local project, not a separate clean-clone build from GitHub. Restore the excluded Real-ESRGAN external weights using the script above before running the app's model validation.

For a local build, use JDK 17 and Android SDK Platform 36, then run:

```powershell
.\gradlew.bat --no-daemon :app:testDebugUnitTest :app:assembleDebug
```

The debug APK is written to app/build/outputs/apk/debug/app-debug.apk. A fresh Galaxy A26 installation and visual/interaction QA of the redesigned UI remain outstanding.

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

## Native liquid-glass UI — 2026-12-04

LUMORA now uses an original Kotlin/Jetpack Compose design system inspired by Aceternity's liquid-glass app chrome. The React/TypeScript/Tailwind registry source is not part of this native Android project.

The redesign includes LUMORA-owned ink/violet/aqua colours, ambient radial lighting, frosted panels, custom glass buttons and selection capsules, animated floating navigation, native photo/album grids, a Compose photo viewer with zoom/pan, and LUMORA-drawn editor crop guides. Frosting uses translucent gradient layers and highlights; live backdrop blur and optical refraction are not enabled or claimed. Keep photos and thumbnails unobscured.

The Samsung Gallery UI copy/resources/adapters have been removed from app source. See [UI Plan](docs/UI_PLAN.md), [Implementation Status](docs/IMPLEMENTATION_STATUS.md), and [Next Session Start Here](docs/NEXT_SESSION_START_HERE.md).


## Native liquid-glass UI — 2026-12-04

LUMORA now uses an original Kotlin/Jetpack Compose design system inspired by Aceternity's liquid-glass app chrome. The React/TypeScript/Tailwind registry source is not part of this native Android project.

The redesign includes LUMORA-owned ink/violet/aqua colours, ambient radial lighting, frosted panels, custom glass buttons and selection capsules, animated floating navigation, native photo/album grids, a Compose photo viewer with zoom/pan, and LUMORA-drawn editor crop guides. Frosting uses translucent gradient layers and highlights; live backdrop blur and optical refraction are not enabled or claimed. Keep photos and thumbnails unobscured.

The Samsung Gallery UI copy/resources/adapters have been removed from app source. See UI_PLAN.md, IMPLEMENTATION_STATUS.md, and NEXT_SESSION_START_HERE.md.

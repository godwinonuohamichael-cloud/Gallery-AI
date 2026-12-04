# LUMORA AI

**See more. Restore more.**

LUMORA AI is an offline-first Android gallery and AI photo-editing project focused on bringing practical, locally executed image enhancement to everyday Android devices. The initial target is the Samsung Galaxy A26 5G.

This repository is the public project home for LUMORA AI. It is named **Gallery-AI** on GitHub, while the application and product identity are **LUMORA AI**.

> **Repository status:** documentation seed. The Android source tree has not yet been synchronized into this repository. The current implementation and test notes below come from the project handoff dated **23 November 2026**; they are not a claim that the source code is present in this repository.

## Product goals

- A polished photo gallery with Photos, Albums, and a full-screen viewer.
- A professional editing experience with before/after comparison and separate exports.
- Local AI image enhancement and subject isolation.
- A customizable interface with light/dark modes and a restrained glass-inspired design system.
- Private-by-default processing: photographs are processed on-device, not sent to a cloud image-processing service.
- Reliable operation on the Galaxy A26 5G, with realistic memory, thermal, and CPU constraints.

## Reported implementation snapshot

The latest saved handoff reports the following work as of 23 November 2026:

| Area | Reported state |
|---|---|
| Native app | Kotlin and Jetpack Compose application; package ID `com.lumora.galleryai` |
| Gallery | MediaStore-backed Photos, album grouping, Photo Picker import |
| Viewer | Full-screen view, pinch zoom, pan, and sharing |
| Themes | DataStore-backed Theme Studio with eight presets, light/dark mode, accent and glass preferences |
| 4× enhancement | Real-ESRGAN General x4v3 through ONNX Runtime Android; tiled CPU processing |
| Subject isolation | MediaPipe Selfie Segmenter on CPU; transparent PNG and background-composite exports |
| Tests | 9 JVM tests reported passing; 1 connected segmentation processor test reported passing |
| Real-photo segmentation quality | Not yet validated in the saved handoff |
| GPU / NPU acceleration | Not claimed |
| Other restoration tools | 2× native checkpoint, denoising, face restoration, and object removal remain unimplemented or unvalidated |

See [Implementation Status](docs/IMPLEMENTATION_STATUS.md) and [Project Handoff](docs/PROJECT_HANDOFF.md) for qualifications and test details.

## Technology direction

- Kotlin
- Android Gradle Plugin / Gradle
- Jetpack Compose and Material 3
- MVVM-style separation of UI, data, editing, and AI processing
- Android MediaStore and Photo Picker
- DataStore for theme preferences
- ONNX Runtime Android for the reported Real-ESRGAN model
- MediaPipe Tasks Vision for the reported person-segmentation model

The exact dependency versions and build configuration must be confirmed against the source tree when it is synchronized.

## Planned repository layout

```text
Gallery-AI/
├── app/                         # Android application source (to be synchronized)
├── docs/
│   ├── AI_MODEL_REGISTRY.md
│   ├── ARCHITECTURE.md
│   ├── IMPLEMENTATION_STATUS.md
│   ├── PROJECT_HANDOFF.md
│   ├── ROADMAP.md
│   └── UI_PLAN.md
├── tools/                       # Reproducible test/validation utilities, if present
├── .gitignore
├── CONTRIBUTING.md
└── README.md
```

The layout above is the intended organization. Directories marked “to be synchronized” are not represented as implemented source in this documentation-only seed.

## Development setup

The saved handoff records a Windows development setup using:

- Microsoft OpenJDK 17
- Android SDK Platform 36
- Android Build Tools 36.0.0
- Gradle 8.14.3
- Android Gradle Plugin 8.13.0
- Kotlin Android/Compose plugin version recorded as 2.4.21

These versions are a historical project snapshot, not a promise that they are the latest compatible versions. Verify the actual project wrapper and Gradle plugin files before changing or building.

When the Android source and Gradle wrapper are present, a Windows debug build is expected to use:

```bat
gradlew.bat :app:assembleDebug --no-daemon
```

No build is reproducible from this repository until the application source, Gradle configuration, wrapper, and required model assets or documented model-install process are committed.

## Privacy and safety principles

1. Process personal photographs locally by default.
2. Do not add cloud image processing, analytics, advertising, accounts, or telemetry without an explicit product decision and clear disclosure.
3. Never overwrite source photographs automatically; export separate results.
4. Request only the Android media permissions the feature needs.
5. Do not commit API keys, signing keys, local machine paths, personal media, or private credentials.
6. Validate model provenance, integrity, compatibility, and redistribution terms before including model binaries.

## Project documentation

- [Architecture](docs/ARCHITECTURE.md)
- [UI plan](docs/UI_PLAN.md)
- [AI model registry](docs/AI_MODEL_REGISTRY.md)
- [Implementation status](docs/IMPLEMENTATION_STATUS.md)
- [Roadmap](docs/ROADMAP.md)
- [Project handoff](docs/PROJECT_HANDOFF.md)
- [Contributing guide](CONTRIBUTING.md)

## License

A repository license has not yet been selected or added. Do not assume the project is open source under a particular license until a license file is committed by the project owner. Third-party model and dependency licenses remain separate and must be preserved.

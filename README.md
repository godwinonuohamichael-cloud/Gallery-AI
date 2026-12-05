# LUMORA AI

**See more. Restore more.**

LUMORA AI is a native Android photo gallery and on-device creative workspace built with Kotlin and Jetpack Compose.

**Preview:** v0.1.0 · **Application ID:** `com.lumora.galleryai`

## Features

- **Pictures and Albums:** MediaStore photo browsing, date grouping, album covers/counts, search, selection and sharing.
- **Photo viewer:** pinch zoom, pan, tap controls, filmstrip navigation, favourites, details, sharing and editing entry points.
- **AI Studio:** a dedicated workspace for local Real-ESRGAN enhancement and person/background isolation.
- **Photo editing:** crop presets, rotation, adjustments, before/after comparison and separate-copy export.
- **Theme Studio:** accessible from Settings, with style presets, appearance and accent options, plus glass/frost controls.
- **LUMORA liquid-glass design:** original Compose panels, frosted controls and animated navigation. Expensive backdrop effects are limited to larger surfaces; repeated buttons and tiles use lighter frosted layers.
- **On-device processing:** ONNX Runtime and MediaPipe workflows. Source photographs are not overwritten automatically.
- **Background enhancement workflow:** foreground WorkManager job with progress notification.

Feature maturity is tracked in [Implementation Status](docs/IMPLEMENTATION_STATUS.md). A visible tool is not proof that every edge case has passed device testing.

## Device verification

The v0.1.0 preview was built, installed and launched on the target A26 5G handset, running Android 17 at 120 Hz. Focused on-device smoke checks covered Pictures, Albums, album detail, AI Studio, Quick Access, the photo viewer, Settings and the Settings-to-Theme-Studio route. The Favorite label was confirmed to fit on one line. No fatal app exception appeared in the launch-log scan.

This is a screen-level smoke test, not a complete functional regression. Every control, background-job completion, AI quality, accessibility and long-session performance still need broader validation.

## AI models

- **Real-ESRGAN General x4v3:** local 4× super-resolution through ONNX Runtime Android. The verified execution path is CPU/XNNPACK; no GPU/NPU/NNAPI/Vulkan acceleration is claimed. A 2× export is resampled from the 4× result, not produced by a separate native 2× checkpoint.
- **MediaPipe Selfie Segmenter:** local person/background segmentation. Mask quality depends on subject, lighting and background; broad real-photo validation remains open.

The Real-ESRGAN external `.data` weights are restored with the checksum-verifying script:

```powershell
python tools/restore_model_assets.py
```

See [AI Model Registry](docs/AI_MODEL_REGISTRY.md) for provenance, hashes and third-party notices.

## Build

Use JDK 17 and Android SDK Platform 36. Restore external Real-ESRGAN weights before validating model inference on a fresh checkout, then run:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug --no-daemon
```

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

**Local verification, 4 December 2026:** Gradle build successful; 51 unit tests passed across eight suites, with zero failures, errors or skipped tests. The resulting debug APK was installed and smoke-tested on the target handset. A separate clean-clone build has not yet been recorded.

## Known limitations

- 4× is the available super-resolution model; 2× output is derived from it.
- Real-photo segmentation quality, thermal behaviour and large-image memory pressure need broader validation.
- GIF frame-preserving enhancement, denoising, face restoration and object removal/inpainting are not validated features.
- Full UI/button regression and end-to-end background-notification testing remain open.
- No project-wide licence has been selected. Third-party notices apply to their respective components only.
- v0.1.0 is a development preview, not a production-signed store release.

## Privacy

Keep processing on-device; keep source photos unchanged by default; request only required permissions; do not add telemetry, advertising, accounts or cloud uploads without a clear product decision and disclosure. Never commit credentials, signing keys, personal media or local machine paths.

## Documentation

[Project handoff](PROJECT_HANDOFF.md) · [UI plan](docs/UI_PLAN.md) · [Implementation status](docs/IMPLEMENTATION_STATUS.md) · [Model registry](docs/AI_MODEL_REGISTRY.md) · [Architecture](docs/ARCHITECTURE.md) · [A26 performance](docs/PERFORMANCE_A26.md) · [Roadmap](docs/ROADMAP.md) · [Next session](docs/NEXT_SESSION_START_HERE.md) · [Repository sync notes](docs/REPOSITORY_SYNC_NOTES.md) · [Contributing](CONTRIBUTING.md) · [v0.1.0 release notes](RELEASE_NOTES_v0.1.0.md)

## Licensing

No project-wide open-source licence has been selected. Do not assume unrestricted reuse of LUMORA application code. Third-party notices in `licenses/` apply to their respective components only.

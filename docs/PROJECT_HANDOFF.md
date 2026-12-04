# LUMORA AI — Project Handoff

**Reference snapshot:** 23 November 2026  
**Repository publication:** documentation seed; Android source not yet synchronized.

## Identity

- Product: LUMORA AI
- GitHub repository: `godwinonuohamichael-cloud/Gallery-AI`
- Android application ID / namespace: `com.lumora.galleryai`
- Intended Windows project directory: `C:\Users\glory\Documents\LUMORA_GALLERY_AI_NEW`
- Target device: Samsung Galaxy A26 5G (reported model SM-A266B)
- Legacy project `JAX_AI_ENHANCER` is separate and must not be merged into LUMORA.

## Handoff warning

This handoff is transcribed from a saved project handoff document. It is not a fresh inspection of the source tree. The PC connection was unavailable during preparation of this repository, so source files, model binaries, Gradle files, and current build outputs have not been copied or re-verified in this commit.

Treat every version, path, test result, and implementation detail below as a historical project record until checked against the actual project.

## Reported development environment

- Windows host name: `Glory_Uju`
- Microsoft OpenJDK 17.0.21.102
- Android SDK Platform 36 rev 2
- Build Tools 36.0.0
- Platform Tools 37.0.1
- Gradle 8.14.3
- Android Gradle Plugin 8.13.0
- Kotlin Android/Compose plugin recorded as 2.4.21
- compileSdk 36; targetSdk 36; minSdk 29
- Target ABI: arm64-v8a

Recorded SDK path (shared from the separate legacy project's tools folder):
`C:\Users\glory\Documents\JAX_AI_ENHANCER\.tools\android-sdk`

Recorded JDK path:
`C:\Program Files\Microsoft\jdk-17.0.21.102-hotspot`

Historical Windows build command:

```bat
cd /d "C:\Users\glory\Documents\LUMORA_GALLERY_AI_NEW"
set "JAVA_HOME=C:\Program Files\Microsoft\jdk-17.0.21.102-hotspot"
set "ANDROID_HOME=C:\Users\glory\Documents\JAX_AI_ENHANCER\.tools\android-sdk"
set "ANDROID_SDK_ROOT=C:\Users\glory\Documents\JAX_AI_ENHANCER\.tools\android-sdk"
gradlew.bat :app:assembleDebug --no-daemon
```

These paths are machine-specific and should not be copied into build scripts.

## Reported implemented features

The 23 November handoff reports:

- Native Jetpack Compose gallery using MediaStore, permission-aware access, Android Photo Picker import, and album grouping.
- Full-screen photo viewer with pinch zoom, pan, and sharing.
- DataStore-backed Theme Studio with eight presets, dark/light appearance, accent and glass controls, and reduced-motion preference.
- AI Studio with model status checks.
- Tiled Real-ESRGAN General x4v3 enhancement, progress, cancellation, before/after slider, and separate JPEG export under `Pictures/LUMORA`.
- Person background isolation using MediaPipe Selfie Segmenter, transparent cutout preview/PNG export, six solid background colours, custom photo backgrounds, and JPEG export.
- Photo-background zoom and position controls.
- Export design that keeps source photographs unchanged.

Do not infer that other tools from the original product vision are implemented.

## Reported test evidence

- Nine JVM tests in `ImageExportRepositoryTest.kt`: reported passing with zero failures/errors.
- One connected Android processor test in `PersonSegmentationProcessorInstrumentedTest.kt`: reported passing on Samsung SM-A266B.
- Real-ESRGAN CPU smoke test: 128×128 RGB input to 512×512 RGB output; recorded example 743 ms.
- Synthetic tiled workflow: 256×192 to 1024×768; six overlapping tiles; recorded example 4,586 ms.
- Synthetic person segmentation fixtures were used for the documented segmentation tests and exports.
- Real-photo segmentation quality was explicitly not validated.
- CPU inference only is reported. Do not claim GPU, NNAPI, NPU, or Vulkan acceleration.

The timings depend on device load and are examples from the historical handoff, not guaranteed benchmarks.

## Model records

See [AI Model Registry](AI_MODEL_REGISTRY.md). The saved handoff records Real-ESRGAN General x4v3 and MediaPipe Selfie Segmenter, their upstream locations, checksums, runtime versions, and license-notice locations. The actual model assets and licence files are not in this documentation-only repository seed yet.

## Important known limitations

- Hair, clothing edges, diverse lighting, multiple people, and complex backgrounds need real-photo segmentation validation.
- Segmentation has basic 3×3 mask softening; advanced manual masks and hair matting are not reported as implemented.
- Native 2× checkpoint, denoising, face restoration, and object removal are unimplemented or unvalidated.
- Memory-pressure/OOM handling needs more work.
- Real-ESRGAN tile seams, edge padding, orientation, thermal behaviour, and near-limit images need continued testing.
- Production signing, full UI regression, privacy policy, and store packaging remain unfinished.
- The last reported aspect-ratio layout adjustment was built and installed, but some slider traversal checks were still outstanding.

## Next steps for the next developer

1. Restore access to the Windows development PC.
2. Inspect `LUMORA_GALLERY_AI_NEW` and confirm that it is the active source of truth.
3. Compare this handoff with the actual files; correct any stale details.
4. Synchronize the real Android source tree into this repository, excluding local build outputs, secrets, signing material, caches, personal photos, and machine-specific configuration.
5. Include the Gradle wrapper and project configuration needed for reproducible builds.
6. Bring over relevant tests and safe test fixtures.
7. Verify upstream model licences and redistribute model binaries only when permitted; otherwise provide documented download/install steps.
8. Build and test on a real Galaxy A26 5G.
9. Update [Implementation Status](IMPLEMENTATION_STATUS.md) and the model registry with current evidence.

## Rules for future updates

- Distinguish implemented, built, installed, runtime-tested, and planned work.
- Do not turn synthetic test results into claims about real-photo quality.
- Do not claim hardware acceleration unless measured and verified.
- Keep source photos unchanged and export to separate files.
- Do not add cloud photo processing, analytics, ads, accounts, or telemetry without an explicit product decision and disclosure.

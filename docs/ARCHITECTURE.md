# LUMORA AI — Architecture Overview

This document describes the intended architecture and the module boundaries reported in the saved project handoff. Exact Gradle modules and source packages must be checked against the real Android source tree before treating this as an implementation map.

## Platform

- Native Android application
- Kotlin
- Jetpack Compose and Material 3
- MVVM-style state separation
- Coroutines / Flow where appropriate
- MediaStore and Android Photo Picker
- DataStore for theme preferences
- ONNX Runtime Android for the recorded super-resolution path
- MediaPipe Tasks Vision for the recorded person-segmentation path

## Architectural boundaries

### Presentation

Owns navigation, screen state, visual components, user input, and progress/error presentation.

Reported screen responsibilities include:

- Photos and Albums
- Full-screen photo viewer
- Theme Studio
- AI Studio
- Editor
- Background isolation
- Settings

### Gallery data

Owns photo and album discovery, permission-aware MediaStore access, Photo Picker import, metadata access, and selection state. Avoid broad storage permissions when narrower Android APIs are sufficient.

### Image processing

Owns image decode limits, orientation handling, tiled processing, mask operations, image compositing, and output encoding. Processing should be bounded and cancellable.

### AI inference

Owns model lifecycle and tensor preparation/execution. Each model adapter should document model version, checksum, tensor shape, expected value range, runtime, and execution backend.

### Export

Owns output file creation and validation. Never overwrite the original image automatically. Use a dedicated output location such as `Pictures/LUMORA` and verify encoded output dimensions and formats.

### Preferences and theme

Owns persisted theme selection and appearance settings. Theme state should be central and all screens should react consistently.

## Reported package map

The saved handoff lists the following Kotlin package paths under:

`app/src/main/java/com/lumora/galleryai/`

| File | Reported responsibility |
|---|---|
| `MainActivity.kt` | Activity entry point |
| `ui/LumoraApp.kt` | Navigation and application state |
| `data/PhotoRepository.kt` | MediaStore gallery data |
| `data/ThemeStore.kt` | Persisted theme settings |
| `data/ImageExportRepository.kt` | JPEG/PNG export, bounded decode, crop/zoom/position geometry |
| `ui/theme/LumoraTheme.kt` | Compose theme |
| `ui/components/GlassSurface.kt` | Glass-inspired surfaces |
| `ui/screens/PhotosScreens.kt` | Photos and Albums |
| `ui/screens/ThemeStudioScreen.kt` | Theme Studio |
| `ui/screens/ToolScreens.kt` | AI Studio, Editor, Settings |
| `ui/screens/BackgroundIsolationScreen.kt` | Subject cutout preview, backgrounds and exports |
| `ui/screens/PhotoViewerScreen.kt` | Full-screen viewer |
| `ai/ModelInstaller.kt` | Model installation |
| `ai/OnnxSmokeTest.kt` | ONNX smoke test |
| `ai/OnnxImageUpscaler.kt` | Real-ESRGAN inference / tiling |
| `ai/SegmentationSmokeTest.kt` | MediaPipe smoke test |
| `ai/PersonSegmentationProcessor.kt` | Segmentation and mask processing |

This is a reported file map, not a confirmation that these exact files exist in this GitHub checkout.

## Data flow: AI enhancement

1. User selects a source image through the gallery or Photo Picker.
2. The app decodes the image with bounded memory use and correct orientation.
3. The enhancement adapter prepares model input tiles.
4. ONNX Runtime performs inference on the recorded CPU backend.
5. Tile results are stitched and converted into an output bitmap.
6. User compares original and enhanced results.
7. Export writes a separate JPEG output.
8. The original remains unchanged.

## Data flow: person isolation

1. User selects an image.
2. The processor bounds decode size and prepares MediaPipe input.
3. ImageSegmenter returns a category mask.
4. The processor converts the mask into subject alpha and softens edges.
5. User previews the transparent cutout.
6. User chooses transparent, solid-colour, or photo background.
7. Export writes PNG or JPEG to a separate output.

## Engineering constraints

- Bound memory use; large bitmap operations can exhaust device RAM.
- Cancel inference and tile loops safely.
- Propagate progress from actual work, not time-based simulated percentages.
- Preserve image orientation.
- Keep preview geometry consistent with final export geometry.
- Separate model download/install from inference.
- Do not claim hardware acceleration without measured backend evidence.
- Keep all photo processing local unless a future network feature is explicitly approved and disclosed.

# LUMORA AI — Roadmap

## Core gallery

- [x] Native Kotlin / Jetpack Compose application.
- [x] MediaStore Pictures grid and date grouping.
- [x] Album list, covers, counts and album detail browsing.
- [x] Viewer with zoom, pan, filmstrip, share, favourites and details.
- [ ] Full interaction audit for every gallery, viewer and overflow action.
- [ ] Complete accessibility and large-font review.

## Liquid-glass experience

- [x] LUMORA-owned palette and shared glass primitives.
- [x] Frosted panels, glass buttons, icon controls and selection chips.
- [x] Floating navigation with animated selected capsule.
- [x] Distinct AI Studio destination.
- [x] Theme Studio under Settings.
- [x] Quick Access reduced to Favourites and Settings.
- [x] One-line Favorite action in the viewer.
- [x] LUMORA launcher foreground icon.
- [ ] Test 120 Hz motion during sustained scrolling and transitions.
- [ ] Complete font scaling, contrast, reduced-motion and landscape QA.

## AI processing

- [x] Real-ESRGAN General x4v3 local CPU/XNNPACK inference.
- [x] Tiled enhancement and progress reporting.
- [x] Foreground WorkManager integration with ongoing notification.
- [x] MediaPipe person segmentation.
- [x] Separate-copy export and original-photo preservation.
- [ ] Verify background completion/notifications end-to-end.
- [ ] Benchmark enhancement latency on repeatable real photos.
- [ ] Strengthen OOM, cancellation, EXIF and thermal tests.
- [ ] Expand real-photo segmentation validation.

## Editor

- [x] Crop presets, rotation and standard adjustment controls.
- [x] Before/after comparison.
- [x] Subject isolation and background composition flows.
- [ ] Full button-by-button editing regression.
- [ ] Validate preview/export geometry for varied aspect ratios.
- [ ] Improve undo/redo history and manual mask refinement.

## Future AI tools

- [ ] Native 2× super-resolution model.
- [ ] Denoising.
- [ ] Face restoration.
- [ ] Object removal / inpainting.
- [ ] Frame-preserving GIF enhancement.

## Release readiness

- [x] Local unit tests and debug APK build.
- [x] Initial install and focused device smoke-check.
- [ ] Fresh public-checkout build.
- [ ] Full functional/accessibility QA.
- [ ] Privacy/data-flow and third-party licence review.
- [ ] Project-wide licence decision.
- [ ] Safe release signing and upgrade test.
- [ ] Store-ready package and screenshots.

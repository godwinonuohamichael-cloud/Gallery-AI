# LUMORA AI — Galaxy A26 Performance Notes

Last updated: 2026-11-23  
Device: Samsung Galaxy A26 5G (SM-A266B), Android API 37, ARM64

## Processing memory profiles

LUMORA has two persistent decode profiles, stored separately from visual theme preferences:

| Profile | Maximum input decode | Intended trade-off |
|---|---:|---|
| Standard (default) | 900,000 pixels | Retains more detail for large sources |
| Low-memory | 450,000 pixels | About half the decoded pixel budget; large sources lose some input detail |

The selected ceiling is passed to the Real-ESRGAN source decoder, MediaPipe segmentation decoder, standard adjusted-JPEG decoder and custom-photo-background decoder. The Real-ESRGAN tile size and overlap are unchanged.

Settings path: Settings → Low-memory processing. The switch persists across force-stop/relaunch. The latest device state was restored to **Off / Standard / 900,000 pixels**.

## Measured A/B on the same synthetic image

Connected Android instrumentation generated one temporary synthetic 1600×1200 person image in app cache. It ran MediaPipe once under Standard, recycled that output, then ran the same image under Low-memory.

| Result | Standard | Low-memory |
|---|---:|---:|
| Decoded dimensions | 1095×821 | 774×580 |
| Decoded pixel count | 898,995 | 448,920 |
| Segmentation elapsed time | 799 ms | 214 ms |

The pixel count fell by approximately **50.1%** in Low-memory mode on this test source. This is a decoded-input pixel measurement, not a measured peak-RAM reduction.

The timing comparison is not an apples-to-apples speed result: Standard ran first and included cold model/runtime initialization; Low-memory ran second after the runtime was warm. Do not claim that Low-memory is faster based on these two timings.

Instrumentation: PersonSegmentationProcessorInstrumentedTest.lowMemoryModeReducesLargeSyntheticDecodeComparedWithStandardMode, passed on SM-A266B. The test creates and deletes its own synthetic PNG; no user photo is used.

## Process / device snapshots

One process snapshot with Model Manager and model validation loaded showed:
- PSS: 206,206 KB (about 201 MiB)
- RSS: 295,178 KB (about 288 MiB)
- Native heap PSS: 29,704 KB
- Dalvik heap PSS: 9,749 KB
- Graphics PSS: 18,910 KB
- GPU cache: about 2.30 MiB
- Estimated graphic buffers: about 39.78 MiB

These figures describe one point in time; they are not peak memory and were not captured as a controlled Standard-versus-Low-memory comparison.

Post-test thermal snapshot:
- Android thermal status: 0 (normal)
- Application processor: 44.9 °C
- Power amplifier: 41.5 °C
- Battery: 33.5 °C
- Skin: 37.1 °C
- USB power connected

This is one post-test sample, not a sustained thermal stress test or maximum-temperature guarantee.

## UI rendering diagnostics

A Model Manager opening sample recorded 18 frames and 8 janky frames (44.44%), with a reported 950 ms tail. That sample included initial navigation/startup and is not a steady-state scroll benchmark.

A second gfxinfo reset sample recorded zero frames, making its percentiles invalid. There is currently **no valid steady-state scrolling benchmark** for Photos, Albums, Studio or Model Manager.

## Runtime / accelerator status

- Real-ESRGAN ONNX Runtime inference: CPU execution provider.
- MediaPipe Tasks Vision segmentation: CPU IMAGE mode.
- Android UI renderer reports Skia/OpenGL for drawing the interface; this does **not** mean AI inference uses the GPU.
- No Vulkan, NNAPI, GPU or NPU model execution is implemented or claimed.
- Glass surfaces are translucent gradients/layers, not true live backdrop blur.

## Remaining performance qualification

1. Measure peak PSS/RSS and bitmap allocations during 4× upscale in Standard and Low-memory using the same large synthetic inputs.
2. Run a sustained multi-image processing sequence with thermal samples before/during/after; test cancellation and memory-pressure recovery.
3. Capture a steady-state frame benchmark after warm-up with enough frames; separate startup/navigation from scroll performance.
4. Verify reduced-motion settings actually suppress/shorten animations in the relevant routes.
5. Evaluate real photos only with authorized user examples; synthetic geometry tests do not prove general photo quality.

 
## 2026-11-23 — Segmentation temporary-buffer memory reduction

- Refactored PersonSegmentationProcessor.kt to hold the category-derived alpha mask and smoothed alpha mask as ByteArray rather than IntArray (8-bit alpha is sufficient).
- Replaced the full-image sourcePixels IntArray plus one-shot Bitmap.createBitmap(sourcePixels, ...) with row-wise composition: one IntArray(width) row is read from the source, alpha is applied, and that row is written into the output bitmap.
- Mask polarity (0=person, 255=background, inverted to alpha), 3×3 smoothing, subject-coverage calculation, cancellation checks, output dimensions and transparent PNG behavior are unchanged.
- Estimated temporary array storage at the Standard 900,000-pixel ceiling:
  - Previous: alphaMask + smoothedAlpha + sourcePixels = three IntArray buffers = 12 bytes/pixel (about 10.8 MB at 900,000 pixels).
  - New: two ByteArray masks = 2 bytes/pixel, plus one IntArray row (4×decoded width). At the A26 1095-pixel Standard width this is about 1.80 MB total temporary array storage.
  - Calculated temporary-buffer reduction is about 83%. This is an array-size calculation, not a measured peak PSS/RSS reduction; source/output bitmaps and MediaPipe runtime allocations are additional.
- Build after refactor: BUILD SUCCESSFUL; all **51 JVM tests passed**, 0 skipped/failures/errors. Build also assembled debug and AndroidTest APKs.
- Connected A26 Standard-vs-Low-memory segmentation A/B test passed after this refactor. Same generated 1600×1200 synthetic source:
  - Standard: 1095×821 = 898,995 pixels, 1,037 ms.
  - Low-memory: 774×580 = 448,920 pixels, 96 ms.
  - Timing comparison remains non-controlled/cold-versus-warm; do not claim speedup. Pixel budgets and output generation passed.
- Latest debug APK reinstalled on SM-A266B and MainActivity launched. Current Low-memory switch is expected to remain Standard/Off from the persisted settings check; no app data was cleared by the incremental install.
- Remaining: controlled peak memory/PSS comparison, sustained thermal run, forced cancellation and low-memory recovery tests, valid UI frame benchmark, reduced-motion audit and API29 deletion runtime test.

 
## 2026-11-23 — Segmentation/editor bitmap lifetime cleanup

- PersonSegmentationProcessor now uses ByteArray for the source alpha mask and smoothed alpha mask. It composes the output Bitmap row-by-row with one IntArray(width) instead of allocating a third full-image IntArray of source pixels.
- At the Standard decode cap, the previous three full-image IntArray buffers represented about 10.8 MB of temporary pixel arrays. The new two ByteArray masks plus one row buffer are about 1.8 MB for the A26 1095-pixel-wide decoded frame. This is an estimated temporary-array reduction of roughly 83%, not a measured peak PSS/RSS reduction. Source/output bitmaps and MediaPipe runtime memory remain additional.
- Standard editor rotation now recycles the decoded source immediately after the rotated bitmap is created. Temporary rotated/edited bitmaps are protected by a broader try/finally, including failures during crop setup.
- Build after cleanup: BUILD SUCCESSFUL; 51 JVM tests passed, 0 skipped/failures/errors. Debug APK was reinstalled and MainActivity launched on the A26.
- The A26 low-memory Standard-vs-Low-memory MediaPipe instrumentation test was rerun after the segmentation buffer change and passed. Latest log: Standard 1095×821 = 898,995 px in 1,037 ms; Low-memory 774×580 = 448,920 px in 96 ms. Timing remains cold-versus-warm and is not a speed claim.
- Current A26 processing profile remains Standard/Off (900,000-pixel ceiling). No personal photo was used in the memory tests.
- Remaining: controlled peak PSS/RSS comparison; upscale memory A/B; sustained thermal tests; forced-cancellation/memory-pressure recovery; valid steady-state UI frame benchmark; API29 delete runtime test; TalkBack/landscape/large-font and release QA.

[executed on device: Glory_Uju (c6f6f27d-73fa-4090-a1c6-56ac283418b3)]
# LUMORA AI — AI Model Registry

This registry records model provenance from the saved LUMORA handoff dated 23 November 2026. Model files and licence copies are not included in the current GitHub documentation seed. Confirm all URLs, versions, checksums, terms, and redistribution permissions before release.

## 1. Real-ESRGAN General x4v3

| Field | Recorded value |
|---|---|
| Model | Real-ESRGAN General x4v3 |
| Function | Single-image 4× super-resolution |
| Export | Qualcomm AI Hub ONNX float export |
| Upstream archive | https://qaihub-public-assets.s3.us-west-2.amazonaws.com/qai-hub-models/models/real_esrgan_general_x4v3/releases/v0.67.0/real_esrgan_general_x4v3-onnx-float.zip |
| ONNX Runtime Android | 1.30.0 |
| Input tensor | RGB float NCHW `[1,3,128,128]` |
| Output tensor | RGB float NCHW `[1,3,512,512]` |
| Archive SHA-256 | `4f3619c89eb0727ff9170b977578d160fa4d696680a0cac4c7f870b52973033b` |
| ONNX graph SHA-256 | `ca44c913c9669c5e656d25bc900da6856e828b98422c17f31ddec69d99b331a0` |
| External weights SHA-256 | `512d0ec9940c2e9d85d27f2952f12a0b77b7841dc22df4ce9f3ea458bc98f37f` |
| Licence recorded in handoff | BSD-3-Clause |
| Licence notice location in original project | `licenses/REAL_ESRGAN_LICENSE.txt` |
| Reported backend | CPU |
| Reported device smoke test | 128×128 RGB → 512×512 RGB; example 743 ms |

### Important limitations

- This is a **4× model**, not a native 2× checkpoint.
- Tiled workflow testing is documented with synthetic input. Continue testing natural photographs, tile seams, padding, orientation, memory, thermals, and large dimensions.
- No GPU, NNAPI, NPU, or Vulkan acceleration is claimed.
- The model asset and licence copy must be synchronized from the original project, and the exact licence/notice requirements must be rechecked before redistribution.

## 2. MediaPipe Selfie Segmenter

| Field | Recorded value |
|---|---|
| Model | MediaPipe Selfie Segmenter float16 |
| Function | Person/background segmentation |
| Upstream model URL | https://storage.googleapis.com/mediapipe-models/image_segmenter/selfie_segmenter/float16/latest/selfie_segmenter.tflite |
| Original project asset path | `app/src/main/assets/models/selfie_segmenter.tflite` |
| Recorded asset size | 249,537 bytes |
| SHA-256 | `191ac9529ae506ee0beefa6b2c945a172dab9d07d1e802a290a4e4038226658b` |
| Runtime dependency | `com.google.mediapipe:tasks-vision:1.2.3` |
| Licence recorded in handoff | MediaPipe licence |
| Licence notice location in original project | `licenses/MEDIAPIPE_LICENSE.txt` |
| Reported inference | MediaPipe ImageSegmenter IMAGE mode, CPU |
| Reported category mapping | 0 = person; 255 = background (must be rechecked if model changes) |

### Important limitations

- Recorded segmentation and background replacement QA used synthetic fixtures.
- Hair, clothing edges, varied skin tones, multiple people, lighting, and complex backgrounds have not been validated in the saved handoff.
- Current reported mask softening is basic 3×3 processing; advanced hair matting and manual masks are not established.

## 3. Model installation and repository policy

- Prefer upstream model sources and explicit versioned releases.
- Verify downloaded bytes against a trusted SHA-256 checksum.
- Preserve upstream model licence and required notices.
- Do not commit large binary model assets until their redistribution terms and repository size implications are checked.
- If redistribution is not permitted or appropriate, add a documented user-approved model download/install step instead.
- Never include unverified model files from unofficial mirrors.
- Keep model metadata (name, version, source, checksum, licence, input/output format, runtime, backend, and validation status) with every model.
- Do not mark a model as available merely because its name appears in the UI.

## 4. Not yet registered as available

The following product ideas are not recorded as implemented and validated models:

- Native 2× super-resolution checkpoint
- AI denoising
- Face restoration
- Object removal / inpainting
- GIF frame processing

Do not add fabricated model URLs, checksums, or licence claims for these features.

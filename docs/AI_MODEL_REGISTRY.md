# LUMORA AI — AI Model Registry

Registry values are reproduced from the local project model record and verified asset metadata. Recheck upstream availability, exact terms, and hashes before a release.

## 1. Real-ESRGAN General x4v3

| Field | Recorded value |
|---|---|
| Model | Real-ESRGAN General x4v3 |
| Purpose | Single-image 4× super-resolution |
| Export | Qualcomm AI Hub ONNX float export |
| Upstream archive | https://qaihub-public-assets.s3.us-west-2.amazonaws.com/qai-hub-models/models/real_esrgan_general_x4v3/releases/v0.67.0/real_esrgan_general_x4v3-onnx-float.zip |
| Runtime | ONNX Runtime Android 1.30.0 |
| Input tensor | RGB float NCHW `[1,3,128,128]` |
| Output tensor | RGB float NCHW `[1,3,512,512]` |
| Archive SHA-256 | `4f3619c89eb0727ff9170b977578d160fa4d696680a0cac4c7f870b52973033b` |
| ONNX graph SHA-256 | `ca44c913c9669c5e656d25bc900da6856e828b98422c17f31ddec69d99b331a0` |
| External weights SHA-256 | `512d0ec9940c2e9d85d27f2952f12a0b77b7841dc22df4ce9f3ea458bc98f37f` |
| Archive model license recorded locally | BSD-3-Clause |
| Notice in repository | `licenses/REAL_ESRGAN_LICENSE.txt` |
| Reported backend | CPU |

The ONNX graph is committed under `app/src/main/assets/models/`. The paired external `.data` weight file is not committed; run `python tools/restore_model_assets.py` to download the versioned archive and verify the archive, graph and weights hashes before extraction.

The local project records an A26 CPU smoke test (128×128 RGB to 512×512 RGB; example 743 ms) and a synthetic tiled workflow (256×192 to 1024×768; six overlapping tiles; example 4,586 ms). Timings depend on device load and are not guarantees.

**Limitations:** this is a 4× model, not a native 2× checkpoint. A requested 2× output is resampled from the 4× inference result. No GPU, NNAPI, NPU or Vulkan acceleration is claimed.

## 2. MediaPipe Selfie Segmenter

| Field | Recorded value |
|---|---|
| Model | MediaPipe Selfie Segmenter float16 |
| Purpose | Person/background segmentation |
| Upstream model | https://storage.googleapis.com/mediapipe-models/image_segmenter/selfie_segmenter/float16/latest/selfie_segmenter.tflite |
| Runtime dependency | `com.google.mediapipe:tasks-vision:1.2.3` |
| Asset | `app/src/main/assets/models/selfie_segmenter.tflite` |
| Asset size | 249,537 bytes |
| SHA-256 | `191ac9529ae506ee0beefa6b2c945a172dab9d07d1e802a290a4e4038226658b` |
| Licence notice | `licenses/MEDIAPIPE_LICENSE.txt` (Apache License 2.0) |
| Reported backend | CPU |

The historical processor record reports category 0 as person and 255 as background. Recheck category interpretation if the model asset changes.

**Limitations:** the saved segmentation tests primarily use synthetic fixtures. Hair, clothing edges, diverse lighting, multiple people, and complex real-photo backgrounds have not been fully validated.

## 3. Model handling policy

- Download only from recorded upstream sources over HTTPS.
- Verify checksums before writing a file to the app's asset directory.
- Preserve relevant copyright, licence, and attribution notices.
- Do not bundle a model unless its redistribution terms and repository size are understood.
- Do not add unverified models or unofficial mirrors.
- Record the execution backend accurately; do not infer GPU/NPU support from device capabilities alone.

## 4. Not available as validated models

The following features are product roadmap items, not validated models in this registry:

- Native 2× super-resolution checkpoint
- AI denoising
- Face restoration
- Object removal / inpainting
- Frame-preserving GIF enhancement

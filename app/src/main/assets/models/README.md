# Local model assets

The model files in this directory are used for on-device inference.

- `real_esrgan_general_x4v3.onnx` — Qualcomm AI Hub ONNX float export.
- `real_esrgan_general_x4v3.data` — external weights paired with the ONNX graph. This file is not stored in the public repository.
- `selfie_segmenter.tflite` — MediaPipe Selfie Segmenter model.

After cloning, restore the paired Real-ESRGAN graph/weights from the recorded upstream archive:

```powershell
python tools/restore_model_assets.py
```

The script verifies the archive SHA-256 and both extracted file hashes before writing the files. See [AI Model Registry](../../../../../docs/AI_MODEL_REGISTRY.md) for source and licence notes.

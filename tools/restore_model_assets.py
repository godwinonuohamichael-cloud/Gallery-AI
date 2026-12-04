#!/usr/bin/env python3
"""Restore the licensed Real-ESRGAN x4v3 ONNX graph and external weights.

The archive is fetched from the recorded Qualcomm AI Hub public asset URL.
No photographs are uploaded and no inference service is contacted.
"""

from __future__ import annotations

import hashlib
import io
import os
import sys
import urllib.request
import zipfile
from pathlib import Path

ARCHIVE_URL = (
    "https://qaihub-public-assets.s3.us-west-2.amazonaws.com/"
    "qai-hub-models/models/real_esrgan_general_x4v3/releases/v0.67.0/"
    "real_esrgan_general_x4v3-onnx-float.zip"
)
EXPECTED_ARCHIVE_SHA256 = (
    "4f3619c89eb0727ff9170b977578d160fa4d696680a0cac4c7f870b52973033b"
)
EXPECTED_FILES = {
    "real_esrgan_general_x4v3.onnx": (
        "ca44c913c9669c5e656d25bc900da6856e828b98422c17f31ddec69d99b331a0"
    ),
    "real_esrgan_general_x4v3.data": (
        "512d0ec9940c2e9d85d27f2952f12a0b77b7841dc22df4ce9f3ea458bc98f37f"
    ),
}
ASSET_DIR = (
    Path(__file__).resolve().parents[1]
    / "app"
    / "src"
    / "main"
    / "assets"
    / "models"
)


def sha256_bytes(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def main() -> int:
    ASSET_DIR.mkdir(parents=True, exist_ok=True)
    request = urllib.request.Request(
        ARCHIVE_URL,
        headers={"User-Agent": "LUMORA-AI-model-asset-restore/1.0"},
    )

    print("Downloading the versioned Real-ESRGAN model archive...")
    try:
        with urllib.request.urlopen(request, timeout=60) as response:
            archive_bytes = response.read()
    except Exception as exc:
        print(f"Download failed: {exc}", file=sys.stderr)
        return 1

    archive_hash = sha256_bytes(archive_bytes)
    if archive_hash != EXPECTED_ARCHIVE_SHA256:
        print(
            "Archive checksum mismatch; refusing to extract.
"
            f"Expected: {EXPECTED_ARCHIVE_SHA256}
"
            f"Received: {archive_hash}",
            file=sys.stderr,
        )
        return 2

    try:
        with zipfile.ZipFile(io.BytesIO(archive_bytes)) as archive:
            by_name = {Path(name).name: name for name in archive.namelist()}
            extracted: dict[str, bytes] = {}
            for filename, expected_hash in EXPECTED_FILES.items():
                member = by_name.get(filename)
                if member is None:
                    raise FileNotFoundError(
                        f"Expected model file not found in archive: {filename}"
                    )
                data = archive.read(member)
                actual_hash = sha256_bytes(data)
                if actual_hash != expected_hash:
                    raise ValueError(
                        f"Checksum mismatch for {filename}: {actual_hash}"
                    )
                extracted[filename] = data
    except Exception as exc:
        print(f"Archive validation failed: {exc}", file=sys.stderr)
        return 3

    # Write only after every extracted file passes verification.
    for filename, data in extracted.items():
        destination = ASSET_DIR / filename
        temp_path = destination.with_suffix(destination.suffix + ".partial")
        temp_path.write_bytes(data)
        os.replace(temp_path, destination)
        print(f"Verified and restored: {destination}")

    print("Model assets restored successfully.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

# Repository Sync Notes

## Current repository state

The public repository contains the LUMORA-native Kotlin/Jetpack Compose application, resources, tests, Gradle configuration/wrapper, model metadata, third-party notices and development documentation.

The current UI uses LUMORA-owned components and resources. The repository excludes generated build output, local machine configuration, personal media and signing material.

## Model assets

The ONNX graph and MediaPipe TFLite model are committed. The Real-ESRGAN external `.data` weights file is restored from a versioned upstream archive:

```powershell
python tools/restore_model_assets.py
```

The script verifies archive and extracted hashes before writing model assets. See [AI Model Registry](AI_MODEL_REGISTRY.md).

## Local verification

On 4 December 2026 the local Windows project completed `:app:testDebugUnitTest` and `:app:assembleDebug` successfully. Eight test reports total 51 passed, with zero failures, errors or skipped tests.

The debug APK was installed over the existing app on the target handset. Pictures, Albums, album detail, Studio, Quick Access, viewer, Settings and Theme Studio were smoke-tested. A full button-by-button and processing regression remains open.

## Fresh checkout

A separate clean-clone build has not yet been recorded. After cloning, restore the external weights and run:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug --no-daemon
```

Record the result and missing prerequisites before calling the checkout reproducible.

## Repository exclusions

Keep local SDK paths, signing files, credentials, Gradle caches, build directories, debug APK/AAB outputs, personal photographs, private screenshots, device serials, private IP addresses and unverified model assets out of the repository.

## Release discipline

Keep implementation, build, install, device smoke-test and complete QA claims separate. Record only measured device benchmarks. Do not describe synthetic test fixtures as real-photo quality evidence.

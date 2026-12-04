# Repository Sync Notes

**Source snapshot checked:** 4 December 2026  
**Source project:** LUMORA AI Android project from the user's Windows development environment  
**Repository branch:** `main`

## What was synchronized

- Kotlin application source under `app/src/main/java/`, including LUMORA UI/data/AI classes and LUMORA-written compatibility adapter classes.
- `AndroidManifest.xml` and the five LUMORA-owned Android resource files.
- Unit tests under `app/src/test/`.
- Connected Android tests under `app/src/androidTest/`.
- Gradle build files, wrapper scripts, wrapper properties, and the Gradle wrapper JAR.
- Real-ESRGAN ONNX graph, MediaPipe TFLite model, and relevant third-party license notices.
- Selected Java synthetic-fixture generators and image-output verification utilities.
- Documentation covering architecture, UI, implementation state, AI model provenance, roadmap, and project handoff.

## Deliberately excluded

The original project contains a substantial Samsung Gallery resource import:

- Approximately 4,487 Android resource files with the `sgr_` namespace.
- Samsung Gallery assets under `app/src/main/assets/sgr_samsung_gallery/`.
- The original Samsung Gallery reference APK and decoded analysis tree under `reference/samsung-gallery/`.
- Device captures and Samsung-reference screenshots in the local documentation folder.

The local migration notes describe these files as copied from a decoded Samsung Gallery APK and used by live LUMORA layouts, selectors, palettes, animations, and dimensions. The bundled Samsung NOTICE file lists licenses for certain open-source components; it does not, by itself, establish that the entire Samsung Gallery resource pack or APK is licensed for public redistribution. They were therefore not committed.

LUMORA-written compatibility view classes that adapt Samsung XML class names are included as code. They are not the Samsung Gallery application implementation.

## Build limitation

Several current Kotlin/XML UI integrations refer to the omitted `sgr_*` resource IDs and Samsung-derived layouts. Therefore:

- The source snapshot is useful for review and ongoing development.
- The repository is not yet a clean, independently buildable Android checkout.
- Do not remove the ignore/exclusion safeguards or upload the Samsung resource pack to make CI green.
- The next engineering task is to replace each live Samsung-derived resource dependency with an original LUMORA layout, drawable, dimension, animation, or Compose component, then run a clean build and device QA.

## External model data

The Real-ESRGAN ONNX graph and MediaPipe TFLite model are included. The paired Real-ESRGAN external weight data file is omitted from Git because the Desktop Commander transfer limit truncated the binary payload. Run `python tools/restore_model_assets.py` to download the upstream versioned archive and verify the archive, graph, and weights hashes before extracting the expected files.

## Files excluded for privacy and repository hygiene

- `local.properties`, local Android SDK paths, signing files, credentials, and environment secrets.
- `.gradle/`, `.kotlin/`, all `build/` folders, generated APK/AAB files, logs, and temporary files.
- Personal media, phone screenshots, UI dumps, and any screenshots that include device photos or private information.
- The local phone MCP endpoint, ADB serial, and Windows machine-specific configuration.

## Required follow-up

1. Replace remaining Samsung resource references with original LUMORA equivalents.
2. Restore Real-ESRGAN external weights using the verified script.
3. Run `gradlew.bat :app:testDebugUnitTest :app:assembleDebug --no-daemon` from a clean checkout.
4. Install and test on the Galaxy A26 5G; record exact test dates and separate synthetic-fixture checks from real-photo quality.
5. Review all third-party licenses and choose a project-wide license before describing the repository as open source.

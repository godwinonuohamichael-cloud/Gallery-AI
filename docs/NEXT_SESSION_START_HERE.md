# LUMORA AI — Next Session Start Here

Last updated: 4 December 2026

## Current project state
- Native Android project: Kotlin, Jetpack Compose and Material 3.
- Aceternity liquid-glass app-chrome concept adapted into original native Compose components. Do not add the React/TypeScript/Tailwind registry files to this Android project.
- Samsung Gallery UI/resources/adapters have been removed from app source. LUMORA owns the palette, ambient backdrop, frosted panels, controls, bottom navigation, grids, viewer and editor crop guides.
- AI processing and model assets remain separate from the presentation redesign.

## Latest local verification
- Command: `:app:testDebugUnitTest :app:assembleDebug`
- Result: BUILD SUCCESSFUL.
- JVM tests: 51 passed, 0 failures, 0 errors, 0 skipped.
- Debug APK: `app/build/outputs/apk/debug/app-debug.apk`.
- This local build is verified. Fresh install and visual/interaction QA on the Galaxy A26 after the redesign are not yet complete.

## Frosted-glass boundary
Current glass effects use translucent gradient layers, specular borders, ambient colour lighting and shadows. Theme Studio's glass/frost controls adjust those values. Live backdrop blur, SVG displacement/refraction and optical distortion are not enabled. Keep photos and thumbnails unobscured and use a low-cost fallback for the A26.

## Next work
1. Install the current debug APK on the Galaxy A26 and inspect all four destinations plus Studio and Settings.
2. Test grid loading, date grouping, long-press multi-select, share/delete flows, album opening and menu callbacks.
3. Test viewer pinch zoom/pan, tap controls, filmstrip navigation, favourites persistence, details and edit callback.
4. Test crop preview, adjustment sliders, export, AI enhancement and background isolation actions.
5. Test Theme Studio persistence, dark/light appearance, contrast, font scaling and predictive Back.
6. Record actual device results. Do not mark visual/device validation complete based only on a successful Gradle build.

## Repository hygiene
- Never commit SDK absolute paths, device serials, private IPs/endpoints, user photos, signing keys, build outputs or unlicensed reference assets.
- Restore the excluded Real-ESRGAN external weight-data file with `python tools/restore_model_assets.py` before model runtime validation on a fresh clone.

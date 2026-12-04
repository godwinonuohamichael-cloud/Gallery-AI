> Public handoff copy of the original user requirements. Local machine paths and private network details have been omitted.

# MASTER DEVELOPMENT PROMPT — LUMORA AI
## Build a premium, fully customizable, offline-first Android AI photography and gallery application from scratch

You are acting as a senior Android software architect, Kotlin engineer, AI/ML engineer, UI/UX designer, graphics engineer, performance engineer and QA specialist.

Your responsibility is to independently design, develop, test, optimize and deliver a complete Android application called **LUMORA AI**.

You have authorized access to my Windows development computer through Remote Desktop Commander.

Use this access to inspect the computer, create the project, write source code, install appropriate dependencies, execute commands, troubleshoot problems, build the application, and test the final product.

This is a genuine software development assignment, not a concept design or demonstration.

I want a beautiful, reliable Android application with genuine AI image processing, a sophisticated Samsung Gallery-inspired user experience, extensive theme customization and a futuristic Liquid Glass design language.

The application should feel like a premium commercial product.

---

# 1. PRODUCT VISION AND BRAND IDENTITY

## Product name

**LUMORA AI**

Brand personality:
- Premium.
- Modern.
- Intelligent.
- Minimalist.
- Futuristic.
- Elegant.
- Photography-focused.

Suggested brand tagline:

**SEE MORE. RESTORE MORE.**

LUMORA should be more than an image upscaler. It should become a complete AI-powered photography and gallery ecosystem.

The application combines:

1. A beautiful personal photo gallery.
2. A professional photo editor.
3. A genuine local AI enhancement engine.
4. Advanced AI image restoration.
5. Intelligent background and object editing.
6. An extensive customizable interface.
7. A modern photography experience.

The most important technical requirement is that image processing happens locally on the Android device.

Photographs must not be uploaded to cloud AI services.

Users should be able to use the application's installed AI features offline.

Do not sacrifice actual functionality or processing quality for visual appearance.

## Brand and application details

Application name: LUMORA AI

Project folder:

`[LOCAL_LUMORA_PROJECT_DIRECTORY]`

Android application ID:

`com.lumora.galleryai`

Primary target:

Samsung Galaxy A26 5G.

Do not overwrite, modify or reuse the previous `JAX_AI_ENHANCER` project. This is an entirely new application.

Do not create the application under the previous JAX identity.

---

# 2. DEVELOPMENT ENVIRONMENT AND COMPUTER ACCESS

My development computer is running Windows.

Use Remote Desktop Commander to inspect the development environment before creating the project.

Check:

1. Connected computer identity.
2. Windows version.
3. Installed Java and JDK versions.
4. Android Studio availability.
5. Android SDK availability.
6. Gradle installation and compatibility.
7. Kotlin tooling.
8. Available development storage.
9. Available memory and system resources.
10. Android emulators and connected physical Android devices.

Verify the installed tools instead of assuming they exist.

Choose compatible versions of the technologies based on the actual environment.

Do not unnecessarily reinstall functioning development tools.

Do not inspect unrelated personal files.

Do not delete existing projects.

Keep all new project files inside the designated LUMORA directory unless an appropriate shared SDK or development-tool directory is required.

---

# 3. ANDROID TECHNOLOGY AND ARCHITECTURE

Build a native Android application.

Preferred technologies:

- Kotlin.
- Jetpack Compose.
- Material 3.
- Android Studio.
- MVVM architecture.
- Kotlin Coroutines.
- StateFlow and Flow.
- Android Photo Picker.
- Storage Access Framework.
- MediaStore.
- Room or DataStore where appropriate.

Evaluate the most suitable local AI inference technology.

Candidates include:

- NCNN.
- Vulkan acceleration.
- ONNX Runtime Mobile.
- Android NNAPI.
- Other compatible on-device inference frameworks.

Choose based on real support for the models, Android versions, available hardware, supported operations, licensing and performance.

Do not choose technologies simply because they sound impressive.

Create a modular architecture with clear separation between:

- Application UI.
- Navigation.
- Gallery data.
- Image decoding.
- Image editing.
- Image processing.
- AI inference.
- Model management.
- Image export.
- Processing history.
- Theme customization.
- User settings.

Use reusable components and well-defined interfaces.

Avoid a monolithic MainActivity containing the entire application.

The project must be maintainable and expandable.

---

# 4. THE VISUAL DIRECTION — THE MOST IMPORTANT UI REQUIREMENT

This section is extremely important.

I want LUMORA to have a sophisticated interface inspired by the user experience of **Samsung Gallery and Samsung One UI**, combined with the modern visual qualities of Liquid Glass and Frosted Glass interfaces.

I want the application to feel familiar, polished and easy to use, while having a distinctive futuristic identity.

Do not create a generic Material Design demonstration.

Do not create an ordinary gallery with a few gradient buttons.

Study the interaction patterns and visual organization of Samsung Gallery as design inspiration.

Reproduce the quality of its navigation, visual hierarchy, gallery organization, image viewing and editing workflow, while creating original LUMORA components, layouts, icons and artwork.

Do not copy proprietary Samsung assets, logos or claim that LUMORA is an official Samsung product.

## A. Samsung Gallery-inspired design language

The application should incorporate:

- Clean, spacious layouts.
- Rounded corners.
- Sophisticated bottom navigation.
- Large but carefully organized image previews.
- Elegant album grids.
- Modern top app bars.
- Well-designed bottom sheets.
- Contextual action toolbars.
- Smooth transitions between gallery, album and photograph views.
- Clear typography.
- Consistent iconography.
- Natural touch interactions.
- Controls positioned comfortably for one-handed use.

The gallery must be designed around the photographs rather than the controls.

Images should receive visual priority.

Use appropriately sized thumbnails and responsive image grids.

The application should feel like something that could naturally exist on a premium Samsung Galaxy device.

## B. Liquid Glass design language

Incorporate a premium Liquid Glass visual identity.

I want elegant glass surfaces that create a sense of depth.

Use visual techniques such as:

- Translucent surfaces.
- Background blur where supported.
- Frosted glass panels.
- Subtle specular highlights.
- Fine illuminated borders.
- Soft light reflections.
- Layered gradients.
- Subtle transparency.
- Depth through elevation and shadows.
- Carefully controlled light diffusion.
- Smooth rounded glass surfaces.

Glass should respond naturally to the content behind it.

Do not make every part of the application transparent.

Use Liquid Glass selectively for:

- Floating navigation controls.
- Image editing toolbars.
- Contextual floating buttons.
- Bottom sheets.
- Quick action panels.
- Image information overlays.
- Theme previews.
- Dialogs.
- Selected tool panels.
- Floating action controls.

The photographs should remain clear and visually dominant.

Avoid excessive blur, strong neon effects, distracting outlines and overly reflective surfaces.

The interface must look expensive, not overloaded.

## C. Frosted Glass effects

Implement sophisticated frosted-glass components.

Examples:

1. A floating navigation bar with a blurred background.
2. A translucent image-editing toolbar.
3. Frosted contextual action panels.
4. A floating settings panel.
5. Elegant bottom sheets over gallery content.
6. Glass-like notification and status panels.
7. Frosted selection controls.

Where the Android version and graphics stack permit real background blur, implement and test it.

Do not assume that applying a normal blur modifier to a component automatically creates true backdrop blur.

Use an appropriate Android graphics approach, such as RenderEffect or another verified implementation.

When true backdrop blur is unavailable or too expensive, implement a visually consistent fallback using translucent surfaces, gradients, borders and subtle highlights.

The fallback must look intentional rather than broken.

## D. Interface quality

Pay attention to:

- Pixel-perfect spacing.
- Consistent corner radii.
- Grid alignment.
- Typography hierarchy.
- Button sizes.
- Touch target sizes.
- Animation timing.
- Icon alignment.
- Image cropping.
- Text contrast.
- Screen transitions.
- Empty states.
- Loading states.
- Error states.

Do not use random spacing or inconsistent component styling.

Create a proper centralized design system.

---

# 5. FULL CUSTOMIZABLE THEME ENGINE

This is another major feature.

I do not want users restricted to one dark or light theme.

LUMORA must have a dedicated **Theme Studio** that allows users to customize the appearance of the entire application.

Theme changes should update the interface consistently across all screens.

The selected theme must persist after restarting the application.

## A. Built-in theme presets

Include several beautifully designed presets.

Suggested presets:

1. LUMORA Signature — the default brand appearance.
2. Midnight — sophisticated dark surfaces.
3. Obsidian — deep black, minimal interface.
4. Aurora — elegant blue and purple lighting.
5. Arctic Glass — cool, translucent frosted surfaces.
6. Silver Mist — bright, clean photography interface.
7. Warm Sand — warm neutral appearance.
8. Pure Light — minimal light appearance.

These themes must be genuinely different in appearance.

Do not simply change the background color while leaving everything else identical.

## B. Theme customization controls

Allow users to customize:

- Primary accent color.
- Secondary accent color.
- Background color.
- Surface colors.
- Navigation appearance.
- Toolbar appearance.
- Text colors.
- Icon colors.
- Border appearance.
- Corner radius.
- Shadow intensity.
- Surface transparency.
- Glass intensity.
- Background blur strength.
- Highlight intensity.
- Animation intensity.

Include controls for customizing the amount of Liquid Glass.

For example:

- Classic solid surfaces.
- Subtle frosted surfaces.
- Balanced Liquid Glass.
- Enhanced Liquid Glass.

These settings must have visible effects on the application.

Do not provide decorative sliders that do not change anything.

## C. Theme customization experience

Create a dedicated Theme Studio.

The user should be able to:

1. Open the Theme Studio.
2. Select a preset theme.
3. Customize its colors.
4. Adjust glass effects.
5. Adjust transparency and blur.
6. Preview the changes immediately.
7. Apply the theme.
8. Save a custom theme.
9. Rename a custom theme.
10. Restore default settings.
11. Switch between saved themes.

Use live theme previews.

Changes should be reflected immediately without requiring the user to restart the application.

Support both light and dark appearance.

Include a system-default appearance option.

## D. Custom theme persistence

Use DataStore or an appropriate persistent storage solution.

Save:
- Selected theme.
- Custom color values.
- Glass settings.
- Transparency settings.
- Blur preferences.
- Animation preferences.
- Other user-selected appearance preferences.

Theme configuration must be centrally managed so that all application components respond consistently.

## E. Performance and accessibility

Customizable glass effects must not destroy performance.

Provide sensible settings for lower-powered devices.

For example, users should be able to reduce or disable expensive background blur and animations.

Maintain text readability against glass surfaces.

Never allow transparency or color customization to make important buttons, labels or controls unreadable.

Support appropriate accessibility contrast.

---

# 6. MAIN APPLICATION STRUCTURE

The application should have a polished navigation structure inspired by Samsung Gallery.

Suggested main destinations:

1. Photos.
2. Albums.
3. AI Studio.
4. Editing Studio.
5. Settings.

History and Theme Studio can be accessible through suitable navigation items or contextual entry points.

The exact navigation structure can be improved during implementation if a better mobile experience is identified.

## A. Photos screen

This is the primary gallery experience.

It should display:

- Recent photographs.
- A responsive image grid.
- Date grouping.
- Media selection.
- Multi-select actions.
- Image information.
- Search and filtering where supported.
- Sorting options.
- Quick access to editing.

Implement thoughtful empty states when the user has no accessible images.

Do not request broad storage access unnecessarily.

Use Android's supported photo access APIs.

## B. Albums screen

Create an elegant album browser.

Display:
- Album covers.
- Album names.
- Photo counts.
- Recently added albums.
- User-accessible local image collections.

Implement appropriate album navigation and image selection.

## C. Full-screen photo viewer

When a user taps a photograph, open a beautiful full-screen image viewer.

Include:
- Immersive image display.
- Pinch-to-zoom.
- Panning.
- Smooth image transitions.
- Image information.
- Share.
- Edit.
- Enhance.
- Delete where permission allows.
- Save or export actions.

Use contextual controls that can be shown or hidden without obstructing the photograph.

## D. AI Studio

Create a dedicated area for AI-powered image tools.

Show available features and model installation status.

Clearly distinguish between fully available features and features that require a model download.

## E. Editing Studio

Provide a professional editing experience with an image-first layout.

Keep the main photograph visible.

Use clean bottom toolbars, contextual panels and glass surfaces.

## F. Settings

Include:

- Theme Studio.
- AI model management.
- Processing preferences.
- Export settings.
- Privacy settings.
- Gallery settings.
- Application information.
- Diagnostic information where appropriate.

---

# 7. CORE LOCAL AI IMAGE ENHANCEMENT ENGINE

This is the most important technical system in LUMORA.

The application must perform genuine AI-based image enhancement locally.

Do not simulate AI results with conventional filters.

## A. AI upscaling

Implement:

- 2× AI upscaling.
- 4× AI upscaling.
- High-quality super-resolution.
- Texture reconstruction where supported.
- Improved edge detail.
- Reduction of pixelation.
- Natural-looking output.

Investigate Real-ESRGAN and other suitable genuine super-resolution models.

Verify:
- Model source.
- License.
- Model architecture.
- Runtime compatibility.
- Supported input dimensions.
- Model file integrity.
- Hardware requirements.
- Performance.

Do not claim a feature is AI-powered unless actual model inference is being used.

## B. AI denoising

Reduce:

- Digital camera noise.
- Grain.
- Compression artifacts.
- Unwanted visual distortion.

Preserve natural detail.

## C. AI deblurring

Improve mild:
- Motion blur.
- Soft focus.
- Reduced sharpness.

Be honest about the limitations of severe blur reconstruction.

## D. AI face restoration

Provide optional face restoration.

Improve facial detail where supported while avoiding excessively artificial reconstructions.

## E. JPEG artifact removal

Reduce:
- Compression blocks.
- Ringing.
- Unwanted artifacts.
- Image degradation.

## F. Intelligent enhancement

Develop an automatic enhancement workflow that evaluates an image and chooses appropriate processing operations.

Avoid applying every enhancement simultaneously.

Preserve natural colours and textures.

---

# 8. PROFESSIONAL PHOTO EDITING FEATURES

Develop a complete image-editing environment.

## Standard adjustments

Include:

- Crop.
- Rotate.
- Resize.
- Perspective correction where practical.
- Brightness.
- Contrast.
- Exposure.
- Saturation.
- Temperature.
- Tint.
- Highlights.
- Shadows.
- Sharpness.
- Vignette.
- Natural colour correction.

Support non-destructive editing where practical.

## AI background tools

Implement:

- Background removal.
- Subject isolation.
- Background blur.
- Background replacement.

Use real segmentation or appropriate AI models.

## AI object removal

Implement:

- Brush selection.
- Adjustable brush size.
- Selection eraser.
- Undo and redo.
- Preview.
- AI inpainting.
- Comparison with the original.

Use genuine local models.

## Generative editing

Plan for:

- Image expansion.
- Outpainting.
- Background reconstruction.
- Object-aware editing.

Only implement these when an appropriate local model is available and can run reliably on the target hardware.

Do not create empty generative editing buttons.

---

# 9. BEFORE-AND-AFTER COMPARISON SYSTEM

Create an excellent interactive comparison experience.

Include:

- Original photograph.
- Enhanced photograph.
- Vertical comparison slider.
- Side-by-side view.
- Zooming.
- Panning.
- Full-resolution preview where practical.
- Easy switching between results.

The comparison must make AI improvements easy to inspect.

Never overwrite the original photograph automatically.

Always save processed results as separate files unless the user explicitly chooses otherwise.

---

# 10. IMAGE IMPORT AND GALLERY INTEGRATION

Implement:

- Android Photo Picker.
- Image sharing into LUMORA.
- Multi-image selection.
- Supported image import.
- MediaStore export.
- Access to appropriate local albums.

Support:

- JPEG.
- PNG.
- WebP.
- HEIF/HEIC where supported.

Preserve image orientation.

Handle formats and metadata appropriately.

By default, remove sensitive GPS location metadata during export, with a user-controlled metadata-preservation setting.

Never silently overwrite original files.

---

# 11. AI MODEL MANAGER

Build a dedicated model management system.

Display:

- Installed models.
- Model names.
- Model descriptions.
- Model versions.
- Model sizes.
- Supported features.
- Installation status.
- Compatibility information.

Users should understand which models are installed and which functions are available.

Use verified upstream sources for model downloads.

Verify model integrity using trusted checksums where available.

Ask for user approval before downloading large model files.

The installed models must run locally.

Do not add cloud inference or paid AI APIs.

Any network access should be limited to explicit model downloads or other clearly disclosed user-requested operations.

---

# 12. PERFORMANCE AND SAMSUNG GALAXY A26 5G OPTIMIZATION

The primary target device is the Samsung Galaxy A26 5G.

The application must be tested on actual Android hardware when available.

Optimize:

- Memory consumption.
- Processing time.
- CPU utilization.
- GPU utilization.
- Vulkan support.
- Battery consumption.
- Heat generation.
- Large-image decoding.
- Image export.
- UI rendering.
- Animation performance.

Implement tile-based image processing where supported.

Consider:
- Overlapping tile boundaries.
- Correct tile stitching.
- Memory-efficient image decoding.
- Intermediate image management.
- Cancellation.
- Progress updates.
- Error recovery.
- Processing queues.
- Appropriate background execution.

Do not load multiple full-resolution images into memory unnecessarily.

Verify actual GPU acceleration rather than assuming it works.

The application should remain stable when processing large images.

Provide lower-memory processing settings where appropriate.

Glass and visual effects must also adapt to device performance.

If a lower-performance configuration is needed, reduce blur and animation costs without breaking the overall design.

---

# 13. GIF ENHANCEMENT — FUTURE MODULE

Plan a separate GIF-processing module.

Support:

- Animated GIF import.
- Frame extraction.
- AI processing of frames.
- Preservation of frame order.
- Preservation of frame timing.
- Transparency preservation where supported.
- GIF reconstruction.
- Preview and export.

Do not flatten animated GIFs into static images.

Do not mark this feature complete until animated output has been tested.

Implement it after the core photo enhancement system is stable.

---

# 14. CODE QUALITY AND SOFTWARE RELIABILITY

This is a real software product.

Requirements:

- Clean Kotlin code.
- Modular architecture.
- Reusable UI components.
- Centralized design system.
- Proper state management.
- Proper error handling.
- Dependency management.
- No unnecessary libraries.
- No hardcoded temporary paths.
- No fake progress indicators.
- No decorative nonfunctional controls.
- No simulated AI results.
- No broken navigation.
- No placeholder features presented as complete.

Write tests for important processing and application logic.

Test critical workflows through instrumentation tests where practical.

Ensure that the Theme Studio actually updates every relevant application screen.

Create technical documentation and a complete README.

---

# 15. VISUAL QUALITY ASSURANCE

Treat visual QA as a major development stage.

Do not assume that a screen is finished just because it compiles.

Inspect screenshots from the application running on an emulator or physical device.

Review every major screen.

Check:

- Layout alignment.
- Spacing consistency.
- Typography.
- Image quality.
- Navigation behavior.
- Glass appearance.
- Contrast.
- Theme transitions.
- Touch targets.
- Overflow.
- Screen responsiveness.
- Light and dark appearances.

Test all built-in themes.

Test custom themes.

Test reduced-effects mode.

Check the application at different screen sizes and orientations where relevant.

Fix visual defects rather than simply documenting them.

Avoid generic placeholder icons and unfinished-looking components.

The entire application should share one coherent visual identity.

---

# 16. DEVELOPMENT WORKFLOW

Proceed through the following stages.

## Stage 1 — Environment inspection

Use Remote Desktop Commander.

Inspect the connected PC.

Check development tools, SDKs, hardware availability and the Android testing environment.

Report the environment findings and select a compatible architecture.

Then proceed.

## Stage 2 — Project creation

Create the new native Android project in:

`[LOCAL_LUMORA_PROJECT_DIRECTORY]`

Set up:

- Kotlin.
- Gradle.
- Jetpack Compose.
- Material 3.
- Navigation.
- MVVM.
- App configuration.
- Design system.
- Theme architecture.

Compile the project.

## Stage 3 — Design system and UI

Build the application design system before scattering UI code throughout the project.

Create:

- Typography definitions.
- Colour system.
- Spacing system.
- Shape system.
- Icon system.
- Glass surface components.
- Navigation components.
- Theme state management.
- Reusable bottom sheets.
- Reusable toolbars.

Implement the main gallery experience.

Build the full-screen viewer and editing environment.

Implement Theme Studio and ensure its controls work.

## Stage 4 — Core gallery functionality

Implement:

- Image permissions and access.
- Photo Picker.
- Image grids.
- Album browsing.
- Full-screen image viewing.
- Sharing.
- Exporting.

Test the gallery before proceeding.

## Stage 5 — AI inference architecture

Select and integrate a genuine, verified local AI super-resolution model.

Implement the actual inference pipeline.

Implement 2× and 4× enhancement.

Verify correct outputs.

Benchmark on available hardware.

## Stage 6 — Additional AI and editing tools

Implement:

- Denoising.
- Sharpening and supported restoration.
- Comparison slider.
- Standard editing.
- Background tools.
- Object removal where appropriate.

Prioritize working features over the number of buttons.

## Stage 7 — Performance and visual optimization

Optimize the image-processing system.

Inspect real UI screenshots.

Fix visual and technical defects.

Test themes, animation and reduced-effects settings.

## Stage 8 — Final build

Generate a working debug APK.

Prepare a signed release build if the required signing configuration is available.

Test installation on Android hardware or a compatible emulator.

Verify the generated APK exists.

Provide the exact output location.

---

# 17. REMOTE DESKTOP COMMANDER WORKING RULES

You have authorized access to my Windows development computer through Remote Desktop Commander.

Use that connection to perform the actual development.

Rules:

1. Verify which device is connected.
2. Work in the designated LUMORA project directory.
3. Do not inspect unrelated personal data.
4. Do not modify the previous JAX project.
5. Do not delete personal files.
6. Do not change security settings unnecessarily.
7. Do not expand filesystem permissions unnecessarily.
8. Inspect commands before executing destructive operations.
9. Use official development dependencies.
10. Use trustworthy AI model sources.
11. Verify command results.
12. Monitor long-running processes.
13. Document important architectural decisions.
14. Maintain a clear record of what is implemented and tested.

Do not just explain what needs to be done.

Actually create the project and its files, implement the features, build the application, run tests, diagnose errors and fix them.

Make sensible engineering decisions independently.

Request input only when an important resource, permission, credential, payment or genuinely unavailable capability requires it.

Do not claim access to a physical phone or graphics capability unless it has actually been verified.

---

# 18. COMPLETION CHECKLIST

The project is not complete simply because it has a beautiful home screen.

Verify the following:

### Application
- [ ] New LUMORA Android project created.
- [ ] Native Android application.
- [ ] Main navigation working.
- [ ] Gallery functioning.
- [ ] Albums functioning.
- [ ] Full-screen image viewer working.
- [ ] Image sharing and export working.

### Design
- [ ] Samsung Gallery-inspired experience.
- [ ] Original LUMORA visual identity.
- [ ] Liquid Glass components.
- [ ] Frosted Glass surfaces.
- [ ] Light mode.
- [ ] Dark mode.
- [ ] Theme presets.
- [ ] Fully functional Theme Studio.
- [ ] Custom theme persistence.
- [ ] Live theme previews.
- [ ] Reduced-effects option.
- [ ] Visual QA completed.

### AI
- [ ] Genuine AI model integrated.
- [ ] Local AI inference working.
- [ ] 2× enhancement working.
- [ ] 4× enhancement working.
- [ ] Before-and-after comparison working.
- [ ] Original photographs protected.
- [ ] Model manager implemented.
- [ ] Large-image handling tested.

### Quality
- [ ] Error handling.
- [ ] Processing cancellation.
- [ ] Memory optimization.
- [ ] Export validation.
- [ ] Unit tests.
- [ ] Build verification.
- [ ] APK generated.
- [ ] Installation tested.
- [ ] Documentation created.

Clearly label every feature as:

- Completed and tested.
- Implemented but not fully tested.
- Planned but not implemented.

Never mark a feature complete just because its screen or button exists.

---

# 19. FINAL DELIVERY REPORT

Provide:

1. Overall project summary.
2. Final application architecture.
3. Technologies used.
4. AI models integrated.
5. AI model licensing and sources.
6. Working application features.
7. Theme customization features.
8. Visual design implementation details.
9. Test results.
10. Performance benchmarks.
11. Known limitations.
12. Project directory.
13. Debug APK path.
14. Release APK path if available.
15. Installation instructions for the Samsung Galaxy A26 5G.

Explain whether each AI model runs on CPU, GPU/Vulkan or another verified backend.

Include screenshots of the actual application running.

Do not fabricate screenshots, test results or performance measurements.

---

# FINAL DIRECTIVE

Build LUMORA as a premium Android photography product.

I want the familiarity, convenience and polished organization of Samsung Gallery, combined with an original futuristic interface featuring Liquid Glass, Frosted Glass and extensive theme customization.

The interface must be beautiful, but the actual AI engine must be equally impressive.

The application must be native, functional, private, reliable and optimized for the Samsung Galaxy A26 5G.

Do not stop at a Figma design, concept, tutorial, browser demo or collection of empty screens.

Do not generate fake AI results.

Do not use cloud services for photograph processing.

Start by inspecting my Windows computer through Remote Desktop Commander.

Create the new LUMORA project.

Build the actual application, test it thoroughly, fix its problems and deliver the APK.

**The goal is to make LUMORA feel like a premium product someone would genuinely want installed on their phone.**

Build it properly. Do not settle for a basic implementation.

[executed on device: Glory_Uju (c6f6f27d-73fa-4090-a1c6-56ac283418b3)]
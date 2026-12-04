> Historical design research and integration plan. External design-kit terms/access should be rechecked before using assets. The original Samsung Gallery APK and copied Samsung resource bundle are not distributed with this repository. Current public-checkout constraints and the original-resource replacement task are documented in [Repository Sync Notes](REPOSITORY_SYNC_NOTES.md).

# LUMORA — Hybrid Figma Design Integration Plan

**Created:** 2026-11-26  
**Direction selected:** Hybrid — One UI + Photofy + Grain  
**Target:** Android / Samsung Galaxy A26 5G (1080 × 2340, 450 dpi, approximately 384 × 832 dp)  
**Implementation:** Existing Kotlin/Jetpack Compose LUMORA app; no framework rewrite.

## 1. What each reference contributes

### A. One UI Design Kit — Josh Skinner
Reference: https://www.figma.com/community/file/1456035621603784201/one-ui-design-kit  
Author's overview: https://tjg.gg/blog/oneui-design-kit

**Role:** Main system-wide visual and interaction foundation.

Public author documentation describes a Bento-organized, editable component library with Auto Layout, prebuilt containers, configurable component properties, and roughly 1,500 app/system icon vectors. It is adapted for One UI 7. The author states that most of the kit is free for commercial and personal use; Figma Dev Mode and certain Local Library features require Figma Pro. Preserve author credit and confirm asset-level terms before copying icons/assets.

**Use for LUMORA:** App bars, expanded/collapsed headers, bottom tabs, buttons, sliders, dialogs, lists, search, progress, selection/edit states, chips, toggles, sheets, toasts, settings rows, spacing, reachability, iconography and motion conventions. Use it to normalise every shared component.

**Do not:** Import Samsung system artwork or proprietary fonts without checking the individual terms. Do not reproduce phone status/navigation chrome as app-owned widgets where Android should draw it.

### B. Photofy — AI Photo Editor App UI Kit
Community reference: https://www.figma.com/community/file/1253148743960210201  
Author/product page: https://munirsr.gumroad.com/l/photofy

**Role:** AI-tool workflow and feature-discovery reference.

The public product page describes 180 iOS/Android screens, light and dark themes, Auto Layout, a design system, hundreds of components, 85+ color styles and 40+ text styles. Its AI toolbox examples include photo enhancement, magic eraser, background removal/replacement, colourization, scene generation and other generative features. LUMORA must only expose tools that its own local models or explicitly configured services actually support.

**Use for LUMORA:** AI toolbox information architecture; enhancement and processing states; before/after preview; magic erase/object removal; background removal/replacement; tool selection; progress, result review, failure/retry and save states; consistent empty/loading/error states.

**License gate:** The author's product terms list a $33 purchase and distinguish Regular and Extended licenses. The Regular license is described for one free end product; the Extended license covers end products that charge end users/use in paid products. Confirm the exact licence that matches LUMORA's intended distribution (including any paid features) before importing or shipping Photofy-specific assets/components. The public preview can inform feature planning; it does not grant rights to copy the kit's screen artwork/assets.

### C. Grain — Camera and Photo Editor
Design overview: https://draftscreens.com/templates/grain  
Figma format: https://draftscreens.com/templates/grain/figma

**Role:** Photography workflow and immersive editing reference.

The public listing documents 25 editable screens at 390 × 844, including Library, Album, Photo, Edit, Colour, Curves, Crop, Compare, Masks, Versions, Export and Settings. The design uses a darkroom-like visual language: true black, graphite surfaces, white/grey text, fine borders, Geist typography and Geist Mono readouts. The photography carries the colour; the red accent is reserved for a small danger/recording/unsaved indicator.

**Use for LUMORA:** Immersive photo viewing, EXIF/detail hierarchy (only fields LUMORA is allowed to show), histogram/curves concepts, crop, masks, before/after compare, edit history/versions, export and photo-centric tool layouts.

**License gate:** Grain files are advertised from $10; the provider states commercial app use is permitted but the template files themselves cannot be redistributed/resold. Placeholder stock photographs must be replaced. The free remix workflow is a separate service/route and is not proof of ownership of the downloadable Figma template.

## 2. Unified LUMORA design direction

Do not merge all three visual styles literally. The coherent blend is:

- **One UI owns the system language:** reachable controls, typography hierarchy, app bars, bottom navigation, dialog/sheet behavior, system-like surfaces, light/dark handling, icon consistency, accessibility and motion.
- **Grain owns photography presentation:** large distraction-free media stage, carefully restrained chrome, dark photo viewer, filmstrip/compare/crop/mask/curves layout cues and detailed editing hierarchy.
- **Photofy owns AI feature organisation:** clear AI toolbox categories, guided processing steps, result review and repeatable loading/success/error states.

LUMORA's brand remains LUMORA. Keep the existing Samsung-backed colour tokens already integrated in the app. Use One UI's restrained neutral surfaces and blue accent for shared controls. Use near-black Grain-style chrome selectively in photo consumption/editing surfaces where it improves focus. Photofy’s purple/marketing presentation is not the app-wide palette.

## 3. Screen-by-screen application mapping

| LUMORA screen / flow | Primary reference | Secondary reference | What to design/verify |
|---|---|---|---|
| Pictures home | One UI | Grain Library | Reachable top header, date groups, responsive photo grid, selection mode, search/filter/sort, empty/loading states |
| Albums | One UI | Grain Album | Album cover grid/list, counts, sorting, cover crop and empty albums |
| Collections | One UI | Grain Library/Discover | Stories/categories/screenshots/collections as native LUMORA data; no fake Samsung service calls |
| Bottom navigation | One UI | — | Four current LUMORA destinations; selected/pressed/focus states; system navigation insets |
| Main menu/settings | One UI | Grain Settings | Grouped preference rows, switches, selectors, theme, AI model manager, privacy and storage controls |
| Photo viewer | Grain Photo | One UI app bar/sheets | Full-screen image, tap-to-reveal chrome, back/share/edit/details/more, zoom/pan, next/previous, favorite |
| Viewer details | One UI | Grain EXIF/detail | Safe metadata hierarchy; omit GPS/location data unless user explicitly chooses to reveal it |
| Editor landing | Grain Edit | Photofy | Image-first workspace, tool categories, undo/redo, reset, compare and safe-copy save |
| AI toolbox | Photofy | One UI tool cards | Only implemented tools; separate on-device vs optional online processing labels |
| Enhancement/remaster | Photofy | Grain Compare | Quality options, progress, cancel, retry, preview and before/after compare |
| Object removal / erase | Photofy | Grain Masks | Selection entry points, brush/lasso/mask state, refine, undo/redo, preview and save copy |
| Background cutout/replacement | Photofy | Grain Masks | Cutout preview, edge refinement, replacement choices, original protection |
| Crop/rotate | Grain Crop | One UI controls | Aspect ratios, free crop, rotate/flip, straighten, guides and accurate saved crop rectangle |
| Colour/adjustments | Grain Colour | Photofy | Exposure/brightness, contrast, highlights/shadows, saturation, warmth, tint and consistent numeric controls |
| Curves | Grain Curves | One UI sliders | RGB/luma curves, reset, preview and accessible touch target sizes |
| Compare | Grain Compare | Photofy | Interactive before/after split, draggable handle, full-screen comparison, labels |
| Masks/selection | Grain Masks | Photofy | Mask list, brush/lasso selection, refine, visibility, invert and delete |
| Versions/history | Grain Versions | One UI list | Named edit states, timestamps, restore and storage policy |
| Export/save | Grain Export | One UI sheets | Output format/resolution/quality, destination, progress, success/failure; save new copy by default |
| Search | One UI | Grain Search | Search photos/albums by supported indexed fields; clear, recent and no-results states |
| Favorites/Trash/Private | One UI | Grain list patterns | Implement with LUMORA storage and explicit privacy rules, not Samsung private-album runtime |
| GIF Enhance | One UI controls | Grain export/compare | Frame timeline, duration cap, output quality, frame continuity and memory-aware progress |
| Model Manager | One UI settings | Photofy processing states | Model size, compatibility, licence, download status, storage and selected model |

## 4. Component and token extraction plan

When the editable files are available, inspect and record the following in Figma before implementation:

1. Pages and top-level frames; identify mobile screens and component/library pages.
2. Variables and modes: base/semantic colors, dark/light surfaces, text, borders, feedback states, spacing, radius and motion tokens.
3. Text styles: title, section heading, body, label, caption, numeric/monospaced values.
4. Components/variants: app bars, bottom navigation, buttons, chips, rows, sliders, dialogs, sheets, tool cards, progress, selection and photo action bars.
5. Screen components: library, album, viewer, editor, AI tool, crop, curves, mask, compare, version and export.
6. Interaction notes/prototype transitions for viewer reveal, sheet open/close, editor tool switching and save completion.

Map approved Figma tokens to existing Compose MaterialTheme and LUMORA component APIs. Do not add duplicate hard-coded palettes. Android dp/sp units must be mapped from Figma measurements and checked against the 384dp logical A26 width; do not multiply design values by 450 dpi manually.

## 5. Integration sequence after reference files are accessible

**Phase A — Reference acquisition and audit**
- Duplicate the One UI Design Kit to an editable Figma file in the user's Drafts/workspace.
- Obtain a Photofy preview or licensed file and verify the exact license appropriate to LUMORA.
- Obtain Grain's editable Figma file via its listed import/download path; verify the commercial-use and no-redistribution conditions.
- Inspect each file's actual page tree, component inventory, variables, typography, responsive constraints and prototype links.
- Save a screen map, component matrix and license/attribution register before importing anything into Android.

**Phase B — Unified LUMORA Figma blueprint**
- Build a LUMORA-only design file/page with a shared token foundation and Android 384dp phone frames.
- Compose one consistent component system: One UI shell + Grain photography controls + Photofy AI tool cards/status flows.
- Create complete screen compositions for Pictures, Albums, Collections, viewer, editor, AI toolbox, crop, colour/curves, masks, compare, versions, export and settings.
- Include light/dark variants, empty/loading/error/selected/disabled states and interaction/prototype paths.
- Check frame coverage and screenshots before declaring the design approved.

**Phase C — Kotlin implementation**
- Translate design tokens into existing Compose theme and view/resource bridge.
- Implement shared components first, then connect all screens to LUMORA's existing navigation and repositories.
- Keep media state, AI processing, storage, permissions, undo/redo and exports in Kotlin services/view models.
- Do not import the Grain React Native app or Photofy sample code as the LUMORA runtime. These references are design sources, not a reason to change LUMORA's native Android architecture.

**Phase D — Device validation**
- Use the Galaxy A26 as the primary visual target (384 × 832 dp, sw380dp).
- Compare Figma screenshots to device screenshots at the same logical dimensions.
- Test light/dark, large text, accessibility labels, TalkBack focus, gesture navigation, portrait/landscape and low-memory behavior.
- Test core interactions, not just rendering: selection, viewer gestures, crop/save geometry, compare, undo/redo, masks, AI progress/cancel/retry, export and back behavior.
- Run unit tests, resource/link checks and a release build before calling the visual rebuild complete.

## 6. Licensing and asset-handling register

| Reference | Publicly stated terms | LUMORA handling |
|---|---|---|
| One UI Design Kit by Josh Skinner | Author says most kit features are free for commercial/personal use; Dev Mode and some Local Library features require Figma Pro | Attribute Josh Skinner; check individual icon/asset terms; don't copy Samsung fonts by assumption |
| Photofy | $33 listed; author distinguishes Regular and Extended use. Regular for free end product; Extended for products charging users/paid app use | Do not copy kit assets until the correct license is obtained and stored in project docs |
| Grain | Files from $10; commercial app use permitted; template files cannot be redistributed/resold; stock photos are placeholders | Replace placeholder photos; don't ship or redistribute the source kit; retain license/attribution evidence |

This plan does not assert that assets have been acquired, copied, or imported. Public descriptions/previews are sufficient for planning, not for verifying the actual Figma node structures or delivering a faithful import.

## 7. Current inspection status and access requirement

Publicly inspected:
- One UI Design Kit author page and author overview: One UI 7-oriented, Bento-organized component kit, Auto Layout containers, configurable variants and roughly 1,500 icons.
- Photofy product page and showcase: 180 screens, light/dark, AI toolbox, 995+ components/variants, 85+ color styles, 40+ text styles; license terms reviewed.
- Grain template listing and Figma page: 25 screens at 390 × 844, named editable layers, 9 palette styles, Geist/Geist Mono typography and detailed editing/viewer workflows.

**Not yet inspected:** actual editable Figma page trees, node IDs, component properties, variables, style definitions or prototype links. The Figma connector is authenticated, but its current team seat is View and none of these three references is yet available as an editable duplicated file key in the connected workspace. Figma's Community pages do not expose the actual file tree through the available read connector until the user duplicates/opens the files and provides their Design URLs.

**Next required handoff:** duplicate/open the One UI kit and Grain Figma file, plus Photofy only after license access is resolved. Share the resulting `figma.com/design/...` URLs for the editable copies. Do not share login credentials or purchase/account information.

## 8. Explicit non-goals

- Do not replace LUMORA's Kotlin Android architecture with React Native/Expo.
- Do not copy another app's backend, authentication, payment, storage, AI processing or sample data.
- Do not copy placeholder photography into production.
- Do not use every Photofy AI feature simply because a mockup contains it; only show working LUMORA features.
- Do not claim pixel parity until the source nodes are inspected and device screenshots are compared.
- Do not discard the prior Samsung APK resource work; this Figma layer becomes the screen-composition and component-system reference above the already imported resource foundation.

## Free reference expansion — 2026-11-27

### Confirmed references and LUMORA's use

1. **One UI Design Kit by Josh Skinner** — visible in the connected Figma workspace as `One UI Design Kit (Community)`; read-only structural inspection completed.
   - Pages include `Styles`, `App Components`, `System UI`, `Icons`, and `Workspace`.
   - The Styles page documents a typography scale (36px title, 24px heading, 20px subtitle, 18px subheading, 14px body), Sentence Case guidance, light/dark palettes, and example One UI blue `#387AFF`.
   - The App Components page includes examples named In-App Navigation, Top Navigation, Floating Toolbar, Dialog, Card, Buttons, and other navigation patterns.
   - Use this for LUMORA's overall hierarchy, interaction patterns and component organization while keeping LUMORA branding.

2. **Google Material 3 Design Kit** — official Figma UI kit:
   `https://www.figma.com/community/file/1035203688168086460/material-3-design-kit`
   - Figma's official help confirms the kit includes reusable components, styles, variables and example screens. It can be enabled from the Libraries modal or Community; Starter teams have UI kits enabled by default, but edit access is required.
   - Use for supplementary Android control patterns: buttons, sheets, dialogs, sliders, switches, progress indicators, lists and navigation. Do not replace LUMORA's One UI appearance with default Material styling.
   - Actual Material 3 component variants have not yet been inspected in the connected workspace; no import is claimed.

3. **Appzio UI Kit** — publisher page `https://appzio.com/ui-kit/`; download destination `https://docs.appzio.com/appzio-ui-kit-download/`.
   - Publisher describes 70+ iOS/Android screens in registration/onboarding, social/messaging and media/e-commerce groups. Publisher states Creative Commons Attribution terms; attribution is required.
   - Use only as supplemental inspiration for media browsing, collections and mobile content layouts. It is not a dedicated AI photo editor kit.
   - Download destination returned no readable page content during this pass, so source assets and exact screen contents remain uninspected. No assets are imported.

4. **Photofy preview** — visible in Figma Drafts / recents. Keep as workflow inspiration for AI tool grouping and processing states only until rights for the intended commercial app are confirmed. Do not extract premium preview-only assets beyond the rights Figma grants for free previews.

### Integration decision

- Global shell, navigation, hierarchy, touch targets, typography and interactions: One UI.
- Android control patterns: One UI first; Material 3 as a supplemental component reference.
- Media browsing and collections: inspect Appzio after its source download becomes accessible.
- AI enhancement, erase, cutout and background workflows: Photofy as workflow inspiration only, combined with LUMORA's own feature requirements.
- Grain remains optional editor inspiration and is not a blocker.
- Keep Kotlin + Jetpack Compose and the existing LUMORA project architecture. Do not create a replacement app or rewrite the current navigation structure wholesale.
- Map individual patterns into existing destinations; only show controls whose callbacks and processing are implemented.

### Work completed in this review

- Inspected One UI Design Kit page list and selected Styles, App Components and Workspace structures via Figma metadata.
- Identified One UI component examples relevant to LUMORA navigation, top navigation, floating toolbar, cards, dialogs and buttons.
- Verified Figma's official UI-kit workflow and Community licensing guidance.
- Verified Appzio's publisher-declared screen scope and attribution requirement.
- No Figma canvas was modified and no Android source code was changed in this reference-review pass.

### Next actions

1. Open Material 3 from Figma's Libraries modal in an editable LUMORA design file and inspect the variants actually needed.
2. Download Appzio from its official download destination and inspect the real screen/component content and licence attribution before using anything.
3. Map the selected patterns against the current LUMORA Compose destinations.
4. Implement compatible patterns in the existing Android project and run unit tests, build validation and Galaxy A26 device QA.

## 2026-11-27 � live reference inspection and first hybrid UI implementation

- Opened the duplicated One UI Design Kit Design file in Figma and inspected the actual page/node tree using the connected Figma file session.
- Confirmed the file has pages for Styles, App Components, System UI, Icons, Emojis and Workspace. The Styles page documents the primary blue #387AFF, paired light/dark neutral palettes and text hierarchy. App Components contains reusable containers, cards, navigation and dialog patterns; Workspace includes an example Android-sized screen with album cards and a bottom navigation pattern.
- This was a metadata/layer-tree inspection, not a claim that every variant, variable value or prototype was audited. The Figma canvas was not modified.
- Rechecked the existing LUMORA implementation before changing code: Pictures/Albums already use the Samsung-backed RecyclerView layouts; the bottom navigation and photo viewer are already integrated and connected to LUMORA callbacks. Do not recreate these surfaces.
- Implemented a first functional hybrid-design pass in app/src/main/java/com/lumora/galleryai/ui/screens/GalleryNavigationScreens.kt: Collections now groups local photos by actual album name, provides search and working album filters, displays responsive two-column album cards with cover/count, and opens a photo through the existing callback. No location/GPS grouping or fabricated categories are used.
- Current validation: :app:testDebugUnitTest :app:assembleDebug was started on the connected Windows PC. Read the final process result before claiming build success or installing the APK.
- Next: if build passes, install/launch on Galaxy A26 and inspect Collections at device resolution; then move to the next outstanding viewer/editor interactions identified in docs/SAMSUNG_FULL_REBUILD_PLAN.md.

### Validation result � 2026-11-27 Collections pass
- Corrected the unavailable Material icon reference in the Collections empty state to use an icon already available in the app.
- Ran: .\gradlew.bat --no-daemon '-Pkotlin.incremental=false' :app:testDebugUnitTest :app:assembleDebug
- Final result: BUILD SUCCESSFUL; :app:testDebugUnitTest and :app:assembleDebug both completed with exit code 0.
- Gradle reported 45 actionable tasks, 8 executed and 37 up-to-date. Existing non-blocking warnings: project uses Gradle 8.14.3 (Kotlin plugin recommends 8.14.4 for future compatibility) and PhotoViewerScreen uses deprecated Divider.
- The build has not yet been installed on the Galaxy A26 during this pass. Collections visual/interaction QA on the phone remains pending.

## 2026-11-27 � A26 Collections validation + viewer navigation/favourites
- Installed the Collections-pass debug APK on Galaxy A26 5G successfully (ADB serial [device serial omitted]); launched com.lumora.galleryai.
- Captured Pictures and Collections screens. Collections screenshot saved at docs/collections-tab-a26-validation.png (1080 x 2340 capture). It confirms the new album search, filter chips, live album count, two-column image cards and photo counts render. No fatal exception, InflateException, missing-resource or class-not-found signature was returned in the launch log check.
- Viewer pass: PhotoViewerScreen now accepts the current local PhotoItem list, draws a horizontally scrollable thumbnail filmstrip when the opened photo belongs to that list, shows current photo position, and navigates to a selected thumbnail through the existing URI/title state.
- Added Add/Remove from favourites in the viewer More menu. Favourite MediaStore IDs are stored in app-private SharedPreferences (lumora_gallery_preferences / favorite_photo_ids), and Gallery Menu > Favorites filters the Pictures list to those IDs. This does not modify source image files.
- Build/test after viewer/favourites changes: .\gradlew.bat --no-daemon '-Pkotlin.incremental=false' :app:testDebugUnitTest :app:assembleDebug � BUILD SUCCESSFUL; 45 actionable tasks, 8 executed, 37 up-to-date. Non-blocking warnings: Gradle 8.14.3 future compatibility warning (8.14.4 recommended) and deprecated Divider in PhotoViewerScreen.
- IMPORTANT: the just-built viewer/favourites APK has not yet been installed or interaction-tested on the phone. The prior Collections-pass APK is the one installed for the screenshot. Verify filmstrip scrolling/navigation, favourite add/remove, app restart persistence, and Favorites menu filtering after installing the current APK.
- Phone-side MCP endpoint supplied by user: [private local MCP endpoint omitted]. A direct MCP initialize POST from the Windows development PC timed out (8-second request timeout); no MCP session ID or tools/list response was received. No connection was established. Possible blockers include LAN reachability, server listener/binding, firewall, or the endpoint not supporting Streamable HTTP at this route. Do not claim virtual-screen control until a real initialize/tools-list handshake succeeds.

[executed on device: Glory_Uju (c6f6f27d-73fa-4090-a1c6-56ac283418b3)]
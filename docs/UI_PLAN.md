# LUMORA AI — UI and Experience Plan

## Design direction

LUMORA combines the organization and usability of a modern Android gallery with a distinctive, original visual system. Samsung Gallery and One UI are references for interaction quality and information hierarchy—not assets to copy. LUMORA must not use Samsung logos or imply that it is an official Samsung product.

The visual direction is premium, photography-first, restrained, and responsive. Glass-inspired materials should be used sparingly so that photographs remain the focus.

## Design principles

1. **Photo-first:** images are the primary content; controls should not dominate.
2. **One-handed comfort:** important actions remain reachable and touch targets remain generous.
3. **Consistent system:** typography, spacing, shape, colour, elevation, and iconography come from shared tokens.
4. **Honest materials:** distinguish true background blur from translucent gradient surfaces; support a low-cost fallback.
5. **Accessible contrast:** text and controls must remain legible across themes and image backgrounds.
6. **Motion with purpose:** transitions communicate navigation and state; reduced-motion preference is respected.
7. **Responsive layouts:** support the target 1080×2340 device while handling smaller screens, large fonts, and orientation changes.

## Main navigation

The current product direction includes:

- Photos
- Albums
- AI Studio
- Editing Studio
- Settings

The precise bottom-navigation arrangement should be verified against the active source before redesign. History and Theme Studio can be reached through clear secondary entry points.

## Screen plan

### Photos

- Responsive image grid with stable spacing and thumbnail sizing.
- Optional date grouping.
- Selection and multi-select mode.
- Sorting and filtering when supported.
- Search only when backed by real indexed data.
- Permission-aware empty and denied states.
- Clear import affordance using Android Photo Picker.

### Albums

- Album cover, name, and item count.
- Recently added groups where available.
- Stable ordering and empty states.
- Accessible album detail navigation.

### Full-screen viewer

- Immersive, edge-to-edge image presentation.
- Pinch zoom and pan.
- Controls that can be shown or hidden.
- Share and edit actions.
- Details panel for image metadata.
- Delete only when platform permissions allow.
- Predictable back navigation and state restoration.

### AI Studio

- Feature list backed by real capability state.
- Model name/version and installation status.
- Clear CPU/backend information.
- User-confirmed model downloads.
- Progress, cancellation, error, and retry states.
- Do not present planned AI features as available.

### Editing Studio

- Image-first canvas.
- Contextual bottom toolbar and panels.
- Before/after comparison.
- Clear reset, undo, and redo semantics where implemented.
- Separate export action.
- Preserve source image by default.

### Background isolation

- Subject cutout preview.
- Transparent, solid colour, and photo background options.
- Zoom and position controls for selected background.
- Preview/export geometry must match.
- Indicate limitations of automated masks and provide a path to improve selection later.

### Theme Studio

- Eight reported preset themes.
- Light/dark appearance.
- Accent colour, glass intensity/softness, and reduced-motion preference.
- Live preview where supported.
- Persisted settings.
- Safe defaults and accessible contrast.

### Settings

- Theme Studio entry
- AI model management
- Processing preferences
- Export and metadata preferences
- Privacy information
- About and diagnostic information

## Shared visual components

- App bars and contextual toolbars
- Floating navigation surface
- Glass-inspired surface with intentional translucent fallback
- Bottom sheets and dialogs
- Photo tiles and album cards
- Selection indicators
- Progress and cancellation surfaces
- Empty, loading, and error states
- Before/after comparison control
- Sliders and colour selectors
- Metadata/details panel

## Glass implementation guidance

Glass is a design treatment, not a reason to obscure content. Use translucent fills, subtle borders, restrained highlights, and minimal shadows. Only describe the result as true backdrop blur when it is implemented with a suitable Android graphics API and confirmed on target hardware. Include a reduced-effects option for device performance and accessibility.

## QA checklist

- [ ] Photos, Albums, viewer, AI Studio, editor, and settings reviewed on target device.
- [ ] Light and dark themes reviewed.
- [ ] All theme controls visibly affect their intended UI.
- [ ] Large font and display scaling checked.
- [ ] Touch targets and contrast checked.
- [ ] Empty, loading, permission-denied, failure, and success states reviewed.
- [ ] Reduced-motion mode checked.
- [ ] Preview framing compared with exported image.
- [ ] Navigation/back behaviour checked.
- [ ] Screenshots captured from the actual running application.

This is a design plan. It is not proof that every listed screen or visual QA item is complete.


## Current design direction — 2026-12-04 (supersedes earlier Samsung UI integration sections)

**Decision:** LUMORA owns its entire presentation. Do not restore Samsung Gallery XML layouts, sgr_* resource IDs, Samsung colours/drawables, com.samsung.* widget adapters or Samsung animation resources. Earlier Samsung import notes in this document are historical only; the resources/adapters described there have been removed from app source.

**Reference:** Aceternity's liquid-glass app-chrome concept. It is adapted as native Kotlin/Jetpack Compose components; no React, TypeScript, Tailwind, Motion web dependency or browser canvas/SVG component is added to this Android app.

**Design language:** deep ink backgrounds, LUMORA violet signature accent, cool aqua secondary accent, soft ambient radial colour fields, rounded frosted surfaces, fine specular borders, restrained shadows, pill controls and spring-animated selected navigation. Use frosted/glass treatment for navigation, action bars, buttons, selection capsules, sheets and supporting panels. Keep actual photographs, thumbnails and cutout previews clear.

**Screen implementation now present:**
- Pictures and Albums: native adaptive Compose grids, date group labels, photo selection, album covers/counts and glass search/action controls.
- Collections/menu: LUMORA-owned icon vectors and glass icon tiles.
- Photo viewer: Compose image display with pinch zoom, pan, tap/double-tap controls, filmstrip, share, favourites, details and edit actions.
- Editor: custom Compose crop guide/rule-of-thirds overlay, glass adjustment panel, crop choices, rotate/reset, before-after control and enhancement/export actions.
- AI Studio / Model Manager / Background Isolation / Settings / Theme Studio: shared glass panels, pill controls and frosted action controls.
- Bottom navigation: four app destinations (Pictures, Albums, Studio, Menu), with a spring-animated active capsule.

**Theme controls:** the selected accent and dark/light appearance control the colour scheme. Glass intensity adjusts highlight/edge/shadow strength; frost density adjusts the opacity of translucent panel fills. These are layered frosted effects, not true live backdrop blur or optical refraction in the current build.

**Device constraints:** favour static gradient and alpha layers over continuously sampled background effects. Preserve touch target sizes, clear photo rendering, smooth scrolling and fallback readability on the Galaxy A26 5G. Respect reduced-motion setting in future animation polish.

**Build/test state:** local Windows build and debug APK packaging passed on 2026-12-04; 51 JVM tests passed. The redesigned APK has not yet been reinstalled and visually validated on the A26. Device QA remains the next milestone.

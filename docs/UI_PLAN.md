# LUMORA AI — UI and Experience Plan

## Design direction

LUMORA uses an original, photography-first Android interface implemented in Kotlin / Jetpack Compose. The visual language is inspired by liquid-glass and frosted-surface design: deep ink backgrounds, violet signature accent, aqua secondary light, ambient gradients, specular borders and controlled transparency.

The interface should feel cohesive and bespoke rather than like a collection of default platform widgets. All visible controls should use LUMORA-owned glass components or intentional platform affordances where accessibility or system integration requires them.

## Principles

1. Photo-first: controls must not obscure source photography or previews.
2. Premium glass, used intentionally: use backdrop effects on key floating surfaces and lower-cost frosted layers on repeated controls, list items and tiles.
3. Smooth motion: avoid unnecessary per-item blur, continuous captures and main-thread work.
4. Readable labels: prevent unintended wrapping or truncation; keep touch targets generous.
5. Consistent layout: common spacing, typography, radius, accent and elevation.
6. Non-destructive editing: preserve originals and export separate files.
7. Accessibility: system font scaling, contrast, reduced motion, screen-reader descriptions and predictable Back navigation.

## Navigation

- **Pictures:** photo grid, date grouping, search, import and multi-select.
- **Albums:** device folders, covers, counts, search/sorting and album detail grids.
- **Studio:** dedicated creative workspace for enhancement, subject isolation and model diagnostics.
- **Menu:** Quick Access panel with only Favourites and Settings.

Theme Studio is reached through Settings, not the Quick Access panel.

## Screens

### Pictures
Responsive photo grid, date headers, permission-aware loading/empty/error states, search/import and multi-select actions.

### Albums
Album cover, name and count. Opening an album shows its photos in a browsable date-grouped grid.

### Photo viewer
Immersive image, pinch zoom/pan, tap controls, filmstrip, single-line Favorite action, Details, Edit, Share and a concise overflow menu.

### AI Studio
A separate destination, not an alias of Albums. Direct Enhance and Cutout entry points, device readiness, model status, diagnostics and model management.

### Editor
Image-first canvas, crop guides/presets, rotation, adjustments, compare, progress/cancellation and separate-copy export. Only show tools backed by working implementation.

### Background Isolation
Subject preview, transparency, solid/photo background options, framing controls, progress/errors and export. Preview geometry should match saved output.

### Settings / Theme Studio
Settings owns appearance, Theme Studio, model management, processing preferences and privacy information. Theme Studio includes style presets, light/dark/system appearance, accent, glass intensity and frost settings.

## Shared components

Liquid/frosted panels and buttons; icon controls; selection capsules; floating navigation; search/filter controls; album cards/photo tiles; progress/status surfaces; empty/loading/error states; viewer toolbar/filmstrip/details; crop/compare controls.

## Implementation boundary

Large hero panels, bottom sheets and floating navigation may use backdrop-glass rendering. Repeated cards, chips and compact controls should use translucent gradients, rim highlights and restrained shadows rather than each starting a separate live capture. Keep a legible static fallback.

## QA

- [x] Pictures and Albums render on target handset.
- [x] Album detail opens with its own photo grid.
- [x] Studio is a distinct destination.
- [x] Quick Access contains only Favourites and Settings.
- [x] Theme Studio is reached from Settings.
- [x] Viewer Favorite label fits on one line.
- [ ] Every visible button/menu action is function-tested.
- [ ] Editor crop/adjust/compare/export flows are regression-tested.
- [ ] Background completion/notification is end-to-end tested.
- [ ] Real-photo segmentation and enhancement are evaluated on varied inputs.
- [ ] Large-font, landscape, accessibility and reduced-motion checks are complete.
- [ ] Predictive Back and state restoration are tested.

This plan is not proof that unchecked QA items are complete.

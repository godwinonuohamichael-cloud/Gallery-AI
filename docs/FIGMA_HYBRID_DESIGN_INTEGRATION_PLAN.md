# LUMORA AI — Design Reference and Integration Plan

**Current implementation:** native Kotlin / Jetpack Compose.  
**Purpose:** retain high-level design decisions while keeping production Android code independent of web-based design systems and external source packages.

## Product direction

LUMORA uses its own photography-first design system. External kits and visual references may inform hierarchy and interaction ideas, but app source, icons, illustrations, fonts and media must be original, appropriately licensed or explicitly attributed. Do not imply endorsement by a reference product.

## Current design language

- Deep ink backgrounds with violet and aqua accents.
- Ambient colour lighting and restrained specular highlights.
- Rounded frosted surfaces and liquid-glass-inspired controls.
- Photography remains the dominant content.
- Spring-driven navigation and compact touch feedback.
- Consistent typography, spacing, radius and accessibility tokens.

## Native component map

| Area | LUMORA implementation |
|---|---|
| Pictures | Compose photo grid, date headers, selection and import/search |
| Albums | Album cover/count cards, sorting/search and detail photo grid |
| Viewer | Full-screen image, zoom, pan, filmstrip, favourites, share, details |
| Studio | Enhancement and subject-isolation workspace, model diagnostics |
| Editor | Crop guides, adjustment controls, compare and separate-copy export |
| Theme | Theme Studio reached through Settings |
| Navigation | Four destinations with animated liquid-glass selected capsule |
| Shared controls | Frosted panels, action buttons, icon buttons, chips, switches, progress |

## Asset and licensing controls

- Check the exact licence for every external kit, icon family, font and image.
- Record source, author, licence, attribution and redistribution limits.
- Do not redistribute editable source files or template packs unless the licence permits it.
- Prefer original LUMORA vectors and Compose primitives.
- Review notices in `licenses/` before release.

## Device and performance strategy

The target handset supports a high-refresh-rate display. Preserve smoothness by limiting expensive backdrop-glass effects to large floating surfaces and navigation. Use lighter translucent gradients for repeated cards, buttons and list items. Test frame-time on the device; never claim sustained 120 fps without measurements.

## Current verification

Pictures, Albums and an album detail, Studio, Quick Access, viewer, Settings and Theme Studio were visually smoke-tested on the target handset. Full button-by-button, animation-frame, editor and AI-processing regression remains open.

## Decisions

1. Production UI is native Kotlin/Jetpack Compose.
2. Visual concepts are translated into LUMORA-owned components.
3. Photos and thumbnails remain clear and dominant.
4. Performance and accessibility take priority over decorative effects.
5. No third-party visual asset is redistributed without verified licence terms.

# LUMORA AI — Roadmap

This roadmap prioritizes a reliable Android application over a long list of incomplete tools. Items are planning targets, not promises or completed features.

## Phase 0 — Repository and source synchronization

- [x] Create project README and documentation structure.
- [x] Record the project handoff, architecture, model provenance, implementation status, and known limitations.
- [x] Restore access to the LUMORA Windows project directory.
- [x] Synchronize the LUMORA Kotlin application source, Android manifest, LUMORA-owned resources, Gradle configuration, and Gradle wrapper to GitHub.
- [x] Add the available unit tests, connected Android tests, and synthetic validation utilities.
- [x] Record the model-asset restoration procedure and integrity checks.
- [x] Exclude local machine configuration, generated build output, personal media, the Samsung reference APK, and the unlicensed Samsung resource bundle.
- [ ] Make a clean public checkout independently buildable without redistributing Samsung-owned resources. This is the current repository blocker; see [Repository Sync Notes](REPOSITORY_SYNC_NOTES.md).
- [ ] Add CI after the clean public checkout can build without the excluded Samsung resources.
- [ ] Complete third-party license review and have the project owner choose a project-wide license.

**Snapshot:** The source synchronization was committed to the main branch on 4 December 2026. The public tree contains application source, unit tests, connected Android tests, Gradle project files, model metadata/assets, selected validation utilities, and project documentation. The repository is an honest development snapshot, not yet a clean-build-ready release.

## Phase 1 — Core gallery reliability

- [ ] Rebuild from a clean repository checkout.
- [ ] Validate MediaStore permissions and Photo Picker flows.
- [ ] Validate album grouping, viewer, zoom, pan, and sharing.
- [ ] Test image orientation and supported formats.
- [ ] Add UI regression coverage.

## Phase 2 — Image enhancement reliability

- [ ] Reconfirm Real-ESRGAN model version, checksum, runtime and licence.
- [ ] Reproduce CPU smoke test from a clean checkout.
- [ ] Test natural photographs and diverse image sizes.
- [ ] Test tile seams, padding, orientation and export fidelity.
- [ ] Add cancellation and memory-pressure tests.
- [ ] Profile device heat, memory and processing time.
- [ ] Decide whether a native 2× model is viable on target hardware.

## Phase 3 — Background isolation

- [ ] Verify MediaPipe model checksum and model mapping.
- [ ] Evaluate real photographs across hair, clothing, lighting, and complex backgrounds.
- [ ] Add real-photo quality metrics and a labelled evaluation set with appropriate permissions.
- [ ] Test portrait and landscape cutout framing against final JPEG exports.
- [ ] Add manual mask refinement if performance and UX permit.

## Phase 4 — Editing experience

- [ ] Audit every visible control for real functionality.
- [ ] Implement robust undo/redo history.
- [ ] Add standard non-destructive adjustments.
- [ ] Evaluate denoising, face restoration, and object removal models individually for licence and A26 compatibility.
- [ ] Avoid adding UI entry points until the underlying processing path works.

## Phase 5 — GIF module

- [ ] Define supported frame count, duration, transparency, and size limits.
- [ ] Extract frames without dropping frame order or timing.
- [ ] Process frames under a memory-safe pipeline.
- [ ] Rebuild animated output and verify frame timing/loop.
- [ ] Test clips up to the intended duration.

## Phase 6 — Release readiness

- [ ] Full UI and accessibility QA.
- [ ] Privacy and data-flow review.
- [ ] Confirm licences and notices.
- [ ] Configure safe release signing.
- [ ] Build from clean checkout.
- [ ] Test install, upgrade, and export on target device.
- [ ] Prepare accurate screenshots and user documentation.

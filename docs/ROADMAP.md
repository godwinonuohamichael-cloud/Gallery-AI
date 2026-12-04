# LUMORA AI — Roadmap

This roadmap prioritizes a reliable Android application over a long list of incomplete tools. Items are planning targets, not promises or completed features.

## Phase 0 — Repository and source synchronization

- [x] Create project README and documentation structure.
- [x] Record historical project handoff and limitations.
- [ ] Restore access to the LUMORA Windows project directory.
- [ ] Synchronize actual Android source and Gradle wrapper.
- [ ] Add tests and safe test fixtures.
- [ ] Add CI build and test workflow after source is present.
- [ ] Review repository licence and third-party notices.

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

# Contributing to LUMORA AI

Thanks for taking an interest in LUMORA AI.

The current GitHub repository is a documentation seed. The Android source tree has not yet been synchronized, so implementation contributions should begin only after the buildable source and contribution workflow are available.

## Before contributing

- Read the [README](README.md), [Architecture](docs/ARCHITECTURE.md), [Implementation Status](docs/IMPLEMENTATION_STATUS.md), and [Project Handoff](docs/PROJECT_HANDOFF.md).
- Check the roadmap and avoid duplicating work.
- Discuss major architecture or product changes before investing in a large implementation.
- Verify dependency, model, and asset licences before adding third-party material.

## Engineering expectations

- Prefer small, focused changes.
- Keep UI, gallery data, image processing, inference, and export responsibilities separated.
- Do not overwrite user source photos automatically.
- Do not add cloud photo processing, analytics, advertising, accounts, or telemetry without an explicit product decision and clear disclosure.
- Avoid secrets, signing keys, credentials, personal photos, machine-specific paths, build caches, and generated APKs in commits.
- Do not add unverified AI models or claim GPU/NPU acceleration without evidence.

## Tests and evidence

For a change that affects application behaviour:

1. Run relevant unit tests.
2. Run connected tests when device behaviour is involved.
3. Build the debug APK.
4. Record the device and test conditions.
5. Distinguish synthetic fixtures from tests on natural photographs.
6. Update implementation status and model registry where relevant.

Do not mark a feature complete based only on a screen, button, or successful compilation.

## Pull request checklist

- [ ] Change is scoped and described.
- [ ] Relevant tests pass.
- [ ] Build succeeds from documented commands.
- [ ] Permissions and privacy impact are described.
- [ ] Third-party licences and notices are preserved.
- [ ] Documentation/status is updated.
- [ ] No secrets, personal data, or unrelated generated files are included.

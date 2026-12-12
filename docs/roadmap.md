# Roadmap

## Phase 0 — Android build foundation (current)

- [x] Create repository structure.
- [x] Add Android NDK/CMake shared-library bootstrap.
- [x] Restrict the first build to `arm64-v8a`.
- [x] Set Android API 29 baseline.
- [x] Add GitHub Actions artifact workflow.
- [ ] Confirm the workflow completes successfully on GitHub Actions.

## Phase 1 — Runtime and platform layer

- [ ] Define application lifecycle and native entry points.
- [ ] Add logging, assertions, and crash diagnostics.
- [ ] Define abstractions for files, input, audio, timing, threads, and graphics.
- [ ] Select a renderer after auditing the engine source.
- [ ] Create a minimal Android host application for device smoke tests.

## Phase 2 — Engine source audit and port

- [x] Audit upstream GTA Reversed build model, CMake, dependencies, and standalone limitations.
- [x] Record Windows-only link dependencies and PC executable-hook constraints.
- [ ] Pin an upstream commit SHA and record its license before importing source.
- [ ] Inventory individual source files as portable, adapter-required, Windows-only, or unknown.
- [ ] Separate reusable game logic from PC process integration.
- [ ] Port modules incrementally with compile and runtime tests.
- [ ] Load user-supplied game data; never commit proprietary assets.

## Phase 3 — First playable baseline

- [ ] Initialize the engine on Android ARM64.
- [ ] Load required game data from user storage.
- [ ] Render a minimal scene.
- [ ] Validate input, audio, save/load, and stability.
- [ ] Measure memory and frame time on target devices.

## Phase 4 — Mod API

- [ ] Define stable hooks and event contracts.
- [ ] Add plugin metadata, ABI checks, versioning, and dependencies.
- [ ] Implement an Android-native plugin interface.
- [ ] Investigate PC CLEO compatibility command by command.
- [ ] Add selected PC asset/mod format support.
- [ ] Publish verified compatibility lists.

## Phase 5 — ARM32

- [ ] Add `armeabi-v7a` only after ARM64 architecture and APIs stabilize.
- [ ] Audit pointer assumptions, assembly, ABI differences, and dependencies.
- [ ] Add a separate ARM32 CI build and artifact.

## Release criteria

A successful native-library build is not a playable port. Every release must identify the engine revision, supported game-data version, Android API, ABI, mod API version, and verified compatibility list.

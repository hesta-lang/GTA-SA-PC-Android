# Roadmap

## Phase 0 — Android build foundation

- [x] Create repository structure.
- [x] Add Android NDK/CMake shared-library bootstrap.
- [x] Restrict the first build to `arm64-v8a`.
- [x] Set Android API 29 baseline.
- [x] Add GitHub Actions artifact workflow.
- [ ] Confirm the workflow completes successfully on GitHub Actions.

## Phase 1 — SAPC reference research: controls and startup

- [x] Record SAPC's public BYOG distribution model and documented capabilities.
- [x] Record APK-level library, graphics and resource-path observations.
- [ ] Inspect the APK's touch-control layout and input mapping.
- [ ] Document on-foot, vehicle, aiming, menu and pause control states.
- [ ] Determine multitouch, analog-stick, camera gesture and physical-input switching behavior.
- [ ] Reconstruct game-folder selection, permission handling and required-file validation.
- [ ] Determine configuration, archive mounting, engine initialization and loading-screen order.
- [ ] Document save discovery, startup errors and background/resume behavior.

See [SAPC reference investigation](sapc-reference-investigation.md). SAPC's public repository contains the APK rather than the Android application source, so implementation details must be verified from the APK and runtime behavior. Do not infer exact behavior from strings alone.

## Phase 2 — Android host and playable startup flow

- [ ] Implement a minimal Android launcher/host and persistent game-folder selection.
- [ ] Implement required-file validation from a verified manifest.
- [ ] Implement clear missing-file and permission diagnostics.
- [ ] Implement configurable, density-independent touch controls.
- [ ] Map touch and physical input into the engine input abstraction.
- [ ] Implement a staged startup state machine with logging and recoverable failures.
- [ ] Initialize the engine using user-supplied game data; never commit proprietary assets.
- [ ] Reach the frontend/menu, then validate starting and loading a save.

## Phase 3 — Engine source audit and port

- [x] Audit upstream GTA Reversed build model, CMake, dependencies, and standalone limitations.
- [x] Record Windows-only link dependencies and PC executable-hook constraints.
- [ ] Pin an upstream commit SHA and record its license before importing source.
- [ ] Inventory individual source files as portable, adapter-required, Windows-only, or unknown.
- [ ] Separate reusable game logic from PC process integration.
- [ ] Port modules incrementally with compile and runtime tests.
- [ ] Load user-supplied game data through a virtual filesystem.

## Phase 4 — Performance and stability

- [ ] Establish frame-time, memory, CPU/GPU and loading-time baselines before optimization.
- [ ] Add frame pacing and configurable performance settings.
- [ ] Profile and optimize streaming, archive access and asset loading.
- [ ] Reduce avoidable allocations and memory copies.
- [ ] Add device diagnostics and thermal/performance testing.
- [ ] Verify optimizations do not break missions, physics, saves or audio.

## Phase 5 — Gameplay systems and native mod API

Initial targets are Jolt Physics-based gameplay systems, Lively Vehicle Physics-like vehicle behavior, and Ultimate First Person-like camera/input behavior. These are capability targets, not a promise to load original Windows binaries unchanged.

- [ ] Define stable engine interfaces for physics, vehicle simulation, camera, input and game events.
- [ ] Integrate Jolt as an engine subsystem and validate simulation timestep, collisions and performance.
- [ ] Add vehicle state and physics extension points for suspension, traction, inertia, damage and wheel behavior.
- [ ] Add camera/player-view extension points for first-person mode, aiming, recoil and vehicle/cutscene transitions.
- [ ] Test mission, save/load, pause/resume and multiplayer-independent single-player behavior.
- [ ] Document which capabilities are native ports, independent reimplementations or unsupported.
- [ ] Define plugin metadata, lifecycle, ownership, threading and failure contracts.
- [ ] Implement a versioned C ABI for Android `.so` plugins.
- [ ] Validate ABI, architecture, engine build, API range and dependencies before loading.
- [ ] Add example plugins and a verified compatibility matrix.

See [Gameplay Mod Compatibility Scope](gameplay-mod-compatibility.md).

## Explicitly out of scope for the initial mod API

- Graphics enhancement plugins, shaders, post-processing, lighting/timecycle overhauls.
- General-purpose texture/model/map/animation/audio replacement Modloader.
- Generic support for every Windows ASI/DLL or existing AML plugin.

A separate graphics API may be designed later, but it must not be mixed into the gameplay API by default.

## Phase 6 — ARM32

- [ ] Add `armeabi-v7a` only after ARM64 architecture and APIs stabilize.
- [ ] Audit pointer assumptions, assembly, ABI differences, and dependencies.
- [ ] Add a separate ARM32 CI build and artifact.

## Release criteria

A successful native-library build is not a playable port. Every release must identify the engine revision, supported game-data version, Android API, ABI, mod API version, and verified compatibility list. Do not claim support for a feature or plugin until it has been tested.

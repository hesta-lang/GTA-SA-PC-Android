# Roadmap

## Priority 1 — Produce a genuinely playable Android APK

The first product milestone is an installable APK that starts the ported game, reads user-supplied PC game data, renders the game correctly and can enter gameplay. A successful `.so` build, Android launcher or GLES3 clear-color test alone is not this milestone.

### 1. Android application foundation

- [x] Add an Android Gradle application module and launcher activity.
- [x] Package the ARM64 native bootstrap library into the APK.
- [x] Add persistent user-selected game-folder access through Android's Storage Access Framework.
- [x] Explicitly load the native library from the Android Activity.
- [x] Add a GLSurfaceView requesting an OpenGL ES 3 context.
- [x] Forward surface-created, resized and draw callbacks to native code.
- [ ] Verify GLES3 context creation and lifecycle on a physical ARM64 Android device.
- [x] Add a visible status screen that distinguishes native bootstrap from a running game engine.
- [x] Change CI to build and upload an installable ARM64 debug APK.
- [ ] Confirm the GitHub Actions APK build succeeds and install the artifact on a real Android device.
- [ ] Add lifecycle handling and verify pause/resume, focus changes and activity recreation.
- [ ] Add clear runtime diagnostics and recoverable error screens.

### 2. Game data and loading pipeline

- [ ] Obtain and document the exact required PC game-data version and file manifest.
- [ ] Validate required files and report missing, unreadable or incompatible files before engine startup.
- [ ] Implement the virtual filesystem and archive readers required by the engine.
- [ ] Reconstruct the actual initialization and loading sequence from source analysis and runtime evidence.
- [ ] Initialize engine subsystems in a controlled order with recoverable error handling.
- [ ] Reach the frontend/main menu, start a new game and load a save.

### 3. Correct rendering and visual validation

- [x] Establish an initial OpenGL ES 3 host surface, following the SAPC APK inspection.
- [ ] Implement the actual game renderer and verify required GPU extensions/capabilities at runtime.
- [ ] Validate resolution, aspect ratio, viewport, projection, depth, culling and frame presentation.
- [ ] Validate textures, texture formats, mipmaps, filtering, alpha blending, transparency and color conversion.
- [ ] Validate models, materials, skinning, animation, lighting, shadows and particle effects as engine features require.
- [ ] Check UI/HUD scaling, fonts, subtitles, safe areas, touch overlays and screen rotation.
- [ ] Compare reference scenes against the PC game and investigate each visible discrepancy.
- [ ] Test multiple scenes: menus, outdoor daylight, night, interiors, weather, vehicles, cutscenes and gameplay.
- [ ] Fix visual defects before calling the APK visually stable; maintain a reproducible visual regression checklist.

### 4. Input and controls

- [ ] Research SAPC touch layout and input mapping from the APK and runtime behavior.
- [ ] Implement configurable density-independent touch controls and multitouch.
- [ ] Validate on-foot, vehicle, aiming, menu and pause control states.
- [ ] Support physical controllers where the engine input path is ready.
- [ ] Verify camera gestures, safe-area placement and input-mode switching.

### 5. Playability and stability gate

- [ ] Complete a new-game flow through the opening sequence.
- [ ] Validate save/load and mission progression without skipping content.
- [ ] Test pause/resume, background/foreground, calls/interruptions and low-memory recovery.
- [ ] Test audio, streaming, memory use, frame pacing and long sessions.
- [ ] Test on the minimum supported Android API/device profile and a second reference device.
- [ ] Fix crashes, black screens, missing assets, rendering corruption and repeatable gameplay blockers.

## Priority 2 — Performance optimization

Optimization starts after the game can run and a baseline can be measured.

- [ ] Record frame-time, memory, CPU/GPU, thermal and loading-time baselines.
- [ ] Profile and optimize streaming, archive access, rendering and asset loading.
- [ ] Reduce avoidable allocations and memory copies.
- [ ] Add frame pacing and configurable performance settings.
- [ ] Verify optimizations do not introduce visual defects or break saves, missions, audio or stability.

## Priority 3 — Independent Mod API

The project will study representative mods to identify required engine capabilities. It will not bundle, convert, recompile or directly load those mods. The goal is an independent, extensible API for separately developed plugins.

Reference examples and requirements are documented in [Gameplay Mod Compatibility Scope](gameplay-mod-compatibility.md).

- [ ] Inventory engine systems and identify missing capabilities required by reference mods.
- [ ] Design and test stable interfaces for physics, vehicle simulation, camera, input and game events.
- [ ] Create independent test plugins for each API domain.
- [ ] Define plugin metadata, lifecycle, ownership, threading, versioning and failure contracts.
- [ ] Implement a versioned C ABI and ARM64 `.so` loading after the engine interfaces stabilize.
- [ ] Add compatibility tests and a verified plugin matrix.
- [ ] Consider separate future APIs for graphics or other categories without coupling them to gameplay APIs.

## Priority 4 — ARM32

- [ ] Add `armeabi-v7a` after ARM64 application, engine and plugin interfaces stabilize.
- [ ] Audit pointer assumptions, assembly, ABI differences and dependencies.
- [ ] Add a separate ARM32 APK/CI build and test matrix.

## Existing research and build foundation

- [x] Create repository structure and Android NDK/CMake native bootstrap.
- [x] Set initial ARM64 ABI and Android API 29 target.
- [x] Add GitHub Actions workflow for APK packaging.
- [x] Audit GTA Reversed build model, dependencies and standalone limitations.
- [x] Record SAPC reference investigation plan.
- [ ] Confirm the native and APK CI builds complete successfully.
- [ ] Pin upstream source revisions and record licenses before importing any code.

## Release criteria

Do not call a build a playable APK until it installs, launches, validates user-supplied game data, reaches gameplay, renders the tested scenes correctly and passes the stability gate. Publish a test matrix with Android version, device, ABI, game-data version, rendering status, known defects and reproducible steps.

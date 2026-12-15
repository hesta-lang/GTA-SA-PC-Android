# SAPC 1.0.0 reference investigation

## Purpose

Use the SAPC 1.0.0 APK as the primary technical and behavioral reference for the Android host, native runtime boundary, graphics context, audio integration and external game-data loading. This project remains an independent implementation: SAPC's APK is not a library dependency and its proprietary/native implementation will not be copied.

Reference APK supplied for this project: `sapc-release-1.0.0.apk`.
Reference repository: https://github.com/gtasapc/gtasapc

The APK intentionally does not bundle Rockstar's game data. Our APK must follow the same BYOG separation: package the Android application and our own engine code, while the user selects files from a legally obtained PC game copy.

## Confirmed from the previous APK inspection

The supplied SAPC 1.0.0 APK was previously inspected. Recorded findings:

- Native ABI: `arm64-v8a`.
- Main native engine library: `libEngine.so`.
- Audio library: `libOpenAL64.so`.
- Graphics/platform references: EGL and OpenGL ES 3.
- Recorded NDK build: r27d.
- Recorded ELF minimum Android API: 26.
- The APK does not include the original GTA game data.
- Native string/path references include `gta3.img`, `main.scm`, `DATA`, `MODELS`, `models/txd`, `data/script/`, `.dff`, `.txd` and `display-android.cfg`.

These are inspection findings, not a complete source-level description. In particular, strings do not prove the required-file manifest, archive mount order, exact initialization sequence, rendering pipeline, or the actual folder-picker implementation. The original APK bytes are not currently attached to this working session; repeat binary analysis when the file is available.

## Consequences for our Android implementation

The current bootstrap must evolve toward the same broad separation of responsibilities:

1. Android application/activity owns lifecycle, permissions, folder selection and UI.
2. A native ARM64 engine library owns the game runtime and renderer.
3. The renderer receives a valid Android EGL/OpenGL ES 3 context or surface through a clearly defined native boundary.
4. Audio is an independent subsystem; OpenAL is a reference for the audio backend, not a binary dependency to copy blindly.
5. Game data is external and accessed through a documented, validated virtual filesystem.
6. Startup errors identify the missing file or failed subsystem instead of silently entering a blank screen.

The SAPC binary does not establish that our implementation should use the same internal classes or ABI. Reproduce the required behavior through our own interfaces.

## Graphics and visual investigation

Use OpenGL ES 3 as the initial renderer capability baseline because it is confirmed in the SAPC APK inspection. Verify every required extension at runtime; do not assume all Android GPUs expose identical capabilities.

Before integrating the complete renderer, build a diagnostic GLES3 surface and validate:

- EGL context creation and destruction.
- Surface resize, pause/resume and context loss.
- Correct viewport and aspect ratio.
- Depth/stencil configuration and framebuffer completeness.
- Texture upload formats, row alignment, mipmaps and filtering.
- Alpha blending, premultiplied-alpha assumptions and color-space conversion.
- Vertex/index buffers, shader compilation and precision.
- Frame pacing and swap behavior.
- Device rotation, safe areas and high-density displays.

A clear-color test surface is only a graphics-context test; it is not evidence that GTA models, textures or scenes render correctly.

## Game-data discovery and startup

The APK contains references to common PC game paths and archives, but the exact required manifest is not yet confirmed. Do not hardcode a guessed file list. Reconstruct the manifest using repeatable tests against the reference APK and legitimate user-supplied game-data sets.

Investigate and implement:

1. User selects the game-data tree through Android's Storage Access Framework.
2. App persists the URI permission and verifies it is still valid after relaunch.
3. Native VFS can read selected files through a tested Android bridge; do not pass a content URI to native code as if it were a filesystem path.
4. Validate required files and display exact missing/unreadable paths.
5. Parse and validate `display-android.cfg` only after confirming its actual format and defaults.
6. Mount archives and initialize the engine in an evidence-based order.
7. Distinguish folder access, data validation, engine initialization, frontend readiness and active gameplay as separate states.
8. Persist diagnostic logs and provide a recoverable retry path.

## Touch controls and input

Public SAPC descriptions indicate touch input and physical input modes, but the exact layout and interaction behavior have not yet been measured from the APK/runtime. Do not invent matching button positions.

Record from runtime observation:

- Every button/stick and its context (on foot, vehicle, aiming, menu, pause).
- Normalized position, hitbox, size, opacity and visibility rules.
- Analog range, dead zone, response curve and multitouch behavior.
- Camera gestures and simultaneous aiming/movement.
- Gamepad/mouse takeover and return-to-touch behavior.
- Layout customization, persistence, aspect ratios, notches and system navigation areas.

Implement a platform-neutral input state model and a separately configurable Android touch overlay.

## Evidence levels

Keep findings tagged as one of:
- **APK confirmed:** directly observed in the inspected APK (architecture, library names, graphics/audio identifiers, strings).
- **Publicly documented:** stated in SAPC public documentation, not independently verified at runtime.
- **Runtime pending:** needs screenshots, device interaction, logs or repeated launch tests.
- **Assumption prohibited:** details such as exact load order or mandatory files inferred only from strings.

## Staged use of the reference

1. Align the Android application/lifecycle and native-library boundary.
2. Establish EGL/GLES3 surface creation and lifecycle tests.
3. Reproduce external game-data selection and validation.
4. Reconstruct native engine initialization, archive mounting and loading flow.
5. Integrate the ported renderer and compare visual output scene by scene.
6. Reproduce touch/gamepad input after measuring the actual reference behavior.

SAPC is a reference for observable behavior and technical constraints, not a shortcut around implementing the engine.

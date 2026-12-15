# SAPC 1.0.0 reference investigation

## Purpose

Use the public SAPC project and its APK as a behavioral and technical reference for this independent PC-to-Android port. SAPC deliberately distributes the Android engine/wrapper without Rockstar game assets; users supply files from a legally obtained PC copy. This project follows the same BYOG model and must not commit proprietary game data.

Reference project: https://github.com/gtasapc/gtasapc
Reference release: SAPC 1.0.0 APK
Reference repository license: MIT (verify notices for every reused component before copying code).

## What is confirmed from SAPC's public documentation

- The public repository describes the release as an APK-only wrapper; it does not publish the Android application source.
- The APK expects users to supply the required PC game files.
- The documented default game-data directory is `/storage/emulated/0/GTASA`; the path can be changed.
- The documented setup sequence is install APK, create/copy the legal PC game data into the game directory, launch and grant storage permissions.
- Publicly documented input modes include touch controls, gamepads and mouse, with input switching.
- Publicly documented mod features include limited CLEO5 script support and built-in Modloader support for custom assets such as `.dff` and `.txd`, plus supported scripts.
- SAPC advertises Android 8.0+ support.

These are documented capabilities, not proof that every PC mod or CLEO opcode works.

## APK-level observations already recorded

The APK inspection recorded the following technical identifiers:

- Main native engine library: `libEngine.so`.
- Audio library: `libOpenAL64.so`.
- Android graphics/platform references include EGL and OpenGL ES 3.
- Native library architecture observed: `arm64-v8a`.
- Strings/reference paths include `gta3.img`, `main.scm`, `DATA`, `MODELS`, `models/txd`, `data/script/`, and `display-android.cfg`.

These strings indicate that the binary references these resources or paths; they do not by themselves establish the exact startup order, required-file list, or error handling. Re-check against the actual APK before implementing path-sensitive behavior.

## Investigation track A — touch controls

The public README confirms touch input but does not specify the exact control layout or behavior. Record these from APK runtime observation and static analysis before implementation:

- Every visible control and its in-game context (on foot, driving, menus, aiming, pause).
- Screen anchor, normalized position, hitbox, size, opacity and visibility rules.
- Analog stick range, dead zone, response curve and multitouch behavior.
- Button press/release semantics, repeat behavior and simultaneous inputs.
- Camera-look gesture and interaction with aiming.
- Gamepad/mouse takeover and return-to-touch behavior.
- Settings persistence and whether layout/size/opacity can be customized.
- Notches, aspect ratios, landscape resizing and Android navigation bars.

Implementation target: a platform-neutral input state model, Android touch overlay, configurable layout, and mapping into the engine's input abstraction. Avoid hardcoding pixel coordinates; use normalized coordinates and density-aware dimensions.

## Investigation track B — game-data discovery and startup

Reconstruct and document the actual flow:

1. Resolve the selected game directory and persist the user's selection.
2. Check read permissions/access and directory readability.
3. Validate required PC game files using a manifest derived from observed SAPC behavior, not guessed filenames.
4. Report missing files with exact relative paths and a way to choose/recheck the folder.
5. Load configuration (including `display-android.cfg` where applicable).
6. Initialize platform services, renderer and audio in a measured order.
7. Initialize game systems and archives, then enter frontend/menu or resume/load flow.
8. Surface failures with actionable diagnostics and a persistent log.

Still to verify from SAPC: exact required-file manifest, folder picker behavior, permission model, validation rules, archive mount order, configuration defaults, loading-screen sequence, save discovery, error messages, and recovery after background/resume.

## Implementation boundaries

- Implement a clean Android launcher/host and engine startup state machine in this repository; do not copy proprietary assets.
- Treat SAPC's binary as a behavioral reference, not as a source-code dependency.
- Keep game-data paths configurable; do not assume every user has the same storage layout.
- Never report a game as ready until required-file validation and engine initialization have actually succeeded.

## Staged roadmap

1. SAPC behavior research: controls and data-loading lifecycle.
2. Add touch controls and the game-data selection/validation/startup flow.
3. Establish repeatable performance baselines; optimize frame pacing, streaming, memory and loading.
4. Add file-based mod support first: configuration/data overrides and supported asset formats with deterministic priority and logs.
5. Add script compatibility only after defining supported runtime/opcode coverage.
6. Add native Android `.so` plugins last, behind a versioned API with ABI, dependency and engine-version checks.

## Compatibility cautions

- PC `.asi`/Windows DLL plugins are not Android `.so` files and cannot be loaded directly.
- Android AML plugins target a specific game binary/loader and are not automatically compatible with this port.
- CLEO script support is opcode/runtime dependent; SAPC's limited support must not be represented as universal compatibility.
- File-based asset mods can still depend on game-version-specific formats, archive precedence and memory limits.

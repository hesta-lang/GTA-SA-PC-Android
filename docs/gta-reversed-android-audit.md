# GTA Reversed Android Port Audit

## Audit scope

Upstream reviewed: https://github.com/gta-reversed/gta-reversed
Branch: `master`
Files inspected: `README.md`, root `CMakeLists.txt`, `conanfile.py`, `source/CMakeLists.txt`, and `docs/ReversedClasses.md`.

This is a source-level build audit, not proof that the upstream code runs on Android. The upstream progress document reports 8,398 / 8,949 functions (94%) as of its stated update, but explicitly warns that the metric is based on documented/reimplemented functions and does not equal a playable standalone engine.

## Critical findings

1. **The upstream target is still a Windows plugin by default.** The README says the normal build produces a DLL injected into the PC game through an ASI loader. The standalone option is not complete: `conanfile.py` exposes `standalone=False` or `dump_hooks_only`, and explicitly says there is no fully standalone `True` mode yet.
2. **The current CMake target hard-codes Windows graphics/system libraries.** `source/CMakeLists.txt` links `ddraw`, `Winmm`, `dxguid`, `strmiids`, and `d3d9` unconditionally. It also defines `USE_D3D9`. These prevent a direct Android build.
3. **Platform integration is not isolated sufficiently for a drop-in NDK build.** The include list includes Windows, Linux, and Android platform directories, but merely including an Android directory does not remove Windows implementation dependencies.
4. **The project requires CMake 4.2.0 and C++23.** The Android bootstrap currently uses CMake 3.22.1 and C++17. The upstream build requirements must be treated separately; do not simply point the current bootstrap at upstream source.
5. **Conan dependencies need an Android profile and package validation.** SDL3, nlohmann_json, spdlog, ImGui, Boost, Tracy, Ogg, Vorbis, and libjpeg-turbo are declared. Android/NDK package availability, ABI, API level, and transitive dependencies must be verified.
6. **The ImGui setup copies platform bindings conditionally for SDL3 or Win32, but also copies the DX9 binding.** Android needs a renderer binding compatible with the selected graphics backend; DX9 must not be pulled into the Android target.
7. **OpenAL is selected automatically on non-Windows builds, but the source CMake still contains DirectSound-specific TODOs and Windows libraries.** Audio therefore needs a dedicated audit rather than assuming the OpenAL switch solves it.
8. **The source uses executable-specific hooks and memory assumptions.** The normal ASI model replaces functions in a running PC executable. Android cannot reuse those addresses, calling conventions, or injection assumptions without a new engine host and a replacement for the hook layer.

## Porting decision

Do not fork the entire upstream CMake project into the Android app immediately. First create a platform-neutral boundary and compile small, isolated modules. Preserve game-facing class names and behavior where feasible, but replace OS and renderer implementations behind adapters.

### Proposed layers

- `engine/core`: game logic and data structures with no Win32/D3D/DirectInput includes.
- `engine/platform/android`: lifecycle, JNI, filesystem access, input, timing, threading, logging.
- `engine/render`: renderer interface; Android backend selected only after auditing RenderWare/D3D assumptions.
- `engine/audio`: audio interface and Android/OpenAL implementation.
- `engine/compat/pc`: PC executable hook and ASI compatibility, excluded from Android builds.
- `engine/assets`: virtual filesystem and readers for user-supplied game archives.
- `mod-api`: versioned Android-native plugin API, separate from PC binary compatibility.

## Recommended order

1. Keep the current NDK bootstrap independent and verify its CI.
2. Pin an upstream commit SHA and record the upstream license before importing source.
3. Create a dependency and source-file inventory; classify each file as portable, adapter-required, Windows-only, or unknown.
4. Audit `StdInc.cpp`, `oswrapper`, `app/platform/android`, `app/platform/win`, `game_sa/Memory`, `game_sa/RenderWare`, `game_sa/Audio`, and the startup path.
5. Define Android platform interfaces and prove them with isolated tests.
6. Port filesystem, timing, logging, threading, and input before the renderer.
7. Select and implement a renderer only after identifying the assumptions embedded in RenderWare and the D3D9 pipeline.
8. Port audio and video playback separately.
9. Replace PC executable hooks with explicit engine entry points and Android host lifecycle.
10. Integrate game modules incrementally, then test save/load and user-supplied assets.

## Compatibility boundaries

- Windows ASI/DLL binaries are not Android plugins. Source ports or rebuilds are required.
- CLEO script compatibility requires an interpreter and command-by-command coverage.
- AML plugins are not automatically compatible with this PC-derived engine. The target executable layout, ABI, and loader contract differ.
- Keep ARM64 (`arm64-v8a`) first. Add ARM32 (`armeabi-v7a`) only after interfaces stabilize.
- Do not commit proprietary executable files, game archives, textures, audio, or other Rockstar assets. Test against files supplied by the user from a legitimate copy.

## Exit criteria for the first real port milestone

The milestone is not complete until the Android app can initialize the engine without the PC executable, open user-supplied game data through the virtual filesystem, initialize the selected renderer, and display a reproducible test scene on ARM64. A successful `.so` compilation alone is only a toolchain check.

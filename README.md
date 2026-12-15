# GTA-SA-PC-Android

An experimental Android porting project for the PC edition of Grand Theft Auto: San Andreas.

## Current status

**Native bootstrap and research stage — not yet a playable APK.** The repository currently contains a small Android native library intended to validate the ARM64 NDK toolchain and CI pipeline. It does not yet contain the complete Android application, ported game engine or game assets.

The first priority is to produce an installable APK that can access user-supplied PC game data, initialize the engine, reach gameplay and render scenes correctly. Visual correctness and stability are release requirements, not optional polish. See the [playable APK roadmap](docs/roadmap.md).

The SAPC 1.0.0 APK is a behavioral reference for Android-facing features such as touch controls, game-folder access and startup/loading flow. It is not the engine implementation or a source of game assets. See [SAPC reference investigation](docs/sapc-reference-investigation.md).

## Development targets

- First target: Android **ARM64** (`arm64-v8a`).
- Later target: Android **ARM32** (`armeabi-v7a`), after ARM64 is stable.
- Initial Android API target: 29 (Android 10).
- Native build: C++17, CMake, Android NDK.
- CI currently targets a native shared-library artifact. APK packaging is a required upcoming milestone.

## Mod API direction

After a stable playable APK exists, the project will develop an independent, extensible Mod API. Reference mods such as Jolt Physics-based mods, Lively Vehicle Physics and Ultimate First Person will be studied to identify required engine capabilities. Their original binaries, source code and assets will not be bundled, converted or loaded directly.

The initial API will focus on gameplay systems such as physics, vehicle simulation, camera, input and game events. Additional domains may be introduced later through separate, versioned interfaces. See [Gameplay Mod Compatibility Scope](docs/gameplay-mod-compatibility.md).

## Architecture and compatibility limits

- Windows ASI/DLL plugins are x86/x64 Windows binaries and depend on Windows APIs and the PC executable. They do not load directly as Android ARM libraries.
- PC CLEO scripts require a compatible interpreter and command implementation; they are not automatically compatible.
- Android AML plugins target a particular game binary, ABI and loader API. They will not automatically work against this port.
- Future Android `.so` plugins for this project will use a separately versioned API.
- Proprietary game data must be supplied by the user from a legally obtained copy. It must not be committed to this repository or included in the APK.

## Repository layout

- `engine/`: native Android bootstrap and CMake target.
- `mod-api/`: planned independent mod API contracts.
- `compatibility/`: research notes for PC and AML compatibility boundaries.
- `docs/`: architecture, SAPC reference investigation, mod API scope and roadmap.
- `.github/workflows/`: ARM64 CI build.

## Build current native bootstrap

Install Android NDK and CMake, then run:

```sh
cmake -S engine -B build \
  -DCMAKE_TOOLCHAIN_FILE="$ANDROID_NDK_HOME/build/cmake/android.toolchain.cmake" \
  -DANDROID_ABI=arm64-v8a \
  -DANDROID_PLATFORM=android-29 \
  -DANDROID_STL=c++_shared
cmake --build build --config Release
```

This produces a native bootstrap library, **not an installable game APK**.

## CI

Pushes and pull requests targeting `main` run the ARM64 native build. The resulting library is uploaded as an artifact named `gta-sa-pc-android-arm64`. APK packaging and runtime validation are not implemented yet.

## Legal and provenance

This repository contains original bootstrap code and project documentation only. It does not include Rockstar Games source code, game data or proprietary assets. A user must supply a legally obtained game copy and any required files. No claim of affiliation with or endorsement by Rockstar Games is made.

# GTA-SA-PC-Android

An experimental Android porting project for the PC edition of Grand Theft Auto: San Andreas.

## Current status

**Bootstrap and reference-research stage.** This repository currently builds a small Android native library to validate the ARM64 NDK toolchain and CI pipeline. It does not contain the GTA San Andreas engine, game assets, or a playable game.

The SAPC 1.0.0 APK is the behavioral reference for the first Android-facing milestones: touch controls, game-folder discovery, required-file validation, and startup/loading flow. See [SAPC reference investigation](docs/sapc-reference-investigation.md) and the [staged roadmap](docs/roadmap.md).

## Architecture targets

- First target: Android **ARM64** (`arm64-v8a`).
- Later target: Android **ARM32** (`armeabi-v7a`), after the ARM64 foundation is stable.
- Initial Android API target: 29 (Android 10).
- Native build: C++17, CMake, Android NDK.
- CI output: an ARM64 shared library uploaded as a GitHub Actions artifact.

## Important compatibility limits

This project aims to provide staged support for file-based PC mods, scripts, and native Android plugins. These are distinct systems:

- Windows ASI/DLL plugins are x86/x64 Windows binaries and depend on Windows APIs and the PC executable. They must be ported, recompiled for Android, or supported through a separately engineered compatibility runtime.
- PC CLEO scripts require command coverage and runtime compatibility; they are not automatically compatible.
- Android AML plugins target a specific Android game binary, ABI, and loader API. They will need validation and possibly adaptation to this port's engine and mod API.
- Android `.so` plugins for this project will use a separately versioned API; existing AML plugins will not automatically work.
- Models, textures, animations, audio, and other assets need format and licensing checks before redistribution.

## Repository layout

- `engine/`: native Android bootstrap and CMake target.
- `mod-api/`: planned shared mod API contracts and documentation.
- `compatibility/pc/`: design notes for PC mod compatibility.
- `compatibility/aml/`: design notes for Android/AML compatibility.
- `docs/`: architecture, SAPC reference investigation, and staged roadmap.
- `.github/workflows/`: ARM64 CI build.

## Build locally

Install Android NDK and CMake, then run:

```sh
cmake -S engine -B build \
  -DCMAKE_TOOLCHAIN_FILE="$ANDROID_NDK_HOME/build/cmake/android.toolchain.cmake" \
  -DANDROID_ABI=arm64-v8a \
  -DANDROID_PLATFORM=android-29 \
  -DANDROID_STL=c++_shared
cmake --build build --config Release
```

The output is a native bootstrap library, **not a complete game**.

## CI

Pushes and pull requests targeting `main` run the ARM64 native build. The resulting library is uploaded as an artifact named `gta-sa-pc-android-arm64`.

## Legal and provenance

This repository contains original bootstrap code and project documentation only. It does not include Rockstar Games source code, game data, or proprietary assets. A user must supply a legally obtained game copy and any required files. No claim of affiliation with or endorsement by Rockstar Games is made.

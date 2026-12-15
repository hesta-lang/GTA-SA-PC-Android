# GTA-SA-PC-Android

An experimental Android porting project for the PC edition of Grand Theft Auto: San Andreas.

## Current status

**Android application shell added; the game engine is not yet integrated.** The repository now contains an Android Gradle application module that packages the ARM64 native bootstrap into an installable debug APK. The launcher explicitly loads the native bootstrap library, displays its status, and lets the user select a game-data directory through Android's Storage Access Framework. The app requests an OpenGL ES 3 context through `GLSurfaceView` and forwards surface lifecycle/draw callbacks to native code.

This is an application-host milestone only. The native surface currently clears the framebuffer as a GLES3 diagnostic test. It does **not** load GTA San Andreas, validate the complete PC game-data manifest, mount game archives, render GTA scenes or provide playable controls yet. The native library still reports that the game engine is not integrated. Do not treat the APK as a playable port.

## First product milestone

Produce a genuinely playable APK that can:

1. Install and launch on Android 10+.
2. retain access to user-selected PC game data;
3. validate a verified game-data manifest and report missing files;
4. initialize the ported engine and mount its archives;
5. reach the frontend, start a new game and load a save;
6. render tested scenes without known visual corruption; and
7. pass gameplay, lifecycle, audio and stability checks.

Visual correctness is a release gate. Rendering tests must cover textures, models, materials, alpha blending, projection, depth, lighting, shadows, HUD, fonts, particles, weather, interiors, day/night scenes and cutscenes as each subsystem becomes available.

## SAPC reference

The recorded SAPC APK findings and the evidence levels for each observation are documented in [SAPC reference investigation](docs/sapc-reference-investigation.md). The current GLES3 clear-color surface is only a context/lifecycle test; it is not a game renderer.

## Development targets

- First target: Android **ARM64** (`arm64-v8a`).
- Later target: Android **ARM32** (`armeabi-v7a`), after ARM64 is stable.
- Minimum Android API: 29 (Android 10).
- Native build: C++17, CMake, Android NDK.
- Android app: Gradle, Java 17, Android Gradle Plugin 8.7.3.
- CI output: installable ARM64 debug APK.

## Build the APK

The GitHub Actions workflow builds the APK automatically on pushes and pull requests to `main`. Download the artifact named `gta-sa-pc-android-arm64-debug-apk` from the workflow run.

To build locally, install JDK 17, Android SDK platform 35, NDK 27.2.12479018, CMake 3.22.1 and Gradle 8.9, then run:

```sh
gradle --no-daemon :app:assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`.

The current APK is only the Android host/bootstrap. Selecting a folder stores access permission; it does not mean the game's files have been validated or loaded.

## Mod API direction

After a stable playable APK exists, the project will develop an independent, extensible Mod API. Reference mods such as Jolt Physics-based mods, Lively Vehicle Physics and Ultimate First Person will be studied to identify required engine capabilities. Their original binaries, source code and assets will not be bundled, converted or loaded directly.

The initial API will focus on gameplay systems such as physics, vehicle simulation, camera, input and game events. Additional domains may be introduced later through separate, versioned interfaces. See [Gameplay Mod Compatibility Scope](docs/gameplay-mod-compatibility.md).

## Compatibility limits

- Windows ASI/DLL plugins are x86/x64 Windows binaries and depend on Windows APIs and the PC executable. They do not load directly as Android ARM libraries.
- PC CLEO scripts require a compatible interpreter and command implementation; they are not automatically compatible.
- Android AML plugins target a particular game binary, ABI and loader API. They will not automatically work against this port.
- Future Android `.so` plugins for this project will use a separately versioned API.
- Proprietary game data must be supplied by the user from a legally obtained copy. It must not be committed to this repository or included in the APK.

## Repository layout

- `app/`: Android launcher and APK module.
- `engine/`: native Android bootstrap and CMake target.
- `mod-api/`: planned independent mod API contracts.
- `compatibility/`: research notes for PC and AML compatibility boundaries.
- `docs/`: architecture, SAPC reference investigation, mod API scope and roadmap.
- `.github/workflows/`: ARM64 APK CI build.

## Legal and provenance

This repository contains original bootstrap code and project documentation only. It does not include Rockstar Games source code, game data or proprietary assets. A user must supply a legally obtained game copy and any required files. No claim of affiliation with or endorsement by Rockstar Games is made.

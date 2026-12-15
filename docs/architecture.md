# Architecture

## Current implementation

The current code is an Android native bootstrap:

1. CMake configures an Android NDK shared-library target.
2. The first supported ABI is `arm64-v8a`.
3. The library exposes `JNI_OnLoad` and writes diagnostics to Android logcat.
4. GitHub Actions compiles the library and stores it as a workflow artifact.

This proves only that the native toolchain and CI pipeline work. It does not load or execute GTA San Andreas.

## Intended layers

```text
Android application / launcher
            |
     Native game host
            |
  Ported GTA SA engine
            |
      Gameplay Mod API
      /       |       \
  Physics  Vehicles  Camera/Input
            |
   Android platform services
```

A separate graphics extension API is not part of the initial scope. See [Gameplay Mod Compatibility Scope](gameplay-mod-compatibility.md).

## Engine port

The engine must be independent of the original Windows process and executable. Platform services (windowing, input, audio, rendering, filesystem, threading, and timing) need Android implementations.

The PC reconstruction project may be a source reference, but every module needs auditing. Code that expects Windows APIs, DirectInput, a loaded PC executable, or binary hooks cannot be assumed to compile or work on Android.

## Supported mod direction

The initial compatibility target is gameplay/system mods such as Jolt Physics-based systems, Lively Vehicle Physics-like vehicle simulation, and Ultimate First Person-like camera/input behavior. The goal is to port or independently reimplement their capabilities through stable engine interfaces, not to load their original Windows binaries unchanged.

The initial API domains are physics, vehicle simulation, camera/player view, input, game events and configuration. Keep renderer internals and graphics enhancement hooks outside this API unless a later graphics API is explicitly designed.

## Native plugin boundary

Android native plugins will use a versioned C ABI. Validate architecture/ABI, engine build, API range, plugin metadata and dependencies before loading. Define plugin lifecycle, callback ownership, memory/threading rules and safe failure behavior. Avoid exposing unstable C++ classes or raw engine layouts across the ABI.

## Windows and AML compatibility limits

Windows ASI/DLL files cannot be loaded as native Android libraries. x86/x64 machine code is not ARM64 machine code. They require source-level ports, independent reimplementations or a separately engineered compatibility runtime.

Existing Android AML plugins are tied to a particular ABI, loader API and often the original game's binary layout and addresses. They will not automatically work against this ported PC engine.

## Assets

Asset readers should sit behind virtual filesystem interfaces where needed for the engine itself. This does not imply a general-purpose graphics Modloader. Do not redistribute proprietary game archives or assets. Testing should use user-provided files from a legally obtained copy.

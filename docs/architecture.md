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
       Unified Mod API
       /            \
 PC compatibility   Android/AML compatibility
       \            /
      Asset and filesystem services
```

### Engine port

The engine must be independent of the original Windows process and executable. Platform services (windowing, input, audio, rendering, filesystem, threading, and timing) need Android implementations.

The PC reconstruction project may be a source reference, but every module needs auditing. Code that expects Windows APIs, DirectInput, a loaded PC executable, or binary hooks cannot be assumed to compile or work on Android.

### PC mod compatibility

Windows ASI/DLL files cannot be loaded as native Android libraries. x86/x64 machine code is not ARM64 machine code. Plugins need source-level ports/rebuilds or a separately engineered compatibility runtime. CLEO scripts also require a compatible interpreter and command implementation.

### AML compatibility

AML plugins are tied to Android ABI, loader API, and often the original game's binary layout and addresses. Plugins built for Rockstar's Android executable will not automatically work against a ported PC engine. The long-term goal is a documented adapter API for selected rebuilt plugins.

### Assets

Asset readers should sit behind virtual filesystem interfaces. Do not redistribute proprietary game archives or assets. Testing should use user-provided files from a legally obtained copy.

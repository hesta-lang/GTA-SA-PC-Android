# Architecture

## Current implementation status

The repository now contains an Android application host and an OpenGL ES 3 diagnostic surface. It is still not a playable GTA San Andreas port.

Current application path:

1. Android launcher Activity starts and explicitly loads `libgtasa_port.so`.
2. The user can select a game-data folder through the Storage Access Framework; the URI permission is persisted.
3. A `GLSurfaceView` requests an OpenGL ES 3 context.
4. The native library receives surface-created, surface-resized and draw callbacks through JNI.
5. The native renderer currently clears the framebuffer only. No GTA geometry, textures, world or HUD is rendered.

The selected folder is not yet traversed by a virtual filesystem, and the game-data manifest is not implemented.

## SAPC reference alignment

The SAPC 1.0.0 APK inspection recorded ARM64, `libEngine.so`, `libOpenAL64.so`, EGL and OpenGL ES 3. These are reference constraints, not code dependencies. See [SAPC reference investigation](sapc-reference-investigation.md).

Our equivalent design separates:

- Android application/activity: lifecycle, storage access, user interface and input.
- Native engine library: engine runtime, renderer and platform adapters.
- Graphics: EGL context managed by the Android surface host; native rendering through OpenGL ES 3.
- Audio: independent audio subsystem; evaluate OpenAL-compatible integration after engine startup and streaming requirements are understood.
- Game data: external user-provided files accessed through a virtual filesystem and Android content-URI bridge.

Do not assume SAPC's internal class structure, exact load order or binary ABI from its APK strings.

## Intended engine layers

```text
Android Activity / lifecycle / SAF
               |
      GLSurfaceView (GLES 3)
               |
        JNI platform bridge
               |
     Ported GTA SA engine runtime
       /          |           \
   Renderer     Audio      Game systems
       |                       |
   OpenGL ES 3           Gameplay Mod API
```

## Next engine integration steps

1. Build a verified game-data manifest from source analysis and repeatable reference tests.
2. Implement a virtual filesystem that reads Android document-tree URIs safely; a content URI is not a native filesystem path.
3. Audit the PC engine source and isolate platform-independent game logic.
4. Implement the renderer's resource, shader, geometry, texture and state-management layers.
5. Port initialization and archive loading in an evidence-based order.
6. Add audio and input after the corresponding engine interfaces are identified.
7. Compare scenes against PC reference output and fix visual discrepancies systematically.

## Rendering validation

The current GLES3 clear-color surface proves only that the application can request a GLES3 context and call a few GL functions. It does not validate the game's rendering pipeline.

Before calling the renderer functional, validate EGL/context lifecycle, framebuffer configuration, viewport, projection, depth, culling, shader compilation, vertex/index buffers, texture formats, mipmaps, alpha blending, color conversion, lighting, shadows, particles, HUD and frame pacing across target devices.

## Engine port

The engine must be independent of the original Windows process and executable. Platform services (windowing, input, audio, rendering, filesystem, threading, and timing) need Android implementations.

The PC reconstruction project may be a source reference, but every module needs auditing. Code that expects Windows APIs, DirectInput, a loaded PC executable, or binary hooks cannot be assumed to compile or work on Android.

## Mod API direction

Only after a stable playable APK exists, develop an independent, extensible Mod API. Study representative mods to identify requirements; do not bundle, convert or load their original binaries. Initial API domains may include physics, vehicle simulation, camera, input and game events. Keep graphics extensions separate until explicitly designed.

## Native plugin boundary

Future Android native plugins will use a versioned C ABI. Validate architecture/ABI, engine build, API range, plugin metadata and dependencies before loading. Define plugin lifecycle, callback ownership, memory/threading rules and safe failure behavior. Avoid exposing unstable C++ classes or raw engine layouts across the ABI.

## Windows and AML compatibility limits

Windows ASI/DLL files cannot be loaded as native Android libraries. x86/x64 machine code is not ARM64 machine code. They require source-level ports, independent reimplementations or a separately engineered compatibility runtime.

Existing Android AML plugins are tied to a particular ABI, loader API and often the original game's binary layout and addresses. They will not automatically work against this ported PC engine.

## Assets

Asset readers should sit behind virtual filesystem interfaces where needed for the engine itself. This does not imply a general-purpose graphics Modloader. Do not redistribute proprietary game archives or assets. Testing should use user-provided files from a legally obtained copy.

# Gameplay Mod Compatibility Scope

## Product decision

This port does not aim to support every GTA San Andreas PC mod or Android AML plugin. The target is gameplay/system modifications that change simulation or player interaction, rather than visual replacement packs.

Initial reference targets:

- Jolt Physics-based gameplay systems: physics simulation, collision/rigid-body integration, reactive ragdolls and related gameplay behavior.
- Izzy's Lively Vehicle Physics: vehicle mass/inertia, suspension, traction, wheel behavior, impacts, damage and vehicle interaction.
- Ultimate First Person: camera modes, first-person aiming, weapon handling, recoil, camera behavior during vehicles and cutscenes, and input transitions.

These are capability targets, not a promise that the original binaries can be loaded unchanged.

## Explicitly out of scope for the initial mod API

- Graphics enhancement plugins, shaders, post-processing, lighting/timecycle overhauls.
- Texture, model, map, animation or audio replacement packs as a general-purpose Modloader clone.
- Generic support for every PC ASI/DLL.
- Generic support for existing Android AML plugins.

A later, separate graphics API may be designed if there is a concrete need. Do not mix renderer hooks or graphics asset pipelines into the gameplay API by default.

## Compatibility strategy

Prefer source-level ports or clean-room adapters around documented engine interfaces. Do not assume an ASI can be loaded on Android: Windows x86/x64 code, Win32 APIs, Plugin-SDK hooks and executable addresses do not map directly to Android ARM64.

The original mod's author permissions and license must be checked before porting or redistributing its code/assets. Where conversion is prohibited, use the mod only as a behavioral reference and implement independent functionality without copying protected implementation or assets.

## Proposed gameplay API domains

1. **Physics:** world step, rigid bodies, collision shapes, constraints, contact callbacks, ray casts, query filters, deterministic ownership/lifetime.
2. **Vehicle simulation:** vehicle state, mass/inertia, suspension, wheel contact, drivetrain/traction, damage and safe pre/post physics callbacks.
3. **Camera/player view:** camera mode lifecycle, transforms, FOV, aim state, recoil/shake channels, first-person visibility and vehicle/cutscene transitions.
4. **Input:** action mapping, touch/gamepad/mouse abstraction, context-aware bindings and input capture priority.
5. **Game events:** entity creation/destruction, vehicle enter/exit, weapon fire, collision, mission/cutscene state, save/load boundaries.
6. **Configuration:** versioned per-mod settings and safe reload rules.

## Plugin contract requirements

- Versioned C ABI boundary; do not expose C++ STL, compiler-specific classes or engine object layouts across the ABI.
- Explicit plugin metadata: plugin ID, version, API range, ABI, architecture and dependencies.
- Load only matching ARM64 binaries initially; reject wrong ABI/API/dependencies before calling plugin code.
- Defined initialization, shutdown, pause/resume and save/load lifecycle.
- Ownership rules for callbacks, handles, memory and threads.
- Error isolation: invalid plugin must fail without preventing the base game from starting.
- Diagnostics identifying the plugin and failed contract.
- No unrestricted patching of executable memory as the supported extension model.

## Performance and stability requirements

Physics plugins must use a controlled simulation timestep and bounded work per frame. Define threading and synchronization rules before exposing physics callbacks. Camera/input callbacks must not block the render/game thread. Benchmark frame time, memory and stability with each feature independently enabled.

## Validation sequence

1. Build and test the engine's own physics interfaces.
2. Integrate Jolt as an engine subsystem, with a minimal test scene and collision tests.
3. Expose stable vehicle simulation interfaces and prototype Lively Vehicle Physics-like behavior.
4. Expose camera/input lifecycle and prototype Ultimate First Person-like behavior.
5. Test mission/cutscene safety, save/load, pause/resume and low-memory conditions.
6. Publish a compatibility matrix distinguishing native port, partial reimplementation and unsupported original binary.

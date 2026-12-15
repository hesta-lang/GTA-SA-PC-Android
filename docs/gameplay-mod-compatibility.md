# Independent Mod API — Compatibility Scope

## Product decision

The project will create its own independent, extensible Mod API. We will study representative mods to identify the engine features, events, data access and lifecycle hooks they require. Those requirements will become documented API capabilities and stable interfaces.

We will **not** add, bundle, convert, recompile or directly load the referenced mods. Their names are research examples that help define requirements. The API is intended for independently developed plugins that target this port and for future compatibility layers built against its documented contracts.

The initial research references are:

- **Jolt Physics-based mods:** requirements around physics worlds, rigid bodies, collision shapes, constraints, contacts, ray casts, simulation timing and entity synchronization.
- **Lively Vehicle Physics:** requirements around vehicle state, mass/inertia, suspension, wheel contact, traction, drivetrain, damage and physics update stages.
- **Ultimate First Person:** requirements around camera modes, transforms, field of view, aiming, weapon/player state, recoil, visibility, input and transitions into vehicles/cutscenes.

These examples do not define the limits of the API. New gameplay and other mod categories can be added incrementally when their requirements are understood.

## Initial exclusions and future expansion

- No general-purpose graphics mod API in the initial release. Graphics extensions, shaders, post-processing and lighting systems can be designed as a separate API later.
- No promise to load existing Windows ASI/DLL files or Android AML plugins.
- No bundled copies, converted binaries, source code or assets from the reference mods.

The API should be modular so that future domains—such as audio, animation, UI or asset extensions—can be added without destabilizing existing plugins. Each new domain needs its own requirements analysis, versioned interfaces and compatibility tests.

## Research method

For each reference mod, document:

1. What game systems it reads and modifies.
2. Which engine functions and data structures it depends on.
3. Which callbacks/events and update phases it needs.
4. What it assumes about threading, timing, memory ownership and entity lifetime.
5. Which platform-specific services or executable hooks it relies on.
6. What must be exposed by our engine API, and what should remain private.
7. How to validate equivalent behavior using an independently written test plugin.

Keep a traceable requirements matrix: reference behavior → required engine capability → proposed API interface → test case. Do not copy proprietary code or assets. Analyze publicly documented behavior and independently design the interfaces.

## Proposed API domains

1. **Physics:** world step, rigid bodies, collision shapes, constraints, contact callbacks, ray casts, query filters and deterministic ownership/lifetime.
2. **Vehicle simulation:** vehicle state, mass/inertia, suspension, wheel contact, drivetrain/traction, damage and safe pre/post physics callbacks.
3. **Camera/player view:** camera mode lifecycle, transforms, FOV, aim state, recoil/shake channels, first-person visibility and vehicle/cutscene transitions.
4. **Input:** action mapping, touch/gamepad/mouse abstraction, context-aware bindings and input capture priority.
5. **Game events:** entity creation/destruction, vehicle enter/exit, weapon fire, collision, mission/cutscene state and save/load boundaries.
6. **Configuration:** versioned per-plugin settings and safe reload rules.

These are proposed domains, not APIs already implemented. Their exact contracts must follow engine-source research and working tests.

## Plugin contract requirements

- Versioned C ABI boundary; do not expose C++ STL, compiler-specific classes or engine object layouts across the ABI.
- Explicit plugin metadata: plugin ID, version, API range, ABI, architecture and dependencies.
- Load only matching ARM64 binaries initially; reject wrong ABI/API/dependencies before calling plugin code.
- Defined initialization, shutdown, pause/resume and save/load lifecycle.
- Ownership rules for callbacks, handles, memory and threads.
- Error isolation: an invalid plugin must fail without preventing the base game from starting.
- Diagnostics identifying the plugin and failed contract.
- No unrestricted patching of executable memory as the supported extension model.

## Performance and stability requirements

Physics interfaces must use a controlled simulation timestep and bounded work per frame. Define threading and synchronization rules before exposing physics callbacks. Camera/input callbacks must not block the render/game thread. Benchmark frame time, memory and stability with each feature independently enabled.

## Validation sequence

1. Inventory engine systems and identify missing capabilities required by the reference mods.
2. Design and test the independent physics API using a small in-house test plugin.
3. Design vehicle simulation interfaces and validate them with an independently written vehicle behavior test.
4. Design camera/input lifecycle interfaces and validate them with an independently written first-person camera test.
5. Test mission/cutscene safety, save/load, pause/resume and low-memory conditions.
6. Publish API documentation, sample plugins, version policy and a verified compatibility matrix.

A reference mod is considered a research input only. Compatibility is achieved when a separately developed plugin can use the documented API and pass the project's tests—not by silently loading or converting the original mod.

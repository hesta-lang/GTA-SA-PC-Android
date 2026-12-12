# Unified Mod API

The unified API is planned, not implemented.

The design will eventually define:

- Engine lifecycle events.
- Entity, vehicle, pedestrian, and world access with explicit ownership rules.
- Rendering, input, audio, and filesystem extension points.
- Plugin metadata, ABI and API version checks.
- Capability-based permissions and safe plugin unloading rules.
- Separate adapters for selected PC-style and Android/AML-style mod interfaces.

The API must not expose unstable raw engine addresses as its primary contract. Versioned interfaces and explicit compatibility declarations are required.

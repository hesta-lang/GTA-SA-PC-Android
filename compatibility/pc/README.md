# PC mod compatibility

This directory will contain adapters and documentation for selected PC mod formats.

## Constraints

- Windows ASI/DLL files are not directly loadable on Android.
- x86/x64 machine code cannot be treated as ARM64 code.
- Windows API calls, executable addresses, calling conventions, and PC-specific hooks must be replaced or adapted.
- Source-available plugins may be ported and rebuilt for Android when their licenses permit it.
- CLEO script support requires a compatible interpreter and command implementation; support must be tracked per command.

No PC mod compatibility is implemented in the current bootstrap.

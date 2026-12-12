# Android / AML compatibility

This directory will contain adapters for selected Android mod interfaces.

AML plugins are tied to an Android ABI and often to a specific game binary layout and loader API. A plugin compiled for the original GTA SA Android executable is not automatically compatible with this project.

The intended approach is to document a stable adapter API and port/rebuild plugins against it where source and licensing allow. No AML plugin loading is implemented in the current bootstrap.

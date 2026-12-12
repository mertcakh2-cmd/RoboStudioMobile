# RoboStudio Hybrid implementation status

## Implemented
- Android Kotlin/Compose application
- Interactive isometric scene viewport
- Scene parts and basic transform operations
- Explorer list and selected-part properties
- Roblox-style XML scene export
- XML file selection and validation
- Luau source editor
- Remote desktop URL launcher
- Rust scene model library
- Kotlin, Java, C, C++, Lua, Rust and Luau examples

## Not implemented yet
- Official Roblox Studio engine
- Full binary RBXL parser/writer
- Complete Roblox XML compatibility
- Luau virtual machine and Roblox API bindings
- Full 3D GPU renderer and physics engine
- Cloud Windows host provisioning
- Embedded remote desktop streaming protocol
- Roblox authentication and publishing integration

The remote URL launcher requires an existing remote desktop gateway.
The exported XML is a basic starter format and is not guaranteed to
preserve every Roblox Studio property or asset.

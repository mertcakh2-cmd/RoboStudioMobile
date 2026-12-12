# RoboStudio Mobile

An Android-first Roblox development workspace built with Kotlin,
Jetpack Compose and Material 3.

## Included

- Dark Material 3 interface
- Mobile dashboard
- Project creation UI
- Luau source editor
- Script export
- Explorer-style service tree
- Android document picker for place files
- MCP endpoint configuration screen
- Account authorization setup screen
- Publishing setup screen
- GitHub Actions APK builds and releases

## Android requirements

- Android 8.0 or newer
- Minimum SDK 26
- ARM64 supported
- Java 17
- Android Gradle Plugin 8.7.3
- Kotlin 2.0.21

## Build

```sh
gradle :app:assembleDebug
```

## Important limitations

This is not the proprietary Roblox Studio engine.

Not yet implemented:
- Roblox OAuth PKCE exchange and token storage
- Luau virtual machine
- Roblox 3D engine and physics
- Complete RBXL/RBXLX parsing and serialization
- MCP JSON-RPC transport and tool discovery
- Roblox Open Cloud publishing
- Studio plugin compatibility

The current document picker can select place files. It does not claim
to parse or edit all Roblox place formats.

Never request Roblox session cookies.
Use official OAuth and Open Cloud APIs.

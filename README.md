# RoboStudio Mobile

Mobile-first Roblox development workspace built with Rust and Slint.

## Current starter features
- Android ARM64 project
- Dark mobile interface
- Project workspace
- Script editor UI
- MCP endpoint settings UI
- Roblox credential entry screen

## Not yet implemented
- Roblox OAuth PKCE
- Secure token storage and verification
- MCP JSON-RPC transport
- Luau runtime
- RBXL/RBXLX import/export
- Roblox publishing API
- Android document picker

Never request or store Roblox session cookies.
An Open Cloud API key is not equivalent to Roblox account OAuth.

## Android build

cargo install cargo-apk2
cargo apk2 build --target aarch64-linux-android --lib --release

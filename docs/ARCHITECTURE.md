# Architecture

- app: Android application and lifecycle.
- ui: Compose screens and design system.
- data: project and explorer models.
- docs: development roadmap and architecture.

The application is intentionally divided into UI and data layers so
future Roblox format, Luau, MCP, OAuth and rendering implementations
can be added without rebuilding the application structure.

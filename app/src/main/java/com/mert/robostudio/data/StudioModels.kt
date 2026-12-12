package com.mert.robostudio.data

data class StudioProject(
    val name: String,
    val description: String = "Roblox development project",
    val language: String = "Luau"
)

data class ExplorerNode(
    val name: String,
    val type: String,
    val children: List<ExplorerNode> = emptyList()
)

enum class StudioScreen(val label: String) {
    HOME("Home"),
    EDITOR("Editor"),
    EXPLORER("Explorer"),
    MCP("MCP"),
    ACCOUNT("Account"),
    PUBLISH("Publish")
}

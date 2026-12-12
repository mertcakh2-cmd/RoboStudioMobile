package com.mert.robostudio.engine

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

data class ScenePart(
    val id: Int,
    val name: String,
    val x: Float,
    val y: Float,
    val z: Float,
    val size: Float = 1f,
    val rotation: Float = 0f,
    val color: Long = 0xFF8BCB78
)

class Scene {
    val parts = mutableStateListOf<ScenePart>()
    var selectedId by mutableStateOf<Int?>(null)
    private var nextId = 1

    init {
        addPart("Baseplate", 0f, 0f, 0f, 8f, 0xFF647B67)
        addPart("Part", 0f, 1f, 0f, 1f, 0xFF8BCB78)
    }

    fun addPart(
        name: String = "Part",
        x: Float = 0f,
        y: Float = 1f,
        z: Float = 0f,
        size: Float = 1f,
        color: Long = 0xFF8BCB78
    ) {
        val part = ScenePart(nextId++, name, x, y, z, size, 0f, color)
        parts.add(part)
        selectedId = part.id
    }

    fun selected(): ScenePart? =
        parts.firstOrNull { it.id == selectedId }

    fun updateSelected(transform: (ScenePart) -> ScenePart) {
        val index = parts.indexOfFirst { it.id == selectedId }
        if (index >= 0) parts[index] = transform(parts[index])
    }

    fun move(dx: Float, dy: Float, dz: Float = 0f) {
        updateSelected { it.copy(x = it.x + dx, y = it.y + dy, z = it.z + dz) }
    }

    fun rotate() {
        updateSelected { it.copy(rotation = (it.rotation + 15f) % 360f) }
    }

    fun scale(delta: Float) {
        updateSelected { it.copy(size = (it.size + delta).coerceIn(0.25f, 8f)) }
    }

    fun deleteSelected() {
        parts.removeAll { it.id == selectedId && it.name != "Baseplate" }
        selectedId = parts.lastOrNull()?.id
    }

    fun select(id: Int) {
        selectedId = id
    }

    fun toRobloxXml(): String = buildString {
        appendLine("""<?xml version="1.0" encoding="utf-8"?>""")
        appendLine("<roblox version=\"4\">")
        appendLine("  <External>null</External>")
        appendLine("  <External>nil</External>")
        appendLine("  <Item class=\"Workspace\" referent=\"RBX0\">")
        appendLine("    <Properties>")
        appendLine("      <string name=\"Name\">Workspace</string>")
        appendLine("    </Properties>")
        for (part in parts) {
            val id = "RBX_PART_${part.id}"
            appendLine("    <Item class=\"Part\" referent=\"$id\">")
            appendLine("      <Properties>")
            appendLine("        <string name=\"Name\">${xmlEscape(part.name)}</string>")
            appendLine("        <bool name=\"Anchored\">true</bool>")
            appendLine("        <CoordinateFrame name=\"CFrame\">")
            appendLine("          <X>${part.x}</X><Y>${part.y}</Y><Z>${part.z}</Z>")
            appendLine("        </CoordinateFrame>")
            appendLine("        <Vector3 name=\"Size\">")
            appendLine("          <X>${part.size}</X><Y>${part.size}</Y><Z>${part.size}</Z>")
            appendLine("        </Vector3>")
            appendLine("      </Properties>")
            appendLine("    </Item>")
        }
        appendLine("  </Item>")
        appendLine("</roblox>")
    }

    private fun xmlEscape(value: String): String =
        value.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")
}

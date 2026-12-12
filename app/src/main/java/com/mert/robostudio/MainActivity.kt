package com.mert.robostudio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mert.robostudio.engine.Scene
import com.mert.robostudio.engine.ScenePart
import com.mert.robostudio.remote.RemoteStudio

private val Lime = Color(0xFFB5F36A)
private val Background = Color(0xFF101310)
private val Panel = Color(0xFF1B211C)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Lime,
                    secondary = Color(0xFF8DD4AC),
                    background = Background,
                    surface = Panel
                )
            ) {
                RoboStudioApp()
            }
        }
    }
}

@Composable
private fun RoboStudioApp() {
    val context = LocalContext.current
    val scene = remember { Scene() }
    var page by remember { mutableStateOf("Create") }
    var script by remember {
        mutableStateOf(
            "print(\"Hello from RoboStudio!\")\n\n" +
            "-- Write your Luau script here\n"
        )
    }
    var remoteUrl by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Workspace ready") }
    var showExplorer by remember { mutableStateOf(true) }

    val export = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/xml")
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use {
                    it.write(scene.toRobloxXml().toByteArray())
                } ?: error("Could not write file")
                status = "Scene exported"
            }.onFailure { status = "Export error: ${it.message}" }
        }
    }

    val import = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val xml = context.contentResolver.openInputStream(uri)
                    ?.bufferedReader()?.use { it.readText() }
                    ?: error("Cannot read file")
                if (!xml.contains("<roblox")) error("Not a Roblox XML file")
                status = "XML file opened. Full binary .rbxl parsing is not supported yet."
            }.onFailure { status = "Import error: ${it.message}" }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("RoboStudio", fontWeight = FontWeight.Bold)
                        Text("HYBRID CREATION ENVIRONMENT", fontSize = 9.sp, letterSpacing = 1.5.sp)
                    }
                },
                actions = {
                    TextButton(onClick = { page = "Remote" }) {
                        Text("REMOTE")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                listOf("Create", "Script", "Remote").forEach { item ->
                    NavigationBarItem(
                        selected = page == item,
                        onClick = { page = item },
                        icon = {
                            Text(
                                when (item) {
                                    "Create" -> "▦"
                                    "Script" -> "</>"
                                    else -> "↗"
                                }
                            )
                        },
                        label = { Text(item) }
                    )
                }
            }
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).background(Background)
                .verticalScroll(rememberScrollState()).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (page) {
                "Create" -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("3D Workspace", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            Text("Scene editing • Parts • Transform tools", color = Color.Gray, fontSize = 11.sp)
                        }
                        TextButton(onClick = { showExplorer = !showExplorer }) {
                            Text(if (showExplorer) "Hide Explorer" else "Explorer")
                        }
                    }

                    SceneViewport(scene)

                    Text("BUILD TOOLS", color = Lime, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Row(
                        Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Button(onClick = {
                            scene.addPart()
                            status = "Part created"
                        }) { Text("+ Part") }
                        OutlinedButton(onClick = { scene.move(-1f, 0f) }) { Text("←") }
                        OutlinedButton(onClick = { scene.move(1f, 0f) }) { Text("→") }
                        OutlinedButton(onClick = { scene.move(0f, 1f) }) { Text("↑") }
                        OutlinedButton(onClick = { scene.move(0f, -1f) }) { Text("↓") }
                        OutlinedButton(onClick = { scene.rotate() }) { Text("Rotate") }
                        OutlinedButton(onClick = { scene.scale(0.25f) }) { Text("Scale +") }
                        OutlinedButton(onClick = { scene.scale(-0.25f) }) { Text("Scale -") }
                        OutlinedButton(onClick = { scene.deleteSelected() }) { Text("Delete") }
                    }

                    if (showExplorer) {
                        StudioCard("Explorer") {
                            scene.parts.forEach { part ->
                                Row(
                                    Modifier.fillMaxWidth()
                                        .clickable { scene.select(part.id) }
                                        .background(
                                            if (scene.selectedId == part.id)
                                                Color(0xFF303C2B) else Color.Transparent,
                                            RoundedCornerShape(7.dp)
                                        )
                                        .padding(9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("▣", color = Lime)
                                    Spacer(Modifier.width(9.dp))
                                    Text(part.name, modifier = Modifier.weight(1f))
                                    Text("Part", color = Color.Gray, fontSize = 10.sp)
                                }
                            }
                        }
                    }

                    scene.selected()?.let { part ->
                        StudioCard("Properties") {
                            PropertyLine("Name", part.name)
                            PropertyLine("Position", "${part.x}, ${part.y}, ${part.z}")
                            PropertyLine("Size", part.size.toString())
                            PropertyLine("Rotation", "${part.rotation}°")
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { export.launch("RoboStudio.rbxlx") },
                            modifier = Modifier.weight(1f)
                        ) { Text("Export .rbxlx") }
                        OutlinedButton(
                            onClick = { import.launch(arrayOf("application/xml", "text/xml", "*/*")) },
                            modifier = Modifier.weight(1f)
                        ) { Text("Import XML") }
                    }
                }

                "Script" -> {
                    Text("Luau Script Editor", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Write Roblox-style Luau source.", color = Color.Gray)
                    OutlinedTextField(
                        value = script,
                        onValueChange = { script = it },
                        modifier = Modifier.fillMaxWidth().height(380.dp),
                        textStyle = LocalTextStyle.current.copy(
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                            fontSize = 13.sp
                        ),
                        label = { Text("Script.lua") }
                    )
                    Button(
                        onClick = {
                            status = "Script editor ready. Luau execution engine is not integrated yet."
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Check Script") }
                    StudioCard("Runtime") {
                        Text(
                            "This editor stores Luau source. It does not yet execute Roblox APIs or run a full Luau virtual machine.",
                            color = Color.Gray
                        )
                    }
                }

                "Remote" -> {
                    Text("Genuine Roblox Studio", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "Connect to a remote desktop that has Roblox Studio installed.",
                        color = Color.Gray
                    )
                    StudioCard("Remote desktop connection") {
                        OutlinedTextField(
                            value = remoteUrl,
                            onValueChange = { remoteUrl = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Remote desktop HTTPS URL") },
                            placeholder = { Text("https://your-cloud-pc.example") },
                            singleLine = true
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = {
                                RemoteStudio.connect(context, remoteUrl)
                                    .onSuccess { status = "Remote page opened" }
                                    .onFailure { status = it.message ?: "Connection failed" }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Open Remote Studio") }
                    }
                    StudioCard("Requirements") {
                        Text("• Windows or macOS host\n• Roblox Studio installed on that host\n• Remote desktop service or browser gateway\n• Network access and valid credentials")
                    }
                    StudioCard("Important") {
                        Text(
                            "This opens your remote desktop service. It does not create a cloud PC or bypass Roblox Studio's desktop requirements.",
                            color = Color.Gray
                        )
                    }
                }
            }

            Text(status, color = Lime, fontSize = 11.sp)
        }
    }
}

@Composable
private fun SceneViewport(scene: Scene) {
    Card(
        modifier = Modifier.fillMaxWidth().height(300.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF111A16))
    ) {
        Box(Modifier.fillMaxSize()) {
            Canvas(Modifier.fillMaxSize()) {
                val centerX = size.width / 2f
                val centerY = size.height * 0.59f
                val unit = (size.width / 13f).coerceAtMost(30f)

                // Grid
                for (i in -8..8) {
                    val a = Offset(centerX + i * unit, centerY - 8 * unit * 0.5f)
                    val b = Offset(centerX + i * unit, centerY + 8 * unit * 0.5f)
                    drawLine(Color(0xFF29372E), a, b, 1f)
                    val c = Offset(centerX - 8 * unit, centerY + i * unit * 0.5f)
                    val d = Offset(centerX + 8 * unit, centerY + i * unit * 0.5f)
                    drawLine(Color(0xFF29372E), c, d, 1f)
                }

                scene.parts.sortedBy { it.x + it.z + it.y }.forEach { part ->
                    drawPart(part, scene.selectedId == part.id, centerX, centerY, unit)
                }
            }

            Text(
                "SCENE VIEWPORT",
                Modifier.align(Alignment.TopStart).padding(10.dp),
                color = Lime,
                fontSize = 9.sp,
                letterSpacing = 1.5.sp
            )
            Text(
                "${scene.parts.size} objects",
                Modifier.align(Alignment.BottomEnd).padding(10.dp),
                color = Color.LightGray,
                fontSize = 10.sp
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawPart(
    part: ScenePart,
    selected: Boolean,
    cx: Float,
    cy: Float,
    unit: Float
) {
    val x = cx + (part.x - part.z) * unit
    val y = cy + (part.x + part.z) * unit * 0.25f - part.y * unit * 0.7f
    val w = unit * part.size
    val h = unit * part.size * 0.5f
    val depth = unit * part.size * 0.65f

    val top = Path().apply {
        moveTo(x, y - h)
        lineTo(x + w, y - h - depth * 0.5f)
        lineTo(x, y - h - depth)
        lineTo(x - w, y - h - depth * 0.5f)
        close()
    }

    val left = Path().apply {
        moveTo(x - w, y - h - depth * 0.5f)
        lineTo(x, y - h - depth)
        lineTo(x, y + h * 0.5f - depth)
        lineTo(x - w, y + h * 0.5f - depth * 0.5f)
        close()
    }

    val right = Path().apply {
        moveTo(x, y - h - depth)
        lineTo(x + w, y - h - depth * 0.5f)
        lineTo(x + w, y + h * 0.5f - depth * 0.5f)
        lineTo(x, y + h * 0.5f - depth)
        close()
    }

    val base = Color(part.color)
    drawPath(left, base.copy(red = base.red * 0.58f))
    drawPath(right, base.copy(red = base.red * 0.78f))
    drawPath(top, base)
    if (selected) {
        drawPath(top, Lime, style = Stroke(width = 3f))
        drawCircle(Lime, radius = 4f, center = Offset(x, y - h - depth))
    }
}

@Composable
private fun StudioCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Panel)
    ) {
        Column(
            Modifier.padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, fontWeight = FontWeight.Bold, color = Lime)
            content()
        }
    }
}

@Composable
private fun PropertyLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, fontSize = 12.sp)
        Text(value, fontSize = 12.sp)
    }
}

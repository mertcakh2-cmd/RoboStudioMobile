package com.mert.robostudio

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mert.robostudio.data.StudioProject
import com.mert.robostudio.data.StudioScreen
import com.mert.robostudio.ui.StudioTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            StudioTheme {
                RoboStudioApp()
            }
        }
    }
}

@Composable
private fun RoboStudioApp() {
    var screen by remember { mutableStateOf(StudioScreen.HOME) }
    var projectName by remember { mutableStateOf("My Roblox Game") }
    var projectCreated by remember { mutableStateOf(false) }
    var source by remember {
        mutableStateOf(
            "-- RoboStudio Mobile\n" +
            "-- Your Luau script starts here\n\n" +
            "local Workspace = game:GetService(\"Workspace\")\n\n" +
            "print(\"Hello from RoboStudio!\")"
        )
    }
    var status by remember { mutableStateOf("Ready") }
    var importedName by remember { mutableStateOf("No place imported") }
    var importedText by remember { mutableStateOf("") }
    var endpoint by remember { mutableStateOf("") }
    var accountInfo by remember { mutableStateOf("Not connected") }

    val openFile = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val resolver = androidx.compose.ui.platform.LocalContext.current.contentResolver
                status = "Selected file: ${uri.lastPathSegment ?: "Roblox place"}"
                importedName = uri.lastPathSegment ?: "Imported place"

                val bytes = resolver.openInputStream(uri)?.use {
                    it.readBytes()
                } ?: byteArrayOf()

                if (bytes.isNotEmpty() &&
                    bytes[0] == '<'.code.toByte()
                ) {
                    importedText = bytes.toString(Charsets.UTF_8)
                    status = "XML place file selected. Full Roblox compatibility is not guaranteed."
                } else {
                    importedText = ""
                    status = "Binary place retained as a selected document. Binary parsing is not implemented."
                }
            } catch (e: Exception) {
                status = "Import error: ${e.message}"
            }
        }
    }

    val saveFile = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val context = androidx.compose.ui.platform.LocalContext.current
                context.contentResolver.openOutputStream(uri)?.use {
                    it.write(source.toByteArray())
                }
                status = "Script exported."
            } catch (e: Exception) {
                status = "Export error: ${e.message}"
            }
        }
    }

    Scaffold(
        containerColor = Color(0xFF0A0D16),
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF111625),
                contentColor = Color.White
            ) {
                val items = listOf(
                    StudioScreen.HOME,
                    StudioScreen.EDITOR,
                    StudioScreen.EXPLORER,
                    StudioScreen.MCP,
                    StudioScreen.PUBLISH
                )

                items.forEach { item ->
                    NavigationBarItem(
                        selected = screen == item,
                        onClick = { screen = item },
                        icon = {
                            Text(
                                when (item) {
                                    StudioScreen.HOME -> "⌂"
                                    StudioScreen.EDITOR -> "</>"
                                    StudioScreen.EXPLORER -> "▤"
                                    StudioScreen.MCP -> "⌘"
                                    else -> "↑"
                                },
                                fontSize = 17.sp
                            )
                        },
                        label = {
                            Text(item.label, fontSize = 10.sp)
                        }
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Header(
                onAccount = { screen = StudioScreen.ACCOUNT }
            )

            when (screen) {
                StudioScreen.HOME -> HomeScreen(
                    projectName = projectName,
                    onNameChange = { projectName = it },
                    projectCreated = projectCreated,
                    onCreate = {
                        if (projectName.isNotBlank()) {
                            projectCreated = true
                            status = "Workspace created."
                            screen = StudioScreen.EDITOR
                        }
                    },
                    onImport = {
                        openFile.launch(arrayOf("*/*"))
                    },
                    importedName = importedName,
                    status = status
                )

                StudioScreen.EDITOR -> EditorScreen(
                    projectName = projectName,
                    source = source,
                    onSourceChange = { source = it },
                    onSave = {
                        saveFile.launch("Script.lua")
                    },
                    onRun = {
                        status = "Luau execution requires a Luau runtime. This editor does not execute scripts."
                    },
                    status = status
                )

                StudioScreen.EXPLORER -> ExplorerScreen(
                    importedName = importedName,
                    onImport = { openFile.launch(arrayOf("*/*")) },
                    importedText = importedText
                )

                StudioScreen.MCP -> McpScreen(
                    endpoint = endpoint,
                    onEndpointChange = { endpoint = it },
                    status = status,
                    onConnect = {
                        status = if (endpoint.startsWith("https://") ||
                            endpoint.startsWith("http://")) {
                            "Endpoint saved. MCP transport is not connected yet."
                        } else {
                            "Enter a valid HTTP or HTTPS endpoint."
                        }
                    }
                )

                StudioScreen.ACCOUNT -> AccountScreen(
                    accountInfo = accountInfo,
                    onAccountInfo = { accountInfo = it },
                    status = status
                )

                StudioScreen.PUBLISH -> PublishScreen(
                    projectCreated = projectCreated,
                    status = status,
                    onPublish = {
                        status = "Publishing is unavailable until Roblox OAuth and Open Cloud publishing are integrated."
                    }
                )
            }

            Spacer(Modifier.height(8.dp))
            StatusBar(status)
        }
    }
}

@Composable
private fun Header(onAccount: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                "ROBOSTUDIO",
                color = Color(0xFFE9EAF5),
                fontSize = 21.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.3.sp
            )
            Text(
                "MOBILE CREATOR",
                color = Color(0xFF9B8BCE),
                fontSize = 10.sp,
                letterSpacing = 2.sp
            )
        }

        OutlinedButton(onClick = onAccount) {
            Text("Account")
        }
    }
}

@Composable
private fun HomeScreen(
    projectName: String,
    onNameChange: (String) -> Unit,
    projectCreated: Boolean,
    onCreate: () -> Unit,
    onImport: () -> Unit,
    importedName: String,
    status: String
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 20.dp)
    ) {
        item {
            CardPanel {
                Text(
                    "Create something.",
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Your Roblox development workspace, designed for Android.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = projectName,
                    onValueChange = onNameChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Project name") },
                    singleLine = true
                )

                Button(
                    onClick = onCreate,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (projectCreated) "Open project" else "＋ Create project")
                }

                OutlinedButton(
                    onClick = onImport,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Import .rbxl / .rbxlx")
                }
            }
        }

        item {
            SectionTitle("WORKSPACE")
        }

        item {
            CardPanel {
                Text("Recent project", fontWeight = FontWeight.Bold)
                Text(
                    if (projectCreated) projectName else "No project created yet",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            CardPanel {
                Text("Imported document", fontWeight = FontWeight.Bold)
                Text(
                    importedName,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            SectionTitle("TOOLS")
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FeatureCard("Luau", "Script editor", Modifier.weight(1f))
                FeatureCard("MCP", "AI connection", Modifier.weight(1f))
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FeatureCard("Explorer", "Object tree", Modifier.weight(1f))
                FeatureCard("Publish", "Cloud workflow", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun EditorScreen(
    projectName: String,
    source: String,
    onSourceChange: (String) -> Unit,
    onSave: () -> Unit,
    onRun: () -> Unit,
    status: String
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(projectName, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("Script.lua  •  Luau", color = Color(0xFF9B8BCE))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onSave) {
                Text("Export script")
            }
            OutlinedButton(onClick = onRun) {
                Text("Run")
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF111827)
            )
        ) {
            Column(Modifier.padding(12.dp)) {
                Text(
                    "SOURCE EDITOR",
                    color = Color(0xFF67E8F9),
                    fontSize = 11.sp,
                    letterSpacing = 1.5.sp
                )
                Spacer(Modifier.height(10.dp))

                BasicTextField(
                    value = source,
                    onValueChange = onSourceChange,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Transparent),
                    textStyle = androidx.compose.ui.text.TextStyle(
                        color = Color(0xFFE2E8F0),
                        fontSize = 14.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 21.sp
                    ),
                    cursorBrush = androidx.compose.ui.graphics.SolidColor(
                        Color(0xFFA78BFA)
                    )
                )
            }
        }

        Text(
            "Editor only • No Luau runtime connected",
            color = Color(0xFFFBBF24),
            fontSize = 11.sp
        )
    }
}

@Composable
private fun ExplorerScreen(
    importedName: String,
    onImport: () -> Unit,
    importedText: String
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Explorer", fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text(
                "Project object hierarchy",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            CardPanel {
                Text("Workspace", fontWeight = FontWeight.Bold)
                ExplorerRow("▸", "Workspace", "Service")
                ExplorerRow("▸", "Players", "Service")
                ExplorerRow("▸", "Lighting", "Service")
                ExplorerRow("▸", "ReplicatedStorage", "Service")
                ExplorerRow("▸", "ServerScriptService", "Service")
                ExplorerRow("▸", "StarterGui", "Service")
                ExplorerRow("▸", "StarterPack", "Service")
            }
        }

        item {
            Button(onClick = onImport, modifier = Modifier.fillMaxWidth()) {
                Text("Choose Roblox place file")
            }
        }

        item {
            CardPanel {
                Text("Selected file", fontWeight = FontWeight.Bold)
                Text(importedName, color = MaterialTheme.colorScheme.secondary)
                Text(
                    if (importedText.isNotEmpty()) {
                        "XML text detected (${importedText.length} characters). This is not a full Roblox place parser."
                    } else {
                        "No readable XML content loaded."
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ExplorerRow(symbol: String, name: String, type: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(symbol, color = Color(0xFFA78BFA))
        Spacer(Modifier.width(10.dp))
        Text(name, modifier = Modifier.weight(1f))
        Text(type, color = Color(0xFF8492AA), fontSize = 11.sp)
    }
}

@Composable
private fun McpScreen(
    endpoint: String,
    onEndpointChange: (String) -> Unit,
    status: String,
    onConnect: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("MCP Connections", fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text(
            "Configure a Model Context Protocol server.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        CardPanel {
            Text("Server endpoint", fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = endpoint,
                onValueChange = onEndpointChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("https://example.com/mcp") },
                singleLine = true
            )
            Button(
                onClick = onConnect,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Validate endpoint")
            }
        }

        CardPanel {
            Text("Connection status", fontWeight = FontWeight.Bold)
            Text(
                status,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                "MCP transport, authentication and tool discovery still need implementation.",
                color = Color(0xFFFBBF24),
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun AccountScreen(
    accountInfo: String,
    onAccountInfo: (String) -> Unit,
    status: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Account", fontSize = 25.sp, fontWeight = FontWeight.Bold)

        CardPanel {
            Text("Roblox authorization", fontWeight = FontWeight.Bold)
            Text(
                accountInfo,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                "Official OAuth 2.0 with PKCE must be configured using a registered application and redirect URI.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                "Never enter your .ROBLOSECURITY cookie or paste a private session token into this app.",
                color = Color(0xFFFBBF24),
                fontSize = 12.sp
            )
            OutlinedButton(
                onClick = {
                    onAccountInfo("OAuth not configured")
                }
            ) {
                Text("Check authorization setup")
            }
        }

        CardPanel {
            Text("Security", fontWeight = FontWeight.Bold)
            Text(
                "No credential is saved by this starter app.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PublishScreen(
    projectCreated: Boolean,
    status: String,
    onPublish: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Publishing", fontSize = 25.sp, fontWeight = FontWeight.Bold)

        CardPanel {
            Text("Roblox Open Cloud", fontWeight = FontWeight.Bold)
            Text(
                "Publishing requires authorized Open Cloud access, a supported place publishing endpoint, and a valid place/universe identifier.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(
                onClick = onPublish,
                enabled = projectCreated,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Prepare publishing")
            }
        }

        CardPanel {
            Text("Current status", fontWeight = FontWeight.Bold)
            Text(status, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Text(
            "This screen does not upload or publish a Roblox experience yet.",
            color = Color(0xFFFBBF24),
            fontSize = 12.sp
        )
    }
}

@Composable
private fun CardPanel(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF151A29)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content
        )
    }
}

@Composable
private fun FeatureCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF151A29)
        )
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(title, fontWeight = FontWeight.Bold)
            Text(
                subtitle,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SectionTitle(value: String) {
    Text(
        value,
        color = Color(0xFFA78BFA),
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.8.sp
    )
}

@Composable
private fun StatusBar(value: String) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        color = Color(0xFF151A29),
        shape = RoundedCornerShape(10.dp)
    ) {
        Text(
            value,
            modifier = Modifier.padding(10.dp),
            fontSize = 11.sp,
            color = Color(0xFFB7C2D8)
        )
    }
}

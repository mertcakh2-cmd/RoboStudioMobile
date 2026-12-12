package com.mert.robostudio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mert.robostudio.editor.EditorState
import com.mert.robostudio.languages.CodeLanguage

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFFB5F36A),
                    secondary = Color(0xFF8ED7B5),
                    background = Color(0xFF101310),
                    surface = Color(0xFF191E19)
                )
            ) {
                RoboStudioApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RoboStudioApp() {
    val context = LocalContext.current
    val editor = remember { EditorState() }
    var languageMenu by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf("Editor") }

    val openFile = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val content = context.contentResolver.openInputStream(uri)
                    ?.bufferedReader()?.use { it.readText() }
                    ?: error("Unable to read file")

                val name = uri.lastPathSegment
                    ?.substringAfterLast('/')
                    ?.substringAfterLast(':')
                    ?: "Imported.${editor.language.extension}"

                editor.loadFile(name, content)
            }.onFailure {
                editor.status = "Open failed: ${it.message}"
            }
        }
    }

    val saveFile = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use {
                    it.write(editor.source.toByteArray(Charsets.UTF_8))
                } ?: error("Unable to write file")
                editor.status = "Saved ${editor.fileName}"
            }.onFailure {
                editor.status = "Save failed: ${it.message}"
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("RoboStudio", fontWeight = FontWeight.Bold)
                        Text(
                            "MOBILE DEVELOPMENT STUDIO",
                            fontSize = 9.sp,
                            letterSpacing = 2.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                actions = {
                    TextButton(onClick = { showAbout = true }) {
                        Text("ABOUT")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                listOf("Home", "Editor", "Projects", "Tools").forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = {
                            Text(
                                when (tab) {
                                    "Home" -> "⌂"
                                    "Editor" -> "</>"
                                    "Projects" -> "▤"
                                    else -> "⚙"
                                }
                            )
                        },
                        label = { Text(tab) }
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (selectedTab == "Home") {
                HomePanel(onOpenEditor = { selectedTab = "Editor" })
            } else if (selectedTab == "Projects") {
                ProjectsPanel(
                    onCreate = {
                        editor.selectLanguage(it)
                        selectedTab = "Editor"
                    }
                )
            } else if (selectedTab == "Tools") {
                ToolsPanel()
            } else {
                EditorPanel(
                    editor = editor,
                    languageMenu = languageMenu,
                    onLanguageMenu = { languageMenu = it },
                    onOpen = { openFile.launch(arrayOf("*/*")) },
                    onSave = {
                        saveFile.launch(editor.fileName)
                    }
                )
            }
        }
    }

    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            title = { Text("RoboStudio Mobile") },
            text = {
                Text(
                    "A mobile coding workspace for Kotlin, Java, C, C++, Lua and Rust.\n\n" +
                    "The editor supports source editing and file import/export. " +
                    "Compilers and runtimes must be integrated separately."
                )
            },
            confirmButton = {
                TextButton(onClick = { showAbout = false }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun HomePanel(onOpenEditor: () -> Unit) {
    SectionTitle("Welcome back")
    Text(
        "Your mobile development workspace.",
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(8.dp))
    LanguageGrid()
    Button(onClick = onOpenEditor, modifier = Modifier.fillMaxWidth()) {
        Text("Open Code Editor")
    }
    InfoCard(
        "Workspace",
        "Create and edit source files across six programming languages."
    )
}

@Composable
private fun LanguageGrid() {
    val languages = CodeLanguage.entries
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        languages.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { language ->
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text(
                                language.displayName,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                ".${language.extension}",
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ProjectsPanel(onCreate: (CodeLanguage) -> Unit) {
    SectionTitle("New source file")
    Text("Choose a language to create a starter file.")
    CodeLanguage.entries.forEach { language ->
        Card(
            modifier = Modifier.fillMaxWidth(),
            onClick = { onCreate(language) }
        ) {
            Row(
                Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(language.displayName, fontWeight = FontWeight.Bold)
                    Text(
                        language.description,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                }
                Text(
                    ".${language.extension}",
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun EditorPanel(
    editor: EditorState,
    languageMenu: Boolean,
    onLanguageMenu: (Boolean) -> Unit,
    onOpen: () -> Unit,
    onSave: () -> Unit
) {
    SectionTitle("Code Editor")

    Card {
        Column(Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box {
                    OutlinedButton(onClick = { onLanguageMenu(true) }) {
                        Text(editor.language.displayName)
                        Text("  ▾")
                    }
                    DropdownMenu(
                        expanded = languageMenu,
                        onDismissRequest = { onLanguageMenu(false) }
                    ) {
                        CodeLanguage.entries.forEach { language ->
                            DropdownMenuItem(
                                text = { Text(language.displayName) },
                                onClick = {
                                    editor.selectLanguage(language)
                                    onLanguageMenu(false)
                                }
                            )
                        }
                    }
                }
                Text(
                    editor.fileName,
                    modifier = Modifier.weight(1f),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(12.dp))

            BasicTextField(
                value = editor.source,
                onValueChange = {
                    editor.source = it
                    editor.status = "Modified"
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 340.dp)
                    .background(
                        Color(0xFF0B100D),
                        RoundedCornerShape(10.dp)
                    )
                    .padding(14.dp),
                textStyle = TextStyle(
                    color = Color(0xFFD5E6D8),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                ),
                cursorBrush = androidx.compose.ui.graphics.SolidColor(
                    Color(0xFFB5F36A)
                ),
                decorationBox = { innerTextField ->
                    Box {
                        if (editor.source.isEmpty()) {
                            Text(
                                "Start writing code...",
                                color = Color.Gray,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        innerTextField()
                    }
                }
            )

            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onOpen,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Open")
                }
                Button(
                    onClick = onSave,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Save")
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        editor.reset()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Reset")
                }
                OutlinedButton(
                    onClick = {
                        editor.status =
                            "Run requires an installed language runtime."
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Run")
                }
            }
        }
    }

    Text(
        editor.status,
        color = MaterialTheme.colorScheme.primary,
        fontSize = 12.sp
    )

    InfoCard(
        "Editor information",
        "Current language: ${editor.language.displayName}\n" +
        "File extension: .${editor.language.extension}\n" +
        "Encoding: UTF-8"
    )
}

@Composable
private fun ToolsPanel() {
    SectionTitle("Development tools")
    InfoCard(
        "Source editor",
        "Edit and save source files in all six supported languages."
    )
    InfoCard(
        "Import / Export",
        "Open existing source files and save your work through Android's file picker."
    )
    InfoCard(
        "Build system",
        "Compiler integrations are separate modules. A language selector does not itself compile or execute code."
    )
    InfoCard(
        "Roblox development",
        "Luau source editing is available. A complete Roblox Studio engine, simulator and publishing pipeline are not included."
    )
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        title,
        fontSize = 23.sp,
        fontWeight = FontWeight.Bold
    )
}

@Composable
private fun InfoCard(title: String, description: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(5.dp))
            Text(
                description,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp
            )
        }
    }
}

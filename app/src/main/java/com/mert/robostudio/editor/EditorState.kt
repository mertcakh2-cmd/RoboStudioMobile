package com.mert.robostudio.editor

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.mert.robostudio.languages.CodeLanguage

class EditorState {
    var language by mutableStateOf(CodeLanguage.KOTLIN)
    var fileName by mutableStateOf("Main.kt")
    var source by mutableStateOf(CodeLanguage.KOTLIN.template)
    var status by mutableStateOf("Ready")

    fun selectLanguage(next: CodeLanguage) {
        language = next
        fileName = "Main.${next.extension}"
        source = next.template
        status = "${next.displayName} selected"
    }

    fun loadFile(name: String, content: String) {
        fileName = name
        source = content
        val detected = name.substringAfterLast('.', "")
        CodeLanguage.fromExtension(detected)?.let { language = it }
        status = "Opened $name"
    }

    fun reset() {
        source = language.template
        fileName = "Main.${language.extension}"
        status = "New ${language.displayName} file"
    }
}

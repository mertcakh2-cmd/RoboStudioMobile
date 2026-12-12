package com.mert.robostudio.languages

enum class CodeLanguage(
    val displayName: String,
    val extension: String,
    val description: String,
    val template: String
) {
    KOTLIN(
        "Kotlin", "kt", "Modern Android and JVM development",
        """fun main() {
    println("Hello from Kotlin!")
}
"""
    ),
    JAVA(
        "Java", "java", "Object-oriented JVM development",
        """public class Main {
    public static void main(String[] args) {
        System.out.println("Hello from Java!");
    }
}
"""
    ),
    C(
        "C", "c", "Native systems programming",
        """#include <stdio.h>

int main(void) {
    printf("Hello from C!\n");
    return 0;
}
"""
    ),
    CPP(
        "C++", "cpp", "Native and object-oriented development",
        """#include <iostream>

int main() {
    std::cout << "Hello from C++!" << std::endl;
    return 0;
}
"""
    ),
    LUA(
        "Lua", "lua", "Scripting and game development",
        """local message = "Hello from Lua!"
print(message)
"""
    ),
    RUST(
        "Rust", "rs", "Memory-safe systems programming",
        """fn main() {
    println!("Hello from Rust!");
}
"""
    );

    companion object {
        fun fromExtension(extension: String): CodeLanguage? {
            val ext = extension.trim().removePrefix(".").lowercase()
            return entries.firstOrNull { it.extension == ext }
        }
    }
}

data class ProjectFile(
    val name: String,
    val language: CodeLanguage,
    val content: String
)

object LanguageSupport {
    val languages = CodeLanguage.entries.toList()

    fun createFile(language: CodeLanguage, projectName: String = "Main"): ProjectFile {
        val safeName = projectName
            .replace(Regex("[^A-Za-z0-9_-]"), "")
            .ifBlank { "Main" }

        return ProjectFile(
            name = "$safeName.${language.extension}",
            language = language,
            content = language.template
        )
    }

    fun detectLanguage(fileName: String): CodeLanguage? {
        val extension = fileName.substringAfterLast('.', "")
        return CodeLanguage.fromExtension(extension)
    }
}

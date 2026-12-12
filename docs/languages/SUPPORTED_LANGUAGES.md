# Supported source languages

| Language | Extension | Editor template |
|---|---|---|
| Kotlin | .kt | Yes |
| Java | .java | Yes |
| C | .c | Yes |
| C++ | .cpp | Yes |
| Lua | .lua | Yes |
| Rust | .rs | Yes |

## Current capabilities

- Language selection
- Starter source templates
- Source editing
- File import
- File export
- Extension detection

## Runtime integration status

The editor does not claim to compile or execute these languages yet.

Future integrations:

- Kotlin / Java: JDK and Android build tooling
- C / C++: Android NDK and Clang
- Lua: embedded Lua runtime
- Rust: Rust target toolchain and Android linker configuration

Each runtime needs its own build, execution, permissions and error-reporting implementation.

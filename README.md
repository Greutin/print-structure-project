# 📂 Project Tree Printer

A simple Java utility that prints a project or directory structure to the console.
Useful for quickly exploring codebases, documenting project layouts, or checking directory contents.

---

## 🚀 Features

* Prints folder and file structure in ASCII format.
* Counts the number of files and folders.
* Ignores technical folders and files (e.g., `.git`, `node_modules`, `*.class`).
* Accepts path as a command-line argument.
* Supports limiting tree depth via `--max-depth`.
* UTF-8 output for proper character rendering.

---

# 🔧 Build and Run (Gradle)

### 1) Build (using Gradle Wrapper)

Linux / macOS:

```bash
./gradlew clean build
```

Windows (PowerShell / CMD):

```cmd
.\gradlew.bat clean build
```

### 2) Run via Gradle (recommended for development)

Use `run` and pass program arguments with `--args`. Put all arguments as a single string.

Linux / macOS:

```bash
./gradlew run --args="--max-depth=2 ./myproject"
```

Windows (PowerShell / CMD):

```cmd
.\gradlew.bat run --args="--max-depth=2 .\myproject"
```

### 3) Run the produced JAR

If you prefer to run the built JAR directly:

```bash
java -jar build/libs/<your-artifact-name>.jar --max-depth=2 ./myproject
```

Replace `<your-artifact-name>.jar` with the actual filename produced by Gradle (check `build/libs/`).

### Windows console note

If tree characters display incorrectly on Windows consoles, set UTF-8 code page before running:

```cmd
chcp 65001
```

---

## ⚙️ Arguments and Options

* `[path]` — path to the directory (default is current directory `.`).
* `--help` — show usage help.
* `--max-depth=N` — limit tree depth (e.g., `--max-depth=2`).
* `--all` — show hidden files and directories.
* `--no-stats` — disable statistics output (tree only).
* `--ascii` — Use ASCII characters (+--, |--) instead of Unicode.
* `--ignore-file` — Path to custom ignore rules.
* `--no-default-ignore` — Clear default ignore rules.

---

## 📖 Examples

### Print project structure

```bash
java -jar build/libs/<your-artifact-name>.jar ./myproject
```

Output:

```
Project structure: ...\print-structure-project\.

+-- .
    |-- gradle
    |   +-- wrapper
    |       +-- gradle-wrapper.properties
    |-- src
    |   |-- main
    |   |   |-- java
    |   |   |   +-- com
    |   |   |       +-- dbakanov
    |   |   |           +-- Main.java
    |   |   +-- resources
    |   +-- test
    |       |-- java
    |       +-- resources
    |-- .gitignore
    |-- README.md
    |-- build.gradle.kts
    |-- customignore
    |-- gradlew
    |-- gradlew.bat
    +-- settings.gradle.kts

Statistics:
Folders: 12
Files: 9
Total: 21

```

### Limit depth

```bash
java -jar build/libs/<your-artifact-name>.jar ./myproject --max-depth=2 
```

---

## 📦 Ignored directories

By default, the following directories are excluded:

```
.git, .idea, node_modules, target, build, out, .gradle, .settings,
bin, __pycache__, .vscode, .vs, dist, .venv
```

## 📦 Ignored file extensions

By default, files with these extensions are excluded:

```
.class, .jar, .war, .ear, .zip, .tar, .gz, .rar, .iml
```

## 📦 Custom ignored rules

You can specify custom ignore rules using a separate configuration file with the `--ignore-file` flag.

### Usage
```bash
java -jar tree-printer.jar --ignore-file=.treeignore
```

### File Format
Create a `.treeignore` file with the following format:
```
# Ignore directories (end with /)
bin/
test/

# Ignore file extensions (start with .)
.log
.tmp

# Ignore specific files
README.md
config.ini
```

### Example
```bash
java -jar tree-printer.jar --ignore-file=.treeignore --max-depth=3
```

### Output Example
```
Project structure: ...\print-structure-project\.

+-- .
    |-- gradle
    |   +-- wrapper
    |       +-- gradle-wrapper.properties
    |-- src
    |   +-- main
    |       |-- java
    |       |   +-- com
    |       |       +-- dbakanov
    |       |           +-- Main.java
    |       +-- resources
    |-- .gitignore
    |-- build.gradle.kts
    |-- customignore
    |-- gradlew
    |-- gradlew.bat
    +-- settings.gradle.kts

Statistics:
Folders: 9
Files: 8
Total: 17

```
In this example, the `bin/`, `test/` directories, `.log`, `.tmp` files, and `README.md`, `config.ini` files were excluded based on the rules in `.treeignore`.

---
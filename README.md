# javafx-maven-plugin

[![Latest version](https://img.shields.io/github/v/release/bsels/javafx-maven-plugin?color=blue&label=GitHub+Tag&logo=GitHub)](https://github.com/bsels/javafx-maven-plugin/releases)
[![Maven Central Version](https://img.shields.io/maven-central/v/io.github.bsels/javafx-maven-plugin?color=blue&label=Maven+Central&logo=apachemaven)](https://search.maven.org/artifact/io.github.bsels/javafx-maven-plugin)

[![Push create release](https://github.com/bsels/javafx-maven-plugin/actions/workflows/push-release.yaml/badge.svg)](https://github.com/bsels/javafx-maven-plugin/actions/workflows/push-release.yaml)
[![Release Build](https://github.com/bsels/javafx-maven-plugin/actions/workflows/release-build.yaml/badge.svg?event=release)](https://github.com/bsels/javafx-maven-plugin/actions/workflows/release-build.yaml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
![Java Version 25](https://img.shields.io/badge/Java_Version-25-purple?logo=data:image/svg+xml;base64,PHN2ZyBoZWlnaHQ9IjIwMHB4IiB3aWR0aD0iMjAwcHgiIHZlcnNpb249IjEuMSIgaWQ9IkNhcGFfMSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIiB4bWxuczp4bGluaz0iaHR0cDovL3d3dy53My5vcmcvMTk5OS94bGluayIgdmlld0JveD0iMCAwIDUwMi42MzIgNTAyLjYzMiIgeG1sOnNwYWNlPSJwcmVzZXJ2ZSIgZmlsbD0iIzAwMDAwMCI+PGcgaWQ9IlNWR1JlcG9fYmdDYXJyaWVyIiBzdHJva2Utd2hpdGVpZHRoPSIwIj48L2c+PGcgaWQ9IlNWR1JlcG9fdHJhY2VyQ2FycmllciIgc3Ryb2tlLWxpbmVjYXA9InJvdW5kIiBzdHJva2UtbGluZWpvaW49InJvdW5kIj48L2c+PGcgaWQ9IlNWR1JlcG9faWNvbkNhcnJpZXIiPiA8Zz4gPGc+IDxwYXRoIHN0eWxlPSJmaWxsOndoaXRlOyIgZD0iTTI0MC44NjQsMjY5Ljg5NGMwLDAtMjguMDItNTMuOTkyLTI2Ljk4NS05My40NDVjMC43NTUtMjguMTkzLDY0LjMyNC01Ni4wNjIsODkuMjgxLTk2LjUyOSBDMzI4LjA3NCwzOS40MzEsMzAwLjA1NCwwLDMwMC4wNTQsMHM2LjIzNCwyOS4wNzctMTAuMzc2LDU5LjE0N2MtMTYuNjA5LDMwLjExMy03Ny45MTQsNDcuNzc5LTEwMS43NDksOTkuNjc5IFMyNDAuODY0LDI2OS44OTQsMjQwLjg2NCwyNjkuODk0eiI+PC9wYXRoPiA8cGF0aCBzdHlsZT0iZmlsbDp3aGl0ZTsiIGQ9Ik0zNDUuNzQxLDEwNS44NjljMCwwLTk1LjQ5NCwzNi4zNDctOTUuNDk0LDc3Ljg0OWMwLDQxLjU0NSwyNS45MjgsNTUuMDI3LDMwLjExMyw2OC41MDkgYzQuMTQyLDEzLjUyNS03LjI2OSwzNi4zNDctNy4yNjksMzYuMzQ3czM3LjM2MS0yNS45NSwzMS4xMDUtNTYuMDYyYy02LjIzNC0zMC4xMTMtMzUuMjktMzkuNDc1LTE4LjY1OS02OS41NDQgQzI5Ni42NDYsMTQyLjc5OSwzNDUuNzQxLDEwNS44NjksMzQ1Ljc0MSwxMDUuODY5eiI+PC9wYXRoPiA8cGF0aCBzdHlsZT0iZmlsbDp3aGl0ZTsiIGQ9Ik0yMzAuNTEsMzI0Ljc0OGM4OC4yNDYtMy4xNDksMTIwLjQzLTMwLjk5NywxMjAuNDMtMzAuOTk3IGMtNTcuMDc2LDE1LjU1My0yMDguNjU0LDE0LjUzOS0yMDkuNzExLDMuMTI4Yy0xLjAxNC0xMS40MTEsNDYuNzAxLTIwLjc3Myw0Ni43MDEtMjAuNzczcy03NC43MjEsMC04MC45NTUsMTguNjggQzEwMC43NCwzMTMuNDY3LDE0Mi4zMjgsMzI3LjgzMywyMzAuNTEsMzI0Ljc0OHoiPjwvcGF0aD4gPHBhdGggc3R5bGU9ImZpbGw6d2hpdGU7IiBkPSJNMzU4LjE4NywzNjguNDk0YzAsMCw4Ni4zNjktMTguNDIxLDc3LjgyNy02NS4zMzhjLTEwLjM1NC01Ny4xMTktNzAuNTgtMjQuOTM2LTcwLjU4LTI0LjkzNiBzNDIuNjAyLDAsNDYuNzIyLDI1LjkyOEM0MTYuMzIsMzMwLjA5OCwzNTguMTg3LDM2OC40OTQsMzU4LjE4NywzNjguNDk0eiI+PC9wYXRoPiA8cGF0aCBzdHlsZT0iZmlsbDp3aGl0ZTsiIGQ9Ik0zMTUuNjI4LDM0My42MDFjMCwwLTIxLjc2NSw1LjcxNi01NC4wMTMsOS4zNGMtNDMuMjI4LDQuODUzLTk1LjQ5NCwxLjAxNC05OS42NTctNi4yNTYgYy00LjA5OC03LjI2OSw3LjI2OS0xMS40MTEsNy4yNjktMTEuNDExYy01MS45MjEsMTIuNDY4LTIzLjUxMiwzNC4yMzMsMzcuMzM5LDM4LjQxOGM1Mi4xNTgsMy41NTksMTI5Ljc5MS0xNS41NzQsMTI5Ljc5MS0xNS41NzQgTDMxNS42MjgsMzQzLjYwMXoiPjwvcGF0aD4gPHBhdGggc3R5bGU9ImZpbGw6d2hpdGU7IiBkPSJNMTgxLjczOCwzODguOTQzYzAsMC0yMy41NTUsMC42NjktMjQuOTM2LDEzLjEzN2MtMS4zNTksMTIuMzgyLDE0LjQ5NiwyMy41MTIsNzIuNjUsMjYuOTY0IGM1OC4xMzMsMy40NTEsOTguOTg4LTE1Ljg5OCw5OC45ODgtMTUuODk4bC0yNi4yOTUtMTUuOTYyYzAsMC0xNi42MzEsMy40OTQtNDIuMjM2LDYuOTQ2IGMtMjUuNjI2LDMuNDczLTc4LjE3My0yLjc4My04MC4yNDMtNy41OTNDMTc3LjU1MywzOTEuNjgyLDE4MS43MzgsMzg4Ljk0MywxODEuNzM4LDM4OC45NDN6Ij48L3BhdGg+IDxwYXRoIHN0eWxlPSJmaWxsOndoaXRlOyIgZD0iTTQwNy45OTQsNDQ1LjAwNWM4Ljk5NS05LjcwNy0yLjc4My0xNy4zMjEtMi43ODMtMTcuMzIxczQuMTQyLDQuODUzLTEuMzM3LDEwLjM3NiBjLTUuNTQ0LDUuNTIyLTU2LjA4NCwxOS4zNDktMTM3LjA2MSwyMy41MTJjLTgwLjk1NSw0LjE2My0xNjguODU2LTcuNjE1LTE3MS42MzktMTcuOTkgYy0yLjY5Ni0xMC4zNzYsNDUuMDE4LTE4LjY1OSw0NS4wMTgtMTguNjU5Yy01LjUyMiwwLjY5LTcxLjk2LDIuMDcxLTc0LjA3NCwyMC4wODJjLTIuMDcxLDE3Ljk2OCwyOS4wNTYsMzIuNTA3LDE1My42NywzMi41MDcgQzM0NC4zMzksNDc3LjQ5MSwzOTkuMDQyLDQ1NC42NDcsNDA3Ljk5NCw0NDUuMDA1eiI+PC9wYXRoPiA8cGF0aCBzdHlsZT0iZmlsbDp3aGl0ZTsiIGQ9Ik0zNTkuNTY4LDQ4NS44MTdjLTU0LjY4MiwxMS4wNDQtMjIwLjczNCw0LjA3Ny0yMjAuNzM0LDQuMDc3czEwNy45MTksMjUuNjI2LDIzMS4xMDksNC4xODUgYzU4Ljg4OC0xMC4yNjgsNjIuMzE4LTM4Ljc2Myw2Mi4zMTgtMzguNzYzUzQxNC4yNSw0NzQuNzA4LDM1OS41NjgsNDg1LjgxN3oiPjwvcGF0aD4gPC9nPiA8Zz4gPC9nPiA8Zz4gPC9nPiA8Zz4gPC9nPiA8Zz4gPC9nPiA8Zz4gPC9nPiA8Zz4gPC9nPiA8Zz4gPC9nPiA8Zz4gPC9nPiA8Zz4gPC9nPiA8Zz4gPC9nPiA8Zz4gPC9nPiA8Zz4gPC9nPiA8Zz4gPC9nPiA8Zz4gPC9nPiA8Zz4gPC9nPiA8L2c+IDwvZz48L3N2Zz4=)

A concise Maven plugin that has been inspired from the JavaFX Maven Plugin
([openjfx/javafx‑maven‑plugin](https://github.com/openjfx/javafx-maven-plugin)) for the `jlink` and `run` goals.

## Features

| Goal              | What it does                                                                                                                                                                                                                                                                       | Typical use‑case                                                                                                                                                                  |
|-------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **`fxml-source`** | Converts each **FXML** file in the project into a corresponding **Java source file**. The generated classes expose the UI structure as plain Java code, which can be compiled together with the rest of the project.                                                               | When you want compile‑time safety for FXML bindings, avoid runtime loading of FXML resources, or need to ship a pure‑Java UI without external `.fxml` files.                      |
| **`jlink`**       | Invokes the **`jlink`** tool to create a **stand‑alone, custom runtime image** that contains only the modules required by the application. The result is a self‑contained directory (or installer) that can be distributed and run on target machines without a pre‑installed JDK. | Packaging a production‑ready JavaFX application that should run out‑of‑the‑box on end‑users’ computers, minimizing size and eliminating the need for a separate JRE installation. |
| **`run`**         | Executes the project in the development environment using the same launch logic provided by the upstream **JavaFX Maven Plugin**. It assembles the module path, sets up the JavaFX runtime, and starts the main class so you can iterate quickly while coding.                     | During development, to test UI changes, verify module configurations, or debug the application without building a full distribution.                                              |

These three goals together give you a smooth workflow: generate type‑safe UI code (`fxml-source`), test and develop
rapidly (`run`), and finally produce a lean, portable executable bundle (`jlink`).

## Requirements—What does the plugin need?

- **Java version**: The codebase must be compiled and run on **Java 25 or later**.
  This ensures access to the latest language features, module system improvements, and the `jlink` tool enhancements
  introduced in recent JDK releases.
- **Application layout**: The `run` and `jlink` goals support both modular applications (with `module-info.java`) and
  classpath applications (without it). For classpath applications, JavaFX modules stay on the module path while
  application classes and ordinary dependencies use the classpath.
- **Classpath runtime images**: `jlink` cannot link automatic or unnamed modules. For classpath applications, the plugin
  links the JavaFX and Java SE modules, then copies the application output and ordinary dependencies into the image's
  `app/classpath` directory and creates a relocatable launcher. Dependencies with duplicate file names are kept in
  separate image entries.
- **FXML handling**:
    - All **FXML files** reference **classes that are part of the compiled classpath** (i.e., they must already be
      compiled into the module), or that can be compiled without the source code that needs to be generated (optimistic
      compilation: compiles everything that can be compiled without errors).
    - The **generic‑type references** used in those FXML files may reside in source code that has **not yet been
      compiled**; the plugin will generate the necessary Java source files that will require those classes to be
      part of the compilation classpath.

## fxml-source Maven Goal

The **`fxml-source`** goal converts JavaFX FXML files into plain‑Java source code during the **`generate‑sources`**
phase.
It is used to reduce runtime dependencies because the JavaFX FXML loader is not needed at runtime.

### What It Does

1. **Scans** one or more user‑specified directories for `*.fxml` files.
2. **Reads** each file into an intermediate representation (`FXMLReader`).
3. **Parses** the file into an `fxml.v2` document model (`FXMLDocumentParser`).
4. **Generates** Java source code (`FXMLSourceCodeBuilder`) that mirrors the FXML hierarchy (fields, methods, imports,
   resource bundle lookups, etc.).
5. **Writes/updates** the generated `.java` files (existing files are overwritten) into a configurable output folder
   and adds that folder to the project’s compiler source roots so the generated classes are compiled with the rest of
   the project.
6. **(Optional)** Extends class discovery with an optimistic in‑memory compilation step so the parser can resolve as
   many project classes as possible even if the project is not fully compiled yet.

### Key Configuration Parameters

| Parameter                            | Property                               | Required?      | Default                                             | Description                                                                                                                                                                                                |
|--------------------------------------|----------------------------------------|----------------|-----------------------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `project`                            | `${project}`                           | Yes (injected) | –                                                   | Maven project reference – used to add the generated source directory to the compile classpath.                                                                                                             |
| `fxmlDirectories`                    | (n/a; XML config)                      | Yes            | –                                                   | One or more `FXMLDirectory` entries that point to directories with `*.fxml` files. Each entry can also define an output package and exclusions (see below).                                                |
| `resourceBundleObject`               | `javafx.fxml.resourceBundleObject`     | No             | –                                                   | Fully‑qualified name of a resource‑bundle class used for i18n lookups inside the generated code.                                                                                                           |
| `generatedSourceDirectory`           | `javafx.fxml.generatedSourceDirectory` | Yes            | `${project.build.directory}/generated-sources/fxml` | Destination folder for the generated Java files.                                                                                                                                                           |
| `includeSourceFilesInClassDiscovery` | `javafx.fxml.include.source.discovery` | No             | `true`                                              | When `true`, the plugin performs an optimistic in‑memory compilation step to include as many project classes as possible in the discovery classpath (helpful when FXML references project types/generics). |
| `defaultCharset`                     | `javafx.fxml.charset`                  | Yes            | `UTF-8`                                             | Character set used to read the FXML files and to drive parsing/generation.                                                                                                                                 |
| `addGeneratedAnnotation`             | `javafx.fxml.add.generated.annotation` | No             | `true`                                              | When `true`, the plugin adds an `@Generated` marker to generated sources.                                                                                                                                  |

Each `FXMLDirectory` entry supports:

| `FXMLDirectory` field | Required? | Default      | Description                                                 |
|-----------------------|-----------|--------------|-------------------------------------------------------------|
| `directory`           | Yes       | –            | Directory containing FXML files to process.                 |
| `packageName`         | No        | (no package) | Package for the generated classes from this directory.      |
| `excludedFiles`       | No        | (empty)      | Paths (relative to `directory`) to exclude from processing. |

### Typical Usage in `pom.xml`

```xml

<build>
    <plugins>
        <plugin>
            <groupId>io.github.bsels</groupId>
            <artifactId>javafx-maven-plugin</artifactId>
            <version>2.2.5</version>

            <executions>
                <execution>
                    <id>generate-fxml-sources</id>
                    <goals>
                        <goal>fxml-source</goal>
                    </goals>
                    <phase>generate-sources</phase>
                    <configuration>
                        <fxmlDirectories>
                            <fxmlDirectory>
                                <!-- Where your .fxml files live -->
                                <directory>${project.basedir}/src/main/resources/fxml</directory>

                                <!-- Package for the generated classes from this directory -->
                                <packageName>com.myapp.ui.generated</packageName>

                                <!-- Optional: exclude specific files (relative to <directory>) -->
                                <excludedFiles>
                                    <excludedFile>legacy/OldView.fxml</excludedFile>
                                </excludedFiles>
                            </fxmlDirectory>
                        </fxmlDirectories>

                        <!-- Optional: custom resource bundle -->
                        <resourceBundleObject>com.myapp.i18n.Messages</resourceBundleObject>

                        <!-- Optional: class discovery from project sources (default: true) -->
                        <includeSourceFilesInClassDiscovery>true</includeSourceFilesInClassDiscovery>

                        <!-- Optional: parsing/generation charset (default: UTF-8) -->
                        <defaultCharset>UTF-8</defaultCharset>

                        <!-- Optional: add @Generated marker (default: true) -->
                        <addGeneratedAnnotation>true</addGeneratedAnnotation>
                    </configuration>
                </execution>
            </executions>
        </plugin>
    </plugins>
</build>
```

### When to Use It

- You want **type‑safe Java** access to UI components defined in FXML without a manual controller boilerplate.
- Your project relies heavily on **code generation** for UI scaffolding or wants to keep UI definitions declarative
  while still benefiting from IDE navigation and refactoring.
- You need automatic i18n support via a resource bundle that is wired into the generated code.

### Tips & Gotchas

- **Package name:** If omitted, generated classes end up in the root of the generated‑source folder, which can cause
  naming collisions.
- **Classpath:** Ensure any custom JavaFX controls or third‑party libraries used in the FXML are declared as Maven
  dependencies; otherwise class loading will fail.
- **Scripts and expressions:** Scripts and expression bindings (e.g., `<fx:script>`, `${...}`) are not supported yet.
- **Incremental builds:** The plugin does not currently check timestamps, so it regenerates all files on each run.
  Consider cleaning the generated folder only when necessary.
- **Use generics:** Generics need to be explicitly declared in the FXML file.
  This is done by XML comment: `<!-- generic <index>: <full.qualified.type> -->`, e.g.
  `<!-- generic 0: java.lang.Integer -->`.
- **Declare interfaces:** If the generated class should implement one or more interfaces,
  you must declare them in the FXML as XML comments.
  The supported format is:
    - `<!-- interface: <fully.qualified.InterfaceType> -->`
    - `<!-- interface: <fully.qualified.InterfaceType>; methods: <returnType> <methodName>(<paramType>, ...); ... -->`

  If the interface type can be resolved from the classpath, the plugin will reflectively discover its methods,
  and you can omit the `methods` part.
  If the interface type cannot be resolved during parsing (e.g., it is not yet compiled and cannot be found via class
  discovery), you must provide the `methods` signature list in the comment so the generator can still bind method
  references.

  Example:
    - `<!-- interface: com.myapp.ui.contracts.HasSave -->`
    - `<!-- interface: com.myapp.ui.contracts.HasLoad; methods: void load(java.lang.String); java.lang.String title() -->`

### Important changes in V2

This section describes differences between the current implementation (V2) and the README’s previous state (V1).

- **Configuration shape changed**: V2 uses `fxmlDirectories` (a list of `FXMLDirectory` entries) instead of single
  `fxmlDirectory` + top‑level `packageName`.
- **Per-directory exclusions**: V2 adds `excludedFiles` per `FXMLDirectory` to skip specific FXML files.
- **Source discovery default changed**: V2 enables optimistic class discovery by default via
  `includeSourceFilesInClassDiscovery` (`javafx.fxml.include.source.discovery`, default `true`).
- **New generation toggles**: V2 adds `defaultCharset` (`javafx.fxml.charset`) and `addGeneratedAnnotation`
  (`javafx.fxml.add.generated.annotation`).
- **Removed/obsolete options**: V1’s `debugInternalModel` and `fxmlParameterizations` are not part of the V2 mojo
  configuration surface.

### Example FXML File

```xml
<?xml version="1.0" encoding="UTF-8"?>

<?import javafx.geometry.Insets?>
<?import javafx.scene.control.Label?>
<?import javafx.scene.control.Spinner?>
<?import javafx.scene.layout.ColumnConstraints?>
<?import javafx.scene.layout.GridPane?>
<?import javafx.scene.layout.RowConstraints?>
<GridPane hgap="4.0" maxHeight="-Infinity" maxWidth="-Infinity" minHeight="-Infinity" minWidth="-Infinity"
          prefWidth="600.0" vgap="2.0" xmlns:fx="http://javafx.com/fxml/1" xmlns="http://javafx.com/javafx/17.0.12">
    <columnConstraints>
        <ColumnConstraints hgrow="NEVER"/>
        <ColumnConstraints hgrow="SOMETIMES" minWidth="10.0" prefWidth="100.0"/>
    </columnConstraints>
    <rowConstraints>
        <RowConstraints minHeight="10.0" prefHeight="30.0" vgrow="SOMETIMES"/>
        <RowConstraints minHeight="10.0" prefHeight="30.0" vgrow="SOMETIMES"/>
        <RowConstraints minHeight="10.0" prefHeight="30.0" vgrow="SOMETIMES"/>
    </rowConstraints>
    <children>
        <Label text="Integer spinner:"/>
        <Label text="Double spinner:" GridPane.rowIndex="1"/>
        <Label text="Enum spinner:" GridPane.rowIndex="2"/>
        <Spinner fx:id="spinnerInteger" maxWidth="1.7976931348623157E308" GridPane.columnIndex="1">
            <!-- generic 0: java.lang.Integer -->
        </Spinner>
        <Spinner fx:id="spinnerDouble" maxWidth="1.7976931348623157E308" GridPane.columnIndex="1" GridPane.rowIndex="1">
            <!-- generic 0: java.lang.Double -->
        </Spinner>
        <Spinner fx:id="spinnerEnum" maxWidth="1.7976931348623157E308" GridPane.columnIndex="1" GridPane.rowIndex="2">
            <!-- generic 0: java.time.DayOfWeek -->
        </Spinner>
    </children>
    <padding>
        <Insets bottom="8.0" left="8.0" right="8.0" top="8.0"/>
    </padding>
</GridPane>
```

---

With this configuration, running `mvn generate-sources` (or any later lifecycle phase) will automatically produce
ready‑to‑compile Java classes that mirror your FXML UI definitions, letting you treat the UI as ordinary Java code while
preserving the declarative benefits of FXML.

## jlink Maven Goal

The **`jlink`** goal creates a custom, minimal Java runtime image that contains only the modules required by your JavaFX
application.
It leverages the JDK’s `jlink` tool and adds JavaFX‑specific handling (native access, launcher scripts, additional
binaries, logging configuration, optional ZIP packaging, etc.).

Both modular and classpath applications are supported. In classpath mode, JavaFX and Java SE modules are linked into the
runtime image, while the application classes and non-modular dependencies are copied under `app/classpath` and listed
in a relocatable launcher when a launcher name is configured. A `module/class` main-class value is accepted in classpath
mode, where the module prefix is ignored. Both modular and classpath applications receive a launcher only when a name is
configured. Automatic modules are not linked by `jlink`; keep such dependencies on the application classpath. The
launcher uses separate image entries for dependencies that share the same filename.

### When to Use It

- You want a **stand‑alone executable** that ships only the Java runtime and the JavaFX modules your app needs—no
  separate JRE installation required.
- You need to **reduce the size** of the distribution by stripping debug info, removing header files/man pages, and
  applying compression.
- You require **custom launcher scripts** (extra JVM options, additional binaries, command‑line arguments) or a *
  *pre‑configured logging format**.
- You want the final image optionally **zipped** for easy distribution.

### Key Configuration Parameters

| Parameter                  | Property                          | Default      | Description                                                                            |
|----------------------------|-----------------------------------|--------------|----------------------------------------------------------------------------------------|
| `mainClass`                | `javafx.mainClass`                | **required** | Fully‑qualified main class (or `module/name` if it contains a slash).                  |
| `jlinkExecutable`          | `javafx.jlinkExecutable`          | `jlink`      | Path or name of the `jlink` binary.                                                    |
| `jmodsPath`                | `javafx.jmodsPath`                | –            | Directory containing JavaFX `jmod` files.                                              |
| `jlinkImageName`           | `javafx.jlinkImageName`           | `image`      | Folder name of the generated runtime image.                                            |
| `jlinkZipName`             | `javafx.jlinkZipName`             | –            | Base name for the optional ZIP archive (`${name}.zip`).                                |
| `launcher`                 | `javafx.launcher`                 | –            | Launcher script name under `bin/`; no launcher is created unless a name is configured. |
| `options`                  | –                                 | –            | List of extra JVM options added to the launcher script.                                |
| `commandlineArgs`          | `javafx.args`                     | –            | Arguments appended to the launcher’s `$@` placeholder.                                 |
| `additionalBinaries`       | `javafx.additionalBinaries`       | –            | Files copied into `bin/` and exposed as `-D<property>=./<file>` in the launcher.       |
| `stripDebug`               | `javafx.stripDebug`               | `false`      | Adds `--strip-debug` to `jlink`.                                                       |
| `stripJavaDebugAttributes` | `javafx.stripJavaDebugAttributes` | `false`      | Adds `--strip-java-debug-attributes`.                                                  |
| `compress`                 | `javafx.compress`                 | `0`          | Compression level (`0‑2` or `zip‑0`-`zip‑9`). Invalid values abort the build.          |
| `noHeaderFiles`            | `javafx.noHeaderFiles`            | `false`      | Adds `--no-header-files`.                                                              |
| `noManPages`               | `javafx.noManPages`               | `false`      | Adds `--no-man-pages`.                                                                 |
| `bindServices`             | `javafx.bindServices`             | `false`      | Adds `--bind-services`.                                                                |
| `ignoreSigningInformation` | `javafx.ignoreSigningInformation` | `false`      | Adds `--ignore-signing-information`.                                                   |
| `jlinkVerbose`             | `javafx.jlinkVerbose`             | `false`      | Adds `--verbose`.                                                                      |
| `loggingFormat`            | `javafx.loggingFormat`            | –            | Overrides `java.util.logging.SimpleFormatter.format` in `conf/logging.properties`.     |

### Typical Usage in `pom.xml`

```xml

<plugin>
    <groupId>io.github.bsels</groupId>
    <artifactId>javafx-maven-plugin</artifactId>
    <version>2.2.5</version>

    <executions>
        <execution>
            <id>jlink-image</id>
            <goals>
                <goal>jlink</goal>
            </goals>
            <phase>process-classes</phase>
            <configuration>
                <!-- Mandatory -->
                <mainClass>com.example.MainApp</mainClass>

                <!-- Optional – customise the image -->
                <jlinkExecutable>jlink</jlinkExecutable><!-- path to jlink -->
                <jmodsPath>${java.home}/jmods</jmodsPath><!-- custom JavaFX jmods -->
                <jlinkImageName>my-app-image</jlinkImageName><!-- output folder -->
                <jlinkZipName>my-app-runtime</jlinkZipName> <!-- ZIP name (omit to skip) -->

                <!-- Launcher configuration -->
                <launcher>myapp</launcher><!-- name of the launcher -->
                <options>
                    <option>-Xmx512m</option>
                    <option>-Dmy.prop=value</option>
                </options>
                <commandlineArgs>--theme dark</commandlineArgs>

                <!-- Binary files to ship alongside the launcher -->
                <additionalBinaries>
                    <additionalBinary>
                        <name>ffmpeg</name>
                        <location>${project.basedir}/native/ffmpeg.exe</location>
                        <mappedJavaProperty>ffmpeg.path</mappedJavaProperty>
                    </additionalBinary>
                </additionalBinaries>

                <!-- Image optimisation flags -->
                <stripDebug>true</stripDebug>
                <stripJavaDebugAttributes>true</stripJavaDebugAttributes>
                <compress>zip-9</compress><!-- 0‑9 or 1/2 (deprecated) -->
                <noHeaderFiles>true</noHeaderFiles>
                <noManPages>true</noManPages>
                <bindServices>true</bindServices>
                <ignoreSigningInformation>false</ignoreSigningInformation>
                <jlinkVerbose>false</jlinkVerbose>

                <!-- Logging format (applied to conf/logging.properties) -->
                <loggingFormat>%1$tF %1$tT %4$s %2$s - %5$s%6$s%n</loggingFormat>
            </configuration>
        </execution>
    </executions>
</plugin>
```

### Example Build Output

For a modular application, the generated image contains the linked application modules and launcher:

```
target/
 ├─ my-app-image/
 │   ├─ bin/
 │   │   ├─ myapp              ← launcher script (Unix)
 │   │   └─ myapp.bat          ← launcher script (Windows)
 │   ├─ conf/
 │   │   └─ logging.properties ← patched format
 │   ├─ lib/…                  ← JavaFX modules + app modules
 │   └─ …
 └─ my-app-runtime.zip         ← optional distribution archive
```

For an application without `module-info.class`, the JavaFX and Java SE modules are linked into the image, while the
application classes and ordinary dependencies are copied to separate classpath entries. With `<launcher>myapp</launcher>`
configured, the output looks like this (the launcher and Java executable names vary on Windows):

```
target/
 ├─ my-app-image/
 │   ├─ app/
 │   │   └─ classpath/
 │   │       ├─ entry-000/             ← application classes and resources
 │   │       └─ entry-001/
 │   │           └─ dependency.jar
 │   ├─ bin/
 │   │   ├─ java                      ← java.exe on Windows
 │   │   └─ myapp                     ← myapp.bat on Windows
 │   ├─ lib/…                         ← linked Java and JavaFX modules
 │   └─ …
 └─ my-app-runtime.zip                ← optional distribution archive
```

Run the generated launcher with `target/my-app-image/bin/myapp` on Unix-like systems or
`target\\my-app-image\\bin\\myapp.bat` on Windows.

### Tips & Gotchas

- **Module Descriptor** – A `module-info.class` is not required for classpath applications; their application classes and
  ordinary dependencies are copied under `app/classpath` instead of being linked as modules.
- **Compression Values** – Only values present in `COMPRES_OPTIONS` (`zip‑0‑zip‑9` or deprecated `0-2`) are accepted; an
  invalid value stops the build.
- **Custom `jmodsPath`** – Point this to the directory containing the JavaFX `jmod` files that match the JDK version you
  are using.
- **Launcher Naming** – The `<launcher>` name becomes the executable file name under `bin/`.
- **Additional Binaries** – Each binary is exposed to the application via a system property (`-D<prop>=./<file>`). Use
  this to load native libraries at runtime.
- **ZIP Packaging** – If you omit `<jlinkZipName>`, the image remains unpacked; useful for Docker layers or when you
  want to ship the directory as‑is.

### Further Reading

Official JDK jlink
documentation: [https://docs.oracle.com/en/java/javase/21/docs/specs/man/jlink.html](https://docs.oracle.com/en/java/javase/21/docs/specs/man/jlink.html).

---

Add the snippet above to your project's pom.xml and run:

```shell
mvn clean package
```

The plugin will generate a minimal Java runtime image containing only the modules your JavaFX application needs,
together with a ready‑to‑use launcher and optional ZIP distribution.
Enjoy smaller, faster start‑uptimes and a truly self‑contained delivery artifact!

## run Maven Goal

The **`run`** goal launches a JavaFX application directly from the Maven build lifecycle.

### When to Use It

- Quick local testing of a JavaFX UI without creating a packaged image.
- Running the application with custom JVM options, debugger attachment, or additional native binaries.
- Integrating UI tests into a CI pipeline that can start the app in head‑less mode (if the test harness supports it).

The goal executes during the `process-classes` phase and requires **runtime** dependency resolution.

### Key Configuration Parameters

| Parameter            | Property                    | Default      | Description                                                                                                           |
|----------------------|-----------------------------|--------------|-----------------------------------------------------------------------------------------------------------------------|
| `executable`         | `javafx.executable`         | `java`       | Path or name of the Java executable used to launch the app.                                                           |
| `attachDebugger`     | `javafx.attachDebugger`     | `false`      | When `true`, starts the JVM with JDWP remote debugging enabled.                                                       |
| `debuggerPort`       | `javafx.debuggerPort`       | `5005`       | Port on which the debugger listens (used only if `attachDebugger` is `true`).                                         |
| `mainClass`          | `javafx.mainClass`          | **required** | Fully‑qualified main class; `module/class` is accepted, with the module prefix ignored when no descriptor is present. |
| `loggingFormat`      | `javafx.loggingFormat`      | –            | Overrides `java.util.logging.SimpleFormatter.format` via `-D` system property.                                        |
| `additionalBinaries` | `javafx.additionalBinaries` | –            | List of native files to copy and expose as `-D<prop>=<path>` system properties.                                       |
| `options`            | –                           | –            | Extra JVM options (e.g., `-Xmx1g`).                                                                                   |
| `modulePathElements` | –                           | –            | Resolved module‑path entries (populated by the base mojo).                                                            |
| `classPathElements`  | –                           | –            | Resolved class‑path entries (populated by the base mojo).                                                             |
| `commandlineArgs`    | `javafx.args`               | –            | Arguments passed to the application’s `main` method.                                                                  |
| `skip`               | `javafx.skip`               | `false`      | Skip execution of the goal entirely.                                                                                  |
| `workingDirectory`   | `javafx.workingDirectory`   | –            | Directory where the process is started; defaults to the project base directory.                                       |

### Typical Usage in `pom.xml`

```xml

<plugin>
    <groupId>io.github.bsels</groupId>
    <artifactId>javafx-maven-plugin</artifactId>
    <version>2.2.5</version>

    <executions>
        <execution>
            <id>run-javafx</id>
            <goals>
                <goal>run</goal>
            </goals>
            <phase>process-classes</phase>
            <configuration>
                <!-- Main entry point -->
                <mainClass>com.example.app.MainApp</mainClass>

                <!-- Use a custom Java executable (optional) -->
                <executable>${java.home}/bin/java</executable>

                <!-- Enable remote debugging -->
                <attachDebugger>true</attachDebugger>
                <debuggerPort>6006</debuggerPort>

                <!-- Custom JVM options -->
                <options>
                    <option>-Xmx1024m</option>
                    <option>-Dmy.property=42</option>
                </options>

                <!-- Pass arguments to the application -->
                <commandlineArgs>--mode demo --verbose</commandlineArgs>

                <!-- Include native binaries (e.g., ffmpeg) -->
                <additionalBinaries>
                    <additionalBinary>
                        <name>ffmpeg</name>
                        <location>${project.basedir}/native/ffmpeg.exe</location>
                        <mappedJavaProperty>ffmpeg.path</mappedJavaProperty>
                    </additionalBinary>
                </additionalBinaries>

                <!-- Override logging format (optional) -->
                <loggingFormat>%1$tF %1$tT %4$s %2$s - %5$s%6$s%n</loggingFormat>

                <!-- Working directory (defaults to project base) -->
                <workingDirectory>${project.basedir}/target/run-dir</workingDirectory>
            </configuration>
        </execution>
    </executions>
</plugin>
```

### Tips & Gotchas

- **Running on Windows** – Ensure the `executable` points to the correct `java.exe` (or use the default `java`).
- **Debugging** – With `attachDebugger=true`, the JVM will suspend until a debugger attaches. Use `mvnDebug` or connect
  a remote debugger to the specified `debuggerPort`.
- **Native Binaries** – The plugin copies each binary into the `bin/` folder of the working directory and adds a
  `-D<prop>=./<file>` flag, so the application can locate it via `System.getProperty("<prop>")`.
- **Large Classpaths** – The generated command may exceed OS limits; consider using the `jlink` goal to create a custom
  runtime image for repeated runs.
- **Headless CI** – If the CI environment lacks a display, add `-Djava.awt.headless=true` to options or configure a
  virtual frame buffer (e.g., Xvfb on Linux).
- _*Skipping Execution_ – Set `-Djavafx.skip=true` on the command line to bypass the run step (useful for multi‑module
  builds where only some modules need to be executed).

---


Add the snippet above to your project's pom.xml and run:

```shell
mvn javafx:run
```

The console will display the exact command executed by the plugin, for example:

```shell
java -Djava.util.logging.SimpleFormatter.format=%1$tF %1$tT %4$s %2$s - %5$s%6$s%n \
     -agentlib:jdwp=transport=dt_socket,server=y,suspend=y,address=*:*6006 \
     -Dffmpeg.path=./ffmpeg.exe \
     --enable-native-access=javafx.graphics \
     -Xmx1024m -Dmy.property=42 \
     -cp target/classes:... \
     com.example.app.MainApp --mode demo --verbose
```

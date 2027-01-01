# Changelog

## 2.3.0 - 2027-01-01

### Minor

Add support for running and packaging classpath (non-modular) applications with the `run` and `jlink` goals.

- The `run` goal keeps JavaFX modules on the module path and launches application classes and ordinary dependencies from
  the classpath. It accepts `module/class` main-class values for classpath applications, ignoring the module prefix.
- The `jlink` goal links the required Java and JavaFX modules, then copies application output and ordinary dependencies
  under `app/classpath`. Each entry is stored separately so dependencies with the same filename do not overwrite one
  another.
- When a launcher is configured, `jlink` creates a relocatable Unix or Windows launcher using image-relative paths. It
  applies configured JVM options and application arguments, forwards arguments supplied when launching, and supports
  additional binaries and logging configuration.

### Patch

Dependencies:

- Bumped 'org.apache.maven.plugins:maven-enforcer-plugin ' to **3.8.0**
- Bumped 'org.apache.maven.plugins:maven-surefire-plugin' to **3.7.0**
- Bumped 'org.apache.maven.plugins:maven-failsafe-plugin' to **3.7.0**
- Bumped 'org.apache.maven.plugins:maven-source-plugin' to **3.5.0**
- Bumped 'io.github.bsels:semantic-version-maven-plugin' to **1.8.4**
- Bumped 'tools.jackson:jackson-bom' to **3.3.1**
- Bumped 'org.codehaus.plexus:plexus-java' to **1.9.0**
- Bumped 'tools.jackson:jackson-bom' to **3.3.1**
- Defined CVE Dependencies fixes of 'org.codehaus.plexus:plexus-archiver' transitive dependencies
  - Bumped 'org.apache.commons:commons-lang3' to **3.22.0**
  - Bumped 'com.github.luben/zstd-jni' to **1.6.0-3**

## 2.2.5 - 2026-12-12

### Patch

Dependencies:

- Bumped 'org.apache.maven:maven-core' to **3.10.3**
- Bumped 'org.codehaus.mojo:build-helper-maven-plugin' to **3.9.0**
- Bumped 'io.github.bsels:semantic-version-maven-plugin' to **1.8.3**
- Bumped 'org.mockito:mockito-core' to **5.25.0**
- Bumped 'org.codehaus.plexus:plexus-java' to **1.7.1**
- Bumped 'org.codehaus.plexus:plexus-archiver' to **4.16.1**
- Bumped 'org.openjfx:javafx-controls' to **25.0.5.1**

CVE Transitive Dependencies Override:

- Override 'org.codehaus.plexus:plexus-utils' to version **3.7.0**
- Override 'commons-codec:commons-codec' to version **1.23.0**

## 2.2.4 - 2026-11-15

### Patch

Dependencies:

- Bumped 'org.jacoco:jacoco-maven-plugin' to **0.8.16**
- Bumped 'org.apache.maven.plugins:maven-enforcer-plugin' to **3.7.0**
- Bumped 'org.apache.maven.plugins:maven-surefire-plugin' to **3.6.1**
- Bumped 'org.apache.maven.plugins:maven-failsafe-plugin' to **3.6.1**
- Bumped 'org.codehaus.mojo:build-helper-maven-plugin' to **3.8.0**
- Bumped 'org.sonatype.central:central-publishing-maven-plugin' to **0.12.0**
- Bumped 'io.github.bsels:semantic-version-maven-plugin' to **1.8.2**
- Bumped 'tools.jackson:jackson-bom' to **3.3.0**
- Bumped 'org.codehaus.plexus:plexus-java' to **1.7.0**
- Bumped 'org.codehaus.plexus:plexus-archiver' to **4.16.0**
- Bumped 'org.openjfx:javafx-controls' to **25.0.5**

## 2.2.3 - 2026-10-10

### Patch

Bugfixes:

- The `project.build.outputTimestamp` property was not taking into account in the generated annotation

Dependencies:

- Bumped 'org.apache.maven:maven-core' to **3.10.0**
- Bumped 'tools.jackson:jackson-bom' to **3.2.3**
- Bumped 'org.mockito:mockito-core' to **5.24.0**
- Bumped 'io.github.bsels:semantic-version-maven-plugin' to **1.8.0**

## 2.2.2 - 2026-09-12

### Patch

Dependencies:

- Bumped 'maven-compiler-plugin' to **3.16.0**
- Bumped 'maven-surefire-plugin' to **3.6.0**
- Bumped 'maven-failsafe-plugin' to **3.6.0**
- Bumped 'build-helper-maven-plugin' to **3.6.2**
- Bumped 'semantic-version-maven-plugin' to **1.7.0**
- Bumped 'maven-plugin-annotations' to **3.16.0**
- Bumped 'plexus-archiver' to **4.14.0**

## 2.2.1 - 2026-08-20

### Patch

Dependencies:

- Bumped 'io.github.bsels:semantic-version-maven-plugin' to **1.6.1**
- Bumped 'tools.jackson:jackson-bom' to **3.2.2**
- Bumped 'org.junit.jupiter:junit-jupiter-api' to **6.1.3**
- Bumped 'org.codehaus.plexus:plexus-java' to **1.6.0**
- Bumped 'org.codehaus.plexus:plexus-archiver' to **4.13.0**
- Bumped 'org.openjfx:javafx-controls' to **25.0.4**

## 2.2.0 - 2026-07-17

### Minor

Support array types next to the object, map, and collection types.

### Patch

Bumped dependencies:

- Bumped 'tools.jackson:jackson-bom' to **3.2.1**
- Bumped 'org.junit.jupiter:junit-jupiter-api' to **6.1.2**
- Bumped 'io.github.bsels:semantic-version-maven-plugin' to **1.5.0**

## 2.1.2 - 2026-07-04

### Patch

Bumped dependencies:

- Bumped 'org.sonatype.central:central-publishing-maven-plugin' to **0.11.0**
- Bumped 'tools.jackson:jackson-bom' to **3.2.0**
- Bumped 'org.junit.jupiter:junit-jupiter-api' to **6.1.1**
- Bumped 'org.codehaus.plexus:plexus-archiver' to **4.12.0**
- Bumped 'io.github.bsels:semantic-version-maven-plugin' to **1.4.2**

## 2.1.1 - 2026-06-06

### Patch

Bump plugin and dependency versions in `pom.xml`:

- `org.jacoco:jacoco-maven-plugin`: 0.8.14 -\> 0.8.15
- `org.apache.maven:maven-core`: 3.9.15 -\> 3.9.16
- `org.apache.maven.plugins:maven-enforcer-plugin`: 3.6.2 -\> 3.6.3
- `org.apache.maven.plugins:maven-dependency-plugin`: 3.10.0 -\> 3.11.0
- `org.apache.maven.plugins:maven-surefire-plugin`: 3.5.5 -\> 3.5.6
- `org.apache.maven.plugins:maven-failsafe-plugin`: 3.5.5 -\> 3.5.6
- `io.github.bsels:semantic-version-maven-plugin`: 1.4.0 -\> 1.4.1
- `tools.jackson:jackson-bom`: 3.1.3 -\> 3.1.4
- `org.junit.jupiter:junit-jupiter-api`: 6.0.3 -\> 6.1.0
- Removed `org.codehaus.plexus:plexus-utils` override.

## 2.1.0 - 2026-05-10

### Minor

- Bumped Jackson from 2.x.x to 3.x.x.
- Bumped JavaFX from 25.0.2 to 25.0.3.
- Bumped Semantic Version plugin from 1.3.4 to 1.4.0.

## 2.1.0-SNAPSHOT - 2026-05-10

### Minor

- Bumped Jackson from 2.x.x to 3.x.x.
- Bumped JavaFX from 25.0.2 to 25.0.3.
- Bumped Semantic Version plugin from 1.3.4 to 1.4.0.

## 2.0.1 - 2026-04-26

### Patch

- Bumped `maven-core` from `3.9.14` to `3.9.15`.
- Bumped `semantic-version-maven-plugin` from `1.3.3` to `1.3.4`.
- Fixed MOJO execution.
- Fixed bugs in processing the interface FXML comments.

## 2.0.0 - 2026-04-25

### Major

Refactor the internal model structure and inline interfaces in the FXML comments. And improve the configuration for the fxml source code generation Mojo.

## 1.3.2 - 2026-04-09

### Patch

Updated project dependencies:

- Bumped `jackson-databind` / `jackson-dataformat-yaml` from **2.21.0** to **2.21.2**
- Added an override for `plexus-utils` to **3.6.1** to address transitive dependency concerns
- Bumped  semantic versioning plugin to **1.3.3**

## 1.3.1 - 2026-03-14

### Patch

Bumped dependencies:

- `maven-core` from **3.9.12** to **3.9.14**
- `maven-surefire-plugin` from **3.5.4** to **3.5.5**
- `junit-jupiter` from **6.0.2** to **6.0.3**
- `mockito` from **5.21.0** to **5.23.0**
- `semantic-version-maven-plugin` from **1.3.0** to **1.3.1**

Added JaCoCo code coverage reporting

## 1.3.0 - 2026-02-15

### Minor

Added nested generics support using the standard Java notation.

## 1.2.3 - 2026-02-14

### Patch

Updated the following project dependencies:

- `maven-dependency-plugin` from `3.9.0` to `3.10.0`
- `maven-compiler-plugin` from `3.14.1` to `3.15.0`
- `semantic-version-maven-plugin` from `1.0.0` to `1.3.0`
- `assertj-core` from `3.27.6` to `3.27.7`
- `javafx` from `25.0.1` to `25.0.2`
- `plexus-java` from `1.5.1` to `1.5.2`
- `plexus-archiver` from `4.10.4` to `4.11.0`

## 1.2.2 - 2026-01-20

### Patch

- Added semantic versioning plugin
- Bumped dependencies:
  - Jackson to 2.21.0
  - JUnit to 6.0.2
  - Central publishing plugin to 0.10.0

## 1.2.1 - 2025-12-31

### Patch

Fixed missing call to the controller `initialize` method.

## 1.2.0 - 2025-12-30

### Minor

Support `fx:controller` in FXML files.

## 1.1.1 - 2025-12-20

### Patch

Update workflows and dependencies

## 1.1.0 - 2025-11-29

### Minor

Publish the project on Maven Central

# 1.0.0 - 2025-11-22

### Major

Initial release of the **javafx-maven-plugin**.

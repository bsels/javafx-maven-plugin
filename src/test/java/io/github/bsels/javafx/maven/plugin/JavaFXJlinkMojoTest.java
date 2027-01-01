package io.github.bsels.javafx.maven.plugin;

import io.github.bsels.javafx.maven.plugin.parameters.AdditionalBinary;
import org.apache.maven.artifact.Artifact;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.project.MavenProject;
import org.apache.maven.toolchain.ToolchainManager;
import org.codehaus.plexus.archiver.Archiver;
import org.codehaus.plexus.archiver.util.DefaultFileSet;
import org.codehaus.plexus.languages.java.jpms.JavaModuleDescriptor;
import org.codehaus.plexus.languages.java.jpms.LocationManager;
import org.codehaus.plexus.util.Os;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static io.github.bsels.javafx.maven.plugin.BaseJavaFXMojo.ENABLE_NATIVE_ACCESS_JAVAFX;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
class JavaFXJlinkMojoTest {

    @Mock
    LocationManager locationManager;

    @Mock
    ToolchainManager toolchainManager;

    @Mock
    Archiver mockZipArchiver;

    @Mock
    MavenProject mockProject;

    @Mock
    Artifact artifactMock;

    private JavaFXJlinkMojo classUnderTest;
    private Method copyAdditionalBinariesToBinaryFolderMethod;
    private Method createApplicationZipArchiveMethod;
    private Method zipApplicationMethod;
    private Method handleJvmOptionMethod;
    private Method handleCommandLineArgsMethod;
    private Method patchLauncherScriptMethod;
    private Method patchLauncherScriptsMethod;
    private Method cleanupOutputDirectoryMethod;
    private Method getJLinkCommandMethod;
    private Method patchLoggingFormatMethod;
    /// Reflective handle for classpath copying into a linked image.
    private Method copyClasspathElementsToImageMethod;
    /// Reflective handle for classpath launcher generation.
    private Method createClasspathLauncherMethod;
    /// Reflective handle for POSIX launcher content generation.
    private Method createUnixLauncherContentMethod;
    /// Reflective handle for Windows launcher content generation.
    private Method createWindowsLauncherContentMethod;

    @Mock
    private Process mockProcess;

    private String originalJavaHome;

    @BeforeEach
    void setUp() throws NoSuchMethodException {
        originalJavaHome = System.getProperty("java.home");
        classUnderTest = new JavaFXJlinkMojo(locationManager, toolchainManager, mockZipArchiver);
        classUnderTest.project = mockProject;
        copyAdditionalBinariesToBinaryFolderMethod = JavaFXJlinkMojo.class.getDeclaredMethod("copyAdditionalBinariesToBinaryFolder");
        copyAdditionalBinariesToBinaryFolderMethod.setAccessible(true);
        createApplicationZipArchiveMethod = JavaFXJlinkMojo.class.getDeclaredMethod("createApplicationZipArchive");
        createApplicationZipArchiveMethod.setAccessible(true);
        zipApplicationMethod = JavaFXJlinkMojo.class.getDeclaredMethod("zipApplication");
        zipApplicationMethod.setAccessible(true);
        handleJvmOptionMethod = JavaFXJlinkMojo.class.getDeclaredMethod("handleJvmOption", String.class, String.class);
        handleJvmOptionMethod.setAccessible(true);
        handleCommandLineArgsMethod = JavaFXJlinkMojo.class.getDeclaredMethod("handleCommandLineArgs", String.class);
        handleCommandLineArgsMethod.setAccessible(true);
        patchLauncherScriptMethod = JavaFXJlinkMojo.class.getDeclaredMethod("patchLauncherScript", String.class);
        patchLauncherScriptMethod.setAccessible(true);
        patchLauncherScriptsMethod = JavaFXJlinkMojo.class.getDeclaredMethod("patchLauncherScripts");
        patchLauncherScriptsMethod.setAccessible(true);
        cleanupOutputDirectoryMethod = JavaFXJlinkMojo.class.getDeclaredMethod("cleanupOutputDirectory", Path.class);
        cleanupOutputDirectoryMethod.setAccessible(true);
        getJLinkCommandMethod = JavaFXJlinkMojo.class.getDeclaredMethod("getJLinkCommand");
        getJLinkCommandMethod.setAccessible(true);
        patchLoggingFormatMethod = JavaFXJlinkMojo.class.getDeclaredMethod("patchLoggingFormat");
        patchLoggingFormatMethod.setAccessible(true);
        copyClasspathElementsToImageMethod = JavaFXJlinkMojo.class.getDeclaredMethod("copyClasspathElementsToImage");
        copyClasspathElementsToImageMethod.setAccessible(true);
        createClasspathLauncherMethod = JavaFXJlinkMojo.class.getDeclaredMethod("createClasspathLauncher");
        createClasspathLauncherMethod.setAccessible(true);
        createUnixLauncherContentMethod = JavaFXJlinkMojo.class.getDeclaredMethod("createUnixLauncherContent");
        createUnixLauncherContentMethod.setAccessible(true);
        createWindowsLauncherContentMethod = JavaFXJlinkMojo.class.getDeclaredMethod("createWindowsLauncherContent");
        createWindowsLauncherContentMethod.setAccessible(true);
    }

    @AfterEach
    void restoreJavaHome() {
        if (originalJavaHome == null) {
            System.clearProperty("java.home");
        } else {
            System.setProperty("java.home", originalJavaHome);
        }
    }

    private void mockStatic(MockedStatic<Files> files, MockedStatic<Os> osMock) {
        files.when(() -> Files.isRegularFile(Mockito.any(Path.class))).thenReturn(false);
        Mockito.when(toolchainManager.getToolchainFromBuildContext(Mockito.eq("jdk"), Mockito.isNull()))
                .thenReturn(null);

        // Niet-Windows zodat PATH pad niet gebruikt wordt
        System.clearProperty("java.home");
        osMock.when(() -> Os.isFamily(Os.FAMILY_WINDOWS)).thenReturn(false);
    }

    private JavaModuleDescriptor createMockModuleDescriptor(String moduleName) {
        // This would need to be implemented based on the actual ModuleDescriptor type
        // For now, using a mock or stub that provides the name() method
        return JavaModuleDescriptor.newModule(moduleName).build();
    }

    private static void deleteFolder(Path temporaryDirectory) {
        try (Stream<Path> pathStream = Files.walk(temporaryDirectory)) {
            pathStream.sorted(Comparator.reverseOrder())
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException _) {
                        }
                    });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Nested
    class CreateApplicationZipArchiveTest {

        /**
         * Test for the createApplicationZipArchive method in the JavaFXJlinkMojo class.
         * Verifies that the method properly interacts with ZipArchiver to create a zip archive of the application.
         */
        @Test
        void testCreateApplicationZipArchive_Success() throws Exception {
            // Arrange
            Path buildDirectory = Paths.get("target");
            String jlinkImageName = "image";
            String jlinkZipName = "app-archive";

            classUnderTest.jlinkImageName = jlinkImageName;
            classUnderTest.jlinkZipName = jlinkZipName;
            classUnderTest.buildDirectory = buildDirectory;

            Path imageDirectory = buildDirectory.resolve(jlinkImageName);
            Path expectedArchive = buildDirectory.resolve(jlinkZipName + ".zip");

            // Act
            Path result = (Path) createApplicationZipArchiveMethod.invoke(classUnderTest);

            // Assert
            assertThat(result)
                    .isEqualTo(expectedArchive);

            verify(mockZipArchiver).addFileSet(Mockito.argThat(fileSet ->
                    fileSet instanceof DefaultFileSet &&
                            ((DefaultFileSet) fileSet).getDirectory().equals(imageDirectory.toFile())/* &&
                            ((DefaultFileSet) fileSet).isIncludeEmptyDirs()*/
            ));
            verify(mockZipArchiver)
                    .setDestFile(expectedArchive.toFile());
            verify(mockZipArchiver)
                    .createArchive();
            verifyNoMoreInteractions(mockZipArchiver);
        }

        /**
         * Test for the createApplicationZipArchive method in the JavaFXJlinkMojo class.
         * Verifies that the method throws a MojoExecutionException if the zip creation fails.
         */
        @Test
        void testCreateApplicationZipArchive_ZipCreationFailure() throws Exception {
            // Arrange
            Path buildDirectory = Paths.get("target");
            String jlinkImageName = "image";
            String jlinkZipName = "app-archive";

            classUnderTest.jlinkImageName = jlinkImageName;
            classUnderTest.jlinkZipName = jlinkZipName;
            classUnderTest.buildDirectory = buildDirectory;

            doThrow(new IOException("Mocked zip failure")).when(mockZipArchiver).createArchive();

            // Act & Assert
            assertThatThrownBy(() -> createApplicationZipArchiveMethod.invoke(classUnderTest))
                    .isInstanceOf(InvocationTargetException.class)
                    .hasCauseInstanceOf(MojoExecutionException.class)
                    .cause()
                    .hasMessage("Unable to create ZIP archive");

            verify(mockZipArchiver).addFileSet(Mockito.any(DefaultFileSet.class));
            verify(mockZipArchiver).setDestFile(any(File.class));
            verify(mockZipArchiver).createArchive();
            verifyNoMoreInteractions(mockZipArchiver);
        }
    }

    @Nested
    class ZipApplicationTest {

        @Test
        void testZipApplication_Success() throws Exception {
            // Arrange
            Path buildDirectory = Paths.get("target");
            String jlinkZipName = "app-archive.zip";

            classUnderTest.jlinkImageName = "image";
            classUnderTest.buildDirectory = buildDirectory;
            classUnderTest.jlinkZipName = "app-archive";
            classUnderTest.jlinkZipName = jlinkZipName;

            Path expectedArchive = buildDirectory.resolve(jlinkZipName + ".zip");
            Mockito.when(mockProject.getArtifact())
                    .thenReturn(artifactMock);

            // Act
            zipApplicationMethod.invoke(classUnderTest);

            // Assert
            ArgumentCaptor<File> fileCaptor = ArgumentCaptor.forClass(File.class);
            verify(artifactMock)
                    .setFile(fileCaptor.capture());
            assertThat(fileCaptor.getValue())
                    .isEqualTo(expectedArchive.toFile());
        }
    }

    @Nested
    class HandleCommandLineArgsTest {

        @Test
        void testCommandLineArgs_AppendsArguments() throws Exception {
            // Arrange
            String input = "java $@";
            classUnderTest.commandlineArgs = "-Dkey1=val1 -Dkey2=val2";

            // Act
            String result = (String) handleCommandLineArgsMethod.invoke(classUnderTest, input);

            // Assert
            assertThat(result).isEqualTo("java -Dkey1=val1 -Dkey2=val2 $@");
        }

        @Test
        void testCommandLineArgs_NoAppendIfNoPlaceholder() throws Exception {
            // Arrange
            String input = "java";
            classUnderTest.commandlineArgs = "-Dkey1=val1 -Dkey2=val2";

            // Act
            String result = (String) handleCommandLineArgsMethod.invoke(classUnderTest, input);

            // Assert
            assertThat(result).isEqualTo("java");
        }

        @Test
        void testCommandLineArgs_MultipleSpacesHandledCorrectly() throws Exception {
            // Arrange
            String input = "java   $@ ";
            classUnderTest.commandlineArgs = "-Xmx1024m -XX:+UseG1GC";

            // Act
            String result = (String) handleCommandLineArgsMethod.invoke(classUnderTest, input);

            // Assert
            assertThat(result).isEqualTo("java   -Xmx1024m -XX:+UseG1GC $@ ");
        }
    }

    @Nested
    class CleanupOutputDirectoryTest {

        @Test
        void testCleanupOutputDirectory_Success() throws Exception {
            // Arrange
            Path temporaryDirectory = Files.createTempDirectory("cleanup-success-test");
            Path file1 = temporaryDirectory.resolve("file1.txt");
            Path file2 = temporaryDirectory.resolve("file2.txt");

            Files.createFile(file1);
            Files.createFile(file2);

            // Act
            cleanupOutputDirectoryMethod.invoke(classUnderTest, temporaryDirectory);

            // Assert
            assertThat(Files.exists(file1)).isFalse();
            assertThat(Files.exists(file2)).isFalse();
            assertThat(Files.exists(temporaryDirectory)).isFalse();
        }

        @Test
        void testCleanupOutputDirectory_IOException() throws Exception {
            // Arrange
            Path temporaryDirectory = Files.createTempDirectory("cleanup-ioexception-test");

            try {
                try (MockedStatic<Files> filesMock = Mockito.mockStatic(Files.class)) {
                    filesMock.when(() -> Files.walk(Mockito.any()))
                            .thenThrow(new IOException("Mocked IOException"));

                    // Act & Assert
                    assertThatThrownBy(() -> cleanupOutputDirectoryMethod.invoke(classUnderTest, temporaryDirectory))
                            .isInstanceOf(InvocationTargetException.class)
                            .hasCauseInstanceOf(MojoExecutionException.class)
                            .cause()
                            .hasMessage("Error: Could not remove existing output directory");

                    filesMock.verify(() -> Files.walk(Mockito.any()), Mockito.times(1));
                }
            } finally {
                deleteFolder(temporaryDirectory);
            }
        }

        @Test
        void testCleanupOutputDirectoryFileDeletionFailed_IOException() throws Exception {
            // Arrange
            Path temporaryDirectory = Files.createTempDirectory("cleanup-ioexception-test");
            Path file1 = temporaryDirectory.resolve("file1.txt");
            Path file2 = temporaryDirectory.resolve("file2.txt");

            try {
                try (MockedStatic<Files> filesMock = Mockito.mockStatic(Files.class)) {
                    filesMock.when(() -> Files.walk(Mockito.any()))
                            .thenReturn(Stream.of(file1, file2));
                    filesMock.when(() -> Files.deleteIfExists(Mockito.any()))
                            .thenThrow(IOException.class);

                    // Act & Assert
                    assertThatThrownBy(() -> cleanupOutputDirectoryMethod.invoke(classUnderTest, temporaryDirectory))
                            .isInstanceOf(InvocationTargetException.class)
                            .hasCauseInstanceOf(MojoExecutionException.class)
                            .cause()
                            .hasMessage("Error: Could not remove existing output directory");

                    filesMock.verify(() -> Files.walk(Mockito.any()), Mockito.times(1));
                    filesMock.verify(() -> Files.deleteIfExists(Mockito.any()), Mockito.times(1));
                    filesMock.verifyNoMoreInteractions();
                }
            } finally {
                deleteFolder(temporaryDirectory);
            }
        }
    }

    @Nested
    class HandleJvmOptionTest {

        @Test
        void testHandleJvmOption_UnixStyle_Success() throws Exception {
            // Arrange
            String input = "JLINK_VM_OPTIONS=";
            String options = "-Xmx512m -Xms256m";

            // Act
            String result = (String) handleJvmOptionMethod.invoke(classUnderTest, input, options);

            // Assert
            assertThat(result).isEqualTo("JLINK_VM_OPTIONS='-Xmx512m -Xms256m'");
        }

        @Test
        void testHandleJvmOption_WindowsStyle_Success() throws Exception {
            // Arrange
            String input = "set JLINK_VM_OPTIONS=";
            String options = "-Xmx1g -Xms512m";

            // Act
            String result = (String) handleJvmOptionMethod.invoke(classUnderTest, input, options);

            // Assert
            assertThat(result).isEqualTo("set JLINK_VM_OPTIONS=-Xmx1g -Xms512m");
        }

        @Test
        void testHandleJvmOption_InvalidLine_Unchanged() throws Exception {
            // Arrange
            String input = "UNRELATED_OPTION=";
            String options = "-XX:+UseG1GC";

            // Act
            String result = (String) handleJvmOptionMethod.invoke(classUnderTest, input, options);

            // Assert
            assertThat(result).isEqualTo(input);
        }
    }

    @Nested
    class PatchLauncherScriptTest {

        @Test
        void testPatchLauncherScript_Success() throws Exception {
            Path temporaryDirectory = Files.createTempDirectory("javafx-jlink-mojo-test");
            try {
                // Arrange
                Path scriptPath = temporaryDirectory.resolve("target")
                        .resolve("image")
                        .resolve("bin")
                        .resolve("launcher");
                Files.createDirectories(scriptPath.getParent());
                Files.writeString(scriptPath, "line1\nJLINK_VM_OPTIONS=\nline3\n");

                classUnderTest.buildDirectory = temporaryDirectory.resolve("target");
                classUnderTest.jlinkImageName = "image";
                classUnderTest.options = List.of("-Xmx1024m", "-XX:+UseG1GC");
                classUnderTest.commandlineArgs = "-Dkey=value";

                // Act
                patchLauncherScriptMethod.invoke(classUnderTest, "launcher");

                // Assert
                List<String> modifiedLines = Files.readAllLines(scriptPath);
                assertThat(modifiedLines).containsExactly(
                        "line1",
                        "JLINK_VM_OPTIONS='%s -Xmx1024m -XX:+UseG1GC'".formatted(ENABLE_NATIVE_ACCESS_JAVAFX),
                        "line3"
                );
            } finally {
                deleteFolder(temporaryDirectory);
            }
        }

        @Test
        void testPatchLauncherScript_NoLauncherScript() throws Exception {
            // Arrange
            classUnderTest.buildDirectory = Paths.get("target");
            classUnderTest.jlinkImageName = "image";

            // Act
            patchLauncherScriptMethod.invoke(classUnderTest, "nonexistent-launcher");
        }

        @Test
        void testPatchLauncherScript_IOError() throws IOException {
            Path temporaryDirectory = Files.createTempDirectory("javafx-jlink-mojo-test");
            try {
                // Arrange
                Path scriptPath = temporaryDirectory.resolve("target")
                        .resolve("image")
                        .resolve("bin")
                        .resolve("launcher");
                Files.createDirectories(scriptPath.getParent());
                Files.writeString(scriptPath, "line1\nJLINK_VM_OPTIONS=\nline3\n");

                classUnderTest.buildDirectory = temporaryDirectory.resolve("target");
                classUnderTest.jlinkImageName = "image";
                classUnderTest.options = List.of();
                classUnderTest.commandlineArgs = "";

                // Simulate script file being non-writable (e.g., permission error)
                try (MockedStatic<Files> filesMock = Mockito.mockStatic(Files.class)) {
                    filesMock.when(() -> Files.exists(Mockito.any()))
                            .thenReturn(true);
                    filesMock.when(() -> Files.lines(Mockito.any()))
                            .thenThrow(IOException.class);

                    // Act & Assert
                    assertThatThrownBy(
                            () -> patchLauncherScriptMethod.invoke(classUnderTest, "launcher")
                    ).isInstanceOf(InvocationTargetException.class)
                            .hasCauseInstanceOf(MojoExecutionException.class)
                            .cause()
                            .hasMessage("Unable to patch launcher script")
                            .hasCauseInstanceOf(IOException.class);
                }
            } finally {
                deleteFolder(temporaryDirectory);
            }
        }

        @Test
        void testPatchLauncherScriptWithAdditionalBinaries_Success() throws Exception {
            Path temporaryDirectory = Files.createTempDirectory("javafx-jlink-mojo-test");
            try {
                // Arrange
                Path scriptPath = temporaryDirectory.resolve("target")
                        .resolve("image")
                        .resolve("bin")
                        .resolve("launcher");
                Files.createDirectories(scriptPath.getParent());
                Files.writeString(scriptPath, "line1\nJLINK_VM_OPTIONS=\nline3\n");

                classUnderTest.buildDirectory = temporaryDirectory.resolve("target");
                classUnderTest.jlinkImageName = "image";
                classUnderTest.additionalBinaries = List.of(
                        new AdditionalBinary(Path.of("/path/to/binary1"), "binary1", "java.library.path"),
                        new AdditionalBinary(Path.of("/path/to/binary2"), "binary2", "jna.library.path")
                );

                // Act
                patchLauncherScriptMethod.invoke(classUnderTest, "launcher");

                // Assert
                List<String> modifiedLines = Files.readAllLines(scriptPath);
                assertThat(modifiedLines).containsExactly(
                        "line1",
                        "JLINK_VM_OPTIONS='%s -Djava.library.path=./binary1 -Djna.library.path=./binary2'".formatted(ENABLE_NATIVE_ACCESS_JAVAFX),
                        "line3"
                );
            } finally {
                deleteFolder(temporaryDirectory);
            }
        }
    }

    @Nested
    class PatchLauncherScriptsTest {

        @Test
        void testPatchLauncherScripts_HandlesUnixAndWindowsScripts() throws Exception {
            Path temporaryDirectory = Files.createTempDirectory("javafx-jlink-mojo-test-scripts");
            try (MockedStatic<Os> osMock = Mockito.mockStatic(Os.class)) {
                osMock.when(() -> Os.isFamily(Os.FAMILY_WINDOWS))
                        .thenReturn(true);
                // Arrange
                Path unixLauncher = temporaryDirectory.resolve("target")
                        .resolve("image")
                        .resolve("bin")
                        .resolve("launcher");
                Path windowsLauncher = temporaryDirectory.resolve("target")
                        .resolve("image")
                        .resolve("bin")
                        .resolve("launcher.bat");

                Files.createDirectories(unixLauncher.getParent());
                Files.writeString(unixLauncher, "line1\nJLINK_VM_OPTIONS=\nline3\n");
                Files.writeString(windowsLauncher, "@echo off\nset JLINK_VM_OPTIONS=\n");

                classUnderTest.buildDirectory = temporaryDirectory.resolve("target");
                classUnderTest.jlinkImageName = "image";
                classUnderTest.options = List.of("-Xmx512m");
                classUnderTest.commandlineArgs = "-Dkey=value";
                classUnderTest.launcher = "launcher";
                classUnderTest.moduleDescriptor = createMockModuleDescriptor("com.example.app");

                // Act
                patchLauncherScriptsMethod.invoke(classUnderTest);

                // Assert
                List<String> unixLines = Files.readAllLines(unixLauncher);
                assertThat(unixLines).containsExactly(
                        "line1",
                        "JLINK_VM_OPTIONS='%s -Xmx512m'".formatted(ENABLE_NATIVE_ACCESS_JAVAFX),
                        "line3"
                );

                List<String> windowsLines = Files.readAllLines(windowsLauncher);
                assertThat(windowsLines).containsExactly(
                        "@echo off",
                        "set JLINK_VM_OPTIONS=%s -Xmx512m".formatted(ENABLE_NATIVE_ACCESS_JAVAFX)
                );
            } finally {
                deleteFolder(temporaryDirectory);
            }
        }

        @Test
        void testPatchLauncherScripts_MissingWindowsLauncher() throws Exception {
            Path temporaryDirectory = Files.createTempDirectory("javafx-jlink-mojo-test-missing-windows");
            try {
                // Arrange
                Path unixLauncher = temporaryDirectory.resolve("target")
                        .resolve("image")
                        .resolve("bin")
                        .resolve("launcher");

                Files.createDirectories(unixLauncher.getParent());
                Files.writeString(unixLauncher, "line1\nJLINK_VM_OPTIONS=\nline3\n");

                classUnderTest.buildDirectory = temporaryDirectory.resolve("target");
                classUnderTest.jlinkImageName = "image";
                classUnderTest.options = List.of("-Xmx256m");
                classUnderTest.commandlineArgs = "-Dproperty=value";
                classUnderTest.launcher = "launcher";
                classUnderTest.moduleDescriptor = createMockModuleDescriptor("com.example.app");

                // Act
                patchLauncherScriptsMethod.invoke(classUnderTest);

                // Assert
                List<String> unixLines = Files.readAllLines(unixLauncher);
                assertThat(unixLines).containsExactly(
                        "line1",
                        "JLINK_VM_OPTIONS='%s -Xmx256m'".formatted(ENABLE_NATIVE_ACCESS_JAVAFX),
                        "line3"
                );
            } finally {
                deleteFolder(temporaryDirectory);
            }
        }
    }

    @Nested
    class GetJLinkCommandTest {

        @Test
        void testGetJLinkCommand_BasicConfiguration() throws Exception {
            try (MockedStatic<Files> files = Mockito.mockStatic(Files.class);
                 MockedStatic<Os> osMock = Mockito.mockStatic(Os.class)) {
                mockStatic(files, osMock);
                // Arrange
                classUnderTest.buildDirectory = Paths.get("target");
                classUnderTest.jlinkImageName = "image";
                classUnderTest.jlinkExecutable = "jlink";
                classUnderTest.modulePathElements = List.of("module1.jar", "module2.jar");
                classUnderTest.moduleDescriptor = createMockModuleDescriptor("com.example.app");
                classUnderTest.mainClass = "com.example.Main";

                // Act
                @SuppressWarnings("unchecked")
                List<String> command = (List<String>) getJLinkCommandMethod.invoke(classUnderTest);

                // Assert
                assertThat(command).containsSequence(
                        "jlink",
                        "--module-path",
                        "module1.jar" + File.pathSeparator + "module2.jar",
                        "--add-modules",
                        "com.example.app",
                        "--output",
                        Paths.get("target/image").toAbsolutePath().toString()
                );
            }
        }

        @Test
        void testGetJLinkCommand_WithCustomJmodsPath() throws Exception {
            // Arrange
            classUnderTest.buildDirectory = Paths.get("target");
            classUnderTest.jlinkImageName = "image";
            classUnderTest.jlinkExecutable = "jlink";
            classUnderTest.modulePathElements = List.of("module1.jar");
            classUnderTest.jmodsPath = "/custom/jmods/path";
            classUnderTest.moduleDescriptor = createMockModuleDescriptor("com.example.app");

            // Act
            @SuppressWarnings("unchecked")
            List<String> command = (List<String>) getJLinkCommandMethod.invoke(classUnderTest);

            // Assert
            assertThat(command).contains(
                    "/custom/jmods/path" + File.pathSeparator + "module1.jar"
            );
        }

        @Test
        void testGetJLinkCommand_WithoutJavafxModules_ThrowsException() {
            // Arrange
            classUnderTest.buildDirectory = Paths.get("target");
            classUnderTest.jlinkImageName = "image";
            classUnderTest.jlinkExecutable = "jlink";
            classUnderTest.modulePathElements = List.of("module1.jar");
            classUnderTest.moduleDescriptor = null;
            classUnderTest.pathElements = java.util.Map.of();

            // Act & Assert
            assertThatThrownBy(() -> getJLinkCommandMethod.invoke(classUnderTest))
                    .isInstanceOf(InvocationTargetException.class)
                    .cause()
                    .isInstanceOf(MojoExecutionException.class)
                    .hasMessage("No JavaFX modules were found to link");
        }

        /// Verifies classpath applications link only the JavaFX modules and use a script launcher.
        @Test
        void classpathApplicationLinksJavafxModulesAndUsesImageRelativeLauncher() throws Exception {
            Path temporaryDirectory = Files.createTempDirectory("javafx-jlink-classpath-test");
            try {
                Path buildDirectory = temporaryDirectory.resolve("build with spaces");
                Path imageDirectory = buildDirectory.resolve("image");
                Path classes = temporaryDirectory.resolve("classes");
                Path packageDirectory = classes.resolve("com/example");
                Files.createDirectories(packageDirectory);
                Files.writeString(packageDirectory.resolve("App.class"), "application classes");

                Path dependencyA = temporaryDirectory.resolve("dependency-a/same-name.jar");
                Path dependencyB = temporaryDirectory.resolve("dependency-b/same-name.jar");
                Files.createDirectories(dependencyA.getParent());
                Files.createDirectories(dependencyB.getParent());
                Files.writeString(dependencyA, "dependency a");
                Files.writeString(dependencyB, "dependency b");

                classUnderTest.buildDirectory = buildDirectory;
                classUnderTest.jlinkImageName = "image";
                classUnderTest.jlinkExecutable = "jlink";
                classUnderTest.modulePathElements = List.of("javafx-controls.jar");
                classUnderTest.pathElements = java.util.Map.of(
                        "javafx-controls.jar", createMockModuleDescriptor("javafx.controls")
                );
                classUnderTest.moduleDescriptor = null;
                classUnderTest.classPathElements = List.of(classes.toString(), dependencyA.toString(), dependencyB.toString());
                classUnderTest.mainClass = "com.example.App";
                classUnderTest.launcher = "application";
                classUnderTest.options = List.of("-Dexample.option=value");
                classUnderTest.commandlineArgs = "--configured";

                @SuppressWarnings("unchecked")
                List<String> command = (List<String>) getJLinkCommandMethod.invoke(classUnderTest);
                assertThat(command).containsSequence("--module-path", "javafx-controls.jar", "--add-modules", "javafx.controls");
                assertThat(command).doesNotContain("--launcher");

                Method copyClasspathElementsToImageMethod = JavaFXJlinkMojo.class
                        .getDeclaredMethod("copyClasspathElementsToImage");
                copyClasspathElementsToImageMethod.setAccessible(true);
                copyClasspathElementsToImageMethod.invoke(classUnderTest);
                patchLauncherScriptsMethod.invoke(classUnderTest);

                assertThat(imageDirectory.resolve("app/classpath/entry-000/com/example/App.class"))
                        .hasContent("application classes");
                assertThat(imageDirectory.resolve("app/classpath/entry-001/same-name.jar"))
                        .hasContent("dependency a");
                assertThat(imageDirectory.resolve("app/classpath/entry-002/same-name.jar"))
                        .hasContent("dependency b");

                String launcherScript = Files.readString(imageDirectory.resolve("bin/application"));
                assertThat(launcherScript)
                        .contains("--add-modules 'javafx.controls'")
                        .contains("--class-path \"$DIR/../app/classpath/entry-000:$DIR/../app/classpath/entry-001/same-name.jar:$DIR/../app/classpath/entry-002/same-name.jar\"")
                        .contains("-Dexample.option=value")
                        .contains("'com.example.App' --configured \"$@\"")
                        .doesNotContain(buildDirectory.toString());
            } finally {
                deleteFolder(temporaryDirectory);
            }
        }

        @ParameterizedTest
        @ValueSource(strings = {
                "0", "1", "2",
                "zip-0", "zip-1", "zip-2", "zip-3", "zip-4", "zip-5", "zip-6", "zip-7", "zip-8", "zip-9"
        })
        void testGetJLinkCommand_WithAllCompressionOptions(String compression) throws Exception {
            // Arrange
            classUnderTest.buildDirectory = Paths.get("target");
            classUnderTest.jlinkImageName = "image";
            classUnderTest.jlinkExecutable = "jlink";
            classUnderTest.moduleDescriptor = createMockModuleDescriptor("com.example.app");

            // Test valid compression options
            classUnderTest.compress = compression;

            // Act
            @SuppressWarnings("unchecked")
            List<String> command = (List<String>) getJLinkCommandMethod.invoke(classUnderTest);

            // Assert
            assertThat(command).contains("--compress=" + compression);
        }

        @Test
        void testGetJLinkCommand_InvalidCompressionOption_ThrowsException() {
            // Arrange
            classUnderTest.buildDirectory = Paths.get("target");
            classUnderTest.jlinkImageName = "image";
            classUnderTest.jlinkExecutable = "jlink";
            classUnderTest.compress = "invalid-compression";
            classUnderTest.moduleDescriptor = createMockModuleDescriptor("com.example.app");

            // Act & Assert
            assertThatThrownBy(() -> getJLinkCommandMethod.invoke(classUnderTest))
                    .isInstanceOf(InvocationTargetException.class)
                    .cause()
                    .isInstanceOf(MojoExecutionException.class)
                    .hasMessage("Invalid compression option: invalid-compression");
        }

        @Test
        void testGetJLinkCommand_WithAllBooleanFlags() throws Exception {
            // Arrange
            classUnderTest.buildDirectory = Paths.get("target");
            classUnderTest.jlinkImageName = "image";
            classUnderTest.jlinkExecutable = "jlink";
            classUnderTest.moduleDescriptor = createMockModuleDescriptor("com.example.app");

            // Set all boolean flags to true
            classUnderTest.stripDebug = true;
            classUnderTest.stripJavaDebugAttributes = true;
            classUnderTest.noHeaderFiles = true;
            classUnderTest.noManPages = true;
            classUnderTest.bindServices = true;
            classUnderTest.ignoreSigningInformation = true;
            classUnderTest.jlinkVerbose = true;

            // Act
            @SuppressWarnings("unchecked")
            List<String> command = (List<String>) getJLinkCommandMethod.invoke(classUnderTest);

            // Assert
            assertThat(command).contains(
                    "--strip-debug",
                    "--strip-java-debug-attributes",
                    "--no-header-files",
                    "--no-man-pages",
                    "--bind-services",
                    "--ignore-signing-information",
                    "--verbose"
            );
        }

        @Test
        void testGetJLinkCommand_WithLauncher_MainClassContainsSlash() throws Exception {
            // Arrange
            classUnderTest.buildDirectory = Paths.get("target");
            classUnderTest.jlinkImageName = "image";
            classUnderTest.jlinkExecutable = "jlink";
            classUnderTest.moduleDescriptor = createMockModuleDescriptor("com.example.app");
            classUnderTest.launcher = "myLauncher";
            classUnderTest.mainClass = "com.example.module/com.example.Main";

            // Act
            @SuppressWarnings("unchecked")
            List<String> command = (List<String>) getJLinkCommandMethod.invoke(classUnderTest);

            // Assert
            assertThat(command).containsSequence(
                    "--launcher",
                    "myLauncher=com.example.module/com.example.Main"
            );
        }

        @Test
        void testGetJLinkCommand_WithLauncher_MainClassWithoutSlash() throws Exception {
            // Arrange
            classUnderTest.buildDirectory = Paths.get("target");
            classUnderTest.jlinkImageName = "image";
            classUnderTest.jlinkExecutable = "jlink";
            classUnderTest.moduleDescriptor = createMockModuleDescriptor("com.example.app");
            classUnderTest.launcher = "myLauncher";
            classUnderTest.mainClass = "com.example.Main";

            // Act
            @SuppressWarnings("unchecked")
            List<String> command = (List<String>) getJLinkCommandMethod.invoke(classUnderTest);

            // Assert
            assertThat(command).containsSequence(
                    "--launcher",
                    "myLauncher=com.example.app/com.example.Main"
            );
        }

        @Test
        void testGetJLinkCommand_WithoutLauncher() throws Exception {
            // Arrange
            classUnderTest.buildDirectory = Paths.get("target");
            classUnderTest.jlinkImageName = "image";
            classUnderTest.jlinkExecutable = "jlink";
            classUnderTest.moduleDescriptor = createMockModuleDescriptor("com.example.app");
            classUnderTest.launcher = null;

            // Act
            @SuppressWarnings("unchecked")
            List<String> command = (List<String>) getJLinkCommandMethod.invoke(classUnderTest);

            // Assert
            assertThat(command).doesNotContain("--launcher");
        }

        @Test
        void testGetJLinkCommand_EmptyModulePathElements() throws Exception {
            try (MockedStatic<Files> files = Mockito.mockStatic(Files.class);
                 MockedStatic<Os> osMock = Mockito.mockStatic(Os.class)) {
                mockStatic(files, osMock);
                // Arrange
                classUnderTest.buildDirectory = Paths.get("target");
                classUnderTest.jlinkImageName = "image";
                classUnderTest.jlinkExecutable = "jlink";
                classUnderTest.modulePathElements = List.of();
                classUnderTest.moduleDescriptor = createMockModuleDescriptor("com.example.app");

                // Act
                @SuppressWarnings("unchecked")
                List<String> command = (List<String>) getJLinkCommandMethod.invoke(classUnderTest);

                // Assert
                assertThat(command).doesNotContain("--module-path", "--add-modules");
                assertThat(command).containsSequence(
                        "jlink",
                        "--output",
                        Paths.get("target/image").toAbsolutePath().toString()
                );
            }
        }

        @Test
        void testGetJLinkCommand_ExistingOutputDirectoryCleansUp() throws Exception {
            // Arrange
            Path temporaryDirectory = Files.createTempDirectory("jlink-output-test");
            Path buildDir = temporaryDirectory.resolve("target");
            Path outputDir = buildDir.resolve("image");
            Files.createDirectories(outputDir);
            Files.createFile(outputDir.resolve("existing-file.txt"));

            classUnderTest.buildDirectory = buildDir;
            classUnderTest.jlinkImageName = "image";
            classUnderTest.jlinkExecutable = "jlink";
            classUnderTest.moduleDescriptor = createMockModuleDescriptor("com.example.app");

            try {
                // Act
                @SuppressWarnings("unchecked")
                List<String> command = (List<String>) getJLinkCommandMethod.invoke(classUnderTest);

                // Assert
                assertThat(Files.exists(outputDir.resolve("existing-file.txt"))).isFalse();
                assertThat(command).contains(outputDir.toAbsolutePath().toString());
            } finally {
                deleteFolder(temporaryDirectory);
            }
        }

        @Test
        void testGetJLinkCommand_WithCustomImageName() throws Exception {
            // Arrange
            classUnderTest.buildDirectory = Paths.get("target");
            classUnderTest.jlinkImageName = "custom-runtime-image";
            classUnderTest.jlinkExecutable = "jlink";
            classUnderTest.moduleDescriptor = createMockModuleDescriptor("com.example.app");

            // Act
            @SuppressWarnings("unchecked")
            List<String> command = (List<String>) getJLinkCommandMethod.invoke(classUnderTest);

            // Assert
            assertThat(command).contains(
                    Paths.get("target/custom-runtime-image").toAbsolutePath().toString()
            );
        }

        @Test
        void testGetJLinkCommand_CompleteConfigurationScenario() throws Exception {
            try (MockedStatic<Files> files = Mockito.mockStatic(Files.class);
                 MockedStatic<Os> osMock = Mockito.mockStatic(Os.class)) {
                mockStatic(files, osMock);
                // Arrange
                classUnderTest.buildDirectory = Paths.get("target");
                classUnderTest.jlinkImageName = "complete-image";
                classUnderTest.jlinkExecutable = "/custom/path/jlink";
                classUnderTest.modulePathElements = List.of("mod1.jar", "mod2.jar", "mod3.jar");
                classUnderTest.jmodsPath = "/custom/jmods";
                classUnderTest.moduleDescriptor = createMockModuleDescriptor("com.example.complete");
                classUnderTest.compress = "zip-6";
                classUnderTest.stripDebug = true;
                classUnderTest.stripJavaDebugAttributes = true;
                classUnderTest.noHeaderFiles = true;
                classUnderTest.noManPages = true;
                classUnderTest.bindServices = true;
                classUnderTest.ignoreSigningInformation = true;
                classUnderTest.jlinkVerbose = true;
                classUnderTest.launcher = "complete-launcher";
                classUnderTest.mainClass = "com.example.CompleteMain";

                // Act
                @SuppressWarnings("unchecked")
                List<String> command = (List<String>) getJLinkCommandMethod.invoke(classUnderTest);

                // Assert
                assertThat(command).containsExactly(
                        "/custom/path/jlink",
                        "--module-path",
                        "/custom/jmods" + File.pathSeparator + "mod1.jar" + File.pathSeparator + "mod2.jar" + File.pathSeparator + "mod3.jar",
                        "--add-modules",
                        "com.example.complete",
                        "--output",
                        Paths.get("target/complete-image").toAbsolutePath().toString(),
                        "--strip-debug",
                        "--strip-java-debug-attributes",
                        "--compress=zip-6",
                        "--no-header-files",
                        "--no-man-pages",
                        "--bind-services",
                        "--ignore-signing-information",
                        "--verbose",
                        "--launcher",
                        "complete-launcher=com.example.complete/com.example.CompleteMain"
                );
            }
        }
    }

    @Nested
    class ClasspathLauncherTest {

        /// Ensures a classpath application without JavaFX modules cannot produce a runtime image.
        @Test
        void getJLinkCommandRejectsClasspathApplicationWithoutJavaFxModules() {
            classUnderTest.buildDirectory = Paths.get("target");
            classUnderTest.jlinkImageName = "image";
            classUnderTest.jlinkExecutable = "jlink";
            classUnderTest.modulePathElements = List.of();
            classUnderTest.moduleDescriptor = null;

            assertThatThrownBy(() -> getJLinkCommandMethod.invoke(classUnderTest))
                    .isInstanceOf(InvocationTargetException.class)
                    .cause()
                    .isInstanceOf(MojoExecutionException.class)
                    .hasMessage("No JavaFX modules were found to link");
        }

        /// Ensures a modular application command can be created without an explicit module path.
        ///
        /// @throws Exception If reflective invocation of the jlink command builder fails
        @Test
        void getJLinkCommandAllowsModularApplicationWithoutDependencyClasspathLauncher() throws Exception {
            classUnderTest.buildDirectory = Paths.get("target");
            classUnderTest.jlinkImageName = "image";
            classUnderTest.jlinkExecutable = "jlink";
            classUnderTest.moduleDescriptor = createMockModuleDescriptor("com.example.app");
            classUnderTest.modulePathElements = List.of();

            @SuppressWarnings("unchecked")
            List<String> command = (List<String>) getJLinkCommandMethod.invoke(classUnderTest);

            assertThat(command).doesNotContain("--module-path");
            assertThat(command).contains(Paths.get("target/image").toAbsolutePath().toString());
        }

        /// Ensures jlink does not generate its modular launcher when dependencies must use the classpath.
        ///
        /// @throws Exception If reflective invocation of the jlink command builder fails
        @Test
        void getJLinkCommandDoesNotCreateJlinkLauncherForModularAppWithClasspath() throws Exception {
            classUnderTest.buildDirectory = Paths.get("target");
            classUnderTest.jlinkImageName = "image";
            classUnderTest.jlinkExecutable = "jlink";
            classUnderTest.moduleDescriptor = createMockModuleDescriptor("com.example.app");
            classUnderTest.modulePathElements = List.of("module.jar");
            classUnderTest.classPathElements = List.of("dependency.jar");
            classUnderTest.launcher = "app";
            classUnderTest.mainClass = "com.example.Main";

            @SuppressWarnings("unchecked")
            List<String> command = (List<String>) getJLinkCommandMethod.invoke(classUnderTest);

            assertThat(command).doesNotContain("--launcher");
        }

        /// Verifies missing classpath entries are reported as a Maven execution error.
        ///
        /// @throws Exception If reflective invocation of the classpath copier fails
        @Test
        void copyClasspathElementsToImageReportsMissingSource() throws Exception {
            Path temporaryDirectory = Files.createTempDirectory("javafx-jlink-classpath-test");
            try {
                classUnderTest.buildDirectory = temporaryDirectory.resolve("target");
                classUnderTest.jlinkImageName = "image";
                classUnderTest.classPathElements = List.of(temporaryDirectory.resolve("missing.jar").toString());

                assertThatThrownBy(() -> copyClasspathElementsToImageMethod.invoke(classUnderTest))
                        .isInstanceOf(InvocationTargetException.class)
                        .cause()
                        .isInstanceOf(MojoExecutionException.class)
                        .hasMessage("Unable to copy classpath entries into runtime image");
            } finally {
                deleteFolder(temporaryDirectory);
            }
        }

        /// Verifies that a launcher cannot be created without a configured main class.
        @Test
        void createClasspathLauncherRequiresMainClass() {
            classUnderTest.mainClass = null;

            assertThatThrownBy(() -> createClasspathLauncherMethod.invoke(classUnderTest))
                    .isInstanceOf(InvocationTargetException.class)
                    .cause()
                    .isInstanceOf(MojoExecutionException.class)
                    .hasMessage("JavaFX main class is required to create a launcher");
        }

        /// Verifies that a configured POSIX classpath launcher strips a module prefix from the main class.
        ///
        /// @throws Exception If temporary files or reflective launcher generation fail
        @Test
        void patchLauncherScriptsCreatesConfiguredClasspathLauncherAndUsesClassName() throws Exception {
            Path temporaryDirectory = Files.createTempDirectory("javafx-jlink-classpath-launcher-test");
            try {
                classUnderTest.buildDirectory = temporaryDirectory.resolve("target");
                classUnderTest.jlinkImageName = "image";
                classUnderTest.launcher = "custom";
                classUnderTest.mainClass = "example.module/com.example.Main";
                classUnderTest.modulePathElements = List.of();
                classUnderTest.pathElements = Map.of();

                try (MockedStatic<Os> osMock = Mockito.mockStatic(Os.class)) {
                    osMock.when(() -> Os.isFamily(Os.FAMILY_WINDOWS)).thenReturn(false);
                    patchLauncherScriptsMethod.invoke(classUnderTest);
                }

                Path launcher = classUnderTest.buildDirectory.resolve("image", "bin", "custom");
                String content = Files.readString(launcher);

                assertThat(launcher).isExecutable();
                assertThat(content)
                        .contains("'com.example.Main'")
                        .doesNotContain("example.module/");
            } finally {
                deleteFolder(temporaryDirectory);
            }
        }

        /// Verifies that a classpath application does not receive a launcher unless one is configured.
        ///
        /// @throws Exception If reflective launcher patching fails
        @Test
        void patchLauncherScriptsDoesNotCreateClasspathLauncherWhenUnconfigured() throws Exception {
            Path temporaryDirectory = Files.createTempDirectory("javafx-jlink-unconfigured-launcher-test");
            try {
                classUnderTest.buildDirectory = temporaryDirectory.resolve("target");
                classUnderTest.jlinkImageName = "image";
                classUnderTest.mainClass = "com.example.Main";
                classUnderTest.modulePathElements = List.of();
                classUnderTest.pathElements = Map.of();

                patchLauncherScriptsMethod.invoke(classUnderTest);

                assertThat(classUnderTest.buildDirectory.resolve("image", "bin")).doesNotExist();
            } finally {
                deleteFolder(temporaryDirectory);
            }
        }

        /// Verifies that an unconfigured modular application does not gain a default launcher.
        ///
        /// @throws Exception If reflective launcher patching fails
        @Test
        void patchLauncherScriptsDoesNotCreateDefaultLauncherForModularApplication() throws Exception {
            Path temporaryDirectory = Files.createTempDirectory("javafx-jlink-modular-default-launcher-test");
            try {
                classUnderTest.buildDirectory = temporaryDirectory.resolve("target");
                classUnderTest.jlinkImageName = "image";
                classUnderTest.mainClass = "com.example.Main";
                classUnderTest.moduleDescriptor = createMockModuleDescriptor("com.example.app");

                patchLauncherScriptsMethod.invoke(classUnderTest);

                assertThat(classUnderTest.buildDirectory.resolve("image", "bin")).doesNotExist();
            } finally {
                deleteFolder(temporaryDirectory);
            }
        }

        /// Verifies a classpath application launcher includes runtime options and image-relative dependencies.
        ///
        /// @throws Exception If temporary files or reflective launcher generation fail
        @Test
        void createClasspathLauncherWritesWindowsBatchScriptForClasspathApplication() throws Exception {
            Path temporaryDirectory = Files.createTempDirectory("javafx-jlink-windows-launcher-test");
            try {
                Path dependency = temporaryDirectory.resolve("dependency.jar");
                Files.writeString(dependency, "dependency");
                Path javafxModule = Path.of("modules", "javafx-graphics.jar");
                classUnderTest.buildDirectory = temporaryDirectory.resolve("target");
                classUnderTest.jlinkImageName = "image";
                classUnderTest.launcher = "app";
                classUnderTest.mainClass = "example.module/com.example.Main";
                classUnderTest.classPathElements = List.of(dependency.toString());
                classUnderTest.modulePathElements = List.of(javafxModule.toString());
                classUnderTest.pathElements = Map.of(
                        javafxModule.toString(), JavaModuleDescriptor.newModule("javafx.graphics").build()
                );
                classUnderTest.loggingFormat = "plain format";
                classUnderTest.additionalBinaries = List.of(new AdditionalBinary(
                        temporaryDirectory.resolve("native library.dll"), "native library.dll", "java.library.path"
                ));
                classUnderTest.options = List.of("-Xmx128m");
                classUnderTest.commandlineArgs = "--mode test";
                copyClasspathElementsToImageMethod.invoke(classUnderTest);

                try (MockedStatic<Os> osMock = Mockito.mockStatic(Os.class)) {
                    osMock.when(() -> Os.isFamily(Os.FAMILY_WINDOWS)).thenReturn(true);
                    patchLauncherScriptsMethod.invoke(classUnderTest);
                }

                Path batchLauncher = classUnderTest.buildDirectory.resolve("image", "bin", "app.bat");
                String content = Files.readString(batchLauncher);
                String relativeDependency = Path.of("..", "app", "classpath", "entry-000", "dependency.jar")
                        .toString()
                        .replace('/', File.separatorChar)
                        .replace('\\', File.separatorChar);

                assertThat(content)
                        .startsWith("@echo off\r\n")
                        .contains("\"-Djava.util.logging.SimpleFormatter.format=plain format\"")
                        .contains("\"-Djava.library.path=%DIR%native library.dll\"")
                        .contains("--add-modules javafx.graphics")
                        .contains("--class-path \"%DIR%" + relativeDependency + "\"")
                        .contains("-Xmx128m")
                        .contains("\"com.example.Main\" --mode test %*\r\n")
                        .doesNotContain("example.module/");
            } finally {
                deleteFolder(temporaryDirectory);
            }
        }

        /// Verifies modular applications with classpath dependencies use a generated launcher.
        ///
        /// @throws Exception If temporary files or reflective launcher generation fail
        @Test
        void patchLauncherScriptsCreatesLauncherForModularApplicationWithClasspath() throws Exception {
            Path temporaryDirectory = Files.createTempDirectory("javafx-jlink-modular-classpath-test");
            try {
                Path dependency = temporaryDirectory.resolve("dependency.jar");
                Files.writeString(dependency, "dependency");
                classUnderTest.buildDirectory = temporaryDirectory.resolve("target");
                classUnderTest.jlinkImageName = "image";
                classUnderTest.launcher = "app";
                classUnderTest.mainClass = "com.example.Main";
                classUnderTest.moduleDescriptor = createMockModuleDescriptor("com.example.app");
                classUnderTest.classPathElements = List.of(dependency.toString());
                copyClasspathElementsToImageMethod.invoke(classUnderTest);

                try (MockedStatic<Os> osMock = Mockito.mockStatic(Os.class)) {
                    osMock.when(() -> Os.isFamily(Os.FAMILY_WINDOWS)).thenReturn(true);
                    patchLauncherScriptsMethod.invoke(classUnderTest);
                }

                Path batchLauncher = classUnderTest.buildDirectory.resolve("image", "bin", "app.bat");
                String content = Files.readString(batchLauncher);

                assertThat(content)
                        .contains("--class-path")
                        .contains("com.example.app/com.example.Main")
                        .doesNotContain("--add-modules");
            } finally {
                deleteFolder(temporaryDirectory);
            }
        }

        /// Verifies Windows launcher content omits `--add-modules` when no JavaFX module is resolved.
        ///
        /// @throws Exception If reflective launcher content generation fails
        @Test
        void createWindowsLauncherContentOmitsAddModulesWhenJavaFxModulesAreAbsent() throws Exception {
            classUnderTest.mainClass = "com.example.Main";
            classUnderTest.modulePathElements = List.of("dependency.jar");
            classUnderTest.pathElements = Map.of(
                    "dependency.jar", JavaModuleDescriptor.newModule("com.example.dependency").build()
            );

            String content = (String) createWindowsLauncherContentMethod.invoke(classUnderTest);

            assertThat(content).contains("\"com.example.Main\" %*").doesNotContain("--add-modules");
        }

        /// Verifies POSIX launcher content uses an image-relative path for additional binaries.
        ///
        /// @throws Exception If reflective launcher content generation fails
        @Test
        void createUnixLauncherContentUsesImageRelativeAdditionalBinaryPath() throws Exception {
            classUnderTest.mainClass = "com.example.Main";
            classUnderTest.modulePathElements = List.of();
            classUnderTest.pathElements = Map.of();
            classUnderTest.additionalBinaries = List.of(new AdditionalBinary(
                    Path.of("native library.so"), "native library.so", "java.library.path"
            ));

            String content = (String) createUnixLauncherContentMethod.invoke(classUnderTest);

            assertThat(content).contains("\"-Djava.library.path=$DIR/native library.so\"");
        }

        /// Verifies optional classpath and module arguments are omitted when not applicable.
        ///
        /// @throws Exception If reflective launcher content generation fails
        @Test
        void createUnixLauncherContentOmitsOptionalClasspathAndModuleArguments() throws Exception {
            classUnderTest.mainClass = "com.example.Main";
            classUnderTest.modulePathElements = List.of("dependency.jar");
            classUnderTest.pathElements = Map.of(
                    "dependency.jar", JavaModuleDescriptor.newModule("com.example.dependency").build()
            );

            String content = (String) createUnixLauncherContentMethod.invoke(classUnderTest);

            assertThat(content)
                    .contains("'com.example.Main' \"$@\"")
                    .doesNotContain("--add-modules")
                    .doesNotContain("--class-path");
        }

        /// Verifies a modular launcher uses the module-qualified application main class.
        ///
        /// @throws Exception If reflective launcher content generation fails
        @Test
        void createUnixLauncherContentUsesQualifiedMainClassForModularApplication() throws Exception {
            classUnderTest.moduleDescriptor = createMockModuleDescriptor("com.example.module");
            classUnderTest.mainClass = "com.example.Main";

            String content = (String) createUnixLauncherContentMethod.invoke(classUnderTest);

            assertThat(content).contains("--module  'com.example.module/com.example.Main'");
        }

        /// Verifies filesystem failures are wrapped as Maven execution errors during launcher creation.
        ///
        /// @throws Exception If temporary file setup or reflective launcher generation fails
        @Test
        void createClasspathLauncherWrapsFilesystemErrors() throws Exception {
            Path temporaryDirectory = Files.createTempDirectory("javafx-jlink-launcher-error-test");
            try {
                classUnderTest.buildDirectory = temporaryDirectory.resolve("target");
                classUnderTest.jlinkImageName = "image";
                classUnderTest.launcher = "app";
                classUnderTest.mainClass = "com.example.Main";
                Path launcherDirectory = classUnderTest.buildDirectory.resolve("image", "bin");
                Files.createDirectories(launcherDirectory.getParent());
                Files.writeString(launcherDirectory, "not a directory");

                assertThatThrownBy(() -> createClasspathLauncherMethod.invoke(classUnderTest))
                        .isInstanceOf(InvocationTargetException.class)
                        .cause()
                        .isInstanceOf(MojoExecutionException.class)
                        .hasMessage("Unable to create launcher script");
            } finally {
                deleteFolder(temporaryDirectory);
            }
        }

        /// Verifies an absent launcher argument is ignored.
        ///
        /// @throws Exception If reflective invocation of the argument appender fails
        @Test
        void appendLauncherArgumentIgnoresNullValue() throws Exception {
            Method appendLauncherArgumentMethod = JavaFXJlinkMojo.class.getDeclaredMethod(
                    "appendLauncherArgument", StringBuilder.class, String.class, boolean.class
            );
            appendLauncherArgumentMethod.setAccessible(true);
            StringBuilder script = new StringBuilder();

            appendLauncherArgumentMethod.invoke(classUnderTest, script, null, true);

            assertThat(script).isEmpty();
        }
    }

    @Nested
    class ExecuteTest {

        @Test
        void testExecute_SkipExecution() throws Exception {
            // Arrange
            classUnderTest.skip = true;

            // Act
            classUnderTest.execute();
        }

        @ParameterizedTest
        @NullAndEmptySource
        void testExecute_MissingJlinkExecutable_ThrowsException(String jlink) {
            // Arrange
            classUnderTest.skip = false;
            classUnderTest.jlinkExecutable = jlink;

            // Act & Assert
            assertThatThrownBy(() -> classUnderTest.execute())
                    .isInstanceOf(MojoExecutionException.class)
                    .hasMessage("JavaFX jlink executable is not specified");
        }

        @Test
        void testExecute_MissingBaseDirectory_ThrowsException() {
            // Arrange
            classUnderTest.skip = false;
            classUnderTest.jlinkExecutable = "jlink";
            classUnderTest.baseDirectory = null;

            // Act & Assert
            assertThatThrownBy(() -> classUnderTest.execute())
                    .isInstanceOf(MojoExecutionException.class)
                    .hasMessage("JavaFX base directory is not specified");
        }

        @Test
        void testExecute_SuccessfulExecution_BasicConfiguration() throws Exception {
            // Arrange
            Path tempDir = Files.createTempDirectory("jlink-execute-test");
            try (MockedStatic<Files> files = Mockito.mockStatic(Files.class);
                 MockedStatic<Os> osMock = Mockito.mockStatic(Os.class);
                 AutoCloseable _ = setupMockProcess()) {
                Mockito.when(mockProcess.waitFor()).thenReturn(0);
                mockStatic(files, osMock);
                classUnderTest.skip = false;
                classUnderTest.jlinkExecutable = "jlink";
                classUnderTest.baseDirectory = tempDir.resolve("base");
                classUnderTest.workingDirectory = tempDir.resolve("working");
                classUnderTest.buildDirectory = tempDir.resolve("working").resolve("target");
                classUnderTest.jlinkImageName = "image";
                classUnderTest.moduleDescriptor = createMockModuleDescriptor("com.example.app");
                classUnderTest.mainClass = "com.example.Main";
                classUnderTest.project = null;

                // Act
                classUnderTest.execute();

                // Assert
                Mockito.verify(mockProcess).waitFor();
                Mockito.verifyNoMoreInteractions(mockProcess);
            } finally {
                deleteFolder(tempDir);
            }
        }

        @Test
        void testExecute_ProcessFailedExitCode1_ThrowMojoFailureException() throws Exception {
            // Arrange
            Path tempDir = Files.createTempDirectory("jlink-execute-test");
            try (MockedStatic<Files> files = Mockito.mockStatic(Files.class);
                 MockedStatic<Os> osMock = Mockito.mockStatic(Os.class);
                 AutoCloseable _ = setupMockProcess()) {
                Mockito.when(mockProcess.waitFor()).thenReturn(1);
                mockStatic(files, osMock);
                classUnderTest.skip = false;
                classUnderTest.jlinkExecutable = "jlink";
                classUnderTest.baseDirectory = tempDir.resolve("base");
                classUnderTest.workingDirectory = tempDir.resolve("working");
                classUnderTest.buildDirectory = tempDir.resolve("working").resolve("target");
                classUnderTest.jlinkImageName = "image";
                classUnderTest.moduleDescriptor = createMockModuleDescriptor("com.example.app");
                classUnderTest.mainClass = "com.example.Main";
                classUnderTest.project = null;

                // Act
                assertThatThrownBy(() -> classUnderTest.execute())
                        .isInstanceOf(MojoFailureException.class)
                        .hasMessage("Error: Could not link JavaFX application");

                // Assert
                Mockito.verify(mockProcess).waitFor();
                Mockito.verifyNoMoreInteractions(mockProcess);
            } finally {
                deleteFolder(tempDir);
            }
        }

        @Test
        void testExecute_WaitForInterrupted_ThrowMojoExecutionException() throws Exception {
            // Arrange
            Path tempDir = Files.createTempDirectory("jlink-execute-test");
            try (MockedStatic<Files> files = Mockito.mockStatic(Files.class);
                 MockedStatic<Os> osMock = Mockito.mockStatic(Os.class);
                 AutoCloseable _ = setupMockProcess()) {
                Mockito.when(mockProcess.waitFor()).thenThrow(InterruptedException.class);
                mockStatic(files, osMock);
                classUnderTest.skip = false;
                classUnderTest.jlinkExecutable = "jlink";
                classUnderTest.baseDirectory = tempDir.resolve("base");
                classUnderTest.workingDirectory = tempDir.resolve("working");
                classUnderTest.buildDirectory = tempDir.resolve("working").resolve("target");
                classUnderTest.jlinkImageName = "image";
                classUnderTest.moduleDescriptor = createMockModuleDescriptor("com.example.app");
                classUnderTest.mainClass = "com.example.Main";
                classUnderTest.project = null;

                // Act
                assertThatThrownBy(() -> classUnderTest.execute())
                        .isInstanceOf(MojoExecutionException.class)
                        .hasMessage("Error: Could not link JavaFX application")
                        .hasCauseInstanceOf(InterruptedException.class);

                // Assert
                Mockito.verify(mockProcess).waitFor();
                Mockito.verifyNoMoreInteractions(mockProcess);
            } finally {
                deleteFolder(tempDir);
            }
        }

        @Test
        void testExecute_SuccessfulExecutionWithLauncherAndZip_BasicConfiguration() throws Exception {
            // Arrange
            Path tempDir = Files.createTempDirectory("jlink-execute-test");
            try (MockedStatic<Files> files = Mockito.mockStatic(Files.class);
                 MockedStatic<Os> osMock = Mockito.mockStatic(Os.class);
                 AutoCloseable _ = setupMockProcess()) {
                Mockito.when(mockProcess.waitFor()).thenReturn(0);
                mockStatic(files, osMock);
                classUnderTest.skip = false;
                classUnderTest.jlinkExecutable = "jlink";
                classUnderTest.baseDirectory = tempDir.resolve("base");
                classUnderTest.workingDirectory = tempDir.resolve("working");
                classUnderTest.buildDirectory = tempDir.resolve("working").resolve("target");
                classUnderTest.jlinkImageName = "image";
                classUnderTest.moduleDescriptor = createMockModuleDescriptor("com.example.app");
                classUnderTest.mainClass = "com.example.Main";
                classUnderTest.project = null;
                classUnderTest.launcher = "launcher";
                classUnderTest.jlinkZipName = "zip";
                classUnderTest.loggingFormat = "%2s";

                // Act
                classUnderTest.execute();

                // Assert
                Mockito.verify(mockProcess).waitFor();
                Mockito.verifyNoMoreInteractions(mockProcess);
            } finally {
                deleteFolder(tempDir);
            }
        }

        private AutoCloseable setupMockProcess() {
            return Mockito.mockConstruction(ProcessBuilder.class, (mock, _) -> {
                Mockito.when(mock.start()).thenReturn(mockProcess);
                Mockito.when(mock.directory(Mockito.any())).thenReturn(mock);
                Mockito.when(mock.inheritIO()).thenReturn(mock);
                Mockito.when(mock.environment()).thenReturn(new HashMap<>());
            });
        }
    }

    @Nested
    class PatchLoggingFormatTest {

        @Test
        void testLoggingPropertiesFileDoesNotExists_NothingTodo() {
            // Arrange
            classUnderTest.buildDirectory = Paths.get("target");
            classUnderTest.jlinkImageName = "image";
            classUnderTest.loggingFormat = "%1s";

            // Act
            assertThatNoException()
                    .isThrownBy(() -> patchLoggingFormatMethod.invoke(classUnderTest));
        }

        @Test
        void testLoggingPropertiesDoesNotContainFormatButFileNotReadable_ThrowExecutionException() throws IOException {
            Path temporaryDirectory = Files.createTempDirectory("javafx-jlink-mojo-test");
            try {
                // Arrange
                Path configPath = temporaryDirectory.resolve("target")
                        .resolve("image")
                        .resolve("conf")
                        .resolve("logging.properties");
                Files.createDirectories(configPath.getParent());
                Files.writeString(configPath, "java.util.logging.ConsoleHandler.formatter=com.example.Formatter");

                classUnderTest.buildDirectory = temporaryDirectory.resolve("target");
                classUnderTest.jlinkImageName = "image";
                classUnderTest.loggingFormat = "%1s";

                // Simulate script file being non-writable (e.g., permission error)
                try (MockedStatic<Files> filesMock = Mockito.mockStatic(Files.class)) {
                    filesMock.when(() -> Files.exists(Mockito.any()))
                            .thenReturn(true);
                    filesMock.when(() -> Files.lines(Mockito.any()))
                            .thenThrow(IOException.class);

                    // Act & Assert
                    assertThatThrownBy(
                            () -> patchLoggingFormatMethod.invoke(classUnderTest)
                    ).isInstanceOf(InvocationTargetException.class)
                            .hasCauseInstanceOf(MojoExecutionException.class)
                            .cause()
                            .hasMessage("Unable to patch configuration logging properties")
                            .hasCauseInstanceOf(IOException.class);
                }
            } finally {
                deleteFolder(temporaryDirectory);
            }
        }

        @Test
        void testLoggingPropertiesDoesNotContainFormat_AddedFormat() throws IOException {
            Path temporaryDirectory = Files.createTempDirectory("javafx-jlink-mojo-test");
            try {
                // Arrange
                Path configPath = temporaryDirectory.resolve("target")
                        .resolve("image")
                        .resolve("conf")
                        .resolve("logging.properties");
                Files.createDirectories(configPath.getParent());
                Files.writeString(configPath, "java.util.logging.ConsoleHandler.formatter=com.example.Formatter");

                classUnderTest.buildDirectory = temporaryDirectory.resolve("target");
                classUnderTest.jlinkImageName = "image";
                classUnderTest.loggingFormat = "%1s";

                // Act
                assertThatNoException()
                        .isThrownBy(() -> patchLoggingFormatMethod.invoke(classUnderTest));

                List<String> modifiedLines = Files.readAllLines(configPath);
                assertThat(modifiedLines).containsExactly(
                        "java.util.logging.ConsoleHandler.formatter=com.example.Formatter",
                        "java.util.logging.SimpleFormatter.format=%s".formatted(classUnderTest.loggingFormat)
                );
            } finally {
                deleteFolder(temporaryDirectory);
            }
        }

        @ParameterizedTest
        @ValueSource(strings = {
                "java.util.logging.SimpleFormatter.format=format",
                "#java.util.logging.SimpleFormatter.format=commented",
                "# java.util.logging.SimpleFormatter.format=commented",
                "#\tjava.util.logging.SimpleFormatter.format=commented"
        })
        void testLoggingPropertiesHasFormat_AddedFormat(String line) throws IOException {
            Path temporaryDirectory = Files.createTempDirectory("javafx-jlink-mojo-test");
            try {
                // Arrange
                Path configPath = temporaryDirectory.resolve("target")
                        .resolve("image")
                        .resolve("conf")
                        .resolve("logging.properties");
                Files.createDirectories(configPath.getParent());
                Files.writeString(configPath, line);

                classUnderTest.buildDirectory = temporaryDirectory.resolve("target");
                classUnderTest.jlinkImageName = "image";
                classUnderTest.loggingFormat = "%1s";

                // Act
                assertThatNoException()
                        .isThrownBy(() -> patchLoggingFormatMethod.invoke(classUnderTest));

                List<String> modifiedLines = Files.readAllLines(configPath);
                assertThat(modifiedLines).containsExactly(
                        "java.util.logging.SimpleFormatter.format=%s".formatted(classUnderTest.loggingFormat)
                );
            } finally {
                deleteFolder(temporaryDirectory);
            }
        }
    }

    @Nested
    class CopyAdditionalBinariesToBinaryFolderTest {

        @Test
        void testCopyAdditionalBinaries_Success() throws Exception {
            Path temporaryDirectory = Files.createTempDirectory("javafx-jlink-mojo-test");
            try {
                // Arrange
                Path binary1 = temporaryDirectory.resolve("binary1");
                Path binary2 = temporaryDirectory.resolve("binary2");
                Files.writeString(binary1, "content1");
                Files.writeString(binary2, "content2");

                Path buildDirectory = temporaryDirectory.resolve("target");
                Path imagePath = buildDirectory.resolve("image");
                Path binaryPath = imagePath.resolve("bin");
                Files.createDirectories(binaryPath);

                classUnderTest.buildDirectory = buildDirectory;
                classUnderTest.jlinkImageName = "image";
                classUnderTest.additionalBinaries = List.of(
                        new AdditionalBinary(binary1, "dest1", null),
                        new AdditionalBinary(binary2, "dest2", null)
                );

                // Act
                copyAdditionalBinariesToBinaryFolderMethod.invoke(classUnderTest);

                // Assert
                assertThat(binaryPath.resolve("binary1")).exists().hasContent("content1");
                assertThat(binaryPath.resolve("binary2")).exists().hasContent("content2");
            } finally {
                deleteFolder(temporaryDirectory);
            }
        }

        @Test
        void testCopyAdditionalBinaries_IOException() throws Exception {
            Path temporaryDirectory = Files.createTempDirectory("javafx-jlink-mojo-test");
            try {
                // Arrange
                Path binary = temporaryDirectory.resolve("binary");
                Files.writeString(binary, "content");

                Path buildDirectory = temporaryDirectory.resolve("target");
                Path imagePath = buildDirectory.resolve("image");
                Path binaryPath = imagePath.resolve("bin");
                Files.createDirectories(binaryPath);

                classUnderTest.buildDirectory = buildDirectory;
                classUnderTest.jlinkImageName = "image";
                classUnderTest.additionalBinaries = List.of(
                        new AdditionalBinary(binary, "dest", null)
                );

                try (MockedStatic<Files> filesMock = Mockito.mockStatic(Files.class)) {
                    filesMock.when(() -> Files.copy(any(Path.class), any(), any(CopyOption[].class)))
                            .thenThrow(new IOException("Mocked copy error"));

                    // Act & Assert
                    assertThatThrownBy(() -> copyAdditionalBinariesToBinaryFolderMethod.invoke(classUnderTest))
                            .isInstanceOf(InvocationTargetException.class)
                            .hasCauseInstanceOf(MojoExecutionException.class)
                            .cause()
                            .hasMessage("Unable to copy `%s` to `%s`".formatted(
                                    binary,
                                    imagePath.resolve("bin").resolve("binary")
                            ));
                }
            } finally {
                deleteFolder(temporaryDirectory);
            }
        }

        @Test
        void testCopyAdditionalBinaries_NoAdditionalBinaries() throws Exception {
            Path temporaryDirectory = Files.createTempDirectory("javafx-jlink-mojo-test");
            try {
                // Arrange
                Path buildDirectory = temporaryDirectory.resolve("target");
                Path imagePath = buildDirectory.resolve("image");
                Path binaryPath = imagePath.resolve("bin");
                Files.createDirectories(binaryPath);

                classUnderTest.buildDirectory = buildDirectory;
                classUnderTest.jlinkImageName = "image";
                classUnderTest.additionalBinaries = null;

                // Act
                copyAdditionalBinariesToBinaryFolderMethod.invoke(classUnderTest);

                // Assert
                assertThat(binaryPath).exists();
            } finally {
                deleteFolder(temporaryDirectory);
            }
        }

        @Test
        void testCopyAdditionalBinaries_DestinationDirectoryDoesNotExist() throws Exception {
            Path temporaryDirectory = Files.createTempDirectory("javafx-jlink-mojo-test");
            try {
                // Arrange
                Path binary = temporaryDirectory.resolve("binary");
                Files.writeString(binary, "content");

                classUnderTest.buildDirectory = temporaryDirectory.resolve("target");
                classUnderTest.jlinkImageName = "image";
                classUnderTest.additionalBinaries = List.of(
                        new AdditionalBinary(binary, "dest", null)
                );

                // Act & Assert
                assertThatThrownBy(() -> copyAdditionalBinariesToBinaryFolderMethod.invoke(classUnderTest))
                        .isInstanceOf(InvocationTargetException.class)
                        .hasCauseInstanceOf(MojoExecutionException.class)
                        .cause()
                        .hasMessage("Unable to copy `%s` to `%s`".formatted(
                                binary,
                                temporaryDirectory.resolve("target").resolve("image").resolve("bin").resolve("binary")
                        ));
            } finally {
                deleteFolder(temporaryDirectory);
            }
        }
    }
// TODO: Update tests to support Windows
}
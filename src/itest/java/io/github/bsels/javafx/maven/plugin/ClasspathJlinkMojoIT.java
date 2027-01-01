package io.github.bsels.javafx.maven.plugin;

import javafx.beans.Observable;
import javafx.scene.Scene;
import javafx.scene.control.Control;
import org.apache.maven.artifact.Artifact;
import org.apache.maven.model.Build;
import org.apache.maven.monitor.logging.DefaultLog;
import org.apache.maven.project.MavenProject;
import org.codehaus.plexus.archiver.Archiver;
import org.codehaus.plexus.languages.java.jpms.LocationManager;
import org.codehaus.plexus.logging.console.ConsoleLogger;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

import javax.tools.ToolProvider;
import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/// End-to-end verification for jlink images hosting modular and non-modular applications.
///
/// This test uses the real Plexus path resolver, `jlink`, and the generated image's Java launcher.
class ClasspathJlinkMojoIT {

    /// Temporary root used for compiled classes, dependencies, and the linked image.
    @TempDir
    Path temporaryDirectory;

    /// Verifies that an image containing JavaFX modules and copied classpath entries is relocatable and runnable.
    ///
    /// @throws Exception If compilation, linking, relocation, or application execution fails
    @Test
    @Timeout(value = 120, unit = TimeUnit.SECONDS)
    void createsRelocatableImageWithRuntimeClasspathDependencies() throws Exception {
        Assumptions.assumeFalse(isWindows(), "This integration test invokes the generated POSIX launcher");
        Path applicationClasses = temporaryDirectory.resolve("application-classes");
        Path dependencyClasses = temporaryDirectory.resolve("dependency-classes");
        Files.createDirectories(applicationClasses);
        Files.createDirectories(dependencyClasses);

        Path helperSource = writeSource(
                "dependency-source/dependency/Helper.java",
                """
                        package dependency;

                        public final class Helper {
                            public static String value() {
                                return "resolved-from-classpath";
                            }
                        }
                        """
        );
        compile(dependencyClasses, null, helperSource);
        Path dependencyJar = createJar(dependencyClasses);

        Path applicationSource = writeSource(
                "application-source/example/App.java",
                """
                        package example;

                        public final class App {
                            public static void main(String[] args) throws Exception {
                                Class<?> control = Class.forName(
                                        "javafx.scene.control.Button",
                                        false,
                                        App.class.getClassLoader()
                                );
                                System.out.printf(
                                        "%s|%s|%s|%s",
                                        dependency.Helper.value(),
                                        control.getModule().getName(),
                                        System.getProperty("fixture.option"),
                                        String.join(",", args)
                                );
                            }
                        }
                        """
        );
        compile(applicationClasses, dependencyClasses, applicationSource);

        MavenProject project = mock(MavenProject.class);
        Build build = new Build();
        build.setOutputDirectory(applicationClasses.toString());
        Set<Artifact> artifacts = Set.of(
                artifact("ordinary-dependency", dependencyJar),
                artifact("javafx-controls", moduleJar(Control.class)),
                artifact("javafx-graphics", moduleJar(Scene.class)),
                artifact("javafx-base", moduleJar(Observable.class))
        );
        when(project.getBuild()).thenReturn(build);
        when(project.getDependencies()).thenReturn(List.of());
        when(project.getArtifacts()).thenReturn(artifacts);

        Path jdkHome = Path.of(System.getProperty("java.home"));
        Path jlink = jdkHome.resolve("bin").resolve(isWindows() ? "jlink.exe" : "jlink");
        Path buildDirectory = temporaryDirectory.resolve("build directory with spaces");

        JavaFXJlinkMojo mojo = new JavaFXJlinkMojo(new LocationManager(), null, mock(Archiver.class));
        mojo.setLog(new DefaultLog(new ConsoleLogger()));
        mojo.project = project;
        mojo.baseDirectory = temporaryDirectory;
        mojo.workingDirectory = temporaryDirectory;
        mojo.buildDirectory = buildDirectory;
        mojo.jlinkExecutable = jlink.toString();
        mojo.jmodsPath = jdkHome.resolve("jmods").toString();
        mojo.jlinkImageName = "image";
        mojo.launcher = "csv-visualizer";
        mojo.mainClass = "example.module/example.App";
        mojo.options = List.of("-Dfixture.option=present");
        mojo.commandlineArgs = "configured";

        mojo.init(jdkHome);
        assertThat(mojo.modulePathElements)
                .as("Resolver module paths %s with descriptors %s", mojo.modulePathElements, mojo.pathElements)
                .isNotEmpty();
        assertThat(mojo.createAddModulesString())
                .as("Resolved JavaFX module names from %s", mojo.pathElements)
                .isNotEmpty();

        mojo.execute();

        assertThat(mojo.moduleDescriptor).isNull();
        assertThat(mojo.modulePathElements)
                .allSatisfy(path -> assertThat(mojo.pathElements.get(path).name()).startsWith("javafx."));
        assertThat(mojo.classPathElements)
                .anySatisfy(path -> assertThat(Path.of(path).getFileName().toString())
                        .isEqualTo("ordinary-dependency.jar"));

        Path image = buildDirectory.resolve("image");
        assertThat(image.resolve("app/classpath/entry-000/example/App.class")).exists();
        Path relocatedImage = temporaryDirectory.resolve("relocated image");
        Files.move(image, relocatedImage, StandardCopyOption.REPLACE_EXISTING);

        Path launcher = relocatedImage.resolve("bin").resolve(isWindows() ? "csv-visualizer.bat" : "csv-visualizer");
        Process process = new ProcessBuilder(launcher.toString(), "forwarded argument")
                .directory(relocatedImage.toFile())
                .redirectErrorStream(true)
                .start();
        try {
            assertThat(process.waitFor(60, TimeUnit.SECONDS)).isTrue();
            String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            assertThat(process.exitValue()).isZero();
            assertThat(output).contains(
                    "resolved-from-classpath|javafx.controls|present|configured,forwarded argument"
            );
        } finally {
            if (process.isAlive()) {
                process.destroyForcibly();
            }
        }
    }

    /// Verifies that a modular image uses a native launcher without copied classpath output.
    ///
    /// @throws Exception If compilation, linking, or application execution fails
    @Test
    @Timeout(value = 120, unit = TimeUnit.SECONDS)
    void createsModularImageWithNativeLauncher() throws Exception {
        Assumptions.assumeFalse(isWindows(), "This integration test invokes the generated POSIX launcher");
        Path applicationClasses = temporaryDirectory.resolve("modular-application-classes");
        Files.createDirectories(applicationClasses);

        Path moduleInfoSource = writeSource(
                "modular-application-source/module-info.java",
                """
                        module example.modular {
                            requires javafx.controls;
                        }
                        """
        );
        Path applicationSource = writeSource(
                "modular-application-source/example/App.java",
                """
                        package example;

                        import javafx.scene.control.Button;

                        public final class App {
                            public static void main(String[] args) {
                                System.out.printf(
                                        "%s|%s|%s|%s",
                                        App.class.getModule().getName(),
                                        Button.class.getModule().getName(),
                                        System.getProperty("fixture.option"),
                                        String.join(",", args)
                                );
                            }
                        }
                        """
        );
        List<Path> javafxModules = List.of(
                moduleJar(Control.class),
                moduleJar(Scene.class),
                moduleJar(Observable.class)
        );
        compileModularApplication(applicationClasses, javafxModules, moduleInfoSource, applicationSource);

        MavenProject project = mock(MavenProject.class);
        Build build = new Build();
        build.setOutputDirectory(applicationClasses.toString());
        when(project.getBuild()).thenReturn(build);
        when(project.getDependencies()).thenReturn(List.of());
        Set<Artifact> artifacts = Set.of(
                artifact("javafx-controls", moduleJar(Control.class)),
                artifact("javafx-graphics", moduleJar(Scene.class)),
                artifact("javafx-base", moduleJar(Observable.class))
        );
        when(project.getArtifacts()).thenReturn(artifacts);

        Path jdkHome = Path.of(System.getProperty("java.home"));
        Path jlink = jdkHome.resolve("bin").resolve(isWindows() ? "jlink.exe" : "jlink");
        Path buildDirectory = temporaryDirectory.resolve("modular-build-directory");

        JavaFXJlinkMojo mojo = new JavaFXJlinkMojo(new LocationManager(), null, mock(Archiver.class));
        mojo.setLog(new DefaultLog(new ConsoleLogger()));
        mojo.project = project;
        mojo.baseDirectory = temporaryDirectory;
        mojo.workingDirectory = temporaryDirectory;
        mojo.buildDirectory = buildDirectory;
        mojo.jlinkExecutable = jlink.toString();
        mojo.jmodsPath = jdkHome.resolve("jmods").toString();
        mojo.jlinkImageName = "modular-image";
        mojo.launcher = "sample";
        mojo.mainClass = "example.App";
        mojo.options = List.of("-Dfixture.option=present");

        mojo.execute();

        assertThat(mojo.moduleDescriptor).isNotNull();
        assertThat(mojo.classPathElements).isEmpty();
        Path image = buildDirectory.resolve("modular-image");
        assertThat(image.resolve("app/classpath")).doesNotExist();
        Path launcher = image.resolve("bin/sample");
        assertThat(launcher).isRegularFile();

        Process process = new ProcessBuilder(launcher.toString(), "forwarded argument")
                .directory(image.toFile())
                .redirectErrorStream(true)
                .start();
        try {
            assertThat(process.waitFor(60, TimeUnit.SECONDS)).isTrue();
            String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            assertThat(process.exitValue())
                    .withFailMessage("Modular launcher failed with output: %s", output)
                    .isZero();
            assertThat(output).contains("example.modular|javafx.controls|present|forwarded argument");
        } finally {
            if (process.isAlive()) {
                process.destroyForcibly();
            }
        }
    }

    /// Writes a Java source file below the temporary integration-test directory.
    ///
    /// @param relativePath The source path relative to the temporary root
    /// @param source       The source text to write
    /// @return The absolute source file path
    /// @throws IOException If the source file cannot be created
    private Path writeSource(String relativePath, String source) throws IOException {
        Path sourceFile = temporaryDirectory.resolve(relativePath);
        Files.createDirectories(sourceFile.getParent());
        return Files.writeString(sourceFile, source);
    }

    /// Compiles a source file to the requested output directory.
    ///
    /// @param outputDirectory The destination for compiled classes
    /// @param classpath       Optional classpath directory, or `null` if no dependency is needed
    /// @param sourceFile      The Java source to compile
    private void compile(Path outputDirectory, Path classpath, Path sourceFile) {
        var compiler = ToolProvider.getSystemJavaCompiler();
        assertThat(compiler).as("A full JDK is required for the integration test").isNotNull();
        List<String> arguments = new java.util.ArrayList<>(List.of("-d", outputDirectory.toString()));
        if (classpath != null) {
            arguments.add("-classpath");
            arguments.add(classpath.toString());
        }
        arguments.add(sourceFile.toString());
        assertThat(compiler.run(null, null, null, arguments.toArray(String[]::new)))
                .as("Java source compilation")
                .isZero();
    }

    /// Compiles a modular application against the supplied module path.
    ///
    /// @param outputDirectory The destination for compiled classes
    /// @param modulePath      The modules required during compilation
    /// @param sourceFiles     The module descriptor and application sources
    private void compileModularApplication(Path outputDirectory, List<Path> modulePath, Path... sourceFiles) {
        var compiler = ToolProvider.getSystemJavaCompiler();
        assertThat(compiler).as("A full JDK is required for the integration test").isNotNull();
        List<String> arguments = new java.util.ArrayList<>(List.of(
                "--module-path",
                String.join(File.pathSeparator, modulePath.stream().map(Path::toString).toList()),
                "-d",
                outputDirectory.toString()
        ));
        for (Path sourceFile : sourceFiles) {
            arguments.add(sourceFile.toString());
        }
        assertThat(compiler.run(null, null, null, arguments.toArray(String[]::new)))
                .as("Modular Java source compilation")
                .isZero();
    }

    /// Packages all compiled files below a directory into a JAR.
    ///
    /// @param classesDirectory The directory containing compiled classes
    /// @return The created JAR path
    /// @throws IOException If the JAR cannot be written
    private Path createJar(Path classesDirectory) throws IOException {
        Path jarFile = temporaryDirectory.resolve("ordinary-dependency.jar");
        try (JarOutputStream jar = new JarOutputStream(Files.newOutputStream(jarFile));
             Stream<Path> paths = Files.walk(classesDirectory)) {
            for (Path classFile : paths.filter(Files::isRegularFile).toList()) {
                String entryName = classesDirectory.relativize(classFile).toString().replace('\\', '/');
                jar.putNextEntry(new JarEntry(entryName));
                Files.copy(classFile, jar);
                jar.closeEntry();
            }
        }
        return jarFile;
    }

    /// Creates a Maven artifact stub backed by the given dependency file.
    ///
    /// @param artifactId The artifact identifier
    /// @param file       The artifact file
    /// @return An artifact whose resolved file points to `file`
    private Artifact artifact(String artifactId, Path file) {
        Artifact artifact = mock(Artifact.class);
        when(artifact.getArtifactId()).thenReturn(artifactId);
        when(artifact.getFile()).thenReturn(file.toFile());
        when(artifact.hasClassifier()).thenReturn(false);
        return artifact;
    }

    /// Resolves the JAR containing a class from a JavaFX module.
    ///
    /// @param moduleClass A class packaged in the target JavaFX module
    /// @return The JAR path containing `moduleClass`
    /// @throws URISyntaxException If the class location is not a valid file URI
    private Path moduleJar(Class<?> moduleClass) throws URISyntaxException {
        return Path.of(moduleClass.getProtectionDomain().getCodeSource().getLocation().toURI());
    }

    /// Checks whether the current operating system is Windows.
    ///
    /// @return `true` when the operating system name begins with `Windows`
    private boolean isWindows() {
        return System.getProperty("os.name").startsWith("Windows");
    }
}

package com.axiangyh.checkrep;

import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.*;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

public abstract class CheckRepTransformTask extends DefaultTask {

    @Input
    public abstract Property<String> getMode();

    @InputFiles
    @PathSensitive(PathSensitivity.RELATIVE)
    public abstract ConfigurableFileCollection getClassDirectories();

    @TaskAction
    public void transform() {
        String mode = getMode().get();
        if (!mode.equals("test") && !mode.equals("release")) {
            throw new GradleException("checkRep mode must be 'test' or 'release'");
        }
        for (File root : getClassDirectories()) {
            if (!root.exists()) continue;
            try (Stream<Path> paths = Files.walk(root.toPath())) {
                paths.filter(p -> p.toString().endsWith(".class")).forEach(p -> transformClass(p, mode));
            } catch (IOException e) {
                throw new GradleException("Could not transform classes in " + root, e);
            }
        }
    }

    private void transformClass(Path path, String mode) {
        try {
            byte[] input = Files.readAllBytes(path);
            ClassReader reader = new ClassReader(input);
            ClassWriter writer = new ClassWriter(reader, ClassWriter.COMPUTE_MAXS);
            reader.accept(new CheckRepClassVisitor(writer, mode), ClassReader.EXPAND_FRAMES);
            Files.write(path, writer.toByteArray());
        } catch (IOException e) {
            throw new GradleException("Could not transform " + path, e);
        }
    }
}

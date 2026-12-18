package com.axiangyh.checkrep;

import org.gradle.api.GradleException;
import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.tasks.SourceSetContainer;
import org.gradle.api.tasks.TaskProvider;

import java.io.File;
import java.net.URISyntaxException;

public class CheckRepGradlePlugin implements Plugin<Project> {

    @Override
    public void apply(Project project) {
        project.getPluginManager().withPlugin("java", ignored -> {
            SourceSetContainer sets = project.getExtensions().getByType(SourceSetContainer.class);
            sets.configureEach(sourceSet -> {
                String compileName = sourceSet.getCompileJavaTaskName();
                String transformName = "checkRepTransform_" + sourceSet.getName();
                TaskProvider<?> transform = project.getTasks().register(transformName, CheckRepTransformTask.class, task -> {
                    task.setGroup("build");
                    task.setDescription("Instruments compiled classes with checkRep calls");
                    task.getMode().convention(project.getProviders().gradleProperty("checkrep.mode").orElse("test"));
                    task.getClassDirectories().from(sourceSet.getOutput().getClassesDirs());
                    task.dependsOn(compileName);
                });
                project.getTasks().named(sourceSet.getClassesTaskName()).configure(task -> task.dependsOn(transform));
            });
            project.getPluginManager().withPlugin("java", plugin -> {
                ConfigurableFileCollection pluginArtifact = project.files(getPluginArtifact());
                project.getDependencies().add("compileOnly", pluginArtifact);
                project.getDependencies().add("runtimeOnly", pluginArtifact);
                project.getDependencies().add("annotationProcessor", pluginArtifact);
            });
        });
    }

    private File getPluginArtifact() {
        try {
            return new File(CheckRepGradlePlugin.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        } catch (URISyntaxException exception) {
            throw new GradleException("Could not locate CheckRep plugin artifact", exception);
        }
    }
}
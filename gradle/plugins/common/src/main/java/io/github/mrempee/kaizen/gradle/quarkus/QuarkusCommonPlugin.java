package io.github.mrempee.kaizen.gradle.quarkus;

import com.github.vlsi.jandex.JandexPlugin;
import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.artifacts.VersionCatalogsExtension;
import org.gradle.api.plugins.JavaPlugin;
import org.gradle.api.tasks.compile.JavaCompile;
import org.gradle.api.tasks.testing.Test;
import org.jetbrains.annotations.NotNull;

public class QuarkusCommonPlugin implements Plugin<Project> {

  private Project project;

  @Override
  public void apply(@NotNull Project project) {
    this.project = project;

    project.getPluginManager().apply(JavaPlugin.class);
    project.getPluginManager().apply(JandexPlugin.class);

    String jetbrainsAnnotations = getDependencyFromCatalogue("annotations");
    String quarkusBom = getDependencyFromCatalogue("quarkus-bom");

    project.getDependencies().add("compileOnly", jetbrainsAnnotations);
    project.getDependencies().add("implementation", project.getDependencies().enforcedPlatform(quarkusBom));
    project.getDependencies().add("implementation", "io.quarkus:quarkus-arc");

    project.getTasks().withType(Test.class).configureEach(test -> {
      test.systemProperty("java.util.logging.manager", "org.jboss.logmanager.LogManager");
    });

    project.getTasks().withType(JavaCompile.class).configureEach(task -> {
      task.getOptions().setEncoding("UTF-8");
      task.getOptions().getCompilerArgs().add("-parameters");
    });
  }

  private String getDependencyFromCatalogue(String alias) {
    VersionCatalogsExtension catalogs = project.getExtensions().getByType(VersionCatalogsExtension.class);
    return catalogs.named("libs").findLibrary(alias)
                   .orElseThrow(() -> new RuntimeException(alias + " not found in libs.toml"))
                   .get().toString();
  }

}

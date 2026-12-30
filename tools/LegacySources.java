import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Both build entry points use this tool. Apply ordinary source patches to a
 * private build tree, then isolate the classes by package before javac runs.
 * Never patch the checkout or put a Minecraft class in the distributable.
 */
public final class LegacySources {
    public static void main(String[] args) throws Exception {
        String adapter = args[0];
        var patches = switch (adapter) {
            case "mc261" -> List.of("26.2", "26.1.2");
            case "mc262" -> List.of("26.2");
            default -> throw new IllegalArgumentException(adapter);
        };
        Path base = Path.of("src/main/java/com/orrecipebookfix");
        Path output = Path.of(args[1]).resolve("com/orrecipebookfix").resolve(adapter);
        Path stage = Files.createTempDirectory("orfix-platform-");
        try {
            try (var paths = Files.walk(base)) {
                for (var file : paths.filter(p -> p.toString().endsWith(".java")).toList()) {
                    var dest = stage.resolve(base.relativize(file));
                    Files.createDirectories(dest.getParent());
                    Files.writeString(dest, Files.readString(file).replace("\r\n", "\n"));
                }
            }
            for (String version : patches) {
                var diff = Path.of("src/compat", version + ".patch").toAbsolutePath();
                var builder = new ProcessBuilder("git", "-c", "core.autocrlf=false",
                    "apply", "--no-index", "--whitespace=error", diff.toString());
                builder.environment().remove("GIT_DIR");
                builder.environment().remove("GIT_WORK_TREE");
                if (builder.directory(stage.toFile()).inheritIO().start().waitFor() != 0)
                    throw new IOException("Cannot apply " + diff + " to the shared sources");
            }
            try (var paths = Files.walk(stage)) {
                for (var file : paths.filter(p -> p.toString().endsWith(".java")).toList()) {
                    String name = file.getFileName().toString();
                    // One entry point and mixin selector for the whole JAR.
                    if (name.equals("OrRecipeBookFixClient.java") || name.equals("RecipeBookFixMixinPlugin.java")
                            || name.equals("ReiEntrypoint.java") || name.equals("JadeEntrypoint.java") || name.equals("RecipeSlotTagMixin.java")) continue;
                    var dest = output.resolve(stage.relativize(file));
                    Files.createDirectories(dest.getParent());
                    Files.writeString(dest, Files.readString(file)
                        .replace("com.orrecipebookfix", "com.orrecipebookfix." + adapter)
                        .replace("com/orrecipebookfix", "com/orrecipebookfix/" + adapter));
                }
            }
        } finally {
            try (var paths = Files.walk(stage)) {
                for (var file : paths.sorted(java.util.Comparator.reverseOrder()).toList()) Files.delete(file);
            }
        }
    }
}

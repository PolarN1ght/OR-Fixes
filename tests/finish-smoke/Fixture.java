import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.zip.ZipFile;

/** Extract only the shader includes used by the offline test, never the entire server pack. */
class Fixture {
    public static void main(String[] args) throws IOException {
        String[] includes = {
            "originsenhanced/shaders/include/oe_finish_runtime.glsl",
            "minecraft/shaders/include/utils.glsl",
            "minecraft/shaders/include/finish_atlas.glsl",
            "minecraft/shaders/include/finish_phantom.glsl",
            "minecraft/shaders/include/finishes.glsl",
            "minecraft/shaders/include/rig_vars.glsl",
            "minecraft/shaders/include/rig.glsl"
        };
        try (var zip = new ZipFile(args[0])) {
            for (String name : includes) {
                var entry = zip.getEntry("overlay_26_3/assets/" + name);
                if (entry == null) entry = zip.getEntry("assets/" + name);
                if (entry == null) throw new IOException("Missing server shader include " + name);
                Path output = Path.of(args[1], "assets", name);
                Files.createDirectories(output.getParent());
                try (var input = zip.getInputStream(entry)) {
                    Files.copy(input, output, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
    }
}

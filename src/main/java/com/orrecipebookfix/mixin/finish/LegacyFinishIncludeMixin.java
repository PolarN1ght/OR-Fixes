package com.orrecipebookfix.mixin.finish;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.orrecipebookfix.finish.FinishAtlasPadding;
import java.util.Map;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;

// 26.1.2 and 26.2 resolve imports directly from the shader preprocessor's file map.
@Mixin(targets = "net.minecraft.client.renderer.ShaderManager$1")
public abstract class LegacyFinishIncludeMixin {
    @Shadow @Final private Map<Identifier, Resource> val$files;
    @ModifyExpressionValue(method = "applyImport", require = 0, at = @At(value = "INVOKE",
        target = "Lorg/apache/commons/io/IOUtils;toString(Ljava/io/Reader;)Ljava/lang/String;"))
    private String orfix$align(String source, @Local Identifier id) {
        Resource resource = val$files.get(id);
        return resource == null ? source : FinishAtlasPadding.adjust(source, id, resource);
    }
}

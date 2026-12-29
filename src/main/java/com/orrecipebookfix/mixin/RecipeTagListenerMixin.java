package com.orrecipebookfix.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.orrecipebookfix.OriginServer;
import com.orrecipebookfix.client.RecipeTagRepair;
import java.util.List;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundRecipeBookAddPacket.Entry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class RecipeTagListenerMixin {
	// 解码登录后的第一批包时，Minecraft.player 可能尚未就绪。
	@Inject(method = "<init>", at = @At("RETURN"))
	private void orfix$recipeConnection(CallbackInfo ci) {
		ClientPacketListener listener = (ClientPacketListener) (Object) this;
		RecipeTagRepair.connect(listener.registryAccess(), listener.getServerData() != null && OriginServer.matches(listener.getServerData().ip));
	}

	@ModifyExpressionValue(method = "handleRecipeBookAdd", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/network/protocol/game/ClientboundRecipeBookAddPacket;entries()Ljava/util/List;"))
	private List<Entry> orfix$recipeTags(List<Entry> entries) {
		return RecipeTagRepair.resolve(entries, ((ClientPacketListener) (Object) this).registryAccess());
	}
}

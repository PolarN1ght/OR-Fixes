package com.orrecipebookfix.statue;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.math.Transformation;
import com.orrecipebookfix.mixin.finish.FinishLayerAccessor;
import com.orrecipebookfix.mixin.finish.FinishStateAccessor;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PlayerSkinRenderCache.RenderInfo;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.ItemDisplayEntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.item.component.ResolvableProfile;
import org.joml.Vector3f;

/** Only the statue band is handled here. Gesture and ordinary head slots are left alone. */
public final class StatueRenderer {
	private static final int START = 8192, SPACING = 256, PARTS = 6;
	public record Part(int body, int palette, Supplier<RenderInfo> skin) {}

	private StatueRenderer() {}

	static int slot(float y) {
		if (!Float.isFinite(y) || -y <= START - SPACING / 2) return -1;
		int index = Math.round((-y - START) / SPACING);
		return index < PARTS * StonePalette.PALETTE_COUNT ? index : -1;
	}

	public static void extract(ItemDisplayEntityRenderState state, ResolvableProfile profile) {
		var original = state.renderState;
		if (profile == null || original == null) return;
		var transform = original.transformation().get(state.interpolationProgress);
		var pos = transform.translation();
		int slot = slot(pos.y());
		if (slot < 0) return;
		var skin = Minecraft.getInstance().playerSkinRenderCache().createLookup(profile);
		var corrected = new Transformation(new Vector3f(pos.x(), pos.y() + START + slot * SPACING, pos.z()),
			transform.leftRotation(), transform.scale(), transform.rightRotation());
		state.renderState = new Display.RenderState(Display.GenericInterpolator.constant(corrected),
			original.billboardConstraints(), original.brightnessOverride(), original.shadowRadius(),
			original.shadowStrength(), original.glowColorOverride());
		((StatueState) state).orfix$statue(new Part(slot % PARTS, slot / PARTS, skin));
	}

	public static boolean submit(ItemDisplayEntityRenderState state, PoseStack pose,
			SubmitNodeCollector collector, int light) {
		Part data = ((StatueState) state).orfix$statue();
		if (data == null) return false;
		RenderInfo info;
		try {
			info = data.skin().get();
		} catch (java.util.concurrent.CompletionException | java.util.concurrent.CancellationException ex) {
			return false;
		}
		if (info == null) return false;
		var skin = info.playerSkin();
		var texture = StoneTextureCache.stone(skin.body().texturePath(), data.palette());
		var model = StatueModel.get(data.body(), skin.model() == PlayerModelType.SLIM);
		var item = (FinishStateAccessor) state.item;
		var transform = item.orfix$activeLayerCount() == 0 ? ItemTransform.NO_TRANSFORM
			: ((FinishLayerAccessor) item.orfix$layers()[0]).orfix$itemTransform();
		pose.pushPose();
		try {
			pose.rotate(Axis.YP.rotation((float) Math.PI));
			new ItemTransform(transform.rotation(), transform.translation(), new Vector3f(0.9375F))
				.apply(item.orfix$displayContext().leftHand(), pose.last());
			pose.translate(0.5, 0.0, 0.5);
			pose.scale(-1, -1, 1);
			collector.submitModel(model, Unit.INSTANCE, pose, model.renderType(texture), light,
				OverlayTexture.NO_OVERLAY, state.outlineColor);
			return true;
		} finally {
			pose.popPose();
		}
	}
}

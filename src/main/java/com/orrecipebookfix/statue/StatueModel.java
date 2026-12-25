package com.orrecipebookfix.statue;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Unit;

/** Local, immutable geometry for the six statue parts and the two narrow arms. */
final class StatueModel extends Model<Unit> {
	private static final StatueModel[] PARTS = {
		part(8, 8, 8, 0, 0, 32, 0, 0.5f),
		part(4, 12, 4, 40, 16, 40, 32, 0.25f),
		part(4, 12, 4, 32, 48, 48, 48, 0.25f),
		part(8, 12, 4, 16, 16, 16, 32, 0.25f),
		part(4, 12, 4, 0, 16, 0, 32, 0.25f),
		part(4, 12, 4, 16, 48, 0, 48, 0.25f),
		part(3, 12, 4, 40, 16, 40, 32, 0.25f),
		part(3, 12, 4, 32, 48, 48, 48, 0.25f)
	};

	private StatueModel(ModelPart root) {
		super(root, RenderTypes::entityTranslucent);
	}

	static StatueModel get(int part, boolean slim) {
		return PARTS[slim && (part == 1 || part == 2) ? part + 5 : part];
	}

	private static StatueModel part(int w, int h, int d, int u, int v, int u2, int v2, float outer) {
		MeshDefinition mesh = new MeshDefinition();
		float x = -w / 2f, z = -d / 2f;
		var cubes = CubeListBuilder.create().texOffs(u, v).addBox(x, -8, z, w, h, d)
			.texOffs(u2, v2).addBox(x, -8, z, w, h, d, new CubeDeformation(outer));
		mesh.getRoot().addOrReplaceChild("part", cubes, PartPose.rotation(0, (float)Math.PI, 0));
		return new StatueModel(LayerDefinition.create(mesh, 64, 64).bakeRoot());
	}
}

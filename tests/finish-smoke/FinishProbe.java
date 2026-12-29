package com.orrecipebookfix.smoke;

import com.mojang.blaze3d.vertex.PoseStack;
import com.orrecipebookfix.RecipeIdentityContents;
import com.orrecipebookfix.finish.*;
import com.orrecipebookfix.statue.*;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.client.renderer.PlayerSkinRenderCache.RenderInfo;
import net.minecraft.client.renderer.entity.state.ItemDisplayEntityRenderState;
import net.minecraft.world.entity.Display;
import java.lang.reflect.Proxy;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.client.resources.model.geometry.*;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Vector3f;

/** Isolated, offline 26.3 client test. No OR+ or Fabric API references. */
public final class FinishProbe {
	private static final String mode = System.getProperty("orfix.testMode");
	private static int ticks;
	public static int oeCalls;
	private static final boolean oe = net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("originsenhanced");
	private static CompletableFuture<Void> reload;
	private static Object firstSample;

	private static void check(boolean value, String msg) {
		if (!value) throw new AssertionError(msg);
	}

	public static void tick(Minecraft mc) {
		if ("views".equals(mode)) {
			ViewProbe.tick(mc);
			return;
		}
		if (!mc.isGameLoadFinished() || ticks < 0) return;
		if (reload != null && !reload.isDone()) return;
		if (++ticks < 8) return;
		ticks = -1;
		try {
			boolean plus = "plus".equals(mode);
			boolean bare = "bare".equals(mode);
			boolean active = "active".equals(mode) || "reload".equals(mode);
			var contents = new StackedItemContents();
			check((contents instanceof RecipeIdentityContents) != plus, "recipe mixin decision");
			if (!plus) {
				contents.accountStack(new ItemStack(net.minecraft.core.Holder.direct(Items.PAPER, net.minecraft.core.component.DataComponentMap.EMPTY), 3), 2);
				var counts = ((RecipeIdentityContents)contents).orfix$identityCounts();
				check(counts.get("item:minecraft:paper") == 2, "recipe count");
				contents.clear();
				check(counts.isEmpty(), "recipe reset");
			}
			var profile = testSkins(mc, plus);
			boolean accessor = Arrays.stream(ItemStackRenderState.class.getInterfaces())
				.anyMatch(c -> c.getName().endsWith(".FinishStateAccessor"));
			check(accessor == !plus, "shared item accessors " + accessor);
			check(((Object) new ItemDisplayEntityRenderState() instanceof StatueState) == (!plus && !bare),
				"shader-only mixins");
			check(hasHook(net.minecraft.client.gui.screens.inventory.AbstractContainerScreen.class,
				"orfix$singleInventoryDrop") != plus, "drag hook");
			check(hasHook(net.minecraft.client.renderer.entity.DisplayRenderer.ItemDisplayRenderer.class,
				"orfix$fitTack") != plus, "tack hook");
			check(hasHook(net.minecraft.client.resources.model.ClientItemInfoLoader.LoadedClientInfos.class,
				"orfix$indexHorseModels") != plus, "model hook");
			System.out.println("FIXTEST mode=" + mode + " recipe=" + !plus + " renderHooks=" + accessor);
			if (!bare && !plus) {
				boolean runtime = mc.getResourceManager().getResource(Identifier.parse(
					"originsenhanced:shaders/include/oe_finish_runtime.glsl")).isPresent();
				check(runtime == !"nopack".equals(mode), "server resources");
				if (!"off".equals(mode)) preparePipeline();
				check(ExternalShaderPipeline.isActive() == !"off".equals(mode), "iris state");
				System.out.println("FIXTEST runtime=" + runtime + " Iris=" + ExternalShaderPipeline.isActive());
			}
			if (!plus) {
				var atlas = (TextureAtlas)mc.getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS);
				var sprite = atlas.getSprite(Identifier.parse("minecraft:block/stone"));
				submit(sprite, 0xffff14ff, active, false);
				submit(sprite, 0xffff15ff, active, active);
				submit(sprite, 0xffff1eff, active, false);
				submit(sprite, 0xffffffff, false, false);
				submit(sprite, 0xff2200ff, false, false);
				System.out.println("FIXTEST submit crate=11 emissive=11 bubble=16 ordinary=2 OK");
				if (active) {
					testStatue(mc,profile);
					testGlass(sprite);
					var cache = FinishTextureCache.INSTANCE;
					var sample = cache.resolveAnimated(sprite, 11, null, 1.0F);
					check(sample != null && sample != firstSample, "atlas invalidation");
					for (int id = 1; id <= 16; id++) {
						var a = cache.resolveAnimated(sprite, id, null, 1.0F);
						check(a != null && a.u1() > a.u0() && a.v1() > a.v0(), "animated " + id);
					}
					var face = new FinishFace(0,0,1,1,1,0,0,0,1,0,1L);
					var other = new FinishFace(0,0,1,1,1,0,0,0,1,0,2L);
					var view = new FinishView(-.5f,-.5f,-3,1,0,0,0,1,0,0,0,1);
					for (int id : new int[]{8,11,12,14,15,16}) {
						var a = cache.resolveView(sprite,id,face,view);
						var b = cache.resolveView(sprite,id,other,view);
						check(a != null && b != null && !a.equals(b), "view " + id);
					}
					System.out.println("FIXTEST animated=16 view=6 distinctFaces=6 reload=" + (reload!=null));
					if ("reload".equals(mode) && reload == null) {
						firstSample = sample;
						reload = mc.reloadResourcePacks();
						ticks = 0;
						return;
					}
					if (reload != null) reload.join();
				}
			}
			System.out.println("FIXTEST PASS " + mode);
		} catch (Throwable t) {
			System.out.println("FIXTEST FAIL " + t);
			t.printStackTrace();
		}
		mc.stop();
	}

	private static boolean hasHook(Class<?> type, String name) {
		return Arrays.stream(type.getDeclaredMethods()).anyMatch(m -> m.getName().contains(name));
	}

	static void preparePipeline() throws Exception {
		var iris = Class.forName("net.irisshaders.iris.Iris");
		var manager = iris.getMethod("getPipelineManager").invoke(null);
		var id = Class.forName("net.irisshaders.iris.shaderpack.materialmap.NamespacedId");
		var pipe = manager.getClass().getMethod("preparePipeline",id).invoke(manager,
			id.getConstructor(String.class,String.class).newInstance("minecraft","overworld"));
		System.out.println("FIXTEST world=" + pipe.getClass().getName() + " shader=" +
			iris.getMethod("getCurrentPackName").invoke(null));
	}

	private static void submit(TextureAtlasSprite sprite, int tint, boolean baked, boolean emissive) {
		var state = new ItemStackRenderState();
		var layer = state.newLayer();
		var q = quad(sprite);
		layer.setQuads(ItemQuads.split(List.of(q)));
		layer.tintLayers().add(tint);
		var calls = new ArrayList<Object[]>();
		var collector = (SubmitNodeCollector)Proxy.newProxyInstance(FinishProbe.class.getClassLoader(),
			new Class<?>[]{SubmitNodeCollector.class}, (obj, method, args) -> {
				if (method.getName().equals("submitItem")) calls.add(args);
				return null;
			});
		int before = oeCalls;
		state.submit(new PoseStack(), collector, 99, 88, 77);
		if (oe) {
			check(oeCalls - before == (baked ? 0 : 1), "unexpected OE submissions " + (oeCalls - before));
			System.out.println("FIXTEST OE baked=" + baked + " calls=" + (oeCalls - before));
		}
		check(calls.size()==1,"submissions="+calls.size());
		var args = calls.getFirst();
		var result = ((ItemQuads)args[6]).all().getFirst();
		check((result != q)==baked, "rebake mismatch " + Integer.toHexString(tint));
		check((int)args[2]==(emissive ? 15728880 : 99) && (int)args[3]==88 && (int)args[4]==77, "light/overlay/outline");
		check(layer.tintLayers().getInt(0)==tint,"source tint");
		if (baked) {
			var out = Identifier.parse("or_recipebook_fix:runtime/finish_atlas");
			check(result.materialInfo().itemRenderType()==RenderTypes.itemTranslucent(out)
				&& result.materialInfo().tintIndex()==-1 && ((int[])args[5]).length==0, "atlas tint");
		}
	}
	private static Object read(Object owner, String name) throws Exception {
		var f = owner.getClass().getDeclaredField(name);
		f.setAccessible(true);
		return f.get(owner);
	}

	@SuppressWarnings("unchecked")
	private static ResolvableProfile testSkins(Minecraft mc, boolean plus) throws Exception {
		var cache = mc.playerSkinRenderCache();
		var profile = ResolvableProfile.createResolved(new com.mojang.authlib.GameProfile(
			java.util.UUID.randomUUID(), "ORFixProbe"));
		var defaults = (com.google.common.cache.LoadingCache<ResolvableProfile,RenderInfo>) read(cache, "defaultSkinCache");
		var actual = (com.google.common.cache.LoadingCache<ResolvableProfile,CompletableFuture<Optional<RenderInfo>>>) read(cache, "renderInfoCache");
		var pending = new CompletableFuture<Optional<RenderInfo>>();
		actual.put(profile, pending);
		var before = cache.getOrDefault(profile);
		check(((Object)before instanceof com.orrecipebookfix.SkinView) != plus, "skin mixin decision");
		if (plus) return profile;
		check(cache.getOrDefault(profile) == before && cache.lookup(profile)==pending, "healthy entry");
		var tex = new DynamicTexture("test fallback", 4, 4, true);
		var field = RenderInfo.class.getDeclaredField("textureView");
		field.setAccessible(true);
		field.set(before, tex.getTextureView());
		tex.close();
		check(((com.orrecipebookfix.SkinView)(Object)before).orfix$closed(), "simulate closed view");
		var refreshed = cache.createLookup(profile).get();
		check(refreshed != before && cache.lookup(profile)==pending, "refresh only dead default");
		check(!before.textureView().isClosed(), "old supplier rebind");
		var bad = new DynamicTexture("test resolved",4,4,true);
		field.set(before,bad.getTextureView());
		bad.close();
		pending.complete(Optional.of(before));
		check(cache.lookup(profile)!=pending, "dead resolved entry kept");
		check(defaults.getIfPresent(profile)==refreshed, "healthy default dropped");
		actual.put(profile, CompletableFuture.completedFuture(Optional.empty()));
		System.out.println("FIXTEST skin healthy/pending/dead-default/dead-resolved/stale-supplier OK");
		return profile;
	}

	private static void testStatue(Minecraft mc, ResolvableProfile profile) throws Exception {
		var state = new ItemDisplayEntityRenderState();
		check(state instanceof StatueState,"statue hook");
		state.item.newLayer();
		var calls = new ArrayList<Object[]>();
		var collector = (SubmitNodeCollector) Proxy.newProxyInstance(FinishProbe.class.getClassLoader(),
			new Class<?>[]{SubmitNodeCollector.class}, (p,m,a)->{
				if(m.getName().equals("submitModel")) calls.add(a);
				return null;
			});
		var poses = new PoseStack();
		for (int i = -1; i <= 174; i++) {
			((StatueState)state).orfix$statue(null);
			float y = i < 0 ? -1024 : -(8192 + i * 256) + 0.25f;
			var tr = new com.mojang.math.Transformation(new Vector3f(1,y,3),null,null,null);
			state.renderState = new Display.RenderState(Display.GenericInterpolator.constant(tr),
				Display.BillboardConstraints.FIXED, -1, Display.FloatInterpolator.constant(0),
				Display.FloatInterpolator.constant(1), -1);
			StatueRenderer.extract(state, profile);
			var part = ((StatueState)state).orfix$statue();
			if (i<0 || i==174) {
				check(part==null && !StatueRenderer.submit(state,poses,collector,1),"non-statue");
				continue;
			}
			check(part.body()==i%6 && part.palette()==i/6,"slot "+i);
			check(state.renderState.transformation().get(0).translation().y()==0.25f, "offset");
			check(StatueRenderer.submit(state, poses, collector, 120),"statue submit");
		}
		check(calls.size()==174 && poses.isEmpty(),"statue count/poses");
		var cache = Class.forName("com.orrecipebookfix.statue.StoneTextureCache");
		var f = cache.getDeclaredField("CACHE");
		f.setAccessible(true);
		var textures = (Map<?,?>) f.get(null);
		check(textures.size()==29, "palette count "+textures.size());
		var method = cache.getDeclaredMethod("stone", Identifier.class, int.class);
		method.setAccessible(true);
		var custom = Identifier.parse("orfix_probe:testskin");
		var tex = new DynamicTexture("test skin",64,64,true);
		tex.getPixels().fillRect(0,0,64,64,0xff4e4d4e);
		tex.getPixels().setPixel(0,0,0);
		mc.getTextureManager().register(custom,tex);
		var granite = (Identifier) method.invoke(null,custom,8);
		var pixels = ((DynamicTexture)mc.getTextureManager().getTexture(granite)).getPixels();
		check(pixels.getPixel(0,0)==0 && pixels.getPixel(1,1)==0xff462c22,"granite and alpha");
		mc.getTextureManager().release(custom);
		System.out.println("FIXTEST statue parts=174 palettes=29 named/default/alpha/bounds OK");
	}

	private static final class TestSprite extends TextureAtlasSprite {
		TestSprite(SpriteContents contents) {
			super(TextureAtlas.LOCATION_BLOCKS, contents, 16,16,0,0,0);
		}
	}

	private static BakedQuad quad(TextureAtlasSprite sprite) {
		var id = sprite.atlasLocation();
		var mat = new BakedQuad.MaterialInfo(sprite, ChunkSectionLayer.CUTOUT, RenderTypes.itemCutout(id),
			RenderTypes.itemCutoutGlint(id), RenderTypes.itemCutoutGlintSpecial(id), 0, null, 0);
		float u = sprite.getU0(), v = sprite.getV0(), s = sprite.getU1(), t = sprite.getV1();
		return new BakedQuad(new Vector3f(0,1,0),new Vector3f(0,0,0),new Vector3f(1,0,0),
			new Vector3f(1,1,0),UVPair.pack(u,v),UVPair.pack(u,t),UVPair.pack(s,t),UVPair.pack(s,v),
			Direction.SOUTH,mat);
	}

	private static void testGlass(TextureAtlasSprite ordinary) throws Exception {
		String tube="minecraft:custom/furniture/space/cryotank_tube";
		String liquid="minecraft:custom/furniture/halloween/organ_jar_fluid";
		check(FurnitureGlass.modelSlot(3613.5f)==-1 && FurnitureGlass.modelSlot(3615f)==-1, "other models");
		for(int id : new int[]{15128,3613,3614}) {
			int slot = FurnitureGlass.modelSlot((float)id);
			check(slot>=0,"model");
			for(String sprite : new String[]{tube,liquid}) {
				var state = new ItemStackRenderState();
				var layer=state.newLayer();
				layer.tintLayers().add(0xff123456);
				try(var c = new SpriteContents(Identifier.parse(sprite),
						new net.minecraft.client.resources.metadata.animation.FrameSize(16,16),
						new com.mojang.blaze3d.platform.NativeImage(16,16,true))) {
					var glass = quad(new TestSprite(c));
					var bubble = quad(ordinary);
					layer.setQuads(ItemQuads.split(List.of(glass,bubble)));
					FurnitureGlass.apply(state,slot);
					var quads = ((com.orrecipebookfix.mixin.finish.FinishLayerAccessor)layer).orfix$quads().all();
					check(quads.contains(bubble) && layer.tintLayers().getInt(0)==0xff123456, "bubble and base");
					if((id==15128)==sprite.equals(tube)) {
						check(layer.tintLayers().size()==2 && layer.tintLayers().getInt(1)==0xc2123456, "glass alpha");
						check(quads.stream().anyMatch(q->q.materialInfo().tintIndex()==1), "glass index");
					} else check(layer.tintLayers().size()==1 && quads.contains(glass), "unrelated sprite");
				}
			}
		}
		System.out.println("FIXTEST glass models=3 mismatch=3 bubble/alpha OK");
	}
}

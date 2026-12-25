package com.orrecipebookfix.finish;

import com.orrecipebookfix.OrRecipeBookFix;
import java.lang.reflect.Method;

/** Resolve the optional Iris API once. Unknown shader state leaves vanilla rendering intact. */
public final class ExternalShaderPipeline {
	private static final Object[] NO_ARGS = {};
	private static final IrisApi API = resolve();

	private record IrisApi(Object instance, Method enabled, Method shadow) {}

	private ExternalShaderPipeline() {}

	private static IrisApi resolve() {
		try {
			Class<?> c = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
			return new IrisApi(c.getMethod("getInstance").invoke(null),
				c.getMethod("isShaderPackInUse"), c.getMethod("isRenderingShadowPass"));
		} catch (ReflectiveOperationException | LinkageError e) {
			OrRecipeBookFix.LOGGER.warn("[OR-Fixes] 无法读取 Iris 光影状态，保留原渲染", e);
			return null;
		}
	}

	public static boolean isActive() {
		return API != null && query(API.enabled(), false);
	}

	public static boolean isShadowPass() {
		return API != null && query(API.shadow(), true);
	}

	private static boolean query(Method method, boolean fallback) {
		try {
			return (boolean) method.invoke(API.instance(), NO_ARGS);
		} catch (ReflectiveOperationException | RuntimeException e) {
			return fallback;
		}
	}
}

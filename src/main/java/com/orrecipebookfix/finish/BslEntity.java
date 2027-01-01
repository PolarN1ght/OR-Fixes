package com.orrecipebookfix.finish;

public final class BslEntity {
    private BslEntity() {}
    public static String fix(String source) {
		// Iris keeps mc_Entity for synthetic vertices and creates iris_Entity for terrain.
		if (!source.contains("int blockID = int(mod(max(")) return source;
		if (source.contains("const vec4 mc_Entity = vec4(")) {
			source = source.replace("int blockID = int(mod(max(mc_Entity.x - 10000, 0), 10000));",
					"int blockID = int(mod(max(mc_Entity.x - 10000.0, 0.0), 10000.0));");
		}
		if (source.contains("vec4 iris_Entity = vec4(")) {
			source = source.replace("int blockID = int(mod(max(iris_Entity.x - 10000, 0), 10000));",
					"int blockID = int(mod(max(iris_Entity.x - 10000.0, 0.0), 10000.0));");
		}
		return source;
    }
}

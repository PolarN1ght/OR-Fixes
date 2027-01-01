package com.orrecipebookfix.finish;

import java.util.Set;
import org.joml.Matrix4f;

public final class FinishSelfTest {
	private static int count;

	private static void check(boolean condition) {
		if (!condition) throw new AssertionError("finish check " + count);
		count++;
	}

	public static void main(String[] args) {
        String atlas = "const vec2 FINISH_ATLAS=vec2(1.);";
        String sample = "+FINISH_ATLAS)/dim";
        String src = "else if(finish==5.){vec2(16.,288.)vec2(64.,288.)" + sample.repeat(6)
            + "}else if(finish==6.)" + sample;
        for (int bit = 0; bit <= 6; bit++) {
            String expected = bit <= 1 ? src : src.substring(0,src.lastIndexOf(sample))
                .replace(sample, "+vec2(" + (1 << Math.min(bit-1,4)) + ".))/dim") + sample;
            check(FinishAtlasPadding.align(src,atlas,bit).equals(expected));
        }
        check(FinishAtlasPadding.align(src,"other",3).equals(src));
        check(FinishAtlasPadding.align(src.replace("288.","289."),atlas,3).contains(sample.repeat(6)));
        for (String name : new String[]{"mc_Entity","iris_Entity"}) {
            String line = "int blockID = int(mod(max(" + name + ".x - 10000, 0), 10000));";
            String shader = "const vec4 " + name + " = vec4(0.0);" + line;
            check(BslEntity.fix(line).equals(line));
            check(BslEntity.fix(shader).contains(".x - 10000.0, 0.0), 10000.0)"));
            check(BslEntity.fix(BslEntity.fix(shader)).equals(BslEntity.fix(shader)));
        }
		for (int id = 1; id <= 16; id++) {
			check(FinishMarker.usesView(id) == Set.of(8, 11, 12, 14, 15, 16).contains(id));
			for (int bit = 0; bit < 2; bit++) {
				int color = 0xffff00ff | (((id - 1) * 2 + bit) << 8);
				check(FinishMarker.decode(3, color).equals(new FinishMarker(3, id, bit == 1)));
			}
		}
		check(FinishMarker.decode(0, 0xffff14ff).equals(new FinishMarker(0, 11, false)));
		check(FinishMarker.decode(1, 0xffff15ff).equals(new FinishMarker(1, 11, true)));
		for (int color : new int[]{0xfffffeff, 0xffffffff, 0x00ffffff, 0xfffe00ff, 0xffff00fe, 0, 0xff00ff00}) {
			check(FinishMarker.decode(0, color) == null);
		}
		var face = new FinishView(0,0,-4, 1,0,0, 0,1,0, 0,0,1);
		var shifted = new FinishView(1,0,-4, 1,0,0, 0,1,0, 0,0,1);
		var tilted = new FinishView(0,0,-4, 1,0,0, 0,1,0, 1,0,0);
		var camera = new Matrix4f();
		for (int id : new int[]{8,11,12,14,15,16}) {
			var a = FinishViewKey.of(id, face, camera);
			check(a.equals(FinishViewKey.of(id, shifted, camera)) == (id < 15));
			check(!a.equals(FinishViewKey.of(id, tilted, camera)));
			check(a.equals(FinishViewKey.of(id, face, new Matrix4f().rotateY(1))) == (id != 8 && id != 12));
		}
		System.out.println("all " + count + " finish checks passed");
	}
}

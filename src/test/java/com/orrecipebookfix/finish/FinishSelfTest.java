package com.orrecipebookfix.finish;

import java.util.Set;

public final class FinishSelfTest {
	private static int count;

	private static void check(boolean condition) {
		if (!condition) throw new AssertionError("finish check " + count);
		count++;
	}

	public static void main(String[] args) {
		for (int id = 1; id <= 16; id++) {
			check(FinishMarker.usesView(id) == Set.of(8, 11, 12, 14, 15, 16).contains(id));
			for (int bit = 0; bit < 2; bit++) {
				int color = 0xffff00ff | (((id - 1) * 2 + bit) << 8);
				check(FinishMarker.decode(3, color).equals(new FinishMarker(3, id, bit == 1)));
			}
		}
		check(FinishMarker.decode(0, 0xffff14ff).equals(new FinishMarker(0, 11, false)));
		check(FinishMarker.decode(1, 0xffff15ff).equals(new FinishMarker(1, 11, true)));
		for (int color : new int[]{0xffffffff, 0x00ffffff, 0xfffe00ff, 0xffff00fe, 0, 0xff00ff00}) {
			check(FinishMarker.decode(0, color) == null);
		}
		System.out.println("all " + count + " finish checks passed");
	}
}

package com.orrecipebookfix.finish;

/** Origin Realms encodes the finish index and the full-bright bit in the green channel. */
public record FinishMarker(int tintIndex, int finishId, boolean emissive) {
	static FinishMarker decode(int index, int color) {
		int green = (color >>> 8) & 0xff;
		if ((color & 0xff00ff) != 0xff00ff || green >= 254) return null;
		return new FinishMarker(index, green / 2 + 1, (green & 1) != 0);
	}

	static boolean usesView(int finishId) {
		// Chrome, crate, pearl, snow, soap and bubble use normals or view-space geometry.
		return switch (finishId) {
			case 8, 11, 12, 14, 15, 16 -> true;
			default -> false;
		};
	}
}

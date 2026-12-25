package com.orrecipebookfix;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Preserve the original Fabric ID so upgrades replace the recipe-only version. */
public final class OrRecipeBookFix {
	public static final String MOD_ID = "or_recipebook_fix";
	public static final Logger LOGGER = LoggerFactory.getLogger("OR-Fixes");

	private OrRecipeBookFix() {
	}
}

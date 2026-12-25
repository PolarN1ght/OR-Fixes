package com.orrecipebookfix;

import java.util.Map;

/**
 * Implemented on {@code StackedItemContents} by {@code StackedItemContentsMixin}: the same stacks
 * vanilla accounts, but keyed by the full recipe-book identity (base item, Polymer id or
 * custom_model_data) instead of only the base item.
 */
public interface RecipeIdentityContents {
	Map<String, Integer> orfix$identityCounts();
}

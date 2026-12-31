package com.legendsrpg.jei.data;

import java.util.List;

/** A cost or use with no item output, such as planting space or a permanent perk. */
public record GuideData(String id, String title, String subtitle, List<String> lines,
                        List<IngredientDefinition> inputs, List<String> related) {
	public GuideData {
		lines = List.copyOf(lines);
		inputs = List.copyOf(inputs);
		related = related == null ? List.of() : List.copyOf(related);
	}
}

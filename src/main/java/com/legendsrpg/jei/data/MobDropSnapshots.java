package com.legendsrpg.jei.data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public final class MobDropSnapshots {
	private MobDropSnapshots() {}

	public static RecipeSnapshot create(DropRecipeData recipe) {
		int estimatedKills = estimatedKillsPerItem(recipe.chance(), recipe.amount());
		List<String> notes = new ArrayList<>();
		notes.add("Dropped by " + recipe.mobName());
		notes.add(formatChance(recipe.chance()) + "% chance");
		if (recipe.maxAmount() == recipe.amount()) {
			notes.add("Estimated kills per item, rounded up • " + estimatedKills);
		} else {
			notes.add("Estimate uses the minimum quantity per drop.");
		}
		notes.addAll(recipe.notes());
		if (recipe.maxAmount() > 1) notes.add("A successful drop gives " + recipe.amountText() + " items");
		if (recipe.location() != null && !recipe.location().isBlank()) notes.add(recipe.location());
		return new RecipeSnapshot(
			"mob_drop/" + recipe.id(),
			recipe.mobName() + " Drop",
			List.of(new IngredientDefinition(recipe.icon().id(), estimatedKills, recipe.mobName())),
			new IngredientDefinition(recipe.output().id(), 1, recipe.output().label()),
			notes
		);
	}

	private static int estimatedKillsPerItem(double chancePercent, int dropAmount) {
		if (!Double.isFinite(chancePercent) || chancePercent <= 0D || dropAmount <= 0) {
			return Integer.MAX_VALUE;
		}
		BigDecimal expectedItemsPerKill = BigDecimal.valueOf(chancePercent)
			.multiply(BigDecimal.valueOf(dropAmount))
			.movePointLeft(2);
		BigDecimal kills = BigDecimal.ONE.divide(expectedItemsPerKill, 0, java.math.RoundingMode.CEILING);
		return Math.max(1, kills.min(BigDecimal.valueOf(Integer.MAX_VALUE)).intValue());
	}

	private static String formatChance(double chance) {
		return chance == Math.rint(chance) ? Long.toString(Math.round(chance)) : Double.toString(chance);
	}

}

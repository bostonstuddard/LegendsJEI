package com.legendsrpg.jei.client;

import com.legendsrpg.jei.data.AddonData;
import com.legendsrpg.jei.data.IngredientDefinition;
import com.legendsrpg.jei.data.ItemDefinition;

import java.lang.reflect.Method;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class LegendsItemSort {
	private static final SortKey NOT_CUSTOM = new SortKey(
		999, "~", 999, 999, 999, 999, 999, 999, "~", 999, "~"
	);
	private static final Map<Object, SortKey> ELEMENT_KEYS = new ConcurrentHashMap<>();
	private static final Map<String, SortKey> ITEM_KEYS = new ConcurrentHashMap<>();
	private static final Map<Class<?>, Method> TYPED_INGREDIENT_METHODS = new ConcurrentHashMap<>();
	private static final Map<Class<?>, Method> INGREDIENT_METHODS = new ConcurrentHashMap<>();
	private static final Method CUSTOM_ITEM_ID_METHOD = findCustomItemIdMethod();
	private static final Pattern LEVEL_PATTERN = Pattern.compile("(?i)(?:level|lvl)\\s*[:\\-]?\\s*(\\d+)");
	private static final Object MATERIAL_IDS_LOCK = new Object();
	private static volatile Set<String> materialIds;

	private static final Map<String, Integer> FAMILY_ORDER = Map.ofEntries(
		Map.entry("sword", 0), Map.entry("bow", 1), Map.entry("fishing rod", 2), Map.entry("lasso", 3),
		Map.entry("weapon", 4),
		Map.entry("pickaxe", 10), Map.entry("axe", 11), Map.entry("shovel", 12), Map.entry("hoe", 13),
		Map.entry("tool", 14),
		Map.entry("armor", 20),
		Map.entry("sack", 30), Map.entry("material", 31),
		Map.entry("artifact", 40), Map.entry("consumable", 50), Map.entry("bait", 51),
		Map.entry("dye", 52), Map.entry("infusion", 53), Map.entry("scroll", 54), Map.entry("book", 55),
		Map.entry("item", 90), Map.entry("", 98)
	);
	private static final Map<String, Integer> RARITY_ORDER = Map.ofEntries(
		Map.entry("common", 0), Map.entry("uncommon", 1), Map.entry("rare", 2), Map.entry("enchanted", 3),
		Map.entry("epic", 4), Map.entry("legendary", 5), Map.entry("mythical", 6), Map.entry("ancient", 7),
		Map.entry("insane", 8), Map.entry("mystic", 9), Map.entry("godly", 10), Map.entry("special", 11),
		Map.entry("expert", 12), Map.entry("unique", 13), Map.entry("very unique", 14),
		Map.entry("legend", 15), Map.entry("enchanting", 16)
	);
	private static final Map<String, Integer> MINING_RESOURCE_ORDER = Map.ofEntries(
		Map.entry("coal", 0), Map.entry("iron", 1), Map.entry("copper", 2), Map.entry("steel", 3),
		Map.entry("gold", 4), Map.entry("cobalt", 5), Map.entry("tungsten", 6), Map.entry("redstone", 7),
		Map.entry("lapis", 8), Map.entry("gemstone", 9), Map.entry("nickel", 10), Map.entry("mithril", 11),
		Map.entry("diamond", 12), Map.entry("infernal", 13), Map.entry("carbon", 14),
		Map.entry("fiery", 15), Map.entry("molten", 16)
	);
	private static final Map<String, Integer> WOOD_RESOURCE_ORDER = Map.ofEntries(
		Map.entry("spruce", 0), Map.entry("dark_oak", 1), Map.entry("magical", 2),
		Map.entry("magic", 2), Map.entry("pale_oak", 3)
	);
	private static final Map<String, Integer> FISH_RESOURCE_ORDER = Map.ofEntries(
		Map.entry("cod", 0), Map.entry("chub", 1), Map.entry("carp", 2), Map.entry("herring", 3),
		Map.entry("sunfish", 4), Map.entry("shrimp", 5), Map.entry("vampire_squid", 6),
		Map.entry("anglerfish", 7), Map.entry("abyssalfish", 8), Map.entry("blobfish", 9),
		Map.entry("jellyfish", 10), Map.entry("pale_dream_fish", 11), Map.entry("pale_ray_fish", 12),
		Map.entry("gill_splashed_tider", 13), Map.entry("murky_swimmer", 14)
	);
	private static final Set<String> HUNT_STORY_ITEMS = Set.of(
		"cheat_sheet", "???_plans", "???_brain", "error_cube", "developers_scroll",
		"long_lost_fragment", "mythrons_deciphered_clue", "table_of_supreme_knowledge",
		"supreme_eye", "red_herring", "surpremely_mystical_ore", "supreme_star",
		"used_and_worn_down_bow", "old_silk", "the_supreme_final_item", "the_hunt_ii_shard"
	);

	private LegendsItemSort() {}

	public static int compareElements(Object left, Object right, Comparator<Object> fallback) {
		SortKey leftKey = keyFromElement(left);
		SortKey rightKey = keyFromElement(right);
		if (leftKey == NOT_CUSTOM && rightKey == NOT_CUSTOM) return fallback.compare(left, right);
		if (leftKey == NOT_CUSTOM) return 1;
		if (rightKey == NOT_CUSTOM) return -1;
		int compared = leftKey.compareTo(rightKey);
		return compared != 0 ? compared : fallback.compare(left, right);
	}

	private static SortKey keyFromElement(Object element) {
		if (element == null) return NOT_CUSTOM;
		return ELEMENT_KEYS.computeIfAbsent(element, LegendsItemSort::createElementKey);
	}

	private static SortKey createElementKey(Object element) {
		try {
			Method typedMethod = TYPED_INGREDIENT_METHODS.computeIfAbsent(element.getClass(), type -> findMethod(type, "getTypedIngredient"));
			Object typed = typedMethod.invoke(element);
			if (typed == null) return NOT_CUSTOM;
			Method ingredientMethod = INGREDIENT_METHODS.computeIfAbsent(typed.getClass(), type -> findMethod(type, "getIngredient"));
			Object ingredient = ingredientMethod.invoke(typed);
			String id = customItemId(ingredient);
			if (id == null || id.isBlank()) return NOT_CUSTOM;
			return ITEM_KEYS.computeIfAbsent(id, LegendsItemSort::createKey);
		} catch (ReflectiveOperationException | RuntimeException ignored) {
			return NOT_CUSTOM;
		}
	}

	private static Method findCustomItemIdMethod() {
		try {
			Class<?> factory = Class.forName("com.legendsrpg.jei.data.ItemStackFactory");
			for (Method method : factory.getMethods()) {
				if (!method.getName().equals("customItemId") || method.getParameterCount() != 1) continue;
				method.setAccessible(true);
				return method;
			}
		} catch (ReflectiveOperationException | RuntimeException ignored) {
		}
		return null;
	}

	private static String customItemId(Object ingredient) throws ReflectiveOperationException {
		if (ingredient == null || CUSTOM_ITEM_ID_METHOD == null) return null;
		Class<?> expected = CUSTOM_ITEM_ID_METHOD.getParameterTypes()[0];
		if (!expected.isInstance(ingredient)) return null;
		Object value = CUSTOM_ITEM_ID_METHOD.invoke(null, ingredient);
		return value == null ? null : value.toString();
	}

	private static Method findMethod(Class<?> type, String name) {
		try {
			Method method = type.getMethod(name);
			method.setAccessible(true);
			return method;
		} catch (ReflectiveOperationException exception) {
			throw new IllegalStateException(exception);
		}
	}

	private static SortKey createKey(String id) {
		ItemDefinition definition = AddonData.get().item(id);
		if (definition == null) return NOT_CUSTOM;
		String name = normalize(definition.name());
		String family = family(definition, name);
		int familyRank = FAMILY_ORDER.getOrDefault(family, 60);
		int rarityRank = RARITY_ORDER.getOrDefault(normalize(definition.rarity()), 50);
		int level = levelRequirement(definition);
		ArmorName armor = armorName(name);
		int pieceRank = armor.pieceRank();
		String setName = armor.setName();
		String subType = normalize(definition.itemType());
		MaterialSort material = family.equals("material") ? materialSort(definition, name) : MaterialSort.NONE;
		return new SortKey(
			familyRank, family,
			material.groupRank(), material.resourceRank(), material.formRank(),
			rarityRank, level, subtypeRank(subType), setName, pieceRank, name
		);
	}

	private static String family(ItemDefinition definition, String name) {
		String base = normalize(definition.item());
		String type = normalize(definition.itemType());
		ArmorName armor = armorName(name);
		if (armor.pieceRank() < 4) return "armor";
		if (base.contains("fishing_rod") || name.contains("fishing rod") || name.endsWith(" rod")) return "fishing rod";
		if (base.contains("crossbow") || base.contains("bow") || name.endsWith(" bow")) return "bow";
		if (base.contains("sword") || name.endsWith(" sword") || name.endsWith(" blade")) return "sword";
		if (base.contains("pickaxe") || name.endsWith(" pickaxe")) return "pickaxe";
		if (base.contains("shovel") || name.endsWith(" shovel")) return "shovel";
		if ((base.endsWith("_axe") || name.endsWith(" axe")) && !name.endsWith(" pickaxe")) return "axe";
		if (base.contains("hoe") || name.endsWith(" hoe")) return "hoe";
		if (name.contains("lasso")) return "lasso";
		if (type.equals("armor")) return "armor";
		if (type.equals("weapon")) return "weapon";
		if (type.equals("tool")) return "tool";
		if (name.endsWith(" sack") || definition.id().endsWith("_sack")) return "sack";
		if (type.equals("artifact")) return "artifact";
		if (type.equals("consumable")) return "consumable";
		if (type.equals("bait")) return "bait";
		if (type.equals("dye")) return "dye";
		if (type.equals("infusion")) return "infusion";
		if (type.equals("scroll")) return "scroll";
		if (type.equals("book")) return "book";
		if (isMaterial(definition, name, base, type)) return "material";
		return type.isBlank() ? "item" : type;
	}

	private static boolean isMaterial(ItemDefinition definition, String name, String base, String type) {
		String id = normalize(definition.id());
		if (HUNT_STORY_ITEMS.contains(id)) return false;
		if (type.contains("material") || type.equals("living wood") || type.equals("cube")) return true;
		if (!definition.soulbound() && materialIds().contains(id)) return true;
		if (isWood(id, name) || isFish(id, name, base)) return true;
		if (id.endsWith("_ore") || name.endsWith(" ore") || id.endsWith("_ingot") || name.endsWith(" ingot")) return true;
		if (id.startsWith("raw_") || id.endsWith("_block") || id.startsWith("block_of_")) return true;
		return containsAny(id,
			"_fragment", "_shard", "_plating", "_string", "_wool", "_leather", "_vines",
			"_bone", "_heart", "_core", "_handle", "_shaft", "_gem", "_crystal",
			"coal", "pure_redstone", "steel", "stone", "deepslate", "mithril", "lapis"
		);
	}

	private static Set<String> materialIds() {
		Set<String> current = materialIds;
		if (current != null) return current;
		synchronized (MATERIAL_IDS_LOCK) {
			current = materialIds;
			if (current != null) return current;
			LinkedHashSet<String> ids = new LinkedHashSet<>();
			AddonData data = AddonData.get();
			data.craftingRecipes().forEach(recipe -> addIngredients(ids, recipe.inputs()));
			data.shopRecipes().forEach(recipe -> addIngredients(ids, recipe.inputs()));
			data.forgeRecipes().forEach(recipe -> addIngredients(ids, recipe.inputs()));
			data.rawMaterialsRecipes().forEach(recipe -> {
				addIngredients(ids, recipe.directInputs());
				addIngredients(ids, recipe.rawInputs());
			});
			data.researchRecipes().forEach(recipe -> {
				addIngredients(ids, recipe.costs());
				addIngredients(ids, recipe.rawCosts());
			});
			data.oreForgeRecipes().forEach(recipe -> {
				ids.add(normalize(recipe.oreId()));
				ids.add(normalize(recipe.ingotId()));
			});
			materialIds = current = Set.copyOf(ids);
			return current;
		}
	}

	private static void addIngredients(Set<String> ids, Iterable<IngredientDefinition> ingredients) {
		for (IngredientDefinition ingredient : ingredients) {
			if (ingredient != null && ingredient.id() != null && !ingredient.id().startsWith("minecraft:")) {
				ids.add(normalize(ingredient.id()));
			}
		}
	}

	private static MaterialSort materialSort(ItemDefinition definition, String name) {
		String id = normalize(definition.id());
		String base = normalize(definition.item());

		if (isWood(id, name)) {
			return new MaterialSort(0, orderedRank(id, WOOD_RESOURCE_ORDER), woodFormRank(id, name));
		}
		if (isFish(id, name, base)) {
			return new MaterialSort(1, orderedRank(id, FISH_RESOURCE_ORDER), fishFormRank(id, name));
		}
		if (isRawOreBlock(id, name)) {
			return new MaterialSort(4, miningResourceRank(id), 0);
		}
		if (isOre(id, name)) {
			return new MaterialSort(2, miningResourceRank(id), oreFormRank(id, name));
		}
		if (isIngot(id, name)) {
			return new MaterialSort(3, miningResourceRank(id), 0);
		}
		if (isRefinedBlock(id, name)) {
			return new MaterialSort(5, miningResourceRank(id), blockFormRank(id, name));
		}
		if (containsAny(id, "stone", "deepslate", "tuff", "basalt")) {
			return new MaterialSort(6, 999, stoneFormRank(id));
		}
		if (containsAny(id,
			"soul", "tooth", "bone", "flesh", "eye", "heart", "vines", "string",
			"fragment", "shard", "plating", "handle", "shaft", "core", "gem"
		)) {
			return new MaterialSort(7, 999, 0);
		}
		if (containsAny(id, "wool", "leather", "twig", "twine", "sheet", "cloth", "fiber")) {
			return new MaterialSort(8, 999, 0);
		}
		return new MaterialSort(20, 999, 0);
	}

	private static boolean isWood(String id, String name) {
		boolean woodFamily = containsAny(id, "spruce", "dark_oak", "magical", "magic_", "pale_oak")
			|| containsAny(name, "spruce", "dark oak", "magical", "magic ", "pale oak");
		boolean woodForm = containsAny(id, "_log", "_wood", "_planks", "_bark", "_singularity", "compressor")
			|| containsAny(name, " log", " wood", " planks", " bark", " singularity", "compressor");
		return woodFamily && woodForm;
	}

	private static boolean isFish(String id, String name, String base) {
		if (base.contains("fishing_rod") || id.endsWith("_bait")) return false;
		return containsAny(id,
			"raw_cod", "raw_chub", "raw_carp", "raw_herring", "sunfish", "shrimp", "vampire_squid",
			"anglerfish", "abyssalfish", "blobfish", "jellyfish", "pale_dream_fish", "pale_ray_fish",
			"gill_splashed_tider", "murky_swimmer", "bucket_of_"
		) || name.contains("fish") || name.contains("shrimp") || name.contains("squid")
			|| base.endsWith("_cod") || base.endsWith("_salmon") || base.endsWith("_tropical_fish");
	}

	private static boolean isRawOreBlock(String id, String name) {
		return (id.startsWith("raw_") && id.endsWith("_block")) || name.startsWith("raw ") && name.endsWith(" block");
	}

	private static boolean isOre(String id, String name) {
		return id.endsWith("_ore") || name.endsWith(" ore") || id.equals("coal")
			|| id.equals("raw_redstone") || id.equals("raw_diamond") || id.equals("fiery_shard") || id.equals("molten_shard");
	}

	private static boolean isIngot(String id, String name) {
		return id.endsWith("_ingot") || name.endsWith(" ingot") || id.equals("steel")
			|| id.equals("pure_redstone") || id.equals("pure_carbon_mixture");
	}

	private static boolean isRefinedBlock(String id, String name) {
		return id.endsWith("_block") || id.startsWith("block_of_") || name.endsWith(" block");
	}

	private static int orderedRank(String id, Map<String, Integer> order) {
		int best = 999;
		for (Map.Entry<String, Integer> entry : order.entrySet()) {
			if (id.contains(entry.getKey())) best = Math.min(best, entry.getValue());
		}
		return best;
	}

	private static int miningResourceRank(String id) {
		return orderedRank(id, MINING_RESOURCE_ORDER);
	}

	private static int woodFormRank(String id, String name) {
		if (id.contains("_log") || name.endsWith(" log")) return 0;
		if (id.contains("_planks") || name.endsWith(" planks")) return 1;
		if ((id.endsWith("_wood") || name.endsWith(" wood")) && !id.contains("enchanted")) return 2;
		if (id.contains("_bark") || name.endsWith(" bark")) return 3;
		if (id.contains("enchanted")) return 4;
		if (id.contains("singularity")) return 5;
		if (id.contains("compressor")) return 6;
		return 20;
	}

	private static int fishFormRank(String id, String name) {
		if (id.startsWith("raw_") || name.startsWith("raw ")) return 0;
		if (id.startsWith("bucket_of_")) return 2;
		return 1;
	}

	private static int oreFormRank(String id, String name) {
		if (id.startsWith("raw_") || name.startsWith("raw ")) return 0;
		if (id.contains("enchanted")) return 2;
		return 1;
	}

	private static int blockFormRank(String id, String name) {
		if (id.startsWith("block_of_") || name.startsWith("block of ")) return 0;
		if (id.contains("enchanted")) return 2;
		return 1;
	}

	private static int stoneFormRank(String id) {
		if (id.equals("stone")) return 0;
		if (id.contains("hardened_stone")) return 1;
		if (id.contains("compact_deepslate")) return 2;
		if (id.contains("enchanted")) return 3;
		return 10;
	}

	private static boolean containsAny(String value, String... needles) {
		for (String needle : needles) {
			if (value.contains(needle)) return true;
		}
		return false;
	}

	private static int levelRequirement(ItemDefinition definition) {
		int best = Integer.MAX_VALUE;
		best = findLevel(definition.requirement(), best);
		for (String line : definition.info()) best = findLevel(line, best);
		return best == Integer.MAX_VALUE ? 0 : best;
	}

	private static int findLevel(String value, int current) {
		if (value == null || value.isBlank()) return current;
		Matcher matcher = LEVEL_PATTERN.matcher(value);
		while (matcher.find()) {
			try { current = Math.min(current, Integer.parseInt(matcher.group(1))); }
			catch (NumberFormatException ignored) {}
		}
		return current;
	}

	private static int subtypeRank(String type) {
		return switch (type) {
			case "armor" -> 0;
			case "weapon" -> 1;
			case "tool" -> 2;
			case "artifact" -> 3;
			case "consumable" -> 4;
			default -> 20;
		};
	}

	private static ArmorName armorName(String name) {
		String[][] pieces = {
			{"helmet", "helm", "hood", "crown", "mask", "cap", "bandana", "hat"},
			{"chestplate", "tunic", "robe", "coat", "overcoat", "breastmail", "top"},
			{"leggings", "pants", "greaves", "legs"},
			{"boots", "shoes", "sabaton", "sabatons"}
		};
		for (int rank = 0; rank < pieces.length; rank++) {
			for (String piece : pieces[rank]) {
				String suffix = " " + piece;
				if (name.endsWith(suffix)) return new ArmorName(name.substring(0, name.length() - suffix.length()), rank);
			}
		}
		return new ArmorName(name, 4);
	}

	private static String normalize(String value) {
		return value == null ? "" : value.toLowerCase(Locale.ROOT).trim();
	}

	private record ArmorName(String setName, int pieceRank) {}
	private record MaterialSort(int groupRank, int resourceRank, int formRank) {
		private static final MaterialSort NONE = new MaterialSort(999, 999, 999);
	}

	private record SortKey(
		int familyRank,
		String family,
		int materialGroup,
		int materialResource,
		int materialForm,
		int rarity,
		int level,
		int subtype,
		String setName,
		int pieceRank,
		String name
	) implements Comparable<SortKey> {
		@Override
		public int compareTo(SortKey other) {
			int result = Integer.compare(familyRank, other.familyRank);
			if (result != 0) return result;
			result = family.compareTo(other.family);
			if (result != 0) return result;
			result = Integer.compare(materialGroup, other.materialGroup);
			if (result != 0) return result;
			// Keep each material family together, then honor the real rarity order inside that family.
			// This prevents high-rarity resources such as Lapis from appearing among Enchanted/Epic items.
			result = Integer.compare(rarity, other.rarity);
			if (result != 0) return result;
			result = Integer.compare(materialResource, other.materialResource);
			if (result != 0) return result;
			result = Integer.compare(materialForm, other.materialForm);
			if (result != 0) return result;
			result = Integer.compare(level, other.level);
			if (result != 0) return result;
			result = Integer.compare(subtype, other.subtype);
			if (result != 0) return result;
			result = setName.compareTo(other.setName);
			if (result != 0) return result;
			result = Integer.compare(pieceRank, other.pieceRank);
			if (result != 0) return result;
			return name.compareTo(other.name);
		}
	}
}

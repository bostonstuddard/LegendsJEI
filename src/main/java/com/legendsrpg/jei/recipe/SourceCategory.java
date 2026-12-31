package com.legendsrpg.jei.recipe;

import com.legendsrpg.jei.data.IngredientDefinition;
import com.legendsrpg.jei.data.ItemStackFactory;
import com.legendsrpg.jei.data.RecipeSnapshot;
import com.legendsrpg.jei.data.RecipeSnapshotCatalog;
import com.legendsrpg.jei.data.SourceRecipeData;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

public final class SourceCategory implements IRecipeCategory<SourceRecipeData> {
	private static final int HEIGHT = 102;
	private final IDrawable icon;

	public SourceCategory(IGuiHelper guiHelper) {
		this.icon = guiHelper.createDrawableItemLike(Items.COMPASS);
	}

	@Override
	public IRecipeType<SourceRecipeData> getRecipeType() {
		return LegendsRecipeTypes.SOURCE;
	}

	@Override
	public Component getTitle() {
		return Component.literal("LegendsRPG Sources");
	}

	@Override
	public int getWidth() {
		return CategoryUi.WIDTH;
	}

	@Override
	public int getHeight() {
		return HEIGHT;
	}

	@Override
	public IDrawable getIcon() {
		return icon;
	}

	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, SourceRecipeData recipe, IFocusGroup focuses) {
		if (recipe.inputs().isEmpty() && recipe.requirements().isEmpty()) {
			addGuideIcon(builder, recipe);
		} else {
			int index = 0;
			for (IngredientDefinition input : recipe.inputs()) addIngredient(builder, input, index++, false);
			for (IngredientDefinition required : recipe.requirements()) addIngredient(builder, required, index++, true);
		}
		CompactItemStackRenderer.apply(builder.addOutputSlot(137, 50).setStandardSlotBackground())
			.add(ItemStackFactory.create(recipe.output().id(), recipe.output().count()))
			.addRichTooltipCallback((view, tooltip) -> {
				CategoryUi.blank(tooltip);
				CategoryUi.line(tooltip, recipe.type() + " • " + recipe.source(), headingColor(recipe.type()));
				CategoryUi.line(tooltip, recipe.detail(), ChatFormatting.GRAY);
				if (recipe.chanceText() != null && !recipe.chanceText().isBlank())
					CategoryUi.line(tooltip, recipe.chanceText(), ChatFormatting.GOLD);
			});
	}

	private static void addIngredient(IRecipeLayoutBuilder builder, IngredientDefinition input, int index, boolean retained) {
		var slot = CompactItemStackRenderer.apply(builder.addInputSlot(12 + index % 3 * 22, 38 + index / 3 * 21)
			.setStandardSlotBackground()).add(ItemStackFactory.createIngredient(input));
		if (retained) slot.addRichTooltipCallback((view, tooltip) ->
			CategoryUi.line(tooltip, "Required and retained", ChatFormatting.AQUA));
	}

	private static void addGuideIcon(IRecipeLayoutBuilder builder, SourceRecipeData recipe) {
		CompactItemStackRenderer.apply(builder.addInputSlot(28, 50).setStandardSlotBackground())
			.add(ItemStackFactory.guideIcon(recipe.icon(), recipe.source()))
			.addRichTooltipCallback((view, tooltip) -> {
				CategoryUi.blank(tooltip);
				CategoryUi.line(tooltip, recipe.detail(), ChatFormatting.GRAY);
				if (recipe.chanceText() != null && !recipe.chanceText().isBlank()) {
					CategoryUi.line(tooltip, recipe.chanceText(), ChatFormatting.GOLD);
				}
			});

	}

	@Override
	public void createRecipeExtras(IRecipeExtrasBuilder builder, SourceRecipeData recipe, IFocusGroup focuses) {
		CategoryUi.addHeader(builder, recipe.source(), recipe.type(), accent(recipe.type()));
		CategoryUi.addActionListeners(builder, () -> snapshot(recipe));
	}

	@Override
	public void draw(SourceRecipeData recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor graphics, double mouseX, double mouseY) {
		int accent = accent(recipe.type());
		CategoryUi.drawPanel(graphics, HEIGHT, accent, theme(recipe.type()));
		CategoryUi.drawArrow(graphics, 78, 51, 0xff8fa9bb);

		var font = Minecraft.getInstance().font;
		if (recipe.inputs().isEmpty() && recipe.requirements().isEmpty()) {
			graphics.centeredText(font, "Source", 37, 38, 0xff91a8b8);
		}
		for (int i = recipe.inputs().size(); i < recipe.inputs().size() + recipe.requirements().size(); i++) {
			int x = 12 + i % 3 * 22, y = 38 + i / 3 * 21;
			graphics.fill(x - 1, y + 17, x + 17, y + 18, 0xff54dfef);
		}
		graphics.centeredText(font, "Result", 146, 38, 0xff91a8b8);
		graphics.text(font, CategoryUi.fit(recipe.detail(), 154), 10, 79, 0xffa9bac6, false);
		CategoryUi.drawActionButtons(graphics, snapshot(recipe), mouseX, mouseY, accent);
	}

	@Override
	public void getTooltip(ITooltipBuilder tooltip, SourceRecipeData recipe, IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
		if (CategoryUi.addHeaderTooltip(tooltip, recipe.source(), recipe.type(), mouseX, mouseY)) return;
		RecipeSnapshot snapshot = snapshot(recipe);
		if (CategoryUi.addActionTooltip(tooltip, snapshot, mouseX, mouseY)) return;
		if (CategoryUi.addTruncatedTextTooltip(tooltip, recipe.detail(), 10, 76, 154, 13, mouseX, mouseY)) return;
		if (!CategoryUi.isInfoHovered(mouseX, mouseY)) return;

		CategoryUi.heading(tooltip, recipe.type(), headingColor(recipe.type()));
		CategoryUi.line(tooltip, "Source: " + recipe.source(), ChatFormatting.AQUA);
		CategoryUi.line(tooltip, recipe.detail(), ChatFormatting.GRAY);
		if (recipe.chanceText() != null && !recipe.chanceText().isBlank()) {
			CategoryUi.line(tooltip, "Chance: " + recipe.chanceText(), ChatFormatting.GOLD);
		}
		CategoryUi.line(tooltip, "Amount: " + recipe.amount(), ChatFormatting.YELLOW);
		for (String note : recipe.notes()) {
			CategoryUi.line(tooltip, "• " + note, ChatFormatting.DARK_GRAY);
		}
	}

	private static RecipeSnapshot snapshot(SourceRecipeData recipe) {
		return RecipeSnapshotCatalog.get().byKey("source/" + CategoryUi.sanitize(recipe.id()));
	}

	@Override
	public boolean needsRecipeBorder() {
		return false;
	}

	@Override
	public Identifier getIdentifier(SourceRecipeData recipe) {
		return Identifier.fromNamespaceAndPath("legendsrpg_jei", "source/" + CategoryUi.sanitize(recipe.id()));
	}

	private static int accent(String type) {
		return switch (type) {
			case "Mining" -> 0xff75c5ff;
			case "Fishing" -> 0xff4cc9f0;
			case "Foraging" -> 0xff66d98c;
			case "Gathering" -> 0xff8ee08e;
			case "Apiary" -> 0xffffc84a;
			case "Smithing" -> 0xffff9f43;
			case "Quest Reward" -> 0xffffd166;
			case "The Hunt I" -> 0xffd778ff;
			case "The Hunt II" -> 0xff8c5cff;
			case "Boss Drop" -> 0xffff5d73;
			case "Container Reward" -> 0xffb388ff;
			case "Dungeon Reward" -> 0xffc77dff;
			case "Gift Reward" -> 0xffff9ed2;
			case "Event Reward" -> 0xffff7ab6;
			case "Package Reward" -> 0xff75e6da;
			case "Daily Reward" -> 0xff63d8ff;
			case "Secret Discovery" -> 0xffa88cff;
			case "Coming Soon" -> 0xff7f8c9a;
			case "Disabled Recipe" -> 0xffe75b5b;
			default -> 0xff7bc7ff;
		};
	}

	private static String theme(String type) {
		return switch (type) {
			case "Mining" -> "mining";
			case "Fishing" -> "fishing";
			case "Foraging", "Gathering", "Gardening", "Apiary" -> "foraging";
			case "Boss Drop", "Dungeon Reward" -> "boss";
			case "Smithing" -> "forge";
			default -> "guide";
		};
	}

	private static ChatFormatting headingColor(String type) {
		return switch (type) {
			case "Foraging", "Gathering" -> ChatFormatting.GREEN;
			case "Apiary", "Quest Reward", "Daily Reward" -> ChatFormatting.GOLD;
			case "The Hunt I", "The Hunt II" -> ChatFormatting.DARK_PURPLE;
			case "Boss Drop", "Disabled Recipe" -> ChatFormatting.RED;
			case "Container Reward", "Dungeon Reward", "Secret Discovery" -> ChatFormatting.LIGHT_PURPLE;
			case "Event Reward", "Gift Reward" -> ChatFormatting.LIGHT_PURPLE;
			case "Smithing" -> ChatFormatting.YELLOW;
			case "Coming Soon" -> ChatFormatting.DARK_GRAY;
			default -> ChatFormatting.AQUA;
		};
	}
}

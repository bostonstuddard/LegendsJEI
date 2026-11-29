package com.legendsrpg.jei.recipe;

import com.legendsrpg.jei.client.ThemePalette;
import com.legendsrpg.jei.data.AddonData;
import com.legendsrpg.jei.data.IngredientDefinition;
import com.legendsrpg.jei.data.ItemDefinition;
import com.legendsrpg.jei.data.ItemInfoRecipeData;
import com.legendsrpg.jei.data.ItemStackFactory;
import com.legendsrpg.jei.data.RecipeSnapshot;
import com.legendsrpg.jei.data.RecipeSnapshotCatalog;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

public final class ExpertItemCategory implements IRecipeCategory<ItemInfoRecipeData> {
	private static final int HEIGHT = 104;
	private static final int ACCENT = 0xff6f39c5;
	private final IDrawable icon;

	public ExpertItemCategory(IGuiHelper guiHelper) {
		ItemStack iconStack = AddonData.get().item("corrupt_rift_expert_bag") == null
			? new ItemStack(Items.NETHER_STAR)
			: ItemStackFactory.create("corrupt_rift_expert_bag", 1);
		this.icon = guiHelper.createDrawableItemStack(iconStack);
	}

	@Override public IRecipeType<ItemInfoRecipeData> getRecipeType() { return LegendsRecipeTypes.EXPERT_ITEMS; }
	@Override public Component getTitle() { return Component.literal("Expert Mode Items"); }
	@Override public int getWidth() { return CategoryUi.WIDTH; }
	@Override public int getHeight() { return HEIGHT; }
	@Override public IDrawable getIcon() { return icon; }

	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, ItemInfoRecipeData recipe, IFocusGroup focuses) {
		ItemDefinition definition = AddonData.get().item(recipe.id());
		boolean hasRequirement = definition != null && definition.researchRequirement() > 0;
		if (hasRequirement) {
			CompactItemStackRenderer.apply(builder.addInputSlot(48, 52).setStandardSlotBackground())
				.add(ItemStackFactory.researchTier(definition.researchRequirement()))
				.addRichTooltipCallback((view, tooltip) -> {
					CategoryUi.blank(tooltip);
					CategoryUi.line(tooltip, "Requires Mining Research Tier " + definition.researchRequirement(), ChatFormatting.AQUA);
				});
		}

		int outputX = hasRequirement ? 110 : 79;
		CompactItemStackRenderer.apply(builder.addOutputSlot(outputX, 52).setStandardSlotBackground())
			.add(ItemStackFactory.create(recipe.output().id(), 1))
			.addRichTooltipCallback((view, tooltip) -> {
				CategoryUi.blank(tooltip);
				CategoryUi.line(tooltip, "Expert Mode only", ChatFormatting.DARK_PURPLE);
				CategoryUi.line(tooltip, "Custom Item ID: " + recipe.id(), ChatFormatting.DARK_AQUA);
			});
	}

	@Override
	public void createRecipeExtras(IRecipeExtrasBuilder builder, ItemInfoRecipeData recipe, IFocusGroup focuses) {
		ItemDefinition definition = AddonData.get().item(recipe.id());
		String title = definition == null ? CategoryUi.itemName(recipe.id()) : definition.name();
		CategoryUi.addHeader(builder, title, "Expert Mode Item", ACCENT);
		CategoryUi.addActionListeners(builder, () -> snapshot(recipe));
	}

	@Override
	public void draw(ItemInfoRecipeData recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor graphics, double mouseX, double mouseY) {
		CategoryUi.drawPanel(graphics, HEIGHT, ACCENT, "guide");
		ItemDefinition definition = AddonData.get().item(recipe.id());
		boolean hasRequirement = definition != null && definition.researchRequirement() > 0;
		var font = Minecraft.getInstance().font;
		ThemePalette palette = ThemePalette.current();
		if (hasRequirement) {
			graphics.centeredText(font, "Research", 57, 39, palette.secondary());
			CategoryUi.drawArrow(graphics, 78, 53, palette.muted());
			graphics.centeredText(font, "Expert Item", 119, 39, ACCENT);
		} else {
			graphics.centeredText(font, "Expert Mode Item", CategoryUi.WIDTH / 2, 39, ACCENT);
		}
		String methodText = recipe.methods().size() + " known acquisition method" + (recipe.methods().size() == 1 ? "" : "s");
		graphics.centeredText(font, CategoryUi.fit(methodText, 154), CategoryUi.WIDTH / 2, 82, palette.secondary());
		CategoryUi.drawActionButtons(graphics, snapshot(recipe), mouseX, mouseY, ACCENT);
	}

	@Override
	public void getTooltip(ITooltipBuilder tooltip, ItemInfoRecipeData recipe, IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
		ItemDefinition definition = AddonData.get().item(recipe.id());
		String title = definition == null ? CategoryUi.itemName(recipe.id()) : definition.name();
		if (CategoryUi.addHeaderTooltip(tooltip, title, "Expert Mode Item", mouseX, mouseY)) return;
		String methodText = recipe.methods().size() + " known acquisition method" + (recipe.methods().size() == 1 ? "" : "s");
		if (CategoryUi.addTruncatedTextTooltip(tooltip, methodText, 11, 79, 154, 13, mouseX, mouseY)) return;
		if (CategoryUi.addActionTooltip(tooltip, snapshot(recipe), mouseX, mouseY)) return;
		if (!CategoryUi.isInfoHovered(mouseX, mouseY)) return;

		CategoryUi.heading(tooltip, title, ChatFormatting.DARK_PURPLE);
		CategoryUi.line(tooltip, "Expert Mode only", ChatFormatting.LIGHT_PURPLE);
		CategoryUi.line(tooltip, "Custom Item ID: " + recipe.id(), ChatFormatting.DARK_AQUA);
		if (definition != null) for (String line : definition.info()) CategoryUi.line(tooltip, line, ChatFormatting.GRAY);
		CategoryUi.blank(tooltip);
		CategoryUi.heading(tooltip, "Known Acquisition Methods", ChatFormatting.GOLD);
		for (String method : recipe.methods()) CategoryUi.line(tooltip, "• " + method, ChatFormatting.GRAY);
	}

	private static RecipeSnapshot snapshot(ItemInfoRecipeData recipe) {
		return RecipeSnapshotCatalog.get().byKey("item/" + CategoryUi.sanitize(recipe.id()));
	}

	@Override public boolean needsRecipeBorder() { return false; }
	@Override public Identifier getIdentifier(ItemInfoRecipeData recipe) {
		return Identifier.fromNamespaceAndPath("legendsrpg_jei", "expert_item/" + CategoryUi.sanitize(recipe.id()));
	}
}

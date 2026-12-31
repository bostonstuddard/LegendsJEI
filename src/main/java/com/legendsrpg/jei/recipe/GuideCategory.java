package com.legendsrpg.jei.recipe;

import com.legendsrpg.jei.data.GuideData;
import com.legendsrpg.jei.data.ItemStackFactory;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;

public final class GuideCategory implements IRecipeCategory<GuideData> {
	private static final int HEIGHT = 134;
	private static final int ACCENT = 0xff81dcab;
	private final IDrawable icon;

	public GuideCategory(IGuiHelper gui) {
		icon = gui.createDrawableItemLike(Items.WRITABLE_BOOK);
	}

	@Override public IRecipeType<GuideData> getRecipeType() { return LegendsRecipeTypes.PROGRESSION; }
	@Override public Component getTitle() { return Component.literal("LegendsRPG Progression"); }
	@Override public int getWidth() { return CategoryUi.WIDTH; }
	@Override public int getHeight() { return HEIGHT; }
	@Override public IDrawable getIcon() { return icon; }
	@Override public boolean needsRecipeBorder() { return false; }
	@Override public Identifier getIdentifier(GuideData recipe) {
		return Identifier.fromNamespaceAndPath("legendsrpg_jei", "progression/" + CategoryUi.sanitize(recipe.id()));
	}

	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, GuideData recipe, IFocusGroup focuses) {
		int x = (getWidth() - recipe.inputs().size() * 22) / 2 + 3;
		for (var input : recipe.inputs()) {
			var slot = CompactItemStackRenderer.apply(builder.addInputSlot(x, 40).setStandardSlotBackground())
				.add(ItemStackFactory.createIngredient(input));
			if (input.label() != null) slot.addRichTooltipCallback((view, tooltip) -> {
				tooltip.clear();
				CategoryUi.heading(tooltip, input.label(), ChatFormatting.GOLD);
			});
			x += 22;
		}
		// Related equipment is searchable through Uses without implying it is spent.
		if (!recipe.related().isEmpty()) {
			var links = builder.addInvisibleIngredients(RecipeIngredientRole.INPUT);
			for (String id : recipe.related()) links.add(ItemStackFactory.create(id, 1));
		}
	}

	@Override
	public void createRecipeExtras(IRecipeExtrasBuilder builder, GuideData recipe, IFocusGroup focuses) {
		CategoryUi.addHeader(builder, recipe.title(), recipe.subtitle(), ACCENT);
	}

	@Override
	public void draw(GuideData recipe, IRecipeSlotsView slots, GuiGraphicsExtractor graphics, double mouseX, double mouseY) {
		CategoryUi.drawPanel(graphics, HEIGHT, ACCENT, "guide");
		var font = Minecraft.getInstance().font;
		int y = recipe.inputs().isEmpty() ? 40 : 65;
		for (String line : recipe.lines()) {
			if (y > HEIGHT - 20) break;
			int color = line.startsWith("⚚") ? 0xffcc77ff : y == 65 || y == 40 ? ACCENT : 0xffcedbe5;
			graphics.text(font, CategoryUi.fit(line, 152), 12, y, color, false);
			y += 11;
		}
	}

	@Override
	public void getTooltip(ITooltipBuilder tooltip, GuideData recipe, IRecipeSlotsView slots, double mouseX, double mouseY) {
		if (CategoryUi.addHeaderTooltip(tooltip, recipe.title(), recipe.subtitle(), mouseX, mouseY)) return;
		CategoryUi.addTextBlockTooltip(tooltip, recipe.lines(), 7, recipe.inputs().isEmpty() ? 34 : 60, 162, HEIGHT - 34, mouseX, mouseY);
	}
}

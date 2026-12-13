package net.xuwu.betterendbetternetherjei.betterend;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.xuwu.betterendbetternetherjei.BetterEndBetterNetherJeiPlugin;
import org.betterx.betterend.registry.EndBlocks;
import org.jetbrains.annotations.NotNull;

import java.text.NumberFormat;
import java.util.HashMap;
import java.util.Map;

public class AlloyingFuelCategory implements IRecipeCategory<SmelterFuelEntry> {
    public static final RecipeType<SmelterFuelEntry> RECIPE_TYPE =
            RecipeType.create(BetterEndBetterNetherJeiPlugin.MOD_ID, "alloying_fuel", SmelterFuelEntry.class);

    private static final ResourceLocation FURNACE_TEXTURE =
            new ResourceLocation("minecraft", "textures/gui/container/furnace.png");
    private static final int WIDTH = 140;
    private static final int HEIGHT = 34;
    private static final int TEXT_X = 24;
    private static final int TEXT_COLOR = 0xFF808080;

    private final IGuiHelper guiHelper;
    private final IDrawable icon;
    private final IDrawable slotBackground;
    private final IDrawable emptyFlame;
    private final IDrawableStatic filledFlame;
    private final Map<Integer, IDrawableAnimated> cachedFlames = new HashMap<>();

    public AlloyingFuelCategory(IGuiHelper guiHelper) {
        this.guiHelper = guiHelper;
        this.icon = guiHelper.createDrawableIngredient(
                VanillaTypes.ITEM_STACK, new ItemStack(EndBlocks.END_STONE_SMELTER)
        );
        this.slotBackground = guiHelper.getSlotDrawable();
        this.emptyFlame = guiHelper.createDrawable(FURNACE_TEXTURE, 56, 36, 14, 14);
        this.filledFlame = guiHelper.createDrawable(FURNACE_TEXTURE, 176, 0, 14, 14);
    }

    @Override
    public @NotNull RecipeType<SmelterFuelEntry> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public @NotNull Component getTitle() {
        return Component.translatable("category.betterend_betternether_jei.alloying_fuel");
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public @NotNull IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(
            @NotNull IRecipeLayoutBuilder builder,
            @NotNull SmelterFuelEntry entry,
            @NotNull IFocusGroup focuses
    ) {
        builder.addSlot(RecipeIngredientRole.INPUT, 1, 17)
                .addItemStack(new ItemStack(entry.item()));
    }

    @Override
    public void draw(
            @NotNull SmelterFuelEntry entry,
            @NotNull IRecipeSlotsView recipeSlotsView,
            @NotNull GuiGraphics guiGraphics,
            double mouseX,
            double mouseY
    ) {
        slotBackground.draw(guiGraphics, 0, 16);
        emptyFlame.draw(guiGraphics, 2, 1);
        getFlame(entry.burnTimeTicks()).draw(guiGraphics, 2, 1);

        NumberFormat fmt = NumberFormat.getNumberInstance();
        fmt.setMaximumFractionDigits(1);
        fmt.setGroupingUsed(false);

        Component burnText = Component.translatable(
                "category.betterend_betternether_jei.alloying_fuel.burn_time",
                fmt.format(entry.burnTimeTicks() / 20.0)
        );
        Component smeltText = Component.translatable(
                "category.betterend_betternether_jei.alloying_fuel.smelt_count",
                fmt.format(entry.burnTimeTicks() / 200.0)
        );

        Font font = Minecraft.getInstance().font;
        guiGraphics.drawString(font, burnText, TEXT_X, 6, TEXT_COLOR, false);
        guiGraphics.drawString(font, smeltText, TEXT_X, 19, TEXT_COLOR, false);
    }

    private IDrawableAnimated getFlame(int burnTicks) {
        int ticks = Math.max(1, burnTicks);
        return cachedFlames.computeIfAbsent(ticks, t ->
                guiHelper.createAnimatedDrawable(filledFlame, t, IDrawableAnimated.StartDirection.TOP, true)
        );
    }
}

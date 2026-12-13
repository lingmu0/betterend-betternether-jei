package net.xuwu.betterendbetternetherjei.betterend;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.placement.VerticalAlignment;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.xuwu.betterendbetternetherjei.BetterEndBetterNetherJeiPlugin;
import org.betterx.betterend.registry.EndBlocks;
import org.jetbrains.annotations.NotNull;

import java.text.NumberFormat;
import java.util.List;

public class AlloyingFuelCategory extends AbstractRecipeCategory<SmelterFuelEntry> {
    public static final RecipeType<SmelterFuelEntry> RECIPE_TYPE =
            RecipeType.create(BetterEndBetterNetherJeiPlugin.MOD_ID, "alloying_fuel", SmelterFuelEntry.class);

    private static final int WIDTH = 140;
    private static final int HEIGHT = 34;
    private static final int TEXT_X = 24;
    private static final int TEXT_COLOR = 0xFF808080;

    public AlloyingFuelCategory(IGuiHelper guiHelper) {
        super(
                RECIPE_TYPE,
                Component.translatable("category.betterend_betternether_jei.alloying_fuel"),
                guiHelper.createDrawableItemLike(EndBlocks.END_STONE_SMELTER),
                WIDTH,
                HEIGHT
        );
    }

    @Override
    public void setRecipe(
            @NotNull IRecipeLayoutBuilder builder,
            @NotNull SmelterFuelEntry entry,
            @NotNull IFocusGroup focuses
    ) {
        builder.addInputSlot(1, 17)
                .setStandardSlotBackground()
                .addItemStack(new ItemStack(entry.item()));
    }

    @Override
    public void createRecipeExtras(
            @NotNull IRecipeExtrasBuilder builder,
            @NotNull SmelterFuelEntry entry,
            @NotNull IFocusGroup focuses
    ) {
        builder.addAnimatedRecipeFlame(Math.max(1, entry.burnTimeTicks())).setPosition(1, 0);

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

        builder.addText(List.of(burnText, smeltText), WIDTH - TEXT_X, HEIGHT)
                .setTextAlignment(VerticalAlignment.CENTER)
                .setColor(TEXT_COLOR)
                .setPosition(TEXT_X, 0);
    }
}

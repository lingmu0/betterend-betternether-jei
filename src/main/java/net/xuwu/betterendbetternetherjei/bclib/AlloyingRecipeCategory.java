package net.xuwu.betterendbetternetherjei.bclib;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.placement.VerticalAlignment;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.ItemLike;
import net.xuwu.betterendbetternetherjei.BetterEndBetterNetherJeiPlugin;
import org.betterx.bclib.recipes.AlloyingRecipe;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class AlloyingRecipeCategory extends AbstractRecipeCategory<RecipeHolder<AlloyingRecipe>> {
    public static final RecipeType<RecipeHolder<AlloyingRecipe>> RECIPE_TYPE =
            RecipeType.createRecipeHolderType(
                    ResourceLocation.fromNamespaceAndPath(BetterEndBetterNetherJeiPlugin.MOD_ID, "alloying")
            );

    private static final int WIDTH = 104;
    private static final int HEIGHT = 54;
    private static final int TEXT_COLOR = 0xFF808080;

    public AlloyingRecipeCategory(IGuiHelper guiHelper, ItemLike iconBlock) {
        super(
                RECIPE_TYPE,
                Component.translatable("category.betterend_betternether_jei.alloying"),
                guiHelper.createDrawableItemLike(iconBlock),
                WIDTH,
                HEIGHT
        );
    }

    @Override
    public void setRecipe(
            @NotNull IRecipeLayoutBuilder builder,
            @NotNull RecipeHolder<AlloyingRecipe> holder,
            @NotNull IFocusGroup focuses
    ) {
        AlloyingRecipe recipe = holder.value();
        NonNullList<Ingredient> inputs = recipe.getIngredients();

        for (int i = 0; i < 2; i++) {
            IRecipeSlotBuilder slot = builder.addInputSlot(1 + 18 * i, 1).setStandardSlotBackground();
            if (i < inputs.size() && inputs.get(i) != null && !inputs.get(i).isEmpty()) {
                slot.addIngredients(inputs.get(i));
            }
        }

        RegistryAccess registryAccess = Minecraft.getInstance().level != null
                ? Minecraft.getInstance().level.registryAccess()
                : RegistryAccess.EMPTY;
        builder.addOutputSlot(WIDTH - 22, 19)
                .setOutputSlotBackground()
                .addItemStack(recipe.getResultItem(registryAccess));
    }

    @Override
    public void createRecipeExtras(
            @NotNull IRecipeExtrasBuilder builder,
            @NotNull RecipeHolder<AlloyingRecipe> holder,
            @NotNull IFocusGroup focuses
    ) {
        AlloyingRecipe recipe = holder.value();
        int smeltTime = recipe.getSmeltTime();

        builder.addAnimatedRecipeFlame(300).setPosition(11, 20);
        builder.addAnimatedRecipeArrow(Math.max(1, smeltTime)).setPosition(44, 18);

        if (recipe.getExperience() > 0) {
            builder.addText(
                            Component.translatable("gui.jei.category.smelting.experience", recipe.getExperience()),
                            WIDTH - 40,
                            10
                    )
                    .setPosition(0, 0, WIDTH, HEIGHT, HorizontalAlignment.RIGHT, VerticalAlignment.TOP)
                    .setTextAlignment(HorizontalAlignment.RIGHT)
                    .setColor(TEXT_COLOR);
        }

        if (smeltTime > 0) {
            int cookSeconds = Math.max(1, smeltTime / 20);
            builder.addText(
                            Component.translatable("gui.jei.category.smelting.time.seconds", cookSeconds),
                            WIDTH - 40,
                            10
                    )
                    .setPosition(0, 0, WIDTH, HEIGHT, HorizontalAlignment.RIGHT, VerticalAlignment.BOTTOM)
                    .setTextAlignment(HorizontalAlignment.RIGHT)
                    .setTextAlignment(VerticalAlignment.BOTTOM)
                    .setColor(TEXT_COLOR);
        }
    }

    @Override
    public @Nullable ResourceLocation getRegistryName(@NotNull RecipeHolder<AlloyingRecipe> holder) {
        return holder.id();
    }
}

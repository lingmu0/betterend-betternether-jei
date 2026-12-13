package net.xuwu.betterendbetternetherjei.bclib;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.xuwu.betterendbetternetherjei.BetterEndBetterNetherJeiPlugin;
import org.betterx.bclib.recipes.AnvilRecipe;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AnvilSmithingRecipeCategory extends AbstractRecipeCategory<RecipeHolder<AnvilRecipe>> {
    public static final RecipeType<RecipeHolder<AnvilRecipe>> RECIPE_TYPE =
            RecipeType.createRecipeHolderType(
                    ResourceLocation.fromNamespaceAndPath(BetterEndBetterNetherJeiPlugin.MOD_ID, "anvil_smithing")
            );

    private static final String[] ROMAN = {"0", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
    private static final int WIDTH = 128;
    private static final int HEIGHT = 50;
    private static final int TEXT_COLOR = 0xFF808080;

    public AnvilSmithingRecipeCategory(IGuiHelper guiHelper, ItemLike iconAnvil) {
        super(
                RECIPE_TYPE,
                Component.translatable("category.betterend_betternether_jei.anvil_smithing"),
                guiHelper.createDrawableItemLike(iconAnvil),
                WIDTH,
                HEIGHT
        );
    }

    private static String levelName(int level) {
        return level >= 0 && level < ROMAN.length ? ROMAN[level] : Integer.toString(level);
    }

    private static List<ItemStack> resolveHammers(AnvilRecipe recipe, @Nullable Level level) {
        List<ItemStack> hammers = new ArrayList<>();
        for (Holder<Item> holder : AnvilRecipe.getAllHammers()) {
            Item hammer = holder.value();
            if (recipe.canUse(hammer)) {
                hammers.add(new ItemStack(hammer));
            }
        }
        if (hammers.isEmpty() && level != null && recipe.getAllowedTools() != null) {
            Registry<Item> itemRegistry = level.registryAccess().registryOrThrow(Registries.ITEM);
            for (Holder<Item> holder : itemRegistry.getTagOrEmpty(recipe.getAllowedTools())) {
                hammers.add(new ItemStack(holder.value()));
            }
        }
        return hammers;
    }

    @Override
    public void setRecipe(
            @NotNull IRecipeLayoutBuilder builder,
            @NotNull RecipeHolder<AnvilRecipe> holder,
            @NotNull IFocusGroup focuses
    ) {
        AnvilRecipe recipe = holder.value();
        int inputCount = Math.max(1, recipe.getInputCount());
        Level level = Minecraft.getInstance().level;

        List<ItemStack> materials = Arrays.stream(recipe.getMainIngredient().getItems())
                .map(stack -> {
                    ItemStack copy = stack.copy();
                    copy.setCount(inputCount);
                    return copy;
                })
                .toList();

        builder.addInputSlot(1, 5)
                .setStandardSlotBackground()
                .addItemStacks(materials)
                .addRichTooltipCallback((view, tooltip) -> tooltip.add(
                        Component.translatable("category.betterend_betternether_jei.anvil.input_count", inputCount)
                                .withStyle(ChatFormatting.GRAY)
                ));

        List<ItemStack> hammers = resolveHammers(recipe, level);
        builder.addInputSlot(21, 5)
                .setStandardSlotBackground()
                .addItemStacks(hammers)
                .addRichTooltipCallback((view, tooltip) -> tooltip.add(
                        Component.translatable("category.betterend_betternether_jei.anvil.damage", recipe.getDamage())
                                .withStyle(ChatFormatting.GRAY)
                ));

        RegistryAccess registryAccess = level != null ? level.registryAccess() : RegistryAccess.EMPTY;
        builder.addOutputSlot(WIDTH - 24, 5)
                .setOutputSlotBackground()
                .addItemStack(recipe.getResultItem(registryAccess));

        List<ItemStack> anvils = BclibCompat.getSortedAnvils(recipe.getAnvilLevel())
                .stream()
                .map(ItemStack::new)
                .toList();
        builder.addSlot(RecipeIngredientRole.CATALYST, 1, 30)
                .setStandardSlotBackground()
                .addItemStacks(anvils);
    }

    @Override
    public void createRecipeExtras(
            @NotNull IRecipeExtrasBuilder builder,
            @NotNull RecipeHolder<AnvilRecipe> holder,
            @NotNull IFocusGroup focuses
    ) {
        AnvilRecipe recipe = holder.value();

        builder.addRecipeArrow().setPosition(52, 5);
        builder.addText(
                List.of(
                        Component.translatable(
                                "category.betterend_betternether_jei.anvil.level",
                                levelName(recipe.getAnvilLevel())
                        ),
                        Component.translatable(
                                "category.betterend_betternether_jei.anvil.damage",
                                recipe.getDamage()
                        )
                ),
                WIDTH - 24,
                20
        ).setPosition(23, 29).setColor(TEXT_COLOR);
    }

    @Override
    public @Nullable ResourceLocation getRegistryName(@NotNull RecipeHolder<AnvilRecipe> holder) {
        return holder.id();
    }
}

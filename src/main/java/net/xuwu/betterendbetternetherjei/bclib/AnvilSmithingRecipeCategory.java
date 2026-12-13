package net.xuwu.betterendbetternetherjei.bclib;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.xuwu.betterendbetternetherjei.BetterEndBetterNetherJeiPlugin;
import org.betterx.bclib.recipes.AnvilRecipe;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AnvilSmithingRecipeCategory implements IRecipeCategory<AnvilRecipe> {
    public static final RecipeType<AnvilRecipe> RECIPE_TYPE =
            RecipeType.create(BetterEndBetterNetherJeiPlugin.MOD_ID, "anvil_smithing", AnvilRecipe.class);

    private static final ResourceLocation FURNACE_TEXTURE =
            new ResourceLocation("minecraft", "textures/gui/container/furnace.png");
    private static final String[] ROMAN = {"0", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
    private static final int WIDTH = 128;
    private static final int HEIGHT = 50;
    private static final int TEXT_COLOR = 0xFF808080;

    private final IDrawable icon;
    private final IDrawable slotBackground;
    private final IDrawable outputSlotBackground;
    private final IDrawable arrow;

    public AnvilSmithingRecipeCategory(IGuiHelper guiHelper, ItemLike iconAnvil) {
        this.icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(iconAnvil));
        this.slotBackground = guiHelper.getSlotDrawable();
        this.outputSlotBackground = guiHelper.createDrawable(FURNACE_TEXTURE, 111, 30, 26, 26);
        this.arrow = guiHelper.createDrawable(FURNACE_TEXTURE, 79, 34, 24, 17);
    }

    private static String levelName(int level) {
        return level >= 0 && level < ROMAN.length ? ROMAN[level] : Integer.toString(level);
    }

    @Override
    public @NotNull RecipeType<AnvilRecipe> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public @NotNull Component getTitle() {
        return Component.translatable("category.betterend_betternether_jei.anvil_smithing");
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
    public @Nullable ResourceLocation getRegistryName(@NotNull AnvilRecipe recipe) {
        return recipe.getId();
    }

    @Override
    public @NotNull IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(
            @NotNull IRecipeLayoutBuilder builder,
            @NotNull AnvilRecipe recipe,
            @NotNull IFocusGroup focuses
    ) {
        int inputCount = Math.max(1, recipe.getInputCount());
        List<ItemStack> materials = Arrays.stream(recipe.getMainIngredient().getItems())
                .map(stack -> {
                    ItemStack copy = stack.copy();
                    copy.setCount(inputCount);
                    return copy;
                })
                .toList();

        builder.addSlot(RecipeIngredientRole.INPUT, 1, 5)
                .addItemStacks(materials)
                .addRichTooltipCallback((view, tooltip) -> tooltip.add(
                        Component.translatable("category.betterend_betternether_jei.anvil.input_count", inputCount)
                                .withStyle(ChatFormatting.GRAY)
                ));

        List<ItemStack> hammers = new ArrayList<>();
        for (Holder<Item> holder : AnvilRecipe.getAllHammers()) {
            Item hammer = holder.value();
            if (recipe.canUse(hammer)) {
                hammers.add(new ItemStack(hammer));
            }
        }
        builder.addSlot(RecipeIngredientRole.INPUT, 21, 5)
                .addItemStacks(hammers)
                .addRichTooltipCallback((view, tooltip) -> tooltip.add(
                        Component.translatable("category.betterend_betternether_jei.anvil.damage", recipe.getDamage())
                                .withStyle(ChatFormatting.GRAY)
                ));

        RegistryAccess registryAccess = Minecraft.getInstance().level != null
                ? Minecraft.getInstance().level.registryAccess()
                : RegistryAccess.EMPTY;
        builder.addSlot(RecipeIngredientRole.OUTPUT, 92, 5)
                .addItemStack(recipe.getResultItem(registryAccess));

        List<ItemStack> anvils = BclibCompat.getSortedAnvils(recipe.getAnvilLevel())
                .stream()
                .map(ItemStack::new)
                .toList();
        builder.addSlot(RecipeIngredientRole.CATALYST, 1, 30)
                .addItemStacks(anvils);
    }

    @Override
    public void draw(
            @NotNull AnvilRecipe recipe,
            @NotNull IRecipeSlotsView recipeSlotsView,
            @NotNull GuiGraphics guiGraphics,
            double mouseX,
            double mouseY
    ) {
        slotBackground.draw(guiGraphics, 0, 4);
        slotBackground.draw(guiGraphics, 20, 4);
        outputSlotBackground.draw(guiGraphics, 87, 0);
        slotBackground.draw(guiGraphics, 0, 29);

        arrow.draw(guiGraphics, 50, 5);

        Font font = Minecraft.getInstance().font;
        Component tierText = Component.translatable(
                "category.betterend_betternether_jei.anvil.level",
                levelName(recipe.getAnvilLevel())
        );
        Component damageText = Component.translatable(
                "category.betterend_betternether_jei.anvil.damage",
                recipe.getDamage()
        );
        guiGraphics.drawString(font, tierText, 23, 29, TEXT_COLOR, false);
        guiGraphics.drawString(font, damageText, 23, 40, TEXT_COLOR, false);
    }
}

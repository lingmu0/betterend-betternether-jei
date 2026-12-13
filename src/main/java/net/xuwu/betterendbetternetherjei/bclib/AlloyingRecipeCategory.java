package net.xuwu.betterendbetternetherjei.bclib;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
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
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.xuwu.betterendbetternetherjei.BetterEndBetterNetherJeiPlugin;
import org.betterx.bclib.recipes.AlloyingRecipe;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public class AlloyingRecipeCategory implements IRecipeCategory<AlloyingRecipe> {
    public static final RecipeType<AlloyingRecipe> RECIPE_TYPE =
            RecipeType.create(BetterEndBetterNetherJeiPlugin.MOD_ID, "alloying", AlloyingRecipe.class);

    private static final ResourceLocation FURNACE_TEXTURE =
            new ResourceLocation("minecraft", "textures/gui/container/furnace.png");
    private static final int WIDTH = 104;
    private static final int HEIGHT = 54;
    private static final int TEXT_COLOR = 0xFF808080;

    private final IGuiHelper guiHelper;
    private final IDrawable icon;
    private final IDrawable slotBackground;
    private final IDrawable outputSlotBackground;
    private final IDrawable emptyFlame;
    private final IDrawableAnimated animatedFlame;
    private final IDrawable emptyArrow;
    private final IDrawableStatic filledArrow;
    private final Map<Integer, IDrawableAnimated> cachedArrows = new HashMap<>();

    public AlloyingRecipeCategory(IGuiHelper guiHelper, ItemLike iconBlock) {
        this.guiHelper = guiHelper;
        this.icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(iconBlock));
        this.slotBackground = guiHelper.getSlotDrawable();
        this.outputSlotBackground = guiHelper.createDrawable(FURNACE_TEXTURE, 111, 30, 26, 26);
        this.emptyFlame = guiHelper.createDrawable(FURNACE_TEXTURE, 56, 36, 14, 14);
        IDrawableStatic filledFlame = guiHelper.createDrawable(FURNACE_TEXTURE, 176, 0, 14, 14);
        this.animatedFlame = guiHelper.createAnimatedDrawable(
                filledFlame, 300, IDrawableAnimated.StartDirection.TOP, true
        );
        this.emptyArrow = guiHelper.createDrawable(FURNACE_TEXTURE, 79, 34, 24, 17);
        this.filledArrow = guiHelper.createDrawable(FURNACE_TEXTURE, 176, 14, 24, 17);
    }

    @Override
    public @NotNull RecipeType<AlloyingRecipe> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public @NotNull Component getTitle() {
        return Component.translatable("category.betterend_betternether_jei.alloying");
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
    public @Nullable ResourceLocation getRegistryName(@NotNull AlloyingRecipe recipe) {
        return recipe.getId();
    }

    @Override
    public @NotNull IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(
            @NotNull IRecipeLayoutBuilder builder,
            @NotNull AlloyingRecipe recipe,
            @NotNull IFocusGroup focuses
    ) {
        NonNullList<Ingredient> inputs = recipe.getIngredients();
        for (int i = 0; i < 2; i++) {
            IRecipeSlotBuilder slot = builder.addSlot(RecipeIngredientRole.INPUT, 1 + 18 * i, 1);
            if (i < inputs.size() && inputs.get(i) != null && !inputs.get(i).isEmpty()) {
                slot.addIngredients(inputs.get(i));
            }
        }

        RegistryAccess registryAccess = Minecraft.getInstance().level != null
                ? Minecraft.getInstance().level.registryAccess()
                : RegistryAccess.EMPTY;
        ItemStack result = recipe.getResultItem(registryAccess);
        builder.addSlot(RecipeIngredientRole.OUTPUT, 78, 19).addItemStack(result);
    }

    @Override
    public void draw(
            @NotNull AlloyingRecipe recipe,
            @NotNull IRecipeSlotsView recipeSlotsView,
            @NotNull GuiGraphics guiGraphics,
            double mouseX,
            double mouseY
    ) {
        slotBackground.draw(guiGraphics, 0, 0);
        slotBackground.draw(guiGraphics, 18, 0);
        outputSlotBackground.draw(guiGraphics, 73, 14);

        emptyFlame.draw(guiGraphics, 11, 21);
        animatedFlame.draw(guiGraphics, 11, 21);

        int smeltTime = Math.max(1, recipe.getSmeltTime());
        emptyArrow.draw(guiGraphics, 44, 19);
        getArrow(smeltTime).draw(guiGraphics, 44, 19);

        Font font = Minecraft.getInstance().font;
        if (recipe.getExperience() > 0) {
            Component expText = Component.translatable("gui.jei.category.smelting.experience", recipe.getExperience());
            int expWidth = font.width(expText);
            guiGraphics.drawString(font, expText, WIDTH - expWidth, 0, TEXT_COLOR, false);
        }

        if (recipe.getSmeltTime() > 0) {
            int cookSeconds = Math.max(1, recipe.getSmeltTime() / 20);
            Component timeText = Component.translatable("gui.jei.category.smelting.time.seconds", cookSeconds);
            int timeWidth = font.width(timeText);
            guiGraphics.drawString(font, timeText, WIDTH - timeWidth, HEIGHT - font.lineHeight, TEXT_COLOR, false);
        }
    }

    private IDrawableAnimated getArrow(int smeltTime) {
        return cachedArrows.computeIfAbsent(smeltTime, ticks ->
                guiHelper.createAnimatedDrawable(filledArrow, ticks, IDrawableAnimated.StartDirection.LEFT, false)
        );
    }
}

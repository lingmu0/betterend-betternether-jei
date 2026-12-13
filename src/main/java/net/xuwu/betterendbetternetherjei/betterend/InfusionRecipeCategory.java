package net.xuwu.betterendbetternetherjei.betterend;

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
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.xuwu.betterendbetternetherjei.BetterEndBetterNetherJeiPlugin;
import org.betterx.betterend.recipe.builders.InfusionRecipe;
import org.betterx.betterend.registry.EndBlocks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.text.NumberFormat;

public class InfusionRecipeCategory implements IRecipeCategory<InfusionRecipe> {
    public static final RecipeType<InfusionRecipe> RECIPE_TYPE =
            RecipeType.create(BetterEndBetterNetherJeiPlugin.MOD_ID, "infusion", InfusionRecipe.class);

    private static final ResourceLocation RING_TEXTURE =
            new ResourceLocation("betterend", "textures/gui/infusion.png");
    private static final ResourceLocation FURNACE_TEXTURE =
            new ResourceLocation("minecraft", "textures/gui/container/furnace.png");

    private static final Component[] ORIENTATIONS = {
            Component.translatable("category.betterend_betternether_jei.infusion.north"),
            Component.translatable("category.betterend_betternether_jei.infusion.north_east"),
            Component.translatable("category.betterend_betternether_jei.infusion.east"),
            Component.translatable("category.betterend_betternether_jei.infusion.south_east"),
            Component.translatable("category.betterend_betternether_jei.infusion.south"),
            Component.translatable("category.betterend_betternether_jei.infusion.south_west"),
            Component.translatable("category.betterend_betternether_jei.infusion.west"),
            Component.translatable("category.betterend_betternether_jei.infusion.north_west")
    };

    private static final int LEFT = 30;
    private static final int TOP = 24;
    private static final int BOX_SIZE = 64;
    private static final int RADIUS = 42;
    private static final int HALF_SLOT = 8;
    private static final int CENTER_X = LEFT + BOX_SIZE / 2;
    private static final int CENTER_Y = TOP + BOX_SIZE / 2;
    private static final int RIGHT = LEFT + BOX_SIZE;
    private static final int RING_ITEM_X_OFFSET = 2;
    private static final int OUTPUT_X = RIGHT + 64;
    private static final int WIDTH = OUTPUT_X + 22;
    private static final int HEIGHT = Math.max(TOP + BOX_SIZE + 4, CENTER_Y + RADIUS + HALF_SLOT + 18);
    private static final int TEXT_COLOR = 0xFF808080;

    private final IDrawable icon;
    private final IDrawable ringBackground;
    private final IDrawable slotBackground;
    private final IDrawable outputSlotBackground;
    private final IDrawable arrow;

    public InfusionRecipeCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableIngredient(
                VanillaTypes.ITEM_STACK, new ItemStack(EndBlocks.INFUSION_PEDESTAL)
        );
        this.ringBackground = guiHelper.drawableBuilder(RING_TEXTURE, 0, 0, BOX_SIZE, BOX_SIZE)
                .setTextureSize(BOX_SIZE, BOX_SIZE)
                .build();
        this.slotBackground = guiHelper.getSlotDrawable();
        this.outputSlotBackground = guiHelper.createDrawable(FURNACE_TEXTURE, 111, 30, 26, 26);
        this.arrow = guiHelper.createDrawable(FURNACE_TEXTURE, 79, 34, 24, 17);
    }

    private static int catalystX(int index) {
        return CENTER_X + RING_ITEM_X_OFFSET + (int) Math.round(RADIUS * Math.sin(index * Math.PI / 4.0)) - HALF_SLOT;
    }

    private static int catalystY(int index) {
        return CENTER_Y - (int) Math.round(RADIUS * Math.cos(index * Math.PI / 4.0)) - HALF_SLOT;
    }

    @Override
    public @NotNull RecipeType<InfusionRecipe> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public @NotNull Component getTitle() {
        return Component.translatable("category.betterend_betternether_jei.infusion");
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
    public @Nullable ResourceLocation getRegistryName(@NotNull InfusionRecipe recipe) {
        return recipe.getId();
    }

    @Override
    public @NotNull IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(
            @NotNull IRecipeLayoutBuilder builder,
            @NotNull InfusionRecipe recipe,
            @NotNull IFocusGroup focuses
    ) {
        NonNullList<Ingredient> ingredients = recipe.getIngredients();
        if (!ingredients.isEmpty() && !ingredients.get(0).isEmpty()) {
            builder.addSlot(
                    RecipeIngredientRole.INPUT,
                    CENTER_X + RING_ITEM_X_OFFSET - HALF_SLOT,
                    CENTER_Y - HALF_SLOT
            ).addIngredients(ingredients.get(0));
        }

        for (int i = 0; i < 8; i++) {
            int idx = i + 1;
            if (idx >= ingredients.size()) {
                break;
            }
            Ingredient catalyst = ingredients.get(idx);
            if (catalyst == null || catalyst.isEmpty()) {
                continue;
            }
            Component orientation = ORIENTATIONS[i];
            builder.addSlot(RecipeIngredientRole.INPUT, catalystX(i), catalystY(i))
                    .addIngredients(catalyst)
                    .addRichTooltipCallback((view, tooltip) ->
                            tooltip.add(orientation.copy().withStyle(ChatFormatting.GRAY)));
        }

        RegistryAccess registryAccess = Minecraft.getInstance().level != null
                ? Minecraft.getInstance().level.registryAccess()
                : RegistryAccess.EMPTY;
        builder.addSlot(RecipeIngredientRole.OUTPUT, OUTPUT_X - HALF_SLOT, CENTER_Y - HALF_SLOT)
                .addItemStack(recipe.getResultItem(registryAccess));
    }

    @Override
    public void draw(
            @NotNull InfusionRecipe recipe,
            @NotNull IRecipeSlotsView recipeSlotsView,
            @NotNull GuiGraphics guiGraphics,
            double mouseX,
            double mouseY
    ) {
        ringBackground.draw(guiGraphics, LEFT, TOP);
        slotBackground.draw(guiGraphics, CENTER_X + RING_ITEM_X_OFFSET - HALF_SLOT - 1, CENTER_Y - HALF_SLOT - 1);

        NonNullList<Ingredient> ingredients = recipe.getIngredients();
        for (int i = 0; i < 8; i++) {
            int idx = i + 1;
            if (idx < ingredients.size() && ingredients.get(idx) != null && !ingredients.get(idx).isEmpty()) {
                slotBackground.draw(guiGraphics, catalystX(i) - 1, catalystY(i) - 1);
            }
        }

        outputSlotBackground.draw(guiGraphics, OUTPUT_X - HALF_SLOT - 5, CENTER_Y - HALF_SLOT - 5);
        arrow.draw(guiGraphics, RIGHT + 25, CENTER_Y - 8);

        Font font = Minecraft.getInstance().font;
        String northLabel = "N";
        guiGraphics.drawString(
                font,
                northLabel,
                CENTER_X + RING_ITEM_X_OFFSET - font.width(northLabel) / 2,
                0,
                TEXT_COLOR,
                false
        );

        NumberFormat fmt = NumberFormat.getNumberInstance();
        fmt.setMaximumFractionDigits(1);
        fmt.setGroupingUsed(false);
        Component timeText = Component.translatable(
                "category.betterend_betternether_jei.infusion.time",
                fmt.format(recipe.getInfusionTime() / 20.0)
        );
        guiGraphics.drawString(font, timeText, 2, HEIGHT - font.lineHeight, TEXT_COLOR, false);
    }
}

package net.xuwu.betterendbetternetherjei.betterend;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.xuwu.betterendbetternetherjei.BetterEndBetterNetherJeiPlugin;
import org.betterx.betterend.recipe.builders.InfusionRecipe;
import org.betterx.betterend.registry.EndBlocks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.text.NumberFormat;
import java.util.List;

public class InfusionRecipeCategory extends AbstractRecipeCategory<RecipeHolder<InfusionRecipe>> {
    public static final RecipeType<RecipeHolder<InfusionRecipe>> RECIPE_TYPE =
            RecipeType.createRecipeHolderType(
                    ResourceLocation.fromNamespaceAndPath(BetterEndBetterNetherJeiPlugin.MOD_ID, "infusion")
            );

    private static final ResourceLocation RING_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("betterend", "textures/gui/infusion.png");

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

    private final IDrawable ringBackground;

    public InfusionRecipeCategory(IGuiHelper guiHelper) {
        super(
                RECIPE_TYPE,
                Component.translatable("category.betterend_betternether_jei.infusion"),
                guiHelper.createDrawableItemLike(EndBlocks.INFUSION_PEDESTAL),
                WIDTH,
                HEIGHT
        );
        this.ringBackground = guiHelper.drawableBuilder(RING_TEXTURE, 0, 0, BOX_SIZE, BOX_SIZE)
                .setTextureSize(BOX_SIZE, BOX_SIZE)
                .build();
    }

    private static int catalystX(int index) {
        return CENTER_X + RING_ITEM_X_OFFSET + (int) Math.round(RADIUS * Math.sin(index * Math.PI / 4.0)) - HALF_SLOT;
    }

    private static int catalystY(int index) {
        return CENTER_Y - (int) Math.round(RADIUS * Math.cos(index * Math.PI / 4.0)) - HALF_SLOT;
    }

    @Override
    public void setRecipe(
            @NotNull IRecipeLayoutBuilder builder,
            @NotNull RecipeHolder<InfusionRecipe> holder,
            @NotNull IFocusGroup focuses
    ) {
        InfusionRecipe recipe = holder.value();
        NonNullList<Ingredient> ingredients = recipe.getIngredients();

        if (!ingredients.isEmpty() && !ingredients.getFirst().isEmpty()) {
            builder.addInputSlot(CENTER_X + RING_ITEM_X_OFFSET - HALF_SLOT, CENTER_Y - HALF_SLOT)
                    .setStandardSlotBackground()
                    .addIngredients(ingredients.getFirst());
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
            builder.addInputSlot(catalystX(i), catalystY(i))
                    .setStandardSlotBackground()
                    .addIngredients(catalyst)
                    .addRichTooltipCallback((view, tooltip) ->
                            tooltip.add(orientation.copy().withStyle(ChatFormatting.GRAY)));
        }

        RegistryAccess registryAccess = Minecraft.getInstance().level != null
                ? Minecraft.getInstance().level.registryAccess()
                : RegistryAccess.EMPTY;
        builder.addOutputSlot(OUTPUT_X - HALF_SLOT, CENTER_Y - HALF_SLOT)
                .setOutputSlotBackground()
                .addItemStack(recipe.getResultItem(registryAccess));
    }

    @Override
    public void draw(
            @NotNull RecipeHolder<InfusionRecipe> holder,
            @NotNull IRecipeSlotsView recipeSlotsView,
            @NotNull GuiGraphics guiGraphics,
            double mouseX,
            double mouseY
    ) {
        ringBackground.draw(guiGraphics, LEFT, TOP);
    }

    @Override
    public void createRecipeExtras(
            @NotNull IRecipeExtrasBuilder builder,
            @NotNull RecipeHolder<InfusionRecipe> holder,
            @NotNull IFocusGroup focuses
    ) {
        InfusionRecipe recipe = holder.value();

        builder.addRecipeArrow().setPosition(RIGHT + 25, CENTER_Y - 8);
        builder.addText(List.of(Component.literal("N")), 12, 10)
                .setPosition(CENTER_X + RING_ITEM_X_OFFSET - 3, 0)
                .setColor(TEXT_COLOR);

        NumberFormat fmt = NumberFormat.getNumberInstance();
        fmt.setMaximumFractionDigits(1);
        fmt.setGroupingUsed(false);
        Component timeText = Component.translatable(
                "category.betterend_betternether_jei.infusion.time",
                fmt.format(recipe.getInfusionTime() / 20.0)
        );
        builder.addText(List.of(timeText), WIDTH, 10)
                .setPosition(2, HEIGHT - 10)
                .setColor(TEXT_COLOR);
    }

    @Override
    public @Nullable ResourceLocation getRegistryName(@NotNull RecipeHolder<InfusionRecipe> holder) {
        return holder.id();
    }
}

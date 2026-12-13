package net.xuwu.betterendbetternetherjei.betterend;

import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.fabricmc.fabric.impl.content.registry.FuelRegistryImpl;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.xuwu.betterendbetternetherjei.bclib.AlloyingRecipeCategory;
import org.betterx.bclib.blocks.BaseFurnaceBlock;
import org.betterx.betterend.blocks.entities.EndStoneSmelterBlockEntity;
import org.betterx.betterend.client.gui.EndStoneSmelterMenu;
import org.betterx.betterend.client.gui.EndStoneSmelterScreen;
import org.betterx.betterend.recipe.builders.InfusionRecipe;
import org.betterx.betterend.registry.EndBlocks;
import org.betterx.betterend.registry.EndMenuTypes;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class BetterEndCompat {
    private BetterEndCompat() {
    }

    public static void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(
                new InfusionRecipeCategory(guiHelper),
                new AlloyingFuelCategory(guiHelper)
        );
    }

    public static void registerRecipes(IRecipeRegistration registration) {
        Level level = Minecraft.getInstance().level;
        if (level != null) {
            List<RecipeHolder<InfusionRecipe>> infusionRecipes =
                    level.getRecipeManager().getAllRecipesFor(InfusionRecipe.TYPE);
            registration.addRecipes(InfusionRecipeCategory.RECIPE_TYPE, infusionRecipes);
        }

        Map<Item, Integer> fuels = new LinkedHashMap<>(EndStoneSmelterBlockEntity.availableFuels());
        if (FuelRegistry.INSTANCE instanceof FuelRegistryImpl fabricImpl) {
            fabricImpl.getFuelTimes().forEach((item, time) -> {
                if (time != null && time >= 2000) {
                    fuels.putIfAbsent(item, time);
                }
            });
        }

        List<SmelterFuelEntry> fuelEntries = fuels.entrySet()
                .stream()
                .filter(entry -> entry.getKey() != null && entry.getValue() != null && entry.getValue() > 0)
                .sorted(Comparator.comparingInt(Map.Entry::getValue))
                .map(entry -> new SmelterFuelEntry(entry.getKey(), entry.getValue()))
                .toList();
        registration.addRecipes(AlloyingFuelCategory.RECIPE_TYPE, fuelEntries);
    }

    public static void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(
                new ItemStack(EndBlocks.INFUSION_PEDESTAL),
                InfusionRecipeCategory.RECIPE_TYPE
        );
        registration.addRecipeCatalyst(
                new ItemStack(EndBlocks.END_STONE_SMELTER),
                AlloyingFuelCategory.RECIPE_TYPE,
                RecipeTypes.BLASTING
        );

        for (Block block : EndBlocks.getModBlocks()) {
            if (block instanceof BaseFurnaceBlock) {
                ItemStack furnace = new ItemStack(block);
                registration.addRecipeCatalyst(furnace, RecipeTypes.SMELTING, RecipeTypes.FUELING);
            }
        }
    }

    public static void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addRecipeClickArea(
                EndStoneSmelterScreen.class,
                92, 34, 24, 16,
                AlloyingRecipeCategory.RECIPE_TYPE,
                RecipeTypes.BLASTING
        );
        registration.addRecipeClickArea(
                EndStoneSmelterScreen.class,
                56, 36, 14, 14,
                AlloyingFuelCategory.RECIPE_TYPE
        );
    }

    public static void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        registration.addRecipeTransferHandler(
                EndStoneSmelterMenu.class,
                EndMenuTypes.END_STONE_SMELTER,
                AlloyingRecipeCategory.RECIPE_TYPE,
                0, 2,
                4, 36
        );
        registration.addRecipeTransferHandler(
                EndStoneSmelterMenu.class,
                EndMenuTypes.END_STONE_SMELTER,
                RecipeTypes.BLASTING,
                0, 1,
                4, 36
        );
    }
}

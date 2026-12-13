package net.xuwu.betterendbetternetherjei.bclib;

import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.betterx.bclib.blocks.LeveledAnvilBlock;
import org.betterx.bclib.interfaces.AlloyingRecipeWorkstation;
import org.betterx.bclib.recipes.AlloyingRecipe;
import org.betterx.bclib.recipes.AnvilRecipe;

import java.util.Comparator;
import java.util.List;

public final class BclibCompat {
    private BclibCompat() {
    }

    public static void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();

        List<Block> workstations = AlloyingRecipeWorkstation.getWorkstations();
        if (!workstations.isEmpty()) {
            registration.addRecipeCategories(new AlloyingRecipeCategory(guiHelper, workstations.getFirst()));
        }

        List<Block> anvils = getSortedAnvils(0);
        Block iconAnvil = anvils.isEmpty() ? Blocks.ANVIL : anvils.getLast();
        registration.addRecipeCategories(new AnvilSmithingRecipeCategory(guiHelper, iconAnvil));
    }

    public static void registerRecipes(IRecipeRegistration registration) {
        Level level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }

        if (!AlloyingRecipeWorkstation.getWorkstations().isEmpty()) {
            List<RecipeHolder<AlloyingRecipe>> alloyingRecipes =
                    level.getRecipeManager().getAllRecipesFor(AlloyingRecipe.TYPE);
            registration.addRecipes(AlloyingRecipeCategory.RECIPE_TYPE, alloyingRecipes);
        }

        List<RecipeHolder<AnvilRecipe>> anvilRecipes = level.getRecipeManager()
                .getAllRecipesFor(AnvilRecipe.TYPE)
                .stream()
                .sorted(Comparator.<RecipeHolder<AnvilRecipe>>comparingInt(h -> h.value().getAnvilLevel())
                        .thenComparing(h -> h.id().toString()))
                .toList();
        registration.addRecipes(AnvilSmithingRecipeCategory.RECIPE_TYPE, anvilRecipes);
    }

    public static void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        for (Block workstation : AlloyingRecipeWorkstation.getWorkstations()) {
            registration.addRecipeCatalyst(new ItemStack(workstation), AlloyingRecipeCategory.RECIPE_TYPE);
        }

        Level level = Minecraft.getInstance().level;
        int minLevel = 1;
        if (level != null) {
            minLevel = level.getRecipeManager()
                    .getAllRecipesFor(AnvilRecipe.TYPE)
                    .stream()
                    .mapToInt(h -> h.value().getAnvilLevel())
                    .min()
                    .orElse(1);
        }
        for (Block anvil : getSortedAnvils(minLevel)) {
            registration.addRecipeCatalyst(new ItemStack(anvil), AnvilSmithingRecipeCategory.RECIPE_TYPE);
        }
    }

    static List<Block> getSortedAnvils(int minLevel) {
        return LeveledAnvilBlock.getAnvils()
                .stream()
                .filter(block -> LeveledAnvilBlock.canHandle(block, minLevel))
                .sorted(Comparator.comparingInt(LeveledAnvilBlock::getAnvilCraftingLevel))
                .toList();
    }
}

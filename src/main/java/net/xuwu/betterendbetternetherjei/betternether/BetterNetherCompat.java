package net.xuwu.betterendbetternetherjei.betternether;

import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.vanilla.IJeiBrewingRecipe;
import mezz.jei.api.recipe.vanilla.IVanillaRecipeFactory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.xuwu.betterendbetternetherjei.BetterEndBetterNetherJeiPlugin;
import org.betterx.betternether.registry.NetherBlocks;

import java.util.List;

public final class BetterNetherCompat {
    private BetterNetherCompat() {
    }

    public static void registerRecipes(IRecipeRegistration registration) {
        IVanillaRecipeFactory factory = registration.getVanillaRecipeFactory();

        ItemStack waterBottle = PotionContents.createItemStack(Items.POTION, Potions.WATER);
        ItemStack awkwardPotion = PotionContents.createItemStack(Items.POTION, Potions.AWKWARD);
        ItemStack healingPotion = PotionContents.createItemStack(Items.POTION, Potions.HEALING);

        IJeiBrewingRecipe barrelCactusWater = factory.createBrewingRecipe(
                List.of(new ItemStack(NetherBlocks.BARREL_CACTUS)),
                new ItemStack(Items.GLASS_BOTTLE),
                waterBottle,
                ResourceLocation.fromNamespaceAndPath(
                        BetterEndBetterNetherJeiPlugin.MOD_ID, "betternether_barrel_cactus_water"
                )
        );
        IJeiBrewingRecipe hookMushroomHealing = factory.createBrewingRecipe(
                List.of(new ItemStack(NetherBlocks.HOOK_MUSHROOM)),
                awkwardPotion,
                healingPotion,
                ResourceLocation.fromNamespaceAndPath(
                        BetterEndBetterNetherJeiPlugin.MOD_ID, "betternether_hook_mushroom_healing"
                )
        );
        registration.addRecipes(RecipeTypes.BREWING, List.of(barrelCactusWater, hookMushroomHealing));

        registration.addIngredientInfo(
                new ItemStack(NetherBlocks.CINCINNASITE_FORGE),
                VanillaTypes.ITEM_STACK,
                Component.translatable("info.betterend_betternether_jei.cincinnasite_forge")
        );
        registration.addIngredientInfo(
                new ItemStack(NetherBlocks.NETHER_BREWING_STAND),
                VanillaTypes.ITEM_STACK,
                Component.translatable("info.betterend_betternether_jei.nether_brewing_stand")
        );
    }

    public static void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(
                new ItemStack(NetherBlocks.CINCINNASITE_FORGE),
                RecipeTypes.SMELTING,
                RecipeTypes.FUELING
        );
        registration.addRecipeCatalyst(
                new ItemStack(NetherBlocks.BLACKSTONE_FURNACE),
                RecipeTypes.SMELTING,
                RecipeTypes.FUELING
        );
        registration.addRecipeCatalyst(
                new ItemStack(NetherBlocks.BASALT_FURNACE),
                RecipeTypes.SMELTING,
                RecipeTypes.FUELING
        );
        registration.addRecipeCatalyst(
                new ItemStack(NetherBlocks.NETHERRACK_FURNACE),
                RecipeTypes.SMELTING,
                RecipeTypes.FUELING
        );
        registration.addRecipeCatalyst(
                new ItemStack(NetherBlocks.NETHER_BREWING_STAND),
                RecipeTypes.BREWING
        );
        registration.addRecipeCatalyst(
                new ItemStack(NetherBlocks.CINCINNASITE_ANVIL),
                RecipeTypes.ANVIL
        );
    }
}

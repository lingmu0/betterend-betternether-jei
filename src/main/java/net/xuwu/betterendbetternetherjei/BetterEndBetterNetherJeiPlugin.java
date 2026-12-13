package net.xuwu.betterendbetternetherjei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.ResourceLocation;
import net.xuwu.betterendbetternetherjei.bclib.BclibCompat;
import net.xuwu.betterendbetternetherjei.betterend.BetterEndCompat;
import net.xuwu.betterendbetternetherjei.betternether.BetterNetherCompat;
import org.jetbrains.annotations.NotNull;

public class BetterEndBetterNetherJeiPlugin implements IModPlugin {
    public static final String MOD_ID = "betterend_betternether_jei";
    private static final ResourceLocation PLUGIN_UID =
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "jei_plugin");

    private static boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public @NotNull ResourceLocation getPluginUid() {
        return PLUGIN_UID;
    }

    @Override
    public void registerCategories(@NotNull IRecipeCategoryRegistration registration) {
        if (isModLoaded("bclib")) {
            BclibCompat.registerCategories(registration);
        }
        if (isModLoaded("betterend")) {
            BetterEndCompat.registerCategories(registration);
        }
    }

    @Override
    public void registerRecipes(@NotNull IRecipeRegistration registration) {
        if (isModLoaded("bclib")) {
            BclibCompat.registerRecipes(registration);
        }
        if (isModLoaded("betterend")) {
            BetterEndCompat.registerRecipes(registration);
        }
        if (isModLoaded("betternether")) {
            BetterNetherCompat.registerRecipes(registration);
        }
    }

    @Override
    public void registerRecipeCatalysts(@NotNull IRecipeCatalystRegistration registration) {
        if (isModLoaded("bclib")) {
            BclibCompat.registerRecipeCatalysts(registration);
        }
        if (isModLoaded("betterend")) {
            BetterEndCompat.registerRecipeCatalysts(registration);
        }
        if (isModLoaded("betternether")) {
            BetterNetherCompat.registerRecipeCatalysts(registration);
        }
    }

    @Override
    public void registerGuiHandlers(@NotNull IGuiHandlerRegistration registration) {
        if (isModLoaded("betterend")) {
            BetterEndCompat.registerGuiHandlers(registration);
        }
    }

    @Override
    public void registerRecipeTransferHandlers(@NotNull IRecipeTransferRegistration registration) {
        if (isModLoaded("betterend")) {
            BetterEndCompat.registerRecipeTransferHandlers(registration);
        }
    }
}

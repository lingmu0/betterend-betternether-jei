# BetterEnd & BetterNether JEI (1.21.1 Fabric)

Client-side Just Enough Items (JEI) integration for **BetterEnd**, **BetterNether**, and **BCLib** on Minecraft **1.21.1** (Fabric; also compatible with NeoForge via Sinytra Connector).

All BetterX mods are optional soft dependencies — install BetterEnd only, BetterNether only, or both.

## Features

### BCLib
- **Alloying**: Displays all `bclib:alloying` recipes (two inputs, output, experience, and smelt time).
- **Anvil Smithing**: Displays all `bclib:smithing` recipes with required input stack count, compatible hammers, hammer durability cost, and required anvil tier (I–V) with compatible anvil catalysts.

### BetterEnd
- **Infusion Ritual**: Displays center input + 8 directional pedestal slots (with compass tooltips from North to North-West), output, and infusion duration.
- **End Stone Smelter Fuel**: Displays all valid long-burning smelter fuels (`>= 2000` ticks) with burn time and smelt count.
- **Workstations, Click Areas & Recipe Transfer**:
  - Registers End Stone Smelter on Alloying, Alloying Fuel, and Blasting.
  - Registers Infusion Pedestal on Infusion Ritual.
  - Registers all BetterEnd furnaces (End Stone Furnace, Azure/Sandy/Virid Jadestone Furnaces, etc.) on Smelting and Fuel.
  - Adds JEI GUI click areas (arrow & flame) and `+` recipe transfer support to the End Stone Smelter screen.

### BetterNether
- **Workstations**: Registers Cincinnasite Forge, Blackstone Furnace, Basalt Furnace, and Netherrack Furnace on Smelting and Fuel; Nether Brewing Stand on Brewing; Cincinnasite Anvil on Anvil.
- **Custom Brewing Recipes**: Registers BetterNether's `BrewingRegistry` recipes in JEI Brewing:
  - Barrel Cactus + Glass Bottle → Water Bottle
  - Hook Mushroom + Awkward Potion → Potion of Healing
- **JEI Info**: Adds concise info pages for Cincinnasite Forge (2× speed smelting) and Nether Brewing Stand.

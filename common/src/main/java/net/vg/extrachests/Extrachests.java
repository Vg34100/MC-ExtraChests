package net.vg.extrachests;

import dev.architectury.registry.CreativeTabRegistry;
import dev.architectury.registry.fuel.FuelRegistry;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.ItemLike;
import net.vg.extrachests.registry.ModChestBoatRegistries;
import net.vg.extrachests.registry.ModChestRegistries;
import net.vg.extrachests.registry.ModMinecartRegistries;
import net.vg.extrachests.registry.ModSounds;
import net.vg.extrachests.config.EnabledContent;
import net.vg.extrachests.config.ExtraChestsConfig;

public final class Extrachests {
    public static final String MOD_ID = "extrachests";

    public static void init() {
        // Write common init code here.
        ModChestRegistries.registerAll();
        ModChestBoatRegistries.registerAll();
        ModMinecartRegistries.registerAll();
        ModSounds.registerAll();

    }

    public static void postInit() {
        // Register creative tab items after everything is initialized
        registerCreativeTabItems();
        ModMinecartRegistries.registerDispenserBehaviors();
        registerFuel();
    }

    /** Wooden chests burn for 300 ticks like vanilla's (fuel.burn_time); crimson and warped ones don't burn, like their planks. */
    // Items, not blocks: on Forge/NeoForge Architectury keys fuel by the exact object given and looks up the stack's item.
    private static void registerFuel() {
        int ticks = ExtraChestsConfig.get(ExtraChestsConfig.FUEL_TICKS);
        if (ticks <= 0) return;
        java.util.List<ItemLike> fuel = new java.util.ArrayList<>();
        ModChestRegistries.chestBlocks().forEach((wood, block) -> { if (!wood.isNetherWood()) fuel.add(block.get().asItem()); });
        ModChestRegistries.trappedBlocks().forEach((wood, block) -> { if (!wood.isNetherWood()) fuel.add(block.get().asItem()); });
        FuelRegistry.register(ticks, fuel.toArray(ItemLike[]::new));
    }

    private static void registerCreativeTabItems() {
        // Add regular chests to the Functional Blocks creative tab
        CreativeTabRegistry.append(
                CreativeModeTabs.FUNCTIONAL_BLOCKS,
                ModChestRegistries.chestBlocks().entrySet().stream()
                        .filter(entry -> ExtraChestsConfig.chestEnabled(entry.getKey()))
                        .map(entry -> entry.getValue().get())
                        .toArray(ItemLike[]::new)
        );
        CreativeTabRegistry.append(
                CreativeModeTabs.REDSTONE_BLOCKS,
                ModChestRegistries.trappedBlocks().entrySet().stream()
                        .filter(entry -> ExtraChestsConfig.chestEnabled(entry.getKey()))
                        .map(entry -> entry.getValue().get())
                        .toArray(ItemLike[]::new)
        );

        // Add boat chests
        CreativeTabRegistry.append(
                CreativeModeTabs.TOOLS_AND_UTILITIES,
                ModChestBoatRegistries.items()
                        .values()
                        .stream()
                        .filter(item -> EnabledContent.enabled(item.getId().getPath()))
                        .map(RegistrySupplier::get)
                        .toArray(ItemLike[]::new)
        );

        // Chest minecarts, right after the chest boats
        CreativeTabRegistry.append(
                CreativeModeTabs.TOOLS_AND_UTILITIES,
                ModMinecartRegistries.items()
                        .values()
                        .stream()
                        .filter(item -> EnabledContent.enabled(item.getId().getPath()))
                        .map(RegistrySupplier::get)
                        .toArray(ItemLike[]::new)
        );
    }
}

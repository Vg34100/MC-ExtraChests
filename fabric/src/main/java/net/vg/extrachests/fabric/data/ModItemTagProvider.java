package net.vg.extrachests.fabric.data;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.vg.extrachests.registry.ModChestBoatRegistries;
import net.vg.extrachests.registry.ModChestRegistries;
import net.vg.extrachests.util.Identifier;

import java.util.concurrent.CompletableFuture;

public class ModItemTagProvider extends FabricTagsProvider<Item> {
    /** The mod's plain wooden chests: used in place of minecraft:chest in vanilla-style recipes. */
    public static final TagKey<Item> MOD_WOODEN_CHESTS = TagKey.create(Registries.ITEM, Identifier.of("wooden_chests"));
    static final TagKey<Item> WOODEN_CHESTS = TagKey.create(Registries.ITEM, Identifier.of("c", "chests/wooden"));
    static final TagKey<Item> TRAPPED_CHESTS = TagKey.create(Registries.ITEM, Identifier.of("c", "chests/trapped"));

    public ModItemTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, Registries.ITEM, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        var chestBoats = builder(ItemTags.CHEST_BOATS);
        ModChestBoatRegistries.items().forEach((key, sup) ->
                chestBoats.add(BuiltInRegistries.ITEM.getResourceKey(sup.get()).orElseThrow()));
        var mod = builder(MOD_WOODEN_CHESTS);
        var wooden = builder(WOODEN_CHESTS);
        var trapped = builder(TRAPPED_CHESTS);
        ModChestRegistries.chestBlocks().values().forEach(sup -> {
            var key = BuiltInRegistries.ITEM.getResourceKey(sup.get().asItem()).orElseThrow();
            mod.add(key);
            wooden.add(key);
        });
        ModChestRegistries.trappedBlocks().values().forEach(sup -> {
            var key = BuiltInRegistries.ITEM.getResourceKey(sup.get().asItem()).orElseThrow();
            wooden.add(key);
            trapped.add(key);
        });
        // Crimson and warped chests are fireproof wood, like their planks (not furnace fuel).
        var nonFlammable = builder(ItemTags.NON_FLAMMABLE_WOOD);
        for (var map : java.util.List.of(ModChestRegistries.chestBlocks(), ModChestRegistries.trappedBlocks())) {
            map.forEach((wood, sup) -> {
                if (wood.isNetherWood()) nonFlammable.add(BuiltInRegistries.ITEM.getResourceKey(sup.get().asItem()).orElseThrow());
            });
        }
    }
}

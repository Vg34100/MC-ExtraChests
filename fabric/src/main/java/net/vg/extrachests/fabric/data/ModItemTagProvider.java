package net.vg.extrachests.fabric.data;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.vg.extrachests.registry.ModChestBoatRegistries;

import java.util.concurrent.CompletableFuture;

public class ModItemTagProvider extends FabricTagsProvider<Item> {

    public ModItemTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, Registries.ITEM, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        var chestBoats = builder(ItemTags.CHEST_BOATS);
        ModChestBoatRegistries.items().forEach((key, sup) -> {
            if (key.ender) chestBoats.add(BuiltInRegistries.ITEM.getResourceKey(sup.get()).orElseThrow());
        });
    }
}

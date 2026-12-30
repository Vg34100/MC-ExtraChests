package net.vg.extrachests.fabric.data;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.vg.extrachests.registry.ModChestRegistries;
import net.vg.extrachests.util.Identifier;

import java.util.concurrent.CompletableFuture;

public class ModBlockTagProvider extends FabricTagsProvider<Block> {
    static final TagKey<Block> WOODEN_CHESTS = TagKey.create(Registries.BLOCK, Identifier.of("c", "chests/wooden"));
    static final TagKey<Block> TRAPPED_CHESTS = TagKey.create(Registries.BLOCK, Identifier.of("c", "chests/trapped"));

    public ModBlockTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, Registries.BLOCK, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        var axe = builder(BlockTags.MINEABLE_WITH_AXE);
        var wooden = builder(WOODEN_CHESTS);
        var trapped = builder(TRAPPED_CHESTS);
        var piglins = builder(BlockTags.GUARDED_BY_PIGLINS);
        // Like minecraft:chest: features and ruined portal netherrack never overwrite a chest.
        var protectedChests = builder(BlockTags.FEATURES_CANNOT_REPLACE);
        ModChestRegistries.chestBlocks().values().forEach(sup -> {
            var key = BuiltInRegistries.BLOCK.getResourceKey(sup.get()).orElseThrow();
            axe.add(key);
            wooden.add(key);
            piglins.add(key);
            protectedChests.add(key);
        });
        ModChestRegistries.trappedBlocks().values().forEach(sup -> {
            var key = BuiltInRegistries.BLOCK.getResourceKey(sup.get()).orElseThrow();
            axe.add(key);
            wooden.add(key);
            trapped.add(key);
            piglins.add(key);
        });
    }
}

package net.vg.extrachests.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.MonsterRoomFeature;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.vg.extrachests.config.ExtraChestsConfig;
import net.vg.extrachests.util.LocalWoodChests;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Monster rooms are a feature, not a structure: give their chests the biome's wood too, same loot. */
@Mixin(MonsterRoomFeature.class)
public abstract class MonsterRoomFeatureMixin {
    @Redirect(method = "place", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/levelgen/structure/StructurePiece;reorient(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private BlockState extrachests$localWood(BlockGetter level, BlockPos pos, BlockState state) {
        BlockState chest = StructurePiece.reorient(level, pos, state);
        if (!(level instanceof LevelReader reader) || !ExtraChestsConfig.get(ExtraChestsConfig.LOCAL_WOOD)
                || !ExtraChestsConfig.get(ExtraChestsConfig.DUNGEONS)) return chest;
        return LocalWoodChests.swap(chest, LocalWoodChests.biomeWood(reader, pos));
    }
}

package net.vg.extrachests.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.vg.extrachests.util.LocalWoodChests;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Hand-built structures (jungle and desert temples, strongholds, woodland mansions): local wood chest, same loot. */
@Mixin(StructurePiece.class)
public abstract class StructurePieceMixin {
    // 1.21+ takes a loot table key, 1.20.1 a ResourceLocation.
    @Redirect(method = {
            "createChest(Lnet/minecraft/world/level/ServerLevelAccessor;Lnet/minecraft/world/level/levelgen/structure/BoundingBox;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/world/level/block/state/BlockState;)Z",
            "createChest(Lnet/minecraft/world/level/ServerLevelAccessor;Lnet/minecraft/world/level/levelgen/structure/BoundingBox;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/world/level/block/state/BlockState;)Z"
    },
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/ServerLevelAccessor;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"))
    private boolean extrachests$localWood(ServerLevelAccessor level, BlockPos pos, BlockState state, int flags) {
        return level.setBlock(pos, LocalWoodChests.swap(state, LocalWoodChests.woodAt(level, pos, state)), flags);
    }
}

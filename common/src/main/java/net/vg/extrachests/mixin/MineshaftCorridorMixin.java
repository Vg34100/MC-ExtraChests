package net.vg.extrachests.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.structure.structures.MineshaftPieces;
import net.vg.extrachests.util.StructureVehicles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Mineshaft chest minecarts in the biome's wood (badlands: dark oak), same abandoned_mineshaft loot. */
@Mixin(MineshaftPieces.MineShaftCorridor.class)
public abstract class MineshaftCorridorMixin {
    @Redirect(method = "createChest", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/WorldGenLevel;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean extrachests$localWoodCart(WorldGenLevel level, Entity cart) {
        return level.addFreshEntity(StructureVehicles.mineshaftCart(level, cart));
    }
}

package net.vg.extrachests.mixin;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.vg.extrachests.util.LocalWoodChests;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Marks the thread (with the structure's id) while a structure places its pieces, so only structures get local wood chests. */
@Mixin(StructureStart.class)
public abstract class StructureStartMixin {
    @Shadow public abstract Structure getStructure();

    @Inject(method = "placeInChunk", at = @At("HEAD"))
    private void extrachests$start(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random,
                                  BoundingBox box, ChunkPos chunk, CallbackInfo ci) {
        LocalWoodChests.startStructure(LocalWoodChests.structureId(level, getStructure()));
        net.vg.extrachests.util.StructureVehicles.setChunk(chunk.getMinBlockX() >> 4, chunk.getMinBlockZ() >> 4);
    }

    @Inject(method = "placeInChunk", at = @At("RETURN"))
    private void extrachests$end(CallbackInfo ci) {
        LocalWoodChests.endStructure();
    }
}

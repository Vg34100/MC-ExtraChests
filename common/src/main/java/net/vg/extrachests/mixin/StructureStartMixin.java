package net.vg.extrachests.mixin;

import net.vg.extrachests.util.LocalWoodChests;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Marks the thread while a structure places its pieces, so only structures get local wood chests. */
@Mixin(StructureStart.class)
public abstract class StructureStartMixin {
    @Inject(method = "placeInChunk", at = @At("HEAD"))
    private void extrachests$start(CallbackInfo ci) {
        LocalWoodChests.startStructure();
    }

    @Inject(method = "placeInChunk", at = @At("RETURN"))
    private void extrachests$end(CallbackInfo ci) {
        LocalWoodChests.endStructure();
    }
}

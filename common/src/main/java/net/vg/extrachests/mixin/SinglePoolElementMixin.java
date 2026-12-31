package net.vg.extrachests.mixin;

import com.mojang.datafixers.util.Either;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.vg.extrachests.util.StructureVehicles;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Remembers which jigsaw template (village house, ...) is being placed, so fisher cottages can get a dock boat. */
@Mixin(SinglePoolElement.class)
public abstract class SinglePoolElementMixin {
    @Shadow @Final protected Either<?, ?> template;

    @Inject(method = "place", at = @At("HEAD"))
    private void extrachests$startTemplate(CallbackInfoReturnable<Boolean> cir) {
        StructureVehicles.startTemplate(template.left().map(String::valueOf).orElse(null));
    }

    @Inject(method = "place", at = @At("RETURN"))
    private void extrachests$endTemplate(CallbackInfoReturnable<Boolean> cir) {
        StructureVehicles.endTemplate();
    }
}

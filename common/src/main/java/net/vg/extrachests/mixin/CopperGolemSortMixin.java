package net.vg.extrachests.mixin;

import net.minecraft.world.Container;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.TransportItemsBetweenContainers;
import net.vg.extrachests.util.GolemSorting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Copper golems carrying something made of one wood (logs, planks, saplings, boats, ...) put it in
 * that wood's chest, and skip other woods' chests from this mod. 26.1+ only (copper golems).
 */
@Mixin(TransportItemsBetweenContainers.class)
public abstract class CopperGolemSortMixin {
    @Inject(method = "matchesLeavingItemsRequirement", at = @At("HEAD"), cancellable = true)
    private static void extrachests$sortByWood(PathfinderMob mob, Container container, CallbackInfoReturnable<Boolean> cir) {
        Boolean decision = GolemSorting.leaveItems(mob, container);
        if (decision != null) cir.setReturnValue(decision);
    }
}

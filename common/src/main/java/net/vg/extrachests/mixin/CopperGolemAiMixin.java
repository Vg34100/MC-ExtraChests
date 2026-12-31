package net.vg.extrachests.mixin;

import net.minecraft.world.entity.animal.golem.CopperGolemAi;
import net.minecraft.world.level.block.state.BlockState;
import net.vg.extrachests.util.ChestFeel;
import net.vg.extrachests.config.ExtraChestsConfig;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Predicate;

/** Copper golems only drop items into minecraft:chest / trapped_chest; let them use every wood's chests. */
@Mixin(CopperGolemAi.class)
public abstract class CopperGolemAiMixin {
    @Shadow @Final @Mutable
    private static Predicate<BlockState> TRANSPORT_ITEM_DESTINATION_BLOCK;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void extrachests$woodChests(CallbackInfo ci) {
        Predicate<BlockState> vanilla = TRANSPORT_ITEM_DESTINATION_BLOCK;
        TRANSPORT_ITEM_DESTINATION_BLOCK = state -> vanilla.test(state)
                || (ChestFeel.woodOf(state) != null && ExtraChestsConfig.get(ExtraChestsConfig.COPPER_GOLEMS));
    }
}

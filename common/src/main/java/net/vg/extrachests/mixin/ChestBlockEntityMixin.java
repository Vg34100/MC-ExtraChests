package net.vg.extrachests.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.vg.extrachests.util.ChestFeel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds the wood's lid sound next to vanilla's chest open/close sound. */
@Mixin(ChestBlockEntity.class)
public abstract class ChestBlockEntityMixin {
    @Inject(method = "playSound", at = @At("HEAD"))
    private static void extrachests$woodLid(Level level, BlockPos pos, BlockState state, SoundEvent sound, CallbackInfo ci) {
        ChestFeel.playLidLayer(level, pos, state, sound);
    }
}

package net.vg.extrachests.mixin;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.vg.extrachests.Extrachests;
import net.vg.extrachests.util.ChestFeel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Lid sounds for this mod's chest boats, rafts and minecarts (their container is the entity). */
@Mixin(ChestMenu.class)
public abstract class ChestMenuMixin {
    @Shadow @Final private Container container;

    private static boolean extrachests$ours(Container container) {
        return container instanceof Entity entity
                && Extrachests.MOD_ID.equals(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getNamespace());
    }

    @Inject(method = "<init>(Lnet/minecraft/world/inventory/MenuType;ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/Container;I)V",
            at = @At("TAIL"))
    private void extrachests$open(MenuType<?> type, int id, Inventory inventory, Container container, int rows, CallbackInfo ci) {
        if (extrachests$ours(container)) ChestFeel.vehicleLid((Entity) container, true);
    }

    @Inject(method = "removed", at = @At("TAIL"))
    private void extrachests$close(Player player, CallbackInfo ci) {
        if (extrachests$ours(container)) ChestFeel.vehicleLid((Entity) container, false);
    }
}

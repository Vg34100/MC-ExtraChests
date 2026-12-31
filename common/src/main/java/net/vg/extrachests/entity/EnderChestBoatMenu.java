package net.vg.extrachests.entity;

import net.minecraft.network.chat.Component;
import net.minecraft.stats.Stats;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.PlayerEnderChestContainer;

/** Opens the player's own ender chest inventory from an ender chest boat (server side). */
public final class EnderChestBoatMenu {
    private static final Component TITLE = Component.translatable("container.enderchest");

    public static void open(Player player, Entity boat) {
        PlayerEnderChestContainer container = player.getEnderChestInventory();
        if (container == null) return;
        // No ender chest block is involved; drop any stale block link.
        container.setActiveChest(null);
        player.openMenu(new SimpleMenuProvider((id, inventory, p) ->
                new ChestMenu(MenuType.GENERIC_9x3, id, inventory, container, 3) {
                    @Override
                    public boolean stillValid(Player viewer) {
                        return super.stillValid(viewer) && !boat.isRemoved()
                                && viewer.position().closerThan(boat.position(), 8.0D);
                    }

                    @Override
                    public void removed(Player viewer) {
                        super.removed(viewer);
                        net.vg.extrachests.util.ChestFeel.vehicleLid(boat, false);
                    }
                }, TITLE));
        net.vg.extrachests.util.ChestFeel.vehicleLid(boat, true);
        player.awardStat(Stats.OPEN_ENDERCHEST);
    }

    private EnderChestBoatMenu() {}
}

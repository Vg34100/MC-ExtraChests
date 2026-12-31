package net.vg.extrachests.util;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Advancements whose condition vanilla triggers can't express. */
public final class ModAdvancements {
    private ModAdvancements() {}

    /** "Local Goods": the first look into a wood chest a structure (or dungeon) filled with loot. */
    public static void openedStructureChest(Player player, boolean hadLootTable) {
        if (hadLootTable) award(player, "adventure/local_goods", "opened");
    }

    private static void award(Player player, String path, String criterion) {
        if (!(player instanceof ServerPlayer serverPlayer) || !(serverPlayer.level() instanceof ServerLevel level)) return;
        var advancement = level.getServer().getAdvancements().get(Identifier.of(path));
        if (advancement != null) serverPlayer.getAdvancements().award(advancement, criterion);
    }
}

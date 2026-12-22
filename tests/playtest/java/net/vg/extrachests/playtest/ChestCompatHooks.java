package net.vg.extrachests.playtest;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.vg.playtest.Playtest;

/** Chests used as vanilla ingredients, and piglins guarding them (test only, never shipped). */
public final class ChestCompatHooks {
    private ChestCompatHooks() {}

    private static volatile String crafted = "";

    private static String id(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }

    private static Item item(String id) {
        return BuiltInRegistries.ITEM.stream().filter(i -> id(i).equals(id)).findFirst().orElse(null);
    }

    /** "yes|no": whether any piglin near the player is angry at someone. */
    public static boolean piglinsAngry(Minecraft mc, String args) {
        ServerPlayer player = mc.getSingleplayerServer().getPlayerList().getPlayers().get(0);
        var piglins = player.level().getEntitiesOfClass(Piglin.class, new AABB(player.blockPosition()).inflate(16));
        long angry = piglins.stream().filter(p -> p.getBrain().hasMemoryValue(MemoryModuleType.ANGRY_AT)).count();
        Playtest.note("piglins " + piglins.size() + ", angry " + angry);
        return (angry > 0) == args.trim().equals("yes");
    }
}

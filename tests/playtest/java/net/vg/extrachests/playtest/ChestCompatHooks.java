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

    /** "result a b c d e f g h i" ('-' = empty): fill the open crafting table grid, read the result slot. */
    public static void craft(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        crafted = "";
        if (item(a[0]) == null) {
            crafted = "skip";
            Playtest.note("craft: " + a[0] + " does not exist on this version, skipped");
            return;
        }
        AbstractContainerMenu menu = player.containerMenu;
        if (!(menu instanceof CraftingMenu)) {
            Playtest.note("craft: no crafting menu open, have " + menu.getClass().getName());
            return;
        }
        for (int i = 0; i < 9; i++) {
            Item in = a[i + 1].equals("-") ? null : item(a[i + 1]);
            menu.getSlot(i + 1).set(in == null ? ItemStack.EMPTY : new ItemStack(in));
        }
        menu.slotsChanged(menu.getSlot(1).container);
        crafted = id(menu.getSlot(0).getItem().getItem());
        Playtest.note("craft: grid " + String.join(" ", java.util.Arrays.copyOfRange(a, 1, 10)) + " -> " + crafted);
    }

    /** "item|item": the last craft produced one of those items (or was skipped on a version without it). */
    public static boolean crafted(Minecraft mc, String args) {
        return crafted.equals("skip") || java.util.List.of(args.trim().split("\\|")).contains(crafted);
    }

    /** "x y z": the player breaks the block there, through the normal survival break path. */
    public static void breakBlock(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        BlockPos pos = new BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]));
        boolean broken = player.gameMode.destroyBlock(pos);
        Playtest.note("break " + args.trim() + " -> " + broken);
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

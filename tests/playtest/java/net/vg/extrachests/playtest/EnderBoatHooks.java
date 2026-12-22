package net.vg.extrachests.playtest;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.vg.playtest.Playtest;

/** Ender chest boat checks (test only, never shipped). */
public final class EnderBoatHooks {
    private EnderBoatHooks() {}

    private static String id(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    private static String menuName(AbstractContainerMenu menu) {
        return menu == null ? "null" : menu.getClass().getName();
    }

    /** "item": the client's open chest menu (first 27 slots) holds that item. */
    public static boolean menuHas(Minecraft mc, String args) {
        String want = args.trim();
        AbstractContainerMenu menu = mc.player.containerMenu;
        if (!(menu instanceof ChestMenu chest)) {
            Playtest.note("menuHas: open menu is " + menuName(menu));
            return false;
        }
        for (int i = 0; i < 27; i++) {
            ItemStack stack = chest.getSlot(i).getItem();
            if (!stack.isEmpty() && id(stack).equals(want)) {
                Playtest.note("menuHas: slot " + i + " = " + want + " x" + stack.getCount()
                        + " screen=" + (Playtest.screen(mc) == null ? "none" : Playtest.screen(mc).getTitle().getString()));
                return true;
            }
        }
        Playtest.note("menuHas: " + want + " not in open chest menu");
        return false;
    }

    /** "entity-type": the client player rides an entity of that type. */
    public static boolean riding(Minecraft mc, String args) {
        Entity vehicle = mc.player.getVehicle();
        String seen = vehicle == null ? "none" : BuiltInRegistries.ENTITY_TYPE.getKey(vehicle.getType()).toString();
        Playtest.note("riding: " + seen);
        return seen.equals(args.trim());
    }

    /** "entity-type": at least one such entity exists on the server. */
    public static boolean exists(Minecraft mc, String args) {
        MinecraftServer server = mc.getSingleplayerServer();
        int n = 0;
        for (Entity e : server.overworld().getAllEntities()) {
            if (BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString().equals(args.trim())) n++;
        }
        Playtest.note("exists " + args.trim() + ": " + n);
        return n > 0;
    }

    /** "item": dropped item entities are exactly that one item (no stored contents spilled). */
    public static boolean onlyDrop(Minecraft mc, String args) {
        MinecraftServer server = mc.getSingleplayerServer();
        StringBuilder all = new StringBuilder();
        boolean found = false;
        boolean other = false;
        for (Entity e : server.overworld().getAllEntities()) {
            if (e instanceof ItemEntity item) {
                String id = id(item.getItem());
                all.append(id).append(" x").append(item.getItem().getCount()).append("; ");
                if (id.equals(args.trim())) found = true;
                else other = true;
            }
        }
        Playtest.note("drops: " + all);
        return found && !other;
    }

    /** "item": the server player's ender chest inventory still holds that item. */
    public static boolean enderHas(Minecraft mc, String args) {
        ServerPlayer player = mc.getSingleplayerServer().getPlayerList().getPlayers().get(0);
        for (int i = 0; i < player.getEnderChestInventory().getContainerSize(); i++) {
            if (id(player.getEnderChestInventory().getItem(i)).equals(args.trim())) return true;
        }
        Playtest.note("enderHas: " + args.trim() + " missing");
        return false;
    }

}

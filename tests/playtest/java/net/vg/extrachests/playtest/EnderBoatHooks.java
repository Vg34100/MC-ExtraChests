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

    /** Shift-click hotbar slot 0 into the open 3-row chest menu (the real ender chest block's menu). */
    public static void stash(ServerPlayer player, String args) {
        AbstractContainerMenu menu = player.containerMenu;
        if (!(menu instanceof ChestMenu)) {
            Playtest.note("stash: no chest menu open, have " + menuName(menu));
            return;
        }
        menu.quickMoveStack(player, 54);
        menu.broadcastChanges();
        Playtest.note("stash: ender inventory slot0 = " + id(player.getEnderChestInventory().getItem(0))
                + " x" + player.getEnderChestInventory().getItem(0).getCount());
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

    /** "item-path": switch the open creative screen to Tools and scroll to that item (reflection, dev names). */
    public static void creativeTools(Minecraft mc, String args) {
        try {
            Object screen = Playtest.screen(mc);
            Object tools = null;
            for (net.minecraft.world.item.CreativeModeTab tab : BuiltInRegistries.CREATIVE_MODE_TAB) {
                if (BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab).getPath().equals("tools_and_utilities")) tools = tab;
            }
            java.lang.reflect.Method select = null;
            for (java.lang.reflect.Method m : screen.getClass().getDeclaredMethods()) {
                if (m.getName().equals("selectTab") && m.getParameterCount() == 1) select = m;
            }
            select.setAccessible(true);
            select.invoke(screen, tools);
            Object menu = screen.getClass().getMethod("getMenu").invoke(screen);
            java.util.List<?> items = (java.util.List<?>) menu.getClass().getField("items").get(menu);
            int index = -1;
            for (int i = 0; i < items.size(); i++) {
                ItemStack stack = (ItemStack) items.get(i);
                if (BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().equals(args.trim())) { index = i; break; }
            }
            int rows = (items.size() + 8) / 9;
            float scroll = Math.max(0F, Math.min(1F, (index / 9) / (float) Math.max(1, rows - 5)));
            java.lang.reflect.Field offs = screen.getClass().getDeclaredField("scrollOffs");
            offs.setAccessible(true);
            offs.setFloat(screen, scroll);
            for (java.lang.reflect.Method m : menu.getClass().getDeclaredMethods()) {
                if (m.getName().equals("scrollTo") && m.getParameterCount() == 1) {
                    m.setAccessible(true);
                    m.invoke(menu, scroll);
                }
            }
            Playtest.note("creative tools: " + args.trim() + " at index " + index + " of " + items.size() + ", scroll " + scroll);
        } catch (Throwable t) {
            Playtest.note("creative tools failed: " + t);
        }
    }
}

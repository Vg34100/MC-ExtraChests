package net.vg.extrachests.playtest;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.vg.playtest.Playtest;

/** Chest minecart checks (test only, never shipped). */
public final class MinecartHooks {
    private MinecartHooks() {}

    private static String id(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    private static ServerLevel level(Minecraft mc) {
        return mc.getSingleplayerServer().overworld();
    }

    private static BlockPos pos(String[] a, int from) {
        return new BlockPos(Integer.parseInt(a[from]), Integer.parseInt(a[from + 1]), Integer.parseInt(a[from + 2]));
    }

    /** Entities of that type within 1.5 blocks of the block centre x y z. */
    private static List<Entity> near(ServerLevel level, String type, BlockPos pos) {
        return level.getEntities((Entity) null, new AABB(pos).inflate(1.5D),
                e -> BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString().equals(type));
    }

    private static String contents(Container container) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (!stack.isEmpty()) out.append(id(stack)).append(" x").append(stack.getCount()).append("; ");
        }
        return out.length() == 0 ? "empty" : out.toString();
    }

    /** "type x y z": exactly one such entity near that block. */
    public static boolean existsNear(Minecraft mc, String args) {
        String[] a = args.trim().split("\\s+");
        int n = near(level(mc), a[0], pos(a, 1)).size();
        Playtest.note("existsNear " + args.trim() + ": " + n);
        return n == 1;
    }

    /** "type x y z yes|no": that entity is (not) a Container, i.e. hoppers can (not) use it. */
    public static boolean isContainer(Minecraft mc, String args) {
        String[] a = args.trim().split("\\s+");
        List<Entity> found = near(level(mc), a[0], pos(a, 1));
        if (found.isEmpty()) return false;
        boolean container = found.get(0) instanceof Container;
        Playtest.note("isContainer " + a[0] + ": " + container + " (" + found.get(0).getClass().getName() + ")");
        return container == a[4].equals("yes");
    }

    /** "type x y z item": the cart near x y z holds that item. */
    public static boolean cartHas(Minecraft mc, String args) {
        String[] a = args.trim().split("\\s+");
        List<Entity> found = near(level(mc), a[0], pos(a, 1));
        if (found.isEmpty() || !(found.get(0) instanceof Container cart)) {
            Playtest.note("cartHas: no container cart " + a[0]);
            return false;
        }
        Playtest.note("cartHas " + a[0] + ": " + contents(cart));
        return contents(cart).contains(a[4] + " ");
    }

    /** "type x y z item count": put items into the cart near x y z (server side). */
    public static void putInCart(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        List<Entity> found = near((ServerLevel) player.level(), a[0], pos(a, 1));
        if (found.isEmpty() || !(found.get(0) instanceof Container cart)) {
            Playtest.note("putInCart: no container cart " + a[0]);
            return;
        }
        Item item = BuiltInRegistries.ITEM.stream()
                .filter(i -> BuiltInRegistries.ITEM.getKey(i).toString().equals(a[4])).findFirst().orElseThrow();
        cart.setItem(4, new ItemStack(item, Integer.parseInt(a[5])));
        Playtest.note("putInCart " + a[0] + ": " + contents(cart));
    }

    /** "x y z item|empty": the block container (hopper) at x y z holds that item, or nothing. */
    public static boolean blockHas(Minecraft mc, String args) {
        String[] a = args.trim().split("\\s+");
        // The level refuses block entity lookups off the server thread; the chunk does not.
        BlockPos at = pos(a, 0);
        if (!(level(mc).getChunkAt(at).getBlockEntity(at) instanceof Container container)) {
            Playtest.note("blockHas: no container at " + args.trim());
            return false;
        }
        String seen = contents(container);
        Playtest.note("blockHas " + args.trim() + ": " + seen);
        return a[3].equals("empty") ? seen.equals("empty") : seen.contains(a[3] + " ");
    }

    /** "item item ...": the dropped item entities are exactly these items (any counts). */
    public static boolean drops(Minecraft mc, String args) {
        java.util.Set<String> want = new java.util.TreeSet<>(List.of(args.trim().split("\\s+")));
        java.util.Set<String> seen = new java.util.TreeSet<>();
        StringBuilder all = new StringBuilder();
        for (Entity e : level(mc).getAllEntities()) {
            if (e instanceof ItemEntity item) {
                seen.add(id(item.getItem()));
                all.append(id(item.getItem())).append(" x").append(item.getItem().getCount()).append("; ");
            }
        }
        Playtest.note("drops: " + all);
        return seen.equals(want);
    }
}

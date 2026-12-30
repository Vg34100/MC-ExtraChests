package net.vg.extrachests.playtest;

import java.util.Map;
import java.util.TreeMap;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.ComparatorBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.vg.playtest.Playtest;

/** Parity, feel and local-wood structure checks (test only, never shipped). 26.x API. */
public final class FeelHooks {
    private FeelHooks() {}

    private static ServerLevel level(Minecraft mc) {
        return mc.getSingleplayerServer().overworld();
    }

    private static BlockPos pos(String[] a, int from) {
        return new BlockPos(Integer.parseInt(a[from]), Integer.parseInt(a[from + 1]), Integer.parseInt(a[from + 2]));
    }

    /** The level refuses block lookups off the server thread; the chunk does not. */
    private static BlockState state(Minecraft mc, BlockPos at) {
        return level(mc).getChunkAt(at).getBlockState(at);
    }

    private static BlockEntity blockEntity(Minecraft mc, BlockPos at) {
        return level(mc).getChunkAt(at).getBlockEntity(at);
    }

    private static String blockId(BlockState state) {
        return BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
    }

    private static String soundName(SoundType type) {
        if (type == SoundType.WOOD) return "wood";
        if (type == SoundType.BAMBOO_WOOD) return "bamboo_wood";
        if (type == SoundType.CHERRY_WOOD) return "cherry_wood";
        if (type == SoundType.NETHER_WOOD) return "nether_wood";
        if (type == SoundType.STONE) return "stone";
        return "other";
    }

    /** "x y z hardness sound": the block there has that hardness and sound set (wood, bamboo_wood, ...). */
    public static boolean props(Minecraft mc, String args) {
        String[] a = args.trim().split("\\s+");
        BlockPos at = pos(a, 0);
        BlockState s = state(mc, at);
        float hardness = s.getDestroySpeed(level(mc), at);
        String sound = soundName(s.getSoundType());
        Playtest.note("props " + blockId(s) + ": hardness " + hardness + ", sound " + sound
                + ", map colour " + s.getMapColor(level(mc), at).id + ", burns in lava " + s.ignitedByLava());
        return Math.abs(hardness - Float.parseFloat(a[3])) < 0.01F && sound.equals(a[4]);
    }

    /** "x y z N": the comparator there outputs N. */
    public static boolean comparator(Minecraft mc, String args) {
        String[] a = args.trim().split("\\s+");
        BlockPos at = pos(a, 0);
        if (!(blockEntity(mc, at) instanceof ComparatorBlockEntity c)) {
            Playtest.note("comparator: none at " + at.toShortString());
            return false;
        }
        Playtest.note("comparator " + at.toShortString() + " -> " + c.getOutputSignal());
        return c.getOutputSignal() == Integer.parseInt(a[3]);
    }

    /** "x1 x2 y z N": every comparator at x1..x2 (step 2) in that row outputs N; the chest is just north of each. */
    public static boolean comparatorRow(Minecraft mc, String args) {
        String[] a = args.trim().split("\\s+");
        int x1 = Integer.parseInt(a[0]), x2 = Integer.parseInt(a[1]), y = Integer.parseInt(a[2]), z = Integer.parseInt(a[3]);
        int want = Integer.parseInt(a[4]);
        boolean ok = true;
        StringBuilder log = new StringBuilder();
        for (int x = x1; x <= x2; x += 2) {
            BlockPos at = new BlockPos(x, y, z);
            BlockPos chest = new BlockPos(x, y, z - 1);
            int out = blockEntity(mc, at) instanceof ComparatorBlockEntity c ? c.getOutputSignal() : -1;
            log.append(blockId(state(mc, chest))).append('=').append(out).append("; ");
            if (out != want) ok = false;
        }
        Playtest.note("comparator row: " + log);
        return ok;
    }

    /** "x y z yes|no": the redstone lamp there is lit (or not). */
    public static boolean lampLit(Minecraft mc, String args) {
        String[] a = args.trim().split("\\s+");
        BlockState s = state(mc, pos(a, 0));
        boolean lit = s.hasProperty(RedstoneLampBlock.LIT) && s.getValue(RedstoneLampBlock.LIT);
        Playtest.note("lamp " + a[0] + " " + a[1] + " " + a[2] + " lit: " + lit);
        return lit == a[3].equals("yes");
    }

    /** "x y z yes|no": the furnace there is burning (or not). */
    public static boolean furnaceLit(Minecraft mc, String args) {
        String[] a = args.trim().split("\\s+");
        BlockPos at = pos(a, 0);
        BlockState s = state(mc, at);
        boolean lit = s.hasProperty(AbstractFurnaceBlock.LIT) && s.getValue(AbstractFurnaceBlock.LIT);
        String burn = "?";
        BlockEntity be = blockEntity(mc, at);
        if (be != null) {
            for (String name : new String[]{"litTotalTime", "litDuration"}) {
                try {
                    var f = net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity.class.getDeclaredField(name);
                    f.setAccessible(true);
                    burn = String.valueOf(f.get(be));
                    break;
                } catch (ReflectiveOperationException ignored) {
                }
            }
        }
        Playtest.note("furnace lit: " + lit + ", fuel burn time " + burn);
        return lit == a[3].equals("yes");
    }

    /** "x y z ticks": the furnace there got a fuel item worth that many ticks. */
    public static boolean furnaceBurnTime(Minecraft mc, String args) {
        String[] a = args.trim().split("\\s+");
        BlockEntity be = blockEntity(mc, pos(a, 0));
        // litTotalTime from 1.21.2, litDuration before.
        for (String name : new String[]{"litTotalTime", "litDuration"}) {
            try {
                var f = net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity.class.getDeclaredField(name);
                f.setAccessible(true);
                int total = ((Number) f.get(be)).intValue();
                Playtest.note("furnace burn time " + total);
                return total == Integer.parseInt(a[3]);
            } catch (ReflectiveOperationException ignored) {
            }
        }
        Playtest.note("furnace burn time unreadable");
        return false;
    }

    // ---- structures -------------------------------------------------------------------------

    private static final Map<String, Integer> found = new TreeMap<>();
    private static final Map<String, String> loot = new TreeMap<>();
    private static volatile BlockPos firstMod;
    private static volatile BlockPos firstAny;
    private static volatile BlockPos shown;
    private static final java.util.List<BlockPos> modChests = new java.util.concurrent.CopyOnWriteArrayList<>();
    private static final java.util.List<BlockPos> anyChests = new java.util.concurrent.CopyOnWriteArrayList<>();

    /** "x1 z1 x2 z2 [y1 y2]": server side, count the chest blocks in that area (y -64..40 by default) and keep their loot tables. */
    public static void scanChests(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        int x1 = Integer.parseInt(a[0]), z1 = Integer.parseInt(a[1]), x2 = Integer.parseInt(a[2]), z2 = Integer.parseInt(a[3]);
        int y1 = a.length > 5 ? Integer.parseInt(a[4]) : -64, y2 = a.length > 5 ? Integer.parseInt(a[5]) : 40;
        ServerLevel level = (ServerLevel) player.level();
        found.clear();
        loot.clear();
        firstMod = null;
        firstAny = null;
        shown = null;
        modChests.clear();
        anyChests.clear();
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int x = x1; x <= x2; x++) for (int z = z1; z <= z2; z++) for (int y = y1; y <= y2; y++) {
            at.set(x, y, z);
            BlockState s = level.getBlockState(at);
            if (!(s.getBlock() instanceof ChestBlock)) continue;
            String id = blockId(s);
            // optional 7th arg: only chests whose loot table contains it (skips natural structures nearby)
            if (a.length > 6 && !(level.getBlockEntity(at) instanceof ChestBlockEntity c && String.valueOf(lootTable(c)).contains(a[6]))) continue;
            found.merge(id, 1, Integer::sum);
            if (level.getBlockEntity(at) instanceof ChestBlockEntity chest) {
                loot.put(at.toShortString(), id + " loot " + lootTable(chest));
            }
            if (id.startsWith("extrachests:") && firstMod == null) firstMod = at.immutable();
            if (firstAny == null) firstAny = at.immutable();
            (id.startsWith("extrachests:") ? modChests : anyChests).add(at.immutable());
        }
        Playtest.note("chests in " + args.trim() + ": " + found);
        loot.forEach((p, l) -> Playtest.note("  " + p + " " + l));
    }

    /** The unopened loot table (a key on 1.21+, a location on 1.20.1); read by field so every version compiles. */
    private static Object lootTable(ChestBlockEntity chest) {
        try {
            var f = net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity.class.getDeclaredField("lootTable");
            f.setAccessible(true);
            return f.get(chest);
        } catch (ReflectiveOperationException e) {
            return "unreadable " + e;
        }
    }

    /** "ID": the last scan found that chest block and no vanilla minecraft:chest. */
    public static boolean chestsAre(Minecraft mc, String args) {
        String want = args.trim();
        boolean ok = found.getOrDefault(want, 0) > 0 && !found.containsKey("minecraft:chest");
        Playtest.note("chestsAre " + want + ": " + found);
        return ok;
    }

    /** "": the last scan found only vanilla minecraft:chest blocks (biomes without a local wood). */
    public static boolean chestsVanilla(Minecraft mc, String args) {
        boolean ok = found.getOrDefault("minecraft:chest", 0) > 0
                && found.keySet().stream().noneMatch(id -> id.startsWith("extrachests:"));
        Playtest.note("chestsVanilla: " + found);
        return ok;
    }

    /** Every chest the last scan found still has a vanilla loot table. */
    public static boolean lootIntact(Minecraft mc, String args) {
        // "decor": the structure also has vanilla's empty decoration chests (mansion storage rooms), so chests
        // without a loot table are fine as long as some chest kept its loot.
        boolean decor = args.trim().equals("decor");
        java.util.List<String> tables = loot.values().stream().filter(l -> !decor || !l.endsWith(" loot null")).toList();
        boolean ok = !tables.isEmpty() && tables.stream().allMatch(l -> l.contains("minecraft:chests/"));
        Playtest.note("loot intact: " + ok);
        return ok;
    }

    /** "": stand where the camera sees a scanned chest (mod chests first), in front of it if possible. */
    public static void standAtChest(ServerPlayer player, String args) { // playtest-allow: setup: camera placement next to a generated chest
        ServerLevel level = (ServerLevel) player.level();
        java.util.List<BlockPos> chests = new java.util.ArrayList<>(modChests);
        chests.addAll(anyChests);
        for (BlockPos c : chests) {
            BlockState cs = level.getBlockState(c);
            net.minecraft.core.Direction front = cs.hasProperty(ChestBlock.FACING) ? cs.getValue(ChestBlock.FACING) : net.minecraft.core.Direction.SOUTH;
            java.util.List<BlockPos> spots = new java.util.ArrayList<>();
            for (int d = 2; d <= 3; d++) for (int up = 0; up <= 1; up++) spots.add(c.relative(front, d).above(up));
            for (int d = 2; d <= 3; d++) for (net.minecraft.core.Direction side : net.minecraft.core.Direction.Plane.HORIZONTAL)
                for (int up = 0; up <= 1; up++) spots.add(c.relative(side, d).above(up));
            for (BlockPos feet : spots) {
                if (!level.getBlockState(feet).getCollisionShape(level, feet).isEmpty()
                        || !level.getBlockState(feet.above()).getCollisionShape(level, feet.above()).isEmpty()
                        || level.getBlockState(feet.below()).getCollisionShape(level, feet.below()).isEmpty()) continue;
                if (!clearView(level, feet.getX() + 0.5, feet.getY() + 1.62, feet.getZ() + 0.5, c)) continue;
                player.connection.teleport(feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5, 0, 30);
                shown = c;
                Playtest.note("standing at " + feet.toShortString() + " by chest " + c.toShortString());
                return;
            }
        }
        BlockPos c = firstMod != null ? firstMod : firstAny;
        if (c == null) {
            Playtest.note("standAtChest: no chest found");
            return;
        }
        shown = c;
        player.connection.teleport(c.getX() + 0.5, c.getY() + 1, c.getZ() + 0.5, 0, 60);
        Playtest.note("standing on chest " + c.toShortString());
    }

    /** Nothing solid between the eye and the chest's middle. */
    private static boolean clearView(ServerLevel level, double x, double y, double z, BlockPos chest) {
        double tx = chest.getX() + 0.5, ty = chest.getY() + 0.5, tz = chest.getZ() + 0.5;
        int steps = 40;
        for (int i = 1; i < steps; i++) {
            double f = i / (double) steps;
            BlockPos at = BlockPos.containing(x + (tx - x) * f, y + (ty - y) * f, z + (tz - z) * f);
            if (at.equals(chest)) return true;
            if (!level.getBlockState(at).getCollisionShape(level, at).isEmpty()) return false;
        }
        return true;
    }

    /** "": the middle of the first mod chest the last scan found (for aim). */
    public static double[] chestCenter(Minecraft mc, String args) {
        BlockPos c = shown != null ? shown : firstMod != null ? firstMod : firstAny;
        return c == null ? null : new double[]{c.getX() + 0.5, c.getY() + 0.4, c.getZ() + 0.5};
    }
}

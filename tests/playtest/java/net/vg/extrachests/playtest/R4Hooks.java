package net.vg.extrachests.playtest;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.vg.playtest.Playtest;

/** Round 4 checks: config file, recipes, structure vehicles, advancements, golem sorting (test only, never shipped). */
public final class R4Hooks {
    private R4Hooks() {}

    private static ServerLevel level(Minecraft mc) {
        return mc.getSingleplayerServer().overworld();
    }

    private static ServerPlayer player(Minecraft mc) {
        return mc.getSingleplayerServer().getPlayerList().getPlayers().get(0);
    }

    /** client ...#openConfig : opens the settings screen (stand-in for ModMenu / the mod list Config button). */
    public static void openConfig(Minecraft mc, String args) { // playtest-allow: setup: opens the screen under test
        Playtest.setScreen(mc, new net.vg.extrachests.client.ExtraChestsSettingsScreen(null));
    }

    /** client ...#subtitles : turn subtitles on, like the Music & Sounds screen does. */
    public static void subtitles(Minecraft mc, String args) { // playtest-allow: setup: video option for the subtitle screenshot
        mc.options.showSubtitles().set(true);
    }

    /** "key value": config/extrachests.properties has the line key=value. */
    public static boolean configHas(Minecraft mc, String args) {
        String[] a = args.trim().split("\\s+");
        try {
            Path file = mc.gameDirectory.toPath().resolve("config/extrachests.properties");
            boolean ok = Files.readAllLines(file).stream().anyMatch(l -> l.strip().equals(a[0] + "=" + a[1]));
            Playtest.note("config " + a[0] + "=" + a[1] + ": " + ok);
            return ok;
        } catch (Exception e) {
            Playtest.note("config unreadable: " + e);
            return false;
        }
    }

    /** "key value": setup: write key=value into the config file before a /reload. */
    public static void configSet(Minecraft mc, String args) { // playtest-allow: setup: pack maker edits the config file
        String[] a = args.trim().split("\\s+");
        if (a.length < 2) a = new String[]{a[0], ""};
        try {
            Path file = mc.gameDirectory.toPath().resolve("config/extrachests.properties");
            java.util.List<String> lines = new java.util.ArrayList<>(Files.readAllLines(file));
            boolean found = false;
            for (int i = 0; i < lines.size(); i++) {
                if (lines.get(i).startsWith(a[0] + "=")) { lines.set(i, a[0] + "=" + a[1]); found = true; }
            }
            if (!found) lines.add(a[0] + "=" + a[1]);
            Files.write(file, lines);
            Playtest.note("config set " + a[0] + "=" + a[1]);
        } catch (Exception e) {
            Playtest.note("config write failed: " + e);
        }
    }

    /** "namespace:path yes|no": the server has that recipe. */
    public static boolean recipe(Minecraft mc, String args) {
        String[] a = args.trim().split("\\s+");
        var manager = mc.getSingleplayerServer().getRecipeManager();
        boolean has;
        //#if >=26.1
        has = manager.getRecipes().stream().anyMatch(h -> h.id().identifier().toString().equals(a[0]));
        //#elif >=1.21
        //has = manager.getRecipes().stream().anyMatch(h -> h.id().toString().equals(a[0]));
        //#else
        //has = manager.getRecipes().stream().anyMatch(r -> r.getId().toString().equals(a[0]));
        //#endif
        Playtest.note("recipe " + a[0] + ": " + has);
        return has == a[1].equals("yes");
    }

    /** "ID yes|no": the player has completed advancement ID. */
    public static boolean advancement(Minecraft mc, String args) {
        String[] a = args.trim().split("\\s+");
        ServerPlayer sp = player(mc);
        var server = mc.getSingleplayerServer();
        boolean done;
        //#if >=26.1
        var holder = server.getAdvancements().get(net.minecraft.resources.Identifier.parse(a[0]));
        done = holder != null && sp.getAdvancements().getOrStartProgress(holder).isDone();
        //#elif >=1.21
        //var holder = server.getAdvancements().get(net.minecraft.resources.ResourceLocation.parse(a[0]));
        //done = holder != null && sp.getAdvancements().getOrStartProgress(holder).isDone();
        //#else
        //var adv = server.getAdvancements().getAdvancement(new net.minecraft.resources.ResourceLocation(a[0]));
        //done = adv != null && sp.getAdvancements().getOrStartProgress(adv).isDone();
        //#endif
        Playtest.note("advancement " + a[0] + " done: " + done);
        return done == a[1].equals("yes");
    }

    private static final Map<String, Integer> lastEntities = new TreeMap<>();

    /** "x1 z1 x2 z2 [contains]": count entities by type in that column area (all heights); logs them. */
    public static void scanEntities(ServerPlayer player, String args) {
        String[] a = args.trim().split("\\s+");
        int x1 = Integer.parseInt(a[0]), z1 = Integer.parseInt(a[1]), x2 = Integer.parseInt(a[2]), z2 = Integer.parseInt(a[3]);
        String filter = a.length > 4 ? a[4] : "";
        ServerLevel level = (ServerLevel) player.level();
        lastEntities.clear();
        for (Entity e : level.getEntities((Entity) null, new AABB(x1, -64, z1, x2, 320, z2), e -> true)) {
            String id = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString();
            if (!id.contains(filter)) continue;
            lastEntities.merge(id, 1, Integer::sum);
            Playtest.note("  entity " + id + " at " + e.blockPosition().toShortString());
        }
        Playtest.note("entities in " + args.trim() + ": " + lastEntities);
    }

    /** "ID [ID...]": the last entity scan found one of these, and no vanilla minecraft:chest_minecart. */
    public static boolean entitiesAre(Minecraft mc, String args) {
        boolean any = false;
        for (String id : args.trim().split("\\s+")) any |= lastEntities.getOrDefault(id, 0) > 0;
        boolean ok = any && !lastEntities.containsKey("minecraft:chest_minecart");
        Playtest.note("entitiesAre " + args.trim() + ": " + ok + " " + lastEntities);
        return ok;
    }

    /** "": every mod chest the last FeelHooks scan saw sits next to blocks of its own wood (shipwreck check). */
    public static boolean wreckMatches(Minecraft mc, String args) {
        ServerLevel level = level(mc);
        int checked = 0, matched = 0;
        BlockPos center = player(mc).blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-60, -40, -60), center.offset(60, 30, 60))) {
            BlockState state = level.getBlockState(pos);
            if (!(state.getBlock() instanceof ChestBlock)) continue;
            String id = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
            String wood = id.endsWith("_trapped_chest") ? id.substring(0, id.length() - 14) : id.endsWith("_chest") ? id.substring(0, id.length() - 6) : "";
            boolean vanilla = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace().equals("minecraft");
            String nearest = null;
            double best = Double.MAX_VALUE;
            for (BlockPos n : BlockPos.betweenClosed(pos.offset(-6, -4, -6), pos.offset(6, 4, 6))) {
                String p = BuiltInRegistries.BLOCK.getKey(level.getBlockState(n).getBlock()).getPath();
                if (p.endsWith("_chest")) continue;
                for (String part : new String[]{"_planks", "_log", "_wood", "_stairs", "_slab", "_fence", "_trapdoor", "_door"}) {
                    if (p.endsWith(part) && !p.contains("stone") && !p.contains("brick")) {
                        double d = n.distSqr(pos);
                        if (d < best) { best = d; nearest = p.replace("stripped_", "").substring(0, p.replace("stripped_", "").length() - part.length()); }
                    }
                }
            }
            checked++;
            boolean ok = vanilla ? "oak".equals(nearest) || nearest == null : wood.equals(nearest);
            if (ok) matched++;
            Playtest.note("  wreck chest " + pos.toShortString() + " " + BuiltInRegistries.BLOCK.getKey(state.getBlock()) + " nearest wood " + nearest + " ok " + ok);
        }
        Playtest.note("wreck chests " + matched + "/" + checked);
        return checked > 0 && matched == checked;
    }

    /** "x y z ID": an item entity of that item survived near x y z. */
    public static boolean itemNear(Minecraft mc, String args) {
        String[] a = args.trim().split("\\s+");
        BlockPos pos = new BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]));
        boolean ok = !level(mc).getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(3),
                e -> BuiltInRegistries.ITEM.getKey(e.getItem().getItem()).toString().equals(a[3])).isEmpty();
        Playtest.note("item " + a[3] + " near " + pos.toShortString() + ": " + ok);
        return ok;
    }

    /** "x y z ID": no item entity of that item is left near x y z (it burned). */
    public static boolean itemGone(Minecraft mc, String args) {
        return !itemNear(mc, args);
    }

    /** "x y z ID MIN": the chest at x y z holds at least MIN of item ID. */
    public static boolean chestHolds(Minecraft mc, String args) {
        String[] a = args.trim().split("\\s+");
        BlockPos pos = new BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]));
        int count = 0;
        if (level(mc).getBlockEntity(pos) instanceof Container c) {
            for (int i = 0; i < c.getContainerSize(); i++) {
                ItemStack s = c.getItem(i);
                if (BuiltInRegistries.ITEM.getKey(s.getItem()).toString().equals(a[3])) count += s.getCount();
            }
        }
        Playtest.note("chest " + pos.toShortString() + " holds " + count + " " + a[3]);
        return count >= Integer.parseInt(a[4]);
    }

    /** "x y z ID 1": the chest at x y z holds none of item ID. */
    public static boolean chestLacks(Minecraft mc, String args) {
        return !chestHolds(mc, args);
    }

    /** "x y z": setup: put a stack of items in the container at x y z (source chest for a golem). */
    public static void fill(ServerPlayer player, String args) { // playtest-allow: setup: stock the golem's source chest
        String[] a = args.trim().split("\\s+");
        BlockPos pos = new BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]));
        if (player.level().getBlockEntity(pos) instanceof Container c) {
            //#if >=26.1
            var item = BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse(a[3]));
            //#elif >=1.21
            //var item = BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(a[3]));
            //#else
            //var item = BuiltInRegistries.ITEM.get(new net.minecraft.resources.ResourceLocation(a[3]));
            //#endif
            c.setItem(Integer.parseInt(a[4]), new ItemStack(item, Integer.parseInt(a[5])));
            Playtest.note("filled " + pos.toShortString() + " slot " + a[4] + " with " + a[5] + " " + a[3]);
        }
    }
}

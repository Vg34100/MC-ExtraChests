package net.vg.extrachests.util;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.vg.extrachests.config.ExtraChestsConfig;
import net.vg.extrachests.registry.ModMinecartRegistries;

/** Chest vehicles placed by structures, swapped for this mod's wood versions. */
public final class StructureVehicles {
    private StructureVehicles() {}

    /** A new entity of this type at the old one's spot with its loot table and seed, or null if it can't be made. */
    public static Entity copyLoot(EntityType<?> type, ServerLevel level, Entity old) {
        Entity made = type.create(level, net.minecraft.world.entity.EntitySpawnReason.STRUCTURE);
        if (!(made instanceof ContainerEntity container) || !(old instanceof ContainerEntity source)) return null;
        made.setPos(old.getX(), old.getY(), old.getZ());
        made.setYRot(old.getYRot());
        container.setContainerLootTable(source.getContainerLootTable());
        container.setContainerLootTableSeed(source.getContainerLootTableSeed());
        return made;
    }

    /** Mineshaft chest minecart: the local wood's cart with the same loot, or the original. */
    public static Entity mineshaftCart(net.minecraft.world.level.WorldGenLevel level, Entity cart) {
        if (!ExtraChestsConfig.get(ExtraChestsConfig.MINESHAFT_CARTS)) return cart;
        if (!"minecraft:chest_minecart".equals(String.valueOf(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(cart.getType())))) return cart;
        WoodType wood = LocalWoodChests.woodAt(level, cart.blockPosition(), net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState());
        if (wood == null || !ModMinecartRegistries.chestEntities().containsKey(wood)) return cart;
        Entity made = copyLoot(ModMinecartRegistries.chestEntities().get(wood).get(), level.getLevel(), cart);
        return made == null ? cart : made;
    }

    private static final ThreadLocal<String> TEMPLATE = new ThreadLocal<>();
    private static final ThreadLocal<long[]> CHUNK = new ThreadLocal<>();

    /** Chunk the structure is being placed in (pieces are placed once per chunk they touch). */
    public static void setChunk(int x, int z) {
        CHUNK.set(new long[]{x, z});
    }

    /** Jigsaw template being placed (set by SinglePoolElementMixin). */
    public static void startTemplate(String id) {
        TEMPLATE.set(id);
    }

    public static void endTemplate() {
        TEMPLATE.remove();
    }

    /**
     * Fisher cottages (only the plains one has a chest, so this keys on the template): put a chest boat of the
     * village's wood with fisherman loot on open water near the cottage's barrel. Oak villages get none.
     */
    public static void dockBoat(net.minecraft.world.level.LevelReader reader,
                                java.util.List<net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo> infos) {
        if (!(reader instanceof net.minecraft.world.level.WorldGenLevel level)) return;
        if (!ExtraChestsConfig.get(ExtraChestsConfig.DOCK_BOATS)) return;
        String id = LocalWoodChests.structure();
        String template = TEMPLATE.get();
        if (id == null || !id.contains("village") || template == null || !template.contains("fisher")) return;
        net.minecraft.core.BlockPos chest = null;
        for (var info : infos) {
            if (info.state().is(net.minecraft.world.level.block.Blocks.BARREL)) { chest = info.pos(); break; }
        }
        if (chest == null) return;
        long[] at = CHUNK.get();
        if (at != null && ((chest.getX() >> 4) != at[0] || (chest.getZ() >> 4) != at[1])) return; // once, from the barrel's chunk
        long hash = chest.asLong() * 0x9E3779B97F4A7C15L;
        WoodType wood = LocalWoodChests.biomeWood(level, chest);
        if (wood == null) return;
        EntityType<?> type = null;
        for (var entry : net.vg.extrachests.registry.ModChestBoatRegistries.entities().entrySet()) {
            var key = entry.getKey();
            if (!key.ender && key.boatWood == wood && key.chestWood == wood) type = entry.getValue().get();
        }
        if (type == null) return;
        net.minecraft.core.BlockPos water = findWater(level, chest);
        if (water == null) return;
        Entity boat = type.create(level.getLevel(), net.minecraft.world.entity.EntitySpawnReason.STRUCTURE);
        if (!(boat instanceof ContainerEntity container)) return;
        boat.setPos(water.getX() + 0.5, water.getY() + 0.9, water.getZ() + 0.5);
        boat.setYRot((float) ((hash >>> 40) % 360));
        container.setContainerLootTable(fisherLoot());
        container.setContainerLootTableSeed(hash);
        level.addFreshEntity(boat);
    }

    @SuppressWarnings("unchecked")
    private static net.minecraft.resources.ResourceKey<net.minecraft.world.level.storage.loot.LootTable> fisherLoot() {
        return net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE,
                net.vg.extrachests.util.Identifier.of("minecraft", "chests/village/village_fisher"));
    }

    /** Open water within 12 blocks of the chest at the chest's height or up to 3 below, with air above. */
    private static net.minecraft.core.BlockPos findWater(net.minecraft.world.level.WorldGenLevel level, net.minecraft.core.BlockPos chest) {
        net.minecraft.core.BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (int dy = 0; dy >= -3; dy--) {
            for (int dx = -12; dx <= 12; dx++) {
                for (int dz = -12; dz <= 12; dz++) {
                    net.minecraft.core.BlockPos pos = chest.offset(dx, dy, dz);
                    if (!LocalWoodChests.writable(level, pos)) continue;
                    if (!level.getFluidState(pos).is(net.minecraft.tags.FluidTags.WATER) || !level.getFluidState(pos).isSource()) continue;
                    if (!level.getBlockState(pos.above()).isAir()) continue;
                    // A 3x3 patch of water so the boat isn't wedged against the shore.
                    boolean open = true;
                    for (int ox = -1; ox <= 1 && open; ox++)
                        for (int oz = -1; oz <= 1 && open; oz++)
                            open = LocalWoodChests.writable(level, pos.offset(ox, 0, oz))
                                    && level.getFluidState(pos.offset(ox, 0, oz)).is(net.minecraft.tags.FluidTags.WATER);
                    if (!open) continue;
                    double distance = pos.distSqr(chest);
                    if (distance < bestDistance) {
                        bestDistance = distance;
                        best = pos;
                    }
                }
            }
        }
        return best;
    }
}

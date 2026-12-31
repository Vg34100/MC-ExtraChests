package net.vg.extrachests.util;

import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.vg.extrachests.config.ExtraChestsConfig;
import net.vg.extrachests.registry.ModChestRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Structures built in a wooded biome get that biome's wood chest instead of the oak one: taiga and
 * snowy villages spruce, savanna villages acacia, jungle temples jungle, and so on. Only the block
 * changes; the loot table and its seed stay as vanilla set them. Applies only while a structure is
 * being generated (world generation or /place structure), not to structure blocks.
 */
public final class LocalWoodChests {
    private LocalWoodChests() {}

    // Ids of the structures being placed on this thread ("" when unknown), innermost last.
    private static final ThreadLocal<java.util.ArrayDeque<String>> GENERATING = ThreadLocal.withInitial(java.util.ArrayDeque::new);
    // Biome to wood map: structures.biome_woods in config/extrachests.properties.

    public static void startStructure(String id) { GENERATING.get().addLast(id == null ? "" : id); }
    public static void endStructure() { java.util.ArrayDeque<String> stack = GENERATING.get(); if (!stack.isEmpty()) stack.removeLast(); }
    public static boolean generating() { return !GENERATING.get().isEmpty(); }
    /** Id of the structure being placed ("minecraft:village_taiga"), "" if unknown, null outside structures. */
    public static String structure() { return GENERATING.get().peekLast(); }

    /** Structure id from the level's registries, or "" if it isn't registered. */
    public static String structureId(net.minecraft.world.level.WorldGenLevel level,
                                     net.minecraft.world.level.levelgen.structure.Structure structure) {
        try {
            Object key = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.STRUCTURE).getKey(structure);
            return key == null ? "" : key.toString();
        } catch (RuntimeException e) {
            return "";
        }
    }

    /** True while placing a structure the config doesn't want touched. */
    private static boolean skipped() {
        return !ExtraChestsConfig.get(ExtraChestsConfig.LOCAL_WOOD) || ExtraChestsConfig.blacklisted(structure());
    }

    /**
     * The wood for a chest with this (already rotated) state at this spot, or null to keep vanilla's.
     * Both halves of a double chest look at the same block so they always match. Spots in chunks
     * the generating region can't read are left alone (that chest is placed with its own chunk).
     */
    public static WoodType woodAt(LevelReader level, BlockPos pos, BlockState placed) {
        if (!generating() || skipped()) return null;
        BlockPos sample = pos;
        if (placed.hasProperty(ChestBlock.TYPE) && placed.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
            BlockPos other = pos.relative(ChestBlock.getConnectedDirection(placed));
            if (other.getX() < pos.getX() || (other.getX() == pos.getX() && other.getZ() < pos.getZ())) sample = other;
        }
        if (!level.hasChunk(sample.getX() >> 4, sample.getZ() >> 4)) return null;
        // In world generation only the chunk being generated and its direct neighbours can be read; templates also
        // list chests in chunks further out (big structures like mansions), which are swapped when their own chunk is made.
        if (level instanceof WorldGenRegion region) {
            ChunkPos center = region.getCenter();
            int dx = Math.abs((sample.getX() >> 4) - (center.getMinBlockX() >> 4));
            int dz = Math.abs((sample.getZ() >> 4) - (center.getMinBlockZ() >> 4));
            if (Math.max(dx, dz) > 1) return null;
        }
        if ("minecraft:mineshaft_mesa".equals(structure())) return available(WoodType.DARK_OAK);
        return biomeWood(level, sample);
    }

    /** The configured wood of the biome at this spot, or null. */
    public static WoodType biomeWood(LevelReader level, BlockPos sample) {
        Holder<Biome> biome = level.getBiome(sample);
        WoodType wood = biome.unwrapKey().map(key -> ExtraChestsConfig.biomeWoods().get(key.identifier().toString())).orElse(null);
        return available(wood);
    }

    /** The wood if this version has its chest and the config allows it, else null. */
    public static WoodType available(WoodType wood) {
        if (wood == null || !ExtraChestsConfig.chestEnabled(wood)) return null;
        // Woods this version doesn't have (pale oak before 1.21.4) keep the vanilla chest.
        return ModChestRegistries.chestBlocks().containsKey(wood) ? wood : null;
    }

    /** A vanilla chest or trapped chest state turned into the wood's chest, same facing/type/water; others unchanged. */
    public static BlockState swap(BlockState state, WoodType wood) {
        if (wood == null) return state;
        Map<WoodType, RegistrySupplier<Block>> blocks;
        if (state.is(Blocks.CHEST)) blocks = ModChestRegistries.chestBlocks();
        else if (state.is(Blocks.TRAPPED_CHEST)) blocks = ModChestRegistries.trappedBlocks();
        else return state;
        RegistrySupplier<Block> block = blocks.get(wood);
        if (block == null) return state;
        return block.get().defaultBlockState()
                .setValue(ChestBlock.FACING, state.getValue(ChestBlock.FACING))
                .setValue(ChestBlock.TYPE, state.getValue(ChestBlock.TYPE))
                .setValue(ChestBlock.WATERLOGGED, state.getValue(ChestBlock.WATERLOGGED));
    }

    /** Template blocks after the processors ran (positions in the world, states not yet rotated). */
    public static List<StructureTemplate.StructureBlockInfo> swap(LevelReader level, StructurePlaceSettings settings,
                                                                  List<StructureTemplate.StructureBlockInfo> infos) {
        if (infos == null || infos.isEmpty() || !generating() || skipped()) return infos;
        String id = structure();
        boolean wreck = id != null && id.startsWith("minecraft:shipwreck") && ExtraChestsConfig.get(ExtraChestsConfig.SHIPWRECKS);
        List<StructureTemplate.StructureBlockInfo> out = null;
        for (int i = 0; i < infos.size(); i++) {
            StructureTemplate.StructureBlockInfo info = infos.get(i);
            BlockState state = info.state();
            if (!state.is(Blocks.CHEST) && !state.is(Blocks.TRAPPED_CHEST)) continue;
            StructureVehicles.dockBoat(level, info.pos(), info.nbt());
            BlockState placed = state.mirror(settings.getMirror()).rotate(settings.getRotation());
            WoodType wood;
            if (wreck) {
                // Shipwrecks sit in oceans and beaches: use the wood the wreck is built from (oak keeps the vanilla chest).
                if (!readable(level, info.pos())) continue;
                wood = available(wreckWood(infos, info.pos()));
            } else {
                wood = woodAt(level, info.pos(), placed);
            }
            if (wood == null) continue;
            if (out == null) out = new ArrayList<>(infos);
            out.set(i, new StructureTemplate.StructureBlockInfo(info.pos(), swap(state, wood), info.nbt()));
        }
        return out == null ? infos : out;
    }

    /** Inside the chunks this generation step may read and write. */
    public static boolean writable(LevelReader level, BlockPos pos) {
        return readable(level, pos);
    }

    private static boolean readable(LevelReader level, BlockPos pos) {
        if (!level.hasChunk(pos.getX() >> 4, pos.getZ() >> 4)) return false;
        if (level instanceof WorldGenRegion region) {
            ChunkPos center = region.getCenter();
            int dx = Math.abs((pos.getX() >> 4) - (center.getMinBlockX() >> 4));
            int dz = Math.abs((pos.getZ() >> 4) - (center.getMinBlockZ() >> 4));
            return Math.max(dx, dz) <= 1;
        }
        return true;
    }

    /** Wood of the nearest planks, logs, stairs, slabs, fences or trapdoors in the wreck's template. */
    private static WoodType wreckWood(List<StructureTemplate.StructureBlockInfo> infos, BlockPos chest) {
        WoodType best = null;
        double bestDistance = Double.MAX_VALUE;
        for (StructureTemplate.StructureBlockInfo info : infos) {
            String path = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(info.state().getBlock()).getPath();
            WoodType wood = woodOfBlock(path);
            if (wood == null) continue;
            double distance = info.pos().distSqr(chest);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = wood;
            }
        }
        return best == WoodType.OAK ? null : best;
    }

    private static final String[] WOOD_PARTS = {"_planks", "_log", "_wood", "_stairs", "_slab", "_fence", "_fence_gate", "_trapdoor", "_door"};

    private static WoodType woodOfBlock(String path) {
        if (path.startsWith("stripped_")) path = path.substring("stripped_".length());
        for (String part : WOOD_PARTS) {
            if (!path.endsWith(part)) continue;
            String name = path.substring(0, path.length() - part.length());
            for (WoodType wood : WoodType.values()) if (wood.getName().equals(name)) return wood;
        }
        return null;
    }
}

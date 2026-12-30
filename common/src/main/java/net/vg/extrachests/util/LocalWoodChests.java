package net.vg.extrachests.util;

import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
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
import net.vg.extrachests.registry.ModChestRegistries;

import java.util.ArrayList;
import java.util.LinkedHashMap;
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

    private static final ThreadLocal<int[]> GENERATING = ThreadLocal.withInitial(() -> new int[1]);
    private static final Map<ResourceKey<Biome>, WoodType> BIOMES = new LinkedHashMap<>();

    static {
        biome(WoodType.SPRUCE, "taiga", "snowy_taiga", "old_growth_pine_taiga", "old_growth_spruce_taiga",
                "snowy_plains", "ice_spikes", "grove", "snowy_slopes", "windswept_forest");
        biome(WoodType.BIRCH, "birch_forest", "old_growth_birch_forest");
        biome(WoodType.JUNGLE, "jungle", "sparse_jungle");
        biome(WoodType.BAMBOO, "bamboo_jungle");
        biome(WoodType.ACACIA, "savanna", "savanna_plateau", "windswept_savanna");
        biome(WoodType.DARK_OAK, "dark_forest");
        biome(WoodType.PALE_OAK, "pale_garden");
        biome(WoodType.MANGROVE, "mangrove_swamp");
        biome(WoodType.CHERRY, "cherry_grove");
        biome(WoodType.CRIMSON, "crimson_forest");
        biome(WoodType.WARPED, "warped_forest");
    }

    private static void biome(WoodType wood, String... names) {
        for (String name : names) BIOMES.put(ResourceKey.create(Registries.BIOME, Identifier.of("minecraft", name)), wood);
    }

    public static void startStructure() { GENERATING.get()[0]++; }
    public static void endStructure() { int[] depth = GENERATING.get(); if (depth[0] > 0) depth[0]--; }
    public static boolean generating() { return GENERATING.get()[0] > 0; }

    /**
     * The wood for a chest with this (already rotated) state at this spot, or null to keep vanilla's.
     * Both halves of a double chest look at the same block so they always match. Spots in chunks
     * the generating region can't read are left alone (that chest is placed with its own chunk).
     */
    public static WoodType woodAt(LevelReader level, BlockPos pos, BlockState placed) {
        if (!generating()) return null;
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
        Holder<Biome> biome = level.getBiome(sample);
        WoodType wood = biome.unwrapKey().map(BIOMES::get).orElse(null);
        if (wood == null) return null;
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
        if (infos == null || infos.isEmpty() || !generating()) return infos;
        List<StructureTemplate.StructureBlockInfo> out = null;
        for (int i = 0; i < infos.size(); i++) {
            StructureTemplate.StructureBlockInfo info = infos.get(i);
            BlockState state = info.state();
            if (!state.is(Blocks.CHEST) && !state.is(Blocks.TRAPPED_CHEST)) continue;
            BlockState placed = state.mirror(settings.getMirror()).rotate(settings.getRotation());
            WoodType wood = woodAt(level, info.pos(), placed);
            if (wood == null) continue;
            if (out == null) out = new ArrayList<>(infos);
            out.set(i, new StructureTemplate.StructureBlockInfo(info.pos(), swap(state, wood), info.nbt()));
        }
        return out == null ? infos : out;
    }
}

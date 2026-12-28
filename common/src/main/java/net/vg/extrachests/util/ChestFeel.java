package net.vg.extrachests.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.vg.extrachests.block.ModChestBlock;
import net.vg.extrachests.block.ModTrappedChestBlock;
import net.vg.extrachests.registry.ModSounds;

/** Per-wood lid sounds and particles. */
public final class ChestFeel {
    private ChestFeel() {}

    public static WoodType woodOf(BlockState state) {
        Block block = state.getBlock();
        if (block instanceof ModChestBlock chest) return chest.getWoodType();
        if (block instanceof ModTrappedChestBlock chest) return chest.getWoodType();
        return null;
    }

    private static SoundEvent lidLayer(WoodType wood, boolean open) {
        return switch (wood) {
            case BAMBOO -> (open ? ModSounds.BAMBOO_CHEST_OPEN : ModSounds.BAMBOO_CHEST_CLOSE).get();
            case CHERRY -> (open ? ModSounds.CHERRY_CHEST_OPEN : ModSounds.CHERRY_CHEST_CLOSE).get();
            case CRIMSON, WARPED -> (open ? ModSounds.NETHER_CHEST_OPEN : ModSounds.NETHER_CHEST_CLOSE).get();
            default -> null;
        };
    }

    /**
     * Server side, right when vanilla plays the chest's open/close sound: add the wood's own lid
     * sound from the same spot (the middle of a double chest).
     */
    public static void playLidLayer(Level level, BlockPos pos, BlockState state, SoundEvent vanilla) {
        WoodType wood = woodOf(state);
        if (wood == null || !state.hasProperty(ChestBlock.TYPE)) return;
        boolean open = vanilla == SoundEvents.CHEST_OPEN;
        if (!open && vanilla != SoundEvents.CHEST_CLOSE) return;
        SoundEvent layer = lidLayer(wood, open);
        if (layer == null) return;
        ChestType type = state.getValue(ChestBlock.TYPE);
        if (type == ChestType.LEFT) return;
        double x = pos.getX() + 0.5, y = pos.getY() + 0.5, z = pos.getZ() + 0.5;
        if (type == ChestType.RIGHT) {
            Direction toOther = ChestBlock.getConnectedDirection(state);
            x += toOther.getStepX() * 0.5;
            z += toOther.getStepZ() * 0.5;
        }
        level.playSound(null, x, y, z, layer, SoundSource.BLOCKS, 0.6F, level.getRandom().nextFloat() * 0.1F + 0.95F);
    }

    /** Client side, when the lid starts to open: cherry chests shed petals, nether chests puff spores. */
    public static void lidOpened(Level level, BlockPos pos, WoodType wood) {
        ParticleOptions particle = switch (wood) {
            case CHERRY -> ParticleTypes.CHERRY_LEAVES;
            case CRIMSON -> ParticleTypes.CRIMSON_SPORE;
            case WARPED -> ParticleTypes.WARPED_SPORE;
            default -> null;
        };
        if (particle == null) return;
        RandomSource random = level.getRandom();
        boolean petals = wood == WoodType.CHERRY;
        int count = petals ? 9 : 14;
        for (int i = 0; i < count; i++) {
            double x = pos.getX() + 0.05 + random.nextDouble() * 0.9;
            double y = pos.getY() + 0.9 + random.nextDouble() * (petals ? 0.5 : 0.3);
            double z = pos.getZ() + 0.05 + random.nextDouble() * 0.9;
            double up = petals ? 0.0 : 0.03 + random.nextDouble() * 0.04;
            level.addParticle(particle, x, y, z, 0.0, up, 0.0);
        }
    }
}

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
import net.vg.extrachests.config.ExtraChestsConfig;
import net.minecraft.world.entity.Entity;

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
            case DARK_OAK -> (open ? ModSounds.DARK_OAK_CHEST_OPEN : ModSounds.DARK_OAK_CHEST_CLOSE).get();
            case MANGROVE -> (open ? ModSounds.MANGROVE_CHEST_OPEN : ModSounds.MANGROVE_CHEST_CLOSE).get();
            case PALE_OAK -> (open ? ModSounds.PALE_OAK_CHEST_OPEN : ModSounds.PALE_OAK_CHEST_CLOSE).get();
            default -> null;
        };
    }

    /**
     * Server side, right when vanilla plays the chest's open/close sound: add the wood's own lid
     * sound from the same spot (the middle of a double chest).
     */
    public static void playLidLayer(Level level, BlockPos pos, BlockState state, SoundEvent vanilla) {
        WoodType wood = woodOf(state);
        if (wood == null || !state.hasProperty(ChestBlock.TYPE) || !ExtraChestsConfig.get(ExtraChestsConfig.LID_SOUNDS)) return;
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

    /**
     * Server side, when a player opens (or closes) the chest of a chest boat, chest raft or chest
     * minecart from this mod: a small lid sound plus the wood's own layer. Vanilla's chest boats and
     * minecarts have no lid sound; these carry a visible wood chest, so they get one.
     */
    public static void vehicleLid(Entity vehicle, boolean open) {
        if (!(vehicle.level() instanceof net.minecraft.server.level.ServerLevel level)) return;
        if (!ExtraChestsConfig.get(ExtraChestsConfig.VEHICLE_SOUNDS)) return;
        String path = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(vehicle.getType()).getPath();
        boolean ender = path.contains("ender_chest");
        SoundEvent lid = ender ? (open ? ModSounds.ENDER_CHEST_VEHICLE_OPEN : ModSounds.ENDER_CHEST_VEHICLE_CLOSE).get()
                : (open ? ModSounds.CHEST_VEHICLE_OPEN : ModSounds.CHEST_VEHICLE_CLOSE).get();
        float pitch = level.getRandom().nextFloat() * 0.1F + 0.95F;
        level.playSound(null, vehicle.getX(), vehicle.getY() + 0.5, vehicle.getZ(), lid, SoundSource.NEUTRAL, 1.0F, pitch);
        WoodType wood = ender ? null : net.vg.extrachests.config.EnabledContent.chestWoodOf(path);
        SoundEvent layer = wood == null || !ExtraChestsConfig.get(ExtraChestsConfig.LID_SOUNDS) ? null : lidLayer(wood, open);
        if (layer != null) level.playSound(null, vehicle.getX(), vehicle.getY() + 0.5, vehicle.getZ(), layer, SoundSource.NEUTRAL, 0.5F, pitch);
    }

    /**
     * Client side, when the lid starts to open: cherry chests shed petals, nether chests puff spores,
     * pale oak chests drop a bit of pale moss, mangrove chests drip water.
     */
    public static void lidOpened(Level level, BlockPos pos, WoodType wood) {
        if (!ExtraChestsConfig.get(ExtraChestsConfig.LID_PARTICLES)) return;
        ParticleOptions particle = switch (wood) {
            case CHERRY -> ParticleTypes.CHERRY_LEAVES;
            case CRIMSON -> ParticleTypes.CRIMSON_SPORE;
            case WARPED -> ParticleTypes.WARPED_SPORE;
            case PALE_OAK -> palePetal();
            case MANGROVE -> ParticleTypes.DRIPPING_WATER;
            default -> null;
        };
        if (particle == null) return;
        RandomSource random = level.getRandom();
        if (wood == WoodType.MANGROVE || wood == WoodType.PALE_OAK) {
            // A few drops / flakes falling from the lid's front edge.
            int count = wood == WoodType.MANGROVE ? 3 : 4;
            for (int i = 0; i < count; i++) {
                double x = pos.getX() + 0.15 + random.nextDouble() * 0.7;
                double y = pos.getY() + 0.85 + random.nextDouble() * 0.15;
                double z = pos.getZ() + 0.15 + random.nextDouble() * 0.7;
                level.addParticle(particle, x, y, z, 0.0, 0.0, 0.0);
            }
            return;
        }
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

    /** Pale oak leaves' falling bits (26.x); the cherry petal elsewhere is never used since pale oak only exists there. */
    private static ParticleOptions palePetal() {
        return ParticleTypes.PALE_OAK_LEAVES;
    }
}

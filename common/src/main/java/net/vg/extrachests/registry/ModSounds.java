package net.vg.extrachests.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.vg.extrachests.Extrachests;
import net.vg.extrachests.util.Identifier;

/** Lid sounds layered on top of vanilla's chest open/close for woods that sound different. */
public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Extrachests.MOD_ID, Registries.SOUND_EVENT);

    public static final RegistrySupplier<SoundEvent> BAMBOO_CHEST_OPEN = register("block.bamboo_chest.open");
    public static final RegistrySupplier<SoundEvent> BAMBOO_CHEST_CLOSE = register("block.bamboo_chest.close");
    public static final RegistrySupplier<SoundEvent> CHERRY_CHEST_OPEN = register("block.cherry_chest.open");
    public static final RegistrySupplier<SoundEvent> CHERRY_CHEST_CLOSE = register("block.cherry_chest.close");
    public static final RegistrySupplier<SoundEvent> NETHER_CHEST_OPEN = register("block.nether_wood_chest.open");
    public static final RegistrySupplier<SoundEvent> NETHER_CHEST_CLOSE = register("block.nether_wood_chest.close");

    public static final RegistrySupplier<SoundEvent> DARK_OAK_CHEST_OPEN = register("block.dark_oak_chest.open");
    public static final RegistrySupplier<SoundEvent> DARK_OAK_CHEST_CLOSE = register("block.dark_oak_chest.close");
    public static final RegistrySupplier<SoundEvent> MANGROVE_CHEST_OPEN = register("block.mangrove_chest.open");
    public static final RegistrySupplier<SoundEvent> MANGROVE_CHEST_CLOSE = register("block.mangrove_chest.close");
    public static final RegistrySupplier<SoundEvent> PALE_OAK_CHEST_OPEN = register("block.pale_oak_chest.open");
    public static final RegistrySupplier<SoundEvent> PALE_OAK_CHEST_CLOSE = register("block.pale_oak_chest.close");
    /** Lid of a chest boat, chest raft or chest minecart from this mod. */
    public static final RegistrySupplier<SoundEvent> CHEST_VEHICLE_OPEN = register("entity.chest_vehicle.open");
    public static final RegistrySupplier<SoundEvent> CHEST_VEHICLE_CLOSE = register("entity.chest_vehicle.close");
    public static final RegistrySupplier<SoundEvent> ENDER_CHEST_VEHICLE_OPEN = register("entity.ender_chest_vehicle.open");
    public static final RegistrySupplier<SoundEvent> ENDER_CHEST_VEHICLE_CLOSE = register("entity.ender_chest_vehicle.close");

    private static RegistrySupplier<SoundEvent> register(String path) {
        return SOUNDS.register(path, () -> SoundEvent.createVariableRangeEvent(Identifier.of(path)));
    }

    public static void registerAll() {
        SOUNDS.register();
    }

    private ModSounds() {}
}

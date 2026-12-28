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

    private static RegistrySupplier<SoundEvent> register(String path) {
        return SOUNDS.register(path, () -> SoundEvent.createVariableRangeEvent(Identifier.of(path)));
    }

    public static void registerAll() {
        SOUNDS.register();
    }

    private ModSounds() {}
}

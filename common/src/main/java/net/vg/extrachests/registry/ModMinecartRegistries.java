package net.vg.extrachests.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.dispenser.MinecartDispenseItemBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.MinecartItem;
import net.minecraft.world.level.block.DispenserBlock;
import net.vg.extrachests.Extrachests;
import net.vg.extrachests.entity.EnderChestMinecart;
import net.vg.extrachests.entity.ModChestMinecart;
import net.vg.extrachests.util.Identifier;
import net.vg.extrachests.util.WoodType;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** Chest minecarts: one per mod chest wood, plus the ender chest minecart. */
public final class ModMinecartRegistries {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Extrachests.MOD_ID, Registries.ENTITY_TYPE);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Extrachests.MOD_ID, Registries.ITEM);

    public static final String ENDER_ID = "ender_chest_minecart";

    private static final Map<WoodType, RegistrySupplier<EntityType<ModChestMinecart>>> CHEST_ENTITIES = new EnumMap<>(WoodType.class);
    private static final Map<String, RegistrySupplier<? extends EntityType<? extends AbstractMinecart>>> ENTITIES = new LinkedHashMap<>();
    private static final Map<String, RegistrySupplier<Item>> ITEMS_BY_ID = new LinkedHashMap<>();
    private static RegistrySupplier<EntityType<EnderChestMinecart>> enderEntity;

    public static Map<WoodType, RegistrySupplier<EntityType<ModChestMinecart>>> chestEntities() { return CHEST_ENTITIES; }
    public static RegistrySupplier<EntityType<EnderChestMinecart>> enderEntity() { return enderEntity; }
    /** item id path -> entity type, wood chests first, then the ender chest minecart */
    public static Map<String, RegistrySupplier<? extends EntityType<? extends AbstractMinecart>>> entities() { return ENTITIES; }
    public static Map<String, RegistrySupplier<Item>> items() { return ITEMS_BY_ID; }

    public static String idPath(WoodType wood) {
        return wood.getName() + "_chest_minecart";
    }

    public static void registerAll() {
        for (WoodType wood : ModChestRegistries.chestBlocks().keySet()) {
            String id = idPath(wood);
            RegistrySupplier<EntityType<ModChestMinecart>> type = ENTITY_TYPES.register(id, () ->
                    builder(EntityType.Builder.<ModChestMinecart>of(
                            (t, level) -> new ModChestMinecart(t, level, wood, () -> ITEMS_BY_ID.get(id).get()),
                            MobCategory.MISC), id));
            CHEST_ENTITIES.put(wood, type);
            register(id, type);
        }
        enderEntity = ENTITY_TYPES.register(ENDER_ID, () ->
                builder(EntityType.Builder.<EnderChestMinecart>of(
                        (t, level) -> new EnderChestMinecart(t, level, () -> ITEMS_BY_ID.get(ENDER_ID).get()),
                        MobCategory.MISC), ENDER_ID));
        register(ENDER_ID, enderEntity);
        ENTITY_TYPES.register();
        ITEMS.register();
    }

    /** Same shape as vanilla's chest minecart entity type. */
    private static <T extends AbstractMinecart> EntityType<T> builder(EntityType.Builder<T> builder, String id) {
        return builder.noLootTable().sized(0.98F, 0.7F).passengerAttachments(0.1875F).clientTrackingRange(8)
                .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.of(id)));
    }

    private static void register(String id, RegistrySupplier<? extends EntityType<? extends AbstractMinecart>> type) {
        ENTITIES.put(id, type);
        ITEMS_BY_ID.put(id, ITEMS.register(id, () -> new MinecartItem(type.get(), ModProperties.item(id).stacksTo(1))));
    }

    /** Dispensers place the carts on rails, exactly like vanilla minecarts. */
    public static void registerDispenserBehaviors() {
        ENTITIES.forEach((id, type) ->
                DispenserBlock.registerBehavior(ITEMS_BY_ID.get(id).get(), new MinecartDispenseItemBehavior(type.get())));
    }

    private ModMinecartRegistries() {}
}

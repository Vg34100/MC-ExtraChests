package net.vg.extrachests.client;

import dev.architectury.registry.client.level.entity.EntityRendererRegistry;
import dev.architectury.registry.client.rendering.BlockEntityRendererRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MinecartRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.vg.extrachests.client.renderer.ModChestBoatRenderer;
import net.vg.extrachests.client.renderer.ModChestMinecartRenderer;
import net.vg.extrachests.client.renderer.ModChestRenderer;
import net.vg.extrachests.client.renderer.ModTrappedChestRenderer;
import net.vg.extrachests.registry.ModChestBoatRegistries;
import net.vg.extrachests.registry.ModChestRegistries;
import net.vg.extrachests.registry.ModMinecartRegistries;
import net.vg.extrachests.util.WoodType;

import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

public class ExtraChestsClient {

    public static void init() {
        registerChestBoatEntityRenderers();
        registerMinecartRenderers((type, provider) -> EntityRendererRegistry.register(() -> type, provider));
        registerBlockEntityRenderers();
    }

    /** Wood chest minecarts draw their own chest; the ender chest minecart is plain vanilla. */
    public static void registerMinecartRenderers(
            BiConsumer<EntityType<? extends AbstractMinecart>, EntityRendererProvider<AbstractMinecart>> registrar) {
        ModMinecartRegistries.chestEntities().values().forEach(type ->
                registrar.accept(type.get(), ModChestMinecartRenderer::new));
        registrar.accept(ModMinecartRegistries.enderEntity().get(),
                context -> new MinecartRenderer(context, ModelLayers.CHEST_MINECART));
    }

    public static void registerBlockEntityRenderers() {
        ModChestRegistries.chestTypes().forEach((wood, typeSup) ->
                BlockEntityRendererRegistry.register(typeSup.get(), ctx -> new ModChestRenderer(ctx, false))
        );
        ModChestRegistries.trappedTypes().forEach((wood, typeSup) ->
                BlockEntityRendererRegistry.register(typeSup.get(), ModTrappedChestRenderer::new)
        );
    }

    public static final Map<WoodType, ModelLayerLocation> HULL_LAYER = Map.of(
            WoodType.OAK,      ModelLayers.OAK_CHEST_BOAT,
            WoodType.BIRCH,    ModelLayers.BIRCH_CHEST_BOAT,
            WoodType.SPRUCE,   ModelLayers.SPRUCE_CHEST_BOAT,
            WoodType.JUNGLE,   ModelLayers.JUNGLE_CHEST_BOAT,
            WoodType.ACACIA,   ModelLayers.ACACIA_CHEST_BOAT,
            WoodType.DARK_OAK, ModelLayers.DARK_OAK_CHEST_BOAT,
            WoodType.MANGROVE, ModelLayers.MANGROVE_CHEST_BOAT,
            WoodType.CHERRY,   ModelLayers.CHERRY_CHEST_BOAT,
            WoodType.PALE_OAK, ModelLayers.PALE_OAK_CHEST_BOAT,
            WoodType.BAMBOO,   ModelLayers.BAMBOO_CHEST_RAFT // raft
    );

    public static void registerChestBoatEntityRenderers() {
        var water = ModelLayers.BOAT_WATER_PATCH;

        ModChestBoatRegistries.entities().forEach((combo, typeSup) -> {
            ModelLayerLocation hull = HULL_LAYER.get(combo.boatWood);
            Identifier texture = net.vg.extrachests.util.Identifier.of(combo.texturePath());
            registerBoatRenderer(typeSup, hull, water, texture);
        });
    }

    private static <T extends AbstractBoat> void registerBoatRenderer(
            Supplier<? extends EntityType<? extends T>> type,
            ModelLayerLocation hull,
            ModelLayerLocation water,
            Identifier texture
    ) {
        EntityRendererRegistry.register(type, ctx ->
                new ModChestBoatRenderer(ctx, hull, water, texture)
        );
    }
}

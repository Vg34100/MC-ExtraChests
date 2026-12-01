package net.vg.extrachests.client;

import dev.architectury.registry.client.level.entity.EntityRendererRegistry;
import dev.architectury.registry.client.rendering.BlockEntityRendererRegistry;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MinecartRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.vg.extrachests.client.renderer.ModChestBoatRenderer;
import net.vg.extrachests.client.renderer.ModChestMinecartRenderer;
import net.vg.extrachests.client.renderer.ModChestRenderer;
import net.vg.extrachests.client.renderer.ModTrappedChestRenderer;
import net.vg.extrachests.registry.ModChestBoatRegistries;
import net.vg.extrachests.registry.ModChestRegistries;
import net.vg.extrachests.registry.ModMinecartRegistries;

import java.util.function.BiConsumer;

public final class ExtraChestsClient {
    public static void init() {
        ModChestBoatRegistries.entities().forEach((combo, type) ->
                EntityRendererRegistry.register(type, context -> new ModChestBoatRenderer(context,
                        ModChestBoatRegistries.boatType(combo.boatWood), combo.raft,
                        ResourceLocation.fromNamespaceAndPath("extrachests", combo.texturePath()))));
        registerMinecartRenderers((type, provider) -> EntityRendererRegistry.register(() -> type, provider));
        registerBlockEntityRenderers();
    }

    public static void registerMinecartRenderers(
            BiConsumer<EntityType<? extends AbstractMinecart>, EntityRendererProvider<AbstractMinecart>> registrar) {
        ModMinecartRegistries.chestEntities().values().forEach(type ->
                registrar.accept(type.get(), ModChestMinecartRenderer::new));
        registrar.accept(ModMinecartRegistries.enderEntity().get(),
                context -> new MinecartRenderer<>(context, ModelLayers.CHEST_MINECART));
    }

    public static void registerBlockEntityRenderers() {
        ModChestRegistries.chestTypes().forEach((wood, type) ->
                BlockEntityRendererRegistry.register(type.get(), context -> new ModChestRenderer(context, false)));
        ModChestRegistries.trappedTypes().forEach((wood, type) ->
                BlockEntityRendererRegistry.register(type.get(), ModTrappedChestRenderer::new));
    }

    private ExtraChestsClient() {}
}

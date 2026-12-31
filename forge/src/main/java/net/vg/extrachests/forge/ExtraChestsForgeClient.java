package net.vg.extrachests.forge;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.vg.extrachests.client.ExtraChestsSettingsScreen;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.vg.extrachests.Extrachests;
import net.vg.extrachests.client.ExtraChestsClient;
import net.vg.extrachests.client.renderer.ModChestBoatRenderer;
import net.vg.extrachests.registry.ModChestBoatRegistries;

@Mod.EventBusSubscriber(modid = Extrachests.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ExtraChestsForgeClient {
    /** The "Config" button in Forge's mod list opens Extra Chests' settings. */
    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> new ExtraChestsSettingsScreen(parent)));
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        ModChestBoatRegistries.entities().forEach((combo, type) ->
                event.registerEntityRenderer(type.get(), context -> new ModChestBoatRenderer(context,
                        ModChestBoatRegistries.boatType(combo.boatWood), combo.raft,
                        new ResourceLocation(Extrachests.MOD_ID, combo.texturePath()))));
        ExtraChestsClient.registerMinecartRenderers(event::registerEntityRenderer);
        ExtraChestsClient.registerBlockEntityRenderers();
    }
}

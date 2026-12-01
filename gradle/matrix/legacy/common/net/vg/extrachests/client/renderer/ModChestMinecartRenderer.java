package net.vg.extrachests.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MinecartRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.block.state.BlockState;
import net.vg.extrachests.block.ModChestBlock;

/** Legacy minecart renderer that draws this mod's wood chest model directly. */
public final class ModChestMinecartRenderer extends MinecartRenderer<AbstractMinecart> {
    public ModChestMinecartRenderer(EntityRendererProvider.Context context) {
        super(context, ModelLayers.CHEST_MINECART);
    }

    @Override
    protected void renderMinecartContents(AbstractMinecart cart, float partialTicks, BlockState state,
                                          PoseStack poseStack, MultiBufferSource buffers, int light) {
        if (state.getBlock() instanceof ModChestBlock chest) {
            LegacyChestItemRenderer.render(chest.getWoodType(), false, poseStack, buffers, light, OverlayTexture.NO_OVERLAY);
        } else {
            super.renderMinecartContents(cart, partialTicks, state, poseStack, buffers, light);
        }
    }
}

package net.vg.extrachests.client.renderer;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.chest.ChestModel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MinecartRenderer;
import net.minecraft.client.renderer.entity.state.MinecartRenderState;
import net.minecraft.client.renderer.special.ChestSpecialRenderer;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.vg.extrachests.block.ModChestBlock;
import net.vg.extrachests.util.Identifier;
import net.vg.extrachests.util.WoodType;

import java.util.EnumMap;
import java.util.Map;

/**
 * Vanilla minecart renderer whose display block, when it is one of this mod's chests,
 * is drawn as that wood's chest model (vanilla only has built-in block models for
 * its own chests, so a modded chest would otherwise render empty).
 */
public class ModChestMinecartRenderer extends MinecartRenderer {
    private final EntityRendererProvider.Context context;
    private final Map<WoodType, ChestSpecialRenderer> chests = new EnumMap<>(WoodType.class);
    private ChestModel chestModel;

    public ModChestMinecartRenderer(EntityRendererProvider.Context context) {
        super(context, ModelLayers.CHEST_MINECART);
        this.context = context;
    }

    @Override
    public void extractRenderState(AbstractMinecart entity, MinecartRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        BlockState display = entity.getDisplayBlockState();
        if (display.getBlock() instanceof ModChestBlock chest) {
            ChestSpecialRenderer renderer = chests.computeIfAbsent(chest.getWoodType(), this::chestRenderer);
            state.displayBlockModel.clear();
            state.displayBlockModel.setupSpecialModel(renderer,
                    ChestRenderer.modelTransformation(display.getValue(ChestBlock.FACING)).getMatrix());
        }
    }

    private ChestSpecialRenderer chestRenderer(WoodType wood) {
        if (chestModel == null) chestModel = new ChestModel(context.bakeLayer(ModelLayers.CHEST));
        SpriteId sprite = new SpriteId(Sheets.CHEST_SHEET,
                Identifier.of("entity/chest/" + wood.getTextureLocation(false, null)));
        return new ChestSpecialRenderer(context.getSprites(), chestModel, sprite, 0.0F);
    }
}

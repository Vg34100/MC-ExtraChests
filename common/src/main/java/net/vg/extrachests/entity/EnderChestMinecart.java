package net.vg.extrachests.entity;

import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

import java.util.function.Supplier;

/**
 * A minecart whose chest is the interacting player's ender chest. It stores no
 * items itself, so it is not a Container (hoppers ignore it) and drops only itself.
 */
public class EnderChestMinecart extends AbstractMinecart {
    private final Supplier<Item> dropItem;

    public EnderChestMinecart(EntityType<? extends EnderChestMinecart> type, Level level, Supplier<Item> dropItem) {
        super(type, level);
        this.dropItem = dropItem;
    }

    @Override
    protected Item getDropItem() {
        return dropItem.get();
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(dropItem.get());
    }

    @Override
    public BlockState getDefaultDisplayBlockState() {
        return Blocks.ENDER_CHEST.defaultBlockState().setValue(EnderChestBlock.FACING, Direction.NORTH);
    }

    @Override
    public int getDefaultDisplayOffset() {
        return 8;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        if (player.level() instanceof ServerLevel level) {
            EnderChestBoatMenu.open(player, this);
            this.gameEvent(GameEvent.CONTAINER_OPEN, player);
            PiglinAi.angerNearbyPiglins(level, player, true);
        }
        return InteractionResult.SUCCESS;
    }
}

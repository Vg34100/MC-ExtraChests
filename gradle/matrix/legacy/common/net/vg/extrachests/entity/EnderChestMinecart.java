package net.vg.extrachests.entity;

import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.Minecart;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

import java.util.function.Supplier;

/**
 * Legacy ender chest minecart; see the canonical class for behaviour. Extends Minecart
 * because the legacy drop-item hook is package-private on AbstractMinecart. Reports the
 * CHEST cart type so it never picks up riders and is not ridden.
 */
public class EnderChestMinecart extends Minecart {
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
    public AbstractMinecart.Type getMinecartType() {
        return AbstractMinecart.Type.CHEST;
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
    public void activateMinecart(int x, int y, int z, boolean powered) {
        // Activator rails do nothing to chest minecarts.
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (!player.level().isClientSide) {
            EnderChestBoatMenu.open(player, this);
            this.gameEvent(GameEvent.CONTAINER_OPEN, player);
            PiglinAi.angerNearbyPiglins(player, true);
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }
}

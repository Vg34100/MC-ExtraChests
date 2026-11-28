package net.vg.extrachests.entity;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

import java.util.function.Supplier;

/** Legacy (Boat.Type era) ender chest boat; see the canonical class for behaviour. */
public class EnderChestBoat extends Boat implements HasCustomInventoryScreen {
    private final Boat.Type variant;
    private final Supplier<Item> dropItem;

    public EnderChestBoat(EntityType<? extends Boat> type, Level level, Boat.Type variant, Supplier<Item> dropItem) {
        super(type, level);
        this.variant = variant;
        this.dropItem = dropItem;
        setVariant(variant);
    }

    @Override
    public void setVariant(Boat.Type ignored) {
        super.setVariant(variant == null ? ignored : variant);
    }

    @Override
    public Item getDropItem() {
        return dropItem.get();
    }

    @Override
    protected float getSinglePassengerXOffset() {
        return 0.15F;
    }

    @Override
    protected int getMaxPassengers() {
        return 1;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (!player.isSecondaryUseActive()) {
            InteractionResult result = super.interact(player, hand);
            if (result != InteractionResult.PASS) return result;
        }
        if (this.canAddPassenger(player) && !player.isSecondaryUseActive()) return InteractionResult.PASS;
        openCustomInventoryScreen(player);
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    @Override
    public void openCustomInventoryScreen(Player player) {
        if (!player.level().isClientSide) {
            EnderChestBoatMenu.open(player, this);
            this.gameEvent(GameEvent.CONTAINER_OPEN, player);
            PiglinAi.angerNearbyPiglins(player, true);
        }
    }
}

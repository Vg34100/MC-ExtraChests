package net.vg.extrachests.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

import java.util.function.Supplier;

/**
 * A chest boat whose chest is the interacting player's ender chest. It stores no
 * items itself, so it is not a Container (hoppers ignore it) and drops only itself.
 */
public class EnderChestBoat extends AbstractBoat implements HasCustomInventoryScreen {
    private final boolean raft;

    public EnderChestBoat(EntityType<? extends EnderChestBoat> type, Level level, Supplier<Item> dropItem, boolean raft) {
        super(type, level, dropItem);
        this.raft = raft;
    }

    @Override
    protected double rideHeight(EntityDimensions dimensions) {
        return raft ? dimensions.height() * 0.8888889F : dimensions.height() / 3.0F;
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
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        InteractionResult result = super.interact(player, hand, location);
        if (result != InteractionResult.PASS) return result;
        if (this.canAddPassenger(player) && !player.isSecondaryUseActive()) return InteractionResult.PASS;
        openCustomInventoryScreen(player);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void openCustomInventoryScreen(Player player) {
        if (player.level() instanceof ServerLevel level) {
            EnderChestBoatMenu.open(player, this);
            this.gameEvent(GameEvent.CONTAINER_OPEN, player);
            PiglinAi.angerNearbyPiglins(level, player, true);
        }
    }
}

package net.vg.extrachests.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * Legacy minecart item: vanilla's MinecartItem only spawns the built-in cart types, so
 * this mirrors its rail placement and dispenser behaviour for a given entity type.
 */
public final class LegacyMinecartItem extends Item {
    private final Supplier<? extends EntityType<? extends AbstractMinecart>> entityType;

    public LegacyMinecartItem(Supplier<? extends EntityType<? extends AbstractMinecart>> entityType, Properties properties) {
        super(properties);
        this.entityType = entityType;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState rail = level.getBlockState(pos);
        if (!rail.is(BlockTags.RAILS)) return InteractionResult.FAIL;
        ItemStack stack = context.getItemInHand();
        if (level instanceof ServerLevel serverLevel) {
            double ascending = railShape(rail).isAscending() ? 0.5D : 0.0D;
            AbstractMinecart cart = spawn(serverLevel, pos.getX() + 0.5D, pos.getY() + 0.0625D + ascending,
                    pos.getZ() + 0.5D, stack, context.getPlayer());
            if (cart == null) return InteractionResult.FAIL;
            level.gameEvent(GameEvent.ENTITY_PLACE, pos, GameEvent.Context.of(context.getPlayer(), level.getBlockState(pos.below())));
        }
        stack.shrink(1);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private @Nullable AbstractMinecart spawn(ServerLevel level, double x, double y, double z,
                                              ItemStack stack, @Nullable Player player) {
        AbstractMinecart cart = entityType.get().create(level);
        if (cart == null) return null;
        cart.setPos(x, y, z);
        cart.xo = x;
        cart.yo = y;
        cart.zo = z;
        EntityType.createDefaultStackConfig(level, stack, player).accept(cart);
        level.addFreshEntity(cart);
        return cart;
    }

    private static RailShape railShape(BlockState state) {
        return state.getBlock() instanceof BaseRailBlock rail ? state.getValue(rail.getShapeProperty()) : RailShape.NORTH_SOUTH;
    }

    /** Vanilla minecart dispenser logic: place on the rail in front, else drop the item. */
    public static final class DispenseBehavior extends DefaultDispenseItemBehavior {
        private final DefaultDispenseItemBehavior fallback = new DefaultDispenseItemBehavior();

        @Override
        public ItemStack execute(BlockSource source, ItemStack stack) {
            ServerLevel level = source.level();
            BlockPos dispenser = source.pos();
            Direction direction = source.state().getValue(DispenserBlock.FACING);
            Vec3 center = source.center();
            double x = center.x() + direction.getStepX() * 1.125D;
            double y = Math.floor(center.y()) + direction.getStepY();
            double z = center.z() + direction.getStepZ() * 1.125D;
            BlockPos front = dispenser.relative(direction);
            BlockState frontState = level.getBlockState(front);
            double offset;
            if (frontState.is(BlockTags.RAILS)) {
                offset = railShape(frontState).isAscending() ? 0.6D : 0.1D;
            } else {
                if (!frontState.isAir() || !level.getBlockState(front.below()).is(BlockTags.RAILS)) {
                    return fallback.dispense(source, stack);
                }
                RailShape below = railShape(level.getBlockState(front.below()));
                offset = direction != Direction.DOWN && below.isAscending() ? -0.4D : -0.9D;
            }
            if (stack.getItem() instanceof LegacyMinecartItem item
                    && item.spawn(level, x, y + offset, z, stack, null) != null) {
                stack.shrink(1);
            }
            return stack;
        }

        @Override
        protected void playSound(BlockSource source) {
            source.level().levelEvent(1000, source.pos(), 0);
        }
    }
}

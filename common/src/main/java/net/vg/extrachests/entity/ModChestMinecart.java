package net.vg.extrachests.entity;

import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.minecart.MinecartChest;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.vg.extrachests.registry.ModChestRegistries;
import net.vg.extrachests.util.WoodType;

import java.util.function.Supplier;

/** A vanilla chest minecart that carries (and drops) one of this mod's wood chests. */
public class ModChestMinecart extends MinecartChest {
    private final WoodType wood;
    private final Supplier<Item> dropItem;

    public ModChestMinecart(EntityType<? extends MinecartChest> type, Level level, WoodType wood, Supplier<Item> dropItem) {
        super(type, level);
        this.wood = wood;
        this.dropItem = dropItem;
    }

    public WoodType getWoodType() {
        return wood;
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
        return ModChestRegistries.chestBlocks().get(wood).get().defaultBlockState()
                .setValue(ChestBlock.FACING, Direction.NORTH);
    }
}

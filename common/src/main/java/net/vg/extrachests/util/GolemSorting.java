package net.vg.extrachests.util;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.item.ItemStack;
import net.vg.extrachests.blockentity.ModChestBlockEntity;
import net.vg.extrachests.blockentity.ModTrappedChestBlockEntity;
import net.vg.extrachests.config.ExtraChestsConfig;

import java.lang.reflect.Field;

/** Copper golem wood sorting (26.1+). Only reached from CopperGolemSortMixin. */
public final class GolemSorting {
    private GolemSorting() {}

    private static Field first, second;

    /**
     * True: drop the held item here even if vanilla wouldn't (it's the item's wood chest and has room).
     * False: not here (another wood's chest from this mod). Null: vanilla decides.
     */
    public static Boolean leaveItems(PathfinderMob mob, Container container) {
        if (!ExtraChestsConfig.get(ExtraChestsConfig.COPPER_GOLEMS)) return null;
        WoodType chest = woodOf(container);
        if (chest == null) return null;
        ItemStack held = mob.getMainHandItem();
        WoodType item = held.isEmpty() ? null : woodOfItem(BuiltInRegistries.ITEM.getKey(held.getItem()).getPath());
        if (item == null || !ExtraChestsConfig.CHEST_WOODS_SET.contains(item)) return null;
        if (item != chest) return false;
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack slot = container.getItem(i);
            if (slot.isEmpty() || (ItemStack.isSameItemSameComponents(slot, held) && slot.getCount() < slot.getMaxStackSize())) return true;
        }
        return false;
    }

    private static WoodType woodOf(Container container) {
        if (container instanceof ModChestBlockEntity chest) return chest.getWoodType();
        if (container instanceof ModTrappedChestBlockEntity chest) return chest.getWoodType();
        if (container instanceof CompoundContainer both) {
            try {
                if (first == null) {
                    first = CompoundContainer.class.getDeclaredField("container1");
                    second = CompoundContainer.class.getDeclaredField("container2");
                    first.setAccessible(true);
                    second.setAccessible(true);
                }
                WoodType wood = woodOf((Container) first.get(both));
                return wood != null ? wood : woodOf((Container) second.get(both));
            } catch (ReflectiveOperationException | RuntimeException e) {
                return null;
            }
        }
        return null;
    }

    /** Wood an item is made of, from its id: spruce_log, stripped_birch_wood, cherry_sapling, mangrove_propagule, bamboo, ... */
    public static WoodType woodOfItem(String path) {
        if (path.startsWith("stripped_")) path = path.substring("stripped_".length());
        if (path.equals("mangrove_propagule") || path.equals("mangrove_roots") || path.equals("muddy_mangrove_roots")) return WoodType.MANGROVE;
        if (path.equals("bamboo") || path.equals("bamboo_block")) return WoodType.BAMBOO;
        if (path.equals("crimson_stem") || path.equals("crimson_hyphae") || path.equals("crimson_fungus")) return WoodType.CRIMSON;
        if (path.equals("warped_stem") || path.equals("warped_hyphae") || path.equals("warped_fungus")) return WoodType.WARPED;
        if (path.endsWith("_chest") || path.endsWith("_chest_boat") || path.endsWith("_chest_minecart")) return null;
        WoodType best = null;
        for (WoodType wood : WoodType.values()) {
            String name = wood.getName();
            if (path.startsWith(name + "_") && (best == null || name.length() > best.getName().length())) best = wood;
        }
        return best;
    }
}

package net.vg.extrachests.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.vg.extrachests.util.Identifier;
import net.vg.extrachests.util.WoodType;

/** Fresh properties, with the exact registered ID assigned before construction. */
public final class ModProperties {
    public static Item.Properties item(String path) {
        Item.Properties properties = new Item.Properties();
        properties.setId(ResourceKey.create(Registries.ITEM, Identifier.of(path)));
        return properties;
    }

    /**
     * Chest boat / raft / minecart item: stacks to 1; with a crimson or warped chest it survives fire
     * and lava as a dropped item, like netherite, since those woods don't burn.
     */
    public static Item.Properties vehicleItem(String path) {
        Item.Properties properties = item(path).stacksTo(1);
        WoodType chest = net.vg.extrachests.config.EnabledContent.chestWoodOf(path);
        return chest != null && chest.isNetherWood() ? properties.fireResistant() : properties;
    }

    public static BlockBehaviour.Properties block(String path) {
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.of();
        properties.setId(ResourceKey.create(Registries.BLOCK, Identifier.of(path)));
        return properties;
    }

    /** Same as vanilla's chest (hardness 2.5, bass note, burns in lava) with the wood's own sounds and map colour. */
    public static BlockBehaviour.Properties chest(String path, WoodType wood) {
        BlockBehaviour.Properties properties = block(path)
                .mapColor(wood.mapColor())
                .instrument(NoteBlockInstrument.BASS)
                .strength(2.5F)
                .sound(wood.soundType());
        return wood.isNetherWood() ? properties : properties.ignitedByLava();
    }

    private ModProperties() {}
}

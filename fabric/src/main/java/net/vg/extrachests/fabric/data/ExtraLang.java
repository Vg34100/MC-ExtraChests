package net.vg.extrachests.fabric.data;

import java.util.LinkedHashMap;
import java.util.Map;

/** Hand-written English text (settings, subtitles, advancements) added by ModLangProvider. */
final class ExtraLang {
    static final Map<String, String> ENTRIES = new LinkedHashMap<>();

    static {
        ENTRIES.put("config.extrachests.title", "Extra Chests Settings");
        ENTRIES.put("config.extrachests.save_failed", "Could Not Save");
        ENTRIES.put("config.extrachests.local_wood", "Local Wood Chests");
        ENTRIES.put("config.extrachests.local_wood.tooltip", "Chests in newly generated structures use the wood of their biome. The loot stays the same. Structures can be left out in the config file (structures.blacklist).");
        ENTRIES.put("config.extrachests.dungeons", "Dungeon Chests");
        ENTRIES.put("config.extrachests.dungeons.tooltip", "Monster room chests use the wood of their biome too.");
        ENTRIES.put("config.extrachests.shipwrecks", "Shipwreck Chests");
        ENTRIES.put("config.extrachests.shipwrecks.tooltip", "Shipwreck chests use the wood the wreck is built from.");
        ENTRIES.put("config.extrachests.mineshaft_minecarts", "Mineshaft Minecarts");
        ENTRIES.put("config.extrachests.mineshaft_minecarts.tooltip", "Minecarts with Chest in mineshafts use the wood of their biome. Badlands mineshafts use dark oak, like their supports.");
        ENTRIES.put("config.extrachests.dock_boats", "Fisher Boats");
        ENTRIES.put("config.extrachests.dock_boats.tooltip", "Some fisher cottages in villages get a chest boat of the village's wood on nearby water, holding fisherman loot.");
        ENTRIES.put("config.extrachests.lid_sounds", "Wood Lid Sounds");
        ENTRIES.put("config.extrachests.lid_sounds.tooltip", "Bamboo, cherry, dark oak, mangrove, pale oak, crimson and warped chests add their wood's sound to the lid.");
        ENTRIES.put("config.extrachests.vehicle_sounds", "Boat and Minecart Lids");
        ENTRIES.put("config.extrachests.vehicle_sounds.tooltip", "Chest boats, chest rafts and minecarts from this mod play a lid sound when opened and closed.");
        ENTRIES.put("config.extrachests.lid_particles", "Lid Particles");
        ENTRIES.put("config.extrachests.lid_particles.tooltip", "Cherry, pale oak, mangrove, crimson and warped chests show particles when opened. Only on this computer.");
        ENTRIES.put("config.extrachests.copper_golems", "Copper Golems");
        ENTRIES.put("config.extrachests.copper_golems.tooltip", "Copper golems use these chests too, and put wood items in the chest of the same wood. Minecraft 26.1 and later.");
        ENTRIES.put("config.extrachests.chest_boats", "Chest Boats");
        ENTRIES.put("config.extrachests.chest_boats.tooltip", "Chest boats and chest rafts with a chest from this mod can be crafted. The creative tab changes after a restart.");
        ENTRIES.put("config.extrachests.ender_chest_boats", "Ender Chest Boats");
        ENTRIES.put("config.extrachests.ender_chest_boats.tooltip", "Boats and rafts with an ender chest can be crafted. The creative tab changes after a restart.");
        ENTRIES.put("config.extrachests.chest_minecarts", "Chest Minecarts");
        ENTRIES.put("config.extrachests.chest_minecarts.tooltip", "Minecarts with a chest from this mod can be crafted. The creative tab changes after a restart.");
        ENTRIES.put("config.extrachests.ender_chest_minecart", "Ender Chest Minecart");
        ENTRIES.put("config.extrachests.ender_chest_minecart.tooltip", "The Minecart with Ender Chest can be crafted. The creative tab changes after a restart.");
        ENTRIES.put("config.extrachests.fuel", "Fuel Time");
        ENTRIES.put("config.extrachests.fuel.tooltip", "Ticks a wooden chest burns in a furnace. 300 is the same as a vanilla chest. Needs a restart.");
        ENTRIES.put("config.extrachests.chest.tooltip", "When off, this chest, its trapped chest, boats and minecart can't be crafted and never replace structure chests. Ones already placed keep working.");
        ENTRIES.put("subtitles.extrachests.block.bamboo_chest.open", "Bamboo Chest opens");
        ENTRIES.put("subtitles.extrachests.block.bamboo_chest.close", "Bamboo Chest closes");
        ENTRIES.put("subtitles.extrachests.block.cherry_chest.open", "Cherry Chest opens");
        ENTRIES.put("subtitles.extrachests.block.cherry_chest.close", "Cherry Chest closes");
        ENTRIES.put("subtitles.extrachests.block.nether_wood_chest.open", "Nether Wood Chest opens");
        ENTRIES.put("subtitles.extrachests.block.nether_wood_chest.close", "Nether Wood Chest closes");
        ENTRIES.put("subtitles.extrachests.block.dark_oak_chest.open", "Dark Oak Chest opens");
        ENTRIES.put("subtitles.extrachests.block.dark_oak_chest.close", "Dark Oak Chest closes");
        ENTRIES.put("subtitles.extrachests.block.mangrove_chest.open", "Mangrove Chest opens");
        ENTRIES.put("subtitles.extrachests.block.mangrove_chest.close", "Mangrove Chest closes");
        ENTRIES.put("subtitles.extrachests.block.pale_oak_chest.open", "Pale Oak Chest creaks open");
        ENTRIES.put("subtitles.extrachests.block.pale_oak_chest.close", "Pale Oak Chest creaks shut");
        ENTRIES.put("subtitles.extrachests.entity.chest_vehicle.open", "Boat or minecart chest opens");
        ENTRIES.put("subtitles.extrachests.entity.chest_vehicle.close", "Boat or minecart chest closes");
        ENTRIES.put("subtitles.extrachests.entity.ender_chest_vehicle.open", "Ender Chest opens");
        ENTRIES.put("subtitles.extrachests.entity.ender_chest_vehicle.close", "Ender Chest closes");
        ENTRIES.put("advancements.extrachests.every_wood.title", "Every Wood");
        ENTRIES.put("advancements.extrachests.every_wood.description", "Place a chest of every wood");
        ENTRIES.put("advancements.extrachests.matching_set.title", "Matching Set");
        ENTRIES.put("advancements.extrachests.matching_set.description", "Ride a chest boat whose boat and chest are the same wood");
        ENTRIES.put("advancements.extrachests.local_goods.title", "Local Goods");
        ENTRIES.put("advancements.extrachests.local_goods.description", "Open a structure chest made of the local wood");
    }

    private ExtraLang() {}
}

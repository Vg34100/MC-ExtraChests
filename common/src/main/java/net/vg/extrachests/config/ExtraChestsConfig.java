package net.vg.extrachests.config;

import dev.architectury.platform.Platform;
import net.vg.extrachests.Extrachests;
import net.vg.extrachests.util.WoodType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Settings in {@code config/extrachests.properties}. World settings are read by the server (or the
 * single-player world) and re-read on every data pack reload ({@code /reload}); the lid particles
 * setting is read by each client.
 */
public final class ExtraChestsConfig {
    private ExtraChestsConfig() {}

    private static final Logger LOGGER = LogManager.getLogger("Extra Chests");

    /** Woods that have their own chest, in the order the config file lists them. */
    public static final WoodType[] CHEST_WOODS = {
            WoodType.SPRUCE, WoodType.BIRCH, WoodType.JUNGLE, WoodType.ACACIA, WoodType.DARK_OAK,
            WoodType.MANGROVE, WoodType.CHERRY, WoodType.PALE_OAK, WoodType.BAMBOO, WoodType.CRIMSON, WoodType.WARPED
    };

    public static final java.util.Set<WoodType> CHEST_WOODS_SET = java.util.Set.of(CHEST_WOODS);

    /** Biome to wood map used when nothing else is configured. */
    public static final String DEFAULT_BIOME_WOODS = String.join(",",
            "minecraft:taiga=spruce", "minecraft:snowy_taiga=spruce", "minecraft:old_growth_pine_taiga=spruce",
            "minecraft:old_growth_spruce_taiga=spruce", "minecraft:snowy_plains=spruce", "minecraft:ice_spikes=spruce",
            "minecraft:grove=spruce", "minecraft:snowy_slopes=spruce", "minecraft:windswept_forest=spruce",
            "minecraft:birch_forest=birch", "minecraft:old_growth_birch_forest=birch",
            "minecraft:jungle=jungle", "minecraft:sparse_jungle=jungle", "minecraft:bamboo_jungle=bamboo",
            "minecraft:savanna=acacia", "minecraft:savanna_plateau=acacia", "minecraft:windswept_savanna=acacia",
            "minecraft:dark_forest=dark_oak", "minecraft:pale_garden=pale_oak", "minecraft:mangrove_swamp=mangrove",
            "minecraft:cherry_grove=cherry", "minecraft:crimson_forest=crimson", "minecraft:warped_forest=warped");

    private static final ModConfigProvider PROVIDER = new ModConfigProvider(String.join("\n",
            "Extra Chests settings",
            "World settings are read by the server (or the single-player world) and re-read on /reload.",
            "On a multiplayer server the server's copy of this file decides them.",
            "Settings marked (restart) are only read when the game starts.",
            "A value that can't be read is replaced by its default and logged as a warning."));

    private static final Map<WoodType, ConfigSpec.Key<Boolean>> CHESTS = new EnumMap<>(WoodType.class);

    static {
        for (WoodType wood : CHEST_WOODS) {
            CHESTS.put(wood, PROVIDER.bool("chests." + wood.getName(), true, String.join("\n",
                    displayName(wood) + " chests. When false: the chest, trapped chest, chest boats and chest minecart",
                    "with this chest can't be crafted, are left out of the creative tab (restart) and never replace",
                    "structure chests. Ones that already exist keep working.",
                    "Default: true")));
        }
    }

    public static final ConfigSpec.Key<Boolean> CHEST_BOATS = PROVIDER.bool("boats.chest_boats", true, String.join("\n",
            "Chest boats and chest rafts with a wood chest from this mod (crafting and creative tab).",
            "Default: true"));
    public static final ConfigSpec.Key<Boolean> ENDER_CHEST_BOATS = PROVIDER.bool("boats.ender_chest_boats", true, String.join("\n",
            "Boats and rafts carrying an ender chest (crafting and creative tab).",
            "Default: true"));
    public static final ConfigSpec.Key<Boolean> CHEST_MINECARTS = PROVIDER.bool("minecarts.chest_minecarts", true, String.join("\n",
            "Minecarts with a wood chest from this mod (crafting and creative tab).",
            "Default: true"));
    public static final ConfigSpec.Key<Boolean> ENDER_CHEST_MINECART = PROVIDER.bool("minecarts.ender_chest_minecart", true, String.join("\n",
            "Minecart with an ender chest (crafting and creative tab).",
            "Default: true"));
    public static final ConfigSpec.Key<Boolean> LOCAL_WOOD = PROVIDER.bool("structures.local_wood", true, String.join("\n",
            "Chests in newly generated structures use the wood of the biome they stand in (taiga villages get",
            "spruce chests, jungle temples jungle chests, and so on). The loot stays the same.",
            "Default: true"));
    public static final ConfigSpec.Key<String> BLACKLIST = PROVIDER.string("structures.blacklist", "", String.join("\n",
            "Structures that keep vanilla's oak chests, as structure ids separated by commas.",
            "Example: structures.blacklist=minecraft:trial_chambers,minecraft:village_taiga",
            "Default: empty (every structure)"));
    public static final ConfigSpec.Key<Boolean> DUNGEONS = PROVIDER.bool("structures.dungeons", true, String.join("\n",
            "Monster room (dungeon) chests use the biome's wood too.",
            "Default: true"));
    public static final ConfigSpec.Key<Boolean> SHIPWRECKS = PROVIDER.bool("structures.shipwrecks", true, String.join("\n",
            "Shipwreck chests use the wood the wreck is built from instead of the biome's.",
            "Default: true"));
    public static final ConfigSpec.Key<Boolean> MINESHAFT_CARTS = PROVIDER.bool("structures.mineshaft_minecarts", true, String.join("\n",
            "Chest minecarts in mineshafts use the biome's wood (badlands mineshafts: dark oak, like their supports).",
            "Default: true"));
    public static final ConfigSpec.Key<Boolean> DOCK_BOATS = PROVIDER.bool("structures.village_dock_boats", true, String.join("\n",
            "Half of the fisher cottages in spruce, acacia, birch, jungle, dark oak, cherry or other mapped-wood villages",
            "get a chest boat of that wood on nearby water, holding fisherman loot.",
            "Default: true"));
    public static final ConfigSpec.Key<String> BIOME_WOODS = PROVIDER.string("structures.biome_woods", DEFAULT_BIOME_WOODS, String.join("\n",
            "Which wood each biome uses for structure chests, as biome=wood pairs separated by commas.",
            "Modded biomes work too. Biomes not listed keep the oak chest.",
            "Woods: spruce, birch, jungle, acacia, dark_oak, mangrove, cherry, pale_oak, bamboo, crimson, warped",
            "Default: the vanilla wooded biomes, as below"));
    public static final ConfigSpec.Key<Boolean> COPPER_GOLEMS = PROVIDER.bool("copper_golems.use_wood_chests", true, String.join("\n",
            "Copper golems sort items into this mod's chests as well as vanilla chests (Minecraft 26.1 and later).",
            "Default: true"));
    public static final ConfigSpec.Key<Integer> FUEL_TICKS = PROVIDER.integer("fuel.burn_time", 300, 0, 32000, String.join("\n",
            "Ticks a wooden chest burns in a furnace (restart). Crimson and warped chests never burn.",
            "300 is the same as a vanilla chest, 0 makes them not fuel.",
            "Range: 0 to 32000. Default: 300"));
    public static final ConfigSpec.Key<Boolean> LID_SOUNDS = PROVIDER.bool("sounds.wood_lid_sounds", true, String.join("\n",
            "Bamboo, cherry, crimson and warped chests add their wood's sound to the lid opening and closing.",
            "Default: true"));
    public static final ConfigSpec.Key<Boolean> VEHICLE_SOUNDS = PROVIDER.bool("sounds.vehicle_lid_sounds", true, String.join("\n",
            "Chest boats and chest minecarts from this mod play a lid sound when opened and closed.",
            "Default: true"));
    public static final ConfigSpec.Key<Boolean> LID_PARTICLES = PROVIDER.bool("client.lid_particles", true, String.join("\n",
            "Client only. Cherry chests drop petals and crimson and warped chests puff spores when opened.",
            "Default: true"));

    private static SimpleConfig config;
    private static volatile Map<String, WoodType> biomeWoods = Map.of();
    private static volatile java.util.Set<String> blacklist = java.util.Set.of();

    private static String displayName(WoodType wood) {
        String name = wood.getDisplayName();
        return name.isEmpty() ? name : name.charAt(0) + name.substring(1).toLowerCase(Locale.ROOT);
    }

    public static synchronized SimpleConfig config() {
        if (config == null) load();
        return config;
    }

    private static void load() {
        config = SimpleConfig.of(Platform.getConfigFolder().resolve(Extrachests.MOD_ID + ".properties"))
                .provider(PROVIDER).diagnostic(LOGGER::warn).request();
        cache();
    }

    /** Re-reads the file (data pack reload on the server). */
    public static synchronized void reload() {
        load();
    }

    public static <T> T get(ConfigSpec.Key<T> key) {
        return config().get(key);
    }

    public static synchronized <T> void set(ConfigSpec.Key<T> key, T value) {
        config().set(key, value);
    }

    public static synchronized void save() throws IOException {
        config().saveChecked();
        cache();
    }

    public static ConfigSpec.Key<Boolean> chestKey(WoodType wood) {
        return CHESTS.get(wood);
    }

    /** Woods without a switch (oak, which is vanilla's) are always on. */
    public static boolean chestEnabled(WoodType wood) {
        ConfigSpec.Key<Boolean> key = wood == null ? null : CHESTS.get(wood);
        return key == null || get(key);
    }

    /** Biome id ("minecraft:taiga") to wood. */
    public static Map<String, WoodType> biomeWoods() {
        config();
        return biomeWoods;
    }

    /** Structure id ("minecraft:trial_chambers") that keeps vanilla chests. */
    public static boolean blacklisted(String structure) {
        config();
        return structure != null && blacklist.contains(structure);
    }

    private static void cache() {
        java.util.Set<String> skip = new java.util.HashSet<>();
        for (String raw : config.get(BLACKLIST).split(",")) {
            String id = raw.strip().toLowerCase(Locale.ROOT);
            if (id.isEmpty()) continue;
            skip.add(id.contains(":") ? id : "minecraft:" + id);
        }
        blacklist = java.util.Set.copyOf(skip);
        Map<String, WoodType> map = new LinkedHashMap<>();
        String text = config.get(BIOME_WOODS);
        for (String raw : text.split(",")) {
            String pair = raw.strip();
            if (pair.isEmpty()) continue;
            int equals = pair.indexOf('=');
            WoodType wood = equals < 1 ? null : woodNamed(pair.substring(equals + 1).strip());
            if (wood == null) {
                LOGGER.warn("Ignoring '{}' in structures.biome_woods: expected biome=wood", pair);
                continue;
            }
            String biome = pair.substring(0, equals).strip().toLowerCase(Locale.ROOT);
            if (!biome.contains(":")) biome = "minecraft:" + biome;
            map.put(biome, wood);
        }
        biomeWoods = Collections.unmodifiableMap(map);
    }

    private static WoodType woodNamed(String name) {
        for (WoodType wood : CHEST_WOODS) if (wood.getName().equalsIgnoreCase(name)) return wood;
        return null;
    }
}

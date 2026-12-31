package net.vg.extrachests.config;

import net.vg.extrachests.Extrachests;
import net.vg.extrachests.util.WoodType;

/**
 * Which of this mod's items the config switched off, by item id path (recipe ids are the same as
 * the item ids). Switched-off items still exist so worlds keep them; they just can't be crafted
 * and are left out of the creative tab.
 */
public final class EnabledContent {
    private EnabledContent() {}

    public static boolean enabled(String path) {
        path = path.substring(path.lastIndexOf('/') + 1);
        if (path.equals("ender_chest_minecart")) return ExtraChestsConfig.get(ExtraChestsConfig.ENDER_CHEST_MINECART);
        if (path.endsWith("_chest_minecart")) {
            return ExtraChestsConfig.get(ExtraChestsConfig.CHEST_MINECARTS)
                    && ExtraChestsConfig.chestEnabled(wood(path.substring(0, path.length() - "_chest_minecart".length())));
        }
        if (path.endsWith("_ender_chest_boat") || (path.startsWith("bamboo_raft_ender_") && path.endsWith("_chest"))) {
            return ExtraChestsConfig.get(ExtraChestsConfig.ENDER_CHEST_BOATS);
        }
        if (path.endsWith("_chest_boat")) {
            String combo = path.substring(0, path.length() - "_chest_boat".length());
            return ExtraChestsConfig.get(ExtraChestsConfig.CHEST_BOATS) && ExtraChestsConfig.chestEnabled(chestWoodOfCombo(combo));
        }
        if (path.startsWith("bamboo_raft_") && path.endsWith("_chest")) {
            String chest = path.substring("bamboo_raft_".length(), path.length() - "_chest".length());
            return ExtraChestsConfig.get(ExtraChestsConfig.CHEST_BOATS) && ExtraChestsConfig.chestEnabled(wood(chest));
        }
        if (path.endsWith("_trapped_chest")) return ExtraChestsConfig.chestEnabled(wood(path.substring(0, path.length() - "_trapped_chest".length())));
        if (path.endsWith("_chest")) return ExtraChestsConfig.chestEnabled(wood(path.substring(0, path.length() - "_chest".length())));
        return true;
    }

    /** For recipe ids: only this mod's namespace is ever switched off. */
    public static boolean recipeEnabled(String namespace, String path) {
        return !Extrachests.MOD_ID.equals(namespace) || enabled(path);
    }

    /** Chest wood of a chest boat / raft / minecart id path, or null (ender chest or not a vehicle). */
    public static WoodType chestWoodOf(String path) {
        if (path.contains("ender_chest")) return null;
        if (path.endsWith("_chest_minecart")) return wood(path.substring(0, path.length() - "_chest_minecart".length()));
        if (path.endsWith("_chest_boat")) return chestWoodOfCombo(path.substring(0, path.length() - "_chest_boat".length()));
        if (path.startsWith("bamboo_raft_") && path.endsWith("_chest")) return wood(path.substring("bamboo_raft_".length(), path.length() - "_chest".length()));
        return null;
    }

    /** "<boat>_<chest>" where both may contain underscores: the chest wood is the longest matching suffix. */
    private static WoodType chestWoodOfCombo(String combo) {
        WoodType best = null;
        for (WoodType wood : ExtraChestsConfig.CHEST_WOODS) {
            String suffix = "_" + wood.getName();
            if (combo.endsWith(suffix) && (best == null || wood.getName().length() > best.getName().length())) best = wood;
        }
        return best;
    }

    private static WoodType wood(String name) {
        for (WoodType wood : WoodType.values()) if (wood.getName().equals(name)) return wood;
        return null;
    }
}

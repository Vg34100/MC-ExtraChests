package net.vg.extrachests.util;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.vg.extrachests.Extrachests;

public enum WoodType {
    OAK("oak"),
    BIRCH("birch"),
    SPRUCE("spruce"),
    JUNGLE("jungle"),
    ACACIA("acacia"),
    DARK_OAK("dark_oak"),
    MANGROVE("mangrove"),
    CHERRY("cherry"),
    PALE_OAK("pale_oak"),
    BAMBOO("bamboo"),
    CRIMSON("crimson"),
    WARPED("warped");

    private final String name;

    WoodType(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    /** Crimson and warped wood: no lava fire, no furnace fuel (same as their planks). */
    public boolean isNetherWood() {
        return this == CRIMSON || this == WARPED;
    }

    /** Break, place and step sounds of the matching planks. */
    public SoundType soundType() {
        return switch (this) {
            case CHERRY -> SoundType.CHERRY_WOOD;
            case BAMBOO -> SoundType.BAMBOO_WOOD;
            case CRIMSON, WARPED -> SoundType.NETHER_WOOD;
            default -> SoundType.WOOD;
        };
    }

    /** Map colour of the matching planks. */
    public MapColor mapColor() {
        return switch (this) {
            case OAK -> MapColor.WOOD;
            case SPRUCE -> MapColor.PODZOL;
            case BIRCH -> MapColor.SAND;
            case JUNGLE -> MapColor.DIRT;
            case ACACIA -> MapColor.COLOR_ORANGE;
            case DARK_OAK -> MapColor.COLOR_BROWN;
            case MANGROVE -> MapColor.COLOR_RED;
            case CHERRY -> MapColor.TERRACOTTA_WHITE;
            case PALE_OAK -> MapColor.QUARTZ;
            case BAMBOO -> MapColor.COLOR_YELLOW;
            case CRIMSON -> MapColor.CRIMSON_STEM;
            case WARPED -> MapColor.WARPED_STEM;
        };
    }

    public String getTranslationKey(boolean isTrapped, boolean isDouble) {
        StringBuilder key = new StringBuilder("container.");
        key.append(Extrachests.MOD_ID).append(".");
        key.append(name);
        if (isTrapped) {
            key.append("_trapped");
        }
        key.append("_chest");
        if (isDouble) {
            key.append("Double");
        }
        return key.toString();
    }

    public String getTextureLocation(boolean isTrapped, String variant) {
        StringBuilder texture = new StringBuilder(name);
        if (isTrapped) {
            texture.append("_trapped");
        }
        if (variant != null && !variant.isEmpty()) {
            texture.append("_").append(variant);
        }
        return texture.toString();
    }

    public String getDisplayName() {
        // Convert "dark_oak" -> "Dark Oak", "spruce" -> "Spruce", etc.
        return java.util.Arrays.stream(name.split("_"))
                .map(word -> word.substring(0, 1).toUpperCase() + word.substring(1))
                .collect(java.util.stream.Collectors.joining(" "));
    }

    public String getBlockTranslationKey(boolean isTrapped) {
        StringBuilder key = new StringBuilder("block.");
        key.append(Extrachests.MOD_ID).append(".");
        key.append(name);
        if (isTrapped) {
            key.append("_trapped");
        }
        key.append("_chest");
        return key.toString();
    }

    public String getItemTranslationKey(boolean isTrapped) {
        StringBuilder key = new StringBuilder("item.");
        key.append(Extrachests.MOD_ID).append(".");
        key.append(name);
        if (isTrapped) {
            key.append("_trapped");
        }
        key.append("_chest");
        return key.toString();
    }
}
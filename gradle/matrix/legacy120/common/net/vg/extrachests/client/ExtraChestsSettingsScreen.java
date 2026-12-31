package net.vg.extrachests.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.OptionsList;
import net.minecraft.client.gui.screens.OptionsSubScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.vg.extrachests.Extrachests;
import net.vg.extrachests.config.ConfigSpec;
import net.vg.extrachests.config.ExtraChestsConfig;
import net.vg.extrachests.registry.ModChestRegistries;
import net.vg.extrachests.util.WoodType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Extra Chests' settings on the suite's vanilla OptionsSubScreen standard, shared by Mod Menu, NeoForge
 * and Forge. Edits are a draft: Done saves config/extrachests.properties, Cancel discards. The biome
 * list and the structure blacklist are text and only editable in the file.
 * 1.20.1 copy: OptionsSubScreen has no list or footer layout yet.
 */
public final class ExtraChestsSettingsScreen extends OptionsSubScreen {
    private final Map<ConfigSpec.Key<?>, Object> draft = new HashMap<>();
    private Button done;
    private OptionsList list;

    public ExtraChestsSettingsScreen(Screen parent) {
        super(parent, Minecraft.getInstance().options, Component.translatable("config.extrachests.title"));
    }

    @SuppressWarnings("unchecked")
    private <T> T value(ConfigSpec.Key<T> key) {
        return (T) draft.getOrDefault(key, ExtraChestsConfig.get(key));
    }

    private OptionInstance<Boolean> bool(String name, ConfigSpec.Key<Boolean> key) {
        return SettingsOptions.bool("config.extrachests." + name, Component.translatable("config.extrachests." + name + ".tooltip"),
                value(key), v -> draft.put(key, v));
    }

    private OptionInstance<?>[] options() {
        List<OptionInstance<?>> out = new ArrayList<>();
        out.add(bool("local_wood", ExtraChestsConfig.LOCAL_WOOD));
        out.add(bool("dungeons", ExtraChestsConfig.DUNGEONS));
        out.add(bool("shipwrecks", ExtraChestsConfig.SHIPWRECKS));
        out.add(bool("mineshaft_minecarts", ExtraChestsConfig.MINESHAFT_CARTS));
        out.add(bool("dock_boats", ExtraChestsConfig.DOCK_BOATS));
        out.add(bool("lid_sounds", ExtraChestsConfig.LID_SOUNDS));
        out.add(bool("vehicle_sounds", ExtraChestsConfig.VEHICLE_SOUNDS));
        out.add(bool("lid_particles", ExtraChestsConfig.LID_PARTICLES));
        out.add(bool("copper_golems", ExtraChestsConfig.COPPER_GOLEMS));
        out.add(bool("chest_boats", ExtraChestsConfig.CHEST_BOATS));
        out.add(bool("ender_chest_boats", ExtraChestsConfig.ENDER_CHEST_BOATS));
        out.add(bool("chest_minecarts", ExtraChestsConfig.CHEST_MINECARTS));
        out.add(bool("ender_chest_minecart", ExtraChestsConfig.ENDER_CHEST_MINECART));
        int fuel = Math.min(100, Math.round(value(ExtraChestsConfig.FUEL_TICKS) / 50.0F));
        out.add(new OptionInstance<>("config.extrachests.fuel", OptionInstance.cachedConstantTooltip(Component.translatable("config.extrachests.fuel.tooltip")),
                (label, v) -> Component.translatable("options.generic_value", label,
                        v == 0 ? CommonComponents.OPTION_OFF : Component.literal(Integer.toString(v * 50))),
                new OptionInstance.IntRange(0, 100), fuel, v -> draft.put(ExtraChestsConfig.FUEL_TICKS, v * 50)));
        for (WoodType wood : ExtraChestsConfig.CHEST_WOODS) {
            if (!ModChestRegistries.chestBlocks().containsKey(wood)) continue; // pale oak before 1.21.4
            ConfigSpec.Key<Boolean> key = ExtraChestsConfig.chestKey(wood);
            out.add(SettingsOptions.bool("block." + Extrachests.MOD_ID + "." + wood.getName() + "_chest",
                    Component.translatable("config.extrachests.chest.tooltip"), value(key), v -> draft.put(key, v)));
        }
        return out.toArray(new OptionInstance<?>[0]);
    }

    @Override
    protected void init() {
        list = new OptionsList(minecraft, width, height, 32, height - 32, 25);
        list.addSmall(options());
        addWidget(list);
        done = addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds(width / 2 - 155, height - 27, 150, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> cancel())
                .bounds(width / 2 + 5, height - 27, 150, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        basicListRender(graphics, list, mouseX, mouseY, delta);
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void onClose() {
        try {
            draft.forEach((key, value) -> ExtraChestsConfig.set((ConfigSpec.Key) key, value));
            ExtraChestsConfig.save();
        } catch (Exception failure) {
            org.apache.logging.log4j.LogManager.getLogger("Extra Chests").error("Extra Chests settings could not be saved", failure);
            if (done != null) done.setMessage(Component.translatable("config.extrachests.save_failed"));
            return;
        }
        super.onClose();
    }

    private void cancel() {
        super.onClose();
    }
}

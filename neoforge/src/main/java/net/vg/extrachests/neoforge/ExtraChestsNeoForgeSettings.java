package net.vg.extrachests.neoforge;

import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.vg.extrachests.client.ExtraChestsSettingsScreen;

/** Client only: the "Config" button in NeoForge's mod list opens Extra Chests' settings. */
public final class ExtraChestsNeoForgeSettings {
    private ExtraChestsNeoForgeSettings() {}

    public static void register(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> new ExtraChestsSettingsScreen(parent));
    }
}

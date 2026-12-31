package net.vg.extrachests.fabric.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.vg.extrachests.client.ExtraChestsSettingsScreen;

/** Loaded by Mod Menu's optional entrypoint, never by the common initializer. */
public final class ExtraChestsModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() { return ExtraChestsSettingsScreen::new; }
}

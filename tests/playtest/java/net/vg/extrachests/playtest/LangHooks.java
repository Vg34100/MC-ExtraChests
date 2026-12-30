package net.vg.extrachests.playtest;

import net.minecraft.client.Minecraft;
import net.vg.playtest.Playtest;

/** Language switching for translation screenshots (test only). */
public final class LangHooks {
    private LangHooks() {}

    /** client ...#set CODE : select a game language and reload resources, like the language screen does. */
    public static void set(Minecraft mc, String args) { // playtest-allow: setup: pick the game language for translation screenshots
        String code = args.trim();
        mc.options.languageCode = code;
        mc.getLanguageManager().setSelected(code);
        mc.reloadResourcePacks();
        Playtest.note("language -> " + code);
    }

    /** expect ...#ready CODE : true once CODE is selected and the resource reload overlay is gone. */
    public static boolean ready(Minecraft mc, String args) {
        //#if >=26.3
        //boolean loading = mc.gui.overlay() != null;
        //#else
        boolean loading = mc.getOverlay() != null;
        //#endif
        return !loading && args.trim().equals(mc.getLanguageManager().getSelected());
    }
}

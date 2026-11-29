package net.vg.extrachests.playtest;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.vg.playtest.Playtest;

/** Mangrove chest checks (test only, never shipped). */
public final class MangroveHooks {
    private MangroveHooks() {}

    /** "id id ...": the server has every one of these recipes loaded. */
    public static boolean recipes(Minecraft mc, String args) {
        var server = mc.getSingleplayerServer();
        //#if >=1.21
        List<String> ids = server.getRecipeManager().getRecipes().stream().map(h -> h.id().toString()).toList();
        //#else
        //List<String> ids = server.getRecipeManager().getRecipes().stream().map(r -> r.getId().toString()).toList();
        //#endif
        boolean all = true;
        for (String want : args.trim().split("\\s+")) {
            boolean found = ids.stream().anyMatch(id -> id.contains(want));
            Playtest.note("recipe " + want + " -> " + found);
            all &= found;
        }
        return all;
    }
}

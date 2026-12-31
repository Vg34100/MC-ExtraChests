package net.vg.extrachests.mixin;

import com.google.gson.JsonElement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.crafting.RecipeManager;
import net.vg.extrachests.config.EnabledContent;
import net.vg.extrachests.config.ExtraChestsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

/** Legacy: recipes of items the config switched off are dropped on every data pack load (start and /reload). */
@Mixin(RecipeManager.class)
public abstract class RecipeManagerMixin {
    @Inject(method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
            at = @At("HEAD"))
    private void extrachests$dropDisabled(Map<ResourceLocation, JsonElement> recipes, ResourceManager resources, ProfilerFiller profiler, CallbackInfo ci) {
        ExtraChestsConfig.reload();
        recipes.keySet().removeIf(id -> !EnabledContent.recipeEnabled(id.getNamespace(), id.getPath()));
    }
}

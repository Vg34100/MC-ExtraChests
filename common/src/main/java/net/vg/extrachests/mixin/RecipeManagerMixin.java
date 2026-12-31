package net.vg.extrachests.mixin;

import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;
import net.vg.extrachests.config.EnabledContent;
import net.vg.extrachests.config.ExtraChestsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.List;

/** Recipes of items the config switched off are dropped on every data pack load (start and /reload). */
@Mixin(RecipeManager.class)
public abstract class RecipeManagerMixin {
    @ModifyVariable(method = "apply(Lnet/minecraft/world/item/crafting/RecipeMap;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
            at = @At("HEAD"), argsOnly = true)
    private RecipeMap extrachests$dropDisabled(RecipeMap recipes) {
        ExtraChestsConfig.reload();
        List<RecipeHolder<?>> kept = recipes.values().stream()
                .filter(holder -> EnabledContent.recipeEnabled(holder.id().identifier().getNamespace(), holder.id().identifier().getPath()))
                .toList();
        return kept.size() == recipes.values().size() ? recipes : RecipeMap.create(kept);
    }
}

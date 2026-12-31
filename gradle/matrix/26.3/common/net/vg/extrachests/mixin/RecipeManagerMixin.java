package net.vg.extrachests.mixin;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMultimap;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;
import net.vg.extrachests.config.EnabledContent;
import net.vg.extrachests.config.ExtraChestsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.lang.reflect.Constructor;

/** 26.3: recipes are a reloadable registry; drop switched-off ones when the manager is built (start and /reload). */
@Mixin(RecipeManager.class)
public abstract class RecipeManagerMixin {
    @Redirect(method = "<init>", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/crafting/RecipeMap;create(Lnet/minecraft/core/HolderLookup;)Lnet/minecraft/world/item/crafting/RecipeMap;"))
    private RecipeMap extrachests$dropDisabled(HolderLookup<Recipe<?>> lookup) {
        RecipeMap recipes = RecipeMap.create(lookup);
        ExtraChestsConfig.reload();
        ImmutableMultimap.Builder<net.minecraft.world.item.crafting.RecipeType<?>, RecipeHolder<?>> byType = ImmutableMultimap.builder();
        ImmutableMap.Builder<net.minecraft.resources.ResourceKey<Recipe<?>>, RecipeHolder<?>> byKey = ImmutableMap.builder();
        int dropped = 0;
        for (RecipeHolder<?> holder : recipes.values()) {
            if (!EnabledContent.recipeEnabled(holder.id().identifier().getNamespace(), holder.id().identifier().getPath())) {
                dropped++;
                continue;
            }
            byType.put(holder.value().getType(), holder);
            byKey.put(holder.id(), holder);
        }
        if (dropped == 0) return recipes;
        try {
            Constructor<RecipeMap> make = RecipeMap.class.getDeclaredConstructor(com.google.common.collect.Multimap.class, java.util.Map.class);
            make.setAccessible(true);
            return make.newInstance(byType.build(), byKey.build());
        } catch (ReflectiveOperationException | RuntimeException e) {
            org.apache.logging.log4j.LogManager.getLogger("Extra Chests").warn("Could not leave out switched-off recipes: {}", e.toString());
            return recipes;
        }
    }
}

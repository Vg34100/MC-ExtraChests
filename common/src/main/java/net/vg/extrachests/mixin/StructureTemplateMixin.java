package net.vg.extrachests.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.vg.extrachests.util.LocalWoodChests;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * Template structures (villages, igloos, outposts, ruined portals, bastions, ...): after every processor ran,
 * vanilla chests become the local wood's. Vanilla calls the 5-argument method, Forge/NeoForge the 6-argument one.
 */
@Mixin(StructureTemplate.class)
public abstract class StructureTemplateMixin {
    @Inject(method = "processBlockInfos(Lnet/minecraft/world/level/ServerLevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructurePlaceSettings;Ljava/util/List;)Ljava/util/List;",
            at = @At("RETURN"), cancellable = true, require = 0)
    private static void extrachests$localWood(ServerLevelAccessor level, BlockPos offset, BlockPos pos, StructurePlaceSettings settings,
                                              List<StructureTemplate.StructureBlockInfo> infos,
                                              CallbackInfoReturnable<List<StructureTemplate.StructureBlockInfo>> cir) {
        List<StructureTemplate.StructureBlockInfo> result = cir.getReturnValue();
        List<StructureTemplate.StructureBlockInfo> swapped = LocalWoodChests.swap(level, settings, result);
        if (swapped != result) cir.setReturnValue(swapped);
    }

    @Inject(method = "processBlockInfos(Lnet/minecraft/world/level/ServerLevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructurePlaceSettings;Ljava/util/List;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplate;)Ljava/util/List;",
            at = @At("RETURN"), cancellable = true, require = 0)
    private static void extrachests$localWoodLoader(ServerLevelAccessor level, BlockPos offset, BlockPos pos, StructurePlaceSettings settings,
                                                    List<StructureTemplate.StructureBlockInfo> infos, StructureTemplate template,
                                                    CallbackInfoReturnable<List<StructureTemplate.StructureBlockInfo>> cir) {
        List<StructureTemplate.StructureBlockInfo> result = cir.getReturnValue();
        List<StructureTemplate.StructureBlockInfo> swapped = LocalWoodChests.swap(level, settings, result);
        if (swapped != result) cir.setReturnValue(swapped);
    }
}

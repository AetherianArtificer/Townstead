package com.aetherianartificer.townstead.mixin;

import net.conczin.mca.server.world.data.VillageManager;
import org.spongepowered.asm.mixin.Mixin;
//? if <1.21 {
/*import com.aetherianartificer.townstead.mixin.accessor.VillageManagerAccessor;
import com.aetherianartificer.townstead.recognition.OptionalBuildingRecognition;
import com.llamalad7.mixinextras.sugar.Local;
import net.conczin.mca.server.world.data.Building;
import net.conczin.mca.server.world.data.Village;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
*///?}

/**
 * Makes MCA's Full Scan rescan each room from where it was first scanned, before the floor system
 * (gated in TownsteadMixinPlugin). MCA rescans from the room's centre, but every room's first
 * scan point counts as taken, so a room added from anywhere but its centre runs into its own
 * point, fails as an overlap, and is deleted.
 *
 * <p>Empty on 1.21.1: MCA's floor system refreshes floors and restores the village when one fails.</p>
 */
@Mixin(VillageManager.class)
public abstract class VillageManagerFullScanSourceMixin {
    //? if <1.21 {
    /*@ModifyVariable(method = "processBuilding(Lnet/minecraft/core/BlockPos;ZZLjava/lang/String;)Lnet/conczin/mca/server/world/data/Building$validationResult;",
            at = @At("HEAD"), argsOnly = true, ordinal = 0, remap = false, require = 0)
    private BlockPos townstead$rescanFromSource(BlockPos pos, @Local(argsOnly = true, ordinal = 0) boolean enforce) {
        if (!enforce || pos == null) return pos;
        ServerLevel level = ((VillageManagerAccessor) (Object) this).townstead$world();
        Village village = ((VillageManager) (Object) this).findNearestVillage(pos, Village.MERGE_MARGIN).orElse(null);
        if (level == null || village == null) return pos;
        for (Building building : village.getBuildings().values()) {
            if (!pos.equals(building.getCenter()) || building.getBuildingType().grouped()) continue;
            // Open-air sites are judged by Townstead's own recheck, from their centre.
            if (OptionalBuildingRecognition.isOpenAirSite(level, village, building)) continue;
            BlockPos source = building.getSourceBlock();
            return source == null ? pos : source;
        }
        return pos;
    }
    *///?}
}

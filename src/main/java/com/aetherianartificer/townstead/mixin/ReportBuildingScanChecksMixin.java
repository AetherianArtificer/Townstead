package com.aetherianartificer.townstead.mixin;

import net.conczin.mca.network.c2s.ReportBuildingMessage;
import org.spongepowered.asm.mixin.Mixin;
//? if <1.21 {
/*import com.aetherianartificer.townstead.mixin.accessor.VillageManagerAccessor;
import com.aetherianartificer.townstead.recognition.BuildingChecks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.conczin.mca.server.world.data.Building;
import net.conczin.mca.server.world.data.BuildingScanResult;
import net.conczin.mca.server.world.data.VillageManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
*///?}

/**
 * Add Building does not offer a type whose Townstead checks fail (a Town Hall with no Council
 * Table). When only one type passes, it is committed as if the player had chosen it: MCA's own
 * pick ignores Townstead's checks and would take the lower tier of a family. When every type
 * fails, MCA's list is kept and the reconciler moves the room to a passing type afterwards.
 *
 * <p>Empty on 1.21.1: RoomWorkflowBuildingMatchingMixin does the same on MCA's floor system.</p>
 */
@Mixin(ReportBuildingMessage.class)
public abstract class ReportBuildingScanChecksMixin {
    //? if <1.21 {
    /*@Unique
    private String townstead$onlyPassingType;

    @WrapOperation(method = "receive",
            at = @At(value = "INVOKE", target = "Lnet/conczin/mca/server/world/data/VillageManager;analyzeBuilding(Lnet/minecraft/core/BlockPos;Z)Lnet/conczin/mca/server/world/data/BuildingScanResult;"),
            remap = false, require = 0)
    private BuildingScanResult townstead$offerPassingTypes(VillageManager manager, BlockPos pos, boolean strictScan,
                                                           Operation<BuildingScanResult> original) {
        townstead$onlyPassingType = null;
        BuildingScanResult scan = original.call(manager, pos, strictScan);
        if (scan.result() == Building.validationResult.OVERLAP) {
            // Re-adding a room from anywhere but where it was first added runs into that first
            // point, which counts as taken. Rescan from it, so MCA updates the room in place.
            Building existing = manager.getBlockedResult(pos).existingBuilding();
            BlockPos source = existing == null ? null : existing.getSourceBlock();
            if (source != null && !source.equals(pos)) scan = original.call(manager, source, strictScan);
        }
        BuildingScanResult found = scan;
        if (found.result() != Building.validationResult.SUCCESS || found.village() == null
                || found.matchingTypes().size() < 2) return found;
        ServerLevel level = ((VillageManagerAccessor) (Object) manager).townstead$world();
        if (level == null) return found;
        java.util.List<String> passing = found.matchingTypes().stream()
                .filter(name -> BuildingChecks.failure(level, found.village(), found.building(), name) == null)
                .toList();
        if (passing.isEmpty() || passing.size() == found.matchingTypes().size()) return found;
        if (passing.size() == 1) townstead$onlyPassingType = passing.get(0);
        return new BuildingScanResult(found.result(), found.source(), found.strictScan(),
                found.building(), passing, found.village());
    }

    @WrapOperation(method = "receive",
            at = @At(value = "INVOKE", target = "Lnet/conczin/mca/server/world/data/VillageManager;commitBuilding(Lnet/conczin/mca/server/world/data/BuildingScanResult;Ljava/lang/String;)Lnet/conczin/mca/server/world/data/Building$validationResult;"),
            remap = false, require = 0)
    private Building.validationResult townstead$commitOnlyPassingType(VillageManager manager, BuildingScanResult scan,
                                                                     String forcedType,
                                                                     Operation<Building.validationResult> original) {
        String only = townstead$onlyPassingType;
        townstead$onlyPassingType = null;
        return original.call(manager, scan, forcedType == null && only != null ? only : forcedType);
    }
    *///?}
}

package com.aetherianartificer.townstead.mixin;

import com.aetherianartificer.townstead.client.catalog.CatalogDataLoader;
import com.aetherianartificer.townstead.compat.mca.BuildingCandidatePolicy;
import com.aetherianartificer.townstead.compat.mca.RoomFormPolicy;
import com.aetherianartificer.townstead.recognition.BuildingEnclosurePolicies;
import net.conczin.mca.resources.data.BuildingType;
import net.conczin.mca.server.world.data.Building;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Applies catalog supersession to MCA's authoritative building recognition candidates. */
@Mixin(Building.class)
public abstract class BuildingMatchingMixin {
    @Inject(method = "matchesType", at = @At("HEAD"), cancellable = true,
            remap = false, require = 0)
    private void townstead$rejectForcedSupersededType(
            BuildingType type, CallbackInfoReturnable<Boolean> cir) {
        if (type != null && CatalogDataLoader.isActiveSupersededBuildingType(type.name())) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "getMatchingTypes", at = @At("RETURN"), cancellable = true,
            remap = false, require = 0)
    private void townstead$removeSupersededRecognitionCandidates(
            CallbackInfoReturnable<List<BuildingType>> cir) {
        List<BuildingType> original = cir.getReturnValue();
        if (original == null || original.isEmpty()) return;

        List<String> permittedNames = CatalogDataLoader
                .withoutActiveSupersededBuildingTypesForRecognition(
                        original.stream().map(BuildingType::name).toList());
        if (permittedNames.size() == original.size()) return;

        Set<String> permitted = new HashSet<>(permittedNames);
        cir.setReturnValue(original.stream()
                .filter(type -> permitted.contains(type.name()))
                .toList());
    }

    /** Open-air-only types are never rooms, whichever of MCA's matching paths asks. */
    @Inject(method = "getMatchingTypes", at = @At("RETURN"), cancellable = true,
            remap = false, require = 0)
    private void townstead$roomFormOnly(CallbackInfoReturnable<List<BuildingType>> cir) {
        if (townstead$isOpenAirRecord()) return;
        List<BuildingType> filtered = RoomFormPolicy.filter(cir.getReturnValue());
        if (filtered != cir.getReturnValue()) cir.setReturnValue(filtered);
    }

    @Inject(method = "getVisibleMatchingTypes", at = @At("RETURN"), cancellable = true,
            remap = false, require = 0)
    private void townstead$visibleRoomFormOnly(CallbackInfoReturnable<List<BuildingType>> cir) {
        if (townstead$isOpenAirRecord()) return;
        List<BuildingType> filtered = RoomFormPolicy.filter(cir.getReturnValue());
        if (filtered != cir.getReturnValue()) cir.setReturnValue(filtered);
    }

    /**
     * Townstead's open-air sites are stored as non-strict records of a type that allows open air.
     * Every other scan is a room, strict or not: some MCA builds scan Add Building non-strictly.
     */
    private boolean townstead$isOpenAirRecord() {
        Building self = (Building) (Object) this;
        return !self.isStrictScan() && BuildingEnclosurePolicies.allowsOpenAir(self.getType());
    }

    /** MCA's room scanner matches the blocks it found before any record exists. */
    @Inject(method = "matchingTypes", at = @At("RETURN"), cancellable = true,
            remap = false, require = 0)
    private static void townstead$roomFormOnlyByBlocks(Map<ResourceLocation, List<BlockPos>> blocks,
                                                       CallbackInfoReturnable<List<BuildingType>> cir) {
        List<BuildingType> filtered = RoomFormPolicy.filter(cir.getReturnValue());
        if (filtered != cir.getReturnValue()) cir.setReturnValue(filtered);
    }

    @Inject(method = "visibleMatchingTypes", at = @At("RETURN"), cancellable = true,
            remap = false, require = 0)
    private static void townstead$visibleRoomFormOnlyByBlocks(Map<ResourceLocation, List<BlockPos>> blocks,
                                                              CallbackInfoReturnable<List<BuildingType>> cir) {
        List<BuildingType> filtered = RoomFormPolicy.filter(cir.getReturnValue());
        if (filtered != cir.getReturnValue()) cir.setReturnValue(filtered);
    }

    /**
     * A rescan takes MCA's first match, and tiers of one family can share a priority, so the name
     * order would pick the lower tier. Keep the highest tier the room satisfies, as Add does.
     */
    @Inject(method = "determineType", at = @At("RETURN"), remap = false, require = 0)
    private void townstead$highestTierOnRescan(CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ()) return;
        Building self = (Building) (Object) this;
        String best = BuildingCandidatePolicy.highestMatchingTierInFamily(self.getType(),
                self.getMatchingTypes().stream().map(BuildingType::name).toList());
        if (best != null && !best.equals(self.getType())) self.setType(best);
    }

    /**
     * MCA's scan, add-room, and registered-update paths all consume this list. Keep MCA's own
     * matching result and only normalize Townstead's cumulative tier families afterwards.
     */
    @Inject(method = "getVisibleMatchingTypes", at = @At("RETURN"), cancellable = true,
            remap = false, require = 0)
    private void townstead$normalizeVisibleRecognitionCandidates(
            CallbackInfoReturnable<List<BuildingType>> cir) {
        List<BuildingType> original = cir.getReturnValue();
        if (original == null || original.isEmpty()) return;
        List<BuildingType> normalized = BuildingCandidatePolicy.normalizeForRecognition(original);
        if (!normalized.equals(original)) cir.setReturnValue(normalized);
    }
}

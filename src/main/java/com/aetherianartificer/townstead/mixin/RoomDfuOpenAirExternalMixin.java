package com.aetherianartificer.townstead.mixin;

import com.aetherianartificer.townstead.recognition.BuildingEnclosurePolicies;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.conczin.mca.resources.data.BuildingType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * MCA's village loader quarantines every external building whose type is not {@code grouped}, and
 * then refuses to save the village. Townstead stores open-air sites (pens, landings) as external
 * buildings of non-grouped types, so they count as valid here. Their types stay non-grouped so MCA
 * does not register them from a single marker block without the enclosure checks.
 */
@Pseudo
@Mixin(targets = "net.conczin.mca.server.world.data.RoomDFU", remap = false)
public abstract class RoomDfuOpenAirExternalMixin {
    @WrapOperation(method = "loadCurrent", remap = false, require = 0,
            at = @At(value = "INVOKE", target = "Lnet/conczin/mca/resources/data/BuildingType;grouped()Z", remap = false))
    private static boolean townstead$openAirExternalIsValid(BuildingType type, Operation<Boolean> original) {
        return original.call(type) || BuildingEnclosurePolicies.allowsOpenAir(type.name());
    }
}

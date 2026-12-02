package com.aetherianartificer.townstead.mixin;

/**
 * Lifts the 2 MiB NBT accounting limit MCA 7.7.2 sets in {@code NbtDataMessage.Data}, only
 * while {@code McaNetworkHandlerVillageDecodeMixin} marks a client-bound
 * {@code GetVillageResponse} decode. Every other MCA packet keeps the limit. 1.20.1 Forge
 * MCA 7.7.2+ only; {@code TownsteadMixinPlugin} never applies it elsewhere.
 */
//? if neoforge {
import org.spongepowered.asm.mixin.Mixin;

@Mixin(targets = "net.conczin.mca.network.NbtDataMessage$Data", remap = false)
public class NbtDataMessageVillageDecodeMixin {
}
//?} else if forge {
/*import com.aetherianartificer.townstead.compat.mca.TrustedVillageDecode;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.conczin.mca.network.NbtDataMessage$Data", remap = false)
public class NbtDataMessageVillageDecodeMixin {
    // MCA writes the limit as 2 * 1024 * 1024, which compiles to this constant.
    @ModifyExpressionValue(method = "readObject", at = @At(value = "CONSTANT", args = "longValue=2097152"), remap = false)
    private long townstead$trustVillageResponse(long limit) {
        return TrustedVillageDecode.active() ? Long.MAX_VALUE : limit;
    }
}
*///?}

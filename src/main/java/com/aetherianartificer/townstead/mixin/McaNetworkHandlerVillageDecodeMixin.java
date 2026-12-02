package com.aetherianartificer.townstead.mixin;

/**
 * Marks the decode of MCA's client-bound {@code GetVillageResponse} so
 * {@code NbtDataMessageVillageDecodeMixin} can read its village NBT without the 2 MiB
 * accounting limit MCA 7.7.2 added, as {@code GetVillageResponseLargePacketMixin} does on
 * 1.21.1. 1.20.1 Forge MCA only; {@code TownsteadMixinPlugin} never applies it elsewhere.
 */
//? if neoforge {
import org.spongepowered.asm.mixin.Mixin;

@Mixin(targets = "net.conczin.mca.forge.cobalt.network.NetworkHandlerImpl", remap = false)
public class McaNetworkHandlerVillageDecodeMixin {
}
//?} else if forge {
/*import com.aetherianartificer.townstead.compat.mca.TrustedVillageDecode;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.conczin.mca.cobalt.network.Message;
import net.minecraft.network.FriendlyByteBuf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.conczin.mca.forge.cobalt.network.NetworkHandlerImpl", remap = false)
public class McaNetworkHandlerVillageDecodeMixin {
    @WrapOperation(
            method = "*",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/conczin/mca/cobalt/network/Message;decode(Lnet/minecraft/network/FriendlyByteBuf;Ljava/lang/Class;)Lnet/conczin/mca/cobalt/network/Message;",
                    remap = false
            ),
            remap = false
    )
    private static Message townstead$trustVillageResponse(FriendlyByteBuf buffer, Class<?> type, Operation<Message> original) {
        if (!"net.conczin.mca.network.s2c.GetVillageResponse".equals(type.getName())) {
            return original.call(buffer, type);
        }
        TrustedVillageDecode.set(true);
        try {
            return original.call(buffer, type);
        } finally {
            TrustedVillageDecode.set(false);
        }
    }
}
*///?}

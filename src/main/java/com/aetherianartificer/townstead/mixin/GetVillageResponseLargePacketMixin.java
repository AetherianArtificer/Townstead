package com.aetherianartificer.townstead.mixin;

//? if neoforge {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Lifts the 2 MiB {@link net.minecraft.nbt.NbtAccounter} cap that MCA's
 * {@code GetVillageResponse} decode lambda inherits from
 * {@link ByteBufCodecs#COMPOUND_TAG}. Villages with many synthetic Townstead
 * buildings (docks, enclosures) carry full {@code blocks2} listings into the
 * server's village snapshot, which the client then has to decode in one go.
 * The vanilla {@link ByteBufCodecs#TRUSTED_COMPOUND_TAG} uses {@code Long.MAX_VALUE}
 * for the same shape of {@code CompoundTag} payload — server-to-client trusted
 * traffic, no different in semantics.
 *
 * <p>Targets the synthetic decoder lambda compiled from MCA's STREAM_CODEC
 * static initializer; the swap is gated to that single GETSTATIC, so the
 * encoder lambda (which uses COMPOUND_TAG for write-only) is untouched. The
 * lambda's number changes whenever MCA adds or removes a lambda in that class,
 * so the decoder is matched by its full descriptor under each known number.</p>
 *
 * <p>1.21.1-only: {@code TRUSTED_COMPOUND_TAG} does not exist in 1.20.1, and
 * MCA's 1.20.1 Forge build serves this payload through the legacy
 * {@code SimpleChannel}/{@code NbtDataMessage} path. MCA 7.7.2 added the same
 * 2 MiB limit there; {@code McaNetworkHandlerVillageDecodeMixin} and
 * {@code NbtDataMessageVillageDecodeMixin} lift it for this packet on 1.20.1.</p>
 */
@Mixin(targets = "net.conczin.mca.network.s2c.GetVillageResponse", remap = false)
public class GetVillageResponseLargePacketMixin {
    @ModifyExpressionValue(
            method = {
                    "lambda$static$4(Lnet/minecraft/network/FriendlyByteBuf;)Lnet/conczin/mca/network/s2c/GetVillageResponse;",
                    "lambda$static$1(Lnet/minecraft/network/FriendlyByteBuf;)Lnet/conczin/mca/network/s2c/GetVillageResponse;"
            },
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/network/codec/ByteBufCodecs;COMPOUND_TAG:Lnet/minecraft/network/codec/StreamCodec;",
                    opcode = Opcodes.GETSTATIC
            ),
            remap = false
    )
    private static StreamCodec<ByteBuf, CompoundTag> townstead$useTrustedCompoundTagCodec(
            StreamCodec<ByteBuf, CompoundTag> original) {
        return ByteBufCodecs.TRUSTED_COMPOUND_TAG;
    }
}
//?} else if forge {
/*import org.spongepowered.asm.mixin.Mixin;

@Mixin(targets = "net.conczin.mca.network.s2c.GetVillageResponse", remap = false)
public class GetVillageResponseLargePacketMixin {
    // No-op on 1.20.1: MCA 1.20.1 does not decode through ByteBufCodecs.COMPOUND_TAG.
    // Its own 2 MiB limit (MCA 7.7.2+) is lifted by NbtDataMessageVillageDecodeMixin.
}
*///?}

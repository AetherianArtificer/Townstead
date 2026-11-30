package com.aetherianartificer.townstead.profession;

import com.aetherianartificer.townstead.Townstead;
import net.minecraft.network.FriendlyByteBuf;
//? if neoforge {
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//?}
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

/**
 * Server -> Client sync of available profession IDs with slot info.
 * usedSlots, maxSlots and roomSources are parallel lists to professionIds.
 * maxSlots of -1 means unlimited (no slot cap). roomSources holds translation keys of the
 * buildings and blocks that add room for that profession.
 */
//? if neoforge {
public record ProfessionSyncPayload(List<String> professionIds, List<Integer> usedSlots, List<Integer> maxSlots,
                                    List<List<String>> roomSources) implements CustomPacketPayload {
//?} else {
/*public record ProfessionSyncPayload(List<String> professionIds, List<Integer> usedSlots, List<Integer> maxSlots,
                                    List<List<String>> roomSources) {
*///?}

    public static ProfessionSyncPayload of(ProfessionScanner.ScanResult scan) {
        return new ProfessionSyncPayload(scan.professionIds(), scan.usedSlots(), scan.maxSlots(), scan.roomSources());
    }

    private static void writeTo(FriendlyByteBuf buf, ProfessionSyncPayload payload) {
        buf.writeVarInt(payload.professionIds().size());
        for (int i = 0; i < payload.professionIds().size(); i++) {
            buf.writeUtf(payload.professionIds().get(i));
            buf.writeVarInt(payload.usedSlots().get(i));
            buf.writeVarInt(payload.maxSlots().get(i));
            List<String> sources = i < payload.roomSources().size() ? payload.roomSources().get(i) : List.of();
            buf.writeVarInt(sources.size());
            for (String key : sources) buf.writeUtf(key);
        }
    }

    private static ProfessionSyncPayload readFrom(FriendlyByteBuf buf) {
        int size = buf.readVarInt();
        List<String> ids = new ArrayList<>(size);
        List<Integer> used = new ArrayList<>(size);
        List<Integer> max = new ArrayList<>(size);
        List<List<String>> sources = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            ids.add(buf.readUtf());
            used.add(buf.readVarInt());
            max.add(buf.readVarInt());
            int count = buf.readVarInt();
            List<String> keys = new ArrayList<>(count);
            for (int j = 0; j < count; j++) keys.add(buf.readUtf());
            sources.add(List.copyOf(keys));
        }
        return new ProfessionSyncPayload(ids, used, max, sources);
    }

    //? if neoforge {
    public static final Type<ProfessionSyncPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Townstead.MOD_ID, "profession_sync"));

    public static final StreamCodec<FriendlyByteBuf, ProfessionSyncPayload> STREAM_CODEC =
            StreamCodec.of(ProfessionSyncPayload::writeTo, ProfessionSyncPayload::readFrom);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    //?}

    //? if neoforge {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(Townstead.MOD_ID, "profession_sync");
    //?} else {
    /*public static final ResourceLocation ID = new ResourceLocation(Townstead.MOD_ID, "profession_sync");
    *///?}

    //? if forge {
    /*public void write(FriendlyByteBuf buf) {
        writeTo(buf, this);
    }

    public static ProfessionSyncPayload read(FriendlyByteBuf buf) {
        return readFrom(buf);
    }
    *///?}
}

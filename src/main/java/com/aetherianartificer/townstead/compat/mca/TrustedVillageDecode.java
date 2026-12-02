package com.aetherianartificer.townstead.compat.mca;

/**
 * Marks the thread while MCA 1.20.1 decodes a {@code GetVillageResponse}, so its NBT can be
 * read without the 2 MiB accounting limit MCA 7.7.2 put on every NBT packet. The packet is
 * registered client-bound only, so only a client ever decodes it; packets sent to the server
 * keep MCA's limit.
 */
public final class TrustedVillageDecode {
    private static final ThreadLocal<Boolean> ACTIVE = ThreadLocal.withInitial(() -> false);

    private TrustedVillageDecode() {}

    public static boolean active() {
        return ACTIVE.get();
    }

    public static void set(boolean active) {
        ACTIVE.set(active);
    }
}

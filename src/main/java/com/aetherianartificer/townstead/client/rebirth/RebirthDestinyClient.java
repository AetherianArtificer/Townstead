package com.aetherianartificer.townstead.client.rebirth;

/** Whether Destiny should offer "Where you died", on MCA builds whose Destiny list comes from config. */
public final class RebirthDestinyClient {
    private RebirthDestinyClient() {}

    private static volatile boolean offered;

    public static void offer() {
        offered = true;
    }

    /** Takes the offer, so it counts for one Destiny screen only. */
    public static boolean take() {
        boolean taken = offered;
        offered = false;
        return taken;
    }

    public static void clear() {
        offered = false;
    }
}

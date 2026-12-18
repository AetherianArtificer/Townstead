package com.aetherianartificer.townstead.compat.mca;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class McaBuildGuardTest {
    @Test
    void readsTheSupportedReleases() {
        assertEquals(List.of(System.getProperty("townstead.mcaSupportedVersions").split(",")),
                McaBuildGuard.loadSupported());
    }
}

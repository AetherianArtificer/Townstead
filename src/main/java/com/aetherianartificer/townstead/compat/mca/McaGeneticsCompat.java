package com.aetherianartificer.townstead.compat.mca;

import net.conczin.mca.entity.VillagerLike;

/** MCA's genome roll. MCA's own {@code Genetics.randomize()} is safe on client levels (editor, JEP). */
public final class McaGeneticsCompat {
    private McaGeneticsCompat() {}

    public static void randomize(VillagerLike<?> villager) {
        villager.getGenetics().randomize();
    }
}

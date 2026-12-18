package com.aetherianartificer.townstead.root;

import net.conczin.mca.entity.ai.Genetics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/** A player's genes go into MCA's data without touching the skin they chose there. */
class RootGenesPlayerDataTest {

    private static final String TEXTURE = "mca:skins/skin/normal/female/4.png";

    // MCA's gene types reach the vanilla registries. NeoForge's bootstrap fails outside the game, so there
    // the flag alone is set; the registries stay empty, which is enough here.
    @BeforeAll
    static void bootstrap() throws Exception {
        //? if >=1.21 {
        for (java.lang.reflect.Field field : Bootstrap.class.getDeclaredFields()) {
            if (field.getType() != boolean.class) continue;
            field.setAccessible(true);
            field.setBoolean(null, true);
        }
        Class.forName("net.minecraft.core.registries.BuiltInRegistries");
        //?} else {
        /*net.minecraft.SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        *///?}
    }

    private static float[] snapshot() {
        float[] genes = new float[RootGenes.geneCount()];
        for (int i = 0; i < genes.length; i++) genes[i] = (i + 1) / 20f;
        return genes;
    }

    @Test
    void theChosenSkinStaysAndTheGenesReadBack() {
        CompoundTag data = new CompoundTag();
        data.putString("Skin", TEXTURE);
        data.putString("Clothes", "mca:clothes.png");
        RootGenes.writeToPlayerData(data, snapshot());

        assertEquals(TEXTURE, data.getString("Skin"));
        assertEquals("mca:clothes.png", data.getString("Clothes"));
        assertArrayEquals(snapshot(), RootGenes.readFromPlayerData(data));
    }

    @Test
    void aBareNumberFromAnOlderBuildIsReadThenRemoved() {
        CompoundTag data = new CompoundTag();
        data.putFloat(Genetics.SIZE.key(), 0.8f);
        data.putFloat(Genetics.SKIN.key(), 0.3f);
        assertEquals(0.8f, RootGenes.readSnapshot(RootGenes.readFromPlayerData(data), Genetics.SIZE));
        assertEquals(0.3f, RootGenes.readSnapshot(RootGenes.readFromPlayerData(data), Genetics.SKIN));

        RootGenes.writeToPlayerData(data, snapshot());
        assertFalse(data.contains(Genetics.SIZE.key()));
        assertFalse(data.contains(Genetics.SKIN.key()));
        assertArrayEquals(snapshot(), RootGenes.readFromPlayerData(data));
    }

    @Test
    void aSkinTextureIsNotReadAsAGene() {
        CompoundTag data = new CompoundTag();
        data.putString("Skin", TEXTURE);
        assertEquals(0.5f, RootGenes.readSnapshot(RootGenes.readFromPlayerData(data), Genetics.SKIN));
        assertEquals(TEXTURE, data.getString("Skin"));
    }
}

package com.aetherianartificer.townstead.profession;

import com.aetherianartificer.townstead.profession.career.CareerProfile;
import com.aetherianartificer.townstead.villager.TownsteadVillager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A career record through a save and a load, as a player's alone and inside a villager's data. */
class CareerSaveTest {

    private static final ResourceLocation MASON = ResourceLocation.tryParse("minecraft:mason");
    private static final ResourceLocation FARMER = ResourceLocation.tryParse("minecraft:farmer");

    // A villager's schedule reaches the vanilla registries. NeoForge's bootstrap fails outside the game,
    // so there the flag alone is set.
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

    private static CareerProfile reload(CareerProfile profile) {
        return CareerProfile.fromTag(profile.toTag());
    }

    private static TownsteadVillager reload(TownsteadVillager villager) {
        return load(villager.toSnapshotTag());
    }

    private static TownsteadVillager load(CompoundTag saved) {
        TownsteadVillager villager = new TownsteadVillager(new UUID(1, 2));
        villager.loadSnapshotTag(saved);
        return villager;
    }

    @Test
    void aPlayerWithoutACareerStaysWithoutOne() {
        CareerProfile fresh = CareerProfile.fromTag(new CompoundTag());
        CareerProfile again = reload(reload(fresh));
        assertNull(again.primaryVocation());
        assertTrue(again.careerHistory().isEmpty());
        assertFalse(again.toTag().contains("primary"));
    }

    @Test
    void aVillagerWithoutACareerStaysWithoutOne() {
        TownsteadVillager again = reload(reload(new TownsteadVillager(new UUID(1, 2))));
        assertNull(again.professionMemory().careerProfile().primaryVocation());
        assertTrue(again.professionMemory().careerProfile().careerHistory().isEmpty());
    }

    @Test
    void aBlankCareerFromAnOlderSaveIsDropped() {
        CareerProfile blank = new CareerProfile();
        blank.setPrimaryVocation(ResourceLocation.tryParse("minecraft:"));
        CompoundTag saved = blank.toTag();
        assertEquals("minecraft:", saved.getString("primary"));

        CareerProfile player = CareerProfile.fromTag(saved);
        assertNull(player.primaryVocation());
        assertTrue(player.careerHistory().isEmpty());

        TownsteadVillager old = new TownsteadVillager(new UUID(1, 2));
        old.professionMemory().setPrimaryVocation(ResourceLocation.tryParse("minecraft:"));
        TownsteadVillager villager = reload(old);
        assertNull(villager.professionMemory().careerProfile().primaryVocation());
        villager.professionMemory().setPrimaryVocation(MASON);
        assertEquals(Set.of(MASON), reload(villager).professionMemory().careerProfile().careerHistory());
    }

    @Test
    void aRealCareerIsKept() {
        CareerProfile profile = new CareerProfile();
        profile.setPrimaryVocation(FARMER);
        profile.setPrimaryVocation(MASON);
        assertEquals(MASON, reload(profile).primaryVocation());
        assertEquals(Set.of(FARMER, MASON), reload(profile).careerHistory());
        assertEquals(profile.toTag(), reload(profile).toTag());

        TownsteadVillager villager = new TownsteadVillager(new UUID(1, 2));
        villager.professionMemory().setPrimaryVocation(MASON);
        assertEquals(MASON, reload(villager).professionMemory().careerProfile().primaryVocation());
    }
}

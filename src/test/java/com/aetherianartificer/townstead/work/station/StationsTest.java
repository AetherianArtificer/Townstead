package com.aetherianartificer.townstead.work.station;

import com.aetherianartificer.townstead.work.recipe.StationType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StationsTest {

    @Test
    void emptyPlaceSurfaceIdentifiesAsTheBlockItWillPlace() {
        ResourceLocation air = ResourceLocation.tryParse("minecraft:air");
        ResourceLocation rawPizza = ResourceLocation.tryParse("pizzadelight:raw_pizza");

        assertEquals(rawPizza,
                Stations.slotBlockId(air, StationType.PLACE_SURFACE, rawPizza));
    }

    @Test
    void ordinaryStationKeepsItsWorldBlockIdentity() {
        ResourceLocation campfire = ResourceLocation.tryParse("minecraft:campfire");
        ResourceLocation rawPizza = ResourceLocation.tryParse("pizzadelight:raw_pizza");

        assertEquals(campfire,
                Stations.slotBlockId(campfire, StationType.FIRE_STATION, rawPizza));
    }

    @Test
    void rotatesNorthAuthoredStaffSideWithStationFacing() {
        Vec3i behind = new Vec3i(0, 0, 1);
        assertEquals(new Vec3i(0, 0, 1), Stations.rotateFromNorth(behind, Direction.NORTH));
        assertEquals(new Vec3i(1, 0, 0), Stations.rotateFromNorth(behind, Direction.WEST));
        assertEquals(new Vec3i(0, 0, -1), Stations.rotateFromNorth(behind, Direction.SOUTH));
        assertEquals(new Vec3i(-1, 0, 0), Stations.rotateFromNorth(behind, Direction.EAST));
    }

    @Test
    void hangingCarcassIsInReachFromTheCellBesideIt() {
        // Hook at y=3, carcass at y=2, worker on the floor at y=0 one cell away.
        Vec3 feet = new Vec3(1.5, 0, 0.5);
        BlockPos carcass = new BlockPos(0, 2, 0);
        assertTrue(feet.distanceToSqr(Vec3.atCenterOf(carcass)) > 5.0);
        assertTrue(Stations.reachSq(feet, 1.62, carcass) <= 5.0);
    }

    @Test
    void reachIsHorizontalWithinTheBodyAndFromTheFeetBelowIt() {
        Vec3 feet = new Vec3(0.5, 0, 0.5);
        assertEquals(4.0, Stations.reachSq(feet, 1.62, new BlockPos(2, 0, 0)), 1e-9);
        assertEquals(1.0 + 2.25, Stations.reachSq(feet, 1.62, new BlockPos(1, -2, 0)), 1e-9);
    }
}

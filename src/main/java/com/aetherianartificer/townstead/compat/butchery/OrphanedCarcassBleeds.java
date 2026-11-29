package com.aetherianartificer.townstead.compat.butchery;

import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

import java.util.List;

/**
 * Butchery 5.2 and older drain a bled carcass from a task queued in memory, so a reload during the
 * wait leaves the carcass flagged as bleeding with no drain coming. Butchery then refuses to bleed it
 * again, for players and villagers alike. Butchery 5.3 counts the bleed in a saved "Timer" on the
 * carcass instead, which survives a reload. A loaded carcass that is bleeding with neither timer has
 * lost its drain, so the flag is cleared and the carcass can be bled again.
 */
public final class OrphanedCarcassBleeds {
    private static final String BLEEDING = "isBleeding";
    private static final String TOWNSTEAD_DRAIN = "townstead_drainReadyTick";
    private static final String BUTCHERY_TIMER = "Timer";
    private static final TagKey<Block> CARCASS = TagKey.create(Registries.BLOCK, id("carcass"));
    private static final TagKey<Block> DRAINED = TagKey.create(Registries.BLOCK, id("drained_carcass"));

    private OrphanedCarcassBleeds() {}

    /**
     * Runs while the chunk is still loading: anything that looks the chunk up through the level,
     * such as {@code BlockEntity.setChanged}, waits on this same load and freezes the server.
     */
    public static void onChunkLoad(LevelChunk chunk) {
        for (BlockEntity entity : List.copyOf(chunk.getBlockEntities().values())) {
            BlockState state = entity.getBlockState();
            if (!state.is(CARCASS) || state.is(DRAINED)) continue;
            CompoundTag data = entity.getPersistentData();
            if (!data.getBoolean(BLEEDING) || data.contains(TOWNSTEAD_DRAIN) || data.contains(BUTCHERY_TIMER)) continue;
            data.putBoolean(BLEEDING, false);
            chunk.setUnsaved(true);
        }
    }

    private static ResourceLocation id(String path) {
        //? if neoforge {
        return ResourceLocation.fromNamespaceAndPath("butchery", path);
        //?} else {
        /*return new ResourceLocation("butchery", path);
        *///?}
    }
}

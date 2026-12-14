package com.aetherianartificer.townstead.recognition;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.material.FluidState;

import javax.annotation.Nullable;

/**
 * The blocks of an area, either read live or copied once so a scan can run off the server thread.
 * Only chunks already in memory are seen: a chunk still loading reads as not loaded, never as a wait.
 * Block entities are not copied.
 */
public final class WorldSnapshot implements BlockGetter {
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();

    @Nullable private final ServerLevel live;
    private final Long2ObjectOpenHashMap<PalettedContainer<BlockState>[]> chunks = new Long2ObjectOpenHashMap<>();
    private final int minBuildHeight;
    private final int height;
    private final int minSection;

    private WorldSnapshot(@Nullable ServerLevel live, int minBuildHeight, int height) {
        this.live = live;
        this.minBuildHeight = minBuildHeight;
        this.height = height;
        this.minSection = minBuildHeight >> 4;
    }

    /** Reads the level as it is, on the server thread. */
    public static WorldSnapshot live(ServerLevel level) {
        return new WorldSnapshot(level, level.getMinBuildHeight(), level.getHeight());
    }

    /** Copies every loaded chunk touching the square of {@code radius} around {@code center}. Server thread only. */
    public static WorldSnapshot copy(ServerLevel level, BlockPos center, int radius) {
        WorldSnapshot snapshot = new WorldSnapshot(null, level.getMinBuildHeight(), level.getHeight());
        for (int chunkX = (center.getX() - radius) >> 4; chunkX <= (center.getX() + radius) >> 4; chunkX++) {
            for (int chunkZ = (center.getZ() - radius) >> 4; chunkZ <= (center.getZ() + radius) >> 4; chunkZ++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(chunkX, chunkZ);
                if (chunk == null) continue;
                LevelChunkSection[] sections = chunk.getSections();
                @SuppressWarnings("unchecked")
                PalettedContainer<BlockState>[] copied = new PalettedContainer[sections.length];
                for (int i = 0; i < sections.length; i++) {
                    LevelChunkSection section = sections[i];
                    if (section != null && !section.hasOnlyAir()) copied[i] = section.getStates().copy();
                }
                snapshot.chunks.put(ChunkPos.asLong(chunkX, chunkZ), copied);
            }
        }
        return snapshot;
    }

    /** The chunk's sections bottom up, null where only air; null when the chunk is not loaded. */
    public @Nullable PalettedContainer<BlockState>[] sections(int chunkX, int chunkZ) {
        if (live == null) return chunks.get(ChunkPos.asLong(chunkX, chunkZ));
        LevelChunk chunk = live.getChunkSource().getChunkNow(chunkX, chunkZ);
        if (chunk == null) return null;
        LevelChunkSection[] sections = chunk.getSections();
        @SuppressWarnings("unchecked")
        PalettedContainer<BlockState>[] states = new PalettedContainer[sections.length];
        for (int i = 0; i < sections.length; i++) {
            LevelChunkSection section = sections[i];
            if (section != null && !section.hasOnlyAir()) states[i] = section.getStates();
        }
        return states;
    }

    /** World y of the bottom of section {@code index}. */
    public int sectionBaseY(int index) {
        return (minSection + index) << 4;
    }

    public boolean isLoaded(BlockPos pos) {
        return isLoaded(pos.getX(), pos.getY(), pos.getZ());
    }

    public boolean isLoaded(int x, int y, int z) {
        if (y < minBuildHeight || y >= minBuildHeight + height) return false;
        if (live != null) return live.getChunkSource().getChunkNow(x >> 4, z >> 4) != null;
        return chunks.containsKey(ChunkPos.asLong(x >> 4, z >> 4));
    }

    public BlockState blockState(int x, int y, int z) {
        if (live != null) {
            return isLoaded(x, y, z) ? live.getBlockState(new BlockPos(x, y, z)) : AIR;
        }
        PalettedContainer<BlockState>[] sections = chunks.get(ChunkPos.asLong(x >> 4, z >> 4));
        if (sections == null) return AIR;
        int index = (y >> 4) - minSection;
        if (index < 0 || index >= sections.length || sections[index] == null) return AIR;
        return sections[index].get(x & 15, y & 15, z & 15);
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        return blockState(pos.getX(), pos.getY(), pos.getZ());
    }

    @Override
    public FluidState getFluidState(BlockPos pos) {
        return getBlockState(pos).getFluidState();
    }

    @Override
    public @Nullable BlockEntity getBlockEntity(BlockPos pos) {
        return live == null ? null : live.getBlockEntity(pos);
    }

    @Override
    public int getHeight() {
        return height;
    }

    @Override
    public int getMinBuildHeight() {
        return minBuildHeight;
    }
}

package com.aetherianartificer.townstead.compat.mca;

import com.aetherianartificer.townstead.compat.ModCompat;
import net.conczin.mca.resources.BuildingTypes;
import net.conczin.mca.resources.data.BuildingType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Limits how many positions a scanned MCA building stores for bulk materials
 * ({@code #townstead:building/bulk_materials}, such as masonry).
 *
 * <p>MCA stores every block in a building that any building type asks for. A type that
 * needs a few masonry blocks therefore makes every house store each of its stone walls,
 * which fills the village save and the Blueprint packet. For a block in the tag, only the
 * largest count any building type requires is useful, so the cap is that count plus
 * {@value #HEADROOM} (at least {@value #MIN_CAP}), which keeps every type's completeness
 * check unchanged. The headroom covers stored blocks a player removes before the next scan.</p>
 */
public final class BulkBuildingBlocks {
    public static final TagKey<Block> TAG =
            TagKey.create(Registries.BLOCK, ResourceLocation.tryParse("townstead:building/bulk_materials"));
    static final int MIN_CAP = 8;
    static final int HEADROOM = 4;

    private static final Map<Block, Integer> CAPS = new ConcurrentHashMap<>();

    private BulkBuildingBlocks() {}

    /** Positions worth storing for this block; {@link Integer#MAX_VALUE} when every position counts. */
    public static int cap(Block block) {
        return CAPS.computeIfAbsent(block, BulkBuildingBlocks::compute);
    }

    /** Tags and building types reload together with server data. */
    public static void clear() {
        CAPS.clear();
    }

    private static int compute(Block block) {
        if (!block.defaultBlockState().is(TAG)) return Integer.MAX_VALUE;
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        Map<ResourceLocation, List<BlockPos>> probe = Map.of(id, List.of(BlockPos.ZERO));
        int needed = 0;
        for (BuildingType type : BuildingTypes.getInstance()) {
            if (!ModCompat.isCompatAvailable(type.name())) continue;
            Map<ResourceLocation, Integer> required = type.getGroups();
            for (ResourceLocation group : type.getGroups(probe).keySet()) {
                Integer count = required.get(group);
                if (count != null) needed = Math.max(needed, count);
            }
        }
        return Math.max(MIN_CAP, needed + HEADROOM);
    }
}

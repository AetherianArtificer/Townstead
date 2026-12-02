package com.aetherianartificer.townstead.mixin;

import com.aetherianartificer.townstead.compat.mca.BulkBuildingBlocks;
import net.conczin.mca.server.world.data.Building;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Map;

/**
 * Stops storing positions of a bulk material once a building holds as many as any
 * building type can need. See {@link BulkBuildingBlocks}.
 */
@Mixin(value = Building.class, remap = false)
public abstract class BuildingBulkMaterialCapMixin {
    //? if neoforge {
    @Shadow @Final protected Map<ResourceLocation, List<BlockPos>> blocks;
    //?} else {
    /*@Shadow @Final private Map<ResourceLocation, List<BlockPos>> blocks;
    *///?}

    @Inject(method = "addBlock", at = @At("HEAD"), cancellable = true, remap = false)
    private void townstead$capBulkMaterial(Block block, BlockPos pos, CallbackInfo ci) {
        List<BlockPos> stored = blocks.get(BuiltInRegistries.BLOCK.getKey(block));
        if (stored != null && stored.size() >= BulkBuildingBlocks.cap(block)) ci.cancel();
    }
}

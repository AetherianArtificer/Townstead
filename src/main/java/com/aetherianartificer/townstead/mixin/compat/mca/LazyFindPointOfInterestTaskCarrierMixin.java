package com.aetherianartificer.townstead.mixin.compat.mca;

import com.aetherianartificer.townstead.profession.BlockHiring;
import com.aetherianartificer.townstead.profession.ProfessionCarriers;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.datafixers.util.Pair;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.conczin.mca.entity.ai.brain.tasks.LazyFindPointOfInterestTask;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * Keeps the job hunt away from job blocks whose hiring belongs to a Townstead-seated career.
 *
 * <p>MCA builds every villager's work acquisition from this one factory. Narrowing the predicate
 * here means a jobless villager never walks to a carrier profession's skillet in the first
 * place, so there is nothing to cancel or fight later: the seat resolver is the only thing that
 * hires for that career. On 1.20.1 the factory shares vanilla's {@code AcquirePoi.create}
 * signature and so carries an SRG name.</p>
 */
@Mixin(LazyFindPointOfInterestTask.class)
public abstract class LazyFindPointOfInterestTaskCarrierMixin {

    //? if neoforge {
    @ModifyVariable(method = "create", at = @At("HEAD"), argsOnly = true, remap = false)
    //?} else {
    /*@ModifyVariable(method = "m_258026_", at = @At("HEAD"), argsOnly = true, remap = false)
    *///?}
    private static Predicate<Holder<PoiType>> townstead$skipSeatedCareerJobSites(
            Predicate<Holder<PoiType>> poiPredicate,
            Predicate<Holder<PoiType>> ignored,
            MemoryModuleType<GlobalPos> poiPosModule,
            MemoryModuleType<GlobalPos> potentialPoiPosModule,
            boolean onlyRunIfChild,
            Optional<Byte> entityStatus) {
        if (poiPosModule != MemoryModuleType.JOB_SITE) return poiPredicate;
        return ProfessionCarriers.excludingOwned(poiPredicate);
    }

    /**
     * Passes over job blocks this villager may not claim: those under a plaque that does not list
     * them, and those kept for workers who have lost their own (see {@link BlockHiring}).
     */
    //? if neoforge {
    @WrapOperation(method = "*", remap = false, at = @At(value = "INVOKE", remap = false, target =
            "Lnet/minecraft/world/entity/ai/village/poi/PoiManager;findAllClosestFirstWithType(Ljava/util/function/Predicate;Ljava/util/function/Predicate;Lnet/minecraft/core/BlockPos;ILnet/minecraft/world/entity/ai/village/poi/PoiManager$Occupancy;)Ljava/util/stream/Stream;"))
    //?} else {
    /*@WrapOperation(method = "*", remap = false, at = @At(value = "INVOKE", remap = false, target =
            "Lnet/minecraft/world/entity/ai/village/poi/PoiManager;m_217994_(Ljava/util/function/Predicate;Ljava/util/function/Predicate;Lnet/minecraft/core/BlockPos;ILnet/minecraft/world/entity/ai/village/poi/PoiManager$Occupancy;)Ljava/util/stream/Stream;"))
    *///?}
    private static Stream<Pair<Holder<PoiType>, BlockPos>> townstead$skipBlocksKeptForOthers(
            PoiManager pois, Predicate<Holder<PoiType>> type, Predicate<BlockPos> where, BlockPos from,
            int radius, PoiManager.Occupancy occupancy,
            Operation<Stream<Pair<Holder<PoiType>, BlockPos>>> original,
            @Local(argsOnly = true) ServerLevel level, @Local(argsOnly = true) PathfinderMob mob) {
        Predicate<BlockPos> allowed = mob instanceof VillagerEntityMCA villager
                ? pos -> where.test(pos) && BlockHiring.mayTake(level, villager, pos) : where;
        return original.call(pois, type, allowed, from, radius, occupancy);
    }
}

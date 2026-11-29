package com.aetherianartificer.townstead.work.job;

import com.aetherianartificer.townstead.pheno.action.block.BlockActionContext;
import com.aetherianartificer.townstead.profession.ProfessionSites;
import com.aetherianartificer.townstead.profession.ProfessionCapacity;
import com.aetherianartificer.townstead.compat.mca.McaBuildings;
import com.aetherianartificer.townstead.profession.career.CareerProgression;
import com.aetherianartificer.townstead.profession.def.ProfessionDef;
import com.aetherianartificer.townstead.profession.def.ProfessionDefs;
import com.aetherianartificer.townstead.profession.def.WorkTaskDef;
import com.aetherianartificer.townstead.work.WorkTaskDeclarations;
import com.aetherianartificer.townstead.work.order.Order;
import com.aetherianartificer.townstead.work.order.WorksiteOrders;
import com.aetherianartificer.townstead.work.recipe.WorkIngredients;
import com.aetherianartificer.townstead.work.site.Worksite;
import com.aetherianartificer.townstead.work.station.StationDropOutputs;
import com.aetherianartificer.townstead.work.station.StationProtocols;
import com.aetherianartificer.townstead.work.station.StationSupplies;
import com.aetherianartificer.townstead.work.station.Stations;
import com.aetherianartificer.townstead.pheno.selector.SelectorContext;
import com.aetherianartificer.townstead.storage.PhysicalStorageDelivery;
import com.google.common.collect.ImmutableMap;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Executes data-authored, player-like interactions with ready blocks in an assigned worksite.
 * The executor knows only the common transaction: find a matching block, obtain one declared
 * item, run a Pheno block action, return its remainder, collect only declared outputs, and record
 * completed work. The job definition owns every domain fact, so hives, taps, troughs, orchards,
 * cauldrons, and future interactive blocks all use this one behavior.
 */
public final class BlockInteractionWorkTask extends Behavior<VillagerEntityMCA> {

    public enum RequirementState {
        NOT_APPLICABLE, SATISFIED, PROVISIONABLE, MISSING_SOURCE, MISSING_INPUT
    }

    private static final int MAX_DURATION = 1200;
    private static final double USE_RANGE_SQ = 5.0;
    private static final float WALK_SPEED = 0.55f;
    private static final int WORK_DELAY = 16;
    /** Expensive world discovery is availability polling, not animation-critical AI. */
    private static final int START_SCAN_INTERVAL_TICKS = 10;

    private @Nullable Candidate target;
    /** Safe floor cell used to approach the target; never the station/counter block itself. */
    private @Nullable BlockPos targetStand;
    private @Nullable WorkJobDef.Interaction interaction;
    private @Nullable WorkIngredients.PhysicalPull supplyPull;
    private @Nullable Order claimedOrder;
    private @Nullable Worksite claimedOrderSite;
    private @Nullable ResourceLocation claimedOutput;
    private int claimedAmount;
    private @Nullable java.util.UUID claimedLease;
    /** Renewed every tick while working, so a worker who vanished frees the line this soon after. */
    private static final long CLAIM_LEASE_TICKS = 600L;
    private List<RequirementSession> requirements = List.of();
    private int requirementIndex;
    private Phase phase = Phase.PREPARE;
    private Set<Long> worksite = Set.of();
    private Set<ResourceLocation> deliveryItems = Set.of();
    private final Set<Long> rejectedStorage = new HashSet<>();
    private @Nullable BlockPos deliveryTarget;
    private long startedAt;
    private long useAt;
    private long nextStartScanTick = Long.MIN_VALUE;

    public BlockInteractionWorkTask() {
        super(ImmutableMap.of(
                MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT,
                MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED
        ), MAX_DURATION);
    }

    /** Generic diagnostic facts for every JSON-authored block-interaction job. */
    public static void bootstrapFeedbackSignals() {
        registerSignal("block_interaction/has_worksite", villager -> {
            if (!(villager.level() instanceof ServerLevel level)) return false;
            return declaresBlockInteraction(villager)
                    && !ProfessionSites.extentOf(level, villager, profession(villager)).isEmpty();
        });
        registerSignal("block_interaction/has_target", villager -> {
            if (!(villager.level() instanceof ServerLevel level)) return false;
            return findTarget(level, villager, null, false, false, false, true) != null;
        });
        registerSignal("block_interaction/has_ready_target", villager -> {
            if (!(villager.level() instanceof ServerLevel level)) return false;
            return findTarget(level, villager, null, true, false, false, true) != null;
        });
        registerSignal("block_interaction/has_ready_interaction", villager -> {
            if (!(villager.level() instanceof ServerLevel level)) return false;
            return findTarget(level, villager, null, true, true, false, true) != null;
        });
        registerSignal("block_interaction/has_input", villager -> {
            if (!(villager.level() instanceof ServerLevel level)) return false;
            return findTarget(level, villager, null, true, true, true, true) != null;
        });
    }

    private static boolean declaresBlockInteraction(VillagerEntityMCA villager) {
        for (WorkTaskDef task : WorkTaskDeclarations.all(villager)) {
            for (WorkJobDef job : WorkJobs.forTask(task.type())) {
                if (WorkJobDef.BLOCK_INTERACTION.equals(job.type())) return true;
            }
        }
        return false;
    }

    private static void registerSignal(String path,
                                       java.util.function.Predicate<VillagerEntityMCA> signal) {
        //? if >=1.21 {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath("townstead_work", path);
        //?} else {
        /*ResourceLocation id = new ResourceLocation("townstead_work", path);
        *///?}
        com.aetherianartificer.townstead.work.feedback.WorkFeedbackSignals.register(id, signal);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, VillagerEntityMCA villager) {
        long gameTime = level.getGameTime();
        if (nextStartScanTick == Long.MIN_VALUE) {
            int stagger = Math.floorMod(villager.getId(), START_SCAN_INTERVAL_TICKS);
            nextStartScanTick = gameTime + stagger;
            if (stagger != 0) return false;
        } else if (gameTime < nextStartScanTick) {
            return false;
        }
        nextStartScanTick = gameTime + START_SCAN_INTERVAL_TICKS;

        Set<ResourceLocation> carried = declaredOutputIds(villager);
        Set<Long> assigned = ProfessionSites.extentOf(level, villager, profession(villager));
        if (hasCarriedOutput(villager, carried)) {
            // A worker already carrying this job's product must finish that physical delivery
            // before harvesting another target. With nowhere to put it, keep it in inventory.
            return PhysicalStorageDelivery.findDestination(level, villager, assigned,
                    outputMatcher(carried), Set.of()) != null;
        }
        for (Candidate candidate : findTargets(
                level, villager, null, true, true, false, true, assigned)) {
            if (chooseInteraction(level, villager, candidate, false) != null
                    && requirementsAvailable(level, villager, candidate)) return true;
        }
        return false;
    }

    @Override
    protected void start(ServerLevel level, VillagerEntityMCA villager, long gameTime) {
        releaseOrderClaim();
        target = null;
        targetStand = null;
        interaction = null;
        supplyPull = null;
        worksite = Set.of();
        deliveryItems = Set.of();
        rejectedStorage.clear();
        deliveryTarget = null;
        requirements = List.of();
        requirementIndex = 0;
        phase = Phase.PREPARE;
        startedAt = gameTime;
        useAt = gameTime + WORK_DELAY;
        Set<ResourceLocation> carried = declaredOutputIds(villager);
        Set<Long> assigned = ProfessionSites.extentOf(level, villager, profession(villager));
        if (hasCarriedOutput(villager, carried)) {
            deliveryItems = carried;
            worksite = assigned;
            deliveryTarget = findDeliveryTarget(level, villager);
            if (deliveryTarget != null) {
                phase = Phase.DELIVER;
                moveForCurrentPhase(villager, gameTime);
                return;
            }
        }
        for (Candidate candidate : findTargets(
                level, villager, null, true, true, false, true, assigned)) {
            WorksiteOrders.OutputChoice<WorkJobDef.Interaction> selected =
                    chooseInteraction(level, villager, candidate, true);
            if (selected == null) continue;
            List<RequirementSession> planned = planRequirements(level, villager, candidate);
            if (planned == null) continue;
            BlockPos stand = Stations.findStandingPosition(level, villager, candidate.pos(), USE_RANGE_SQ);
            if (stand == null) continue;
            target = candidate;
            targetStand = stand;
            interaction = selected.candidate();
            requirements = new ArrayList<>(planned);
            worksite = candidate.extent();
            claimOrder(level, candidate.pos(), selected);
            break;
        }
        if (target == null) return;
        if (!interaction.sourceBuildings().isEmpty()
                && !hasMatching(level, target.pos(), villager.getInventory(), interaction)) {
            supplyPull = depotPull(level, villager, target.pos(), interaction);
            if (supplyPull == null) { target = null; return; }
            targetStand = Stations.findStandingPosition(level, villager, supplyPull.source(), USE_RANGE_SQ);
            if (targetStand == null) { target = null; return; }
            phase = Phase.FETCH;
        }
        moveForCurrentPhase(villager, gameTime);
    }

    @Override
    protected boolean canStillUse(ServerLevel level, VillagerEntityMCA villager, long gameTime) {
        if (gameTime - startedAt > MAX_DURATION) return false;
        if (phase == Phase.DELIVER) {
            return !deliveryItems.isEmpty() && hasCarriedOutput(villager, deliveryItems);
        }
        if (target == null || interaction == null) return false;
        if (phase == Phase.CLEANUP) return true;
        return target.task().available(villager)
                && target.definition().matches(level, target.pos())
                && target.task().allowsBlock(blockId(level, target.pos()))
                && target.definition().ready(level, target.pos())
                && interaction.ready(level, target.pos())
                && (phase == Phase.FETCH
                    || hasMatching(level, target.pos(), villager.getInventory(), interaction));
    }

    @Override
    protected void tick(ServerLevel level, VillagerEntityMCA villager, long gameTime) {
        if (claimedOrder != null) claimedOrder.renew(claimedLease, gameTime + CLAIM_LEASE_TICKS);
        if (phase == Phase.DELIVER) {
            tickDelivery(level, villager, gameTime);
            return;
        }
        if (target == null || interaction == null) return;
        if (phase == Phase.FETCH) {
            if (supplyPull == null || !sourcePositions(villager, interaction)
                    .contains(supplyPull.source().asLong())) { target = null; return; }
            if (!approachWorkstation(level, villager, supplyPull.source(), gameTime)) return;
            if (!level.isLoaded(supplyPull.source())
                    || WorkIngredients.executePhysicalPull(level, villager, supplyPull).count() == 0) {
                target = null;
                return;
            }
            supplyPull = null;
            targetStand = Stations.findStandingPosition(level, villager, target.pos(), USE_RANGE_SQ);
            phase = Phase.PREPARE;
            moveForCurrentPhase(villager, gameTime);
            return;
        }
        renewRequirements(level, villager);
        if (phase == Phase.PREPARE) {
            tickPreparation(level, villager, gameTime);
            return;
        }
        if (phase == Phase.CLEANUP) {
            tickCleanup(level, villager, gameTime);
            return;
        }
        BlockPos pos = target.pos();
        villager.getLookControl().setLookAt(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
        if (!approachWorkstation(level, villager, pos, gameTime)) return;
        villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        if (gameTime < useAt) return;
        for (WorkJobDef.ManagedRequirement requirement : target.definition().requirements()) {
            if (!requirement.satisfied(level, target.pos())) {
                target = null;
                return;
            }
        }
        if (!perform(level, villager, target, interaction, worksite, gameTime)) {
            target = null;
            return;
        }
        phase = Phase.CLEANUP;
        requirementIndex = requirements.size() - 1;
        moveForCurrentPhase(villager, gameTime);
    }

    @Override
    protected void stop(ServerLevel level, VillagerEntityMCA villager, long gameTime) {
        supplyPull = null;
        releaseAllRequirements(level, villager);
        releaseOrderClaim();
        target = null;
        targetStand = null;
        interaction = null;
        requirements = List.of();
        worksite = Set.of();
        deliveryItems = Set.of();
        rejectedStorage.clear();
        deliveryTarget = null;
        villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
    }

    private static @Nullable Candidate findTarget(ServerLevel level, VillagerEntityMCA villager) {
        return findTarget(level, villager, null, true, true, false, true);
    }

    private static @Nullable Candidate findTarget(ServerLevel level, VillagerEntityMCA villager,
                                                   @Nullable ResourceLocation onlyTask,
                                                   boolean requireTargetReady,
                                                   boolean requireInteractionReady,
                                                   boolean requireInput,
                                                   boolean respectOrders) {
        List<Candidate> candidates = findTargets(
                level, villager, onlyTask, requireTargetReady, requireInteractionReady,
                requireInput, respectOrders);
        return candidates.isEmpty() ? null : candidates.get(0);
    }

    private static List<Candidate> findTargets(ServerLevel level, VillagerEntityMCA villager,
                                               @Nullable ResourceLocation onlyTask,
                                               boolean requireTargetReady,
                                               boolean requireInteractionReady,
                                               boolean requireInput,
                                               boolean respectOrders) {
        return findTargets(level, villager, onlyTask, requireTargetReady, requireInteractionReady,
                requireInput, respectOrders, null);
    }

    private static List<Candidate> findTargets(ServerLevel level, VillagerEntityMCA villager,
                                               @Nullable ResourceLocation onlyTask,
                                               boolean requireTargetReady,
                                               boolean requireInteractionReady,
                                               boolean requireInput,
                                               boolean respectOrders,
                                               @Nullable Set<Long> assignedExtent) {
        ProfessionDef profession = profession(villager);
        List<WorkTaskDef> declarations = WorkTaskDeclarations.all(villager);
        if (declarations.isEmpty()) return List.of();

        List<Candidate> ordered = new ArrayList<>();
        for (WorkTaskDef task : declarations) {
            if (onlyTask != null && !onlyTask.equals(task.type())) continue;
            List<Candidate> taskCandidates = new ArrayList<>();
            for (WorkJobDef job : WorkJobs.forType(WorkJobDef.BLOCK_INTERACTION)) {
                if (!job.task().equals(task.type())) continue;
                WorkJobDef.BlockTarget target = job.target();
                if (target == null) continue;
                // A job with declared products is governed by item lines below, not by the
                // activity permission for its broad task id. Otherwise list-only plus "keep ten
                // bottles" would stop the interaction task before it ever saw the bottle line.
                boolean outputProducing = target.interactions().stream()
                        .anyMatch(option -> !option.outputIds().isEmpty());
                if (respectOrders && !outputProducing
                        && !WorksiteOrders.mayStart(level, villager, task.type())) continue;
                for (Set<Long> extent : targetExtents(
                        level, villager, profession, target, assignedExtent)) {
                    for (long packed : scanCells(extent)) {
                        BlockPos pos = BlockPos.of(packed);
                        ResourceLocation block = blockId(level, pos);
                        if (!target.matches(level, pos) || !task.allowsBlock(block)
                                || (requireTargetReady && !target.ready(level, pos))
                                || (requireInteractionReady
                                && !hasReadyInteraction(level, pos, target))
                                || (requireInput && !hasAvailableInteractionInput(
                                level, villager, pos, extent, target))) continue;
                        if (!com.aetherianartificer.townstead.storage.RoomOwnershipAccess
                                .mayAccess(level, villager, pos)) continue;
                        taskCandidates.add(new Candidate(job, target, task, pos.immutable(), extent));
                    }
                }
            }
            taskCandidates.sort(java.util.Comparator.comparingDouble(candidate ->
                    villager.distanceToSqr(Vec3.atCenterOf(candidate.pos()))));
            ordered.addAll(taskCandidates);
        }
        return List.copyOf(ordered);
    }

    /** Read-only availability probe used by worksite orders and other task engines. */
    public static boolean hasWork(ServerLevel level, VillagerEntityMCA villager,
                                  ResourceLocation task) {
        for (Candidate candidate : findTargets(level, villager, task, true, true, false, false)) {
            if (requirementsAvailable(level, villager, candidate)) return true;
        }
        return false;
    }

    private static boolean requirementsAvailable(ServerLevel level, VillagerEntityMCA villager,
                                                  Candidate candidate) {
        for (WorkJobDef.ManagedRequirement requirement : candidate.definition().requirements()) {
            if (requirement.satisfied(level, candidate.pos())) continue;
            WorkJobDef.Provision provision = requirement.provision();
            if (provision == null) return false;
            boolean available = false;
            for (BlockPos source : provision.at().select(SelectorContext.ofBlock(
                    level, candidate.pos(), villager))) {
                if (provisionInputAvailable(level, villager, source, candidate.extent(), provision)) {
                    available = true;
                    break;
                }
            }
            if (!available) return false;
        }
        return true;
    }

    /** Exact authored requirement state for profession feedback; never infers one condition from another. */
    public static RequirementState requirementState(ServerLevel level, VillagerEntityMCA villager,
                                                    ResourceLocation jobId, String requirementId) {
        for (Candidate candidate : findTargets(level, villager, null, true, false, false, true)) {
            if (!candidate.job().id().equals(jobId)) continue;
            for (WorkJobDef.ManagedRequirement requirement : candidate.definition().requirements()) {
                if (!requirement.id().equals(requirementId)) continue;
                if (requirement.satisfied(level, candidate.pos())) return RequirementState.SATISFIED;
                WorkJobDef.Provision provision = requirement.provision();
                if (provision == null) return RequirementState.MISSING_SOURCE;
                List<BlockPos> sources = provision.at().select(
                        SelectorContext.ofBlock(level, candidate.pos(), villager));
                if (sources.isEmpty()) return RequirementState.MISSING_SOURCE;
                for (BlockPos source : sources) {
                    if (provisionInputAvailable(level, villager, source, candidate.extent(), provision)) {
                        return RequirementState.PROVISIONABLE;
                    }
                }
                return RequirementState.MISSING_INPUT;
            }
        }
        return RequirementState.NOT_APPLICABLE;
    }

    private static boolean provisionInputAvailable(ServerLevel level, VillagerEntityMCA villager,
                                                    BlockPos source, Set<Long> extent,
                                                    WorkJobDef.Provision provision) {
        if (!provision.requiresItem()) {
            return provision.start().canRun(new BlockActionContext(level, source, villager));
        }
        return WorkIngredients.matchingToolAvailable(level, villager,
                stack -> provision.matches(level, source, stack), source, extent);
    }

    private static @Nullable List<RequirementSession> planRequirements(
            ServerLevel level, VillagerEntityMCA villager, Candidate candidate) {
        List<RequirementSession> result = new ArrayList<>();
        ManagedRequirementLeases ledger = ManagedRequirementLeases.get(level.getServer());
        for (WorkJobDef.ManagedRequirement requirement : candidate.definition().requirements()) {
            WorkJobDef.Provision provision = requirement.provision();
            List<BlockPos> sources = provision == null ? List.of() : provision.at().select(
                    SelectorContext.ofBlock(level, candidate.pos(), villager));
            if (requirement.satisfied(level, candidate.pos())) {
                if (provision != null) {
                    ManagedRequirementLeases.Key lease = ledger.acquireExisting(level,
                            candidate.job().id(), requirement.id(), sources, villager.getUUID());
                    if (lease != null) result.add(new RequirementSession(
                            requirement, BlockPos.of(lease.source()), lease, false));
                }
                continue;
            }
            if (provision == null) {
                releasePlanned(level, villager, result);
                return null;
            }
            BlockPos selected = null;
            for (BlockPos source : sources) {
                if (provisionInputAvailable(level, villager, source, candidate.extent(), provision)) {
                    selected = source.immutable();
                    break;
                }
            }
            if (selected == null) {
                releasePlanned(level, villager, result);
                return null;
            }
            result.add(new RequirementSession(requirement, selected, null, true));
        }
        return List.copyOf(result);
    }

    private static void releasePlanned(ServerLevel level, VillagerEntityMCA villager,
                                       List<RequirementSession> planned) {
        ManagedRequirementLeases ledger = ManagedRequirementLeases.get(level.getServer());
        for (RequirementSession session : planned) {
            if (session.lease != null) ledger.release(level.getServer(), session.lease, villager.getUUID());
        }
    }

    private void tickPreparation(ServerLevel level, VillagerEntityMCA villager, long gameTime) {
        while (requirementIndex < requirements.size()
                && !requirements.get(requirementIndex).needsStart) requirementIndex++;
        if (requirementIndex >= requirements.size()) {
            phase = Phase.WORK;
            moveForCurrentPhase(villager, gameTime);
            return;
        }
        RequirementSession session = requirements.get(requirementIndex);
        if (!approach(villager, session.source, gameTime)) return;
        if (!startProvision(level, villager, session)) {
            target = null;
            return;
        }
        WorkJobDef.Provision provision = session.requirement.provision();
        if (target == null || provision == null
                || !session.requirement.satisfied(level, target.pos())
                || !provision.sourceManaged(level, session.source)) {
            if (provision != null && provision.sourceManaged(level, session.source)) {
                provision.stop().run(new BlockActionContext(level, session.source, villager));
            }
            target = null;
            return;
        }
        ManagedRequirementLeases.Key lease = ManagedRequirementLeases.get(level.getServer())
                .acquireNew(level, target.job().id(), session.requirement.id(), target.pos(),
                        session.source, villager.getUUID());
        requirements.set(requirementIndex, new RequirementSession(
                session.requirement, session.source, lease, false));
        requirementIndex++;
        moveForCurrentPhase(villager, gameTime);
    }

    private boolean startProvision(ServerLevel level, VillagerEntityMCA villager,
                                   RequirementSession session) {
        WorkJobDef.Provision provision = session.requirement.provision();
        if (provision == null) return false;
        if (provision.requiresItem()) {
            StationSupplies.pullMatching(level, villager,
                    stack -> provision.matches(level, session.source, stack), 1,
                    session.source, worksite);
        }
        ItemStack supplied = takeProvisionItem(level, villager, session.source, provision);
        if (provision.requiresItem() && supplied.isEmpty()) return false;
        BlockActionContext context = new BlockActionContext(level, session.source, villager)
                .withItemRole("item", supplied);
        provision.start().run(context);
        StationProtocols.giveBack(villager, context.itemRole("item").copy());
        for (ItemStack returned : context.returnedItems()) StationProtocols.giveBack(villager, returned);
        if (context.succeeded()) villager.swing(InteractionHand.MAIN_HAND, true);
        return context.succeeded();
    }

    private static ItemStack takeProvisionItem(ServerLevel level, VillagerEntityMCA villager,
                                               BlockPos source, WorkJobDef.Provision provision) {
        if (!provision.requiresItem()) return ItemStack.EMPTY;
        SimpleContainer inventory = villager.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (provision.matches(level, source, stack)) return stack.split(1);
        }
        return ItemStack.EMPTY;
    }

    private void tickCleanup(ServerLevel level, VillagerEntityMCA villager, long gameTime) {
        while (requirementIndex >= 0 && requirements.get(requirementIndex).lease == null) {
            requirementIndex--;
        }
        if (requirementIndex < 0) {
            requirements = List.of();
            if (!deliveryItems.isEmpty() && hasCarriedOutput(villager, deliveryItems)) {
                phase = Phase.DELIVER;
                deliveryTarget = findDeliveryTarget(level, villager);
                moveForCurrentPhase(villager, gameTime);
            } else {
                finishCycle();
            }
            return;
        }
        RequirementSession session = requirements.get(requirementIndex);
        if (!approach(villager, session.source, gameTime)) return;
        ManagedRequirementLeases.get(level.getServer()).release(
                level.getServer(), session.lease, villager.getUUID());
        requirements.set(requirementIndex, new RequirementSession(
                session.requirement, session.source, null, false));
        villager.swing(InteractionHand.MAIN_HAND, true);
        requirementIndex--;
        moveForCurrentPhase(villager, gameTime);
    }

    private boolean approach(VillagerEntityMCA villager, BlockPos pos, long gameTime) {
        villager.getLookControl().setLookAt(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
        if (Stations.reachSq(villager.position(), villager.getEyeHeight(), pos) > USE_RANGE_SQ) {
            setWalkTarget(villager, pos);
            useAt = gameTime + WORK_DELAY;
            return false;
        }
        villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        return gameTime >= useAt;
    }

    /**
     * Approach a workstation from a safe adjacent floor cell. Walking directly to the target
     * block lets vanilla navigation treat a full counter top as the closest reachable surface,
     * which is why workers climbed onto bars and machines.
     */
    private boolean approachWorkstation(ServerLevel level, VillagerEntityMCA villager,
                                        BlockPos station, long gameTime) {
        if (targetStand == null
                || !com.aetherianartificer.townstead.work.WorkPathing.isSafeStandPosition(level, targetStand)) {
            targetStand = Stations.findStandingPosition(level, villager, station, USE_RANGE_SQ);
        }
        if (targetStand == null) {
            target = null;
            return false;
        }
        // Reach is measured from the stand, which was chosen within reach. Navigation stops short
        // of a stand's center, and from there a station at the edge of reach measured just out of
        // it, so the worker stood still facing the block until the task timed out.
        if (villager.distanceToSqr(Vec3.atBottomCenterOf(targetStand)) > 2.25d
                || Stations.reachSq(Vec3.atBottomCenterOf(targetStand), villager.getEyeHeight(), station) > USE_RANGE_SQ) {
            setWalkTarget(villager, targetStand);
            useAt = gameTime + WORK_DELAY;
            return false;
        }
        villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        return gameTime >= useAt;
    }

    private void moveForCurrentPhase(VillagerEntityMCA villager, long gameTime) {
        BlockPos next = target == null ? null : targetStand;
        if (phase == Phase.PREPARE && requirementIndex < requirements.size()) {
            next = requirements.get(requirementIndex).source;
        } else if (phase == Phase.CLEANUP && requirementIndex >= 0
                && requirementIndex < requirements.size()) {
            next = requirements.get(requirementIndex).source;
        } else if (phase == Phase.DELIVER) {
            next = deliveryTarget;
        }
        useAt = gameTime + WORK_DELAY;
        if (next != null) setWalkTarget(villager, next);
    }

    private void tickDelivery(ServerLevel level, VillagerEntityMCA villager, long gameTime) {
        if (deliveryItems.isEmpty() || !hasCarriedOutput(villager, deliveryItems)) {
            finishCycle();
            return;
        }
        if (deliveryTarget == null) {
            if (gameTime < useAt) return;
            deliveryTarget = findDeliveryTarget(level, villager);
            useAt = gameTime + WORK_DELAY;
            if (deliveryTarget == null) {
                villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
                return;
            }
            setWalkTarget(villager, deliveryTarget);
        }
        if (!approach(villager, deliveryTarget, gameTime)) return;

        int moved = PhysicalStorageDelivery.depositMatchingAt(
                level, villager, deliveryTarget, outputMatcher(deliveryItems));
        if (moved <= 0) rejectedStorage.add(deliveryTarget.asLong());
        villager.swing(InteractionHand.MAIN_HAND, true);
        deliveryTarget = null;
        useAt = gameTime + WORK_DELAY;

        if (!hasCarriedOutput(villager, deliveryItems)) {
            finishCycle();
            return;
        }
        deliveryTarget = findDeliveryTarget(level, villager);
        if (deliveryTarget != null) setWalkTarget(villager, deliveryTarget);
    }

    private @Nullable BlockPos findDeliveryTarget(ServerLevel level, VillagerEntityMCA villager) {
        return PhysicalStorageDelivery.findDestination(
                level, villager, worksite, outputMatcher(deliveryItems), rejectedStorage);
    }

    private void finishCycle() {
        target = null;
        targetStand = null;
        interaction = null;
        requirements = List.of();
        worksite = Set.of();
        deliveryItems = Set.of();
        rejectedStorage.clear();
        deliveryTarget = null;
    }

    private static boolean hasCarriedOutput(VillagerEntityMCA villager,
                                            Set<ResourceLocation> outputIds) {
        return !outputIds.isEmpty()
                && PhysicalStorageDelivery.hasMatching(villager, outputMatcher(outputIds));
    }

    private static java.util.function.Predicate<ItemStack> outputMatcher(
            Set<ResourceLocation> outputIds) {
        return stack -> outputIds.contains(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    private static Set<ResourceLocation> declaredOutputIds(VillagerEntityMCA villager) {
        java.util.LinkedHashSet<ResourceLocation> outputs = new java.util.LinkedHashSet<>();
        for (WorkTaskDef task : WorkTaskDeclarations.all(villager)) {
            for (WorkJobDef job : WorkJobs.forTask(task.type())) {
                if (!WorkJobDef.BLOCK_INTERACTION.equals(job.type()) || job.target() == null) continue;
                for (WorkJobDef.Interaction option : job.target().interactions()) {
                    outputs.addAll(option.outputIds());
                }
            }
        }
        return Set.copyOf(outputs);
    }

    private static Set<ResourceLocation> union(Set<ResourceLocation> existing,
                                               ResourceLocation added) {
        if (added == null || existing.contains(added)) return existing;
        java.util.LinkedHashSet<ResourceLocation> result = new java.util.LinkedHashSet<>(existing);
        result.add(added);
        return Set.copyOf(result);
    }

    private void renewRequirements(ServerLevel level, VillagerEntityMCA villager) {
        ManagedRequirementLeases ledger = ManagedRequirementLeases.get(level.getServer());
        for (RequirementSession session : requirements) {
            if (session.lease != null) ledger.renew(level.getServer(), session.lease, villager.getUUID());
        }
    }

    private void releaseAllRequirements(ServerLevel level, VillagerEntityMCA villager) {
        ManagedRequirementLeases ledger = ManagedRequirementLeases.get(level.getServer());
        for (RequirementSession session : requirements) {
            if (session.lease != null) ledger.release(level.getServer(), session.lease, villager.getUUID());
        }
    }

    private static boolean hasReadyInteraction(ServerLevel level, BlockPos pos,
                                               WorkJobDef.BlockTarget target) {
        for (WorkJobDef.Interaction option : target.interactions()) {
            if (option.ready(level, pos)) return true;
        }
        return false;
    }

    private static boolean hasAvailableInteractionInput(
            ServerLevel level, VillagerEntityMCA villager, BlockPos pos, Set<Long> extent,
            WorkJobDef.BlockTarget target) {
        for (WorkJobDef.Interaction option : target.interactions()) {
            if (!option.ready(level, pos)) continue;
            if (!option.requiresItem()) return true;
            if (interactionAvailable(level, villager, pos, extent, option, false)) return true;
        }
        return false;
    }

    private static @Nullable WorksiteOrders.OutputChoice<WorkJobDef.Interaction> chooseInteraction(
            ServerLevel level, VillagerEntityMCA villager, Candidate target, boolean gatherInput) {
        return WorksiteOrders.chooseOutput(level, villager, target.pos(),
                target.definition().interactions(), WorkJobDef.Interaction::outputIds,
                option -> interactionAvailable(level, villager, target.pos(), target.extent(),
                        option, gatherInput));
    }

    private static boolean interactionAvailable(
            ServerLevel level, VillagerEntityMCA villager, BlockPos center, Set<Long> extent,
            WorkJobDef.Interaction candidate, boolean gatherInput) {
        if (hasMatching(level, center, villager.getInventory(), candidate)) return true;
        if (!candidate.ready(level, center) || !candidate.requiresItem()) return false;
        // Restricted inputs are carried from a real depot during FETCH, never remotely pulled.
        if (!candidate.sourceBuildings().isEmpty()) {
            return depotPull(level, villager, center, candidate) != null;
        }
        if (!gatherInput) {
            return WorkIngredients.matchingToolAvailable(level, villager,
                    stack -> candidate.matches(level, center, stack), center, extent);
        }
        StationSupplies.pullMatching(level, villager,
                stack -> candidate.matches(level, center, stack), 1, center, extent);
        return hasMatching(level, center, villager.getInventory(), candidate);
    }

    private static Set<Long> sourcePositions(VillagerEntityMCA villager,
                                              WorkJobDef.Interaction interaction) {
        Set<Long> positions = new HashSet<>();
        ProfessionCapacity.resolveVillage(villager).ifPresent(village -> {
            for (var building : McaBuildings.all(village)) {
                if (!building.isComplete() || !interaction.matchesSourceBuilding(building.getType())) continue;
                // Registered furniture only: room flood-fills and nearby-container searches
                // can cross into a neighbouring household. Depots explicitly require storage.
                building.getBlockPosStream().forEach(pos -> positions.add(pos.asLong()));
            }
        });
        return positions;
    }

    private static @Nullable WorkIngredients.PhysicalPull depotPull(
            ServerLevel level, VillagerEntityMCA villager, BlockPos target,
            WorkJobDef.Interaction interaction) {
        Set<Long> positions = sourcePositions(villager, interaction);
        positions.removeIf(pos -> !level.isLoaded(BlockPos.of(pos)));
        if (positions.isEmpty()) return null;
        java.util.function.Predicate<ItemStack> matcher = stack -> interaction.matches(level, target, stack);
        var slot = com.aetherianartificer.townstead.storage.WorksiteStorageIndex
                .snapshot(level, villager, positions)
                .findBestSlotAt(villager, matcher,
                        com.aetherianartificer.townstead.storage.StorageUse.INGREDIENT, positions);
        return slot == null ? null : new WorkIngredients.PhysicalPull(slot, matcher, 1, false, "depot supplies");
    }

    private boolean perform(ServerLevel level, VillagerEntityMCA villager,
                            Candidate target, WorkJobDef.Interaction interaction,
                            Set<Long> extent, long gameTime) {
        ItemStack supplied = takeMatching(level, target.pos(), villager.getInventory(), interaction);
        if (interaction.requiresItem() && supplied.isEmpty()) return false;

        BlockActionContext context = new BlockActionContext(level, target.pos(), villager)
                .withItemRole("item", supplied);
        interaction.action().run(context);

        ItemStack itemRemainder = context.itemRole("item").copy();
        List<ItemStack> outputs = new ArrayList<>(context.returnedItems());
        if (context.succeeded()) {
            outputs.addAll(StationDropOutputs.collectWithinWorksite(
                    level, target.pos(), interaction.outputIds(), extent));
        }

        int produced = 0;
        int orderedProduced = 0;
        ResourceLocation firstOutput = null;
        if (!itemRemainder.isEmpty()) {
            ResourceLocation remainderId = BuiltInRegistries.ITEM.getKey(itemRemainder.getItem());
            if (context.succeeded() && interaction.outputIds().contains(remainderId)) {
                // Player-like interactions may replace the input in hand rather than drop an
                // entity (a glass bottle becomes a honey bottle). That replacement is output,
                // not a reusable tool remainder, and belongs in the same storage/history path.
                outputs.add(itemRemainder);
            } else {
                StationProtocols.giveBack(villager, itemRemainder);
            }
        }
        for (ItemStack stack : outputs) {
            if (stack.isEmpty()) continue;
            ResourceLocation item = BuiltInRegistries.ITEM.getKey(stack.getItem());
            if (context.succeeded() && (interaction.outputIds().isEmpty()
                    || interaction.outputIds().contains(item))) {
                if (firstOutput == null) firstOutput = item;
                produced += stack.getCount();
                if (item.equals(claimedOutput)) orderedProduced += stack.getCount();
                StationProtocols.giveBack(villager, stack);
                deliveryItems = union(deliveryItems, item);
            } else {
                StationProtocols.giveBack(villager, stack);
            }
        }
        if (!context.succeeded()) return false;

        finishOrderClaim(orderedProduced);

        villager.swing(InteractionHand.MAIN_HAND, true);
        ResourceLocation career = ProfessionDefs.canonicalId(BuiltInRegistries.VILLAGER_PROFESSION
                .getKey(villager.getVillagerData().getProfession()));
        CareerProgression.completeWork(villager, career, Math.max(1, interaction.xp()), gameTime,
                interaction.activityKey(target.job()), firstOutput, "item", Math.max(1, produced),
                java.util.Map.of("job", target.job().id().toString(),
                        "amount", Integer.toString(Math.max(1, produced))));
        return true;
    }

    /** Reserve the exact line that selected this harvest so another worker sees it in progress. */
    private void claimOrder(ServerLevel level, BlockPos anchor,
                            WorksiteOrders.OutputChoice<WorkJobDef.Interaction> choice) {
        if (choice.order() == null || choice.output() == null) return;
        Worksite site = com.aetherianartificer.townstead.work.site.Worksites.of(level, anchor);
        if (site == null) return;
        claimedOrder = choice.order();
        claimedOrderSite = site;
        claimedOutput = choice.output();
        // The authored count is planning information, not an item grant: the real block use still
        // decides what physically appears, and completion credits that observed count.
        claimedAmount = Math.max(1, choice.candidate().expectedCount());
        claimedLease = claimedOrder.claim(claimedAmount, level.getGameTime() + CLAIM_LEASE_TICKS);
        site.bumpOrdersRevision();
    }

    /** The block use succeeded; release the reservation and credit what physically appeared. */
    private void finishOrderClaim(int produced) {
        if (claimedOrder == null) return;
        claimedOrder.finish(claimedLease, Math.max(0, produced));
        if (claimedOrderSite != null) claimedOrderSite.bumpOrdersRevision();
        clearOrderClaim();
    }

    /** A path, requirement or action failed before production; put the line back untouched. */
    private void releaseOrderClaim() {
        if (claimedOrder != null) {
            claimedOrder.abandon(claimedLease);
            if (claimedOrderSite != null) claimedOrderSite.bumpOrdersRevision();
        }
        clearOrderClaim();
    }

    private void clearOrderClaim() {
        claimedOrder = null;
        claimedOrderSite = null;
        claimedOutput = null;
        claimedAmount = 0;
        claimedLease = null;
    }

    private static boolean hasMatching(ServerLevel level, BlockPos pos,
                                       SimpleContainer inventory, WorkJobDef.Interaction interaction) {
        if (!interaction.requiresItem()) return interaction.ready(level, pos);
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (interaction.matches(level, pos, inventory.getItem(slot))) return true;
        }
        return false;
    }

    private static ItemStack takeMatching(ServerLevel level, BlockPos pos, SimpleContainer inventory,
                                          WorkJobDef.Interaction interaction) {
        if (!interaction.requiresItem()) return ItemStack.EMPTY;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (interaction.matches(level, pos, stack)) return stack.split(1);
        }
        return ItemStack.EMPTY;
    }

    private static @Nullable ProfessionDef profession(VillagerEntityMCA villager) {
        return ProfessionDefs.byId(BuiltInRegistries.VILLAGER_PROFESSION
                .getKey(villager.getVillagerData().getProfession()));
    }

    private static ResourceLocation blockId(ServerLevel level, BlockPos pos) {
        return BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos).getBlock());
    }

    /** Work areas explicitly named by a Job, or the worker's assigned site when none are named. */
    private static List<Set<Long>> targetExtents(ServerLevel level, VillagerEntityMCA villager,
                                                  @Nullable ProfessionDef profession,
                                                  WorkJobDef.BlockTarget target,
                                                  @Nullable Set<Long> assignedExtent) {
        if (target.buildings().isEmpty()) {
            Set<Long> assigned = assignedExtent != null
                    ? assignedExtent
                    : ProfessionSites.extentOf(level, villager, profession);
            return assigned.isEmpty() ? List.of() : List.of(assigned);
        }
        var village = ProfessionCapacity.resolveVillage(villager);
        if (village.isEmpty()) return List.of();
        List<Set<Long>> result = new ArrayList<>();
        for (var building : McaBuildings.all(village.get())) {
            if (!building.isComplete() || !target.matchesBuilding(building.getType())) continue;
            Set<Long> extent = com.aetherianartificer.townstead.work.WorkSiteBounds
                    .workArea(level, building);
            if (!extent.isEmpty()) result.add(extent);
        }
        return List.copyOf(result);
    }

    /**
     * The work area plus the two cells above each of its cells. MCA's room footprint holds floor
     * cells and the type's recorded blocks, and the flood fill reaches only head height, so a
     * block hung or shelved over the floor, such as a carcass under a ceiling hook, was never a
     * candidate. Reach and stand checks still decide whether it can be worked.
     */
    private static Set<Long> scanCells(Set<Long> extent) {
        Set<Long> cells = new java.util.LinkedHashSet<>(extent);
        for (long packed : extent) {
            BlockPos pos = BlockPos.of(packed);
            cells.add(pos.above().asLong());
            cells.add(pos.above(2).asLong());
        }
        return cells;
    }

    private static void setWalkTarget(VillagerEntityMCA villager, BlockPos pos) {
        villager.getBrain().setMemory(MemoryModuleType.WALK_TARGET,
                new WalkTarget(Vec3.atBottomCenterOf(pos), WALK_SPEED, 1));
    }

    private record Candidate(WorkJobDef job, WorkJobDef.BlockTarget definition,
                             WorkTaskDef task, BlockPos pos, Set<Long> extent) {}

    private enum Phase { FETCH, PREPARE, WORK, CLEANUP, DELIVER }

    private record RequirementSession(WorkJobDef.ManagedRequirement requirement, BlockPos source,
                                      @Nullable ManagedRequirementLeases.Key lease,
                                      boolean needsStart) {}
}

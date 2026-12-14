package com.aetherianartificer.townstead;

//? if forge {

/*import com.aetherianartificer.townstead.compat.travelerstitles.ClientCapsPayload;
import com.aetherianartificer.townstead.compat.travelerstitles.ClientCapsStore;
import com.aetherianartificer.townstead.compat.travelerstitles.TravelersTitlesBridge;
import com.aetherianartificer.townstead.compat.travelerstitles.VillageEnterTitlePayload;
import com.aetherianartificer.townstead.farming.FieldPostConfigSetPayload;
import com.aetherianartificer.townstead.farming.FieldPostConfigSyncPayload;
import com.aetherianartificer.townstead.farming.FieldPostGridSyncPayload;
import com.aetherianartificer.townstead.fatigue.FatigueClientStore;
import com.aetherianartificer.townstead.fatigue.FatigueData;
import com.aetherianartificer.townstead.fatigue.FatigueSetPayload;
import com.aetherianartificer.townstead.fatigue.FatigueSyncPayload;
import com.aetherianartificer.townstead.hunger.*;
import com.aetherianartificer.townstead.compat.thirst.ThirstBridgeResolver;
import com.aetherianartificer.townstead.thirst.ThirstClientStore;
import com.aetherianartificer.townstead.thirst.ThirstData;
import com.aetherianartificer.townstead.profession.ProfessionClientStore;
import com.aetherianartificer.townstead.profession.ProfessionQueryPayload;
import com.aetherianartificer.townstead.profession.ProfessionScanner;
import com.aetherianartificer.townstead.profession.ProfessionSlotRules;
import com.aetherianartificer.townstead.profession.ProfessionTradeLedger;
import com.aetherianartificer.townstead.profession.ProfessionSetPayload;
import com.aetherianartificer.townstead.profession.ProfessionSyncPayload;
import com.aetherianartificer.townstead.shift.ShiftClientStore;
import com.aetherianartificer.townstead.shift.ShiftData;
import com.aetherianartificer.townstead.shift.ShiftScheduleApplier;
import com.aetherianartificer.townstead.shift.ShiftSetPayload;
import com.aetherianartificer.townstead.shift.ShiftSyncPayload;
import com.aetherianartificer.townstead.shift.ShiftWeekSetPayload;
import com.aetherianartificer.townstead.shift.ShiftWeekSyncPayload;
import com.aetherianartificer.townstead.shift.weekplan.WeekPlan;
import com.aetherianartificer.townstead.shift.weekplan.WeekPlanApplyPayload;
import com.aetherianartificer.townstead.shift.weekplan.WeekPlanClientStore;
import com.aetherianartificer.townstead.shift.weekplan.WeekPlanDeletePayload;
import com.aetherianartificer.townstead.shift.weekplan.WeekPlanRegistry;
import com.aetherianartificer.townstead.shift.weekplan.WeekPlanSavePayload;
import com.aetherianartificer.townstead.shift.weekplan.WeekPlanSavedData;
import com.aetherianartificer.townstead.shift.weekplan.WeekPlanSyncPayload;
import com.aetherianartificer.townstead.shift.template.ShiftTemplate;
import com.aetherianartificer.townstead.shift.template.ShiftTemplateApplyPayload;
import com.aetherianartificer.townstead.shift.template.ShiftTemplateClientStore;
import com.aetherianartificer.townstead.shift.template.ShiftTemplateDeletePayload;
import com.aetherianartificer.townstead.shift.template.ShiftTemplateRegistry;
import com.aetherianartificer.townstead.shift.template.ShiftTemplateSavePayload;
import com.aetherianartificer.townstead.shift.template.ShiftTemplateSavedData;
import com.aetherianartificer.townstead.shift.template.ShiftTemplateSyncPayload;
import com.aetherianartificer.townstead.villager.TownsteadVillager;
import com.aetherianartificer.townstead.villager.TownsteadVillagerState;
import com.aetherianartificer.townstead.villager.TownsteadVillagers;
import com.aetherianartificer.townstead.village.VillageResidentClientStore;
import com.aetherianartificer.townstead.village.VillageResidentRoster;
import com.aetherianartificer.townstead.village.VillageResidentsSyncPayload;
import com.aetherianartificer.townstead.thirst.ThirstClientStore;
import com.aetherianartificer.townstead.thirst.ThirstData;
import com.aetherianartificer.townstead.thirst.ThirstSetPayload;
import com.aetherianartificer.townstead.thirst.ThirstSyncPayload;
import com.aetherianartificer.townstead.temperature.TemperatureClientStore;
import com.aetherianartificer.townstead.temperature.TemperatureSetPayload;
import com.aetherianartificer.townstead.temperature.TemperatureSyncPayload;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.conczin.mca.server.world.data.Village;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

public final class TownsteadNetwork {
    private TownsteadNetwork() {}

    private static final String PROTOCOL_VERSION = "22";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(Townstead.MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static int nextId = 0;

    public static void register() {
        registerC2S(com.aetherianartificer.townstead.story.net.StoryC2SPayload.class,
                com.aetherianartificer.townstead.story.net.StoryC2SPayload::write,
                com.aetherianartificer.townstead.story.net.StoryC2SPayload::read,
                (payload, sp) -> com.aetherianartificer.townstead.story.StoryService.handle(sp, payload));
        registerS2C(com.aetherianartificer.townstead.story.net.StoryS2CPayload.class,
                com.aetherianartificer.townstead.story.net.StoryS2CPayload::write,
                com.aetherianartificer.townstead.story.net.StoryS2CPayload::read,
                payload -> com.aetherianartificer.townstead.client.story.StoryClient.handle(payload));
        registerS2C(com.aetherianartificer.townstead.story.net.StoryQuestSyncS2CPayload.class,
                com.aetherianartificer.townstead.story.net.StoryQuestSyncS2CPayload::write,
                com.aetherianartificer.townstead.story.net.StoryQuestSyncS2CPayload::read,
                payload -> com.aetherianartificer.townstead.client.story.StoryClient.setQuests(payload));
        registerS2C(com.aetherianartificer.townstead.naming.PlayerFamiliesS2CPayload.class,
                com.aetherianartificer.townstead.naming.PlayerFamiliesS2CPayload::write,
                com.aetherianartificer.townstead.naming.PlayerFamiliesS2CPayload::read,
                payload -> com.aetherianartificer.townstead.naming.NameClientStore.setPlayerFamilies(payload.families()));
        registerS2C(com.aetherianartificer.townstead.naming.NamingCatalogS2CPayload.class,
                com.aetherianartificer.townstead.naming.NamingCatalogS2CPayload::write,
                com.aetherianartificer.townstead.naming.NamingCatalogS2CPayload::read,
                payload -> com.aetherianartificer.townstead.client.naming.NamingCatalogClient.set(payload));
        registerS2C(com.aetherianartificer.townstead.naming.NameSyncPayload.class,
                com.aetherianartificer.townstead.naming.NameSyncPayload::encode,
                com.aetherianartificer.townstead.naming.NameSyncPayload::decode,
                payload -> com.aetherianartificer.townstead.client.naming.NameSyncClient.apply(payload));
        // Server -> Client
        registerS2C(com.aetherianartificer.townstead.switchboard.SwitchboardOpenS2CPayload.class,
                com.aetherianartificer.townstead.switchboard.SwitchboardOpenS2CPayload::write,
                com.aetherianartificer.townstead.switchboard.SwitchboardOpenS2CPayload::read,
                payload -> com.aetherianartificer.townstead.client.gui.switchboard.SwitchboardScreen.open(payload));
        registerC2S(com.aetherianartificer.townstead.rebirth.RebirthRequestC2SPayload.class,
                com.aetherianartificer.townstead.rebirth.RebirthRequestC2SPayload::write,
                com.aetherianartificer.townstead.rebirth.RebirthRequestC2SPayload::read,
                (payload, sp) -> com.aetherianartificer.townstead.rebirth.Rebirth.handleRequest(sp, payload));
        registerS2C(com.aetherianartificer.townstead.rebirth.CharacterNamesS2CPayload.class,
                com.aetherianartificer.townstead.rebirth.CharacterNamesS2CPayload::write,
                com.aetherianartificer.townstead.rebirth.CharacterNamesS2CPayload::read,
                payload -> com.aetherianartificer.townstead.client.rebirth.CharacterNameClient.set(payload.names()));
        registerS2C(com.aetherianartificer.townstead.rebirth.RebirthDestinyS2CPayload.class,
                com.aetherianartificer.townstead.rebirth.RebirthDestinyS2CPayload::write,
                com.aetherianartificer.townstead.rebirth.RebirthDestinyS2CPayload::read,
                payload -> com.aetherianartificer.townstead.client.rebirth.RebirthDestinyClient.offer());
        registerC2S(com.aetherianartificer.townstead.switchboard.SwitchboardSaveC2SPayload.class,
                com.aetherianartificer.townstead.switchboard.SwitchboardSaveC2SPayload::write,
                com.aetherianartificer.townstead.switchboard.SwitchboardSaveC2SPayload::read,
                (payload, sp) -> com.aetherianartificer.townstead.switchboard.SwitchboardServer.handleSave(sp, payload));
        registerC2S(com.aetherianartificer.townstead.switchboard.SwitchboardRequestC2SPayload.class,
                com.aetherianartificer.townstead.switchboard.SwitchboardRequestC2SPayload::write,
                com.aetherianartificer.townstead.switchboard.SwitchboardRequestC2SPayload::read,
                (payload, sp) -> com.aetherianartificer.townstead.switchboard.SwitchboardServer.handleRequest(sp));
        registerS2C(com.aetherianartificer.townstead.root.RootDiscoveredS2CPayload.class,
                com.aetherianartificer.townstead.root.RootDiscoveredS2CPayload::write,
                com.aetherianartificer.townstead.root.RootDiscoveredS2CPayload::read,
                payload -> com.aetherianartificer.townstead.client.root.RootDiscoveryToast.show(payload));
        registerS2C(com.aetherianartificer.townstead.root.EntityGlowS2CPayload.class,
                com.aetherianartificer.townstead.root.EntityGlowS2CPayload::write,
                com.aetherianartificer.townstead.root.EntityGlowS2CPayload::read,
                payload -> com.aetherianartificer.townstead.client.root.GeneEntityGlow.apply(payload));
        registerS2C(com.aetherianartificer.townstead.switchboard.SwitchboardSyncS2CPayload.class,
                com.aetherianartificer.townstead.switchboard.SwitchboardSyncS2CPayload::write,
                com.aetherianartificer.townstead.switchboard.SwitchboardSyncS2CPayload::read,
                com.aetherianartificer.townstead.switchboard.SwitchboardSyncS2CPayload::apply);
        registerS2C(HungerSyncPayload.class, HungerSyncPayload::write, HungerSyncPayload::read,
                TownsteadNetwork::handleHungerSync);
        registerS2C(com.aetherianartificer.townstead.needs.ConsumableEffectsSyncPayload.class,
                (p, buf) -> p.write(buf),
                com.aetherianartificer.townstead.needs.ConsumableEffectsSyncPayload::read,
                TownsteadNetwork::handleConsumableEffectsSync);
        registerS2C(com.aetherianartificer.townstead.culture.DestinyLabelsSyncPayload.class,
                (p, buf) -> p.write(buf),
                com.aetherianartificer.townstead.culture.DestinyLabelsSyncPayload::read,
                payload -> com.aetherianartificer.townstead.client.DestinyLabels.set(payload.labels()));
        registerS2C(com.aetherianartificer.townstead.dialogue.DialogueThemesSyncPayload.class,
                (p, buf) -> p.write(buf),
                com.aetherianartificer.townstead.dialogue.DialogueThemesSyncPayload::read,
                payload -> com.aetherianartificer.townstead.client.gui.dialogue.DialogueThemes.setServer(payload.themes()));
        registerS2C(com.aetherianartificer.townstead.block.haze.HazeKindsSyncPayload.class,
                (p, buf) -> p.write(buf),
                com.aetherianartificer.townstead.block.haze.HazeKindsSyncPayload::read,
                TownsteadNetwork::handleHazeKindsSync);
        registerS2C(FarmStatusSyncPayload.class, FarmStatusSyncPayload::write, FarmStatusSyncPayload::read,
                TownsteadNetwork::handleFarmStatusSync);
        registerS2C(FishermanStatusSyncPayload.class, FishermanStatusSyncPayload::write, FishermanStatusSyncPayload::read,
                TownsteadNetwork::handleFishermanStatusSync);
        registerS2C(com.aetherianartificer.townstead.spirit.VillageSpiritSyncPayload.class,
                (p, buf) -> com.aetherianartificer.townstead.spirit.VillageSpiritSyncPayload.write(buf, p),
                com.aetherianartificer.townstead.spirit.VillageSpiritSyncPayload::read,
                TownsteadNetwork::handleVillageSpiritSync);
        registerS2C(com.aetherianartificer.townstead.politics.order.VillageLocksS2CPayload.class,
                (p, buf) -> com.aetherianartificer.townstead.politics.order.VillageLocksS2CPayload.write(buf, p),
                com.aetherianartificer.townstead.politics.order.VillageLocksS2CPayload::read,
                com.aetherianartificer.townstead.politics.order.VillageLocks::accept);
        registerS2C(com.aetherianartificer.townstead.quest.QuestGiversS2CPayload.class,
                (p, buf) -> com.aetherianartificer.townstead.quest.QuestGiversS2CPayload.write(buf, p),
                com.aetherianartificer.townstead.quest.QuestGiversS2CPayload::read,
                com.aetherianartificer.townstead.quest.QuestGiversS2CPayload::accept);
        registerS2C(com.aetherianartificer.townstead.rest.RestSpotsSyncS2CPayload.class,
                (p, buf) -> com.aetherianartificer.townstead.rest.RestSpotsSyncS2CPayload.write(buf, p),
                com.aetherianartificer.townstead.rest.RestSpotsSyncS2CPayload::read,
                com.aetherianartificer.townstead.rest.RestSpotsSyncS2CPayload::accept);
        registerS2C(com.aetherianartificer.townstead.replace.WildPlateS2CPayload.class,
                (p, buf) -> com.aetherianartificer.townstead.replace.WildPlateS2CPayload.write(buf, p),
                com.aetherianartificer.townstead.replace.WildPlateS2CPayload::read,
                com.aetherianartificer.townstead.replace.WildPlateS2CPayload::accept);
        registerS2C(com.aetherianartificer.townstead.replace.WildNameS2CPayload.class,
                (p, buf) -> com.aetherianartificer.townstead.replace.WildNameS2CPayload.write(buf, p),
                com.aetherianartificer.townstead.replace.WildNameS2CPayload::read,
                com.aetherianartificer.townstead.replace.WildNameS2CPayload::accept);
        registerS2C(com.aetherianartificer.townstead.pheno.screen.ScreenEffectS2CPayload.class,
                (p, buf) -> com.aetherianartificer.townstead.pheno.screen.ScreenEffectS2CPayload.write(buf, p),
                com.aetherianartificer.townstead.pheno.screen.ScreenEffectS2CPayload::read,
                com.aetherianartificer.townstead.pheno.screen.ScreenEffectS2CPayload::accept);
        registerS2C(com.aetherianartificer.townstead.profession.ProfessionClothingSyncPayload.class,
                (p, buf) -> com.aetherianartificer.townstead.profession.ProfessionClothingSyncPayload.write(buf, p),
                com.aetherianartificer.townstead.profession.ProfessionClothingSyncPayload::read,
                com.aetherianartificer.townstead.profession.ProfessionClothingSyncPayload::accept);
        registerS2C(com.aetherianartificer.townstead.pheno.particle.DataParticlesS2CPayload.class,
                (p, buf) -> com.aetherianartificer.townstead.pheno.particle.DataParticlesS2CPayload.write(buf, p),
                com.aetherianartificer.townstead.pheno.particle.DataParticlesS2CPayload::read,
                com.aetherianartificer.townstead.pheno.particle.DataParticlesS2CPayload::accept);
        registerS2C(com.aetherianartificer.townstead.replace.WildCostumeS2CPayload.class,
                (p, buf) -> com.aetherianartificer.townstead.replace.WildCostumeS2CPayload.write(buf, p),
                com.aetherianartificer.townstead.replace.WildCostumeS2CPayload::read,
                com.aetherianartificer.townstead.replace.WildCostumeS2CPayload::accept);
        registerS2C(com.aetherianartificer.townstead.villager.DrownedPersonS2CPayload.class,
                (p, buf) -> com.aetherianartificer.townstead.villager.DrownedPersonS2CPayload.write(buf, p),
                com.aetherianartificer.townstead.villager.DrownedPersonS2CPayload::read,
                com.aetherianartificer.townstead.villager.DrownedPersonS2CPayload::accept);
        registerC2S(com.aetherianartificer.townstead.spirit.VillageSpiritQueryPayload.class,
                (p, buf) -> p.write(buf),
                com.aetherianartificer.townstead.spirit.VillageSpiritQueryPayload::read,
                TownsteadNetwork::handleVillageSpiritQuery);
        registerC2S(com.aetherianartificer.townstead.chronicle.net.ChronicleQueryC2SPayload.class,
                (p, buf) -> p.write(buf),
                com.aetherianartificer.townstead.chronicle.net.ChronicleQueryC2SPayload::read,
                TownsteadNetwork::handleChronicleQuery);
        registerC2S(com.aetherianartificer.townstead.chronicle.net.ChronicleShareNewsC2SPayload.class,
                (p, buf) -> p.write(buf),
                com.aetherianartificer.townstead.chronicle.net.ChronicleShareNewsC2SPayload::read,
                TownsteadNetwork::handleChronicleShareNews);
        registerS2C(com.aetherianartificer.townstead.chronicle.net.ChroniclePageS2CPayload.class,
                (p, buf) -> p.write(buf),
                com.aetherianartificer.townstead.chronicle.net.ChroniclePageS2CPayload::read,
                TownsteadNetwork::handleChroniclePage);
        registerS2C(com.aetherianartificer.townstead.chronicle.net.ChronicleOpenS2CPayload.class,
                (p, buf) -> p.write(buf),
                com.aetherianartificer.townstead.chronicle.net.ChronicleOpenS2CPayload::read,
                TownsteadNetwork::handleChronicleOpen);
        registerS2C(com.aetherianartificer.townstead.work.order.net.OrdersSnapshotS2CPayload.class,
                (p, buf) -> p.write(buf),
                com.aetherianartificer.townstead.work.order.net.OrdersSnapshotS2CPayload::read,
                TownsteadNetwork::handleOrdersSnapshot);
        registerS2C(com.aetherianartificer.townstead.storage.net.RoomOwnershipSnapshotS2CPayload.class,
                (p, buf) -> p.write(buf),
                com.aetherianartificer.townstead.storage.net.RoomOwnershipSnapshotS2CPayload::read,
                TownsteadNetwork::handleRoomOwnershipSnapshot);
        registerC2S(com.aetherianartificer.townstead.storage.net.RoomOwnershipSetC2SPayload.class,
                (p, buf) -> p.write(buf),
                com.aetherianartificer.townstead.storage.net.RoomOwnershipSetC2SPayload::read,
                TownsteadNetwork::handleRoomOwnershipSet);
        registerC2S(com.aetherianartificer.townstead.work.order.net.OrderEditC2SPayload.class,
                (p, buf) -> p.write(buf),
                com.aetherianartificer.townstead.work.order.net.OrderEditC2SPayload::read,
                TownsteadNetwork::handleOrderEdit);
        registerS2C(com.aetherianartificer.townstead.profession.career.CareerGraphS2CPayload.class,
                (p, buf) -> p.write(buf),
                com.aetherianartificer.townstead.profession.career.CareerGraphS2CPayload::read,
                TownsteadNetwork::handleCareerTree);
        registerC2S(com.aetherianartificer.townstead.profession.career.CareerChooseC2SPayload.class,
                (p, buf) -> p.write(buf),
                com.aetherianartificer.townstead.profession.career.CareerChooseC2SPayload::read,
                TownsteadNetwork::handleCareerChoose);
        registerC2S(com.aetherianartificer.townstead.profession.career.CareerTreeRequestC2SPayload.class,
                (p, buf) -> p.write(buf),
                com.aetherianartificer.townstead.profession.career.CareerTreeRequestC2SPayload::read,
                TownsteadNetwork::handleCareerTreeRequest);
        registerC2S(com.aetherianartificer.townstead.profession.career.CareerVocationC2SPayload.class,
                (p, buf) -> p.write(buf),
                com.aetherianartificer.townstead.profession.career.CareerVocationC2SPayload::read,
                TownsteadNetwork::handleCareerVocation);
        registerC2S(com.aetherianartificer.townstead.profession.career.CareerStampC2SPayload.class,
                (p, buf) -> p.write(buf),
                com.aetherianartificer.townstead.profession.career.CareerStampC2SPayload::read,
                TownsteadNetwork::handleCareerStamp);
        registerC2S(com.aetherianartificer.townstead.profession.career.CareerFocusC2SPayload.class,
                (p, buf) -> p.write(buf),
                com.aetherianartificer.townstead.profession.career.CareerFocusC2SPayload::read,
                TownsteadNetwork::handleCareerFocus);
        registerC2S(com.aetherianartificer.townstead.seal.SealC2SPayload.class,
                (p, buf) -> p.write(buf),
                com.aetherianartificer.townstead.seal.SealC2SPayload::read,
                (p, sp) -> com.aetherianartificer.townstead.seal.PersonalSeals.choose(sp, p.device(), p.dye()));
        registerS2C(com.aetherianartificer.townstead.livery.LiveryS2CPayload.class,
                com.aetherianartificer.townstead.livery.LiveryS2CPayload::write,
                com.aetherianartificer.townstead.livery.LiveryS2CPayload::read,
                p -> com.aetherianartificer.townstead.client.livery.LiveryClientStore.accept(p));
        registerS2C(com.aetherianartificer.townstead.seal.SealS2CPayload.class,
                com.aetherianartificer.townstead.seal.SealS2CPayload::write,
                com.aetherianartificer.townstead.seal.SealS2CPayload::read,
                p -> com.aetherianartificer.townstead.client.seal.ClientSeal.set(p.seal()));
        registerS2C(FishermanHookLinkPayload.class, FishermanHookLinkPayload::write, FishermanHookLinkPayload::read,
                TownsteadNetwork::handleFishermanHookLink);
        registerS2C(com.aetherianartificer.townstead.recognition.EnclosureGapS2CPayload.class,
                com.aetherianartificer.townstead.recognition.EnclosureGapS2CPayload::write,
                com.aetherianartificer.townstead.recognition.EnclosureGapS2CPayload::read,
                p -> com.aetherianartificer.townstead.client.building.EnclosureGapRenderer.show(p.pos()));

        // Client -> Server
        registerC2S(HungerSetPayload.class, HungerSetPayload::write, HungerSetPayload::read,
                TownsteadNetwork::handleHungerSet);

        // Always registered: SimpleChannel ids follow this order, so a conditional here would shift
        // every later packet when client and server mods differ.
        registerS2C(ThirstSyncPayload.class, ThirstSyncPayload::write, ThirstSyncPayload::read,
                TownsteadNetwork::handleThirstSync);
        registerC2S(ThirstSetPayload.class, ThirstSetPayload::write, ThirstSetPayload::read,
                TownsteadNetwork::handleThirstSet);

        // Fatigue management
        registerS2C(FatigueSyncPayload.class, FatigueSyncPayload::write, FatigueSyncPayload::read,
                TownsteadNetwork::handleFatigueSync);
        registerC2S(FatigueSetPayload.class, FatigueSetPayload::write, FatigueSetPayload::read,
                TownsteadNetwork::handleFatigueSet);

        // Temperature
        registerS2C(TemperatureSyncPayload.class, TemperatureSyncPayload::write, TemperatureSyncPayload::read,
                TownsteadNetwork::handleTemperatureSync);
        registerS2C(com.aetherianartificer.townstead.temperature.ThermometerReadingPayload.class,
                com.aetherianartificer.townstead.temperature.ThermometerReadingPayload::write,
                com.aetherianartificer.townstead.temperature.ThermometerReadingPayload::read,
                TownsteadNetwork::handleThermometerReading);
        registerS2C(com.aetherianartificer.townstead.temperature.PlayerEnvironmentPayload.class,
                com.aetherianartificer.townstead.temperature.PlayerEnvironmentPayload::write,
                com.aetherianartificer.townstead.temperature.PlayerEnvironmentPayload::read,
                TownsteadNetwork::handlePlayerEnvironment);
        registerS2C(com.aetherianartificer.townstead.temperature.ThermostatSnapshotPayload.class,
                com.aetherianartificer.townstead.temperature.ThermostatSnapshotPayload::write,
                com.aetherianartificer.townstead.temperature.ThermostatSnapshotPayload::read,
                TownsteadNetwork::handleThermostatSnapshot);
        registerS2C(com.aetherianartificer.townstead.politics.charter.CharterSnapshotS2CPayload.class,
                (p, buf) -> p.write(buf),
                com.aetherianartificer.townstead.politics.charter.CharterSnapshotS2CPayload::read,
                TownsteadNetwork::handleCharterSnapshot);
        registerS2C(com.aetherianartificer.townstead.politics.charter.CharterCeremonyS2CPayload.class,
                (p, buf) -> p.write(buf),
                com.aetherianartificer.townstead.politics.charter.CharterCeremonyS2CPayload::read,
                TownsteadNetwork::handleCharterCeremony);
        registerC2S(com.aetherianartificer.townstead.politics.charter.CharterActionC2SPayload.class,
                (p, buf) -> p.write(buf),
                com.aetherianartificer.townstead.politics.charter.CharterActionC2SPayload::read,
                com.aetherianartificer.townstead.politics.charter.CharterBellService::handle);
        registerC2S(com.aetherianartificer.townstead.temperature.ThermostatRequestPayload.class,
                com.aetherianartificer.townstead.temperature.ThermostatRequestPayload::write,
                com.aetherianartificer.townstead.temperature.ThermostatRequestPayload::read,
                com.aetherianartificer.townstead.temperature.ThermostatInteraction::handle);
        registerC2S(TemperatureSetPayload.class, TemperatureSetPayload::write, TemperatureSetPayload::read,
                TownsteadNetwork::handleTemperatureSet);

        // Shift management
        registerS2C(ShiftSyncPayload.class, ShiftSyncPayload::write, ShiftSyncPayload::read,
                TownsteadNetwork::handleShiftSync);
        registerC2S(ShiftSetPayload.class, ShiftSetPayload::write, ShiftSetPayload::read,
                TownsteadNetwork::handleShiftSet);

        // Shift templates
        registerS2C(ShiftTemplateSyncPayload.class, ShiftTemplateSyncPayload::write, ShiftTemplateSyncPayload::read,
                TownsteadNetwork::handleShiftTemplateSync);
        registerC2S(ShiftTemplateSavePayload.class, ShiftTemplateSavePayload::write, ShiftTemplateSavePayload::read,
                TownsteadNetwork::handleShiftTemplateSave);
        registerC2S(ShiftTemplateDeletePayload.class, ShiftTemplateDeletePayload::write, ShiftTemplateDeletePayload::read,
                TownsteadNetwork::handleShiftTemplateDelete);
        registerC2S(ShiftTemplateApplyPayload.class, ShiftTemplateApplyPayload::write, ShiftTemplateApplyPayload::read,
                TownsteadNetwork::handleShiftTemplateApply);

        // Weekly schedule + week plans
        registerS2C(ShiftWeekSyncPayload.class, ShiftWeekSyncPayload::write, ShiftWeekSyncPayload::read,
                TownsteadNetwork::handleShiftWeekSync);
        registerC2S(ShiftWeekSetPayload.class, ShiftWeekSetPayload::write, ShiftWeekSetPayload::read,
                TownsteadNetwork::handleShiftWeekSet);
        registerS2C(WeekPlanSyncPayload.class, WeekPlanSyncPayload::write, WeekPlanSyncPayload::read,
                TownsteadNetwork::handleWeekPlanSync);
        registerS2C(com.aetherianartificer.townstead.clothing.wardrobe.WardrobeSyncPayload.class,
                com.aetherianartificer.townstead.clothing.wardrobe.WardrobeSyncPayload::write,
                com.aetherianartificer.townstead.clothing.wardrobe.WardrobeSyncPayload::read,
                TownsteadNetwork::handleWardrobeSync);
        registerC2S(com.aetherianartificer.townstead.clothing.wardrobe.WardrobeAssignPayload.class,
                com.aetherianartificer.townstead.clothing.wardrobe.WardrobeAssignPayload::write,
                com.aetherianartificer.townstead.clothing.wardrobe.WardrobeAssignPayload::read,
                TownsteadNetwork::handleWardrobeAssign);
        registerC2S(WeekPlanSavePayload.class, WeekPlanSavePayload::write, WeekPlanSavePayload::read,
                TownsteadNetwork::handleWeekPlanSave);
        registerC2S(WeekPlanDeletePayload.class, WeekPlanDeletePayload::write, WeekPlanDeletePayload::read,
                TownsteadNetwork::handleWeekPlanDelete);
        registerC2S(WeekPlanApplyPayload.class, WeekPlanApplyPayload::write, WeekPlanApplyPayload::read,
                TownsteadNetwork::handleWeekPlanApply);

        // Profession management
        registerC2S(ProfessionQueryPayload.class, ProfessionQueryPayload::write, ProfessionQueryPayload::read,
                TownsteadNetwork::handleProfessionQuery);
        registerS2C(ProfessionSyncPayload.class, ProfessionSyncPayload::write, ProfessionSyncPayload::read,
                TownsteadNetwork::handleProfessionSync);
        registerS2C(VillageResidentsSyncPayload.class, VillageResidentsSyncPayload::write, VillageResidentsSyncPayload::read,
                TownsteadNetwork::handleVillageResidentsSync);
        registerC2S(ProfessionSetPayload.class, ProfessionSetPayload::write, ProfessionSetPayload::read,
                TownsteadNetwork::handleProfessionSet);

        // Field Post
        registerC2S(FieldPostConfigSetPayload.class, FieldPostConfigSetPayload::write, FieldPostConfigSetPayload::read,
                TownsteadNetwork::handleFieldPostConfigSet);
        registerS2C(FieldPostConfigSyncPayload.class, FieldPostConfigSyncPayload::write, FieldPostConfigSyncPayload::read,
                TownsteadNetwork::handleFieldPostConfigSync);
        registerS2C(FieldPostGridSyncPayload.class, FieldPostGridSyncPayload::write, FieldPostGridSyncPayload::read,
                TownsteadNetwork::handleFieldPostGridSync);

        // Traveler's Titles integration
        registerC2S(ClientCapsPayload.class, ClientCapsPayload::write, ClientCapsPayload::read,
                TownsteadNetwork::handleClientCaps);
        registerS2C(VillageEnterTitlePayload.class, VillageEnterTitlePayload::write, VillageEnterTitlePayload::read,
                TownsteadNetwork::handleVillageEnterTitle);

        // Emotecraft animation triggers
        registerS2C(com.aetherianartificer.townstead.emote.EmoteTriggerS2CPayload.class,
                com.aetherianartificer.townstead.emote.EmoteTriggerS2CPayload::write,
                com.aetherianartificer.townstead.emote.EmoteTriggerS2CPayload::read,
                TownsteadNetwork::handleEmoteTriggerS2C);
        registerS2C(com.aetherianartificer.townstead.performance.NativePerformanceS2CPayload.class,
                com.aetherianartificer.townstead.performance.NativePerformanceS2CPayload::write,
                com.aetherianartificer.townstead.performance.NativePerformanceS2CPayload::read,
                TownsteadNetwork::handleNativePerformanceS2C);
        // Expression subsystem payloads.
        registerS2C(com.aetherianartificer.townstead.expression.ExpressionCueS2CPayload.class,
                com.aetherianartificer.townstead.expression.ExpressionCueS2CPayload::write,
                com.aetherianartificer.townstead.expression.ExpressionCueS2CPayload::read,
                TownsteadNetwork::handleExpressionCueS2C);
        registerC2S(com.aetherianartificer.townstead.emote.EmoteTriggerC2SPayload.class,
                com.aetherianartificer.townstead.emote.EmoteTriggerC2SPayload::write,
                com.aetherianartificer.townstead.emote.EmoteTriggerC2SPayload::read,
                TownsteadNetwork::handleEmoteTriggerC2S);
        registerC2S(com.aetherianartificer.townstead.reaction.net.GestureNotifyC2SPayload.class,
                com.aetherianartificer.townstead.reaction.net.GestureNotifyC2SPayload::write,
                com.aetherianartificer.townstead.reaction.net.GestureNotifyC2SPayload::read,
                TownsteadNetwork::handleGestureNotifyC2S);
        registerC2S(com.aetherianartificer.townstead.reaction.net.DialogueStateC2SPayload.class,
                com.aetherianartificer.townstead.reaction.net.DialogueStateC2SPayload::write,
                com.aetherianartificer.townstead.reaction.net.DialogueStateC2SPayload::read,
                TownsteadNetwork::handleDialogueStateC2S);
        registerS2C(com.aetherianartificer.townstead.calendar.CalendarSyncPayload.class,
                com.aetherianartificer.townstead.calendar.CalendarSyncPayload::write,
                com.aetherianartificer.townstead.calendar.CalendarSyncPayload::read,
                TownsteadNetwork::handleCalendarSync);
        registerS2C(com.aetherianartificer.townstead.calendar.VillagerLifeSyncPayload.class,
                com.aetherianartificer.townstead.calendar.VillagerLifeSyncPayload::write,
                com.aetherianartificer.townstead.calendar.VillagerLifeSyncPayload::read,
                TownsteadNetwork::handleVillagerLifeSync);
        registerC2S(com.aetherianartificer.townstead.calendar.VillagerLifeRequestC2SPayload.class,
                com.aetherianartificer.townstead.calendar.VillagerLifeRequestC2SPayload::write,
                com.aetherianartificer.townstead.calendar.VillagerLifeRequestC2SPayload::read,
                TownsteadNetwork::handleVillagerLifeRequest);
        registerC2S(com.aetherianartificer.townstead.villager.TownsteadEditorCommitPayload.class,
                com.aetherianartificer.townstead.villager.TownsteadEditorCommitPayload::write,
                com.aetherianartificer.townstead.villager.TownsteadEditorCommitPayload::read,
                TownsteadNetwork::handleTownsteadEditorCommit);
        registerS2C(com.aetherianartificer.townstead.calendar.CalendarStampSyncPayload.class,
                com.aetherianartificer.townstead.calendar.CalendarStampSyncPayload::write,
                com.aetherianartificer.townstead.calendar.CalendarStampSyncPayload::read,
                TownsteadNetwork::handleStampSync);
        registerC2S(com.aetherianartificer.townstead.calendar.CalendarStampActionC2SPayload.class,
                com.aetherianartificer.townstead.calendar.CalendarStampActionC2SPayload::write,
                com.aetherianartificer.townstead.calendar.CalendarStampActionC2SPayload::read,
                TownsteadNetwork::handleStampAction);

        // Bench Link
        registerC2S(com.aetherianartificer.townstead.devlink.BenchLinkActionC2SPayload.class,
                com.aetherianartificer.townstead.devlink.BenchLinkActionC2SPayload::write,
                com.aetherianartificer.townstead.devlink.BenchLinkActionC2SPayload::read,
                (payload, sp) -> com.aetherianartificer.townstead.devlink.BenchLinkStatus.handleAction(sp, payload));
        registerS2C(com.aetherianartificer.townstead.devlink.BenchLinkStatusS2CPayload.class,
                com.aetherianartificer.townstead.devlink.BenchLinkStatusS2CPayload::write,
                com.aetherianartificer.townstead.devlink.BenchLinkStatusS2CPayload::read,
                TownsteadNetwork::handleBenchLinkStatus);

        // Roots
        registerC2S(com.aetherianartificer.townstead.root.RootSetC2SPayload.class,
                com.aetherianartificer.townstead.root.RootSetC2SPayload::write,
                com.aetherianartificer.townstead.root.RootSetC2SPayload::read,
                TownsteadNetwork::handleRootSet);
        registerC2S(com.aetherianartificer.townstead.root.RootFoundingC2SPayload.class,
                com.aetherianartificer.townstead.root.RootFoundingC2SPayload::write,
                com.aetherianartificer.townstead.root.RootFoundingC2SPayload::read,
                TownsteadNetwork::handleRootFounding);
        registerS2C(com.aetherianartificer.townstead.root.RootFoundingS2CPayload.class,
                com.aetherianartificer.townstead.root.RootFoundingS2CPayload::write,
                com.aetherianartificer.townstead.root.RootFoundingS2CPayload::read,
                com.aetherianartificer.townstead.client.root.RootFoundingClient::accept);
        registerC2S(com.aetherianartificer.townstead.inventory.VillagerCurioRenderC2SPayload.class,
                com.aetherianartificer.townstead.inventory.VillagerCurioRenderC2SPayload::write,
                com.aetherianartificer.townstead.inventory.VillagerCurioRenderC2SPayload::read,
                (payload, sp) -> com.aetherianartificer.townstead.inventory.VillagerCurioRender.toggle(sp, payload));
        registerC2S(com.aetherianartificer.townstead.root.SetGeneVariantC2SPayload.class,
                com.aetherianartificer.townstead.root.SetGeneVariantC2SPayload::write,
                com.aetherianartificer.townstead.root.SetGeneVariantC2SPayload::read,
                TownsteadNetwork::handleSetGeneVariant);
        registerC2S(com.aetherianartificer.townstead.root.CommitRootGenesC2SPayload.class,
                com.aetherianartificer.townstead.root.CommitRootGenesC2SPayload::write,
                com.aetherianartificer.townstead.root.CommitRootGenesC2SPayload::read,
                TownsteadNetwork::handleCommitRootGenes);
        registerC2S(com.aetherianartificer.townstead.root.RootCountsC2SPayload.class,
                com.aetherianartificer.townstead.root.RootCountsC2SPayload::write,
                com.aetherianartificer.townstead.root.RootCountsC2SPayload::read,
                (payload, sp) -> com.aetherianartificer.townstead.root.RootCountsC2SPayload.handle(sp, payload));
        registerC2S(com.aetherianartificer.townstead.aspect.AspectC2SPayload.class,
                com.aetherianartificer.townstead.aspect.AspectC2SPayload::write,
                com.aetherianartificer.townstead.aspect.AspectC2SPayload::read,
                (payload, sp) -> com.aetherianartificer.townstead.aspect.AspectC2SPayload.handle(sp, payload));
        registerS2C(com.aetherianartificer.townstead.root.attachment.BodyPartLostS2CPayload.class,
                com.aetherianartificer.townstead.root.attachment.BodyPartLostS2CPayload::write,
                com.aetherianartificer.townstead.root.attachment.BodyPartLostS2CPayload::read,
                payload -> com.aetherianartificer.townstead.client.attachment.FallingPieces.want(payload.entityId(), payload.attachment(), payload.piece()));
        registerS2C(com.aetherianartificer.townstead.root.attachment.BodyPartsS2CPayload.class,
                com.aetherianartificer.townstead.root.attachment.BodyPartsS2CPayload::write,
                com.aetherianartificer.townstead.root.attachment.BodyPartsS2CPayload::read,
                payload -> com.aetherianartificer.townstead.client.attachment.BodyPartsClient.receive(payload));
        registerS2C(com.aetherianartificer.townstead.root.attachment.BodyValuesS2CPayload.class,
                com.aetherianartificer.townstead.root.attachment.BodyValuesS2CPayload::write,
                com.aetherianartificer.townstead.root.attachment.BodyValuesS2CPayload::read,
                payload -> com.aetherianartificer.townstead.root.attachment.BodyValues.receive(payload.entityId(), payload.values()));
        registerS2C(com.aetherianartificer.townstead.pheno.state.StateFormS2CPayload.class,
                com.aetherianartificer.townstead.pheno.state.StateFormS2CPayload::write,
                com.aetherianartificer.townstead.pheno.state.StateFormS2CPayload::read,
                payload -> com.aetherianartificer.townstead.client.state.StateFormClient.set(payload.entityId(), payload.rig(), payload.talk(), payload.variants()));
        registerS2C(com.aetherianartificer.townstead.story.net.StoryCallS2CPayload.class,
                com.aetherianartificer.townstead.story.net.StoryCallS2CPayload::write,
                com.aetherianartificer.townstead.story.net.StoryCallS2CPayload::read,
                payload -> com.aetherianartificer.townstead.client.story.StoryCallMarks.set(payload.entityId(), payload.state()));
        registerC2S(com.aetherianartificer.townstead.persona.PersonaMenuC2SPayload.class,
                com.aetherianartificer.townstead.persona.PersonaMenuC2SPayload::write,
                com.aetherianartificer.townstead.persona.PersonaMenuC2SPayload::read,
                (payload, sp) -> com.aetherianartificer.townstead.persona.PersonaMenuC2SPayload.handle(sp, payload));
        registerS2C(com.aetherianartificer.townstead.persona.PersonaMenuS2CPayload.class,
                com.aetherianartificer.townstead.persona.PersonaMenuS2CPayload::write,
                com.aetherianartificer.townstead.persona.PersonaMenuS2CPayload::read,
                payload -> com.aetherianartificer.townstead.client.persona.PersonaMenuClient.accept(payload.entityId(), payload.persona()));
        registerS2C(com.aetherianartificer.townstead.root.RootCountsS2CPayload.class,
                com.aetherianartificer.townstead.root.RootCountsS2CPayload::write,
                com.aetherianartificer.townstead.root.RootCountsS2CPayload::read,
                payload -> com.aetherianartificer.townstead.client.root.RootWorldCounts.accept(payload.counts()));
        registerS2C(com.aetherianartificer.townstead.aspect.AspectS2CPayload.class,
                com.aetherianartificer.townstead.aspect.AspectS2CPayload::write,
                com.aetherianartificer.townstead.aspect.AspectS2CPayload::read,
                payload -> com.aetherianartificer.townstead.client.gui.aspect.AspectPage.accept(payload));
        registerS2C(com.aetherianartificer.townstead.compat.vampirism.VampirismTasksS2CPayload.class,
                com.aetherianartificer.townstead.compat.vampirism.VampirismTasksS2CPayload::write,
                com.aetherianartificer.townstead.compat.vampirism.VampirismTasksS2CPayload::read,
                payload -> com.aetherianartificer.townstead.client.gui.quest.adapter.VampirismTaskProvider.accept(payload));
        registerC2S(com.aetherianartificer.townstead.compat.vampirism.VampirismTaskMenuC2SPayload.class,
                com.aetherianartificer.townstead.compat.vampirism.VampirismTaskMenuC2SPayload::write,
                com.aetherianartificer.townstead.compat.vampirism.VampirismTaskMenuC2SPayload::read,
                (payload, sp) -> com.aetherianartificer.townstead.compat.vampirism.VampirismTaskMenuC2SPayload.handle(sp, payload));
        registerC2S(com.aetherianartificer.townstead.root.SetPersonalityC2SPayload.class,
                com.aetherianartificer.townstead.root.SetPersonalityC2SPayload::write,
                com.aetherianartificer.townstead.root.SetPersonalityC2SPayload::read,
                TownsteadNetwork::handleSetPersonality);
        registerC2S(com.aetherianartificer.townstead.root.ability.ActivateAbilityC2SPayload.class,
                com.aetherianartificer.townstead.root.ability.ActivateAbilityC2SPayload::write,
                com.aetherianartificer.townstead.root.ability.ActivateAbilityC2SPayload::read,
                TownsteadNetwork::handleActivateAbility);
        registerC2S(com.aetherianartificer.townstead.root.ability.AbilityViewRequestC2SPayload.class,
                com.aetherianartificer.townstead.root.ability.AbilityViewRequestC2SPayload::write,
                com.aetherianartificer.townstead.root.ability.AbilityViewRequestC2SPayload::read,
                TownsteadNetwork::handleAbilityViewRequest);
        registerS2C(com.aetherianartificer.townstead.root.ability.AbilityLoadoutS2CPayload.class,
                com.aetherianartificer.townstead.root.ability.AbilityLoadoutS2CPayload::write,
                com.aetherianartificer.townstead.root.ability.AbilityLoadoutS2CPayload::read,
                TownsteadNetwork::handleAbilityLoadoutSync);
        registerC2S(com.aetherianartificer.townstead.root.ability.AbilityLoadoutC2SPayload.class,
                com.aetherianartificer.townstead.root.ability.AbilityLoadoutC2SPayload::write,
                com.aetherianartificer.townstead.root.ability.AbilityLoadoutC2SPayload::read,
                TownsteadNetwork::handleAbilityLoadout);
        registerC2S(com.aetherianartificer.townstead.root.trigger.KeyPressC2SPayload.class,
                com.aetherianartificer.townstead.root.trigger.KeyPressC2SPayload::write,
                com.aetherianartificer.townstead.root.trigger.KeyPressC2SPayload::read,
                TownsteadNetwork::handleKeyPress);
        registerS2C(com.aetherianartificer.townstead.root.RootSyncS2CPayload.class,
                com.aetherianartificer.townstead.root.RootSyncS2CPayload::write,
                com.aetherianartificer.townstead.root.RootSyncS2CPayload::read,
                TownsteadNetwork::handleRootSync);
        registerS2C(com.aetherianartificer.townstead.inventory.VillagerCurioRenderS2CPayload.class,
                com.aetherianartificer.townstead.inventory.VillagerCurioRenderS2CPayload::write,
                com.aetherianartificer.townstead.inventory.VillagerCurioRenderS2CPayload::read,
                TownsteadNetwork::handleVillagerCurioRender);
        registerS2C(com.aetherianartificer.townstead.root.ExpressedGenesS2CPayload.class,
                com.aetherianartificer.townstead.root.ExpressedGenesS2CPayload::write,
                com.aetherianartificer.townstead.root.ExpressedGenesS2CPayload::read,
                TownsteadNetwork::handleExpressedGenesSync);
        registerS2C(com.aetherianartificer.townstead.root.ability.ResourceSyncS2CPayload.class,
                com.aetherianartificer.townstead.root.ability.ResourceSyncS2CPayload::write,
                com.aetherianartificer.townstead.root.ability.ResourceSyncS2CPayload::read,
                TownsteadNetwork::handleResourceSync);
        registerS2C(com.aetherianartificer.townstead.root.ability.AbilityTogglesS2CPayload.class,
                com.aetherianartificer.townstead.root.ability.AbilityTogglesS2CPayload::write,
                com.aetherianartificer.townstead.root.ability.AbilityTogglesS2CPayload::read,
                TownsteadNetwork::handleAbilityTogglesSync);
        registerS2C(com.aetherianartificer.townstead.pheno.cosmetic.CosmeticWearS2CPayload.class,
                com.aetherianartificer.townstead.pheno.cosmetic.CosmeticWearS2CPayload::write,
                com.aetherianartificer.townstead.pheno.cosmetic.CosmeticWearS2CPayload::read,
                com.aetherianartificer.townstead.pheno.cosmetic.CosmeticClientBridge::apply);
        registerS2C(com.aetherianartificer.townstead.root.fx.OverlayActiveS2CPayload.class,
                com.aetherianartificer.townstead.root.fx.OverlayActiveS2CPayload::write,
                com.aetherianartificer.townstead.root.fx.OverlayActiveS2CPayload::read,
                TownsteadNetwork::handleOverlayActiveSync);
        registerS2C(com.aetherianartificer.townstead.root.attachment.AttachmentManifestS2CPayload.class,
                com.aetherianartificer.townstead.root.attachment.AttachmentManifestS2CPayload::write,
                com.aetherianartificer.townstead.root.attachment.AttachmentManifestS2CPayload::read,
                TownsteadNetwork::handleAttachmentManifest);
        registerC2S(com.aetherianartificer.townstead.root.attachment.AttachmentRequestC2SPayload.class,
                com.aetherianartificer.townstead.root.attachment.AttachmentRequestC2SPayload::write,
                com.aetherianartificer.townstead.root.attachment.AttachmentRequestC2SPayload::read,
                TownsteadNetwork::handleAttachmentRequest);
        registerS2C(com.aetherianartificer.townstead.root.attachment.AttachmentChunkS2CPayload.class,
                com.aetherianartificer.townstead.root.attachment.AttachmentChunkS2CPayload::write,
                com.aetherianartificer.townstead.root.attachment.AttachmentChunkS2CPayload::read,
                TownsteadNetwork::handleAttachmentChunk);
        registerS2C(com.aetherianartificer.townstead.root.RootCatalogSyncPayload.class,
                com.aetherianartificer.townstead.root.RootCatalogSyncPayload::write,
                com.aetherianartificer.townstead.root.RootCatalogSyncPayload::read,
                TownsteadNetwork::handleRootCatalogSync);
        registerC2S(com.aetherianartificer.townstead.root.HeritageRequestC2SPayload.class,
                com.aetherianartificer.townstead.root.HeritageRequestC2SPayload::write,
                com.aetherianartificer.townstead.root.HeritageRequestC2SPayload::read,
                TownsteadNetwork::handleHeritageRequest);
        registerS2C(com.aetherianartificer.townstead.root.HeritageSyncPayload.class,
                com.aetherianartificer.townstead.root.HeritageSyncPayload::write,
                com.aetherianartificer.townstead.root.HeritageSyncPayload::read,
                TownsteadNetwork::handleHeritageSync);
        registerS2C(com.aetherianartificer.townstead.client.catalog.CatalogSyncS2CPayload.class,
                com.aetherianartificer.townstead.client.catalog.CatalogSyncS2CPayload::write,
                com.aetherianartificer.townstead.client.catalog.CatalogSyncS2CPayload::read,
                TownsteadNetwork::handleCatalogSync);
        registerC2S(com.aetherianartificer.townstead.building.pin.BuildingPinSetC2SPayload.class,
                com.aetherianartificer.townstead.building.pin.BuildingPinSetC2SPayload::write,
                com.aetherianartificer.townstead.building.pin.BuildingPinSetC2SPayload::read,
                TownsteadNetwork::handleBuildingPinSet);
        registerS2C(com.aetherianartificer.townstead.building.pin.BuildingPinProgressS2CPayload.class,
                com.aetherianartificer.townstead.building.pin.BuildingPinProgressS2CPayload::write,
                com.aetherianartificer.townstead.building.pin.BuildingPinProgressS2CPayload::read,
                TownsteadNetwork::handleBuildingPinProgress);
    }

    private static void handleHeritageRequest(
            com.aetherianartificer.townstead.root.HeritageRequestC2SPayload payload, ServerPlayer sp) {
        VillagerEntityMCA villager = findVillager(sp.getServer(), payload.villagerUuid());
        sendToPlayer(sp, com.aetherianartificer.townstead.root.HeritageView.forRequest(sp, villager, payload.villagerUuid()));
    }

    private static void handleHeritageSync(com.aetherianartificer.townstead.root.HeritageSyncPayload payload) {
        com.aetherianartificer.townstead.client.root.HeritageClientStore.setFrom(payload);
    }

    private static void handleVillagerCurioRender(
            com.aetherianartificer.townstead.inventory.VillagerCurioRenderS2CPayload payload) {
        com.aetherianartificer.townstead.client.gui.inventory.VillagerCurioRenderClient.apply(payload);
    }

    private static void handleSetGeneVariant(
            com.aetherianartificer.townstead.root.SetGeneVariantC2SPayload payload, ServerPlayer sp) {
        int target = com.aetherianartificer.townstead.root.RootServerLogic.setVariant(
                sp, payload.entityId(), payload.geneId(), payload.variantId());
        if (target == com.aetherianartificer.townstead.root.RootSetC2SPayload.NONE) return;
        Entity entity = sp.serverLevel().getEntity(target);
        if (entity instanceof net.minecraft.world.entity.LivingEntity living) {
            com.aetherianartificer.townstead.root.ExpressedGenesS2CPayload genes =
                    com.aetherianartificer.townstead.root.ExpressedGenesS2CPayload.forEntity(target, living);
            sendToPlayer(sp, genes);
            sendToTrackingEntity(entity, genes);
        }
    }

    private static void handleCommitRootGenes(
            com.aetherianartificer.townstead.root.CommitRootGenesC2SPayload payload, ServerPlayer sp) {
        com.aetherianartificer.townstead.root.RootServerLogic.commitGenes(
                sp, payload.entityId(), payload.genes(), payload.hairColor());
    }

    private static void handleSetPersonality(
            com.aetherianartificer.townstead.root.SetPersonalityC2SPayload payload, ServerPlayer sp) {
        int target = com.aetherianartificer.townstead.root.RootServerLogic.setPersonality(
                sp, payload.entityId(), payload.ref());
        if (target == com.aetherianartificer.townstead.root.RootSetC2SPayload.NONE) return;
        Entity entity = sp.serverLevel().getEntity(target);
        if (entity instanceof net.conczin.mca.entity.VillagerEntityMCA villager) {
            com.aetherianartificer.townstead.calendar.VillagerLifeSyncPayload lifeSync =
                    com.aetherianartificer.townstead.Townstead.townstead$lifeSync(villager, sp);
            if (lifeSync != null) {
                sendToPlayer(sp, lifeSync);
                sendToTrackingEntity(villager, lifeSync);
            }
        }
    }

    private static void handleRootSet(
            com.aetherianartificer.townstead.root.RootSetC2SPayload payload, ServerPlayer sp) {
        com.aetherianartificer.townstead.root.RootServerLogic.Result result =
                com.aetherianartificer.townstead.root.RootServerLogic.applyOrRequest(
                        sp, payload.entityId(), payload.rootId());
        if (result != null) syncRootResult(sp, result);
    }

    private static void handleRootFounding(
            com.aetherianartificer.townstead.root.RootFoundingC2SPayload payload, ServerPlayer sp) {
        com.aetherianartificer.townstead.root.RootFoundings.Answer answer =
                com.aetherianartificer.townstead.root.RootFoundings.handle(sp, payload);
        if (answer.result() != null) syncRootResult(sp, answer.result());
        sendToPlayer(sp, answer.reply());
    }

    // Tells the setter and everyone tracking the target about a root change, with its new genes and life.
    private static void syncRootResult(ServerPlayer sp, com.aetherianartificer.townstead.root.RootServerLogic.Result result) {
        com.aetherianartificer.townstead.root.RootSyncS2CPayload sync =
                new com.aetherianartificer.townstead.root.RootSyncS2CPayload(result.targetId(), result.rootId());
        sendToPlayer(sp, sync);
        if (result.targetId() != com.aetherianartificer.townstead.root.RootSetC2SPayload.SELF) {
            Entity tracked = sp.serverLevel().getEntity(result.targetId());
            if (tracked != null) {
                sendToTrackingEntity(tracked, sync);
                if (tracked instanceof net.minecraft.world.entity.LivingEntity living) {
                    com.aetherianartificer.townstead.root.ExpressedGenesS2CPayload genes =
                            com.aetherianartificer.townstead.root.ExpressedGenesS2CPayload.forEntity(tracked.getId(), living);
                    sendToPlayer(sp, genes);
                    sendToTrackingEntity(tracked, genes);
                }
                // The root change re-rolls the villager's personality; push a fresh life sync so the
                // inspector/editor reflect it immediately instead of waiting for the periodic broadcast.
                if (tracked instanceof net.conczin.mca.entity.VillagerEntityMCA villager) {
                    com.aetherianartificer.townstead.calendar.VillagerLifeSyncPayload lifeSync =
                            com.aetherianartificer.townstead.Townstead.townstead$lifeSync(villager, sp);
                    if (lifeSync != null) {
                        sendToPlayer(sp, lifeSync);
                        sendToTrackingEntity(villager, lifeSync);
                    }
                }
            }
        } else {
            // Self-origin change: also re-key by the player's network id so their own
            // model (sent to themselves) and bystanders' views (tracking sync) re-tint.
            com.aetherianartificer.townstead.root.RootSyncS2CPayload entitySync =
                    new com.aetherianartificer.townstead.root.RootSyncS2CPayload(sp.getId(), result.rootId());
            sendToPlayer(sp, entitySync);
            sendToTrackingEntity(sp, entitySync);
            com.aetherianartificer.townstead.root.ExpressedGenesS2CPayload selfGenes =
                    com.aetherianartificer.townstead.root.ExpressedGenesS2CPayload.forEntity(sp.getId(), sp);
            sendToPlayer(sp, selfGenes);
            sendToTrackingEntity(sp, selfGenes);
        }
    }

    private static void handleActivateAbility(
            com.aetherianartificer.townstead.root.ability.ActivateAbilityC2SPayload payload, ServerPlayer sp) {
        com.aetherianartificer.townstead.root.ability.ActiveAbilities.activate(sp, payload.slot());
    }

    private static void handleAbilityLoadoutSync(
            com.aetherianartificer.townstead.root.ability.AbilityLoadoutS2CPayload payload) {
        com.aetherianartificer.townstead.client.root.ClientAbilityLoadout.accept(payload);
    }

    private static void handleAbilityViewRequest(
            com.aetherianartificer.townstead.root.ability.AbilityViewRequestC2SPayload payload,
            ServerPlayer sp) {
        com.aetherianartificer.townstead.root.ability.ActiveAbilities.syncView(sp);
    }

    private static void handleAbilityLoadout(
            com.aetherianartificer.townstead.root.ability.AbilityLoadoutC2SPayload payload,
            ServerPlayer sp) {
        com.aetherianartificer.townstead.root.ability.ActiveAbilities.prepare(sp, payload.bySlot());
    }

    private static void handleKeyPress(
            com.aetherianartificer.townstead.root.trigger.KeyPressC2SPayload payload, ServerPlayer sp) {
        com.aetherianartificer.townstead.root.trigger.GeneTriggers.firePress(sp, payload.key());
    }

    private static void handleBenchLinkStatus(com.aetherianartificer.townstead.devlink.BenchLinkStatusS2CPayload payload) {
        com.aetherianartificer.townstead.client.devlink.BenchLinkClient.onStatus(payload);
    }

    private static void handleRootSync(com.aetherianartificer.townstead.root.RootSyncS2CPayload payload) {
        com.aetherianartificer.townstead.client.root.RootClientStore.set(payload.entityId(), payload.rootId());
    }

    private static void handleExpressedGenesSync(com.aetherianartificer.townstead.root.ExpressedGenesS2CPayload payload) {
        com.aetherianartificer.townstead.client.root.RootClientStore.setExpressed(
                payload.entityId(), payload.genes(), payload.hair(), payload.hairColorRanges(),
                payload.hairColors(), payload.hairGradients());
    }

    private static void handleResourceSync(com.aetherianartificer.townstead.root.ability.ResourceSyncS2CPayload payload) {
        com.aetherianartificer.townstead.client.root.ResourceClientStore.set(payload.bars());
    }

    private static void handleAbilityTogglesSync(com.aetherianartificer.townstead.root.ability.AbilityTogglesS2CPayload payload) {
        com.aetherianartificer.townstead.client.root.RootClientStore.setToggles(payload.entityId(), payload.geneIds());
    }

    private static void handleOverlayActiveSync(com.aetherianartificer.townstead.root.fx.OverlayActiveS2CPayload payload) {
        com.aetherianartificer.townstead.client.root.OverlayClientStore.set(payload.geneIds());
    }

    private static void handleAttachmentManifest(com.aetherianartificer.townstead.root.attachment.AttachmentManifestS2CPayload payload) {
        com.aetherianartificer.townstead.client.attachment.AttachmentClient.onManifest(payload.defs(), payload.slots(), payload.namedTextures(), payload.namedGeo(),
                payload.namedAnimations());
    }

    private static void handleAttachmentChunk(com.aetherianartificer.townstead.root.attachment.AttachmentChunkS2CPayload payload) {
        com.aetherianartificer.townstead.client.attachment.AttachmentClient.onChunk(
                payload.sha1(), payload.index(), payload.total(), payload.kind(), payload.data());
    }

    private static void handleAttachmentRequest(com.aetherianartificer.townstead.root.attachment.AttachmentRequestC2SPayload payload, ServerPlayer sp) {
        com.aetherianartificer.townstead.root.attachment.AttachmentSync.handleRequest(sp, payload.hashes());
    }

    private static void handleRootCatalogSync(com.aetherianartificer.townstead.root.RootCatalogSyncPayload payload) {
        com.aetherianartificer.townstead.client.root.RootCatalogClient.setFrom(payload);
    }

    private static void handleCatalogSync(com.aetherianartificer.townstead.client.catalog.CatalogSyncS2CPayload payload) {
        com.aetherianartificer.townstead.client.catalog.CatalogDataLoader.applySynced(payload);
    }

    private static void handleBuildingPinSet(
            com.aetherianartificer.townstead.building.pin.BuildingPinSetC2SPayload payload, ServerPlayer sp) {
        com.aetherianartificer.townstead.building.pin.BuildingPinService.set(sp, payload.buildingType());
    }

    private static void handleBuildingPinProgress(
            com.aetherianartificer.townstead.building.pin.BuildingPinProgressS2CPayload payload) {
        com.aetherianartificer.townstead.client.building.BuildingPinClientStore.setFrom(payload);
    }

    private static void handleCalendarSync(com.aetherianartificer.townstead.calendar.CalendarSyncPayload payload) {
        com.aetherianartificer.townstead.calendar.CalendarClientStore.setFrom(payload);
    }

    private static void handleVillagerLifeSync(com.aetherianartificer.townstead.calendar.VillagerLifeSyncPayload payload) {
        com.aetherianartificer.townstead.calendar.LifeClientStore.setFrom(payload);
    }

    private static void handleVillagerLifeRequest(
            com.aetherianartificer.townstead.calendar.VillagerLifeRequestC2SPayload payload, ServerPlayer sp) {
        VillagerEntityMCA villager = findPerson(sp.getServer(), payload.villagerUuid());
        if (villager == null) return;
            com.aetherianartificer.townstead.naming.NameSyncTarget.syncToPlayer(sp, villager);
        net.minecraft.server.MinecraftServer server = sp.getServer();
        if (server != null) {
            com.aetherianartificer.townstead.calendar.VillagerLifeStamper.ensureStamped(villager, server);
        }
        com.aetherianartificer.townstead.calendar.VillagerLifeSyncPayload sync =
                com.aetherianartificer.townstead.Townstead.townstead$lifeSync(villager, sp);
        // Re-key to the editor's preview entity so its client-side lookups match.
        if (sync != null) sendToPlayer(sp, sync.withEntityId(payload.previewEntityId()));
    }

    private static void handleTownsteadEditorCommit(
            com.aetherianartificer.townstead.villager.TownsteadEditorCommitPayload payload, ServerPlayer sp) {
        com.aetherianartificer.townstead.villager.TownsteadEditorCommitServer.Result result =
                com.aetherianartificer.townstead.villager.TownsteadEditorCommitServer.apply(sp, payload);
        if (result == null) return;
        if (result.hungerSync() != null) {
            sendToPlayer(sp, result.hungerSync());
            sendToTrackingEntity(result.villager(), result.hungerSync());
        }
        if (result.thirstSync() != null) {
            sendToPlayer(sp, result.thirstSync());
            sendToTrackingEntity(result.villager(), result.thirstSync());
        }
        if (result.fatigueSync() != null) {
            sendToPlayer(sp, result.fatigueSync());
            sendToTrackingEntity(result.villager(), result.fatigueSync());
        }
        if (result.lifeSync() != null) {
            sendToPlayer(sp, result.lifeSync());
            sendToTrackingEntity(result.villager(), result.lifeSync());
        }
    }

    private static void handleStampSync(com.aetherianartificer.townstead.calendar.CalendarStampSyncPayload payload) {
        com.aetherianartificer.townstead.calendar.CalendarStampClientStore.setFrom(payload);
    }

    private static void handleStampAction(
            com.aetherianartificer.townstead.calendar.CalendarStampActionC2SPayload payload, ServerPlayer sp) {
        if (com.aetherianartificer.townstead.calendar.CalendarStampServer.apply(sp, payload)) {
            broadcastStampSync(sp.getServer());
        }
    }

    public static void broadcastStampSync(net.minecraft.server.MinecraftServer server) {
        if (server == null) return;
        // Per-player: each gets their own private stamps plus all public ones.
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            sendToPlayer(sp, com.aetherianartificer.townstead.calendar.CalendarStampServer.snapshotFor(server, sp));
        }
    }

    private static void handleDialogueStateC2S(
            com.aetherianartificer.townstead.reaction.net.DialogueStateC2SPayload payload,
            ServerPlayer sp
    ) {
        Entity target = sp.serverLevel().getEntity(payload.villagerEntityId());
        if (!(target instanceof net.minecraft.world.entity.LivingEntity villager)) return;
        long gameTime = sp.serverLevel().getGameTime();
        if (payload.isOpen()) {
            com.aetherianartificer.townstead.reaction.trigger.event.DialogueStateTracker.onOpen(
                    villager, sp.getUUID(), gameTime);
        } else {
            com.aetherianartificer.townstead.reaction.trigger.event.DialogueStateTracker.onClose(
                    villager, gameTime);
        }
    }

    private static void handleGestureNotifyC2S(
            com.aetherianartificer.townstead.reaction.net.GestureNotifyC2SPayload payload,
            ServerPlayer sp
    ) {
        com.aetherianartificer.townstead.reaction.trigger.event.GestureBroadcaster.broadcast(
                sp.serverLevel(), sp, payload.emoteName());
    }

    private static void handleEmoteTriggerS2C(com.aetherianartificer.townstead.emote.EmoteTriggerS2CPayload payload) {
        com.aetherianartificer.townstead.client.animation.emote.EmoteClientHandler.handle(payload);
    }

    private static void handleNativePerformanceS2C(
            com.aetherianartificer.townstead.performance.NativePerformanceS2CPayload payload) {
        net.minecraft.client.Minecraft.getInstance().execute(() ->
                com.aetherianartificer.townstead.client.animation.nativeclip.NativePerformanceClientHandler.handle(payload));
    }

    private static void handleExpressionCueS2C(
            com.aetherianartificer.townstead.expression.ExpressionCueS2CPayload payload) {
        net.minecraft.client.Minecraft.getInstance().execute(() ->
                com.aetherianartificer.townstead.client.expression.ExpressionCueClientStore.accept(payload));
    }

    private static void handleEmoteTriggerC2S(
            com.aetherianartificer.townstead.emote.EmoteTriggerC2SPayload payload,
            ServerPlayer sp
    ) {
        Entity target = sp.serverLevel().getEntity(payload.targetEntityId());
        if (!(target instanceof VillagerEntityMCA) && !(target instanceof net.minecraft.world.entity.player.Player)) return;
        ResourceLocation id;
        try {
            id = new ResourceLocation(payload.emoteId());
        } catch (Exception e) {
            return;
        }
        com.aetherianartificer.townstead.emote.AiEmoteScheduler.playEmote(
                (net.minecraft.world.entity.LivingEntity) target,
                id,
                payload.loopOverride(),
                payload.speed());
        com.aetherianartificer.townstead.reaction.trigger.event.GestureBroadcaster.broadcast(
                sp.serverLevel(), target, id.getPath());
    }

    // ── Send helpers ──

    public static <T> void sendToPlayer(ServerPlayer player, T payload) {
        CHANNEL.sendTo(payload, player.connection.connection, NetworkDirection.PLAY_TO_CLIENT);
    }

    public static <T> void sendToTrackingEntity(Entity entity, T payload) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> entity), payload);
    }

    public static <T> void sendToServer(T payload) {
        CHANNEL.sendToServer(payload);
    }

    public static <T> void sendToAll(T payload) {
        CHANNEL.send(PacketDistributor.ALL.noArg(), payload);
    }

    // ── Registration helpers ──

    @SuppressWarnings("unchecked")
    private static <T> void registerS2C(Class<T> clazz,
                                        java.util.function.BiConsumer<T, FriendlyByteBuf> encoder,
                                        Function<FriendlyByteBuf, T> decoder,
                                        java.util.function.Consumer<T> handler) {
        CHANNEL.registerMessage(nextId++, clazz,
                encoder::accept,
                decoder::apply,
                (msg, ctx) -> {
                    ctx.get().enqueueWork(() -> handler.accept(msg));
                    ctx.get().setPacketHandled(true);
                },
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    @SuppressWarnings("unchecked")
    private static <T> void registerC2S(Class<T> clazz,
                                        java.util.function.BiConsumer<T, FriendlyByteBuf> encoder,
                                        Function<FriendlyByteBuf, T> decoder,
                                        java.util.function.BiConsumer<T, ServerPlayer> handler) {
        CHANNEL.registerMessage(nextId++, clazz,
                encoder::accept,
                decoder::apply,
                (msg, ctx) -> {
                    ctx.get().enqueueWork(() -> {
                        ServerPlayer sp = ctx.get().getSender();
                        if (sp != null) handler.accept(msg, sp);
                    });
                    ctx.get().setPacketHandled(true);
                },
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    // ── Client-side handlers (S2C) ──

    private static void handleHungerSync(HungerSyncPayload payload) {
        HungerClientStore.set(
                payload.entityId(), payload.hunger(),
                payload.farmerTier(), payload.farmerXp(), payload.farmerXpToNext(),
                payload.cookTier(), payload.cookXp(), payload.cookXpToNext(),
                payload.careerTier()
        );
    }

    private static void handleConsumableEffectsSync(
            com.aetherianartificer.townstead.needs.ConsumableEffectsSyncPayload payload) {
        com.aetherianartificer.townstead.needs.ConsumableEffectsClientStore.setFrom(payload);
    }

    private static void handleHazeKindsSync(com.aetherianartificer.townstead.block.haze.HazeKindsSyncPayload payload) {
        com.aetherianartificer.townstead.client.haze.HazeClient.apply(payload);
    }

    private static void handleThirstSync(ThirstSyncPayload payload) {
        if (!ThirstBridgeResolver.isActive()) return;
        ThirstClientStore.set(payload.entityId(), payload.thirst(), payload.quenched());
    }

    private static void handleFarmStatusSync(FarmStatusSyncPayload payload) {
        HungerClientStore.setFarmBlockedReason(payload.entityId(), payload.blockedReasonId());
    }

    private static void handleFishermanStatusSync(FishermanStatusSyncPayload payload) {
        HungerClientStore.setFishermanBlockedReason(payload.entityId(), payload.blockedReasonId());
    }

    private static void handleVillageSpiritSync(com.aetherianartificer.townstead.spirit.VillageSpiritSyncPayload payload) {
        com.aetherianartificer.townstead.spirit.ClientVillageSpiritStore.put(payload);
    }

    private static void handleVillageSpiritQuery(
            com.aetherianartificer.townstead.spirit.VillageSpiritQueryPayload payload,
            ServerPlayer sp) {
        Optional<Village> village = Village.findNearest(sp);
        if (village.isEmpty()) return;
        com.aetherianartificer.townstead.spirit.VillageSpiritQueryScheduler.enqueue(
                sp.serverLevel(), village.get(), sp);
    }

    private static void handleChronicleQuery(
            com.aetherianartificer.townstead.chronicle.net.ChronicleQueryC2SPayload payload,
            ServerPlayer sp) {
        com.aetherianartificer.townstead.chronicle.net.ChronicleQueryHandler.handleQuery(sp, payload);
    }

    private static void handleChronicleShareNews(
            com.aetherianartificer.townstead.chronicle.net.ChronicleShareNewsC2SPayload payload,
            ServerPlayer sp) {
        com.aetherianartificer.townstead.chronicle.net.ChronicleQueryHandler.handleShareNews(sp, payload);
    }

    private static void handleChroniclePage(
            com.aetherianartificer.townstead.chronicle.net.ChroniclePageS2CPayload payload) {
        com.aetherianartificer.townstead.client.chronicle.ChronicleClientStore.put(payload);
    }

    private static void handleOrdersSnapshot(
            com.aetherianartificer.townstead.work.order.net.OrdersSnapshotS2CPayload payload) {
        com.aetherianartificer.townstead.client.gui.orders.OrdersScreen.openOrUpdate(payload);
    }

    private static void handleRoomOwnershipSnapshot(
            com.aetherianartificer.townstead.storage.net.RoomOwnershipSnapshotS2CPayload payload) {
        com.aetherianartificer.townstead.client.gui.storage.RoomOwnershipScreenOpener.open(payload);
    }

    private static void handleRoomOwnershipSet(
            com.aetherianartificer.townstead.storage.net.RoomOwnershipSetC2SPayload payload,
            ServerPlayer player) {
        com.aetherianartificer.townstead.storage.RoomOwnershipService.apply(player, payload);
    }

    private static void handleOrderEdit(
            com.aetherianartificer.townstead.work.order.net.OrderEditC2SPayload payload,
            ServerPlayer sp) {
        com.aetherianartificer.townstead.work.order.OrdersOpener.edit(sp, payload);
    }

    private static void handleChronicleOpen(
            com.aetherianartificer.townstead.chronicle.net.ChronicleOpenS2CPayload payload) {
        com.aetherianartificer.townstead.client.gui.chronicle.ChronicleScreen.openArchive(payload.villageName());
    }

    private static void handleCareerTree(
            com.aetherianartificer.townstead.profession.career.CareerGraphS2CPayload payload) {
        com.aetherianartificer.townstead.client.gui.career.CareerScreen.openOrUpdate(payload);
    }

    private static void handleCareerChoose(
            com.aetherianartificer.townstead.profession.career.CareerChooseC2SPayload payload,
            ServerPlayer sp) {
        com.aetherianartificer.townstead.profession.career.CareerTreeOpener.handleChoose(
                sp, payload.skillId());
    }

    private static void handleCareerTreeRequest(
            com.aetherianartificer.townstead.profession.career.CareerTreeRequestC2SPayload payload,
            ServerPlayer sp) {
        com.aetherianartificer.townstead.profession.career.CareerTreeOpener.handleRequest(
                sp, payload.villagerId());
    }

    private static void handleCareerVocation(
            com.aetherianartificer.townstead.profession.career.CareerVocationC2SPayload payload,
            ServerPlayer sp) {
        com.aetherianartificer.townstead.profession.career.CareerTreeOpener.handleVocation(
                sp, payload.careerId());
    }

    private static void handleCareerStamp(
            com.aetherianartificer.townstead.profession.career.CareerStampC2SPayload payload,
            ServerPlayer sp) {
        com.aetherianartificer.townstead.profession.career.CareerTreeOpener.handleStamp(
                sp, payload.skillId(), payload.x(), payload.y(), payload.rotation(),
                payload.textureId(), payload.sourcePack(), payload.label());
    }

    private static void handleCareerFocus(
            com.aetherianartificer.townstead.profession.career.CareerFocusC2SPayload payload,
            ServerPlayer sp) {
        com.aetherianartificer.townstead.profession.career.CareerTreeOpener.handleFocus(
                sp, payload.careerId());
    }

    private static void handleFishermanHookLink(FishermanHookLinkPayload payload) {
        com.aetherianartificer.townstead.hunger.FishermanHookLinkStore.link(payload.hookEntityId(), payload.villagerEntityId(),
                payload.x(), payload.y(), payload.z());
    }

    // ── Server-side handlers (C2S) ──

    private static void handleHungerSet(HungerSetPayload payload, ServerPlayer sp) {
        Entity entity = sp.serverLevel().getEntity(payload.entityId());
        if (!(entity instanceof VillagerEntityMCA villager)) return;

        TownsteadVillager state = TownsteadVillagers.get(villager);
        int currentHunger = state.needs().hunger();

        if (payload.hunger() == -1) {
            sendToPlayer(sp, Townstead.townstead$hungerSync(villager, state.needs().hungerTag()));
            return;
        }

        int newHunger = payload.hunger();
        Townstead.LOGGER.debug("HungerSet packet: entityId={}, target={}", payload.entityId(), newHunger);
        state.needs().setHunger(newHunger);
        if (newHunger > currentHunger) {
            state.needs().setSaturation(Math.min(newHunger, HungerData.MAX_SATURATION));
        }
        state.needs().setHungerExhaustion(0f);
        HungerSyncPayload sync = Townstead.townstead$hungerSync(villager, state.needs().hungerTag());
        sendToPlayer(sp, sync);
        sendToTrackingEntity(villager, sync);
        Townstead.LOGGER.debug("Hunger set: {} -> {}", currentHunger, sync.hunger());
    }

    private static void handleThirstSet(ThirstSetPayload payload, ServerPlayer sp) {
        if (!ThirstBridgeResolver.isActive()) return;
        Entity entity = sp.serverLevel().getEntity(payload.entityId());
        if (!(entity instanceof VillagerEntityMCA villager)) return;

        TownsteadVillager state = TownsteadVillagers.get(villager);
        int currentThirst = state.needs().thirst();

        if (payload.thirst() == -1) {
            sendToPlayer(sp, Townstead.townstead$thirstSync(villager, state.needs().thirstTag()));
            return;
        }

        int newThirst = payload.thirst();
        Townstead.LOGGER.debug("ThirstSet packet: entityId={}, target={}", payload.entityId(), newThirst);
        state.needs().setThirst(newThirst);
        if (newThirst > currentThirst) {
            state.needs().setQuenched(Math.min(newThirst, ThirstData.MAX_QUENCHED));
        }
        state.needs().setThirstExhaustion(0f);
        ThirstSyncPayload sync = Townstead.townstead$thirstSync(villager, state.needs().thirstTag());
        sendToPlayer(sp, sync);
        sendToTrackingEntity(villager, sync);
    }

    private static void handleTemperatureSync(TemperatureSyncPayload payload) {
        TemperatureClientStore.set(payload.entityId(), payload.bodyTenths(), payload.ambientTenths(), payload.flags());
    }

    // Keeps the client-only class out of the common registration method's constant pool bootstrap.
    private static void handleThermometerReading(
            com.aetherianartificer.townstead.temperature.ThermometerReadingPayload payload) {
        com.aetherianartificer.townstead.temperature.ThermometerClient.show(payload);
    }
    private static void handlePlayerEnvironment(
            com.aetherianartificer.townstead.temperature.PlayerEnvironmentPayload payload) {
        com.aetherianartificer.townstead.temperature.PlayerEnvironmentClient.accept(payload);
    }

    // Keeps the Screen subclass from being resolved while a dedicated server registers packets.
    private static void handleThermostatSnapshot(
            com.aetherianartificer.townstead.temperature.ThermostatSnapshotPayload payload) {
        com.aetherianartificer.townstead.client.gui.temperature.ThermostatScreen.accept(payload);
    }

    private static void handleCharterSnapshot(
            com.aetherianartificer.townstead.politics.charter.CharterSnapshotS2CPayload payload) {
        com.aetherianartificer.townstead.client.gui.charter.CharterScreen.accept(payload);
    }

    private static void handleCharterCeremony(
            com.aetherianartificer.townstead.politics.charter.CharterCeremonyS2CPayload payload) {
        com.aetherianartificer.townstead.client.gui.charter.CharterCeremonyClient.play(payload);
    }

    private static void handleTemperatureSet(TemperatureSetPayload payload, ServerPlayer sp) {
        Entity entity = sp.serverLevel().getEntity(payload.entityId());
        if (!(entity instanceof VillagerEntityMCA villager)) return;
        TownsteadVillager state = TownsteadVillagers.get(villager);
        if (payload.bodyTenths() == -1) {
            sendToPlayer(sp, Townstead.townstead$temperatureSync(villager, state.needs().temperatureTag()));
            return;
        }
        state.needs().setBodyTempTenths(payload.bodyTenths());
        TownsteadVillagers.flush(villager);
        TemperatureSyncPayload sync = Townstead.townstead$temperatureSync(villager, state.needs().temperatureTag());
        sendToPlayer(sp, sync);
        sendToTrackingEntity(villager, sync);
    }

    private static void handleFatigueSync(FatigueSyncPayload payload) {
        FatigueClientStore.set(payload.entityId(), payload.fatigue(), payload.collapsed());
    }

    private static void handleFatigueSet(FatigueSetPayload payload, ServerPlayer sp) {
        Entity entity = sp.serverLevel().getEntity(payload.entityId());
        if (!(entity instanceof VillagerEntityMCA villager)) return;

        TownsteadVillager state = TownsteadVillagers.get(villager);
        int currentFatigue = state.needs().fatigue();

        if (payload.fatigue() == -1) {
            sendToPlayer(sp, Townstead.townstead$fatigueSync(villager, state.needs().fatigueTag()));
            return;
        }

        int newFatigue = payload.fatigue();
        Townstead.LOGGER.debug("FatigueSet packet: entityId={}, target={}", payload.entityId(), newFatigue);
        state.needs().setFatigue(newFatigue);
        if (newFatigue < FatigueData.COLLAPSE_THRESHOLD) {
            state.needs().setCollapsed(false);
        }
        if (newFatigue < FatigueData.RECOVERY_GATE) {
            state.needs().setGated(false);
        }
        TownsteadVillagers.flush(villager);
        FatigueSyncPayload sync = Townstead.townstead$fatigueSync(villager, state.needs().fatigueTag());
        sendToPlayer(sp, sync);
        sendToTrackingEntity(villager, sync);
    }

    private static void handleShiftSync(ShiftSyncPayload payload) {
        ShiftClientStore.set(payload.villagerUuid(), payload.shifts());
        VillageResidentClientStore.updateShifts(payload.villagerUuid(), payload.shifts());
    }

    private static void handleShiftSet(ShiftSetPayload payload, ServerPlayer sp) {

        VillagerEntityMCA villager = null;
        for (net.minecraft.server.level.ServerLevel level : sp.getServer().getAllLevels()) {
            Entity entity = level.getEntity(payload.villagerUuid());
            if (entity instanceof VillagerEntityMCA v) { villager = v; break; }
        }
        if (villager == null) return;

        // Query mode: reply with the daily array and the weekly state together.
        if (payload.shifts().length == 0) {
            TownsteadVillager state = TownsteadVillagers.get(villager);
            CompoundTag shiftTag = state.schedule().toTag();
            sendToPlayer(sp, new ShiftSyncPayload(payload.villagerUuid(), ShiftData.getShifts(shiftTag)));
            sendToPlayer(sp, new ShiftWeekSyncPayload(payload.villagerUuid(),
                    ShiftData.getMode(shiftTag), ShiftData.getWeekDayTemplates(shiftTag)));
            return;
        }

        if (payload.shifts().length != ShiftData.HOURS_PER_DAY) return;

        writeVillagerShifts(villager, payload.shifts(), sp);
    }

    private static void writeVillagerShifts(VillagerEntityMCA villager, int[] shifts, ServerPlayer originator) {
        writeVillagerShifts(villager, shifts, originator, "");
    }

    private static void writeVillagerShifts(VillagerEntityMCA villager, int[] shifts, ServerPlayer originator,
                                            String templateId) {
        TownsteadVillager state = TownsteadVillagers.get(villager);
        state.schedule().setShifts(shifts);
        state.schedule().setTemplateId(templateId);

        ShiftScheduleApplier.apply(villager);
        // Flush now: schedule edits otherwise sit dirty in memory and never reach
        // the entity's persistent data before world save, so reloads lose them.
        TownsteadVillagers.flush(villager);

        ShiftSyncPayload sync = new ShiftSyncPayload(villager.getUUID(), shifts);
        if (originator != null) sendToPlayer(originator, sync);
        sendToTrackingEntity(villager, sync);

        if (originator != null) {
            sendToPlayer(originator,
                    new VillageResidentsSyncPayload(VillageResidentRoster.snapshot(originator)));
        }
    }

    private static void handleShiftTemplateSync(ShiftTemplateSyncPayload payload) {
        ShiftTemplateClientStore.set(payload.templates());
    }

    private static void handleShiftTemplateSave(ShiftTemplateSavePayload payload, ServerPlayer sp) {
        net.minecraft.server.MinecraftServer server = sp.getServer();
        if (server == null) return;
        if (payload.shifts() == null || payload.shifts().length != ShiftData.HOURS_PER_DAY) return;
        for (int s : payload.shifts()) {
            if (s < 0 || s >= ShiftData.ORDINAL_TO_ACTIVITY.length) return;
        }
        String name = payload.name() != null && !payload.name().isBlank() ? payload.name().trim() : "Untitled";
        if (name.length() > 64) name = name.substring(0, 64);
        ResourceLocation id;
        String idStr = payload.id();
        if (idStr == null || idStr.isBlank() || !idStr.startsWith(ShiftTemplate.USER_NAMESPACE + ":")) {
            String slug = "u_" + java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 12);
            id = new ResourceLocation(ShiftTemplate.USER_NAMESPACE, slug);
        } else {
            try {
                id = new ResourceLocation(idStr);
            } catch (Exception ex) { return; }
            if (!ShiftTemplate.USER_NAMESPACE.equals(id.getNamespace())) return;
        }
        java.util.Optional<String> chrono = payload.chronotypeName();
        ShiftTemplate template;
        try {
            template = new ShiftTemplate(id, name, payload.shifts(), chrono, false);
        } catch (IllegalArgumentException ex) { return; }
        ShiftTemplateSavedData.get(server).put(template);
        broadcastShiftTemplateSync(server);
    }

    private static void handleShiftTemplateDelete(ShiftTemplateDeletePayload payload, ServerPlayer sp) {
        net.minecraft.server.MinecraftServer server = sp.getServer();
        if (server == null) return;
        if (!ShiftTemplate.USER_NAMESPACE.equals(payload.id().getNamespace())) return;
        if (ShiftTemplateSavedData.get(server).remove(payload.id())) {
            broadcastShiftTemplateSync(server);
        }
    }

    private static void handleShiftTemplateApply(ShiftTemplateApplyPayload payload, ServerPlayer sp) {
        net.minecraft.server.MinecraftServer server = sp.getServer();
        if (server == null) return;
        ShiftTemplate template = ShiftTemplateRegistry.resolve(server, payload.templateId()).orElse(null);
        if (template == null) {
            Townstead.LOGGER.warn("Apply requested for unknown shift template {}", payload.templateId());
            return;
        }
        int[] shifts = template.copyShifts();
        String templateIdStr = template.id().toString();
        for (java.util.UUID uuid : payload.villagerUuids()) {
            VillagerEntityMCA villager = null;
            for (net.minecraft.server.level.ServerLevel level : server.getAllLevels()) {
                Entity entity = level.getEntity(uuid);
                if (entity instanceof VillagerEntityMCA v) { villager = v; break; }
            }
            if (villager == null) continue;
            writeVillagerShifts(villager, shifts, sp, templateIdStr);
        }
    }

    public static void sendShiftTemplateSync(ServerPlayer sp) {
        net.minecraft.server.MinecraftServer server = sp.getServer();
        if (server == null) return;
        java.util.List<ShiftTemplate> all = ShiftTemplateRegistry.combinedFor(server);
        sendToPlayer(sp, new ShiftTemplateSyncPayload(all));
    }

    public static void broadcastShiftTemplateSync(net.minecraft.server.MinecraftServer server) {
        if (server == null) return;
        java.util.List<ShiftTemplate> all = ShiftTemplateRegistry.combinedFor(server);
        ShiftTemplateSyncPayload payload = new ShiftTemplateSyncPayload(all);
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            sendToPlayer(sp, payload);
        }
    }

    // ── Weekly schedule + week plan handlers ──

    private static void handleShiftWeekSync(ShiftWeekSyncPayload payload) {
        ShiftClientStore.setWeek(payload.villagerUuid(), payload.mode(), payload.weekDays());
    }

    private static void handleShiftWeekSet(ShiftWeekSetPayload payload, ServerPlayer sp) {
        VillagerEntityMCA villager = findVillager(sp.getServer(), payload.villagerUuid());
        if (villager == null) return;
        writeVillagerWeek(villager, payload.mode(), payload.weekDays(), sp);
    }

    private static void handleWeekPlanSync(WeekPlanSyncPayload payload) {
        WeekPlanClientStore.set(payload.plans());
    }

    private static void handleWardrobeSync(com.aetherianartificer.townstead.clothing.wardrobe.WardrobeSyncPayload payload) {
        com.aetherianartificer.townstead.clothing.wardrobe.WardrobeClientStore.set(payload);
    }

    private static void handleWardrobeAssign(com.aetherianartificer.townstead.clothing.wardrobe.WardrobeAssignPayload payload,
                                             ServerPlayer sp) {
        if (sp.getServer() == null) return;
        sendToPlayer(sp, com.aetherianartificer.townstead.clothing.wardrobe.WardrobeServer.handle(sp, payload));
    }

    private static void handleWeekPlanSave(WeekPlanSavePayload payload, ServerPlayer sp) {
        net.minecraft.server.MinecraftServer server = sp.getServer();
        if (server == null) return;
        String name = payload.name() != null && !payload.name().isBlank() ? payload.name().trim() : "Untitled";
        if (name.length() > 64) name = name.substring(0, 64);
        ResourceLocation id;
        String idStr = payload.id();
        if (idStr == null || idStr.isBlank() || !idStr.startsWith(WeekPlan.USER_NAMESPACE + ":")) {
            String slug = "u_" + java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 12);
            id = new ResourceLocation(WeekPlan.USER_NAMESPACE, slug);
        } else {
            try {
                id = new ResourceLocation(idStr);
            } catch (Exception ex) { return; }
            if (!WeekPlan.USER_NAMESPACE.equals(id.getNamespace())) return;
        }
        WeekPlan plan;
        try {
            plan = new WeekPlan(id, name, payload.days() == null ? java.util.List.of() : payload.days(), false);
        } catch (IllegalArgumentException ex) { return; }
        WeekPlanSavedData.get(server).put(plan);
        broadcastWeekPlanSync(server);
    }

    private static void handleWeekPlanDelete(WeekPlanDeletePayload payload, ServerPlayer sp) {
        net.minecraft.server.MinecraftServer server = sp.getServer();
        if (server == null) return;
        if (!WeekPlan.USER_NAMESPACE.equals(payload.id().getNamespace())) return;
        if (WeekPlanSavedData.get(server).remove(payload.id())) broadcastWeekPlanSync(server);
    }

    private static void handleWeekPlanApply(WeekPlanApplyPayload payload, ServerPlayer sp) {
        net.minecraft.server.MinecraftServer server = sp.getServer();
        if (server == null) return;
        WeekPlan plan = WeekPlanRegistry.resolve(server, payload.planId()).orElse(null);
        if (plan == null) {
            Townstead.LOGGER.warn("Apply requested for unknown week plan {}", payload.planId());
            return;
        }
        java.util.List<String> days = plan.copyDays();
        for (java.util.UUID uuid : payload.villagerUuids()) {
            VillagerEntityMCA villager = findVillager(server, uuid);
            if (villager == null) continue;
            writeVillagerWeek(villager, ShiftData.MODE_WEEKLY, days, sp);
        }
    }

    // As findVillager, and for a zombie villager the person they still are.
    private static VillagerEntityMCA findPerson(net.minecraft.server.MinecraftServer server, java.util.UUID uuid) {
        if (server == null) return null;
        for (net.minecraft.server.level.ServerLevel level : server.getAllLevels()) {
            Entity entity = level.getEntity(uuid);
            if (entity instanceof VillagerEntityMCA v) return v;
            if (entity instanceof net.minecraft.world.entity.Mob mob) {
                VillagerEntityMCA person = com.aetherianartificer.townstead.villager.ZombifiedVillagers.person(mob);
                if (person != null) return person;
            }
        }
        return null;
    }

    private static VillagerEntityMCA findVillager(net.minecraft.server.MinecraftServer server, java.util.UUID uuid) {
        if (server == null) return null;
        for (net.minecraft.server.level.ServerLevel level : server.getAllLevels()) {
            Entity entity = level.getEntity(uuid);
            if (entity instanceof VillagerEntityMCA v) return v;
        }
        return null;
    }

    private static void writeVillagerWeek(VillagerEntityMCA villager, String mode,
                                          java.util.List<String> weekDays, ServerPlayer originator) {
        TownsteadVillager state = TownsteadVillagers.get(villager);
        state.schedule().setMode(mode);
        state.schedule().setWeekDayTemplates(weekDays);
        CompoundTag shiftTag = state.schedule().toTag();

        ShiftScheduleApplier.apply(villager);
        // Flush now: see writeVillagerShifts — dirty state would otherwise be
        // dropped on world reload.
        TownsteadVillagers.flush(villager);

        ShiftWeekSyncPayload sync = new ShiftWeekSyncPayload(
                villager.getUUID(), ShiftData.getMode(shiftTag), ShiftData.getWeekDayTemplates(shiftTag));
        if (originator != null) sendToPlayer(originator, sync);
        sendToTrackingEntity(villager, sync);
    }

    public static void sendWeekPlanSync(ServerPlayer sp) {
        net.minecraft.server.MinecraftServer server = sp.getServer();
        if (server == null) return;
        sendToPlayer(sp, new WeekPlanSyncPayload(WeekPlanRegistry.combinedFor(server)));
    }

    public static void broadcastWeekPlanSync(net.minecraft.server.MinecraftServer server) {
        if (server == null) return;
        WeekPlanSyncPayload payload = new WeekPlanSyncPayload(WeekPlanRegistry.combinedFor(server));
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            sendToPlayer(sp, payload);
        }
    }

    private static void handleProfessionQuery(ProfessionQueryPayload payload, ServerPlayer sp) {
        ProfessionScanner.ScanResult scan = ProfessionScanner.scanAvailableProfessions(sp);
        sendToPlayer(sp, ProfessionSyncPayload.of(scan));
        sendToPlayer(sp, new VillageResidentsSyncPayload(VillageResidentRoster.snapshot(sp)));
    }

    private static void handleProfessionSync(ProfessionSyncPayload payload) {
        ProfessionClientStore.set(payload.professionIds(), payload.usedSlots(), payload.maxSlots(), payload.roomSources());
    }

    private static void handleVillageResidentsSync(VillageResidentsSyncPayload payload) {
        VillageResidentClientStore.set(payload.residents());
        for (VillageResidentClientStore.Resident resident : payload.residents()) {
            ShiftClientStore.set(resident.villagerUuid(), resident.shifts());
        }
    }

    private static void handleProfessionSet(ProfessionSetPayload payload, ServerPlayer sp) {

        VillagerEntityMCA villager = null;
        for (net.minecraft.server.level.ServerLevel level : sp.getServer().getAllLevels()) {
            Entity entity = level.getEntity(payload.villagerUuid());
            if (entity instanceof VillagerEntityMCA v) { villager = v; break; }
        }
        if (villager == null) return;

        net.minecraft.resources.ResourceLocation profId = new net.minecraft.resources.ResourceLocation(payload.professionId());
        net.minecraft.world.entity.npc.VillagerProfession newProf =
                net.minecraft.core.registries.BuiltInRegistries.VILLAGER_PROFESSION.get(profId);
        if (newProf == null) return;

        // A full career is refused here, as on 1.21.1. A seated career's extra worker would get no
        // seat and be released a few minutes later, then drift into whatever job block was free.
        if (newProf != villager.getVillagerData().getProfession()) {
            ProfessionScanner.ScanResult preScan = ProfessionScanner.scanAvailableProfessions(sp);
            int targetIndex = preScan.professionIds().indexOf(payload.professionId());
            if (targetIndex >= 0) {
                int maxSlots = preScan.maxSlots().get(targetIndex);
                if (maxSlots >= 0 && preScan.usedSlots().get(targetIndex) >= maxSlots) {
                    Townstead.townstead$tellNoJobSite(sp, newProf);
                    sendToPlayer(sp, ProfessionSyncPayload.of(preScan));
                    sendToPlayer(sp, new VillageResidentsSyncPayload(VillageResidentRoster.snapshot(sp)));
                    return;
                }
            }
        }

        townstead$assignProfession(sp, villager, newProf);
        ProfessionScanner.ScanResult scan = ProfessionScanner.scanAvailableProfessions(sp);
        sendToPlayer(sp, ProfessionSyncPayload.of(scan));
        sendToPlayer(sp, new VillageResidentsSyncPayload(VillageResidentRoster.snapshot(sp)));
    }

    private static void townstead$assignProfession(ServerPlayer sp, VillagerEntityMCA villager, VillagerProfession newProf) {
        if (!(villager.level() instanceof net.minecraft.server.level.ServerLevel level)) return;
        if (com.aetherianartificer.townstead.persona.PersonaService.pinnedProfession(villager) != null) {
            sp.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.townstead.persona.fixed_job", villager.getName()), true);
            return;
        }

        VillagerProfession oldProf = villager.getVillagerData().getProfession();
        if (oldProf == newProf) {
            ProfessionTradeLedger.ensureCurrent(villager);
            return;
        }
        // The new job site is claimed before the current job is touched: with none free, the
        // villager keeps the job it has instead of losing its block and drifting to another.
        BlockPos claimedJobSite = null;
        if (townstead$requiresJobSite(newProf)) {
            claimedJobSite = townstead$claimJobSite(sp, villager, newProf);
            if (claimedJobSite == null) {
                Townstead.LOGGER.debug(
                        "Manual profession assignment skipped: villager={} uuid={} target={} has no claimable job site",
                        villager.getName().getString(),
                        villager.getUUID(),
                        newProf
                );
                Townstead.townstead$tellNoJobSite(sp, newProf);
                return;
            }
        }
        ProfessionTradeLedger.rememberCurrent(villager, oldProf);
        townstead$clearProfessionState(villager);

        ProfessionTradeLedger.activate(villager, newProf);
        // A manual pick is a new hire: it leaves its old seat and starts junior in the new career,
        // so it never outranks the worker already seated there.
        com.aetherianartificer.townstead.profession.ProfessionSites.seatChanged(villager, false);
        if (newProf != VillagerProfession.NONE) {
            com.aetherianartificer.townstead.profession.ProfessionSites.seatChanged(villager, true);
        }

        if (claimedJobSite != null) {
            villager.getBrain().setMemory(MemoryModuleType.JOB_SITE, GlobalPos.of(level.dimension(), claimedJobSite));
        }

        villager.refreshBrain(level);
        Townstead.LOGGER.debug(
                "Manual profession assignment: villager={} uuid={} {} -> {} jobSite={}",
                villager.getName().getString(),
                villager.getUUID(),
                oldProf,
                newProf,
                claimedJobSite
        );

        // A villager promoted at runtime keeps idling until a world reload rebuilds its brain:
        // MCA derives the brain's schedule during refreshBrain, but at this synchronous moment the
        // freshly-claimed job site / residency state hasn't settled, so it lands on a schedule with
        // no WORK window. Nothing recomputes the schedule afterward, so the work AI never starts
        // (HarvestWorkTask gates on getSchedule().getActivityAt() == WORK). Rebuild the brain again a
        // few ticks later, once that state has caught up, so the schedule comes back correct without
        // requiring the player to reload the world.
        if (townstead$requiresJobSite(newProf) && !villager.isBaby()) {
            level.getServer().tell(new net.minecraft.server.TickTask(
                    level.getServer().getTickCount() + 3,
                    () -> {
                        if (villager.isAlive()
                                && villager.level() instanceof net.minecraft.server.level.ServerLevel settledLevel
                                && villager.getVillagerData().getProfession() == newProf) {
                            villager.refreshBrain(settledLevel);
                        }
                    }));
        }
    }

    private static void townstead$clearProfessionState(VillagerEntityMCA villager) {
        villager.releasePoi(MemoryModuleType.JOB_SITE);
        villager.releasePoi(MemoryModuleType.POTENTIAL_JOB_SITE);
        villager.getBrain().eraseMemory(MemoryModuleType.JOB_SITE);
        villager.getBrain().eraseMemory(MemoryModuleType.POTENTIAL_JOB_SITE);
    }

    private static boolean townstead$requiresJobSite(VillagerProfession profession) {
        return ProfessionSlotRules.requiresJobSite(profession);
    }

    private static BlockPos townstead$claimJobSite(ServerPlayer sp, VillagerEntityMCA villager, VillagerProfession profession) {
        if (!(villager.level() instanceof net.minecraft.server.level.ServerLevel level)) return null;
        if (!townstead$requiresJobSite(profession)) return null;

        Optional<Village> villageOpt = Village.findNearest(sp);
        if (villageOpt.isEmpty() || !villageOpt.get().isWithinBorder(villager)) return null;
        Village village = villageOpt.get();

        PoiManager poiManager = level.getPoiManager();
        BlockPos center = new BlockPos(village.getCenter());
        BlockPos closest = poiManager.findClosest(
                profession.heldJobSite(),
                pos -> village.isWithinBorder(pos, Village.BORDER_MARGIN),
                center,
                128,
                PoiManager.Occupancy.HAS_SPACE
        ).orElse(null);
        if (closest == null) {
            townstead$releaseStaleJobSites(level, village, profession);
            closest = poiManager.findClosest(
                    profession.heldJobSite(),
                    pos -> village.isWithinBorder(pos, Village.BORDER_MARGIN),
                    center,
                    128,
                    PoiManager.Occupancy.HAS_SPACE
            ).orElse(null);
        }
        if (closest == null) return null;
        BlockPos targetJobSite = closest;

        return poiManager.take(
                profession.heldJobSite(),
                (holder, pos) -> pos.equals(targetJobSite),
                targetJobSite,
                1
        ).orElse(null);
    }

    private static void townstead$releaseStaleJobSites(net.minecraft.server.level.ServerLevel level, Village village, VillagerProfession profession) {
        // An unloaded resident may hold one of these tickets, and their claim cannot be read.
        if (village.getResidentsUUIDs().anyMatch(id -> level.getEntity(id) == null)) return;
        PoiManager poiManager = level.getPoiManager();
        Set<BlockPos> liveClaims = new HashSet<>();
        for (VillagerEntityMCA resident : village.getResidents(level)) {
            if (!resident.isAlive()) continue;
            if (!townstead$professionOwnsJobSite(resident.getVillagerData().getProfession(), profession)) {
                continue;
            }
            resident.getBrain().getMemory(MemoryModuleType.JOB_SITE)
                    .filter(globalPos -> globalPos.dimension().equals(level.dimension()))
                    .map(GlobalPos::pos)
                    .ifPresent(liveClaims::add);
        }

        poiManager.findAll(
                profession.heldJobSite(),
                pos -> village.isWithinBorder(pos, Village.BORDER_MARGIN),
                new BlockPos(village.getCenter()),
                128,
                PoiManager.Occupancy.ANY
        ).forEach(pos -> {
            if (liveClaims.contains(pos)) return;
            if (poiManager.getFreeTickets(pos) > 0) return;
            if (poiManager.release(pos)) {
                Townstead.LOGGER.debug("Released stale job-site ticket for {} at {}", profession, pos);
            }
        });
    }

    // ── Field Post handlers ──

    private static void handleFieldPostConfigSet(FieldPostConfigSetPayload payload, ServerPlayer sp) {
        net.minecraft.world.level.block.entity.BlockEntity be =
                sp.serverLevel().getBlockEntity(payload.pos());
        if (!(be instanceof com.aetherianartificer.townstead.block.FieldPostBlockEntity fieldPost)) return;
        if (sp.distanceToSqr(payload.pos().getX() + 0.5, payload.pos().getY() + 0.5, payload.pos().getZ() + 0.5) > 64.0) return;

        com.aetherianartificer.townstead.farming.cellplan.CellPlan resolvedPlan =
                com.aetherianartificer.townstead.farming.cellplan.ClaimResolver.resolveAll(
                        sp.serverLevel(), payload.pos(), payload.config().cellPlan());
        com.aetherianartificer.townstead.farming.cellplan.FieldPostConfig resolvedConfig =
                payload.config().withCellPlan(resolvedPlan);
        fieldPost.applyConfig(resolvedConfig);
        Townstead.LOGGER.debug("Field Post config set at {} by {}", payload.pos(), sp.getName().getString());

        sendToPlayer(sp, new FieldPostConfigSyncPayload(
                payload.pos(), fieldPost.toConfig(),
                fieldPost.getEffectivePatternId(), 0, 0, 0, 0
        ));
    }

    private static void handleFieldPostConfigSync(FieldPostConfigSyncPayload payload) {
        // Client-side: no-op, screen reads from block entity directly.
    }

    private static void handleFieldPostGridSync(FieldPostGridSyncPayload payload) {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.screen instanceof com.aetherianartificer.townstead.client.gui.fieldpost.FieldPostScreen screen
                && screen.getPostPos().equals(payload.pos())) {
            screen.applyServerSnapshot(payload.snapshot(), payload.cropPalette(), payload.villageSeedCounts(),
                    payload.seedSoilCompat(),
                    payload.farmerCount(), payload.totalPlots(), payload.tilledPlots(), payload.hydrationPercent());
        }
    }

    private static void handleClientCaps(ClientCapsPayload payload, ServerPlayer sp) {
        ClientCapsStore.setTravelersTitles(sp.getUUID(), payload.hasTravelersTitles());
    }

    private static void handleVillageEnterTitle(VillageEnterTitlePayload payload) {
        TravelersTitlesBridge.displayVillageTitle(payload.title(), payload.population(), payload.subtitleKey());
    }

    private static boolean townstead$professionOwnsJobSite(VillagerProfession holderProfession, VillagerProfession targetProfession) {
        if (holderProfession == null || targetProfession == null) return false;
        if (holderProfession == targetProfession) return true;
        return holderProfession.heldJobSite().equals(targetProfession.heldJobSite());
    }

    private static String townstead$professionKey(VillagerProfession profession) {
        ResourceLocation key = BuiltInRegistries.VILLAGER_PROFESSION.getKey(profession);
        return key != null ? key.toString() : "minecraft:none";
    }
}
*///?}

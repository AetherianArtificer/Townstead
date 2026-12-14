package com.aetherianartificer.townstead;

import com.aetherianartificer.townstead.switchboard.Switchboard;

import com.aetherianartificer.townstead.block.FieldPostBlock;
import com.aetherianartificer.townstead.block.FieldPostBlockEntity;
import com.aetherianartificer.townstead.block.FieldPostMenu;
import com.aetherianartificer.townstead.compat.ConditionalCompatPack;
import com.aetherianartificer.townstead.compat.DynamicFlowerPotTagPack;
import com.aetherianartificer.townstead.compat.ModCompat;
import com.aetherianartificer.townstead.compat.travelerstitles.ClientCapsPayload;
import com.aetherianartificer.townstead.compat.travelerstitles.ClientCapsStore;
import com.aetherianartificer.townstead.compat.travelerstitles.VillageEnterTitlePayload;
import com.aetherianartificer.townstead.fatigue.FatigueClientStore;
import com.aetherianartificer.townstead.fatigue.FatigueData;
import com.aetherianartificer.townstead.fatigue.FatigueSetPayload;
import com.aetherianartificer.townstead.fatigue.FatigueSyncPayload;
import com.aetherianartificer.townstead.farming.FieldPostConfigSetPayload;
import com.aetherianartificer.townstead.farming.FieldPostConfigSyncPayload;
import com.aetherianartificer.townstead.farming.FieldPostGridSyncPayload;
import com.aetherianartificer.townstead.farming.GridScanner;
import com.aetherianartificer.townstead.farming.CropProductResolver;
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
import com.aetherianartificer.townstead.shift.weekplan.WeekPlanJsonLoader;
import com.aetherianartificer.townstead.shift.weekplan.WeekPlanRegistry;
import com.aetherianartificer.townstead.shift.weekplan.WeekPlanSavePayload;
import com.aetherianartificer.townstead.shift.weekplan.WeekPlanSavedData;
import com.aetherianartificer.townstead.shift.weekplan.WeekPlanSyncPayload;
import com.aetherianartificer.townstead.shift.template.ShiftTemplate;
import com.aetherianartificer.townstead.shift.template.ShiftTemplateApplyPayload;
import com.aetherianartificer.townstead.shift.template.ShiftTemplateClientStore;
import com.aetherianartificer.townstead.shift.template.ShiftTemplateDeletePayload;
import com.aetherianartificer.townstead.shift.template.ShiftTemplateJsonLoader;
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
import com.aetherianartificer.townstead.client.catalog.CatalogDataLoader;
import com.aetherianartificer.townstead.hunger.HungerClientStore;
import com.aetherianartificer.townstead.hunger.HungerData;
import com.aetherianartificer.townstead.villager.ProfessionProgress;
import com.aetherianartificer.townstead.hunger.FarmStatusSyncPayload;
import com.aetherianartificer.townstead.hunger.FishermanHookLinkPayload;
import com.aetherianartificer.townstead.hunger.FishermanHookLinkStore;
import com.aetherianartificer.townstead.hunger.FishermanStatusSyncPayload;
import com.aetherianartificer.townstead.hunger.HungerSetPayload;
import com.aetherianartificer.townstead.hunger.HungerSyncPayload;
import com.aetherianartificer.townstead.compat.thirst.PurificationCampfireRecipe;
import com.aetherianartificer.townstead.compat.thirst.ThirstBridgeResolver;
import com.aetherianartificer.townstead.thirst.ThirstClientStore;
import com.aetherianartificer.townstead.thirst.ThirstData;
import com.aetherianartificer.townstead.thirst.ThirstSetPayload;
import com.aetherianartificer.townstead.thirst.ThirstSyncPayload;
import com.aetherianartificer.townstead.temperature.TemperatureClientStore;
import com.aetherianartificer.townstead.temperature.TemperatureData;
import com.aetherianartificer.townstead.temperature.TemperatureSetPayload;
import com.aetherianartificer.townstead.temperature.TemperatureSyncPayload;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.conczin.mca.entity.interaction.gifts.GiftPredicate;
//? if neoforge {
import net.conczin.mca.registry.ProfessionsMCA;
//?} else {
/*import net.conczin.mca.ProfessionsMCA;
*///?}
import net.conczin.mca.server.world.data.Village;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.npc.VillagerProfession;
import java.util.HashSet;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import net.minecraft.server.packs.repository.Pack;
//? if neoforge {
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
//?} else if forge {
/*import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.registries.DeferredRegister;
*///?}
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Supplier;

@Mod(Townstead.MOD_ID)
public class Townstead {
    public static final String MOD_ID = "townstead";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    //? if neoforge {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MOD_ID);
    //?}
    private static final DeferredRegister<net.minecraft.world.item.crafting.RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(net.minecraft.core.registries.Registries.RECIPE_SERIALIZER, MOD_ID);
    private static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(net.minecraft.core.registries.Registries.BLOCK, MOD_ID);
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(net.minecraft.core.registries.Registries.ITEM, MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(net.minecraft.core.registries.Registries.BLOCK_ENTITY_TYPE, MOD_ID);
    private static final DeferredRegister<net.minecraft.world.entity.EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENU_TYPES =
            DeferredRegister.create(net.minecraft.core.registries.Registries.MENU, MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(net.minecraft.core.registries.Registries.CREATIVE_MODE_TAB, MOD_ID);

    //? if neoforge {
    public static final Supplier<AttachmentType<CompoundTag>> HUNGER_DATA = ATTACHMENTS.register(
            "hunger_data",
            () -> AttachmentType.builder(() -> new CompoundTag())
                    .serialize(net.minecraft.nbt.CompoundTag.CODEC)
                    .build()
    );
    public static final Supplier<AttachmentType<CompoundTag>> THIRST_DATA = ATTACHMENTS.register(
            "thirst_data",
            () -> AttachmentType.builder(() -> new CompoundTag())
                    .serialize(net.minecraft.nbt.CompoundTag.CODEC)
                    .build()
    );
    public static final Supplier<AttachmentType<CompoundTag>> SHIFT_DATA = ATTACHMENTS.register(
            "shift_data",
            () -> AttachmentType.builder(() -> new CompoundTag())
                    .serialize(net.minecraft.nbt.CompoundTag.CODEC)
                    .build()
    );
    public static final Supplier<AttachmentType<CompoundTag>> FATIGUE_DATA = ATTACHMENTS.register(
            "fatigue_data",
            () -> AttachmentType.builder(() -> new CompoundTag())
                    .serialize(net.minecraft.nbt.CompoundTag.CODEC)
                    .build()
    );
    public static final Supplier<AttachmentType<CompoundTag>> LIFE_DATA = ATTACHMENTS.register(
            "life_data",
            () -> AttachmentType.builder(() -> new CompoundTag())
                    .serialize(net.minecraft.nbt.CompoundTag.CODEC)
                    .build()
    );
    public static final Supplier<AttachmentType<CompoundTag>> PLAYER_ROOT_DATA = ATTACHMENTS.register(
            "player_origin_data",
            () -> AttachmentType.builder(() -> new CompoundTag())
                    .serialize(net.minecraft.nbt.CompoundTag.CODEC)
                    .copyOnDeath()
                    .build()
    );
    //?}

    // ── Field Post block ──

    public static final Supplier<Block> FIELD_POST = BLOCKS.register("field_post",
            () -> new FieldPostBlock(BlockBehaviour.Properties.of()
                    .strength(2.0f)
                    .sound(SoundType.WOOD)
                    .noOcclusion()));

    public static final Supplier<Item> FIELD_POST_ITEM = ITEMS.register("field_post",
            () -> new BlockItem(FIELD_POST.get(), new Item.Properties()));

    // ── Order Sheet (a worksite's production orders, any hour; careers in the Archives) ──

    public static final Supplier<Block> ORDER_SHEET = BLOCKS.register("order_sheet",
            () -> new com.aetherianartificer.townstead.block.OrderSheetBlock(BlockBehaviour.Properties.of()
                    .strength(0.3f)
                    .sound(SoundType.WOOL)
                    .noCollission()
                    .noOcclusion()));

    public static final Supplier<Item> ORDER_SHEET_ITEM = ITEMS.register("order_sheet",
            () -> new BlockItem(ORDER_SHEET.get(), new Item.Properties()));

    // ── Oath Altar (the heart of a lodge; stands only where an order is based) ──

    public static final Supplier<Block> OATH_ALTAR = BLOCKS.register("oath_altar",
            () -> new com.aetherianartificer.townstead.politics.order.OathAltarBlock(BlockBehaviour.Properties.of()
                    .strength(3.5f)
                    .sound(SoundType.POLISHED_DEEPSLATE)));

    public static final Supplier<Item> OATH_ALTAR_ITEM = ITEMS.register("oath_altar",
            () -> new BlockItem(OATH_ALTAR.get(), new Item.Properties().stacksTo(1)));

    // ── Ownership Deed (who may use one MCA room or structure) ──

    public static final Supplier<Block> ROOM_OWNERSHIP_TAG = BLOCKS.register("room_ownership_tag",
            () -> new com.aetherianartificer.townstead.block.RoomOwnershipTagBlock(
                    BlockBehaviour.Properties.of()
                            .strength(0.5f)
                            .sound(SoundType.WOOD)
                            .noCollission()
                            .noOcclusion()));

    public static final Supplier<Item> ROOM_OWNERSHIP_TAG_ITEM = ITEMS.register("room_ownership_tag",
            () -> new BlockItem(ROOM_OWNERSHIP_TAG.get(), new Item.Properties()));

    public static final Supplier<Block> ROOM_THERMOMETER = BLOCKS.register("room_thermometer",
            () -> new com.aetherianartificer.townstead.block.RoomThermometerBlock(
                    BlockBehaviour.Properties.of().strength(0.5f).sound(SoundType.WOOD)
                            .noCollission().noOcclusion()));

    public static final Supplier<Item> ROOM_THERMOMETER_ITEM = ITEMS.register("room_thermometer",
            () -> new BlockItem(ROOM_THERMOMETER.get(), new Item.Properties()));

    public static final Supplier<Block> ROOM_THERMOSTAT = BLOCKS.register("room_thermostat",
            () -> new com.aetherianartificer.townstead.block.RoomThermostatBlock(
                    BlockBehaviour.Properties.of().strength(0.5f).sound(SoundType.WOOD).noCollission().noOcclusion()));
    public static final Supplier<Item> ROOM_THERMOSTAT_ITEM = ITEMS.register("room_thermostat",
            () -> new BlockItem(ROOM_THERMOSTAT.get(),new Item.Properties()));

    private static final String[] FIELD_POST_WOOD_VARIANTS = {
            "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove",
            "cherry", "bamboo", "crimson", "warped"
    };

    // Woods of TerraFirmaCraft and ArborFirmaCraft, registered only with their mod so the
    // models never point at missing textures. Ids carry the mod prefix: several names clash
    // with the vanilla variants above.
    private static final String[] FIELD_POST_TFC_WOODS = {
            "acacia", "ash", "aspen", "birch", "blackwood", "chestnut", "douglas_fir", "hickory",
            "kapok", "mangrove", "maple", "oak", "palm", "pine", "rosewood", "sequoia", "spruce",
            "sycamore", "white_cedar", "willow"
    };
    private static final String[] FIELD_POST_AFC_WOODS = {
            "baobab", "eucalyptus", "mahogany", "hevea", "tualang", "teak", "cypress", "fig",
            "ironwood", "ipe"
            //? if >=1.21 {
            , "araucaria", "beech", "ginkgo", "mahoe"
            //?}
    };

    public static final java.util.List<Supplier<Block>> FIELD_POST_VARIANTS = new java.util.ArrayList<>();
    public static final java.util.List<Supplier<Item>> FIELD_POST_VARIANT_ITEMS = new java.util.ArrayList<>();

    static {
        for (String wood : FIELD_POST_WOOD_VARIANTS) registerFieldPostVariant(wood, false);
        if (com.aetherianartificer.townstead.compat.ModCompat.isLoaded("tfc")) {
            for (String wood : FIELD_POST_TFC_WOODS) registerFieldPostVariant("tfc_" + wood, true);
        }
        if (com.aetherianartificer.townstead.compat.ModCompat.isLoaded("afc")) {
            for (String wood : FIELD_POST_AFC_WOODS) registerFieldPostVariant("afc_" + wood, true);
        }
    }

    // Mod woods ship no loot table: on 1.20.1 a table naming an unregistered item fails to load
    // for everyone without the mod, so those posts drop themselves in code.
    private static void registerFieldPostVariant(String wood, boolean dropsSelf) {
        String id = "field_post_" + wood;
        Supplier<Block> block = BLOCKS.register(id, () -> {
            BlockBehaviour.Properties props = BlockBehaviour.Properties.of()
                    .strength(2.0f)
                    .sound(SoundType.WOOD)
                    .noOcclusion();
            if (dropsSelf) props = props.noLootTable();
            return new FieldPostBlock(props, dropsSelf);
        });
        FIELD_POST_VARIANTS.add(block);
        FIELD_POST_VARIANT_ITEMS.add(ITEMS.register(id,
                () -> new BlockItem(block.get(), new Item.Properties())));
    }

    // ── Haze (short-lived cells raised by skills; every kind is data in data/<ns>/haze; no item) ──

    public static final Supplier<Block> HAZE = BLOCKS.register("haze",
            () -> new com.aetherianartificer.townstead.block.haze.HazeBlock(BlockBehaviour.Properties.of()
                    .replaceable()
                    .noCollission()
                    .noOcclusion()
                    // Collision follows the cell's data-defined kind (solid walls), so the
                    // startup shape cache must not freeze it before kinds load.
                    .dynamicShape()
                    .noLootTable()
                    .instabreak()
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .isViewBlocking((state, level, pos) -> false)
                    .isSuffocating((state, level, pos) -> false)));

    // ── Calendar block ──

    public static final Supplier<Block> CALENDAR_BLOCK = BLOCKS.register("calendar",
            () -> new com.aetherianartificer.townstead.block.CalendarBlock(
                    BlockBehaviour.Properties.of()
                            .strength(0.5f)
                            .sound(SoundType.WOOD)
                            .noOcclusion()
                            .noCollission()));

    public static final Supplier<Item> CALENDAR_ITEM = ITEMS.register("calendar",
            () -> new BlockItem(CALENDAR_BLOCK.get(), new Item.Properties()));

    // ── Serving Plate (one visible prepared dish; no menu) ──

    public static final Supplier<Block> SERVING_PLATE = BLOCKS.register("serving_plate",
            () -> new com.aetherianartificer.townstead.block.ServingPlateBlock(
                    BlockBehaviour.Properties.of()
                            .strength(0.4f)
                            .sound(SoundType.STONE)
                            .noOcclusion()));

    public static final Supplier<Item> SERVING_PLATE_ITEM = ITEMS.register("serving_plate",
            () -> new BlockItem(SERVING_PLATE.get(), new Item.Properties()));

    // ── Scarf (wearable, dyeable cosmetic; head slot, or a Curios slot when present) ──

    public static final Supplier<Item> SCARF = ITEMS.register("scarf",
            () -> new com.aetherianartificer.townstead.item.ScarfItem(new Item.Properties().stacksTo(1)));

    // ── Journal (a past life's careers, left behind at a rebirth) ──

    public static final Supplier<Item> JOURNAL = ITEMS.register("journal",
            () -> new com.aetherianartificer.townstead.item.JournalItem(new Item.Properties().stacksTo(1).fireResistant()));

    // ── Bench Link (root authors' debug tool: the Blockbench live link) ──

    public static final Supplier<Item> BENCH_LINK = ITEMS.register("bench_link",
            () -> new com.aetherianartificer.townstead.devlink.BenchLinkItem(new Item.Properties().stacksTo(1)
                    .rarity(net.minecraft.world.item.Rarity.EPIC)));

    // ── Accord letter (a proclaimed offer of accord, carried to another faction) ──

    public static final Supplier<Item> ACCORD_LETTER = ITEMS.register("accord_letter",
            () -> new com.aetherianartificer.townstead.item.AccordLetterItem(new Item.Properties().stacksTo(1)));

    // ── Agelessness / aging potions ──
    // Brewed like vanilla potions (Awkward + Enchanted Golden Apple -> Agelessness;
    // Agelessness + Fermented Spider Eye -> Aging) and thrown as splash potions at MCA
    // villagers. The marker effect (LifePotionEffect) flips the granted-ageless flag. This is
    // the agelessness axis only; the immortal trait/gene is a separate concept and untouched.

    private static final DeferredRegister<net.minecraft.world.effect.MobEffect> MOB_EFFECTS =
            DeferredRegister.create(net.minecraft.core.registries.Registries.MOB_EFFECT, MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.alchemy.Potion> POTIONS =
            DeferredRegister.create(net.minecraft.core.registries.Registries.POTION, MOD_ID);

    //? if neoforge {
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.effect.MobEffect, net.minecraft.world.effect.MobEffect> AGELESSNESS_EFFECT =
            MOB_EFFECTS.register("agelessness", () -> new com.aetherianartificer.townstead.item.LifePotionEffect(true, 0xE8C547));
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.effect.MobEffect, net.minecraft.world.effect.MobEffect> AGING_EFFECT =
            MOB_EFFECTS.register("aging", () -> new com.aetherianartificer.townstead.item.LifePotionEffect(false, 0x9A9A9A));

    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.item.alchemy.Potion, net.minecraft.world.item.alchemy.Potion> AGELESSNESS_POTION =
            POTIONS.register("agelessness", () -> new net.minecraft.world.item.alchemy.Potion("townstead_agelessness",
                    new net.minecraft.world.effect.MobEffectInstance(AGELESSNESS_EFFECT, 1)));
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.item.alchemy.Potion, net.minecraft.world.item.alchemy.Potion> AGING_POTION =
            POTIONS.register("aging", () -> new net.minecraft.world.item.alchemy.Potion("townstead_aging",
                    new net.minecraft.world.effect.MobEffectInstance(AGING_EFFECT, 1)));
    //?} else {
    /*public static final net.minecraftforge.registries.RegistryObject<net.minecraft.world.effect.MobEffect> AGELESSNESS_EFFECT =
            MOB_EFFECTS.register("agelessness", () -> new com.aetherianartificer.townstead.item.LifePotionEffect(true, 0xE8C547));
    public static final net.minecraftforge.registries.RegistryObject<net.minecraft.world.effect.MobEffect> AGING_EFFECT =
            MOB_EFFECTS.register("aging", () -> new com.aetherianartificer.townstead.item.LifePotionEffect(false, 0x9A9A9A));

    public static final net.minecraftforge.registries.RegistryObject<net.minecraft.world.item.alchemy.Potion> AGELESSNESS_POTION =
            POTIONS.register("agelessness", () -> new net.minecraft.world.item.alchemy.Potion("townstead_agelessness",
                    new net.minecraft.world.effect.MobEffectInstance(AGELESSNESS_EFFECT.get(), 1)));
    public static final net.minecraftforge.registries.RegistryObject<net.minecraft.world.item.alchemy.Potion> AGING_POTION =
            POTIONS.register("aging", () -> new net.minecraft.world.item.alchemy.Potion("townstead_aging",
                    new net.minecraft.world.effect.MobEffectInstance(AGING_EFFECT.get(), 1)));
    *///?}

    public static final Supplier<BlockEntityType<FieldPostBlockEntity>> FIELD_POST_BE =
            BLOCK_ENTITY_TYPES.register("field_post",
                    () -> {
                        Block[] blocks = new Block[1 + FIELD_POST_VARIANTS.size()];
                        blocks[0] = FIELD_POST.get();
                        for (int i = 0; i < FIELD_POST_VARIANTS.size(); i++) {
                            blocks[i + 1] = FIELD_POST_VARIANTS.get(i).get();
                        }
                        return BlockEntityType.Builder.of(FieldPostBlockEntity::new, blocks).build(null);
                    });

    /**
     * The hittable box of a worn attachment. A part entity takes its bearer's type unless told otherwise, so a mod
     * asking the world for every player would be handed a part and cast it to Player. This type is never spawned
     * or saved; it only names parts as what they are.
     */
    public static final Supplier<net.minecraft.world.entity.EntityType<com.aetherianartificer.townstead.root.attachment.AttachmentPart>> ATTACHMENT_PART =
            ENTITY_TYPES.register("attachment_part",
                    () -> net.minecraft.world.entity.EntityType.Builder
                            .<com.aetherianartificer.townstead.root.attachment.AttachmentPart>of((type, level) -> null,
                                    net.minecraft.world.entity.MobCategory.MISC)
                            .sized(0.1f, 0.1f).noSave().noSummon().clientTrackingRange(0)
                            .build("attachment_part"));

    public static final Supplier<BlockEntityType<com.aetherianartificer.townstead.block.CalendarBlockEntity>> CALENDAR_BE =
            BLOCK_ENTITY_TYPES.register("calendar",
                    () -> BlockEntityType.Builder.of(
                            com.aetherianartificer.townstead.block.CalendarBlockEntity::new,
                            CALENDAR_BLOCK.get()).build(null));

    public static final Supplier<BlockEntityType<com.aetherianartificer.townstead.block.ServingPlateBlockEntity>> SERVING_PLATE_BE =
            BLOCK_ENTITY_TYPES.register("serving_plate",
                    () -> BlockEntityType.Builder.of(
                            com.aetherianartificer.townstead.block.ServingPlateBlockEntity::new,
                            SERVING_PLATE.get()).build(null));

    public static final Supplier<net.minecraft.world.item.CreativeModeTab> TOWNSTEAD_TAB =
            CREATIVE_MODE_TABS.register("main",
                    () -> net.minecraft.world.item.CreativeModeTab.builder()
                            .title(net.minecraft.network.chat.Component.translatable("itemGroup.townstead"))
                            .icon(() -> new net.minecraft.world.item.ItemStack(FIELD_POST_ITEM.get()))
                            .displayItems((params, output) -> {
                                // Items of a system this world switched off stay out of the tab.
                                java.util.function.Consumer<Item> add = item -> {
                                    if (com.aetherianartificer.townstead.switchboard.ContentGates.enabled(item)) output.accept(item);
                                };
                                add.accept(FIELD_POST_ITEM.get());
                                add.accept(ORDER_SHEET_ITEM.get());
                                if (com.aetherianartificer.townstead.compat.ModCompat.isLoaded("vampirism")) add.accept(OATH_ALTAR_ITEM.get());
                                add.accept(ROOM_OWNERSHIP_TAG_ITEM.get());
                                add.accept(ROOM_THERMOMETER_ITEM.get());
                                add.accept(ROOM_THERMOSTAT_ITEM.get());
                                for (Supplier<Item> variant : FIELD_POST_VARIANT_ITEMS) {
                                    add.accept(variant.get());
                                }
                                add.accept(CALENDAR_ITEM.get());
                                add.accept(SERVING_PLATE_ITEM.get());
                                // Spider-folk only: stays out of the tab until a root pack brings them.
                                if (com.aetherianartificer.townstead.item.ScarfItem.anyoneCanWear()) {
                                    add.accept(SCARF.get());
                                }
                                townstead$addLifePotions(output);
                                for (net.minecraft.resources.ResourceLocation surface : com.aetherianartificer.townstead.item.BlueprintStyle.knownSurfaces()) {
                                    output.accept(new com.aetherianartificer.townstead.item.BlueprintStyle(surface, com.aetherianartificer.townstead.item.BlueprintStyle.CHARCOAL)
                                            .applyTo(new net.minecraft.world.item.ItemStack(com.aetherianartificer.townstead.item.BlueprintStyle.blueprintItem())));
                                }
                                // A debug tool: only offered with operator items enabled.
                                if (params.hasPermissions()) output.accept(BENCH_LINK.get());
                            })
                            .build());

    /** Adds the drinkable + splash variants of both life potions to the Townstead tab. */
    private static void townstead$addLifePotions(net.minecraft.world.item.CreativeModeTab.Output output) {
        //? if neoforge {
        output.accept(net.minecraft.world.item.alchemy.PotionContents.createItemStack(net.minecraft.world.item.Items.POTION, AGELESSNESS_POTION));
        output.accept(net.minecraft.world.item.alchemy.PotionContents.createItemStack(net.minecraft.world.item.Items.SPLASH_POTION, AGELESSNESS_POTION));
        output.accept(net.minecraft.world.item.alchemy.PotionContents.createItemStack(net.minecraft.world.item.Items.POTION, AGING_POTION));
        output.accept(net.minecraft.world.item.alchemy.PotionContents.createItemStack(net.minecraft.world.item.Items.SPLASH_POTION, AGING_POTION));
        //?} else {
        /*output.accept(net.minecraft.world.item.alchemy.PotionUtils.setPotion(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.POTION), AGELESSNESS_POTION.get()));
        output.accept(net.minecraft.world.item.alchemy.PotionUtils.setPotion(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.SPLASH_POTION), AGELESSNESS_POTION.get()));
        output.accept(net.minecraft.world.item.alchemy.PotionUtils.setPotion(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.POTION), AGING_POTION.get()));
        output.accept(net.minecraft.world.item.alchemy.PotionUtils.setPotion(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.SPLASH_POTION), AGING_POTION.get()));
        *///?}
    }

    //? if forge {
    /*private static void townstead$registerLifeBrewing() {
        try {
            java.lang.reflect.Method addMix = net.minecraftforge.fml.util.ObfuscationReflectionHelper.findMethod(
                    net.minecraft.world.item.alchemy.PotionBrewing.class, "m_43513_",
                    net.minecraft.world.item.alchemy.Potion.class, Item.class,
                    net.minecraft.world.item.alchemy.Potion.class);
            addMix.invoke(null, net.minecraft.world.item.alchemy.Potions.AWKWARD,
                    net.minecraft.world.item.Items.ENCHANTED_GOLDEN_APPLE, AGELESSNESS_POTION.get());
            addMix.invoke(null, AGELESSNESS_POTION.get(),
                    net.minecraft.world.item.Items.FERMENTED_SPIDER_EYE, AGING_POTION.get());
        } catch (Exception e) {
            LOGGER.error("Failed to register Townstead potion brewing recipes", e);
        }
    }
    *///?}

    //? if neoforge {
    public static final Supplier<MenuType<FieldPostMenu>> FIELD_POST_MENU =
            MENU_TYPES.register("field_post",
                    () -> net.neoforged.neoforge.common.extensions.IMenuTypeExtension.create(FieldPostMenu::clientFactory));
    public static final Supplier<MenuType<com.aetherianartificer.townstead.inventory.VillagerInventoryMenu>> VILLAGER_INVENTORY_MENU =
            MENU_TYPES.register("villager_inventory",
                    () -> net.neoforged.neoforge.common.extensions.IMenuTypeExtension.create(
                            com.aetherianartificer.townstead.inventory.VillagerInventoryMenu::clientFactory));
    //?} else if forge {
    /*public static final Supplier<MenuType<FieldPostMenu>> FIELD_POST_MENU =
            MENU_TYPES.register("field_post",
                    () -> net.minecraftforge.common.extensions.IForgeMenuType.create(FieldPostMenu::clientFactory));
    public static final Supplier<MenuType<com.aetherianartificer.townstead.inventory.VillagerInventoryMenu>> VILLAGER_INVENTORY_MENU =
            MENU_TYPES.register("villager_inventory",
                    () -> net.minecraftforge.common.extensions.IForgeMenuType.create(
                            com.aetherianartificer.townstead.inventory.VillagerInventoryMenu::clientFactory));
    *///?}

    //? if neoforge {
    public Townstead(IEventBus modBus, ModContainer modContainer) {
        com.aetherianartificer.townstead.compat.mess.MessBridge.init();
        com.aetherianartificer.townstead.root.LifeStageResolver.setSeniorsAllowed(TownsteadConfig::areSeniorsEnabled);
        com.aetherianartificer.townstead.compat.mca.McaBuildGuard.verify();
        ATTACHMENTS.register(modBus);
        modBus.addListener(com.aetherianartificer.townstead.profession.ScannedProfessions::onRegister);
        BLOCKS.register(modBus);
        com.aetherianartificer.townstead.fatigue.SleepParticles.TYPES.register(modBus);
        com.aetherianartificer.townstead.block.haze.HazeParticles.TYPES.register(modBus);
        com.aetherianartificer.townstead.pheno.particle.DataParticleTypes.TYPES.register(modBus);
        com.aetherianartificer.townstead.culture.VillageProcessors.TYPES.register(modBus);
        com.aetherianartificer.townstead.culture.VillagePieceTypes.TYPES.register(modBus);
        ITEMS.register(modBus);
        MOB_EFFECTS.register(modBus);
        POTIONS.register(modBus);
        BLOCK_ENTITY_TYPES.register(modBus);
        ENTITY_TYPES.register(modBus);
        MENU_TYPES.register(modBus);
        CREATIVE_MODE_TABS.register(modBus);
        if (ModCompat.isLoaded("legendarysurvivaloverhaul")) {
            RECIPE_SERIALIZERS.register("purification_campfire", () -> PurificationCampfireRecipe.Serializer.INSTANCE);
        }
        if (ModCompat.isLoaded("toughasnails")) {
            RECIPE_SERIALIZERS.register("tan_water_purification", () -> com.aetherianartificer.townstead.compat.thirst.TanWaterPurificationRecipe.Serializer.INSTANCE);
        }
        if (ModCompat.isLoaded("thirstwastaken2")) {
            RECIPE_SERIALIZERS.register("twt2_water_purification", () -> com.aetherianartificer.townstead.compat.thirst.Twt2WaterPurificationRecipe.Serializer.INSTANCE);
        }
        RECIPE_SERIALIZERS.register("blueprint", () -> com.aetherianartificer.townstead.item.BlueprintRecipe.Serializer.INSTANCE);
        RECIPE_SERIALIZERS.register(modBus);
        modContainer.registerConfig(ModConfig.Type.SERVER, TownsteadConfig.SERVER_SPEC);
        townstead$registerClientConfigScreen(modContainer);
        modBus.addListener(this::onCommonSetup);
        modBus.addListener(this::registerPayloads);
        modBus.addListener(com.aetherianartificer.townstead.politics.charter.CharterBellPoiCompat::extend);
        modBus.addListener(com.aetherianartificer.townstead.compat.farming.TfcComposterPoiCompat::extend);
        modBus.addListener(com.aetherianartificer.townstead.profession.ScannedProfessions::extendPoiTypes);
        modBus.addListener(this::addPackFinders);
        townstead$registerKeybinds(modBus);
        townstead$registerHudOverlays(modBus);
        townstead$registerClientTooltipFactory(modBus);
        townstead$registerScarfColor(modBus);
        townstead$registerMenuScreens(modBus);
        townstead$registerAnimationReloadListener(modBus);
        // Live keybind detail for mods that own their bindings. No-ops when absent.
        if (net.neoforged.fml.loading.FMLEnvironment.dist == net.neoforged.api.distmarker.Dist.CLIENT) {
            com.aetherianartificer.townstead.compat.ironsspells.IronsQuickCast.register();
            com.aetherianartificer.townstead.client.devlink.BenchLinkClient.init();
        }
        townstead$registerBlockEntityRenderers(modBus);
        NeoForge.EVENT_BUS.addListener(this::onStartTracking);
        com.aetherianartificer.townstead.assign.Assignables.register(
                new com.aetherianartificer.townstead.assign.AbilityAssignableProvider());
        com.aetherianartificer.townstead.assign.Assignables.register(WHEEL_ACTIONS);
        com.aetherianartificer.townstead.assign.Assignables.register(
                new com.aetherianartificer.townstead.compat.vampirism.VampirismActionAssignables());
        com.aetherianartificer.townstead.assign.Assignables.register(
                new com.aetherianartificer.townstead.compat.vampirism.VampirismMinionAssignables());
        com.aetherianartificer.townstead.assign.Assignables.register(
                new com.aetherianartificer.townstead.compat.vampirism.VampirismAmmoAssignables());
        NeoForge.EVENT_BUS.addListener(this::addReloadListeners);
        com.aetherianartificer.townstead.story.StoryService.init();
        // Minecraft's own GameEvents as a chronicle source; the tap early-outs unless a
        // template listens for that id.
        NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.entity.living.LivingConversionEvent.Post e) ->
                        com.aetherianartificer.townstead.chronicle.emit.CureWatcher.onConverted(
                                e.getEntity(), e.getOutcome()));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.VanillaGameEvent e) ->
                com.aetherianartificer.townstead.chronicle.emit.GameEventTap.onGameEvent(
                        e.getLevel(),
                        e.getVanillaEvent().unwrapKey().map(net.minecraft.resources.ResourceKey::location)
                                .orElse(null),
                        e.getEventPosition(), e.getCause()));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.ChunkEvent.Load e) -> {
            if (e.getLevel() instanceof ServerLevel serverLevel) {
                com.aetherianartificer.townstead.politics.founding.CultureVillageFounding.onChunkLoad(serverLevel, e.getChunk());
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.tick.ServerTickEvent.Post e) -> {
            com.aetherianartificer.townstead.temperature.RoomHeat.tick(e.getServer());
            com.aetherianartificer.townstead.compat.temperature.ColdSweatTemperatureBridge.INSTANCE.drainOverriddenFuel(e.getServer());
            com.aetherianartificer.townstead.politics.founding.CultureVillageFounding.tick(e.getServer());
            com.aetherianartificer.townstead.root.capability.ModifierAuraSource.tick(e.getServer());
            com.aetherianartificer.townstead.pheno.seek.Seeks.tick(e.getServer());
            com.aetherianartificer.townstead.politics.charter.CharterMemberships.tick(e.getServer());
            com.aetherianartificer.townstead.compat.vampirism.VampireTotemWatch.tick(e.getServer());
            com.aetherianartificer.townstead.hunger.FishermanWorkTask.sweepUntendedHooks(e.getServer());
            com.aetherianartificer.townstead.ritual.RitualService.tick(e.getServer());
            com.aetherianartificer.townstead.politics.order.Recruiting.tick(e.getServer());
            com.aetherianartificer.townstead.journey.Journeys.tick(e.getServer());
            com.aetherianartificer.townstead.journey.Companions.tick(e.getServer());
            com.aetherianartificer.townstead.journey.Rounds.tick(e.getServer());
            com.aetherianartificer.townstead.contract.Contracts.tick(e.getServer());
            com.aetherianartificer.townstead.livery.LiverySync.tick(e.getServer());
            com.aetherianartificer.townstead.rebirth.Rebirth.tick(e.getServer());
            com.aetherianartificer.townstead.naming.PlayerNames.tick(e.getServer());
            com.aetherianartificer.townstead.compat.cybernetics.FaceplateDisguise.tick(e.getServer());
            com.aetherianartificer.townstead.compat.mcadescendants.DescendantsBridge.tick(e.getServer());
            com.aetherianartificer.townstead.compat.mca.McaBuildingDiscovery.tick(e.getServer());
            com.aetherianartificer.townstead.recognition.EnclosureWatcher.tick(e.getServer());
            townstead$profile("server.village_startup_seed", () ->
                    com.aetherianartificer.townstead.village.VillageStartupSeedScheduler.tick(e.getServer()));
            townstead$profile("server.village_spirit_query", () ->
                    com.aetherianartificer.townstead.spirit.VillageSpiritQueryScheduler.tick(e.getServer()));
            townstead$profile("server.world_calendar", () ->
                    com.aetherianartificer.townstead.calendar.WorldCalendarTicker.tick(e.getServer()));
            townstead$profile("server.memory_lifecycle", () ->
                    com.aetherianartificer.townstead.memory.TownsteadMemoryLifecycle.tick(e.getServer()));
            townstead$profile("server.chronicle_pregen", () ->
                    com.aetherianartificer.townstead.chronicle.pregen.PregenScheduler.tick(e.getServer()));
            com.aetherianartificer.townstead.chronicle.emit.FireWatcher.tick(e.getServer());
            com.aetherianartificer.townstead.pheno.action.ActionScheduler.tick(e.getServer());
            com.aetherianartificer.townstead.dialogue.conversation.ConversationEngine.tick(e.getServer());
            com.aetherianartificer.townstead.story.StoryService.tick(e.getServer());
            com.aetherianartificer.townstead.persona.PersonaService.tick(e.getServer());
            com.aetherianartificer.townstead.downed.DownedService.tick(e.getServer());
            com.aetherianartificer.townstead.pheno.field.CloudManager.tick(e.getServer());
            com.aetherianartificer.townstead.work.order.OrdersWatchers.tick(e.getServer());
            com.aetherianartificer.townstead.work.job.ManagedRequirementLeases.tick(e.getServer());
            com.aetherianartificer.townstead.building.pin.BuildingPinService.tick(e.getServer());
            com.aetherianartificer.townstead.politics.seat.SeatService.tick(e.getServer());
            com.aetherianartificer.townstead.api.impl.v1.PoliticalEvents.flush(e.getServer());
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e) -> {
            if (e.getLevel() instanceof net.minecraft.server.level.ServerLevel sl) {
                com.aetherianartificer.townstead.calendar.AgeableCatchup.onEntityJoin(e.getEntity(), sl.getServer());
                com.aetherianartificer.townstead.downed.DownedService.onJoin(e.getEntity());
                com.aetherianartificer.townstead.hunger.VillagerConsumptionManager.onJoin(e.getEntity());
                com.aetherianartificer.townstead.pheno.combat.Minions.onJoin(e.getEntity());
                com.aetherianartificer.townstead.pet.VillagerPets.onJoin(e.getEntity());
                com.aetherianartificer.townstead.journey.Companions.onJoin(e.getEntity());
                com.aetherianartificer.townstead.journey.Journeys.onJoin(e.getEntity());
                com.aetherianartificer.townstead.compat.mess.MessBridge.dressForBathing(e.getEntity());
                if (e.getEntity() instanceof VillagerEntityMCA villager
                        && !com.aetherianartificer.townstead.villager.ZombifiedVillagers.curing(sl)) {
                    com.aetherianartificer.townstead.villager.VillagerArrival.settle(sl, villager);
                }
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent e) -> {
            net.minecraft.world.item.alchemy.PotionBrewing.Builder b = e.getBuilder();
            b.addMix(net.minecraft.world.item.alchemy.Potions.AWKWARD,
                    net.minecraft.world.item.Items.ENCHANTED_GOLDEN_APPLE, AGELESSNESS_POTION);
            b.addMix(AGELESSNESS_POTION,
                    net.minecraft.world.item.Items.FERMENTED_SPIDER_EYE, AGING_POTION);
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent e) -> {
            if (!com.aetherianartificer.townstead.item.ScarfEquip.enforce(e.getEntity(), e.getSlot(), e.getTo())) {
                com.aetherianartificer.townstead.root.rig.RigEquipment.enforce(e.getEntity(), e.getSlot(), e.getTo());
            }
        });
        if (com.aetherianartificer.townstead.compat.ModCompat.isLoaded("curios")) {
            NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.tick.PlayerTickEvent.Post e) -> {
                if (e.getEntity().tickCount % 20 == 0) {
                    com.aetherianartificer.townstead.item.ScarfEquip.enforceCurios(e.getEntity());
                }
            });
        }
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract e) -> {
            if (com.aetherianartificer.townstead.downed.DownedService.helpUp(e.getEntity(), e.getTarget())) {
                e.setCanceled(true);
                e.setCancellationResult(net.minecraft.world.InteractionResult.sidedSuccess(e.getLevel().isClientSide));
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract e) -> {
            if (e.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND
                    && e.getEntity() instanceof ServerPlayer curer
                    && e.getTarget() instanceof net.minecraft.world.entity.Mob mob
                    && com.aetherianartificer.townstead.replace.WildCostume.has(mob)
                    && com.aetherianartificer.townstead.compat.vampirism.VampireVillagers.tryCureWild(mob, curer, e.getItemStack())) {
                e.setCanceled(true);
                e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract e) -> {
            if (e.getEntity() instanceof ServerPlayer curer
                    && e.getTarget() instanceof net.minecraft.world.entity.Mob mob
                    && com.aetherianartificer.townstead.villager.ZombifiedVillagers.tryCureDrowned(mob, curer, e.getHand())) {
                e.setCanceled(true);
                e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract e) -> {
            if (e.getTarget() instanceof VillagerEntityMCA villager
                    && com.aetherianartificer.townstead.compat.vampirism.VampireVillagers.isGarlicInjection(e.getItemStack())) {
                e.setCanceled(true);
                e.setCancellationResult(net.minecraft.world.InteractionResult.sidedSuccess(villager.level().isClientSide));
                if (e.getEntity() instanceof ServerPlayer injector) {
                    com.aetherianartificer.townstead.compat.vampirism.VampireVillagers.tryInjectCure(villager, injector, e.getItemStack());
                }
                return;
            }
            if (e.getTarget() instanceof VillagerEntityMCA villager
                    && e.getItemStack().getItem() instanceof com.aetherianartificer.townstead.item.ScarfItem) {
                e.setCanceled(true);
                e.setCancellationResult(net.minecraft.world.InteractionResult.sidedSuccess(villager.level().isClientSide));
                com.aetherianartificer.townstead.item.ScarfEquip.tryEquip(e.getEntity(), villager, e.getItemStack());
                return;
            }
            if (e.getTarget() instanceof VillagerEntityMCA villager
                    && com.aetherianartificer.townstead.item.VillagerPotionFeeding.isFeedable(e.getItemStack())) {
                e.setCanceled(true);
                e.setCancellationResult(net.minecraft.world.InteractionResult.sidedSuccess(villager.level().isClientSide));
                if (!villager.level().isClientSide) {
                    com.aetherianartificer.townstead.item.VillagerPotionFeeding.feed(
                            e.getEntity(), villager, e.getItemStack(), e.getHand());
                }
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock e) -> {
            if (e.getLevel().isClientSide) {
                // The server opens the Charter from the same use; this keeps the held item from acting first.
                if (e.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND
                        && com.aetherianartificer.townstead.switchboard.Systems.on(com.aetherianartificer.townstead.switchboard.Systems.POLITICS)
                        && com.aetherianartificer.townstead.politics.charter.CharterBellService.claimsUse(e.getLevel(), e.getPos())) {
                    e.setCanceled(true);
                    e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
                }
                return;
            }
            if (!(e.getEntity() instanceof net.minecraft.server.level.ServerPlayer player)) return;
            if (com.aetherianartificer.townstead.politics.charter.CharterBellService
                    .onUse(player, e.getPos(), e.getHand(), e.getFace(),
                            e.getHitVec().getLocation().y - e.getPos().getY())) {
                e.setCanceled(true);
                e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
                return;
            }
            com.aetherianartificer.townstead.profession.career.PlayerWorkHooks
                    .onDataDrivenBlockInteraction(player, e.getPos(), e.getItemStack());
            com.aetherianartificer.townstead.profession.career.PlayerFarmingEvents.onRightClickWithBucket(
                    player, (net.minecraft.server.level.ServerLevel) e.getLevel(), e.getPos(), e.getFace(), e.getItemStack());
            if (!e.getItemStack().isEmpty()) return;
            if (com.aetherianartificer.townstead.chronicle.net.ChronicleArchiveAccess
                    .tryOpenBuilding(player, e.getPos())) {
                e.setCanceled(true);
                e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem e) -> {
            if (e.getLevel().isClientSide) return;
            if (com.aetherianartificer.townstead.root.Edibles.tryEat(e.getEntity(), e.getItemStack(), e.getHand())) {
                e.setCanceled(true);
                e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
            } else if (com.aetherianartificer.townstead.hunger.diet.Diets.refusesNativeFood(e.getEntity(), e.getItemStack())) {
                e.setCanceled(true);
                e.setCancellationResult(net.minecraft.world.InteractionResult.FAIL);
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStartingEvent e) ->
                { com.aetherianartificer.townstead.switchboard.SwitchboardServer.onServerStarting(e.getServer());
                  com.aetherianartificer.townstead.rebirth.PlayerLives.onServerStarting(e.getServer()); });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent e) ->
                { com.aetherianartificer.townstead.switchboard.SwitchboardServer.onServerStopping();
                  com.aetherianartificer.townstead.rebirth.PlayerLives.onServerStopping(); });
        // Bench Link never outlives the world it serves.
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStoppingEvent e) ->
                com.aetherianartificer.townstead.devlink.BenchLink.stop());
        // The Bench Link picks its preview subject before an MCA villager opens its own menu.
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract e) -> {
            if (com.aetherianartificer.townstead.devlink.BenchLinkItem.onInteract(e.getEntity(), e.getTarget(), e.getHand())) {
                e.setCanceled(true);
                e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
            }
        });
        // A reborn player goes by the name of their current life in chat, death messages and nameplates.
        // Lowest, so a mod that writes the bare custom name in can't drop the family name.
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, (PlayerEvent.NameFormat e) ->
                e.setDisplayname(com.aetherianartificer.townstead.naming.PlayerNames.displayName(e.getEntity(), e.getDisplayname())));
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, (PlayerEvent.TabListNameFormat e) -> {
            if (com.aetherianartificer.townstead.naming.PlayerNames.composedInTabList(e.getEntity())) e.setDisplayName(e.getEntity().getDisplayName());
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerRespawnEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer sp) com.aetherianartificer.townstead.rebirth.Rebirth.onRespawn(sp, e.isEndConquered());
        });
        // Vanilla unlocks recipes through advancements; keep gated ones out of the book.
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.AdvancementEvent.AdvancementEarnEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer sp) com.aetherianartificer.townstead.switchboard.RecipeGates.sync(sp);
        });
        // Blocks and items of a switched-off system cannot be placed or used.
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.BlockEvent.EntityPlaceEvent e) -> {
            if (!com.aetherianartificer.townstead.switchboard.ContentGates.enabled(e.getPlacedBlock().getBlock())) e.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock e) -> {
            if (!com.aetherianartificer.townstead.switchboard.ContentGates.enabled(e.getLevel().getBlockState(e.getPos()).getBlock())
                    || !com.aetherianartificer.townstead.switchboard.ContentGates.enabled(e.getItemStack())) e.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem e) -> {
            if (!com.aetherianartificer.townstead.switchboard.ContentGates.enabled(e.getItemStack())) e.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStartedEvent e) ->
                townstead$seedBuildingRecognition(e.getServer()));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStartedEvent e) ->
                com.aetherianartificer.townstead.replace.CostumeFamilyPrune.run(e.getServer()));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStartedEvent e) ->
                com.aetherianartificer.townstead.compat.temperature.ToughAsNailsTemperatureBridge.INSTANCE.isActive());
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStartedEvent e) ->
                com.aetherianartificer.townstead.compat.thirst.ThirstWasTaken2Climate.install());
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStartedEvent e) ->
                com.aetherianartificer.townstead.chronicle.Chronicles.onServerStarted(e.getServer()));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStoppingEvent e) ->
                com.aetherianartificer.townstead.chronicle.Chronicles.onServerStopping(e.getServer()));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStartedEvent e) -> {
                com.aetherianartificer.townstead.village.TownsteadVillageMigration.migrateServerIfNeeded(e.getServer());
                com.aetherianartificer.townstead.village.VillageSanitizer.sanitizeServer(e.getServer());
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStartedEvent e) ->
                ShiftTemplateRegistry.setServer(e.getServer()));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStoppingEvent e) ->
                ShiftTemplateRegistry.clearServer());
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStartedEvent e) ->
                WeekPlanRegistry.setServer(e.getServer()));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStoppingEvent e) ->
                WeekPlanRegistry.clearServer());
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStoppingEvent e) ->
                com.aetherianartificer.townstead.memory.TownsteadMemoryLifecycle.clearAll());
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStoppingEvent e) -> {
                com.aetherianartificer.townstead.pheno.action.ActionScheduler.clear();
                com.aetherianartificer.townstead.pheno.combat.Dashes.clear();
                com.aetherianartificer.townstead.pheno.combat.Casts.clear();
                com.aetherianartificer.townstead.pheno.combat.Wards.clearAll();
                com.aetherianartificer.townstead.pheno.state.TimedFlags.clearAll();
                com.aetherianartificer.townstead.ritual.RitualService.clear();
                com.aetherianartificer.townstead.hangout.HangoutEngine.clear();
                com.aetherianartificer.townstead.compat.werewolves.WerewolfVillagers.clear();
                com.aetherianartificer.townstead.pheno.reservation.Reservations.clear(e.getServer());
                com.aetherianartificer.townstead.pheno.field.CloudManager.clear();
                com.aetherianartificer.townstead.building.pin.BuildingPinService.clear();
                com.aetherianartificer.townstead.api.impl.v1.PoliticalEvents.clear();
                com.aetherianartificer.townstead.politics.seat.SeatService.clear();
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer sp) {
                com.aetherianartificer.townstead.switchboard.SwitchboardServer.onLogin(sp);
                com.aetherianartificer.townstead.rebirth.Rebirth.onLogin(sp);
                com.aetherianartificer.townstead.naming.NameSyncTarget.sendCatalog(sp);
                com.aetherianartificer.townstead.naming.PlayerNames.onLogin(sp);
                com.aetherianartificer.townstead.root.ability.AbilityToggles.restore(sp);
                com.aetherianartificer.townstead.root.ability.AbilityToggles.syncTo(sp);
                com.aetherianartificer.townstead.root.ability.ActiveAbilities.syncView(sp);
                com.aetherianartificer.townstead.seal.PersonalSeals.sync(sp);
                com.aetherianartificer.townstead.livery.LiverySync.onLogin(sp);
                com.aetherianartificer.townstead.story.StoryService.onLogin(sp);
                townstead$sendShiftTemplateSync(sp);
                townstead$sendWeekPlanSync(sp);
                PacketDistributor.sendToPlayer(sp, townstead$calendarSync(sp));
                PacketDistributor.sendToPlayer(sp,
                        com.aetherianartificer.townstead.calendar.CalendarStampServer.snapshotFor(sp.serverLevel().getServer(), sp));
                PacketDistributor.sendToPlayer(sp,
                        com.aetherianartificer.townstead.needs.ConsumableEffectsSyncPayload.snapshot());
                com.aetherianartificer.townstead.building.pin.BuildingPinService.sync(sp);
                com.aetherianartificer.townstead.root.StartingEquipment.grant(sp);
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.OnDatapackSyncEvent e) -> {
            if (e.getPlayer() != null) {
                townstead$sendRootData(e.getPlayer());
                com.aetherianartificer.townstead.naming.NameSyncTarget.sendCatalog(e.getPlayer());
                PacketDistributor.sendToPlayer(e.getPlayer(), townstead$calendarSync(e.getPlayer()));
                PacketDistributor.sendToPlayer(e.getPlayer(),
                        com.aetherianartificer.townstead.needs.ConsumableEffectsSyncPayload.snapshot());
                PacketDistributor.sendToPlayer(e.getPlayer(), com.aetherianartificer.townstead.block.haze.HazeKindsSyncPayload.snapshot()); PacketDistributor.sendToPlayer(e.getPlayer(), com.aetherianartificer.townstead.dialogue.DialogueThemesSyncPayload.snapshot()); PacketDistributor.sendToPlayer(e.getPlayer(), com.aetherianartificer.townstead.culture.DestinyLabelsSyncPayload.snapshot());
                PacketDistributor.sendToPlayer(e.getPlayer(), com.aetherianartificer.townstead.rest.RestSpotsSyncS2CPayload.snapshot());
            } else {
                e.getPlayerList().getPlayers().forEach(sp -> {
                    townstead$sendRootData(sp);
                    PacketDistributor.sendToPlayer(sp, townstead$calendarSync(sp));
                    PacketDistributor.sendToPlayer(sp,
                            com.aetherianartificer.townstead.needs.ConsumableEffectsSyncPayload.snapshot());
                    PacketDistributor.sendToPlayer(sp, com.aetherianartificer.townstead.block.haze.HazeKindsSyncPayload.snapshot()); PacketDistributor.sendToPlayer(sp, com.aetherianartificer.townstead.dialogue.DialogueThemesSyncPayload.snapshot()); PacketDistributor.sendToPlayer(sp, com.aetherianartificer.townstead.culture.DestinyLabelsSyncPayload.snapshot());
                    PacketDistributor.sendToPlayer(sp, com.aetherianartificer.townstead.rest.RestSpotsSyncS2CPayload.snapshot());
                });
                com.aetherianartificer.townstead.devlink.BenchLink.onReload();
            }
        });
        ShiftTemplateRegistry.setChangeListener(Townstead::townstead$broadcastShiftTemplateSync);
        WeekPlanRegistry.setChangeListener(Townstead::townstead$broadcastWeekPlanSync);
        NeoForge.EVENT_BUS.addListener(
                com.aetherianartificer.townstead.profession.DataDrivenTrades::onVillagerTrades);
        NeoForge.EVENT_BUS.addListener((PlayerEvent.Clone e) -> {
            com.aetherianartificer.townstead.root.ability.ResourceValues.onClone(
                    e.getOriginal(), e.getEntity(), e.isWasDeath());
            com.aetherianartificer.townstead.pheno.state.EntityStates.onClone(
                    e.getOriginal(), e.getEntity(), e.isWasDeath());
            com.aetherianartificer.townstead.root.ability.AbilityToggles.onClone(e.getEntity());
            if (e.isWasDeath()) com.aetherianartificer.townstead.root.KeepInventory.onClone(e.getOriginal(), e.getEntity());
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> {
            ClientCapsStore.clear(e.getEntity().getUUID());
            com.aetherianartificer.townstead.root.ability.ActiveAbilities.clear(e.getEntity().getUUID());
            com.aetherianartificer.townstead.compat.vampirism.VampirismActionAssignables.forget(e.getEntity().getUUID());
            com.aetherianartificer.townstead.compat.vampirism.VampirismTasks.forget(e.getEntity().getUUID());
            com.aetherianartificer.townstead.root.RootFoundings.forget(e.getEntity().getUUID());
            com.aetherianartificer.townstead.root.ability.ResourceValues.clear(e.getEntity().getUUID());
            com.aetherianartificer.townstead.root.ability.AbilityToggles.clear(e.getEntity().getUUID());
            com.aetherianartificer.townstead.temperature.PlayerThermalOffsets.clear(e.getEntity());
            com.aetherianartificer.townstead.profession.skill.LearnedSkills.clear(e.getEntity().getUUID());
            com.aetherianartificer.townstead.profession.career.PlayerCareers.invalidate(e.getEntity().getUUID());
            if (e.getEntity() instanceof ServerPlayer storyPlayer) {
                com.aetherianartificer.townstead.story.StoryService.onLogout(storyPlayer);
                com.aetherianartificer.townstead.contract.Contracts.onLogout(storyPlayer);
            }
            if (e.getEntity() instanceof ServerPlayer sp) com.aetherianartificer.townstead.rebirth.Rebirth.onLogout(sp);
            com.aetherianartificer.townstead.chronicle.net.ChronicleArchiveAccess.clear(e.getEntity().getUUID());
            com.aetherianartificer.townstead.building.pin.BuildingPinService.logout(e.getEntity().getUUID());
        });
        NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.emote.EmoteCommand.register(
                                e.getDispatcher(), e.getBuildContext()));
        NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.SocialDebugCommand.register(
                                e.getDispatcher(), e.getBuildContext()));
        NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.reaction.command.ReactionCommand.register(
                                e.getDispatcher(), e.getBuildContext()));
        NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.BirthCommand.register(
                                e.getDispatcher(), e.getBuildContext()));
        NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.CalendarCommands.register(
                                e.getDispatcher(), e.getBuildContext()));
        NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.SwitchboardCommands.register(e.getDispatcher()));
        NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.story.StoryCommands.register(e.getDispatcher()));
        NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.story.StoryDebug.register(e.getDispatcher()));
        NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.persona.PersonaCommands.register(e.getDispatcher()));
        NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.politics.order.OrderCommands.register(e.getDispatcher()));
        NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.ritual.RitualCommands.register(e.getDispatcher()));
        NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.pet.PetCommands.register(e.getDispatcher()));
        NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.visitor.VisitorCommands.register(e.getDispatcher()));
        NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.journey.TravelCommands.register(e.getDispatcher()));
        NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.contract.ContractCommands.register(e.getDispatcher()));
        NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.WorksiteCommands.register(
                                e.getDispatcher(), e.getBuildContext()));
        NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.TownsteadQueryCommands.register(
                                e.getDispatcher(), e.getBuildContext()));
        NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.NamingCommands.register(
                                e.getDispatcher(), e.getBuildContext()));
        NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.FoundingCommands.register(
                                e.getDispatcher(), e.getBuildContext()));
        NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.MemoryDiagnosticsCommands.register(
                                e.getDispatcher(), e.getBuildContext()));
        NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.AttachmentDoctorCommand.register(
                                e.getDispatcher(), e.getBuildContext()));
        NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.GeneGrantCommand.register(e.getDispatcher()));
        NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.BodyCommand.register(e.getDispatcher()));
        NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.BenchLinkCommand.register(e.getDispatcher()));
        NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.CompatCommands.register(e.getDispatcher()));
        NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.RootCommand.register(e.getDispatcher()));
        NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.PowersDiagnosticCommand.register(e.getDispatcher()));
        NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.RoomOwnershipPreviewCommand.register(
                                e.getDispatcher()));
        NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.HomesCommand.register(e.getDispatcher()));
        NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.GlideDiagnosticCommand.register(e.getDispatcher()));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                com.aetherianartificer.townstead.commands.BodySizeDiagnosticCommand.register(e.getDispatcher()));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                com.aetherianartificer.townstead.commands.RootIconsCommand.register(e.getDispatcher()));
        NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.root.port.OriginsPortCommand.register(
                                e.getDispatcher(), e.getBuildContext()));
        NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.pheno.lang.command.PhenoCommand.register(
                                e.getDispatcher(), e.getBuildContext()));
        NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.chronicle.command.ChronicleCommand.register(
                                e.getDispatcher(), e.getBuildContext()));
        NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.profession.career.CareerCommand.register(
                                e.getDispatcher(), e.getBuildContext()));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.tick.PlayerTickEvent.Post e) -> {
            if (e.getEntity() instanceof ServerPlayer sp) {
                com.aetherianartificer.townstead.replace.WildPlates.tick(sp);
                com.aetherianartificer.townstead.quest.QuestGivers.tick(sp);
                com.aetherianartificer.townstead.rest.RestEvents.tick(sp);
                com.aetherianartificer.townstead.root.ability.GeneAbilityTicker.tick(sp);
                com.aetherianartificer.townstead.root.attribute.GeneAttributeApplier.tick(sp);
                com.aetherianartificer.townstead.root.ability.ResourceValues.tick(sp);
                com.aetherianartificer.townstead.root.attachment.BodyValues.tick(sp);
                com.aetherianartificer.townstead.root.collection.CollectionValues.tick(sp);
                com.aetherianartificer.townstead.pheno.state.EntityStates.tick(sp);
                com.aetherianartificer.townstead.compat.vampirism.VampirismActionAssignables.watch(sp);
                com.aetherianartificer.townstead.root.ability.ActiveAbilities.watchModes(sp);
                com.aetherianartificer.townstead.compat.vampirism.VampirismTasks.watch(sp);
                com.aetherianartificer.townstead.temperature.ClimateImmunity.tick(sp);
                com.aetherianartificer.townstead.root.ability.ResourceValues.syncTo(sp);
                com.aetherianartificer.townstead.root.fx.RootOverlays.syncTo(sp);
                com.aetherianartificer.townstead.temperature.PlayerThermal.tick(sp);
                com.aetherianartificer.townstead.compat.thirst.PlayerThirstSuppression.tick(sp);
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent e) -> {
            if (com.aetherianartificer.townstead.downed.DownedService.blocksDamage(e.getEntity(), e.getSource())
                    || com.aetherianartificer.townstead.rebirth.DestinyShield.blocksDamage(e.getEntity(), e.getSource())) {
                e.setCanceled(true);
                return;
            }
            float modified = com.aetherianartificer.townstead.root.damage.GeneDamageHandler.modify(
                    e.getEntity(), e.getSource(), e.getAmount());
            modified = com.aetherianartificer.townstead.ritual.Blessings.modify(e.getEntity(), e.getSource(), modified);
            modified = com.aetherianartificer.townstead.compat.vampirism.Toying.modify(e.getEntity(), e.getSource(), modified);
            if (modified <= 0f) e.setCanceled(true);
            else e.setAmount(modified);
            com.aetherianartificer.townstead.root.trigger.GeneTriggers.onDamage(
                    e.getEntity(), e.getSource(), e.getAmount());
            if (modified > 0f && e.getEntity().level() instanceof net.minecraft.server.level.ServerLevel level) {
                com.aetherianartificer.townstead.reaction.ReactionDispatcher.onDamage(
                        level, e.getEntity(), e.getSource(), modified);
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable e) -> {
            if (com.aetherianartificer.townstead.temperature.HearthAirRule.blocks(e.getEffectInstance().getEffect().value())) {
                e.setResult(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract e) -> {
            if (!e.getLevel().isClientSide() && e.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND
                    && e.getTarget() instanceof net.minecraft.world.entity.Mob mob && e.getEntity() instanceof ServerPlayer sp
                    && com.aetherianartificer.townstead.replace.CostumeHearts.gift(sp, mob)) {
                e.setCanceled(true);
                e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e) -> {
            if (com.aetherianartificer.townstead.compat.ModCompat.isLoaded("vampirism"))
                com.aetherianartificer.townstead.compat.vampirism.ConvertedVillagers.onJoin(e.getEntity());
        });
        // After the Werewolves mod's own join handler, which marks villagers in its towns.
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, (net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e) -> {
            if (com.aetherianartificer.townstead.compat.ModCompat.isLoaded("werewolves"))
                com.aetherianartificer.townstead.compat.werewolves.WerewolfVillagers.clearForeignMark(e.getEntity());
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.TagsUpdatedEvent e) -> {
            if (e.getUpdateCause() == net.neoforged.neoforge.event.TagsUpdatedEvent.UpdateCause.SERVER_DATA_LOAD) {
                com.aetherianartificer.townstead.rest.HomePoints.refresh();
                com.aetherianartificer.townstead.compat.mca.BulkBuildingBlocks.clear();
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.ChunkEvent.Load e) -> {
            if (e.getLevel() instanceof net.minecraft.server.level.ServerLevel level
                    && e.getChunk() instanceof net.minecraft.world.level.chunk.LevelChunk chunk)
                level.getServer().execute(() -> {
                    com.aetherianartificer.townstead.rest.HomePoints.onChunkLoad(level, chunk);
                    com.aetherianartificer.townstead.compat.butchery.OrphanedCarcassBleeds.onChunkLoad(chunk);
                });
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.EntityMountEvent e) -> {
            if (e.isMounting() && !com.aetherianartificer.townstead.pheno.state.StateForms.canRide(e.getEntityMounting())) {
                e.setCanceled(true);
            }
        });
        // A prop in a villager's hand is a display copy of something already counted; it never drops.
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingDropsEvent e) -> {
            if (e.getEntity() instanceof net.conczin.mca.entity.VillagerEntityMCA) {
                e.getDrops().removeIf(drop -> com.aetherianartificer.townstead.villager.HandProps.isProp(drop.getItem()));
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingDeathEvent e) -> {
            if (com.aetherianartificer.townstead.villager.DeathGuard.survives(e.getEntity(), e.getSource())) {
                e.setCanceled(true);
                return;
            }
            com.aetherianartificer.townstead.persona.PersonaService.onDeath(e.getEntity());
            com.aetherianartificer.townstead.compat.vampirism.Thralls.onDeath(e.getEntity());
            com.aetherianartificer.townstead.root.trigger.GeneTriggers.onDeath(e.getEntity(), e.getSource());
            if (e.getEntity() instanceof ServerPlayer deadPlayer) com.aetherianartificer.townstead.compat.mcadescendants.DescendantsBridge.rememberDeath(deadPlayer, e.getSource());
            com.aetherianartificer.townstead.root.loot.DeathLoot.onDeath(e.getEntity());
            com.aetherianartificer.townstead.replace.MobReplacer.onDeath(e.getEntity(), e.getSource());
            com.aetherianartificer.townstead.compat.vampirism.VampireChronicles.onDeath(e.getEntity(), e.getSource());
            com.aetherianartificer.townstead.contract.KillCounts.onDeath(e.getEntity(), e.getSource());
            com.aetherianartificer.townstead.compat.wholecloth.WholeClothDrops.onDeath(e.getEntity(), e.getSource());
            if (!(e.getEntity() instanceof net.minecraft.world.entity.player.Player)) {
                com.aetherianartificer.townstead.profession.skill.LearnedSkills.clear(e.getEntity().getUUID());
                com.aetherianartificer.townstead.root.collection.CollectionValues.onDeath(e.getEntity());
                if (e.getEntity() instanceof net.conczin.mca.entity.VillagerEntityMCA) {
                    com.aetherianartificer.townstead.chronicle.emit.ChronicleTaps.death(e.getEntity(), e.getSource());
                }
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Start e) -> {
            com.aetherianartificer.townstead.root.Overfeed.onUseStart(e.getEntity());
            if (com.aetherianartificer.townstead.root.prevent.Prevents.prevents(e.getEntity(),
                    com.aetherianartificer.townstead.root.gene.types.PreventGeneType.What.ITEM_USE, e.getItem())) {
                e.setCanceled(true);
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.EntityEvent.Size e) -> {
            net.minecraft.world.entity.EntityDimensions d =
                    com.aetherianartificer.townstead.root.rig.RigHitboxes.dimensionsFor(e.getEntity(), e.getPose());
            if (d != null) e.setNewSize(d);
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent e) -> {
            if (e.getProblem() == null && com.aetherianartificer.townstead.root.prevent.Prevents.prevents(e.getEntity(),
                    com.aetherianartificer.townstead.root.gene.types.PreventGeneType.What.SLEEP)) {
                e.setProblem(net.minecraft.world.entity.player.Player.BedSleepingProblem.OTHER_PROBLEM);
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent e) -> {
            if (com.aetherianartificer.townstead.downed.DownedService.blocksTarget(e.getNewAboutToBeSetTarget())
                    || com.aetherianartificer.townstead.root.mobsignore.MobsIgnore.shouldIgnore(
                    e.getEntity(), e.getNewAboutToBeSetTarget())
                    || com.aetherianartificer.townstead.root.disposition.Dispositions.areFriendly(
                            e.getEntity(), e.getNewAboutToBeSetTarget())
                    || com.aetherianartificer.townstead.block.haze.HazeConcealment.conceals(
                            e.getEntity(), e.getNewAboutToBeSetTarget())) {
                e.setCanceled(true);
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.PlayLevelSoundEvent.AtEntity e) -> {
            if (e.getEntity() instanceof net.minecraft.world.entity.LivingEntity le && e.getSound() != null
                    && com.aetherianartificer.townstead.root.sound.PreventSounds.shouldPrevent(le,
                            e.getSound().unwrapKey().map(net.minecraft.resources.ResourceKey::location).orElse(null))) {
                e.setCanceled(true);
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingFallEvent e) ->
                com.aetherianartificer.townstead.root.trigger.GeneTriggers.onLand(e.getEntity()));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent e) -> {
            var verdict = com.aetherianartificer.townstead.rest.PlayerRest.canSleep(e.getEntity(), e.getPos(), e.getState());
            switch (verdict) {
                case ALLOW -> e.setProblem(null);
                case NOT_NOW, NOT_YOURS, PREVENTED -> e.setProblem(net.minecraft.world.entity.player.Player.BedSleepingProblem.OTHER_PROBLEM);
                default -> {}
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.CanContinueSleepingEvent e) -> {
            if (e.getEntity() instanceof net.minecraft.world.entity.player.Player player) {
                Boolean keep = com.aetherianartificer.townstead.rest.PlayerRest.canKeepSleeping(player);
                if (keep != null) e.setContinueSleeping(keep);
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerSetSpawnEvent e) -> {
            if (com.aetherianartificer.townstead.rest.PlayerRest.blocksSpawn(e.getEntity(), e.getNewSpawn(), e.isForced()))
                e.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingEvent.LivingJumpEvent e) -> {
            com.aetherianartificer.townstead.root.trigger.GeneTriggers.onJump(e.getEntity());
            com.aetherianartificer.townstead.root.hook.PhenoHooks.jump(e.getEntity());
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent e) ->
                com.aetherianartificer.townstead.root.trigger.GeneTriggers.onEnterDimension(e.getEntity(), e.getFrom()));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Finish e) ->
                com.aetherianartificer.townstead.root.trigger.GeneTriggers.onItemUse(e.getEntity(), e.getItem()));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Finish e) ->
                com.aetherianartificer.townstead.root.Overfeed.onUseFinish(e.getEntity(), e.getItem()));
        // Players are never stopped from eating sapient flesh, but the chronicle records it.
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Finish e) ->
                com.aetherianartificer.townstead.hunger.CannibalismPolicy.onFinishItem(e.getEntity(), e.getItem()));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.EntityStruckByLightningEvent e) -> {
            if (e.getEntity() instanceof net.minecraft.world.entity.LivingEntity living) {
                com.aetherianartificer.townstead.root.trigger.GeneTriggers.onStruckByLightning(living);
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent e) ->
                com.aetherianartificer.townstead.root.trigger.GeneTriggers.onEquip(e.getEntity()));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent e) -> {
            float scaled = com.aetherianartificer.townstead.root.hook.PhenoHooks.knockback(e.getEntity(), e.getStrength());
            if (scaled <= 0f) e.setCanceled(true);
            else e.setStrength(scaled);
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.AttackEntityEvent e) ->
                com.aetherianartificer.townstead.pheno.event.AttackCharge.record(e.getEntity()));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.ItemCraftedEvent e) ->
                com.aetherianartificer.townstead.root.trigger.GeneTriggers.onCraft(e.getEntity(), e.getCrafting()));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingHealEvent e) -> {
            if (com.aetherianartificer.townstead.root.NaturalRegen.isSuppressed(e.getEntity())) {
                e.setCanceled(true);
                return;
            }
            float scaled = com.aetherianartificer.townstead.root.hook.PhenoHooks.heal(e.getEntity(), e.getAmount());
            if (scaled <= 0f) e.setCanceled(true);
            else e.setAmount(scaled);
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.BreakSpeed e) ->
                e.setNewSpeed(com.aetherianartificer.townstead.root.harvest.InnateTool.breakSpeed(e.getEntity(), e.getState(),
                        com.aetherianartificer.townstead.root.ability.GeneAbilityTicker.aerialBreakSpeed(e.getEntity(),
                                com.aetherianartificer.townstead.root.hook.PhenoHooks.breakSpeed(e.getEntity(), e.getNewSpeed())))));
        NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.entity.player.PlayerEvent.ItemSmeltedEvent e) ->
                com.aetherianartificer.townstead.profession.career.PlayerWorkHooks.onSmelted(
                        e.getEntity(), e.getSmelting()));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.HarvestCheck e) -> {
            if (!e.canHarvest() && (com.aetherianartificer.townstead.root.harvest.ModifyHarvest.allows(
                    e.getEntity(), e.getTargetBlock())
                    || com.aetherianartificer.townstead.root.harvest.InnateTool.allowsHarvest(
                            e.getEntity(), e.getTargetBlock()))) {
                e.setCanHarvest(true);
            }
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerXpEvent.XpChange e) ->
                e.setAmount(com.aetherianartificer.townstead.root.hook.PhenoHooks.xpGain(e.getEntity(), e.getAmount())));
        townstead$registerEmotePlaybackClear();
        registerDialogueConditions();
        LOGGER.info("Townstead loaded");
    }

    private static void townstead$registerEmotePlaybackClear() {
        try {
            townstead$requireClient();
            NeoForge.EVENT_BUS.addListener(
                    (net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut e) -> {
                        TemperatureClientStore.clear();
                        com.aetherianartificer.townstead.client.animation.emote.EmotePlaybackRegistry.clear();
                        com.aetherianartificer.townstead.client.root.RootClientStore.clear();
                        com.aetherianartificer.townstead.naming.NameClientStore.clear();
                        if (net.minecraft.client.Minecraft.getInstance().getSingleplayerServer() == null) com.aetherianartificer.townstead.switchboard.Switchboard.clear();
                        com.aetherianartificer.townstead.client.root.ResourceClientStore.clear();
                        com.aetherianartificer.townstead.client.root.OverlayClientStore.clear();
                com.aetherianartificer.townstead.client.root.ClientAbilityLoadout.clear();
                com.aetherianartificer.townstead.client.gui.quest.adapter.VampirismTaskProvider.clear();
                com.aetherianartificer.townstead.client.input.SyntheticKey.clear();
                        com.aetherianartificer.townstead.client.attachment.AttachmentClient.clear();
                    });
        } catch (Exception ignored) {
            // Dedicated server: no client-side playback registry to clear.
        }
    }

    //?} else if forge {
    /*public Townstead() {
        com.aetherianartificer.townstead.compat.mess.MessBridge.init();
        com.aetherianartificer.townstead.root.LifeStageResolver.setSeniorsAllowed(TownsteadConfig::areSeniorsEnabled);
        com.aetherianartificer.townstead.compat.mca.McaBuildGuard.verify();
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(com.aetherianartificer.townstead.profession.ScannedProfessions::onRegister);
        BLOCKS.register(modBus);
        com.aetherianartificer.townstead.fatigue.SleepParticles.TYPES.register(modBus);
        com.aetherianartificer.townstead.block.haze.HazeParticles.TYPES.register(modBus);
        com.aetherianartificer.townstead.pheno.particle.DataParticleTypes.TYPES.register(modBus);
        com.aetherianartificer.townstead.culture.VillageProcessors.TYPES.register(modBus);
        com.aetherianartificer.townstead.culture.VillagePieceTypes.TYPES.register(modBus);
        ITEMS.register(modBus);
        MOB_EFFECTS.register(modBus);
        POTIONS.register(modBus);
        BLOCK_ENTITY_TYPES.register(modBus);
        ENTITY_TYPES.register(modBus);
        MENU_TYPES.register(modBus);
        CREATIVE_MODE_TABS.register(modBus);
        if (ModCompat.isLoaded("legendarysurvivaloverhaul")) {
            RECIPE_SERIALIZERS.register("purification_campfire", () -> PurificationCampfireRecipe.Serializer.INSTANCE);
        }
        if (ModCompat.isLoaded("toughasnails")) {
            RECIPE_SERIALIZERS.register("tan_water_purification", () -> com.aetherianartificer.townstead.compat.thirst.TanWaterPurificationRecipe.Serializer.INSTANCE);
        }
        if (ModCompat.isLoaded("thirstwastaken2")) {
            RECIPE_SERIALIZERS.register("twt2_water_purification", () -> com.aetherianartificer.townstead.compat.thirst.Twt2WaterPurificationRecipe.Serializer.INSTANCE);
        }
        RECIPE_SERIALIZERS.register("blueprint", () -> com.aetherianartificer.townstead.item.BlueprintRecipe.Serializer.INSTANCE);
        RECIPE_SERIALIZERS.register(modBus);
        ModContainer modContainer = net.minecraftforge.fml.ModLoadingContext.get().getActiveContainer();
        modContainer.addConfig(new net.minecraftforge.fml.config.ModConfig(ModConfig.Type.SERVER, TownsteadConfig.SERVER_SPEC, modContainer));
        townstead$registerClientConfigScreen(modContainer);
        TownsteadNetwork.register();
        townstead$registerKeybinds(modBus);
        townstead$registerHudOverlays(modBus);
        townstead$registerClientTooltipFactory(modBus);
        townstead$registerScarfColor(modBus);
        townstead$registerMenuScreens(modBus);
        townstead$registerAnimationReloadListener(modBus);
        // Live keybind detail for mods that own their bindings. No-ops when absent.
        if (net.minecraftforge.fml.loading.FMLEnvironment.dist == net.minecraftforge.api.distmarker.Dist.CLIENT) {
            com.aetherianartificer.townstead.compat.ironsspells.IronsQuickCast.register();
            com.aetherianartificer.townstead.client.devlink.BenchLinkClient.init();
        }
        townstead$registerBlockEntityRenderers(modBus);
        modBus.addListener(this::onCommonSetup);
        modBus.addListener(this::addPackFinders);
        MinecraftForge.EVENT_BUS.addListener(this::onStartTracking);
        com.aetherianartificer.townstead.assign.Assignables.register(
                new com.aetherianartificer.townstead.assign.AbilityAssignableProvider());
        com.aetherianartificer.townstead.assign.Assignables.register(WHEEL_ACTIONS);
        com.aetherianartificer.townstead.assign.Assignables.register(
                new com.aetherianartificer.townstead.compat.vampirism.VampirismActionAssignables());
        com.aetherianartificer.townstead.assign.Assignables.register(
                new com.aetherianartificer.townstead.compat.vampirism.VampirismMinionAssignables());
        com.aetherianartificer.townstead.assign.Assignables.register(
                new com.aetherianartificer.townstead.compat.vampirism.VampirismAmmoAssignables());
        MinecraftForge.EVENT_BUS.addListener(this::addReloadListeners);
        com.aetherianartificer.townstead.story.StoryService.init();
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.entity.living.LivingConversionEvent.Post e) ->
                        com.aetherianartificer.townstead.chronicle.emit.CureWatcher.onConverted(
                                e.getEntity(), e.getOutcome()));
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.VanillaGameEvent e) ->
                com.aetherianartificer.townstead.chronicle.emit.GameEventTap.onGameEvent(
                        e.getLevel(),
                        net.minecraft.core.registries.BuiltInRegistries.GAME_EVENT
                                .getKey(e.getVanillaEvent()),
                        e.getEventPosition(), e.getCause()));
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.level.ChunkEvent.Load e) -> {
            if (e.getLevel() instanceof ServerLevel serverLevel) {
                com.aetherianartificer.townstead.politics.founding.CultureVillageFounding.onChunkLoad(serverLevel, e.getChunk());
            }
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.TickEvent.ServerTickEvent e) -> {
            if (e.phase == net.minecraftforge.event.TickEvent.Phase.END) {
                com.aetherianartificer.townstead.temperature.RoomHeat.tick(e.getServer());
                com.aetherianartificer.townstead.compat.temperature.ColdSweatTemperatureBridge.INSTANCE.drainOverriddenFuel(e.getServer());
                com.aetherianartificer.townstead.politics.founding.CultureVillageFounding.tick(e.getServer());
                com.aetherianartificer.townstead.root.capability.ModifierAuraSource.tick(e.getServer());
            com.aetherianartificer.townstead.pheno.seek.Seeks.tick(e.getServer());
            com.aetherianartificer.townstead.politics.charter.CharterMemberships.tick(e.getServer());
            com.aetherianartificer.townstead.compat.vampirism.VampireTotemWatch.tick(e.getServer());
            com.aetherianartificer.townstead.hunger.FishermanWorkTask.sweepUntendedHooks(e.getServer());
            com.aetherianartificer.townstead.ritual.RitualService.tick(e.getServer());
            com.aetherianartificer.townstead.politics.order.Recruiting.tick(e.getServer());
            com.aetherianartificer.townstead.journey.Journeys.tick(e.getServer());
            com.aetherianartificer.townstead.journey.Companions.tick(e.getServer());
            com.aetherianartificer.townstead.journey.Rounds.tick(e.getServer());
            com.aetherianartificer.townstead.contract.Contracts.tick(e.getServer());
            com.aetherianartificer.townstead.livery.LiverySync.tick(e.getServer());
            com.aetherianartificer.townstead.rebirth.Rebirth.tick(e.getServer());
            com.aetherianartificer.townstead.naming.PlayerNames.tick(e.getServer());
            com.aetherianartificer.townstead.compat.mcadescendants.DescendantsBridge.tick(e.getServer());
                com.aetherianartificer.townstead.compat.mca.McaBuildingDiscovery.tick(e.getServer());
                com.aetherianartificer.townstead.recognition.EnclosureWatcher.tick(e.getServer());
                townstead$profile("server.village_startup_seed", () ->
                        com.aetherianartificer.townstead.village.VillageStartupSeedScheduler.tick(e.getServer()));
                townstead$profile("server.village_spirit_query", () ->
                        com.aetherianartificer.townstead.spirit.VillageSpiritQueryScheduler.tick(e.getServer()));
                townstead$profile("server.world_calendar", () ->
                        com.aetherianartificer.townstead.calendar.WorldCalendarTicker.tick(e.getServer()));
                townstead$profile("server.memory_lifecycle", () ->
                        com.aetherianartificer.townstead.memory.TownsteadMemoryLifecycle.tick(e.getServer()));
                townstead$profile("server.chronicle_pregen", () ->
                        com.aetherianartificer.townstead.chronicle.pregen.PregenScheduler.tick(e.getServer()));
                com.aetherianartificer.townstead.chronicle.emit.FireWatcher.tick(e.getServer());
                com.aetherianartificer.townstead.pheno.action.ActionScheduler.tick(e.getServer());
            com.aetherianartificer.townstead.dialogue.conversation.ConversationEngine.tick(e.getServer());
            com.aetherianartificer.townstead.story.StoryService.tick(e.getServer());
            com.aetherianartificer.townstead.persona.PersonaService.tick(e.getServer());
            com.aetherianartificer.townstead.downed.DownedService.tick(e.getServer());
                com.aetherianartificer.townstead.pheno.field.CloudManager.tick(e.getServer());
                com.aetherianartificer.townstead.work.order.OrdersWatchers.tick(e.getServer());
                com.aetherianartificer.townstead.work.job.ManagedRequirementLeases.tick(e.getServer());
                com.aetherianartificer.townstead.building.pin.BuildingPinService.tick(e.getServer());
                com.aetherianartificer.townstead.politics.seat.SeatService.tick(e.getServer());
                com.aetherianartificer.townstead.api.impl.v1.PoliticalEvents.flush(e.getServer());
            }
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.EntityJoinLevelEvent e) -> {
            if (e.getLevel() instanceof net.minecraft.server.level.ServerLevel sl) {
                com.aetherianartificer.townstead.calendar.AgeableCatchup.onEntityJoin(e.getEntity(), sl.getServer());
                com.aetherianartificer.townstead.downed.DownedService.onJoin(e.getEntity());
                com.aetherianartificer.townstead.hunger.VillagerConsumptionManager.onJoin(e.getEntity());
                com.aetherianartificer.townstead.pheno.combat.Minions.onJoin(e.getEntity());
                com.aetherianartificer.townstead.pet.VillagerPets.onJoin(e.getEntity());
                com.aetherianartificer.townstead.journey.Companions.onJoin(e.getEntity());
                com.aetherianartificer.townstead.journey.Journeys.onJoin(e.getEntity());
                com.aetherianartificer.townstead.compat.mess.MessBridge.dressForBathing(e.getEntity());
                if (e.getEntity() instanceof VillagerEntityMCA villager
                        && !com.aetherianartificer.townstead.villager.ZombifiedVillagers.curing(sl)) {
                    com.aetherianartificer.townstead.villager.VillagerArrival.settle(sl, villager);
                }
            }
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent e) -> {
            if (!com.aetherianartificer.townstead.item.ScarfEquip.enforce(e.getEntity(), e.getSlot(), e.getTo())) {
                com.aetherianartificer.townstead.root.rig.RigEquipment.enforce(e.getEntity(), e.getSlot(), e.getTo());
            }
        });
        if (com.aetherianartificer.townstead.compat.ModCompat.isLoaded("curios")) {
            MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.TickEvent.PlayerTickEvent e) -> {
                if (e.phase == net.minecraftforge.event.TickEvent.Phase.END && e.player.tickCount % 20 == 0) {
                    com.aetherianartificer.townstead.item.ScarfEquip.enforceCurios(e.player);
                }
            });
        }
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.player.PlayerInteractEvent.EntityInteract e) -> {
            if (com.aetherianartificer.townstead.downed.DownedService.helpUp(e.getEntity(), e.getTarget())) {
                e.setCanceled(true);
                e.setCancellationResult(net.minecraft.world.InteractionResult.sidedSuccess(e.getLevel().isClientSide));
            }
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.player.PlayerInteractEvent.EntityInteract e) -> {
            if (e.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND
                    && e.getEntity() instanceof ServerPlayer curer
                    && e.getTarget() instanceof net.minecraft.world.entity.Mob mob
                    && com.aetherianartificer.townstead.replace.WildCostume.has(mob)
                    && com.aetherianartificer.townstead.compat.vampirism.VampireVillagers.tryCureWild(mob, curer, e.getItemStack())) {
                e.setCanceled(true);
                e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
            }
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.player.PlayerInteractEvent.EntityInteract e) -> {
            if (e.getEntity() instanceof ServerPlayer curer
                    && e.getTarget() instanceof net.minecraft.world.entity.Mob mob
                    && com.aetherianartificer.townstead.villager.ZombifiedVillagers.tryCureDrowned(mob, curer, e.getHand())) {
                e.setCanceled(true);
                e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
            }
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.player.PlayerInteractEvent.EntityInteract e) -> {
            if (e.getTarget() instanceof VillagerEntityMCA villager
                    && com.aetherianartificer.townstead.compat.vampirism.VampireVillagers.isGarlicInjection(e.getItemStack())) {
                e.setCanceled(true);
                e.setCancellationResult(net.minecraft.world.InteractionResult.sidedSuccess(villager.level().isClientSide));
                if (e.getEntity() instanceof ServerPlayer injector) {
                    com.aetherianartificer.townstead.compat.vampirism.VampireVillagers.tryInjectCure(villager, injector, e.getItemStack());
                }
                return;
            }
            if (e.getTarget() instanceof VillagerEntityMCA villager
                    && e.getItemStack().getItem() instanceof com.aetherianartificer.townstead.item.ScarfItem) {
                e.setCanceled(true);
                e.setCancellationResult(net.minecraft.world.InteractionResult.sidedSuccess(villager.level().isClientSide));
                com.aetherianartificer.townstead.item.ScarfEquip.tryEquip(e.getEntity(), villager, e.getItemStack());
                return;
            }
            if (e.getTarget() instanceof VillagerEntityMCA villager
                    && com.aetherianartificer.townstead.item.VillagerPotionFeeding.isFeedable(e.getItemStack())) {
                e.setCanceled(true);
                e.setCancellationResult(net.minecraft.world.InteractionResult.sidedSuccess(villager.level().isClientSide));
                if (!villager.level().isClientSide) {
                    com.aetherianartificer.townstead.item.VillagerPotionFeeding.feed(
                            e.getEntity(), villager, e.getItemStack(), e.getHand());
                }
            }
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock e) -> {
            if (e.getLevel().isClientSide) {
                // The server opens the Charter from the same use; this keeps the held item from acting first.
                if (e.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND
                        && com.aetherianartificer.townstead.switchboard.Systems.on(com.aetherianartificer.townstead.switchboard.Systems.POLITICS)
                        && com.aetherianartificer.townstead.politics.charter.CharterBellService.claimsUse(e.getLevel(), e.getPos())) {
                    e.setCanceled(true);
                    e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
                }
                return;
            }
            if (!(e.getEntity() instanceof net.minecraft.server.level.ServerPlayer player)) return;
            if (com.aetherianartificer.townstead.politics.charter.CharterBellService
                    .onUse(player, e.getPos(), e.getHand(), e.getFace(),
                            e.getHitVec().getLocation().y - e.getPos().getY())) {
                e.setCanceled(true);
                e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
                return;
            }
            com.aetherianartificer.townstead.profession.career.PlayerWorkHooks
                    .onDataDrivenBlockInteraction(player, e.getPos(), e.getItemStack());
            com.aetherianartificer.townstead.profession.career.PlayerFarmingEvents.onRightClickWithBucket(
                    player, (net.minecraft.server.level.ServerLevel) e.getLevel(), e.getPos(), e.getFace(), e.getItemStack());
            if (!e.getItemStack().isEmpty()) return;
            if (com.aetherianartificer.townstead.chronicle.net.ChronicleArchiveAccess
                    .tryOpenBuilding(player, e.getPos())) {
                e.setCanceled(true);
                e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
            }
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickItem e) -> {
            if (e.getLevel().isClientSide) return;
            if (com.aetherianartificer.townstead.root.Edibles.tryEat(e.getEntity(), e.getItemStack(), e.getHand())) {
                e.setCanceled(true);
                e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
            } else if (com.aetherianartificer.townstead.hunger.diet.Diets.refusesNativeFood(e.getEntity(), e.getItemStack())) {
                e.setCanceled(true);
                e.setCancellationResult(net.minecraft.world.InteractionResult.FAIL);
            }
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.server.ServerStartingEvent e) ->
                { com.aetherianartificer.townstead.switchboard.SwitchboardServer.onServerStarting(e.getServer());
                  com.aetherianartificer.townstead.rebirth.PlayerLives.onServerStarting(e.getServer()); });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.server.ServerStoppedEvent e) ->
                { com.aetherianartificer.townstead.switchboard.SwitchboardServer.onServerStopping();
                  com.aetherianartificer.townstead.rebirth.PlayerLives.onServerStopping(); });
        // Bench Link never outlives the world it serves.
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.server.ServerStoppingEvent e) ->
                com.aetherianartificer.townstead.devlink.BenchLink.stop());
        // The Bench Link picks its preview subject before an MCA villager opens its own menu.
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.player.PlayerInteractEvent.EntityInteract e) -> {
            if (com.aetherianartificer.townstead.devlink.BenchLinkItem.onInteract(e.getEntity(), e.getTarget(), e.getHand())) {
                e.setCanceled(true);
                e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
            }
        });
        // A reborn player goes by the name of their current life in chat, death messages and nameplates.
        MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.LOWEST, (PlayerEvent.NameFormat e) ->
                e.setDisplayname(com.aetherianartificer.townstead.naming.PlayerNames.displayName(e.getEntity(), e.getDisplayname())));
        MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.LOWEST, (PlayerEvent.TabListNameFormat e) -> {
            if (com.aetherianartificer.townstead.naming.PlayerNames.composedInTabList(e.getEntity())) e.setDisplayName(e.getEntity().getDisplayName());
        });
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerRespawnEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer sp) com.aetherianartificer.townstead.rebirth.Rebirth.onRespawn(sp, e.isEndConquered());
        });
        // Vanilla unlocks recipes through advancements; keep gated ones out of the book.
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.player.AdvancementEvent.AdvancementEarnEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer sp) com.aetherianartificer.townstead.switchboard.RecipeGates.sync(sp);
        });
        // Blocks and items of a switched-off system cannot be placed or used.
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.level.BlockEvent.EntityPlaceEvent e) -> {
            if (!com.aetherianartificer.townstead.switchboard.ContentGates.enabled(e.getPlacedBlock().getBlock())) e.setCanceled(true);
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock e) -> {
            if (!com.aetherianartificer.townstead.switchboard.ContentGates.enabled(e.getLevel().getBlockState(e.getPos()).getBlock())
                    || !com.aetherianartificer.townstead.switchboard.ContentGates.enabled(e.getItemStack())) e.setCanceled(true);
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickItem e) -> {
            if (!com.aetherianartificer.townstead.switchboard.ContentGates.enabled(e.getItemStack())) e.setCanceled(true);
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.server.ServerStartedEvent e) ->
                townstead$seedBuildingRecognition(e.getServer()));
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.server.ServerStartedEvent e) ->
                com.aetherianartificer.townstead.replace.CostumeFamilyPrune.run(e.getServer()));
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.server.ServerStartedEvent e) ->
                com.aetherianartificer.townstead.politics.charter.CharterBellPoiCompat.extendForge());
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.server.ServerStartedEvent e) ->
                com.aetherianartificer.townstead.compat.farming.TfcComposterPoiCompat.extendForge());
        // Before any level loads, so job blocks already standing in spawn chunks are indexed.
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.server.ServerAboutToStartEvent e) ->
                com.aetherianartificer.townstead.profession.ScannedProfessions.extendPoiTypesForge());
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.server.ServerStartedEvent e) ->
                com.aetherianartificer.townstead.compat.temperature.ToughAsNailsTemperatureBridge.INSTANCE.isActive());
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.server.ServerStartedEvent e) ->
                com.aetherianartificer.townstead.compat.thirst.ThirstWasTaken2Climate.install());
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.server.ServerStartedEvent e) ->
                com.aetherianartificer.townstead.chronicle.Chronicles.onServerStarted(e.getServer()));
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.server.ServerStoppingEvent e) ->
                com.aetherianartificer.townstead.chronicle.Chronicles.onServerStopping(e.getServer()));
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.server.ServerStartedEvent e) -> {
                com.aetherianartificer.townstead.village.TownsteadVillageMigration.migrateServerIfNeeded(e.getServer());
                com.aetherianartificer.townstead.village.VillageSanitizer.sanitizeServer(e.getServer());
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.server.ServerStartedEvent e) ->
                ShiftTemplateRegistry.setServer(e.getServer()));
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.server.ServerStoppingEvent e) ->
                ShiftTemplateRegistry.clearServer());
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.server.ServerStartedEvent e) ->
                WeekPlanRegistry.setServer(e.getServer()));
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.server.ServerStoppingEvent e) ->
                WeekPlanRegistry.clearServer());
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.server.ServerStoppingEvent e) ->
                com.aetherianartificer.townstead.memory.TownsteadMemoryLifecycle.clearAll());
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.server.ServerStoppingEvent e) -> {
                com.aetherianartificer.townstead.pheno.action.ActionScheduler.clear();
                com.aetherianartificer.townstead.pheno.combat.Dashes.clear();
                com.aetherianartificer.townstead.pheno.combat.Casts.clear();
                com.aetherianartificer.townstead.pheno.combat.Wards.clearAll();
                com.aetherianartificer.townstead.pheno.state.TimedFlags.clearAll();
                com.aetherianartificer.townstead.ritual.RitualService.clear();
                com.aetherianartificer.townstead.hangout.HangoutEngine.clear();
                com.aetherianartificer.townstead.compat.werewolves.WerewolfVillagers.clear();
                com.aetherianartificer.townstead.pheno.reservation.Reservations.clear(e.getServer());
                com.aetherianartificer.townstead.pheno.field.CloudManager.clear();
                com.aetherianartificer.townstead.building.pin.BuildingPinService.clear();
                com.aetherianartificer.townstead.api.impl.v1.PoliticalEvents.clear();
                com.aetherianartificer.townstead.politics.seat.SeatService.clear();
        });
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer sp) {
                com.aetherianartificer.townstead.switchboard.SwitchboardServer.onLogin(sp);
                com.aetherianartificer.townstead.rebirth.Rebirth.onLogin(sp);
                com.aetherianartificer.townstead.naming.NameSyncTarget.sendCatalog(sp);
                com.aetherianartificer.townstead.naming.PlayerNames.onLogin(sp);
                com.aetherianartificer.townstead.root.ability.AbilityToggles.restore(sp);
                com.aetherianartificer.townstead.root.ability.AbilityToggles.syncTo(sp);
                com.aetherianartificer.townstead.root.ability.ActiveAbilities.syncView(sp);
                com.aetherianartificer.townstead.seal.PersonalSeals.sync(sp);
                com.aetherianartificer.townstead.livery.LiverySync.onLogin(sp);
                com.aetherianartificer.townstead.story.StoryService.onLogin(sp);
                TownsteadNetwork.sendShiftTemplateSync(sp);
                TownsteadNetwork.sendWeekPlanSync(sp);
                TownsteadNetwork.sendToPlayer(sp, townstead$calendarSync(sp));
                TownsteadNetwork.sendToPlayer(sp,
                        com.aetherianartificer.townstead.calendar.CalendarStampServer.snapshotFor(sp.serverLevel().getServer(), sp));
                TownsteadNetwork.sendToPlayer(sp,
                        com.aetherianartificer.townstead.needs.ConsumableEffectsSyncPayload.snapshot());
                com.aetherianartificer.townstead.building.pin.BuildingPinService.sync(sp);
                com.aetherianartificer.townstead.root.StartingEquipment.grant(sp);
            }
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.OnDatapackSyncEvent e) -> {
            if (e.getPlayer() != null) {
                townstead$sendRootData(e.getPlayer());
                com.aetherianartificer.townstead.naming.NameSyncTarget.sendCatalog(e.getPlayer());
                TownsteadNetwork.sendToPlayer(e.getPlayer(), townstead$calendarSync(e.getPlayer()));
                TownsteadNetwork.sendToPlayer(e.getPlayer(),
                        com.aetherianartificer.townstead.needs.ConsumableEffectsSyncPayload.snapshot());
                TownsteadNetwork.sendToPlayer(e.getPlayer(), com.aetherianartificer.townstead.block.haze.HazeKindsSyncPayload.snapshot()); TownsteadNetwork.sendToPlayer(e.getPlayer(), com.aetherianartificer.townstead.dialogue.DialogueThemesSyncPayload.snapshot()); TownsteadNetwork.sendToPlayer(e.getPlayer(), com.aetherianartificer.townstead.culture.DestinyLabelsSyncPayload.snapshot());
                TownsteadNetwork.sendToPlayer(e.getPlayer(), com.aetherianartificer.townstead.rest.RestSpotsSyncS2CPayload.snapshot());
            } else {
                e.getPlayerList().getPlayers().forEach(sp -> {
                    townstead$sendRootData(sp);
                    TownsteadNetwork.sendToPlayer(sp, townstead$calendarSync(sp));
                    TownsteadNetwork.sendToPlayer(sp,
                            com.aetherianartificer.townstead.needs.ConsumableEffectsSyncPayload.snapshot());
                    TownsteadNetwork.sendToPlayer(sp, com.aetherianartificer.townstead.block.haze.HazeKindsSyncPayload.snapshot()); TownsteadNetwork.sendToPlayer(sp, com.aetherianartificer.townstead.dialogue.DialogueThemesSyncPayload.snapshot()); TownsteadNetwork.sendToPlayer(sp, com.aetherianartificer.townstead.culture.DestinyLabelsSyncPayload.snapshot());
                    TownsteadNetwork.sendToPlayer(sp, com.aetherianartificer.townstead.rest.RestSpotsSyncS2CPayload.snapshot());
                });
                com.aetherianartificer.townstead.devlink.BenchLink.onReload();
            }
        });
        ShiftTemplateRegistry.setChangeListener(TownsteadNetwork::broadcastShiftTemplateSync);
        WeekPlanRegistry.setChangeListener(TownsteadNetwork::broadcastWeekPlanSync);
        MinecraftForge.EVENT_BUS.addListener(
                com.aetherianartificer.townstead.profession.DataDrivenTrades::onVillagerTrades);
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.Clone e) -> {
            com.aetherianartificer.townstead.root.ability.ResourceValues.onClone(
                    e.getOriginal(), e.getEntity(), e.isWasDeath());
            com.aetherianartificer.townstead.pheno.state.EntityStates.onClone(
                    e.getOriginal(), e.getEntity(), e.isWasDeath());
            com.aetherianartificer.townstead.root.ability.AbilityToggles.onClone(e.getEntity());
            if (e.isWasDeath()) com.aetherianartificer.townstead.root.KeepInventory.onClone(e.getOriginal(), e.getEntity());
        });
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> {
            ClientCapsStore.clear(e.getEntity().getUUID());
            com.aetherianartificer.townstead.root.ability.ActiveAbilities.clear(e.getEntity().getUUID());
            com.aetherianartificer.townstead.compat.vampirism.VampirismActionAssignables.forget(e.getEntity().getUUID());
            com.aetherianartificer.townstead.compat.vampirism.VampirismTasks.forget(e.getEntity().getUUID());
            com.aetherianartificer.townstead.root.RootFoundings.forget(e.getEntity().getUUID());
            com.aetherianartificer.townstead.root.ability.ResourceValues.clear(e.getEntity().getUUID());
            com.aetherianartificer.townstead.root.ability.AbilityToggles.clear(e.getEntity().getUUID());
            com.aetherianartificer.townstead.temperature.PlayerThermalOffsets.clear(e.getEntity());
            com.aetherianartificer.townstead.profession.skill.LearnedSkills.clear(e.getEntity().getUUID());
            com.aetherianartificer.townstead.profession.career.PlayerCareers.invalidate(e.getEntity().getUUID());
            if (e.getEntity() instanceof ServerPlayer storyPlayer) {
                com.aetherianartificer.townstead.story.StoryService.onLogout(storyPlayer);
                com.aetherianartificer.townstead.contract.Contracts.onLogout(storyPlayer);
            }
            if (e.getEntity() instanceof ServerPlayer sp) com.aetherianartificer.townstead.rebirth.Rebirth.onLogout(sp);
            com.aetherianartificer.townstead.chronicle.net.ChronicleArchiveAccess.clear(e.getEntity().getUUID());
            com.aetherianartificer.townstead.building.pin.BuildingPinService.logout(e.getEntity().getUUID());
        });
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.emote.EmoteCommand.register(
                                e.getDispatcher(), e.getBuildContext()));
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.SocialDebugCommand.register(
                                e.getDispatcher(), e.getBuildContext()));
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.reaction.command.ReactionCommand.register(
                                e.getDispatcher(), e.getBuildContext()));
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.BirthCommand.register(
                                e.getDispatcher(), e.getBuildContext()));
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.CalendarCommands.register(
                                e.getDispatcher(), e.getBuildContext()));
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.SwitchboardCommands.register(e.getDispatcher()));
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.story.StoryCommands.register(e.getDispatcher()));
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.story.StoryDebug.register(e.getDispatcher()));
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.persona.PersonaCommands.register(e.getDispatcher()));
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.politics.order.OrderCommands.register(e.getDispatcher()));
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.ritual.RitualCommands.register(e.getDispatcher()));
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.pet.PetCommands.register(e.getDispatcher()));
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.visitor.VisitorCommands.register(e.getDispatcher()));
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.journey.TravelCommands.register(e.getDispatcher()));
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.contract.ContractCommands.register(e.getDispatcher()));
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.WorksiteCommands.register(
                                e.getDispatcher(), e.getBuildContext()));
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.TownsteadQueryCommands.register(
                                e.getDispatcher(), e.getBuildContext()));
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.NamingCommands.register(
                                e.getDispatcher(), e.getBuildContext()));
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.FoundingCommands.register(
                                e.getDispatcher(), e.getBuildContext()));
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.MemoryDiagnosticsCommands.register(
                                e.getDispatcher(), e.getBuildContext()));
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.AttachmentDoctorCommand.register(
                                e.getDispatcher(), e.getBuildContext()));
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.GeneGrantCommand.register(e.getDispatcher()));
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.BodyCommand.register(e.getDispatcher()));
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.BenchLinkCommand.register(e.getDispatcher()));
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.CompatCommands.register(e.getDispatcher()));
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.RootCommand.register(e.getDispatcher()));
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.PowersDiagnosticCommand.register(e.getDispatcher()));
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.RoomOwnershipPreviewCommand.register(
                                e.getDispatcher()));
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.HomesCommand.register(e.getDispatcher()));
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.commands.GlideDiagnosticCommand.register(e.getDispatcher()));
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.RegisterCommandsEvent e) ->
                com.aetherianartificer.townstead.commands.BodySizeDiagnosticCommand.register(e.getDispatcher()));
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.RegisterCommandsEvent e) ->
                com.aetherianartificer.townstead.commands.RootIconsCommand.register(e.getDispatcher()));
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.root.port.OriginsPortCommand.register(
                                e.getDispatcher(), e.getBuildContext()));
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.pheno.lang.command.PhenoCommand.register(
                                e.getDispatcher(), e.getBuildContext()));
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.chronicle.command.ChronicleCommand.register(
                                e.getDispatcher(), e.getBuildContext()));
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.RegisterCommandsEvent e) ->
                        com.aetherianartificer.townstead.profession.career.CareerCommand.register(
                                e.getDispatcher(), e.getBuildContext()));
        try {
            townstead$requireClient();
            MinecraftForge.EVENT_BUS.addListener(
                    (net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut e) -> {
                        TemperatureClientStore.clear();
                        com.aetherianartificer.townstead.client.animation.emote.EmotePlaybackRegistry.clear();
                        com.aetherianartificer.townstead.client.root.RootClientStore.clear();
                        com.aetherianartificer.townstead.naming.NameClientStore.clear();
                        if (net.minecraft.client.Minecraft.getInstance().getSingleplayerServer() == null) com.aetherianartificer.townstead.switchboard.Switchboard.clear();
                        com.aetherianartificer.townstead.client.root.ResourceClientStore.clear();
                        com.aetherianartificer.townstead.client.root.OverlayClientStore.clear();
                com.aetherianartificer.townstead.client.root.ClientAbilityLoadout.clear();
                com.aetherianartificer.townstead.client.gui.quest.adapter.VampirismTaskProvider.clear();
                com.aetherianartificer.townstead.client.input.SyntheticKey.clear();
                        com.aetherianartificer.townstead.client.attachment.AttachmentClient.clear();
                    });
        } catch (Exception ignored) {
            // Dedicated server: no client-side playback registry to clear.
        }
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.TickEvent.PlayerTickEvent e) -> {
            if (e.phase == net.minecraftforge.event.TickEvent.Phase.END && e.player instanceof ServerPlayer sp) {
                com.aetherianartificer.townstead.replace.WildPlates.tick(sp);
                com.aetherianartificer.townstead.quest.QuestGivers.tick(sp);
                com.aetherianartificer.townstead.rest.RestEvents.tick(sp);
                com.aetherianartificer.townstead.root.ability.GeneAbilityTicker.tick(sp);
                com.aetherianartificer.townstead.root.attribute.GeneAttributeApplier.tick(sp);
                com.aetherianartificer.townstead.root.ability.ResourceValues.tick(sp);
                com.aetherianartificer.townstead.root.attachment.BodyValues.tick(sp);
                com.aetherianartificer.townstead.root.collection.CollectionValues.tick(sp);
                com.aetherianartificer.townstead.pheno.state.EntityStates.tick(sp);
                com.aetherianartificer.townstead.compat.vampirism.VampirismActionAssignables.watch(sp);
                com.aetherianartificer.townstead.root.ability.ActiveAbilities.watchModes(sp);
                com.aetherianartificer.townstead.compat.vampirism.VampirismTasks.watch(sp);
                com.aetherianartificer.townstead.temperature.ClimateImmunity.tick(sp);
                com.aetherianartificer.townstead.root.ability.ResourceValues.syncTo(sp);
                com.aetherianartificer.townstead.root.fx.RootOverlays.syncTo(sp);
                com.aetherianartificer.townstead.temperature.PlayerThermal.tick(sp);
                com.aetherianartificer.townstead.compat.thirst.PlayerThirstSuppression.tick(sp);
            }
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.living.LivingHurtEvent e) -> {
            if (com.aetherianartificer.townstead.downed.DownedService.blocksDamage(e.getEntity(), e.getSource())
                    || com.aetherianartificer.townstead.rebirth.DestinyShield.blocksDamage(e.getEntity(), e.getSource())) {
                e.setCanceled(true);
                return;
            }
            float modified = com.aetherianartificer.townstead.root.damage.GeneDamageHandler.modify(
                    e.getEntity(), e.getSource(), e.getAmount());
            modified = com.aetherianartificer.townstead.ritual.Blessings.modify(e.getEntity(), e.getSource(), modified);
            modified = com.aetherianartificer.townstead.compat.vampirism.Toying.modify(e.getEntity(), e.getSource(), modified);
            if (modified <= 0f) e.setCanceled(true);
            else e.setAmount(modified);
            com.aetherianartificer.townstead.root.trigger.GeneTriggers.onDamage(
                    e.getEntity(), e.getSource(), e.getAmount());
            if (modified > 0f && e.getEntity().level() instanceof net.minecraft.server.level.ServerLevel level) {
                com.aetherianartificer.townstead.reaction.ReactionDispatcher.onDamage(
                        level, e.getEntity(), e.getSource(), modified);
            }
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.living.MobEffectEvent.Applicable e) -> {
            if (com.aetherianartificer.townstead.temperature.HearthAirRule.blocks(e.getEffectInstance().getEffect())) {
                e.setResult(net.minecraftforge.eventbus.api.Event.Result.DENY);
            }
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.player.PlayerInteractEvent.EntityInteract e) -> {
            if (!e.getLevel().isClientSide() && e.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND
                    && e.getTarget() instanceof net.minecraft.world.entity.Mob mob && e.getEntity() instanceof ServerPlayer sp
                    && com.aetherianartificer.townstead.replace.CostumeHearts.gift(sp, mob)) {
                e.setCanceled(true);
                e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
            }
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.EntityJoinLevelEvent e) -> {
            if (com.aetherianartificer.townstead.compat.ModCompat.isLoaded("vampirism"))
                com.aetherianartificer.townstead.compat.vampirism.ConvertedVillagers.onJoin(e.getEntity());
        });
        // After the Werewolves mod's own join handler, which marks villagers in its towns.
        MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.LOWEST, (net.minecraftforge.event.entity.EntityJoinLevelEvent e) -> {
            if (com.aetherianartificer.townstead.compat.ModCompat.isLoaded("werewolves"))
                com.aetherianartificer.townstead.compat.werewolves.WerewolfVillagers.clearForeignMark(e.getEntity());
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.TagsUpdatedEvent e) -> {
            if (e.getUpdateCause() == net.minecraftforge.event.TagsUpdatedEvent.UpdateCause.SERVER_DATA_LOAD) {
                com.aetherianartificer.townstead.rest.HomePoints.refresh();
                com.aetherianartificer.townstead.compat.mca.BulkBuildingBlocks.clear();
            }
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.level.ChunkEvent.Load e) -> {
            if (e.getLevel() instanceof net.minecraft.server.level.ServerLevel level
                    && e.getChunk() instanceof net.minecraft.world.level.chunk.LevelChunk chunk)
                level.getServer().execute(() -> {
                    com.aetherianartificer.townstead.rest.HomePoints.onChunkLoad(level, chunk);
                    com.aetherianartificer.townstead.compat.butchery.OrphanedCarcassBleeds.onChunkLoad(chunk);
                });
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.EntityMountEvent e) -> {
            if (e.isMounting() && !com.aetherianartificer.townstead.pheno.state.StateForms.canRide(e.getEntityMounting())) {
                e.setCanceled(true);
            }
        });
        // A prop in a villager's hand is a display copy of something already counted; it never drops.
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.living.LivingDropsEvent e) -> {
            if (e.getEntity() instanceof net.conczin.mca.entity.VillagerEntityMCA) {
                e.getDrops().removeIf(drop -> com.aetherianartificer.townstead.villager.HandProps.isProp(drop.getItem()));
            }
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.living.LivingDeathEvent e) -> {
            if (com.aetherianartificer.townstead.villager.DeathGuard.survives(e.getEntity(), e.getSource())) {
                e.setCanceled(true);
                return;
            }
            com.aetherianartificer.townstead.persona.PersonaService.onDeath(e.getEntity());
            com.aetherianartificer.townstead.compat.vampirism.Thralls.onDeath(e.getEntity());
            com.aetherianartificer.townstead.root.trigger.GeneTriggers.onDeath(e.getEntity(), e.getSource());
            if (e.getEntity() instanceof ServerPlayer deadPlayer) com.aetherianartificer.townstead.compat.mcadescendants.DescendantsBridge.rememberDeath(deadPlayer, e.getSource());
            com.aetherianartificer.townstead.root.loot.DeathLoot.onDeath(e.getEntity());
            com.aetherianartificer.townstead.replace.MobReplacer.onDeath(e.getEntity(), e.getSource());
            com.aetherianartificer.townstead.compat.vampirism.VampireChronicles.onDeath(e.getEntity(), e.getSource());
            com.aetherianartificer.townstead.contract.KillCounts.onDeath(e.getEntity(), e.getSource());
            com.aetherianartificer.townstead.compat.wholecloth.WholeClothDrops.onDeath(e.getEntity(), e.getSource());
            if (!(e.getEntity() instanceof net.minecraft.world.entity.player.Player)) {
                com.aetherianartificer.townstead.profession.skill.LearnedSkills.clear(e.getEntity().getUUID());
                com.aetherianartificer.townstead.root.collection.CollectionValues.onDeath(e.getEntity());
                if (e.getEntity() instanceof net.conczin.mca.entity.VillagerEntityMCA) {
                    com.aetherianartificer.townstead.chronicle.emit.ChronicleTaps.death(e.getEntity(), e.getSource());
                }
            }
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.living.LivingEntityUseItemEvent.Start e) -> {
            com.aetherianartificer.townstead.root.Overfeed.onUseStart(e.getEntity());
            if (com.aetherianartificer.townstead.root.prevent.Prevents.prevents(e.getEntity(),
                    com.aetherianartificer.townstead.root.gene.types.PreventGeneType.What.ITEM_USE, e.getItem())) {
                e.setCanceled(true);
            }
        });
        // EntityEvent.Size is removal-deprecated on late Forge 1.20.1 with no replacement
        // on that final branch; suppression must sit on a declaration, hence the local.
        @SuppressWarnings("removal")
        java.util.function.Consumer<net.minecraftforge.event.entity.EntityEvent.Size> sizeListener = e -> {
            net.minecraft.world.entity.EntityDimensions d =
                    com.aetherianartificer.townstead.root.rig.RigHitboxes.dimensionsFor(e.getEntity(), e.getPose());
            if (d != null) {
                e.setNewSize(d);
                if (e.getEntity() instanceof net.minecraft.world.entity.LivingEntity living) {
                    e.setNewEyeHeight(com.aetherianartificer.townstead.root.rig.RigHitboxes.eyeHeightFor(living, e.getPose(), d.height));
                }
            } else if (e.getEntity() instanceof net.minecraft.world.entity.player.Player player) {
                // A rigless player keeps vanilla's box, scaled by any body scale gene (1.21 does
                // this through the scale attribute).
                float scale = com.aetherianartificer.townstead.root.rig.BodyScale.of(player);
                if (scale != 1f) {
                    e.setNewSize(e.getNewSize().scale(scale));
                    e.setNewEyeHeight(e.getNewEyeHeight() * scale);
                }
            }
        };
        MinecraftForge.EVENT_BUS.addListener(sizeListener);
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.player.PlayerSleepInBedEvent e) -> {
            if (e.getResultStatus() == null && com.aetherianartificer.townstead.root.prevent.Prevents.prevents(e.getEntity(),
                    com.aetherianartificer.townstead.root.gene.types.PreventGeneType.What.SLEEP)) {
                e.setResult(net.minecraft.world.entity.player.Player.BedSleepingProblem.OTHER_PROBLEM);
            }
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.living.LivingChangeTargetEvent e) -> {
            if (com.aetherianartificer.townstead.downed.DownedService.blocksTarget(e.getNewTarget())
                    || com.aetherianartificer.townstead.root.mobsignore.MobsIgnore.shouldIgnore(
                    e.getEntity(), e.getNewTarget())
                    || com.aetherianartificer.townstead.root.disposition.Dispositions.areFriendly(
                            e.getEntity(), e.getNewTarget())
                    || com.aetherianartificer.townstead.block.haze.HazeConcealment.conceals(
                            e.getEntity(), e.getNewTarget())) {
                e.setCanceled(true);
            }
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.PlayLevelSoundEvent.AtEntity e) -> {
            if (e.getEntity() instanceof net.minecraft.world.entity.LivingEntity le && e.getSound() != null
                    && com.aetherianartificer.townstead.root.sound.PreventSounds.shouldPrevent(le,
                            e.getSound().unwrapKey().map(net.minecraft.resources.ResourceKey::location).orElse(null))) {
                e.setCanceled(true);
            }
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.living.LivingFallEvent e) ->
                com.aetherianartificer.townstead.root.trigger.GeneTriggers.onLand(e.getEntity()));
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.player.PlayerSleepInBedEvent e) -> {
            if (!(e.getEntity() instanceof ServerPlayer player)) return;
            var verdict = com.aetherianartificer.townstead.rest.PlayerRest.canSleep(player, e.getPos(), player.level().getBlockState(e.getPos()));
            switch (verdict) {
                case NOT_NOW, NOT_YOURS, PREVENTED -> e.setResult(net.minecraft.world.entity.player.Player.BedSleepingProblem.OTHER_PROBLEM);
                default -> {}
            }
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.player.SleepingTimeCheckEvent e) -> {
            Boolean keep = com.aetherianartificer.townstead.rest.PlayerRest.canKeepSleeping(e.getEntity());
            if (keep != null) e.setResult(keep ? net.minecraftforge.eventbus.api.Event.Result.ALLOW : net.minecraftforge.eventbus.api.Event.Result.DENY);
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.player.PlayerSetSpawnEvent e) -> {
            if (com.aetherianartificer.townstead.rest.PlayerRest.blocksSpawn(e.getEntity(), e.getNewSpawn(), e.isForced()))
                e.setCanceled(true);
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.living.LivingEvent.LivingJumpEvent e) -> {
            com.aetherianartificer.townstead.root.trigger.GeneTriggers.onJump(e.getEntity());
            com.aetherianartificer.townstead.root.hook.PhenoHooks.jump(e.getEntity());
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent e) ->
                com.aetherianartificer.townstead.root.trigger.GeneTriggers.onEnterDimension(e.getEntity(), e.getFrom()));
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.living.LivingEntityUseItemEvent.Finish e) ->
                com.aetherianartificer.townstead.root.trigger.GeneTriggers.onItemUse(e.getEntity(), e.getItem()));
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.living.LivingEntityUseItemEvent.Finish e) ->
                com.aetherianartificer.townstead.root.Overfeed.onUseFinish(e.getEntity(), e.getItem()));
        // Players are never stopped from eating sapient flesh, but the chronicle records it.
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.living.LivingEntityUseItemEvent.Finish e) ->
                com.aetherianartificer.townstead.hunger.CannibalismPolicy.onFinishItem(e.getEntity(), e.getItem()));
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.EntityStruckByLightningEvent e) -> {
            if (e.getEntity() instanceof net.minecraft.world.entity.LivingEntity living) {
                com.aetherianartificer.townstead.root.trigger.GeneTriggers.onStruckByLightning(living);
            }
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent e) ->
                com.aetherianartificer.townstead.root.trigger.GeneTriggers.onEquip(e.getEntity()));
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.living.LivingKnockBackEvent e) -> {
            float scaled = com.aetherianartificer.townstead.root.hook.PhenoHooks.knockback(e.getEntity(), e.getStrength());
            if (scaled <= 0f) e.setCanceled(true);
            else e.setStrength(scaled);
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.player.AttackEntityEvent e) ->
                com.aetherianartificer.townstead.pheno.event.AttackCharge.record(e.getEntity()));
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.player.PlayerEvent.ItemCraftedEvent e) ->
                com.aetherianartificer.townstead.root.trigger.GeneTriggers.onCraft(e.getEntity(), e.getCrafting()));
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.living.LivingHealEvent e) -> {
            if (com.aetherianartificer.townstead.root.NaturalRegen.isSuppressed(e.getEntity())) {
                e.setCanceled(true);
                return;
            }
            float scaled = com.aetherianartificer.townstead.root.hook.PhenoHooks.heal(e.getEntity(), e.getAmount());
            if (scaled <= 0f) e.setCanceled(true);
            else e.setAmount(scaled);
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.player.PlayerEvent.BreakSpeed e) ->
                e.setNewSpeed(com.aetherianartificer.townstead.root.harvest.InnateTool.breakSpeed(e.getEntity(), e.getState(),
                        com.aetherianartificer.townstead.root.ability.GeneAbilityTicker.aerialBreakSpeed(e.getEntity(),
                                com.aetherianartificer.townstead.root.hook.PhenoHooks.breakSpeed(e.getEntity(), e.getNewSpeed())))));
        MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.entity.player.PlayerEvent.ItemSmeltedEvent e) ->
                com.aetherianartificer.townstead.profession.career.PlayerWorkHooks.onSmelted(
                        e.getEntity(), e.getSmelting()));
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.player.PlayerEvent.HarvestCheck e) -> {
            if (!e.canHarvest() && (com.aetherianartificer.townstead.root.harvest.ModifyHarvest.allows(
                    e.getEntity(), e.getTargetBlock())
                    || com.aetherianartificer.townstead.root.harvest.InnateTool.allowsHarvest(
                            e.getEntity(), e.getTargetBlock()))) {
                e.setCanHarvest(true);
            }
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.player.PlayerXpEvent.XpChange e) ->
                e.setAmount(com.aetherianartificer.townstead.root.hook.PhenoHooks.xpGain(e.getEntity(), e.getAmount())));
        registerDialogueConditions();
        LOGGER.info("Townstead loaded");
    }
    *///?}

    private static void townstead$profile(String name, Runnable runnable) {
        if (!com.aetherianartificer.townstead.diagnostics.TownsteadProfiler.enabled()) {
            runnable.run();
            return;
        }
        long start = System.nanoTime();
        try {
            runnable.run();
        } finally {
            com.aetherianartificer.townstead.diagnostics.TownsteadProfiler.record(name, System.nanoTime() - start);
        }
    }

    //? if neoforge {
    private void addPackFinders(net.neoforged.neoforge.event.AddPackFindersEvent event) {
        event.addRepositorySource(c ->
                com.aetherianartificer.townstead.profession.CareerPackSource.loadPacks(
                        event.getPackType(), c));
        Pack kubeJsPack = com.aetherianartificer.townstead.data.KubeJsPackSource.create(
                event.getPackType());
        if (kubeJsPack != null) event.addRepositorySource(c -> c.accept(kubeJsPack));
        if (event.getPackType() == net.minecraft.server.packs.PackType.SERVER_DATA) {
            Pack pack = DynamicFlowerPotTagPack.create();
            if (pack != null) event.addRepositorySource(c -> c.accept(pack));
            Pack compatPack = ConditionalCompatPack.create();
            if (compatPack != null) event.addRepositorySource(c -> c.accept(compatPack));
        }
        if (event.getPackType() == net.minecraft.server.packs.PackType.CLIENT_RESOURCES) {
            Pack clothing = com.aetherianartificer.townstead.clothing.adapt.AdaptedClothingPack.create();
            if (clothing != null) event.addRepositorySource(c -> c.accept(clothing));
        }
    }
    //?} else if forge {
    /*private void addPackFinders(net.minecraftforge.event.AddPackFindersEvent event) {
        event.addRepositorySource(c ->
                com.aetherianartificer.townstead.profession.CareerPackSource.loadPacks(
                        event.getPackType(), c));
        Pack kubeJsPack = com.aetherianartificer.townstead.data.KubeJsPackSource.create(
                event.getPackType());
        if (kubeJsPack != null) event.addRepositorySource(c -> c.accept(kubeJsPack));
        if (event.getPackType() == net.minecraft.server.packs.PackType.SERVER_DATA) {
            Pack pack = DynamicFlowerPotTagPack.create();
            if (pack != null) event.addRepositorySource(c -> c.accept(pack));
            Pack compatPack = ConditionalCompatPack.create();
            if (compatPack != null) event.addRepositorySource(c -> c.accept(compatPack));
        }
        if (event.getPackType() == net.minecraft.server.packs.PackType.CLIENT_RESOURCES) {
            Pack clothing = com.aetherianartificer.townstead.clothing.adapt.AdaptedClothingPack.create();
            if (clothing != null) event.addRepositorySource(c -> c.accept(clothing));
        }
    }
    *///?}

    private void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            com.aetherianartificer.townstead.work.recipe.FluidCarriers.bootstrap();
            com.aetherianartificer.townstead.supply.TownsteadSupplyLines.bootstrap();
            com.aetherianartificer.townstead.work.station.StationCapacities.bootstrap();
            com.aetherianartificer.townstead.work.station.WorksiteStationSupply.bootstrap();
            com.aetherianartificer.townstead.work.station.WorkstationHazards.bootstrap();
            com.aetherianartificer.townstead.work.site.WorksiteBindings.bootstrap();
            com.aetherianartificer.townstead.compat.mca.McaRoomBinding.bootstrap();
            com.aetherianartificer.townstead.compat.mcacapitals.CapitalsSurnameRegisters.bootstrap();
            // Name sources register least-authoritative first: a later source overrides an
            // earlier one part by part, so another mod's surname is a fallback and a Townstead
            // culture that declares its own family-name rule wins.
            com.aetherianartificer.townstead.compat.mcacapitals.CapitalsNameBridge.bootstrap();
            com.aetherianartificer.townstead.naming.CultureNameSource.bootstrap();
            // Townstead's own target, always registered: without it a family name is
            // computed and never leaves the server, so no screen could ever draw it.
            com.aetherianartificer.townstead.naming.NameSyncTarget.bootstrap();
            // MCA family tree nodes keep their own name string and never read the villager, so the
            // one screen actually about families needs the name written into it.
            com.aetherianartificer.townstead.naming.FamilyTreeNameTarget.bootstrap();
            com.aetherianartificer.townstead.work.station.StationProtocols.bootstrap();
            com.aetherianartificer.townstead.compat.brewinandchewin.BrewinFluidRecipes.bootstrap();
            com.aetherianartificer.townstead.compat.caupona.CauponaFluidRecipes.bootstrap();
            com.aetherianartificer.townstead.compat.caupona.CauponaPotAdapter.bootstrap();
            com.aetherianartificer.townstead.compat.lso.LsoCoats.bootstrap();
            com.aetherianartificer.townstead.compat.lso.LsoSewingTableAdapter.bootstrap();
            com.aetherianartificer.townstead.compat.hats.HatsCompat.bootstrap();
            com.aetherianartificer.townstead.compat.weaversparadise.WeaversParadiseRecipes.bootstrap();
            com.aetherianartificer.townstead.compat.weaversparadise.WeaversParadiseStationAdapter.bootstrap();
            com.aetherianartificer.townstead.work.order.RecipeOrderCatalog.bootstrap();
            com.aetherianartificer.townstead.work.order.ClothingOrderCatalog.bootstrap();
            com.aetherianartificer.townstead.clothing.ClothingOrderCategories.bootstrap();
            com.aetherianartificer.townstead.work.WorkActivities.bootstrap();
            com.aetherianartificer.townstead.work.feedback.WorkFeedbackTicker.bootstrap();
            com.aetherianartificer.townstead.work.order.ActivityCatalog.bootstrap();
            com.aetherianartificer.townstead.work.order.BlockInteractionOrderCatalog.bootstrap();
            // After the trade-specific catalogues so their richer entries win the output dedup.
            com.aetherianartificer.townstead.work.order.StationProduceCatalog.bootstrap();
            com.aetherianartificer.townstead.food.ServingPlateService.bootstrap();
            com.aetherianartificer.townstead.compat.pizzadelight.PizzaDelightCompat.bootstrap();
            com.aetherianartificer.townstead.compat.cozycafe.CozyCafeCompat.bootstrap();
            // Building-level Path affinity is independent of any particular kitchen provider:
            // a Profession's own building declaration relates the assigned room to its Path.
            com.aetherianartificer.townstead.profession.career.PathAffinity
                    .registerWorksitePathProbe((entity, professionId, pathId) -> entity
                            instanceof net.conczin.mca.entity.VillagerEntityMCA villager
                            && entity.level() instanceof net.minecraft.server.level.ServerLevel server
                            && com.aetherianartificer.townstead.profession.ProfessionSites
                                    .worksiteHasPathAffinity(server, villager,
                                            com.aetherianartificer.townstead.profession.def
                                                    .ProfessionDefs.byId(professionId), pathId));
            if (ModCompat.hasKitchenProvider()) {
                // Specialization paths read worksite contents through the cook-assignment model.
                com.aetherianartificer.townstead.profession.career.PathAffinity.registerWorksiteProbe(
                        (entity, worksites) -> entity
                                instanceof net.conczin.mca.entity.VillagerEntityMCA villager
                                && entity.level() instanceof net.minecraft.server.level.ServerLevel server
                                && com.aetherianartificer.townstead.profession.ProfessionSites.worksiteContainsAny(server, villager, com.aetherianartificer.townstead.profession.ProfessionSites.defForTask(com.aetherianartificer.townstead.profession.def.WorkTaskTypes.COOK), worksites));
            }

            // Scanned professions: ordinary POI-backed ones behave like vanilla professions.
            // Townstead-managed building professions must be important even when a hybrid def
            // also advertises a POI: their building seat intentionally has no JOB_SITE memory,
            // and MCA would otherwise immediately strip a novice worker from the profession.
            // Truly POI-less professions additionally need Townstead's trade-restock ticker.
            for (net.minecraft.resources.ResourceLocation scannedId
                    : com.aetherianartificer.townstead.profession.ScannedProfessions.ids()) {
                VillagerProfession scanned = net.minecraft.core.registries.BuiltInRegistries
                        .VILLAGER_PROFESSION.getOptional(scannedId).orElse(null);
                if (scanned == null || scanned == VillagerProfession.NONE) continue;
                //? if neoforge {
                ProfessionsMCA.CAN_NOT_TRADE.remove(scanned);
                if (scanned.heldJobSite() == net.minecraft.world.entity.ai.village.poi.PoiType.NONE
                        || com.aetherianartificer.townstead.profession.ScannedProfessions
                                .isTownsteadManaged(scannedId)) {
                    ProfessionsMCA.IS_IMPORTANT.add(scanned);
                }
                if (scanned.heldJobSite() == net.minecraft.world.entity.ai.village.poi.PoiType.NONE) {
                    com.aetherianartificer.townstead.profession.PoilessTradingProfessions.register(() -> scanned);
                }
                //?} else {
                /*ProfessionsMCA.canNotTrade.remove(scanned);
                if (scanned.heldJobSite() == net.minecraft.world.entity.ai.village.poi.PoiType.NONE
                        || com.aetherianartificer.townstead.profession.ScannedProfessions
                                .isTownsteadManaged(scannedId)) {
                    ProfessionsMCA.isImportant.add(scanned);
                }
                if (scanned.heldJobSite() == net.minecraft.world.entity.ai.village.poi.PoiType.NONE) {
                    com.aetherianartificer.townstead.profession.PoilessTradingProfessions.register(() -> scanned);
                }
                *///?}
            }
        });
        // Seasonal calendars: synthesize the serene / ecliptic profiles from
        // the partner mod's live term length so the grid follows the player's
        // config instead of the fixed month lengths in the bundled JSON.
        event.enqueueWork(() -> {
            com.aetherianartificer.townstead.calendar.DynamicProfileSources.register(
                    new com.aetherianartificer.townstead.compat.calendar.bridge.SereneProfileSource());
            com.aetherianartificer.townstead.calendar.DynamicProfileSources.register(
                    new com.aetherianartificer.townstead.compat.calendar.bridge.EclipticProfileSource());
            com.aetherianartificer.townstead.calendar.DynamicProfileSources.register(
                    new com.aetherianartificer.townstead.compat.calendar.bridge.TfcProfileSource());
        });
        //? if forge {
        /*event.enqueueWork(Townstead::townstead$registerLifeBrewing);
        *///?}
        event.enqueueWork(() -> {
            com.aetherianartificer.townstead.reaction.backend.ReactionBackends.register(
                    new com.aetherianartificer.townstead.reaction.backend.EmotecraftReactionBackend());
            com.aetherianartificer.townstead.compat.otectus.OtectusBridge.init();
            com.aetherianartificer.townstead.compat.otectus.CrimeGateCheck.verify();
            com.aetherianartificer.townstead.compat.otectus.ReputationCaptureExemption.register();
            com.aetherianartificer.townstead.politics.standing.StandingDeeds.init();
            com.aetherianartificer.townstead.village.HarvestTally.init();
            com.aetherianartificer.townstead.politics.legitimacy.LegitimacyService.init();
            com.aetherianartificer.townstead.culture.CultureDrift.init();
            com.aetherianartificer.townstead.politics.state.PoliticalVillageBootstrap.init();
            com.aetherianartificer.townstead.reaction.trigger.TriggerTypes.register(
                    new com.aetherianartificer.townstead.reaction.trigger.types.GestureTriggerType());
            com.aetherianartificer.townstead.reaction.trigger.TriggerTypes.register(
                    new com.aetherianartificer.townstead.reaction.trigger.types.TaskTriggerType());
            com.aetherianartificer.townstead.reaction.trigger.TriggerTypes.register(
                    new com.aetherianartificer.townstead.reaction.trigger.types.ContextEnterTriggerType());
            com.aetherianartificer.townstead.reaction.trigger.TriggerTypes.register(
                    new com.aetherianartificer.townstead.reaction.trigger.types.ContextExitTriggerType());
            com.aetherianartificer.townstead.reaction.trigger.TriggerTypes.register(
                    new com.aetherianartificer.townstead.reaction.trigger.types.ContextPresentTriggerType());
            com.aetherianartificer.townstead.reaction.trigger.TriggerTypes.register(
                    new com.aetherianartificer.townstead.reaction.trigger.types.DamageTriggerType());
            com.aetherianartificer.townstead.reaction.trigger.TriggerTypes.register(
                    new com.aetherianartificer.townstead.reaction.trigger.types.IdleSpotTriggerType());
            com.aetherianartificer.townstead.reaction.trigger.TriggerTypes.register(
                    new com.aetherianartificer.townstead.reaction.trigger.types.TimeTriggerType());
            com.aetherianartificer.townstead.reaction.trigger.TriggerTypes.register(
                    new com.aetherianartificer.townstead.reaction.trigger.types.ChronicleLearnedTriggerType());
            com.aetherianartificer.townstead.reaction.trigger.event.MusicSourceProviders.register(
                    new com.aetherianartificer.townstead.reaction.trigger.event.JukeboxMusicSourceProvider());

            // Root gene types (Apoli-style behavior backbone)
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.ScaledPartGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.CosmeticFeatureGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.TraitOccurrenceGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.DietGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.HydrationGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.ThermalToleranceGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.InsulationGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.MetabolismGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.ChronotypeGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.LifeCycleGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.FertilityGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.LitterSizeGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.GestationLengthGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.AttributeGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.StepHeightGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.BuoyancyGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.WadeGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.SkinToneGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.SkinOverlayGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.AttachmentGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.BodyMetricGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.ProportionsGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.AbilityGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.FlightSpeedGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.DamageModifierGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.AttackModifierGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.GlowGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.OpacityGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.ScaleGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.HideFeatureGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.ActiveAbilityGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.ParticleGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.RestrictEquipmentGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.EntityGroupGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.DispositionGroupGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.BearingGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.CollectionGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.StartingEquipmentGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.AuraGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.EdibleGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.OverfeedGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.BleedsGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.ResourceGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.EffectImmunityGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.KeepInventoryGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.ActionOverTimeGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.DisableRegenGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.AgelessGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.InfectionImmunityGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.RestGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.CannibalGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.StuckImmunityGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.EyesGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.AnimationsGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.MouthGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.EyeColorGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.IrisGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.TriggerGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.OverlayGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.ModifierGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.PreventGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.MobsIgnoreGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.CustomSoundGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.PreventSoundGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.ScareMobGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.ModifyHarvestGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.StackingEffectGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.PreventGameEventGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.ToggleGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.InventoryGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.RecipeGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.InnateToolGeneType());
            com.aetherianartificer.townstead.root.gene.GeneTypes.register(
                    new com.aetherianartificer.townstead.root.gene.types.BlockBreakSpeedGeneType());

            // Condition types that gate conditioned genes (Apoli entity-condition subset)
            registerConditionTypes();
            // Bi-entity conditions (actor/target relationships), consumed by if_bientity
            registerBiEntityConditionTypes();
            // Action types that active-ability genes run (Apoli entity-action subset)
            registerActionTypes();
            // Selector sources (the object form of an action's on)
            registerSelectorTypes();
            // The genetics source feeding the shared Power facade
            com.aetherianartificer.townstead.pheno.power.Powers.register(
                    new com.aetherianartificer.townstead.root.GenePowerSource());
            // The professions source: active learned skills express their pheno power
            com.aetherianartificer.townstead.pheno.power.Powers.register(
                    new com.aetherianartificer.townstead.profession.skill.SkillPowerSource());
            // Shared substrate everyone carries, whatever their Root or career (the stamina meter)
            com.aetherianartificer.townstead.pheno.power.Powers.register(
                    new com.aetherianartificer.townstead.root.BaselinePowers.Source());
            // Powers an action gave someone for a while (pheno:grant_power)
            com.aetherianartificer.townstead.pheno.power.Powers.register(
                    com.aetherianartificer.townstead.pheno.power.TimedPowers.INSTANCE);
            // MCA's villages, as places a seek can search
            com.aetherianartificer.townstead.compat.mca.VillagePlaces.register();
            // Readings other mods own, observable through pheno:provider state backings
            com.aetherianartificer.townstead.compat.vampirism.VampirismStateProviders.register();
            com.aetherianartificer.townstead.compat.vampirism.VampireTotemWelcome.register();
            com.aetherianartificer.townstead.politics.relations.MajorityWelcome.register();
            // A Root's declared states decide who can become a vampire, get drunk, and so on
            com.aetherianartificer.townstead.pheno.state.EntityStates.setEligibility(
                    com.aetherianartificer.townstead.root.RootStates::allows);
            // A state with a cure reaction that ends on a villager is a cure
            com.aetherianartificer.townstead.pheno.state.EntityStates.onEnd(
                    com.aetherianartificer.townstead.cure.CureReactions::ended);
            // How entities react without factions, from data-pack group relations; the faction
            // system will register an authoritative source over this later.
            com.aetherianartificer.townstead.root.disposition.Dispositions.register(
                    new com.aetherianartificer.townstead.root.disposition.DataDispositionSource());
            // Faction welcomes and alliances overrule the natural groups.
            com.aetherianartificer.townstead.root.disposition.Dispositions.register(
                    new com.aetherianartificer.townstead.politics.relations.FactionDispositionSource());
            // Read-side genetics feed for the capability layer (provenance for /pheno explain)
            com.aetherianartificer.townstead.pheno.capability.Capabilities.register(
                    new com.aetherianartificer.townstead.root.capability.GeneCapabilitySource());
            // Modifier auras (applies_to) reaching the creatures around their bearers
            com.aetherianartificer.townstead.pheno.capability.Capabilities.register(
                    new com.aetherianartificer.townstead.root.capability.ModifierAuraSource());
            // Learned-skill feed for the capability layer (professions blend with genetics)
            com.aetherianartificer.townstead.pheno.capability.Capabilities.register(
                    new com.aetherianartificer.townstead.profession.skill.ProfessionCapabilitySource());
            // Node schemas (one source of truth for normalization, validation, and generated docs)
            com.aetherianartificer.townstead.pheno.lang.schema.PhenoSchemas.registerAll();

            // Trait effect palette (data-pack traits compose these; see TraitJsonLoader)
            com.aetherianartificer.townstead.root.trait.effect.TraitEffectTypes.register(
                    new com.aetherianartificer.townstead.root.trait.effect.types.SetImmortalEffectType());
        });
    }

    private static void registerConditionTypes() {
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.BodyConditionTypes.AttachmentState());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.BodyConditionTypes.Folded());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.ReservedConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.cosmetic.WearingCosmeticConditionType());
        com.aetherianartificer.townstead.pheno.condition.types.StateConditionType[] states = {
                new com.aetherianartificer.townstead.pheno.condition.types.StateConditionType(
                        "pheno:on_fire", ctx -> ctx.entity().isOnFire()),
                new com.aetherianartificer.townstead.pheno.condition.types.StateConditionType(
                        "pheno:exists", ctx -> true),
                new com.aetherianartificer.townstead.pheno.condition.types.StateConditionType(
                        "pheno:daytime", ctx -> ctx.level().isDay()),
                new com.aetherianartificer.townstead.pheno.condition.types.StateConditionType(
                        "pheno:glowing", ctx -> ctx.entity().isCurrentlyGlowing()),
                new com.aetherianartificer.townstead.pheno.condition.types.StateConditionType(
                        "pheno:invisible", ctx -> ctx.entity().isInvisible()),
                new com.aetherianartificer.townstead.pheno.condition.types.StateConditionType(
                        "pheno:using_item", ctx -> ctx.entity().isUsingItem()),
                new com.aetherianartificer.townstead.pheno.condition.types.StateConditionType(
                        "pheno:riding", ctx -> ctx.entity().isPassenger()),
                new com.aetherianartificer.townstead.pheno.condition.types.StateConditionType(
                        "pheno:passenger", ctx -> !ctx.entity().getPassengers().isEmpty()),
                new com.aetherianartificer.townstead.pheno.condition.types.StateConditionType(
                        "pheno:tameable", ctx -> ctx.entity() instanceof net.minecraft.world.entity.animal.horse.AbstractHorse
                                || ctx.entity() instanceof net.minecraft.world.entity.TamableAnimal
                                || ctx.entity() instanceof net.minecraft.world.entity.OwnableEntity),
                new com.aetherianartificer.townstead.pheno.condition.types.StateConditionType(
                        "pheno:tamed", ctx -> {
                            if (ctx.entity() instanceof net.minecraft.world.entity.animal.horse.AbstractHorse horse) {
                                return horse.isTamed();
                            }
                            if (ctx.entity() instanceof net.minecraft.world.entity.TamableAnimal animal) {
                                return animal.isTame();
                            }
                            return ctx.entity() instanceof net.minecraft.world.entity.OwnableEntity ownable
                                    && ownable.getOwnerUUID() != null;
                        }),
                new com.aetherianartificer.townstead.pheno.condition.types.StateConditionType(
                        "pheno:hostile", ctx -> ctx.entity() instanceof net.minecraft.world.entity.monster.Enemy),
                new com.aetherianartificer.townstead.pheno.condition.types.StateConditionType(
                        "pheno:alive", ctx -> ctx.entity().isAlive()),
                new com.aetherianartificer.townstead.pheno.condition.types.StateConditionType(
                        "pheno:baby", ctx -> ctx.entity() instanceof net.minecraft.world.entity.AgeableMob mob
                                && mob.isBaby()),
                new com.aetherianartificer.townstead.pheno.condition.types.StateConditionType(
                        "pheno:named", ctx -> ctx.entity().hasCustomName()),
        };
        for (var state : states) {
            com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(state);
        }
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.MovementConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.InteractionConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.ShearableConditionType());
        com.aetherianartificer.townstead.pheno.condition.types.NumericConditionType[] numerics = {
                new com.aetherianartificer.townstead.pheno.condition.types.NumericConditionType(
                        "pheno:air_supply", ctx -> ctx.entity().getAirSupply()),
                new com.aetherianartificer.townstead.pheno.condition.types.NumericConditionType(
                        "pheno:fall_distance", ctx -> ctx.entity().fallDistance),
                // Villager need values read the authoritative state on the server and the synced
                // client stores on the client, so these conditions also gate client-evaluated
                // surfaces (attachment state poses) without touching server-only state.
                new com.aetherianartificer.townstead.pheno.condition.types.NumericConditionType(
                        "pheno:hunger", ctx -> {
                            if (ctx.entity() instanceof net.minecraft.world.entity.player.Player p) {
                                return p.getFoodData().getFoodLevel();
                            }
                            if (ctx.entity() instanceof VillagerEntityMCA villager) {
                                return ctx.level().isClientSide
                                        ? com.aetherianartificer.townstead.hunger.HungerClientStore.get(villager.getId())
                                        : TownsteadVillagers.get(villager).needs().hunger();
                            }
                            return Double.NaN;
                        }),
                new com.aetherianartificer.townstead.pheno.condition.types.NumericConditionType(
                        "pheno:thirst", ctx -> {
                            if (ctx.entity() instanceof VillagerEntityMCA villager) {
                                return ctx.level().isClientSide
                                        ? com.aetherianartificer.townstead.thirst.ThirstClientStore.getThirst(villager.getId())
                                        : TownsteadVillagers.get(villager).needs().thirst();
                            }
                            return ctx.entity() instanceof net.minecraft.world.entity.player.Player player
                                    && ThirstBridgeResolver.get() != null
                                            ? ThirstBridgeResolver.get().playerThirst(player)
                                            : Double.NaN;
                        }),
                new com.aetherianartificer.townstead.pheno.condition.types.NumericConditionType(
                        "pheno:energy", ctx -> {
                            if (!(ctx.entity() instanceof VillagerEntityMCA villager)) return Double.NaN;
                            int fatigue = ctx.level().isClientSide
                                    ? com.aetherianartificer.townstead.fatigue.FatigueClientStore.getFatigue(villager.getId())
                                    : TownsteadVillagers.get(villager).needs().fatigue();
                            return com.aetherianartificer.townstead.fatigue.FatigueData.toEnergy(fatigue);
                        }),
                new com.aetherianartificer.townstead.pheno.condition.types.NumericConditionType(
                        "pheno:saturation_level", ctx -> ctx.entity() instanceof net.minecraft.world.entity.player.Player p ? p.getFoodData().getSaturationLevel() : Double.NaN),
                new com.aetherianartificer.townstead.pheno.condition.types.NumericConditionType(
                        "pheno:xp_levels", ctx -> ctx.entity() instanceof net.minecraft.world.entity.player.Player p ? p.experienceLevel : Double.NaN),
                new com.aetherianartificer.townstead.pheno.condition.types.NumericConditionType(
                        "pheno:xp_points", ctx -> ctx.entity() instanceof net.minecraft.world.entity.player.Player p ? p.totalExperience : Double.NaN),
                new com.aetherianartificer.townstead.pheno.condition.types.NumericConditionType(
                        "pheno:max_health", ctx -> ctx.entity().getMaxHealth()),
                new com.aetherianartificer.townstead.pheno.condition.types.NumericConditionType(
                        "pheno:body_temperature", ctx -> {
                            if (!(ctx.entity() instanceof VillagerEntityMCA villager)) return Double.NaN;
                            if (ctx.level().isClientSide) return TemperatureData.celsius(TemperatureClientStore.getBodyTenths(villager.getId()));
                            var needs = TownsteadVillagers.get(villager).needs();
                            return needs.hasBodyTemp() ? TemperatureData.celsius(needs.bodyTempTenths()) : Double.NaN;
                        }),
                new com.aetherianartificer.townstead.pheno.condition.types.NumericConditionType(
                        "pheno:ambient_temperature", ctx -> {
                            if (ctx.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                                return TemperatureData.ambientCelsius(serverLevel, ctx.pos());
                            }
                            return ctx.entity() instanceof VillagerEntityMCA villager
                                    ? TemperatureData.celsius(TemperatureClientStore.getAmbientTenths(villager.getId())) : Double.NaN;
                        }),
        };
        for (var numeric : numerics) {
            com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(numeric);
        }
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.BrightnessConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.AttackStrengthConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.WardedConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.StateConditionType(
                        "pheno:summoned", ctx -> com.aetherianartificer.townstead.pheno.combat.Minions.isMinion(ctx.entity())));
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.StateConditionType(
                        "pheno:dashing", ctx -> com.aetherianartificer.townstead.pheno.combat.Dashes.isDashing(ctx.entity())));
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.StateConditionType(
                        "pheno:casting", ctx -> com.aetherianartificer.townstead.pheno.combat.Casts.isCasting(ctx.entity())));
        for (String query : java.util.List.of("thermal_stress", "thermal_wetness", "thermal_load", "thermal_strain", "thermal_trend"))
            com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                    new com.aetherianartificer.townstead.pheno.condition.types.NumericConditionType("pheno:" + query,
                            ctx -> com.aetherianartificer.townstead.temperature.ThermalQueries.value(ctx, query)));
        // Consolidated environment query (weather/exposure/time/biome/dimension/effects in one block)
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.EnvironmentConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.WetConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.WouldEatConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.NearDecorationConditionType());
        com.aetherianartificer.townstead.pheno.area.WorkAreas.register(
                net.minecraft.resources.ResourceLocation.tryParse("townstead:field_post"),
                (level, pos) -> com.aetherianartificer.townstead.block.FieldPostIndex.findBestForAnchor(level, pos) != null);
        // The cells a Field Post plan marks as soil: where planting and tilling belong.
        com.aetherianartificer.townstead.pheno.area.WorkAreas.register(
                net.minecraft.resources.ResourceLocation.tryParse("townstead:field_post_soil"),
                com.aetherianartificer.townstead.profession.career.PlayerFarmingEvents::plannedSoil);
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.InWorkAreaConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.ModLoadedConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.NearMarkerConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.CanBuildConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.ExistsConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.RestDayConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.ResidentConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.TraitConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.NeedEnabledConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.PersonaRollConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.PersonaConditionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.MarkStructureActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.RememberActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.WakeActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.SetSpawnActionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.RestingConditionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.KeypressActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.IntroducePersonaActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.StartRitualActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.EnlistActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.FoundFactionActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.AdoptPetActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.ErrandActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.PetRestActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.VisitorActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.VisitorDoActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.ReleaseThrallActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.ShareFamilyNameActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.VisitorOutcomeActionType(true));
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.VisitorOutcomeActionType(false));
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.TravelActionType(true));
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.TravelActionType(false));
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.TakeItemsActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.SpawnAtEdgeActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.MakeRoundsActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.AddCountActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.GiveStoryItemActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.DeliverActionType());
        // An accord letter is delivered to whoever it is handed to; CharterAccords reads its contents.
        com.aetherianartificer.townstead.pheno.delivery.Deliveries.register((sender, recipient, item) ->
                item.getItem() instanceof com.aetherianartificer.townstead.item.AccordLetterItem
                        && sender instanceof net.minecraft.server.level.ServerPlayer envoy
                        && com.aetherianartificer.townstead.politics.charter.CharterAccords.give(envoy, recipient, item));
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.HasPetConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.HeartsConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.VisitorConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.TravellingWithConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.OrderAltarConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.OtherConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.HasChildConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.FactionBondConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.TimeOfDayConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.WeekdayConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.ShiftStateConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.VillageSpiritConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.SeasonConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.ClimateConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.DimensionConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.BiomeConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.BlockAtConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.EntityTypeConditionType("pheno:entity_type"));
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.EntityTypeConditionType("pheno:in_tag"));
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.GenderConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.EmbodiedConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.CostumedConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.RegardsConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.HostileConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.WearingSkinConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.GamemodeConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.SubmergedInConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.InFluidConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.BuildingConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.VillageConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.AttributeConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.DistanceFromCoordinatesConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.EquippedItemConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.InventoryConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.VelocityConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.StatusEffectTagConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.StructureConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.EntityInRadiusConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.BlockInRadiusConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.OnCooldownConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.MoodConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.root.condition.types.CompareResourceConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.root.condition.types.ToggledConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.root.condition.types.VariantConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.root.condition.types.GeneConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.root.condition.types.HeritageConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.root.condition.types.ResourceConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.root.condition.types.EntityGroupConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.root.condition.types.AbilityConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.root.condition.types.RootConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.root.condition.types.RigConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.PersonalityConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.habit.HabitDueConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.ConfigConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.work.condition.WorksiteConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.work.feedback.WorkSignalConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.work.feedback.WorkRequirementConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.HealthConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.StatusEffectConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.EntityStateConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.FlagConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.SeekingConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.MoonPhaseConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.OriginConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.LogicConditionType(
                        "pheno:and",
                        com.aetherianartificer.townstead.pheno.condition.types.LogicConditionType.Mode.AND));
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.LogicConditionType(
                        "pheno:or",
                        com.aetherianartificer.townstead.pheno.condition.types.LogicConditionType.Mode.OR));
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.LogicConditionType(
                        "pheno:not",
                        com.aetherianartificer.townstead.pheno.condition.types.LogicConditionType.Mode.NOT));
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.SinceSpawnConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.ChanceConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.ConstantConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.root.collection.CollectionSizeConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.root.collection.CollectionHasConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.DimensionsConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.FluidHeightConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.PassengerRecursiveConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.root.condition.types.ScaleConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.CountConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.ProfessionConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.LifeStageConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.BondCountConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.ValueConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.chronicle.condition.ChronicleCountConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.profession.career.CareerXpConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.profession.career.SkillConditionType());
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.SelectionTestConditionType(
                        "pheno:any",
                        com.aetherianartificer.townstead.pheno.condition.types.SelectionTestConditionType.Mode.ANY));
        com.aetherianartificer.townstead.pheno.condition.ConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.types.SelectionTestConditionType(
                        "pheno:none",
                        com.aetherianartificer.townstead.pheno.condition.types.SelectionTestConditionType.Mode.NONE));
    }

    /** Both entities stand inside the borders of the same village. Strangers fail it. */
    private static boolean townstead$shareAVillage(net.minecraft.world.entity.LivingEntity actor,
                                                  net.minecraft.world.entity.LivingEntity target) {
        java.util.Optional<net.conczin.mca.server.world.data.Village> mine =
                townstead$villageOf(actor);
        if (mine.isEmpty()) return false;
        java.util.Optional<net.conczin.mca.server.world.data.Village> theirs =
                townstead$villageOf(target);
        return theirs.isPresent() && mine.get().getId() == theirs.get().getId();
    }

    private static java.util.Optional<net.conczin.mca.server.world.data.Village> townstead$villageOf(
            net.minecraft.world.entity.LivingEntity entity) {
        if (entity instanceof net.conczin.mca.entity.VillagerEntityMCA villager) {
            return com.aetherianartificer.townstead.profession.ProfessionCapacity.resolveVillage(villager);
        }
        return net.conczin.mca.server.world.data.Village.findNearest(entity)
                .filter(village -> village.isWithinBorder(entity));
    }

    private static void registerBiEntityConditionTypes() {
        com.aetherianartificer.townstead.pheno.condition.bientity.types.SimpleBiConditionType[] simple = {
                new com.aetherianartificer.townstead.pheno.condition.bientity.types.SimpleBiConditionType(
                        "pheno:attack_target",
                        (a, t) -> a instanceof net.minecraft.world.entity.Mob m && m.getTarget() == t),
                new com.aetherianartificer.townstead.pheno.condition.bientity.types.SimpleBiConditionType(
                        "pheno:attacker", (a, t) -> a.getLastHurtByMob() == t),
                new com.aetherianartificer.townstead.pheno.condition.bientity.types.SimpleBiConditionType(
                        "pheno:summoner", (a, t) -> t.getUUID().equals(com.aetherianartificer.townstead.pheno.combat.Minions.ownerId(a))),
                new com.aetherianartificer.townstead.pheno.condition.bientity.types.SimpleBiConditionType(
                        "pheno:allied", com.aetherianartificer.townstead.pheno.combat.Allies::areAllied),
                new com.aetherianartificer.townstead.pheno.condition.bientity.types.SimpleBiConditionType(
                        "pheno:can_see", (a, t) -> a.hasLineOfSight(t)),
                new com.aetherianartificer.townstead.pheno.condition.bientity.types.SimpleBiConditionType(
                        "pheno:owner",
                        (a, t) -> a instanceof net.minecraft.world.entity.OwnableEntity o && o.getOwner() == t),
                new com.aetherianartificer.townstead.pheno.condition.bientity.types.SimpleBiConditionType(
                        "pheno:riding", (a, t) -> a.getVehicle() == t),
                new com.aetherianartificer.townstead.pheno.condition.bientity.types.SimpleBiConditionType(
                        "pheno:riding_root", (a, t) -> a.getRootVehicle() == t),
                new com.aetherianartificer.townstead.pheno.condition.bientity.types.SimpleBiConditionType(
                        "pheno:riding_recursive", (a, t) -> {
                            net.minecraft.world.entity.Entity v = a.getVehicle();
                            while (v != null) {
                                if (v == t) return true;
                                v = v.getVehicle();
                            }
                            return false;
                        }),
                new com.aetherianartificer.townstead.pheno.condition.bientity.types.SimpleBiConditionType(
                        "pheno:equal", (a, t) -> a == t),
                // The actor is the target's kill-credit holder (Apugli prime_adversary).
                new com.aetherianartificer.townstead.pheno.condition.bientity.types.SimpleBiConditionType(
                        "pheno:prime_adversary", (a, t) -> t.getKillCredit() == a),
                // The friendly-fire pair. "Hostile" is the game's own Enemy marker rather than
                // a Townstead faction, so it covers modded monsters for free, and a mob already
                // hunting the actor counts even if it is not marked (a provoked golem, a
                // charmed neutral). Invert it for support abilities: everyone who is not
                // currently a threat to the actor.
                new com.aetherianartificer.townstead.pheno.condition.bientity.types.SimpleBiConditionType(
                        "pheno:hostile", (a, t) -> t instanceof net.minecraft.world.entity.monster.Enemy
                                || (t instanceof net.minecraft.world.entity.Mob mob && mob.getTarget() == a)),
                // Both sides live in the same village: the tighter "my people" test, for
                // abilities that should reach neighbours but not passing strangers.
                new com.aetherianartificer.townstead.pheno.condition.bientity.types.SimpleBiConditionType(
                        "pheno:same_village", Townstead::townstead$shareAVillage),
        };
        for (var type : simple) {
            com.aetherianartificer.townstead.pheno.condition.bientity.BiEntityConditionTypes.register(type);
        }
        com.aetherianartificer.townstead.pheno.condition.bientity.BiEntityConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.bientity.types.DistanceBiConditionType());
        com.aetherianartificer.townstead.pheno.condition.bientity.BiEntityConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.bientity.types.RelativeRotationBiConditionType());

        com.aetherianartificer.townstead.pheno.condition.bientity.BiEntityConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.bientity.types.EntityScopedBiConditionType(
                        "pheno:actor_condition", com.aetherianartificer.townstead.pheno.condition.bientity.types.EntityScopedBiConditionType.Scope.ACTOR));
        com.aetherianartificer.townstead.pheno.condition.bientity.BiEntityConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.bientity.types.EntityScopedBiConditionType(
                        "pheno:target_condition", com.aetherianartificer.townstead.pheno.condition.bientity.types.EntityScopedBiConditionType.Scope.TARGET));
        com.aetherianartificer.townstead.pheno.condition.bientity.BiEntityConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.bientity.types.EntityScopedBiConditionType(
                        "pheno:both", com.aetherianartificer.townstead.pheno.condition.bientity.types.EntityScopedBiConditionType.Scope.BOTH));
        com.aetherianartificer.townstead.pheno.condition.bientity.BiEntityConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.bientity.types.BiLogicConditionType("pheno:and", com.aetherianartificer.townstead.pheno.condition.bientity.types.BiLogicConditionType.Mode.AND));
        com.aetherianartificer.townstead.pheno.condition.bientity.BiEntityConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.bientity.types.BiLogicConditionType("pheno:or", com.aetherianartificer.townstead.pheno.condition.bientity.types.BiLogicConditionType.Mode.OR));
        com.aetherianartificer.townstead.pheno.condition.bientity.BiEntityConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.bientity.types.BiLogicConditionType("pheno:not", com.aetherianartificer.townstead.pheno.condition.bientity.types.BiLogicConditionType.Mode.NOT));
        com.aetherianartificer.townstead.pheno.condition.bientity.BiEntityConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.bientity.types.EntityScopedBiConditionType(
                        "pheno:either", com.aetherianartificer.townstead.pheno.condition.bientity.types.EntityScopedBiConditionType.Scope.EITHER));
        com.aetherianartificer.townstead.pheno.condition.bientity.BiEntityConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.bientity.types.DirectionalBiConditionType(
                        "pheno:invert", com.aetherianartificer.townstead.pheno.condition.bientity.types.DirectionalBiConditionType.Mode.INVERT));
        com.aetherianartificer.townstead.pheno.condition.bientity.BiEntityConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.bientity.types.DirectionalBiConditionType(
                        "pheno:undirected", com.aetherianartificer.townstead.pheno.condition.bientity.types.DirectionalBiConditionType.Mode.UNDIRECTED));
        com.aetherianartificer.townstead.pheno.condition.bientity.BiEntityConditionTypes.register(
                new com.aetherianartificer.townstead.root.collection.CollectionContainsConditionType());
        com.aetherianartificer.townstead.pheno.condition.bientity.BiEntityConditionTypes.register(
                new com.aetherianartificer.townstead.root.collection.CollectionCountConditionType());
        com.aetherianartificer.townstead.pheno.condition.bientity.BiEntityConditionTypes.register(
                new com.aetherianartificer.townstead.pheno.condition.bientity.types.CompareDimensionsBiConditionType());
        com.aetherianartificer.townstead.pheno.condition.bientity.BiEntityConditionTypes.register(
                new com.aetherianartificer.townstead.root.condition.types.CompareScalesBiConditionType());
    }

    private static void registerSelectorTypes() {
        com.aetherianartificer.townstead.pheno.selector.SelectorTypes.register(
                new com.aetherianartificer.townstead.root.collection.CollectionSelectorType());
        com.aetherianartificer.townstead.pheno.selector.BlockSelectorTypes.register(
                new com.aetherianartificer.townstead.root.collection.CollectionBlockSelectorType());
        com.aetherianartificer.townstead.pheno.selector.SelectorTypes.register(
                new com.aetherianartificer.townstead.pheno.selector.types.CommandSelectorType());
        com.aetherianartificer.townstead.pheno.selector.SelectorTypes.register(
                new com.aetherianartificer.townstead.pheno.selector.types.RaySelectorType());
        com.aetherianartificer.townstead.pheno.selector.SelectorTypes.register(
                new com.aetherianartificer.townstead.pheno.selector.types.VillageSelectorType());
        com.aetherianartificer.townstead.pheno.selector.SelectorTypes.register(
                new com.aetherianartificer.townstead.pheno.selector.types.ReservationSelectorType());
        com.aetherianartificer.townstead.pheno.selector.BlockSelectorTypes.register(
                new com.aetherianartificer.townstead.pheno.selector.types.RayBlockSelectorType());
        com.aetherianartificer.townstead.pheno.selector.BlockSelectorTypes.register(
                new com.aetherianartificer.townstead.pheno.selector.types.ConnectedBlockSelectorType());
        com.aetherianartificer.townstead.pheno.selector.BlockSelectorTypes.register(
                new com.aetherianartificer.townstead.pheno.selector.types.ColumnBlockSelectorType());
        // Value sources (the object form of a number)
        for (var kind : com.aetherianartificer.townstead.pheno.value.types.ChronicleValueType.Kind.values()) {
            com.aetherianartificer.townstead.pheno.value.ValueTypes.register(
                    new com.aetherianartificer.townstead.pheno.value.types.ChronicleValueType(kind));
        }
        com.aetherianartificer.townstead.pheno.value.ValueTypes.register(
                new com.aetherianartificer.townstead.pheno.value.types.CountValueType());
        com.aetherianartificer.townstead.pheno.value.ValueTypes.register(
                new com.aetherianartificer.townstead.pheno.value.types.IfValueType());
        com.aetherianartificer.townstead.pheno.value.ValueTypes.register(
                new com.aetherianartificer.townstead.pheno.value.types.BondCountValueType());
        com.aetherianartificer.townstead.pheno.value.ValueTypes.register(
                new com.aetherianartificer.townstead.pheno.value.types.StandingValueType());
        com.aetherianartificer.townstead.pheno.value.ValueTypes.register(
                new com.aetherianartificer.townstead.pheno.value.types.WorkHoursValueType());
        com.aetherianartificer.townstead.pheno.value.ValueTypes.register(
                new com.aetherianartificer.townstead.pheno.value.types.VillageNeedsValueType());
        com.aetherianartificer.townstead.pheno.value.ValueTypes.register(
                new com.aetherianartificer.townstead.pheno.value.types.VillageSpiritTierValueType());
        com.aetherianartificer.townstead.pheno.value.ValueTypes.register(
                new com.aetherianartificer.townstead.pheno.value.types.RelationshipValueType());
        com.aetherianartificer.townstead.pheno.value.ValueTypes.register(
                new com.aetherianartificer.townstead.pheno.value.types.SocialInclinationValueType());
        com.aetherianartificer.townstead.pheno.value.ValueTypes.register(
                new com.aetherianartificer.townstead.pheno.value.types.BondMaxValueType());
        com.aetherianartificer.townstead.pheno.value.ValueTypes.register(
                new com.aetherianartificer.townstead.pheno.value.types.GameTimeValueType());
        com.aetherianartificer.townstead.pheno.value.ValueTypes.register(
                new com.aetherianartificer.townstead.pheno.value.types.AirTemperatureValueType());
        com.aetherianartificer.townstead.pheno.value.ValueTypes.register(
                new com.aetherianartificer.townstead.pheno.value.types.ClimateValueType());
        com.aetherianartificer.townstead.pheno.value.ValueTypes.register(
                new com.aetherianartificer.townstead.pheno.value.types.EventDamageValueType());
        com.aetherianartificer.townstead.pheno.value.ValueTypes.register(
                new com.aetherianartificer.townstead.pheno.value.types.ResourceValueType());
        com.aetherianartificer.townstead.pheno.value.ValueTypes.register(
                new com.aetherianartificer.townstead.pheno.value.types.WaterComfortValueTypes.Chill());
        com.aetherianartificer.townstead.pheno.value.ValueTypes.register(
                new com.aetherianartificer.townstead.pheno.value.types.WaterComfortValueTypes.Heat());
        com.aetherianartificer.townstead.pheno.value.ValueTypes.register(
                new com.aetherianartificer.townstead.pheno.value.types.BlockDataValueType());
        com.aetherianartificer.townstead.pheno.value.ValueTypes.register(
                new com.aetherianartificer.townstead.pheno.value.types.ArithmeticValueType());
        com.aetherianartificer.townstead.pheno.value.ValueTypes.register(
                new com.aetherianartificer.townstead.pheno.value.types.ProviderValueType());
        com.aetherianartificer.townstead.pheno.value.ValueTypes.register(
                new com.aetherianartificer.townstead.pheno.value.types.EntityStateValueType(
                        "pheno:state_amount",
                        com.aetherianartificer.townstead.pheno.value.types.EntityStateValueType.Projection.AMOUNT));
        com.aetherianartificer.townstead.pheno.value.ValueTypes.register(
                new com.aetherianartificer.townstead.pheno.value.types.EntityStateValueType(
                        "pheno:state_tier",
                        com.aetherianartificer.townstead.pheno.value.types.EntityStateValueType.Projection.TIER));
        com.aetherianartificer.townstead.pheno.value.ValueTypes.register(
                new com.aetherianartificer.townstead.pheno.value.types.EntityStateValueType(
                        "pheno:state_remaining",
                        com.aetherianartificer.townstead.pheno.value.types.EntityStateValueType.Projection.REMAINING));
    }

    private static void registerActionTypes() {
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.ReserveActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.ReleaseActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.root.collection.ChangeCollectionActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.root.collection.ForEachActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.AtActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.block.haze.HazeActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.cosmetic.WearCosmeticActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.SpawnCloudActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.BeamActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.EmitGameEventActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.ZombifyVillagerActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.ApplyEffectActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.HealActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.DamageActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.VelocityActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.JumpActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.LeapActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.DashActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.WardActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.ClearWardActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.ScreenEffectActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.RetrieveItemActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.FireActionType(
                        com.aetherianartificer.townstead.pheno.action.types.FireActionType.IGNITE_KEY, true));
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.FireActionType(
                        com.aetherianartificer.townstead.pheno.action.types.FireActionType.EXTINGUISH_KEY, false));
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.ChangeResourceActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.ChangeStateActionType(
                        "pheno:add_state",
                        com.aetherianartificer.townstead.pheno.action.types.ChangeStateActionType.Mode.ADD));
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.ChangeStateActionType(
                        "pheno:set_state",
                        com.aetherianartificer.townstead.pheno.action.types.ChangeStateActionType.Mode.SET));
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.ClearStateActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.SetToggleActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.SetFlagActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.GrantPowerActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.SeekActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.StopSeekActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.TakeFromContainersActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.ForecastActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.ShowEffectsActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.LocateItemActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.SwapArmorActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.ReportBlocksActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.HandOverActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.ShowHealthActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.FleeActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.ShareDamageActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.HydrateActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.EnergizeActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.AdjustBodyTemperatureActionType(
                        com.aetherianartificer.townstead.pheno.action.types.AdjustBodyTemperatureActionType.WARM, true));
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.AdjustBodyTemperatureActionType(
                        com.aetherianartificer.townstead.pheno.action.types.AdjustBodyTemperatureActionType.COOL, false));
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.FreezeActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.ExhaustActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.FireProjectileActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.ProjectileActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.TraceActionTypes.SprayLiquid());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.TimedAttributeActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.TraceActionTypes.RestorePart());
        // Bi-entity actions (operate on actor=entity / target=other)
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.ActorActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.TargetActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.InvertActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.MountActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.TameActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.UseItemOnActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.SetInLoveActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.SetAttackTargetActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.DisarmActionType());
        // Entity actions (operate on the actor; some are player-only)
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.AddXpActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.ClearEffectActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.GiveActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.GainAirActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.RandomTeleportActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.TeleportActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.SetFallDistanceActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.SwingHandActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.PlaySoundActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.PerformanceActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.SpeakActionType());
        // Expression subsystem: semantic overhead cues and repetition-aware dialogue requests.
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.ExpressionActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.ContextualDialogueActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.ConversationActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.SocialOutcomeActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.KeyedSocialActionTypes.AdjustMood());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.KeyedSocialActionTypes.ClearMood());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.KeyedSocialActionTypes.AdjustHearts());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.KeyedSocialActionTypes.ReturnHearts());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.WanderActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.SpawnParticlesActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.SpawnEntityActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.ExplodeActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.DismountActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.DropInventoryActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.FeedActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.ExecuteCommandActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.AreaOfEffectActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.PassengerActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.RidingActionType());
        // Meta actions (combine / gate other actions of the same family)
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.AndActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.ChanceActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.ChoiceActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.DelayActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.IfElseActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.IfElseListActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.NothingActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.SideActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.IfBientityActionType());
        // Bridges: run a block action at the actor's position / an item action on equipped gear
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.RunBlockActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.EquippedItemActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.SetNoGravityActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.SpawnItemActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.ResourceTransferActionType());
        com.aetherianartificer.townstead.pheno.action.ActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.types.ItemCooldownActionType());
        registerBlockActionTypes();
        registerItemActionTypes();
    }

    private static void registerItemActionTypes() {
        com.aetherianartificer.townstead.pheno.action.item.ItemActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.item.types.ConsumeItemActionType());
        com.aetherianartificer.townstead.pheno.action.item.ItemActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.item.types.DamageItemActionType());
        com.aetherianartificer.townstead.pheno.action.item.ItemActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.item.types.HolderActionItemActionType());
        com.aetherianartificer.townstead.pheno.action.item.ItemActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.item.types.RemoveEnchantmentItemActionType());
        com.aetherianartificer.townstead.pheno.action.item.ItemActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.item.types.ResetRepairCostItemActionType());
        com.aetherianartificer.townstead.pheno.action.item.ItemActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.item.types.EnchantItemActionType());
        com.aetherianartificer.townstead.pheno.action.item.ItemActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.item.types.ChanceItemActionType());
        com.aetherianartificer.townstead.pheno.action.item.ItemActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.item.types.AndItemActionType());
        com.aetherianartificer.townstead.pheno.action.item.ItemActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.item.types.CooldownItemActionType());
        com.aetherianartificer.townstead.pheno.action.item.ItemActionTypes.register(
                new com.aetherianartificer.townstead.root.collection.ChangeCollectionItemActionType());
        com.aetherianartificer.townstead.pheno.action.item.ItemActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.item.types.ChangeDataItemActionType());
    }

    private static void registerBlockActionTypes() {
        com.aetherianartificer.townstead.pheno.action.block.BlockActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.block.types.SetBlockBlockActionType());
        com.aetherianartificer.townstead.pheno.action.block.BlockActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.block.types.AddBlockBlockActionType());
        com.aetherianartificer.townstead.pheno.action.block.BlockActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.block.types.BonemealBlockActionType());
        com.aetherianartificer.townstead.pheno.action.block.BlockActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.block.types.AccelerateBlockActionType());
        com.aetherianartificer.townstead.pheno.action.block.BlockActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.block.types.ExplodeBlockActionType());
        com.aetherianartificer.townstead.pheno.action.block.BlockActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.block.types.ModifyBlockStateBlockActionType());
        com.aetherianartificer.townstead.pheno.action.block.BlockActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.block.types.InsertItemBlockActionType());
        com.aetherianartificer.townstead.pheno.action.block.BlockActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.block.types.ExtractItemBlockActionType());
        com.aetherianartificer.townstead.pheno.action.block.BlockActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.block.types.ExecuteCommandBlockActionType());
        com.aetherianartificer.townstead.pheno.action.block.BlockActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.block.types.SpawnEntityBlockActionType());
        com.aetherianartificer.townstead.pheno.action.block.BlockActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.block.types.AreaOfEffectBlockActionType());
        com.aetherianartificer.townstead.pheno.action.block.BlockActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.block.types.OffsetBlockActionType());
        com.aetherianartificer.townstead.pheno.action.block.BlockActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.block.types.TeleportBlockActionType());
        com.aetherianartificer.townstead.pheno.action.block.BlockActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.block.types.DestroyBlockActionType());
        com.aetherianartificer.townstead.pheno.action.block.BlockActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.block.types.LowerFillLevelBlockActionType());
        com.aetherianartificer.townstead.pheno.action.block.BlockActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.block.types.SwapBestToolBlockActionType());
        com.aetherianartificer.townstead.pheno.action.block.BlockActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.block.types.ShoveBlockActionType());
        com.aetherianartificer.townstead.pheno.action.block.BlockActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.block.types.ScheduleTickBlockActionType());
        com.aetherianartificer.townstead.pheno.action.block.BlockActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.block.types.UseBlockBlockActionType());
        com.aetherianartificer.townstead.pheno.action.block.BlockActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.block.types.UseItemBlockActionType());
        com.aetherianartificer.townstead.pheno.action.block.BlockActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.block.types.RepeatBlockActionType());
        com.aetherianartificer.townstead.pheno.action.block.BlockActionTypes.register(
                new com.aetherianartificer.townstead.root.collection.ChangeCollectionBlockActionType());
        com.aetherianartificer.townstead.pheno.action.block.BlockActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.block.types.ChangeBlockDataBlockActionType());
        com.aetherianartificer.townstead.pheno.action.block.BlockActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.block.types.ItemActionBlockActionType());
        com.aetherianartificer.townstead.pheno.action.block.BlockActionTypes.register(
                new com.aetherianartificer.townstead.habit.HabitDoneBlockActionType());
        com.aetherianartificer.townstead.pheno.action.block.BlockActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.block.types.LootTableBlockActionType());
        com.aetherianartificer.townstead.pheno.action.block.BlockActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.block.types.ReturnItemBlockActionType());
        com.aetherianartificer.townstead.pheno.action.block.BlockActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.block.types.PlaySoundBlockActionType());
        com.aetherianartificer.townstead.pheno.action.block.BlockActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.block.types.SpawnParticlesBlockActionType());
        com.aetherianartificer.townstead.pheno.action.block.BlockActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.block.types.LevelEventBlockActionType());
        com.aetherianartificer.townstead.pheno.action.block.BlockActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.block.types.IfElseBlockActionType());
        com.aetherianartificer.townstead.pheno.action.block.BlockActionTypes.register(
                new com.aetherianartificer.townstead.pheno.action.block.types.NothingBlockActionType());
    }

    /** Datapack wheel actions: the reload listener AND the provider, so both see one map. */
    private static final com.aetherianartificer.townstead.assign.WheelActions WHEEL_ACTIONS =
            new com.aetherianartificer.townstead.assign.WheelActions();

    private void addReloadListeners(AddReloadListenerEvent event) {
        // First, so every loader's "namespace" gate sees this reload's data namespaces.
        event.addListener(new com.aetherianartificer.townstead.data.DataNamespaces.Recorder());
        event.addListener(new CatalogDataLoader());
        event.addListener(WHEEL_ACTIONS);
        event.addListener(new com.aetherianartificer.townstead.reaction.ReactionDataLoader());
        event.addListener(new com.aetherianartificer.townstead.ritual.Rituals.Loader());
        event.addListener(new com.aetherianartificer.townstead.contract.Contracts.Loader());
        event.addListener(new com.aetherianartificer.townstead.item.StoryItems.Loader());
        event.addListener(new ShiftTemplateJsonLoader());
        event.addListener(new WeekPlanJsonLoader());
        event.addListener(new com.aetherianartificer.townstead.calendar.CalendarProfileJsonLoader());
        event.addListener(new com.aetherianartificer.townstead.root.SpeciesJsonLoader());
        event.addListener(new com.aetherianartificer.townstead.root.AncestryJsonLoader());
        event.addListener(new com.aetherianartificer.townstead.root.LineageJsonLoader());
        event.addListener(new com.aetherianartificer.townstead.root.RootJsonLoader());
        event.addListener(new com.aetherianartificer.townstead.root.personality.PersonalityJsonLoader());
        // Name lists load before traditions, and traditions before cultures, so each layer
        // validates its references against the one below during the same reload.
        event.addListener(new com.aetherianartificer.townstead.naming.GivenNameJsonLoader());
        event.addListener(new com.aetherianartificer.townstead.naming.FamilyNameJsonLoader());
        event.addListener(new com.aetherianartificer.townstead.culture.SettlementNameJsonLoader());
        event.addListener(new com.aetherianartificer.townstead.culture.SettlementNameJsonLoader(true));
        event.addListener(new com.aetherianartificer.townstead.naming.NamingTraditionJsonLoader());
        event.addListener(new com.aetherianartificer.townstead.clothing.ClothingDefs.Loader());
        event.addListener(new com.aetherianartificer.townstead.compat.clothing.LsoItemDataSource.Loader());
        event.addListener(new com.aetherianartificer.townstead.clothing.policy.WardrobePolicies.Loader());
        event.addListener(new com.aetherianartificer.townstead.culture.CultureJsonLoader());
        event.addListener(new com.aetherianartificer.townstead.gift.GiftReactions());
        event.addListener(new com.aetherianartificer.townstead.cure.CureReactions());
        event.addListener(new com.aetherianartificer.townstead.culture.VillageLayouts.Loader());
        event.addListener(new com.aetherianartificer.townstead.culture.VillagePalettes.Loader());
        event.addListener(new com.aetherianartificer.townstead.spirit.SpiritBaseline.Loader());
        event.addListener(new com.aetherianartificer.townstead.livery.LiveryStyles.Loader());
        event.addListener(new com.aetherianartificer.townstead.compat.mcacapitals.CapitalsSurnameRegisters());
        event.addListener(new com.aetherianartificer.townstead.root.HeritageJsonLoader());
        event.addListener(new com.aetherianartificer.townstead.root.chronotype.ChronotypeCatalogLoader());
        event.addListener(new com.aetherianartificer.townstead.root.gene.GeneJsonLoader());
        event.addListener(new com.aetherianartificer.townstead.pheno.particle.DataParticles.Loader());
        event.addListener(new com.aetherianartificer.townstead.root.rig.RigJsonLoader());
        event.addListener(new com.aetherianartificer.townstead.root.disposition.DispositionRelationsLoader());
        // Jobs load before professions so their data-authored task ids participate in profession
        // validation during the same reload rather than requiring a Java vocabulary entry.
        event.addListener(new com.aetherianartificer.townstead.work.job.WorkJobs.Loader());
        event.addListener(new com.aetherianartificer.townstead.routine.Routines.Loader());
        event.addListener(new com.aetherianartificer.townstead.profession.def.ProfessionDataLoader());
        event.addListener(new com.aetherianartificer.townstead.work.feedback.ProfessionFeedbackJsonLoader());
        event.addListener(new com.aetherianartificer.townstead.profession.def.ComboSkills.Loader());
        event.addListener(new com.aetherianartificer.townstead.social.RelationshipQualityJsonLoader());
        event.addListener(new com.aetherianartificer.townstead.social.SocialMemoryJsonLoader());
        event.addListener(new com.aetherianartificer.townstead.social.SocialInclinationJsonLoader());
        event.addListener(new com.aetherianartificer.townstead.social.InitialImpressions.Loader());
        event.addListener(new com.aetherianartificer.townstead.social.RelationshipDescriptorJsonLoader());
        event.addListener(new com.aetherianartificer.townstead.politics.definition.PoliticalDefinitionLoader());
        event.addListener(new com.aetherianartificer.townstead.politics.founding.FoundingProfileJsonLoader());
        event.addListener(new com.aetherianartificer.townstead.root.collection.CollectionJsonLoader());
        event.addListener(new com.aetherianartificer.townstead.pheno.state.EntityStateLoaders.Definitions());
        event.addListener(new com.aetherianartificer.townstead.pheno.state.EntityStateLoaders.Backings());
        event.addListener(new com.aetherianartificer.townstead.pheno.state.EntityStateLoaders.Effects());
        event.addListener(new com.aetherianartificer.townstead.chronicle.pregen.ChronicleWorkHistoryLoader());
        event.addListener(new com.aetherianartificer.townstead.needs.Consumables.Loader());
        event.addListener(new com.aetherianartificer.townstead.hunger.diet.Diets.Loader());
        event.addListener(new com.aetherianartificer.townstead.replace.MobReplacements.Loader());
        event.addListener(new com.aetherianartificer.townstead.rest.RestSpots.Loader());
        event.addListener(new com.aetherianartificer.townstead.replace.behavior.BehaviorProfiles.Loader());
        event.addListener(new com.aetherianartificer.townstead.politics.charter.AccordAcceptance.Loader());
        event.addListener(new com.aetherianartificer.townstead.needs.Amenities.Loader());
        event.addListener(new com.aetherianartificer.townstead.temperature.TemperatureSettings.Loader());
        event.addListener(new com.aetherianartificer.townstead.climate.ClimateZones.Loader());
        event.addListener(new com.aetherianartificer.townstead.hangout.HangoutData.Loader());
        event.addListener(new com.aetherianartificer.townstead.performance.PerformanceMappings.Loader());
        event.addListener(new com.aetherianartificer.townstead.expression.ExpressionCues.Loader());
        event.addListener(new com.aetherianartificer.townstead.dialogue.contextual.ContextualDialogue.Loader());
        event.addListener(new com.aetherianartificer.townstead.dialogue.conversation.ConversationTopics.Loader());
        event.addListener(new com.aetherianartificer.townstead.dialogue.conversation.generative.GenerativeDialogue.Loader());
        event.addListener(new com.aetherianartificer.townstead.food.ServingSurfaces.Loader());
        event.addListener(new com.aetherianartificer.townstead.work.station.Workstations.Loader());
        event.addListener(new com.aetherianartificer.townstead.work.order.variant.VariantDefs.Loader());
        event.addListener(new com.aetherianartificer.townstead.work.OutputAppraisals.Loader());
        event.addListener(new com.aetherianartificer.townstead.habit.Habits.Loader());
        event.addListener(new com.aetherianartificer.townstead.work.station.WorkstationRecipeTypes.Loader());
        event.addListener(new com.aetherianartificer.townstead.work.recipe.RecipeProjections.Loader());
        event.addListener(new com.aetherianartificer.townstead.storage.StorageRoles.Loader());
        event.addListener(new com.aetherianartificer.townstead.work.recipe.WorkRecipeRegistry.ReloadHook());
        event.addListener(new com.aetherianartificer.townstead.root.ability.ResourceHudDefinitions.ColorThemeLoader());
        event.addListener(new com.aetherianartificer.townstead.root.ability.ResourceHudDefinitions.FrameLoader());
        event.addListener(new com.aetherianartificer.townstead.root.BaselinePowers.Loader());
        event.addListener(new com.aetherianartificer.townstead.block.haze.HazeKinds.Loader());
        event.addListener(new com.aetherianartificer.townstead.dialogue.DialogueThemeData.Loader());
        event.addListener(new com.aetherianartificer.townstead.root.trait.TraitJsonLoader());
        event.addListener(new com.aetherianartificer.townstead.root.attachment.AttachmentServerLoader());
        event.addListener(new com.aetherianartificer.townstead.chronicle.template.ChronicleEventJsonLoader());
        event.addListener(new com.aetherianartificer.townstead.story.Stories.Loader());
        event.addListener(new com.aetherianartificer.townstead.downed.DownedRules.Loader());
        com.aetherianartificer.townstead.farming.CropProductResolver.invalidate();
    }

    /**
     * Populate BuildingRecognitionTracker with the current state of every
     * village on every level so the player's first blueprint action doesn't
     * get silenced as the "initial snapshot" — pre-existing buildings are
     * baseline, not news. Subsequent reconciles diff against this seed and
     * emit events only for real adds/upgrades.
     */
    private static void townstead$seedBuildingRecognition(MinecraftServer server) {
        com.aetherianartificer.townstead.village.VillageStartupSeedScheduler.enqueue(server);
    }

    private void registerDialogueConditions() {
        // Any Pheno condition about the villager receiving the gift (the giver is "other"), so an MCA
        // gift file can raise or sink satisfaction by state, aspect, Root or anything else Pheno reads.
        GiftPredicate.register("pheno", (json, name) ->
                        com.aetherianartificer.townstead.pheno.condition.Conditions.parse(json),
                condition -> (villager, stack, player) -> condition != null
                        && condition.test(new com.aetherianartificer.townstead.pheno.condition.ConditionContext(villager, player))
                        ? 1.0f : 0.0f);
        GiftPredicate.register("hunger", (json, name) ->
                GsonHelper.convertToString(json, name).toLowerCase(Locale.ROOT),
                state -> (villager, stack, player) -> {
                    if (!com.aetherianartificer.townstead.api.impl.v1.NeedScales.hungerEnabled()) return 0.0f;
                    int h = TownsteadVillagers.get(villager).needs().hunger();
                    HungerData.HungerState current = HungerData.getState(h);
                    return townstead$hungerAtLeast(current, state) ? 1.0f : 0.0f;
                });
        GiftPredicate.register("thirst", (json, name) ->
                        GsonHelper.convertToString(json, name).toLowerCase(Locale.ROOT),
                state -> (villager, stack, player) -> {
                    if (!com.aetherianartificer.townstead.api.impl.v1.NeedScales.thirstEnabled()) return 0.0f;
                    int t = TownsteadVillagers.get(villager).needs().thirst();
                    ThirstData.ThirstState current = ThirstData.getState(t);
                    return townstead$thirstAtLeast(current, state) ? 1.0f : 0.0f;
                });
        GiftPredicate.register("fatigue", (json, name) ->
                        GsonHelper.convertToString(json, name).toLowerCase(Locale.ROOT),
                state -> (villager, stack, player) -> {
                    if (!TownsteadConfig.isVillagerFatigueEnabled()) return 0.0f;
                    int f = TownsteadVillagers.get(villager).needs().fatigue();
                    FatigueData.FatigueState current = FatigueData.getState(f);
                    return townstead$fatigueAtLeast(current, state) ? 1.0f : 0.0f;
                });
        GiftPredicate.register("village_life", (json, name) ->
                        GsonHelper.convertToString(json, name).toLowerCase(Locale.ROOT),
                topic -> (villager, stack, player) ->
                        townstead$villageHasLifeTopic(villager, topic) ? 1.0f : 0.0f);
    }

    private static boolean townstead$villageHasLifeTopic(VillagerEntityMCA villager, String topic) {
        Optional<Village> village = villager.getResidency().getHomeVillage();
        if (village.isEmpty() || !village.get().isWithinBorder(villager)) {
            village = Village.findNearest(villager);
        }
        if (village.isEmpty() || !village.get().isWithinBorder(villager)) return false;

        for (net.conczin.mca.server.world.data.Building building : com.aetherianartificer.townstead.compat.mca.McaBuildings.all(village.get())) {
            if (!building.isComplete()) continue;
            String type = building.getType();
            if (type == null) continue;
            if (townstead$buildingMatchesLifeTopic(type, topic)) return true;
        }
        return false;
    }

    private static boolean townstead$buildingMatchesLifeTopic(String type, String topic) {
        return com.aetherianartificer.townstead.work.feedback.BuildingDialogueTopics
                .matches(type, topic);
    }

    private static boolean townstead$hungerAtLeast(HungerData.HungerState current, String minimumState) {
        int currentSeverity = switch (current) {
            case WELL_FED -> 0;
            case ADEQUATE -> 1;
            case HUNGRY -> 2;
            case FAMISHED -> 3;
            case STARVING -> 4;
        };

        int requiredSeverity = switch (minimumState) {
            case "well_fed" -> 0;
            case "adequate" -> 1;
            case "hungry" -> 2;
            case "famished" -> 3;
            case "starving" -> 4;
            default -> Integer.MAX_VALUE;
        };

        return currentSeverity >= requiredSeverity;
    }

    private static boolean townstead$thirstAtLeast(ThirstData.ThirstState current, String minimumState) {
        int currentSeverity = switch (current) {
            case QUENCHED -> 0;
            case HYDRATED -> 1;
            case THIRSTY -> 2;
            case PARCHED -> 3;
            case DEHYDRATED -> 4;
        };

        int requiredSeverity = switch (minimumState) {
            case "quenched" -> 0;
            case "hydrated" -> 1;
            case "thirsty" -> 2;
            case "parched" -> 3;
            case "dehydrated" -> 4;
            default -> Integer.MAX_VALUE;
        };

        return currentSeverity >= requiredSeverity;
    }

    private static boolean townstead$fatigueAtLeast(FatigueData.FatigueState current, String minimumState) {
        int currentSeverity = switch (current) {
            case RESTED -> 0;
            case ALERT -> 1;
            case TIRED -> 2;
            case DROWSY -> 3;
            case EXHAUSTED -> 4;
        };

        int requiredSeverity = switch (minimumState) {
            case "rested" -> 0;
            case "alert" -> 1;
            case "tired" -> 2;
            case "drowsy" -> 3;
            case "exhausted" -> 4;
            default -> Integer.MAX_VALUE;
        };

        return currentSeverity >= requiredSeverity;
    }

    // Throws on a dedicated server without loading a client class.
    private static void townstead$requireClient() {
        //? if neoforge {
        if (net.neoforged.fml.loading.FMLEnvironment.dist != net.neoforged.api.distmarker.Dist.CLIENT) {
        //?} else {
        /*if (net.minecraftforge.fml.loading.FMLEnvironment.dist != net.minecraftforge.api.distmarker.Dist.CLIENT) {
        *///?}
            throw new IllegalStateException("Not a client");
        }
    }

    //? if neoforge {
    private static void townstead$registerKeybinds(IEventBus modBus) {
        try {
            townstead$requireClient();
            modBus.addListener(
                    (net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent event) -> {
                        event.register(com.aetherianartificer.townstead.client.TownsteadKeybinds.TALK);
                        event.register(com.aetherianartificer.townstead.client.TownsteadKeybinds.WHEEL);
                        event.register(com.aetherianartificer.townstead.client.TownsteadKeybinds.LAYER_SECOND);
                        event.register(com.aetherianartificer.townstead.client.TownsteadKeybinds.LAYER_THIRD);
                        event.register(com.aetherianartificer.townstead.client.TownsteadKeybinds.QUEST_LEDGER);
                        event.register(com.aetherianartificer.townstead.client.TownsteadKeybinds.DIALOGUE_SKIP);
                        event.register(com.aetherianartificer.townstead.client.TownsteadKeybinds.DIALOGUE_LOG);
                        for (net.minecraft.client.KeyMapping key :
                                com.aetherianartificer.townstead.client.TownsteadKeybinds.ABILITIES) {
                            event.register(key);
                        }
                    }
            );
        } catch (Exception ignored) {
            // Dedicated server: no keybinds.
        }
    }
    //?} else {
    /*private static void townstead$registerKeybinds(IEventBus modBus) {
        try {
            townstead$requireClient();
            modBus.addListener(
                    (net.minecraftforge.client.event.RegisterKeyMappingsEvent event) -> {
                        event.register(com.aetherianartificer.townstead.client.TownsteadKeybinds.TALK);
                        event.register(com.aetherianartificer.townstead.client.TownsteadKeybinds.WHEEL);
                        event.register(com.aetherianartificer.townstead.client.TownsteadKeybinds.LAYER_SECOND);
                        event.register(com.aetherianartificer.townstead.client.TownsteadKeybinds.LAYER_THIRD);
                        event.register(com.aetherianartificer.townstead.client.TownsteadKeybinds.QUEST_LEDGER);
                        event.register(com.aetherianartificer.townstead.client.TownsteadKeybinds.DIALOGUE_SKIP);
                        event.register(com.aetherianartificer.townstead.client.TownsteadKeybinds.DIALOGUE_LOG);
                        for (net.minecraft.client.KeyMapping key :
                                com.aetherianartificer.townstead.client.TownsteadKeybinds.ABILITIES) {
                            event.register(key);
                        }
                    }
            );
        } catch (Exception ignored) {
            // Dedicated server: no keybinds.
        }
    }
    *///?}

    //? if neoforge {
    private static void townstead$registerHudOverlays(IEventBus modBus) {
        try {
            townstead$requireClient();
            modBus.addListener((net.neoforged.neoforge.client.event.RegisterGuiLayersEvent event) -> {
                event.registerAboveAll(
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MOD_ID, "origin_overlays"),
                        (guiGraphics, deltaTracker) ->
                                com.aetherianartificer.townstead.client.root.OverlayHudOverlay.render(guiGraphics));
                event.registerAboveAll(
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MOD_ID, "resource_bars"),
                        (guiGraphics, deltaTracker) ->
                                com.aetherianartificer.townstead.client.root.ResourceHudOverlay.render(guiGraphics));
                event.registerAboveAll(
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MOD_ID, "building_pin"),
                        (guiGraphics, deltaTracker) ->
                                com.aetherianartificer.townstead.client.building.BuildingPinHud.render(guiGraphics));
                event.registerAboveAll(
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MOD_ID, "screen_effects"),
                        (guiGraphics, deltaTracker) ->
                                com.aetherianartificer.townstead.client.screen.ScreenEffectRender.render(guiGraphics));
                event.registerAboveAll(
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MOD_ID, "quest_tracker"),
                        (guiGraphics, deltaTracker) ->
                                com.aetherianartificer.townstead.client.gui.quest.QuestTrackerHud.render(guiGraphics));
            });
        } catch (Exception ignored) {
            // Dedicated server: no HUD.
        }
    }
    //?} else {
    /*private static void townstead$registerHudOverlays(IEventBus modBus) {
        try {
            townstead$requireClient();
            modBus.addListener((net.minecraftforge.client.event.RegisterGuiOverlaysEvent event) -> {
                event.registerAboveAll("origin_overlays",
                        (gui, guiGraphics, partialTick, width, height) ->
                                com.aetherianartificer.townstead.client.root.OverlayHudOverlay.render(guiGraphics));
                event.registerAboveAll("resource_bars",
                        (gui, guiGraphics, partialTick, width, height) ->
                                com.aetherianartificer.townstead.client.root.ResourceHudOverlay.render(guiGraphics));
                event.registerAboveAll("building_pin",
                        (gui, guiGraphics, partialTick, width, height) ->
                                com.aetherianartificer.townstead.client.building.BuildingPinHud.render(guiGraphics));
                event.registerAboveAll("screen_effects",
                        (gui, guiGraphics, partialTick, width, height) ->
                                com.aetherianartificer.townstead.client.screen.ScreenEffectRender.render(guiGraphics));
                event.registerAboveAll("quest_tracker",
                        (gui, guiGraphics, partialTick, width, height) ->
                                com.aetherianartificer.townstead.client.gui.quest.QuestTrackerHud.render(guiGraphics));
            });
        } catch (Exception ignored) {
            // Dedicated server: no HUD.
        }
    }
    *///?}

    //? if neoforge {
    private static void townstead$registerScarfColor(IEventBus modBus) {
        try {
            townstead$requireClient();
            modBus.addListener((net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Item event) ->
                    event.register((stack, tintIndex) ->
                                    tintIndex == 0 ? (0xFF000000 | com.aetherianartificer.townstead.item.ScarfColor.get(stack)) : -1,
                            SCARF.get()));
        } catch (Exception ignored) {
            // Dedicated server: no item colors.
        }
    }
    //?} else {
    /*private static void townstead$registerScarfColor(IEventBus modBus) {
        try {
            townstead$requireClient();
            modBus.addListener((net.minecraftforge.client.event.RegisterColorHandlersEvent.Item event) ->
                    event.register((stack, tintIndex) ->
                                    tintIndex == 0 ? (0xFF000000 | com.aetherianartificer.townstead.item.ScarfColor.get(stack)) : -1,
                            SCARF.get()));
        } catch (Exception ignored) {
            // Dedicated server: no item colors.
        }
    }
    *///?}

    //? if neoforge {
    private static void townstead$registerClientTooltipFactory(IEventBus modBus) {
        try {
            townstead$requireClient();
            modBus.addListener(
                    (net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent event) -> {
                            event.register(
                                    com.aetherianartificer.townstead.fatigue.EnergyTooltipComponent.class,
                                    com.aetherianartificer.townstead.fatigue.ClientEnergyTooltipComponent::new
                            );
                    }
            );
        } catch (Exception ignored) {
            // Dedicated server: no tooltip rendering.
        }
    }
    //?} else {
    /*private static void townstead$registerClientTooltipFactory(Object modBus) {
        // Forge 1.20.1: tooltip component registration not supported
    }
    *///?}

    // Field Post opens client-side directly (FieldPostScreenOpener); only the villager inventory registers.
    private static void townstead$registerMenuScreens(Object modBus) {
        try {
            townstead$requireClient();
            com.aetherianartificer.townstead.client.gui.inventory.VillagerInventoryScreens.register(modBus);
            com.aetherianartificer.townstead.compat.punchy.PunchyArms.register(modBus);
        } catch (Exception ignored) {
            // Dedicated server: no screens to register.
        }
    }

    //? if neoforge {
    private static void townstead$registerBlockEntityRenderers(IEventBus modBus) {
        try {
            townstead$requireClient();
            modBus.addListener(
                    (net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers event) -> {
                            event.registerEntityRenderer(ATTACHMENT_PART.get(),
                                    net.minecraft.client.renderer.entity.NoopRenderer::new);
                            event.registerBlockEntityRenderer(
                                    CALENDAR_BE.get(),
                                    com.aetherianartificer.townstead.client.render.block.CalendarBlockEntityRenderer::new);
                            event.registerBlockEntityRenderer(
                                    SERVING_PLATE_BE.get(),
                                    com.aetherianartificer.townstead.client.render.block.ServingPlateBlockEntityRenderer::new);
                    }
            );
        } catch (Exception ignored) {
            // Dedicated server: no renderers to register.
        }
    }
    //?} else {
    /*private static void townstead$registerBlockEntityRenderers(IEventBus modBus) {
        try {
            townstead$requireClient();
            modBus.addListener(
                    (net.minecraftforge.client.event.EntityRenderersEvent.RegisterRenderers event) -> {
                            event.registerEntityRenderer(ATTACHMENT_PART.get(),
                                    net.minecraft.client.renderer.entity.NoopRenderer::new);
                            event.registerBlockEntityRenderer(
                                    CALENDAR_BE.get(),
                                    com.aetherianartificer.townstead.client.render.block.CalendarBlockEntityRenderer::new);
                            event.registerBlockEntityRenderer(
                                    SERVING_PLATE_BE.get(),
                                    com.aetherianartificer.townstead.client.render.block.ServingPlateBlockEntityRenderer::new);
                    }
            );
        } catch (Exception ignored) {
            // Dedicated server: no renderers to register.
        }
    }
    *///?}

    //? if neoforge {
    private static void townstead$registerAnimationReloadListener(IEventBus modBus) {
        try {
            townstead$requireClient();
            modBus.addListener(
                    (net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent event) ->
                            event.registerReloadListener(
                                    (net.minecraft.server.packs.resources.ResourceManagerReloadListener)
                                            rm -> {
                                                com.aetherianartificer.townstead.client.animation.McaAnimationBridge.onResourcesReloaded();
                                                com.aetherianartificer.townstead.client.input.KeybindDetails.reload(rm); com.aetherianartificer.townstead.client.gui.dialogue.DialogueThemes.reload(rm);
                                                com.aetherianartificer.townstead.client.species.RigAssets.clear();
                                            })
            );
        } catch (Exception ignored) {
            // Dedicated server: no client resource pack stack to track.
        }
    }
    //?} else {
    /*private static void townstead$registerAnimationReloadListener(IEventBus modBus) {
        try {
            townstead$requireClient();
            modBus.addListener(
                    (net.minecraftforge.client.event.RegisterClientReloadListenersEvent event) ->
                            event.registerReloadListener(
                                    (net.minecraft.server.packs.resources.ResourceManagerReloadListener)
                                            rm -> {
                                                com.aetherianartificer.townstead.client.animation.McaAnimationBridge.onResourcesReloaded();
                                                com.aetherianartificer.townstead.client.input.KeybindDetails.reload(rm); com.aetherianartificer.townstead.client.gui.dialogue.DialogueThemes.reload(rm);
                                                com.aetherianartificer.townstead.client.species.RigAssets.clear();
                                            })
            );
        } catch (Exception ignored) {
            // Dedicated server: no client resource pack stack to track.
        }
    }
    *///?}

    private static void townstead$registerClientConfigScreen(ModContainer modContainer) {
        //? if neoforge {
        try {
            townstead$requireClient();
            modContainer.registerConfig(ModConfig.Type.CLIENT, TownsteadConfig.CLIENT_SPEC);
            // Load TownsteadClient via reflection to avoid pulling in client-only
            // imports (ConfigScreenHandler, etc.) on dedicated servers.
            Class<?> clientClass = Class.forName("com.aetherianartificer.townstead.TownsteadClient");
            clientClass.getMethod("registerConfigScreen", ModContainer.class).invoke(null, modContainer);
        } catch (Exception ignored) {
            // Dedicated server: no client config screen.
        }
        //?} else if forge {
        /*modContainer.addConfig(new net.minecraftforge.fml.config.ModConfig(ModConfig.Type.CLIENT, TownsteadConfig.CLIENT_SPEC, modContainer));
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            try {
                Class<?> clientClass = Class.forName("com.aetherianartificer.townstead.TownsteadClient");
                clientClass.getMethod("registerConfigScreen", ModContainer.class).invoke(null, modContainer);
            } catch (Exception ignored) {
                // Client-only bootstrap must not crash mod init.
            }
        });
        *///?}
    }

    //? if neoforge {
    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar(MOD_ID).versioned("17");
        registrar.playToServer(
                com.aetherianartificer.townstead.devlink.BenchLinkActionC2SPayload.TYPE,
                com.aetherianartificer.townstead.devlink.BenchLinkActionC2SPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer sp) {
                        com.aetherianartificer.townstead.devlink.BenchLinkStatus.handleAction(sp, payload);
                    }
                }));
        registrar.playToClient(
                com.aetherianartificer.townstead.devlink.BenchLinkStatusS2CPayload.TYPE,
                com.aetherianartificer.townstead.devlink.BenchLinkStatusS2CPayload.STREAM_CODEC,
                this::handleBenchLinkStatus);
        registrar.playToServer(
                com.aetherianartificer.townstead.story.net.StoryC2SPayload.TYPE,
                com.aetherianartificer.townstead.story.net.StoryC2SPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer sp) {
                        com.aetherianartificer.townstead.story.StoryService.handle(sp, payload);
                    }
                }));
        registrar.playToClient(
                com.aetherianartificer.townstead.story.net.StoryS2CPayload.TYPE,
                com.aetherianartificer.townstead.story.net.StoryS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        com.aetherianartificer.townstead.client.story.StoryClient.handle(payload)));
        registrar.playToClient(
                com.aetherianartificer.townstead.story.net.StoryQuestSyncS2CPayload.TYPE,
                com.aetherianartificer.townstead.story.net.StoryQuestSyncS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        com.aetherianartificer.townstead.client.story.StoryClient.setQuests(payload)));
        boolean thirstAvailable = ThirstBridgeResolver.anyThirstModLoaded();
        registrar.playToClient(
                com.aetherianartificer.townstead.switchboard.SwitchboardOpenS2CPayload.TYPE,
                com.aetherianartificer.townstead.switchboard.SwitchboardOpenS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        com.aetherianartificer.townstead.client.gui.switchboard.SwitchboardScreen.open(payload))
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.rebirth.RebirthRequestC2SPayload.TYPE,
                com.aetherianartificer.townstead.rebirth.RebirthRequestC2SPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer sp) com.aetherianartificer.townstead.rebirth.Rebirth.handleRequest(sp, payload);
                })
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.rebirth.CharacterNamesS2CPayload.TYPE,
                com.aetherianartificer.townstead.rebirth.CharacterNamesS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        com.aetherianartificer.townstead.client.rebirth.CharacterNameClient.set(payload.names()))
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.switchboard.SwitchboardSaveC2SPayload.TYPE,
                com.aetherianartificer.townstead.switchboard.SwitchboardSaveC2SPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer sp)
                        com.aetherianartificer.townstead.switchboard.SwitchboardServer.handleSave(sp, payload);
                })
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.switchboard.SwitchboardRequestC2SPayload.TYPE,
                com.aetherianartificer.townstead.switchboard.SwitchboardRequestC2SPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer sp)
                        com.aetherianartificer.townstead.switchboard.SwitchboardServer.handleRequest(sp);
                })
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.root.RootDiscoveredS2CPayload.TYPE,
                com.aetherianartificer.townstead.root.RootDiscoveredS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        com.aetherianartificer.townstead.client.root.RootDiscoveryToast.show(payload))
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.root.EntityGlowS2CPayload.TYPE,
                com.aetherianartificer.townstead.root.EntityGlowS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        com.aetherianartificer.townstead.client.root.GeneEntityGlow.apply(payload))
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.switchboard.SwitchboardSyncS2CPayload.TYPE,
                com.aetherianartificer.townstead.switchboard.SwitchboardSyncS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(payload::apply)
        );
        registrar.playToClient(
                HungerSyncPayload.TYPE,
                HungerSyncPayload.STREAM_CODEC,
                this::handleHungerSync
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.needs.ConsumableEffectsSyncPayload.TYPE,
                com.aetherianartificer.townstead.needs.ConsumableEffectsSyncPayload.STREAM_CODEC,
                this::handleConsumableEffectsSync
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.culture.DestinyLabelsSyncPayload.TYPE,
                com.aetherianartificer.townstead.culture.DestinyLabelsSyncPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        com.aetherianartificer.townstead.client.DestinyLabels.set(payload.labels()))
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.dialogue.DialogueThemesSyncPayload.TYPE,
                com.aetherianartificer.townstead.dialogue.DialogueThemesSyncPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        com.aetherianartificer.townstead.client.gui.dialogue.DialogueThemes.setServer(payload.themes()))
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.block.haze.HazeKindsSyncPayload.TYPE,
                com.aetherianartificer.townstead.block.haze.HazeKindsSyncPayload.STREAM_CODEC,
                this::handleHazeKindsSync
        );
        if (thirstAvailable) {
            registrar.playToClient(
                    ThirstSyncPayload.TYPE,
                    ThirstSyncPayload.STREAM_CODEC,
                    this::handleThirstSync
            );
        }
        registrar.playToClient(
                FarmStatusSyncPayload.TYPE,
                FarmStatusSyncPayload.STREAM_CODEC,
                this::handleFarmStatusSync
        );
        registrar.playToClient(
                FishermanStatusSyncPayload.TYPE,
                FishermanStatusSyncPayload.STREAM_CODEC,
                this::handleFishermanStatusSync
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.spirit.VillageSpiritSyncPayload.TYPE,
                com.aetherianartificer.townstead.spirit.VillageSpiritSyncPayload.STREAM_CODEC,
                this::handleVillageSpiritSync
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.politics.order.VillageLocksS2CPayload.TYPE,
                com.aetherianartificer.townstead.politics.order.VillageLocksS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(
                        () -> com.aetherianartificer.townstead.politics.order.VillageLocks.accept(payload))
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.quest.QuestGiversS2CPayload.TYPE,
                com.aetherianartificer.townstead.quest.QuestGiversS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(
                        () -> com.aetherianartificer.townstead.quest.QuestGiversS2CPayload.accept(payload))
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.rest.RestSpotsSyncS2CPayload.TYPE,
                com.aetherianartificer.townstead.rest.RestSpotsSyncS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(
                        () -> com.aetherianartificer.townstead.rest.RestSpotsSyncS2CPayload.accept(payload))
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.replace.WildPlateS2CPayload.TYPE,
                com.aetherianartificer.townstead.replace.WildPlateS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(
                        () -> com.aetherianartificer.townstead.replace.WildPlateS2CPayload.accept(payload))
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.replace.WildNameS2CPayload.TYPE,
                com.aetherianartificer.townstead.replace.WildNameS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(
                        () -> com.aetherianartificer.townstead.replace.WildNameS2CPayload.accept(payload))
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.pheno.screen.ScreenEffectS2CPayload.TYPE,
                com.aetherianartificer.townstead.pheno.screen.ScreenEffectS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(
                        () -> com.aetherianartificer.townstead.pheno.screen.ScreenEffectS2CPayload.accept(payload))
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.profession.ProfessionClothingSyncPayload.TYPE,
                com.aetherianartificer.townstead.profession.ProfessionClothingSyncPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(
                        () -> com.aetherianartificer.townstead.profession.ProfessionClothingSyncPayload.accept(payload))
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.pheno.particle.DataParticlesS2CPayload.TYPE,
                com.aetherianartificer.townstead.pheno.particle.DataParticlesS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(
                        () -> com.aetherianartificer.townstead.pheno.particle.DataParticlesS2CPayload.accept(payload))
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.replace.WildCostumeS2CPayload.TYPE,
                com.aetherianartificer.townstead.replace.WildCostumeS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(
                        () -> com.aetherianartificer.townstead.replace.WildCostumeS2CPayload.accept(payload))
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.villager.DrownedPersonS2CPayload.TYPE,
                com.aetherianartificer.townstead.villager.DrownedPersonS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(
                        () -> com.aetherianartificer.townstead.villager.DrownedPersonS2CPayload.accept(payload))
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.spirit.VillageSpiritQueryPayload.TYPE,
                com.aetherianartificer.townstead.spirit.VillageSpiritQueryPayload.STREAM_CODEC,
                this::handleVillageSpiritQuery
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.chronicle.net.ChronicleQueryC2SPayload.TYPE,
                com.aetherianartificer.townstead.chronicle.net.ChronicleQueryC2SPayload.STREAM_CODEC,
                this::handleChronicleQuery
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.chronicle.net.ChronicleShareNewsC2SPayload.TYPE,
                com.aetherianartificer.townstead.chronicle.net.ChronicleShareNewsC2SPayload.STREAM_CODEC,
                this::handleChronicleShareNews
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.chronicle.net.ChroniclePageS2CPayload.TYPE,
                com.aetherianartificer.townstead.chronicle.net.ChroniclePageS2CPayload.STREAM_CODEC,
                this::handleChroniclePage
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.chronicle.net.ChronicleOpenS2CPayload.TYPE,
                com.aetherianartificer.townstead.chronicle.net.ChronicleOpenS2CPayload.STREAM_CODEC,
                this::handleChronicleOpen
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.work.order.net.OrdersSnapshotS2CPayload.TYPE,
                com.aetherianartificer.townstead.work.order.net.OrdersSnapshotS2CPayload.STREAM_CODEC,
                this::handleOrdersSnapshot
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.storage.net.RoomOwnershipSnapshotS2CPayload.TYPE,
                com.aetherianartificer.townstead.storage.net.RoomOwnershipSnapshotS2CPayload.STREAM_CODEC,
                this::handleRoomOwnershipSnapshot
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.storage.net.RoomOwnershipSetC2SPayload.TYPE,
                com.aetherianartificer.townstead.storage.net.RoomOwnershipSetC2SPayload.STREAM_CODEC,
                this::handleRoomOwnershipSet
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.work.order.net.OrderEditC2SPayload.TYPE,
                com.aetherianartificer.townstead.work.order.net.OrderEditC2SPayload.STREAM_CODEC,
                this::handleOrderEdit
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.profession.career.CareerGraphS2CPayload.TYPE,
                com.aetherianartificer.townstead.profession.career.CareerGraphS2CPayload.STREAM_CODEC,
                this::handleCareerTree
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.profession.career.CareerChooseC2SPayload.TYPE,
                com.aetherianartificer.townstead.profession.career.CareerChooseC2SPayload.STREAM_CODEC,
                this::handleCareerChoose
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.profession.career.CareerTreeRequestC2SPayload.TYPE,
                com.aetherianartificer.townstead.profession.career.CareerTreeRequestC2SPayload.STREAM_CODEC,
                this::handleCareerTreeRequest
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.profession.career.CareerVocationC2SPayload.TYPE,
                com.aetherianartificer.townstead.profession.career.CareerVocationC2SPayload.STREAM_CODEC,
                this::handleCareerVocation
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.profession.career.CareerStampC2SPayload.TYPE,
                com.aetherianartificer.townstead.profession.career.CareerStampC2SPayload.STREAM_CODEC,
                this::handleCareerStamp
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.profession.career.CareerFocusC2SPayload.TYPE,
                com.aetherianartificer.townstead.profession.career.CareerFocusC2SPayload.STREAM_CODEC,
                this::handleCareerFocus
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.seal.SealC2SPayload.TYPE,
                com.aetherianartificer.townstead.seal.SealC2SPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer sp) {
                        com.aetherianartificer.townstead.seal.PersonalSeals.choose(sp, payload.device(), payload.dye());
                    }
                })
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.livery.LiveryS2CPayload.TYPE,
                com.aetherianartificer.townstead.livery.LiveryS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        com.aetherianartificer.townstead.client.livery.LiveryClientStore.accept(payload))
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.seal.SealS2CPayload.TYPE,
                com.aetherianartificer.townstead.seal.SealS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        com.aetherianartificer.townstead.client.seal.ClientSeal.set(payload.seal()))
        );
        registrar.playToClient(
                FishermanHookLinkPayload.TYPE,
                FishermanHookLinkPayload.STREAM_CODEC,
                this::handleFishermanHookLink
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.recognition.EnclosureGapS2CPayload.TYPE,
                com.aetherianartificer.townstead.recognition.EnclosureGapS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        com.aetherianartificer.townstead.client.building.EnclosureGapRenderer.show(payload.pos()))
        );
        registrar.playToServer(
                HungerSetPayload.TYPE,
                HungerSetPayload.STREAM_CODEC,
                this::handleHungerSet
        );
        if (thirstAvailable) {
            registrar.playToServer(
                    ThirstSetPayload.TYPE,
                    ThirstSetPayload.STREAM_CODEC,
                    this::handleThirstSet
            );
        }
        registrar.playToClient(
                ShiftSyncPayload.TYPE,
                ShiftSyncPayload.STREAM_CODEC,
                this::handleShiftSync
        );
        registrar.playToServer(
                ShiftSetPayload.TYPE,
                ShiftSetPayload.STREAM_CODEC,
                this::handleShiftSet
        );
        registrar.playToClient(
                ShiftTemplateSyncPayload.TYPE,
                ShiftTemplateSyncPayload.STREAM_CODEC,
                this::handleShiftTemplateSync
        );
        registrar.playToServer(
                ShiftTemplateSavePayload.TYPE,
                ShiftTemplateSavePayload.STREAM_CODEC,
                this::handleShiftTemplateSave
        );
        registrar.playToServer(
                ShiftTemplateDeletePayload.TYPE,
                ShiftTemplateDeletePayload.STREAM_CODEC,
                this::handleShiftTemplateDelete
        );
        registrar.playToServer(
                ShiftTemplateApplyPayload.TYPE,
                ShiftTemplateApplyPayload.STREAM_CODEC,
                this::handleShiftTemplateApply
        );
        registrar.playToClient(
                ShiftWeekSyncPayload.TYPE,
                ShiftWeekSyncPayload.STREAM_CODEC,
                this::handleShiftWeekSync
        );
        registrar.playToServer(
                ShiftWeekSetPayload.TYPE,
                ShiftWeekSetPayload.STREAM_CODEC,
                this::handleShiftWeekSet
        );
        registrar.playToClient(
                WeekPlanSyncPayload.TYPE,
                WeekPlanSyncPayload.STREAM_CODEC,
                this::handleWeekPlanSync
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.clothing.wardrobe.WardrobeSyncPayload.TYPE,
                com.aetherianartificer.townstead.clothing.wardrobe.WardrobeSyncPayload.STREAM_CODEC,
                this::handleWardrobeSync
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.clothing.wardrobe.WardrobeAssignPayload.TYPE,
                com.aetherianartificer.townstead.clothing.wardrobe.WardrobeAssignPayload.STREAM_CODEC,
                this::handleWardrobeAssign
        );
        registrar.playToServer(
                WeekPlanSavePayload.TYPE,
                WeekPlanSavePayload.STREAM_CODEC,
                this::handleWeekPlanSave
        );
        registrar.playToServer(
                WeekPlanDeletePayload.TYPE,
                WeekPlanDeletePayload.STREAM_CODEC,
                this::handleWeekPlanDelete
        );
        registrar.playToServer(
                WeekPlanApplyPayload.TYPE,
                WeekPlanApplyPayload.STREAM_CODEC,
                this::handleWeekPlanApply
        );
        registrar.playToServer(
                ProfessionQueryPayload.TYPE,
                ProfessionQueryPayload.STREAM_CODEC,
                this::handleProfessionQuery
        );
        registrar.playToClient(
                ProfessionSyncPayload.TYPE,
                ProfessionSyncPayload.STREAM_CODEC,
                this::handleProfessionSync
        );
        registrar.playToClient(
                VillageResidentsSyncPayload.TYPE,
                VillageResidentsSyncPayload.STREAM_CODEC,
                this::handleVillageResidentsSync
        );
        registrar.playToServer(
                ProfessionSetPayload.TYPE,
                ProfessionSetPayload.STREAM_CODEC,
                this::handleProfessionSet
        );
        registrar.playToClient(
                FatigueSyncPayload.TYPE,
                FatigueSyncPayload.STREAM_CODEC,
                this::handleFatigueSync
        );
        registrar.playToServer(
                FatigueSetPayload.TYPE,
                FatigueSetPayload.STREAM_CODEC,
                this::handleFatigueSet
        );
        registrar.playToClient(
                TemperatureSyncPayload.TYPE,
                TemperatureSyncPayload.STREAM_CODEC,
                this::handleTemperatureSync
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.naming.PlayerFamiliesS2CPayload.TYPE,
                com.aetherianartificer.townstead.naming.PlayerFamiliesS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        com.aetherianartificer.townstead.naming.NameClientStore.setPlayerFamilies(payload.families()))
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.naming.NamingCatalogS2CPayload.TYPE,
                com.aetherianartificer.townstead.naming.NamingCatalogS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        com.aetherianartificer.townstead.client.naming.NamingCatalogClient.set(payload))
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.naming.NameSyncPayload.TYPE,
                com.aetherianartificer.townstead.naming.NameSyncPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        com.aetherianartificer.townstead.client.naming.NameSyncClient.apply(payload))
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.temperature.ThermometerReadingPayload.TYPE,
                com.aetherianartificer.townstead.temperature.ThermometerReadingPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        com.aetherianartificer.townstead.temperature.ThermometerClient.show(payload))
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.temperature.PlayerEnvironmentPayload.TYPE,
                com.aetherianartificer.townstead.temperature.PlayerEnvironmentPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        com.aetherianartificer.townstead.temperature.PlayerEnvironmentClient.accept(payload))
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.temperature.ThermostatRequestPayload.TYPE,
                com.aetherianartificer.townstead.temperature.ThermostatRequestPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof net.minecraft.server.level.ServerPlayer player)
                        com.aetherianartificer.townstead.temperature.ThermostatInteraction.handle(payload,player);
                })
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.temperature.ThermostatSnapshotPayload.TYPE,
                com.aetherianartificer.townstead.temperature.ThermostatSnapshotPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        com.aetherianartificer.townstead.client.gui.temperature.ThermostatScreen.accept(payload))
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.politics.charter.CharterActionC2SPayload.TYPE,
                com.aetherianartificer.townstead.politics.charter.CharterActionC2SPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof net.minecraft.server.level.ServerPlayer player)
                        com.aetherianartificer.townstead.politics.charter.CharterBellService.handle(payload, player);
                })
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.politics.charter.CharterSnapshotS2CPayload.TYPE,
                com.aetherianartificer.townstead.politics.charter.CharterSnapshotS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        com.aetherianartificer.townstead.client.gui.charter.CharterScreen.accept(payload))
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.politics.charter.CharterCeremonyS2CPayload.TYPE,
                com.aetherianartificer.townstead.politics.charter.CharterCeremonyS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        com.aetherianartificer.townstead.client.gui.charter.CharterCeremonyClient.play(payload))
        );
        registrar.playToServer(
                TemperatureSetPayload.TYPE,
                TemperatureSetPayload.STREAM_CODEC,
                this::handleTemperatureSet
        );
        // Field Post
        registrar.playToServer(
                FieldPostConfigSetPayload.TYPE,
                FieldPostConfigSetPayload.STREAM_CODEC,
                this::handleFieldPostConfigSet
        );
        registrar.playToClient(
                FieldPostConfigSyncPayload.TYPE,
                FieldPostConfigSyncPayload.STREAM_CODEC,
                this::handleFieldPostConfigSync
        );
        registrar.playToClient(
                FieldPostGridSyncPayload.TYPE,
                FieldPostGridSyncPayload.STREAM_CODEC,
                this::handleFieldPostGridSync
        );
        // Traveler's Titles integration
        registrar.playToServer(
                ClientCapsPayload.TYPE,
                ClientCapsPayload.STREAM_CODEC,
                this::handleClientCaps
        );
        registrar.playToClient(
                VillageEnterTitlePayload.TYPE,
                VillageEnterTitlePayload.STREAM_CODEC,
                this::handleVillageEnterTitle
        );
        // Emotecraft animation triggers
        registrar.playToClient(
                com.aetherianartificer.townstead.emote.EmoteTriggerS2CPayload.TYPE,
                com.aetherianartificer.townstead.emote.EmoteTriggerS2CPayload.STREAM_CODEC,
                this::handleEmoteTriggerS2C
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.performance.NativePerformanceS2CPayload.TYPE,
                com.aetherianartificer.townstead.performance.NativePerformanceS2CPayload.STREAM_CODEC,
                this::handleNativePerformanceS2C
        );
        // Expression subsystem payloads.
        registrar.playToClient(
                com.aetherianartificer.townstead.expression.ExpressionCueS2CPayload.TYPE,
                com.aetherianartificer.townstead.expression.ExpressionCueS2CPayload.STREAM_CODEC,
                this::handleExpressionCueS2C
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.emote.EmoteTriggerC2SPayload.TYPE,
                com.aetherianartificer.townstead.emote.EmoteTriggerC2SPayload.STREAM_CODEC,
                this::handleEmoteTriggerC2S
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.reaction.net.GestureNotifyC2SPayload.TYPE,
                com.aetherianartificer.townstead.reaction.net.GestureNotifyC2SPayload.STREAM_CODEC,
                this::handleGestureNotifyC2S
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.reaction.net.DialogueStateC2SPayload.TYPE,
                com.aetherianartificer.townstead.reaction.net.DialogueStateC2SPayload.STREAM_CODEC,
                this::handleDialogueStateC2S
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.calendar.CalendarSyncPayload.TYPE,
                com.aetherianartificer.townstead.calendar.CalendarSyncPayload.STREAM_CODEC,
                this::handleCalendarSync
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.calendar.VillagerLifeSyncPayload.TYPE,
                com.aetherianartificer.townstead.calendar.VillagerLifeSyncPayload.STREAM_CODEC,
                this::handleVillagerLifeSync
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.calendar.VillagerLifeRequestC2SPayload.TYPE,
                com.aetherianartificer.townstead.calendar.VillagerLifeRequestC2SPayload.STREAM_CODEC,
                this::handleVillagerLifeRequest
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.villager.TownsteadEditorCommitPayload.TYPE,
                com.aetherianartificer.townstead.villager.TownsteadEditorCommitPayload.STREAM_CODEC,
                this::handleTownsteadEditorCommit
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.calendar.CalendarStampSyncPayload.TYPE,
                com.aetherianartificer.townstead.calendar.CalendarStampSyncPayload.STREAM_CODEC,
                this::handleStampSync
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.calendar.CalendarStampActionC2SPayload.TYPE,
                com.aetherianartificer.townstead.calendar.CalendarStampActionC2SPayload.STREAM_CODEC,
                this::handleStampAction
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.root.RootSetC2SPayload.TYPE,
                com.aetherianartificer.townstead.root.RootSetC2SPayload.STREAM_CODEC,
                this::handleRootSet
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.root.RootFoundingC2SPayload.TYPE,
                com.aetherianartificer.townstead.root.RootFoundingC2SPayload.STREAM_CODEC,
                this::handleRootFounding
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.root.RootFoundingS2CPayload.TYPE,
                com.aetherianartificer.townstead.root.RootFoundingS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        com.aetherianartificer.townstead.client.root.RootFoundingClient.accept(payload))
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.inventory.VillagerCurioRenderC2SPayload.TYPE,
                com.aetherianartificer.townstead.inventory.VillagerCurioRenderC2SPayload.STREAM_CODEC,
                this::handleVillagerCurioRender
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.inventory.VillagerCurioRenderS2CPayload.TYPE,
                com.aetherianartificer.townstead.inventory.VillagerCurioRenderS2CPayload.STREAM_CODEC,
                this::handleVillagerCurioRenderSync
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.root.SetGeneVariantC2SPayload.TYPE,
                com.aetherianartificer.townstead.root.SetGeneVariantC2SPayload.STREAM_CODEC,
                this::handleSetGeneVariant
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.root.CommitRootGenesC2SPayload.TYPE,
                com.aetherianartificer.townstead.root.CommitRootGenesC2SPayload.STREAM_CODEC,
                this::handleCommitRootGenes
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.root.RootCountsC2SPayload.TYPE,
                com.aetherianartificer.townstead.root.RootCountsC2SPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer sp) com.aetherianartificer.townstead.root.RootCountsC2SPayload.handle(sp, payload);
                })
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.aspect.AspectC2SPayload.TYPE,
                com.aetherianartificer.townstead.aspect.AspectC2SPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer sp) com.aetherianartificer.townstead.aspect.AspectC2SPayload.handle(sp, payload);
                })
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.root.attachment.BodyPartLostS2CPayload.TYPE,
                com.aetherianartificer.townstead.root.attachment.BodyPartLostS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        com.aetherianartificer.townstead.client.attachment.FallingPieces.want(payload.entityId(), payload.attachment(), payload.piece()))
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.root.attachment.BodyPartsS2CPayload.TYPE,
                com.aetherianartificer.townstead.root.attachment.BodyPartsS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        com.aetherianartificer.townstead.client.attachment.BodyPartsClient.receive(payload))
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.root.attachment.BodyValuesS2CPayload.TYPE,
                com.aetherianartificer.townstead.root.attachment.BodyValuesS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        com.aetherianartificer.townstead.root.attachment.BodyValues.receive(payload.entityId(), payload.values()))
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.pheno.state.StateFormS2CPayload.TYPE,
                com.aetherianartificer.townstead.pheno.state.StateFormS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        com.aetherianartificer.townstead.client.state.StateFormClient.set(payload.entityId(), payload.rig(), payload.talk(), payload.variants()))
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.story.net.StoryCallS2CPayload.TYPE,
                com.aetherianartificer.townstead.story.net.StoryCallS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        com.aetherianartificer.townstead.client.story.StoryCallMarks.set(payload.entityId(), payload.state()))
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.persona.PersonaMenuC2SPayload.TYPE,
                com.aetherianartificer.townstead.persona.PersonaMenuC2SPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer sp) com.aetherianartificer.townstead.persona.PersonaMenuC2SPayload.handle(sp, payload);
                })
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.persona.PersonaMenuS2CPayload.TYPE,
                com.aetherianartificer.townstead.persona.PersonaMenuS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        com.aetherianartificer.townstead.client.persona.PersonaMenuClient.accept(payload.entityId(), payload.persona()))
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.root.RootCountsS2CPayload.TYPE,
                com.aetherianartificer.townstead.root.RootCountsS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        com.aetherianartificer.townstead.client.root.RootWorldCounts.accept(payload.counts()))
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.aspect.AspectS2CPayload.TYPE,
                com.aetherianartificer.townstead.aspect.AspectS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        com.aetherianartificer.townstead.client.gui.aspect.AspectPage.accept(payload))
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.compat.vampirism.VampirismTasksS2CPayload.TYPE,
                com.aetherianartificer.townstead.compat.vampirism.VampirismTasksS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        com.aetherianartificer.townstead.client.gui.quest.adapter.VampirismTaskProvider.accept(payload))
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.compat.vampirism.VampirismTaskMenuC2SPayload.TYPE,
                com.aetherianartificer.townstead.compat.vampirism.VampirismTaskMenuC2SPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer sp) com.aetherianartificer.townstead.compat.vampirism.VampirismTaskMenuC2SPayload.handle(sp, payload);
                })
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.root.SetPersonalityC2SPayload.TYPE,
                com.aetherianartificer.townstead.root.SetPersonalityC2SPayload.STREAM_CODEC,
                this::handleSetPersonality
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.root.ability.ActivateAbilityC2SPayload.TYPE,
                com.aetherianartificer.townstead.root.ability.ActivateAbilityC2SPayload.STREAM_CODEC,
                this::handleActivateAbility
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.root.ability.AbilityViewRequestC2SPayload.TYPE,
                com.aetherianartificer.townstead.root.ability.AbilityViewRequestC2SPayload.STREAM_CODEC,
                this::handleAbilityViewRequest
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.root.ability.AbilityLoadoutS2CPayload.TYPE,
                com.aetherianartificer.townstead.root.ability.AbilityLoadoutS2CPayload.STREAM_CODEC,
                Townstead::handleAbilityLoadoutSync
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.root.ability.AbilityLoadoutC2SPayload.TYPE,
                com.aetherianartificer.townstead.root.ability.AbilityLoadoutC2SPayload.STREAM_CODEC,
                this::handleAbilityLoadout
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.root.trigger.KeyPressC2SPayload.TYPE,
                com.aetherianartificer.townstead.root.trigger.KeyPressC2SPayload.STREAM_CODEC,
                this::handleKeyPress
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.root.RootSyncS2CPayload.TYPE,
                com.aetherianartificer.townstead.root.RootSyncS2CPayload.STREAM_CODEC,
                this::handleRootSync
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.compat.cybernetics.FaceplateDisguiseS2CPayload.TYPE,
                com.aetherianartificer.townstead.compat.cybernetics.FaceplateDisguiseS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        com.aetherianartificer.townstead.compat.cybernetics.FaceplateDisguiseClient.set(
                                payload.entityId(), payload.worn(), payload.shown()))
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.root.RootIconsS2CPayload.TYPE,
                com.aetherianartificer.townstead.root.RootIconsS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        com.aetherianartificer.townstead.client.root.RootIcons.render(payload.id(), payload.rolls()))
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.root.ExpressedGenesS2CPayload.TYPE,
                com.aetherianartificer.townstead.root.ExpressedGenesS2CPayload.STREAM_CODEC,
                this::handleExpressedGenesSync
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.root.ability.ResourceSyncS2CPayload.TYPE,
                com.aetherianartificer.townstead.root.ability.ResourceSyncS2CPayload.STREAM_CODEC,
                this::handleResourceSync
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.root.ability.AbilityTogglesS2CPayload.TYPE,
                com.aetherianartificer.townstead.root.ability.AbilityTogglesS2CPayload.STREAM_CODEC,
                this::handleAbilityTogglesSync
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.pheno.cosmetic.CosmeticWearS2CPayload.TYPE,
                com.aetherianartificer.townstead.pheno.cosmetic.CosmeticWearS2CPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() ->
                        com.aetherianartificer.townstead.pheno.cosmetic.CosmeticClientBridge.apply(payload))
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.root.fx.OverlayActiveS2CPayload.TYPE,
                com.aetherianartificer.townstead.root.fx.OverlayActiveS2CPayload.STREAM_CODEC,
                this::handleOverlayActiveSync
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.root.attachment.AttachmentManifestS2CPayload.TYPE,
                com.aetherianartificer.townstead.root.attachment.AttachmentManifestS2CPayload.STREAM_CODEC,
                this::handleAttachmentManifest
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.root.attachment.AttachmentRequestC2SPayload.TYPE,
                com.aetherianartificer.townstead.root.attachment.AttachmentRequestC2SPayload.STREAM_CODEC,
                this::handleAttachmentRequest
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.root.attachment.AttachmentChunkS2CPayload.TYPE,
                com.aetherianartificer.townstead.root.attachment.AttachmentChunkS2CPayload.STREAM_CODEC,
                this::handleAttachmentChunk
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.root.RootCatalogSyncPayload.TYPE,
                com.aetherianartificer.townstead.root.RootCatalogSyncPayload.STREAM_CODEC,
                this::handleRootCatalogSync
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.root.HeritageRequestC2SPayload.TYPE,
                com.aetherianartificer.townstead.root.HeritageRequestC2SPayload.STREAM_CODEC,
                this::handleHeritageRequest
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.root.HeritageSyncPayload.TYPE,
                com.aetherianartificer.townstead.root.HeritageSyncPayload.STREAM_CODEC,
                this::handleHeritageSync
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.client.catalog.CatalogSyncS2CPayload.TYPE,
                com.aetherianartificer.townstead.client.catalog.CatalogSyncS2CPayload.STREAM_CODEC,
                this::handleCatalogSync
        );
        registrar.playToServer(
                com.aetherianartificer.townstead.building.pin.BuildingPinSetC2SPayload.TYPE,
                com.aetherianartificer.townstead.building.pin.BuildingPinSetC2SPayload.STREAM_CODEC,
                this::handleBuildingPinSet
        );
        registrar.playToClient(
                com.aetherianartificer.townstead.building.pin.BuildingPinProgressS2CPayload.TYPE,
                com.aetherianartificer.townstead.building.pin.BuildingPinProgressS2CPayload.STREAM_CODEC,
                this::handleBuildingPinProgress
        );
    }

    private void handleHeritageRequest(
            com.aetherianartificer.townstead.root.HeritageRequestC2SPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) return;
            VillagerEntityMCA villager = townstead$findVillager(sp.getServer(), payload.villagerUuid());
            PacketDistributor.sendToPlayer(sp,
                    com.aetherianartificer.townstead.root.HeritageView.forRequest(sp, villager, payload.villagerUuid()));
        });
    }

    private void handleHeritageSync(
            com.aetherianartificer.townstead.root.HeritageSyncPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() ->
                com.aetherianartificer.townstead.client.root.HeritageClientStore.setFrom(payload));
    }

    private void handleCalendarSync(
            com.aetherianartificer.townstead.calendar.CalendarSyncPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() -> com.aetherianartificer.townstead.calendar.CalendarClientStore.setFrom(payload));
    }

    private void handleStampSync(
            com.aetherianartificer.townstead.calendar.CalendarStampSyncPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() -> com.aetherianartificer.townstead.calendar.CalendarStampClientStore.setFrom(payload));
    }

    private void handleStampAction(
            com.aetherianartificer.townstead.calendar.CalendarStampActionC2SPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) return;
            if (com.aetherianartificer.townstead.calendar.CalendarStampServer.apply(sp, payload)) {
                townstead$broadcastStampSync(sp.getServer());
            }
        });
    }

    private void handleVillagerLifeSync(
            com.aetherianartificer.townstead.calendar.VillagerLifeSyncPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() -> com.aetherianartificer.townstead.calendar.LifeClientStore.setFrom(payload));
    }

    private void handleVillagerLifeRequest(
            com.aetherianartificer.townstead.calendar.VillagerLifeRequestC2SPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) return;
            VillagerEntityMCA villager = townstead$findPerson(sp.getServer(), payload.villagerUuid());
            if (villager == null) return;
            com.aetherianartificer.townstead.naming.NameSyncTarget.syncToPlayer(sp, villager);
            net.minecraft.server.MinecraftServer server = villager.getServer();
            if (server != null) {
                com.aetherianartificer.townstead.calendar.VillagerLifeStamper.ensureStamped(villager, server);
            }
            com.aetherianartificer.townstead.calendar.VillagerLifeSyncPayload sync = townstead$lifeSync(villager, sp);
            // Re-key to the editor's preview entity so its client-side lookups match.
            if (sync != null) PacketDistributor.sendToPlayer(sp, sync.withEntityId(payload.previewEntityId()));
        });
    }

    private void handleTownsteadEditorCommit(
            com.aetherianartificer.townstead.villager.TownsteadEditorCommitPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) return;
            com.aetherianartificer.townstead.villager.TownsteadEditorCommitServer.Result result =
                    com.aetherianartificer.townstead.villager.TownsteadEditorCommitServer.apply(sp, payload);
            if (result == null) return;
            if (result.hungerSync() != null) {
                PacketDistributor.sendToPlayer(sp, result.hungerSync());
                PacketDistributor.sendToPlayersTrackingEntity(result.villager(), result.hungerSync());
            }
            if (result.thirstSync() != null) {
                PacketDistributor.sendToPlayer(sp, result.thirstSync());
                PacketDistributor.sendToPlayersTrackingEntity(result.villager(), result.thirstSync());
            }
            if (result.fatigueSync() != null) {
                PacketDistributor.sendToPlayer(sp, result.fatigueSync());
                PacketDistributor.sendToPlayersTrackingEntity(result.villager(), result.fatigueSync());
            }
            if (result.lifeSync() != null) {
                PacketDistributor.sendToPlayer(sp, result.lifeSync());
                PacketDistributor.sendToPlayersTrackingEntity(result.villager(), result.lifeSync());
            }
        });
    }

    private void handleBenchLinkStatus(
            com.aetherianartificer.townstead.devlink.BenchLinkStatusS2CPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() -> com.aetherianartificer.townstead.client.devlink.BenchLinkClient.onStatus(payload));
    }

    private void handleRootSet(
            com.aetherianartificer.townstead.root.RootSetC2SPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) return;
            com.aetherianartificer.townstead.root.RootServerLogic.Result result =
                    com.aetherianartificer.townstead.root.RootServerLogic.applyOrRequest(
                            sp, payload.entityId(), payload.rootId());
            if (result != null) syncRootResult(sp, result);
        });
    }

    private void handleRootFounding(
            com.aetherianartificer.townstead.root.RootFoundingC2SPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) return;
            com.aetherianartificer.townstead.root.RootFoundings.Answer answer =
                    com.aetherianartificer.townstead.root.RootFoundings.handle(sp, payload);
            if (answer.result() != null) syncRootResult(sp, answer.result());
            PacketDistributor.sendToPlayer(sp, answer.reply());
        });
    }

    /** Tells the setter and everyone tracking the target about a root change, with its new genes and life. */
    private void syncRootResult(ServerPlayer sp, com.aetherianartificer.townstead.root.RootServerLogic.Result result) {
        com.aetherianartificer.townstead.root.RootSyncS2CPayload sync =
                new com.aetherianartificer.townstead.root.RootSyncS2CPayload(result.targetId(), result.rootId());
        PacketDistributor.sendToPlayer(sp, sync);
        if (result.targetId() != com.aetherianartificer.townstead.root.RootSetC2SPayload.SELF) {
            Entity tracked = sp.serverLevel().getEntity(result.targetId());
            if (tracked != null) {
                PacketDistributor.sendToPlayersTrackingEntity(tracked, sync);
                if (tracked instanceof net.minecraft.world.entity.LivingEntity living) {
                    com.aetherianartificer.townstead.root.ExpressedGenesS2CPayload genes =
                            com.aetherianartificer.townstead.root.ExpressedGenesS2CPayload.forEntity(tracked.getId(), living);
                    PacketDistributor.sendToPlayer(sp, genes);
                    PacketDistributor.sendToPlayersTrackingEntity(tracked, genes);
                }
                // The root change re-rolls the villager's personality (and life-stage-derived
                // fields); push a fresh life sync so the inspector/editor reflect it immediately
                // instead of waiting for the next periodic broadcast.
                if (tracked instanceof VillagerEntityMCA villager) {
                    com.aetherianartificer.townstead.calendar.VillagerLifeSyncPayload lifeSync = townstead$lifeSync(villager, sp);
                    if (lifeSync != null) {
                        PacketDistributor.sendToPlayer(sp, lifeSync);
                        PacketDistributor.sendToPlayersTrackingEntity(villager, lifeSync);
                    }
                }
            }
        } else {
            // Self-origin change: also re-key by the player's network id so their own
            // model (sent to themselves) and bystanders' views (tracking sync) re-tint.
            com.aetherianartificer.townstead.root.RootSyncS2CPayload entitySync =
                    new com.aetherianartificer.townstead.root.RootSyncS2CPayload(sp.getId(), result.rootId());
            PacketDistributor.sendToPlayer(sp, entitySync);
            PacketDistributor.sendToPlayersTrackingEntity(sp, entitySync);
            com.aetherianartificer.townstead.root.ExpressedGenesS2CPayload selfGenes =
                    com.aetherianartificer.townstead.root.ExpressedGenesS2CPayload.forEntity(sp.getId(), sp);
            PacketDistributor.sendToPlayer(sp, selfGenes);
            PacketDistributor.sendToPlayersTrackingEntity(sp, selfGenes);
        }
    }

    private void handleSetGeneVariant(
            com.aetherianartificer.townstead.root.SetGeneVariantC2SPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) return;
            int target = com.aetherianartificer.townstead.root.RootServerLogic.setVariant(
                    sp, payload.entityId(), payload.geneId(), payload.variantId());
            if (target == com.aetherianartificer.townstead.root.RootSetC2SPayload.NONE) return;
            Entity entity = sp.serverLevel().getEntity(target);
            if (entity instanceof net.minecraft.world.entity.LivingEntity living) {
                com.aetherianartificer.townstead.root.ExpressedGenesS2CPayload genes =
                        com.aetherianartificer.townstead.root.ExpressedGenesS2CPayload.forEntity(target, living);
                PacketDistributor.sendToPlayer(sp, genes);
                PacketDistributor.sendToPlayersTrackingEntity(entity, genes);
            }
        });
    }

    private void handleCommitRootGenes(
            com.aetherianartificer.townstead.root.CommitRootGenesC2SPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) return;
            com.aetherianartificer.townstead.root.RootServerLogic.commitGenes(
                    sp, payload.entityId(), payload.genes(), payload.hairColor());
        });
    }

    private void handleSetPersonality(
            com.aetherianartificer.townstead.root.SetPersonalityC2SPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) return;
            int target = com.aetherianartificer.townstead.root.RootServerLogic.setPersonality(
                    sp, payload.entityId(), payload.ref());
            if (target == com.aetherianartificer.townstead.root.RootSetC2SPayload.NONE) return;
            Entity entity = sp.serverLevel().getEntity(target);
            if (entity instanceof VillagerEntityMCA villager) {
                com.aetherianartificer.townstead.calendar.VillagerLifeSyncPayload lifeSync = townstead$lifeSync(villager, sp);
                if (lifeSync != null) {
                    PacketDistributor.sendToPlayer(sp, lifeSync);
                    PacketDistributor.sendToPlayersTrackingEntity(villager, lifeSync);
                }
            }
        });
    }

    private void handleActivateAbility(
            com.aetherianartificer.townstead.root.ability.ActivateAbilityC2SPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer sp) {
                com.aetherianartificer.townstead.root.ability.ActiveAbilities.activate(sp, payload.slot());
            }
        });
    }

    private static void handleAbilityLoadoutSync(
            com.aetherianartificer.townstead.root.ability.AbilityLoadoutS2CPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() ->
                com.aetherianartificer.townstead.client.root.ClientAbilityLoadout.accept(payload));
    }

    private void handleAbilityViewRequest(
            com.aetherianartificer.townstead.root.ability.AbilityViewRequestC2SPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer sp) {
                com.aetherianartificer.townstead.root.ability.ActiveAbilities.syncView(sp);
            }
        });
    }

    private void handleAbilityLoadout(
            com.aetherianartificer.townstead.root.ability.AbilityLoadoutC2SPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer sp) {
                com.aetherianartificer.townstead.root.ability.ActiveAbilities.prepare(sp, payload.bySlot());
            }
        });
    }

    private void handleKeyPress(
            com.aetherianartificer.townstead.root.trigger.KeyPressC2SPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer sp) {
                com.aetherianartificer.townstead.root.trigger.GeneTriggers.firePress(sp, payload.key());
            }
        });
    }

    private void handleRootSync(
            com.aetherianartificer.townstead.root.RootSyncS2CPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() ->
                com.aetherianartificer.townstead.client.root.RootClientStore.set(payload.entityId(), payload.rootId()));
    }

    private void handleExpressedGenesSync(
            com.aetherianartificer.townstead.root.ExpressedGenesS2CPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() ->
                com.aetherianartificer.townstead.client.root.RootClientStore.setExpressed(
                        payload.entityId(), payload.genes(), payload.hair(), payload.hairColorRanges(),
                        payload.hairColors(), payload.hairGradients()));
    }

    private void handleResourceSync(
            com.aetherianartificer.townstead.root.ability.ResourceSyncS2CPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() ->
                com.aetherianartificer.townstead.client.root.ResourceClientStore.set(payload.bars()));
    }

    private void handleAbilityTogglesSync(
            com.aetherianartificer.townstead.root.ability.AbilityTogglesS2CPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() ->
                com.aetherianartificer.townstead.client.root.RootClientStore.setToggles(
                        payload.entityId(), payload.geneIds()));
    }

    private void handleOverlayActiveSync(
            com.aetherianartificer.townstead.root.fx.OverlayActiveS2CPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() ->
                com.aetherianartificer.townstead.client.root.OverlayClientStore.set(payload.geneIds()));
    }

    private void handleAttachmentManifest(
            com.aetherianartificer.townstead.root.attachment.AttachmentManifestS2CPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() ->
                com.aetherianartificer.townstead.client.attachment.AttachmentClient.onManifest(
                        payload.defs(), payload.slots(), payload.namedTextures(), payload.namedGeo(),
                        payload.namedAnimations()));
    }

    private void handleAttachmentChunk(
            com.aetherianartificer.townstead.root.attachment.AttachmentChunkS2CPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() ->
                com.aetherianartificer.townstead.client.attachment.AttachmentClient.onChunk(
                        payload.sha1(), payload.index(), payload.total(), payload.kind(), payload.data()));
    }

    private void handleAttachmentRequest(
            com.aetherianartificer.townstead.root.attachment.AttachmentRequestC2SPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer sp) {
                com.aetherianartificer.townstead.root.attachment.AttachmentSync.handleRequest(sp, payload.hashes());
            }
        });
    }

    private void handleVillagerCurioRender(
            com.aetherianartificer.townstead.inventory.VillagerCurioRenderC2SPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer sp) {
                com.aetherianartificer.townstead.inventory.VillagerCurioRender.toggle(sp, payload);
            }
        });
    }

    private void handleVillagerCurioRenderSync(
            com.aetherianartificer.townstead.inventory.VillagerCurioRenderS2CPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() ->
                com.aetherianartificer.townstead.client.gui.inventory.VillagerCurioRenderClient.apply(payload));
    }

    private void handleRootCatalogSync(
            com.aetherianartificer.townstead.root.RootCatalogSyncPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() ->
                com.aetherianartificer.townstead.client.root.RootCatalogClient.setFrom(payload));
    }

    private void handleCatalogSync(
            com.aetherianartificer.townstead.client.catalog.CatalogSyncS2CPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() ->
                com.aetherianartificer.townstead.client.catalog.CatalogDataLoader.applySynced(payload));
    }

    private void handleBuildingPinSet(
            com.aetherianartificer.townstead.building.pin.BuildingPinSetC2SPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer sp) {
                com.aetherianartificer.townstead.building.pin.BuildingPinService.set(sp, payload.buildingType());
            }
        });
    }

    private void handleBuildingPinProgress(
            com.aetherianartificer.townstead.building.pin.BuildingPinProgressS2CPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() ->
                com.aetherianartificer.townstead.client.building.BuildingPinClientStore.setFrom(payload));
    }

    private void handleDialogueStateC2S(
            com.aetherianartificer.townstead.reaction.net.DialogueStateC2SPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) return;
            Entity target = sp.serverLevel().getEntity(payload.villagerEntityId());
            if (!(target instanceof net.minecraft.world.entity.LivingEntity villager)) return;
            long gameTime = sp.serverLevel().getGameTime();
            if (payload.isOpen()) {
                com.aetherianartificer.townstead.reaction.trigger.event.DialogueStateTracker.onOpen(
                        villager, sp, gameTime);
            } else {
                com.aetherianartificer.townstead.reaction.trigger.event.DialogueStateTracker.onClose(
                        villager, sp, gameTime);
            }
        });
    }

    private void handleGestureNotifyC2S(
            com.aetherianartificer.townstead.reaction.net.GestureNotifyC2SPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) return;
            com.aetherianartificer.townstead.reaction.trigger.event.GestureBroadcaster.broadcast(
                    sp.serverLevel(), sp, payload.emoteName());
        });
    }

    private void handleEmoteTriggerS2C(
            com.aetherianartificer.townstead.emote.EmoteTriggerS2CPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() ->
                com.aetherianartificer.townstead.client.animation.emote.EmoteClientHandler.handle(payload));
    }

    private void handleEmoteTriggerC2S(
            com.aetherianartificer.townstead.emote.EmoteTriggerC2SPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) return;
            Entity target = sp.serverLevel().getEntity(payload.targetEntityId());
            if (!(target instanceof net.conczin.mca.entity.VillagerEntityMCA)
                    && !(target instanceof net.minecraft.world.entity.player.Player)) return;
            net.minecraft.resources.ResourceLocation id;
            try {
                id = net.minecraft.resources.ResourceLocation.parse(payload.emoteId());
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
        });
    }

    private void handleClientCaps(ClientCapsPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) return;
            ClientCapsStore.setTravelersTitles(sp.getUUID(), payload.hasTravelersTitles());
        });
    }

    private void handleVillageEnterTitle(VillageEnterTitlePayload payload, IPayloadContext context) {
        context.enqueueWork(() ->
                com.aetherianartificer.townstead.compat.travelerstitles.TravelersTitlesBridge
                        .displayVillageTitle(payload.title(), payload.population(), payload.subtitleKey()));
    }

    private void handleHungerSync(HungerSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> HungerClientStore.set(
                payload.entityId(),
                payload.hunger(),
                payload.farmerTier(),
                payload.farmerXp(),
                payload.farmerXpToNext(),
                payload.cookTier(),
                payload.cookXp(),
                payload.cookXpToNext(),
                payload.careerTier()
        ));
    }

    private void handleConsumableEffectsSync(
            com.aetherianartificer.townstead.needs.ConsumableEffectsSyncPayload payload,
            IPayloadContext context) {
        context.enqueueWork(() ->
                com.aetherianartificer.townstead.needs.ConsumableEffectsClientStore.setFrom(payload));
    }

    private void handleHazeKindsSync(com.aetherianartificer.townstead.block.haze.HazeKindsSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> com.aetherianartificer.townstead.client.haze.HazeClient.apply(payload));
    }

    private void handleThirstSync(ThirstSyncPayload payload, IPayloadContext context) {
        if (!ThirstBridgeResolver.isActive()) return;
        context.enqueueWork(() -> ThirstClientStore.set(
                payload.entityId(),
                payload.thirst(),
                payload.quenched()
        ));
    }

    private void handleFarmStatusSync(FarmStatusSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> HungerClientStore.setFarmBlockedReason(payload.entityId(), payload.blockedReasonId()));
    }

    private void handleFishermanStatusSync(FishermanStatusSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> HungerClientStore.setFishermanBlockedReason(payload.entityId(), payload.blockedReasonId()));
    }

    private void handleVillageSpiritSync(com.aetherianartificer.townstead.spirit.VillageSpiritSyncPayload payload,
                                         IPayloadContext context) {
        context.enqueueWork(() -> com.aetherianartificer.townstead.spirit.ClientVillageSpiritStore.put(payload));
    }

    private void handleChronicleQuery(com.aetherianartificer.townstead.chronicle.net.ChronicleQueryC2SPayload payload,
                                      IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer sp) {
                com.aetherianartificer.townstead.chronicle.net.ChronicleQueryHandler.handleQuery(sp, payload);
            }
        });
    }

    private void handleChronicleShareNews(com.aetherianartificer.townstead.chronicle.net.ChronicleShareNewsC2SPayload payload,
                                          IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer sp) {
                com.aetherianartificer.townstead.chronicle.net.ChronicleQueryHandler.handleShareNews(sp, payload);
            }
        });
    }

    private void handleChroniclePage(com.aetherianartificer.townstead.chronicle.net.ChroniclePageS2CPayload payload,
                                     IPayloadContext context) {
        context.enqueueWork(() ->
                com.aetherianartificer.townstead.client.chronicle.ChronicleClientStore.put(payload));
    }

    private void handleOrdersSnapshot(com.aetherianartificer.townstead.work.order.net.OrdersSnapshotS2CPayload payload,
                                      IPayloadContext context) {
        context.enqueueWork(() ->
                com.aetherianartificer.townstead.client.gui.orders.OrdersScreen.openOrUpdate(payload));
    }

    private void handleRoomOwnershipSnapshot(
            com.aetherianartificer.townstead.storage.net.RoomOwnershipSnapshotS2CPayload payload,
            IPayloadContext context) {
        context.enqueueWork(() ->
                com.aetherianartificer.townstead.client.gui.storage.RoomOwnershipScreenOpener
                        .open(payload));
    }

    private void handleRoomOwnershipSet(
            com.aetherianartificer.townstead.storage.net.RoomOwnershipSetC2SPayload payload,
            IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                com.aetherianartificer.townstead.storage.RoomOwnershipService.apply(player, payload);
            }
        });
    }

    private void handleOrderEdit(com.aetherianartificer.townstead.work.order.net.OrderEditC2SPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof net.minecraft.server.level.ServerPlayer player) {
                com.aetherianartificer.townstead.work.order.OrdersOpener.edit(player, payload);
            }
        });
    }

    private void handleChronicleOpen(com.aetherianartificer.townstead.chronicle.net.ChronicleOpenS2CPayload payload,
                                     IPayloadContext context) {
        context.enqueueWork(() ->
                com.aetherianartificer.townstead.client.gui.chronicle.ChronicleScreen.openArchive(payload.villageName()));
    }

    private void handleCareerTree(com.aetherianartificer.townstead.profession.career.CareerGraphS2CPayload payload,
                                  IPayloadContext context) {
        context.enqueueWork(() ->
                com.aetherianartificer.townstead.client.gui.career.CareerScreen.openOrUpdate(payload));
    }

    private void handleCareerChoose(com.aetherianartificer.townstead.profession.career.CareerChooseC2SPayload payload,
                                    IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer sp) {
                com.aetherianartificer.townstead.profession.career.CareerTreeOpener.handleChoose(
                        sp, payload.skillId());
            }
        });
    }

    private void handleCareerTreeRequest(
            com.aetherianartificer.townstead.profession.career.CareerTreeRequestC2SPayload payload,
            IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer sp) {
                com.aetherianartificer.townstead.profession.career.CareerTreeOpener.handleRequest(
                        sp, payload.villagerId());
            }
        });
    }

    private void handleCareerVocation(
            com.aetherianartificer.townstead.profession.career.CareerVocationC2SPayload payload,
            IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer sp) {
                com.aetherianartificer.townstead.profession.career.CareerTreeOpener.handleVocation(
                        sp, payload.careerId());
            }
        });
    }

    private void handleCareerStamp(
            com.aetherianartificer.townstead.profession.career.CareerStampC2SPayload payload,
            IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer sp) {
                com.aetherianartificer.townstead.profession.career.CareerTreeOpener.handleStamp(
                        sp, payload.skillId(), payload.x(), payload.y(), payload.rotation(),
                        payload.textureId(), payload.sourcePack(), payload.label());
            }
        });
    }

    private void handleCareerFocus(
            com.aetherianartificer.townstead.profession.career.CareerFocusC2SPayload payload,
            IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer sp) {
                com.aetherianartificer.townstead.profession.career.CareerTreeOpener.handleFocus(
                        sp, payload.careerId());
            }
        });
    }

    private void handleVillageSpiritQuery(com.aetherianartificer.townstead.spirit.VillageSpiritQueryPayload payload,
                                          IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) return;
            Optional<Village> village = Village.findNearest(sp);
            if (village.isEmpty()) return;
            com.aetherianartificer.townstead.spirit.VillageSpiritQueryScheduler.enqueue(
                    sp.serverLevel(), village.get(), sp);
        });
    }

    private void handleFishermanHookLink(FishermanHookLinkPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            FishermanHookLinkStore.link(payload.hookEntityId(), payload.villagerEntityId(),
                    payload.x(), payload.y(), payload.z());
            if (Switchboard.get(TownsteadConfig.DEBUG_VILLAGER_AI)) {
                LOGGER.info("[Fisherman] client got hook-link hookId={} villagerId={}", payload.hookEntityId(), payload.villagerEntityId());
            }
        });
    }

    private void handleHungerSet(HungerSetPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) return;
            Entity entity = sp.serverLevel().getEntity(payload.entityId());
            if (!(entity instanceof VillagerEntityMCA villager)) return;

            TownsteadVillager state = TownsteadVillagers.get(villager);
            int currentHunger = state.needs().hunger();

            // hunger == -1 is a query: respond with current value, don't modify
            if (payload.hunger() == -1) {
                PacketDistributor.sendToPlayer(sp, townstead$hungerSync(villager, state.needs().hungerTag()));
                return;
            }

            int newHunger = payload.hunger();
            LOGGER.debug("HungerSet packet: entityId={}, target={}", payload.entityId(), newHunger);
            state.needs().setHunger(newHunger);
            // Reset saturation when increasing (for clean testing); leave it when decreasing
            if (newHunger > currentHunger) {
                state.needs().setSaturation(Math.min(newHunger, HungerData.MAX_SATURATION));
            }
            state.needs().setHungerExhaustion(0f);
            HungerSyncPayload sync = townstead$hungerSync(villager, state.needs().hungerTag());
            PacketDistributor.sendToPlayer(sp, sync);
            PacketDistributor.sendToPlayersTrackingEntity(villager, sync);
            int syncedHunger = sync.hunger();
            LOGGER.debug("Hunger set: {} -> {}", currentHunger, syncedHunger);
        });
    }

    private void handleThirstSet(ThirstSetPayload payload, IPayloadContext context) {
        if (!ThirstBridgeResolver.isActive()) return;
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) return;
            Entity entity = sp.serverLevel().getEntity(payload.entityId());
            if (!(entity instanceof VillagerEntityMCA villager)) return;

            TownsteadVillager state = TownsteadVillagers.get(villager);
            int currentThirst = state.needs().thirst();

            if (payload.thirst() == -1) {
                PacketDistributor.sendToPlayer(sp, townstead$thirstSync(villager, state.needs().thirstTag()));
                return;
            }

            int newThirst = payload.thirst();
            LOGGER.debug("ThirstSet packet: entityId={}, target={}", payload.entityId(), newThirst);
            state.needs().setThirst(newThirst);
            if (newThirst > currentThirst) {
                state.needs().setQuenched(Math.min(newThirst, ThirstData.MAX_QUENCHED));
            }
            state.needs().setThirstExhaustion(0f);
            ThirstSyncPayload sync = townstead$thirstSync(villager, state.needs().thirstTag());
            PacketDistributor.sendToPlayer(sp, sync);
            PacketDistributor.sendToPlayersTrackingEntity(villager, sync);
        });
    }

    private void handleShiftSync(ShiftSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            ShiftClientStore.set(payload.villagerUuid(), payload.shifts());
            VillageResidentClientStore.updateShifts(payload.villagerUuid(), payload.shifts());
        });
    }

    private void handleShiftSet(ShiftSetPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) return;

            // Find the villager by UUID across all loaded dimensions
            VillagerEntityMCA villager = null;
            for (net.minecraft.server.level.ServerLevel level : sp.getServer().getAllLevels()) {
                Entity entity = level.getEntity(payload.villagerUuid());
                if (entity instanceof VillagerEntityMCA v) { villager = v; break; }
            }
            if (villager == null) return;

            // Query mode: empty shifts array. Reply with both the daily array
            // and the weekly state so the editor has everything in one round-trip.
            if (payload.shifts().length == 0) {
                CompoundTag shiftTag = TownsteadVillagers.get(villager).schedule().toTag();
                PacketDistributor.sendToPlayer(sp, new ShiftSyncPayload(
                        payload.villagerUuid(), ShiftData.getShifts(shiftTag)));
                PacketDistributor.sendToPlayer(sp, new ShiftWeekSyncPayload(
                        payload.villagerUuid(), ShiftData.getMode(shiftTag),
                        ShiftData.getWeekDayTemplates(shiftTag)));
                return;
            }

            // Validate and apply
            if (payload.shifts().length != ShiftData.HOURS_PER_DAY) return;
            townstead$writeVillagerShifts(villager, payload.shifts(), sp, true);
        });
    }

    private static void townstead$writeVillagerShifts(VillagerEntityMCA villager, int[] shifts,
                                                       ServerPlayer originator, boolean echoToOriginator) {
        townstead$writeVillagerShifts(villager, shifts, originator, echoToOriginator, "");
    }

    private static void townstead$writeVillagerShifts(VillagerEntityMCA villager, int[] shifts,
                                                       ServerPlayer originator, boolean echoToOriginator,
                                                       String templateId) {
        TownsteadVillager state = TownsteadVillagers.get(villager);
        state.schedule().setShifts(shifts);
        state.schedule().setTemplateId(templateId);
        ShiftScheduleApplier.apply(villager);
        // Flush now: schedule edits otherwise sit dirty in memory and never reach
        // the entity's data attachment before world save, so reloads lose them.
        TownsteadVillagers.flush(villager);

        ShiftSyncPayload sync = new ShiftSyncPayload(villager.getUUID(), shifts);
        if (echoToOriginator && originator != null) PacketDistributor.sendToPlayer(originator, sync);
        PacketDistributor.sendToPlayersTrackingEntity(villager, sync);

        // Resident roster carries the assignment too; resync so clients see the new label.
        if (originator != null) {
            VillageResidentsSyncPayload roster =
                    new VillageResidentsSyncPayload(VillageResidentRoster.snapshot(originator));
            PacketDistributor.sendToPlayer(originator, roster);
        }
    }

    private void handleShiftTemplateSync(ShiftTemplateSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ShiftTemplateClientStore.set(payload.templates()));
    }

    private void handleShiftTemplateSave(ShiftTemplateSavePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) return;
            MinecraftServer server = sp.getServer();
            if (server == null) return;
            ShiftTemplate template = townstead$buildUserTemplate(payload);
            if (template == null) return;
            ShiftTemplateSavedData.get(server).put(template);
            townstead$broadcastShiftTemplateSync(server);
        });
    }

    private void handleShiftTemplateDelete(ShiftTemplateDeletePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) return;
            MinecraftServer server = sp.getServer();
            if (server == null) return;
            if (!ShiftTemplate.USER_NAMESPACE.equals(payload.id().getNamespace())) return; // refuse built-ins
            boolean removed = ShiftTemplateSavedData.get(server).remove(payload.id());
            if (removed) townstead$broadcastShiftTemplateSync(server);
        });
    }

    private void handleShiftTemplateApply(ShiftTemplateApplyPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) return;
            MinecraftServer server = sp.getServer();
            if (server == null) return;
            ShiftTemplate template = ShiftTemplateRegistry.resolve(server, payload.templateId()).orElse(null);
            if (template == null) {
                LOGGER.warn("Apply requested for unknown shift template {}", payload.templateId());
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
                townstead$writeVillagerShifts(villager, shifts, sp, true, templateIdStr);
            }
        });
    }

    private static ShiftTemplate townstead$buildUserTemplate(ShiftTemplateSavePayload payload) {
        if (payload.shifts() == null || payload.shifts().length != ShiftData.HOURS_PER_DAY) return null;
        for (int s : payload.shifts()) {
            if (s < 0 || s >= ShiftData.ORDINAL_TO_ACTIVITY.length) return null;
        }
        String name = payload.name() != null && !payload.name().isBlank() ? payload.name().trim() : "Untitled";
        if (name.length() > 64) name = name.substring(0, 64);
        net.minecraft.resources.ResourceLocation id;
        String idStr = payload.id();
        if (idStr == null || idStr.isBlank() || !idStr.startsWith(ShiftTemplate.USER_NAMESPACE + ":")) {
            String slug = "u_" + java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 12);
            //? if >=1.21 {
            id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ShiftTemplate.USER_NAMESPACE, slug);
            //?} else {
            /*id = new net.minecraft.resources.ResourceLocation(ShiftTemplate.USER_NAMESPACE, slug);
            *///?}
        } else {
            try {
                //? if >=1.21 {
                id = net.minecraft.resources.ResourceLocation.parse(idStr);
                //?} else {
                /*id = new net.minecraft.resources.ResourceLocation(idStr);
                *///?}
            } catch (Exception ex) { return null; }
            if (!ShiftTemplate.USER_NAMESPACE.equals(id.getNamespace())) return null;
        }
        java.util.Optional<String> chrono = payload.chronotypeName();
        try {
            return new ShiftTemplate(id, name, payload.shifts(), chrono, false);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private static void townstead$sendShiftTemplateSync(ServerPlayer sp) {
        MinecraftServer server = sp.getServer();
        if (server == null) return;
        java.util.List<ShiftTemplate> all = ShiftTemplateRegistry.combinedFor(server);
        PacketDistributor.sendToPlayer(sp, new ShiftTemplateSyncPayload(all));
    }

    private static void townstead$broadcastShiftTemplateSync(MinecraftServer server) {
        if (server == null) return;
        java.util.List<ShiftTemplate> all = ShiftTemplateRegistry.combinedFor(server);
        ShiftTemplateSyncPayload payload = new ShiftTemplateSyncPayload(all);
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            PacketDistributor.sendToPlayer(sp, payload);
        }
    }

    // ---- Weekly schedule + week plan handlers ----

    private void handleShiftWeekSync(ShiftWeekSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() ->
                ShiftClientStore.setWeek(payload.villagerUuid(), payload.mode(), payload.weekDays()));
    }

    private void handleShiftWeekSet(ShiftWeekSetPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) return;
            VillagerEntityMCA villager = townstead$findVillager(sp.getServer(), payload.villagerUuid());
            if (villager == null) return;
            townstead$writeVillagerWeek(villager, payload.mode(), payload.weekDays(), sp);
        });
    }

    private void handleWeekPlanSync(WeekPlanSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> WeekPlanClientStore.set(payload.plans()));
    }

    private void handleWardrobeSync(com.aetherianartificer.townstead.clothing.wardrobe.WardrobeSyncPayload payload,
                                    IPayloadContext context) {
        context.enqueueWork(() -> com.aetherianartificer.townstead.clothing.wardrobe.WardrobeClientStore.set(payload));
    }

    private void handleWardrobeAssign(com.aetherianartificer.townstead.clothing.wardrobe.WardrobeAssignPayload payload,
                                      IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp) || sp.getServer() == null) return;
            PacketDistributor.sendToPlayer(sp,
                    com.aetherianartificer.townstead.clothing.wardrobe.WardrobeServer.handle(sp, payload));
        });
    }

    private void handleWeekPlanSave(WeekPlanSavePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) return;
            MinecraftServer server = sp.getServer();
            if (server == null) return;
            WeekPlan plan = townstead$buildUserWeekPlan(payload);
            if (plan == null) return;
            WeekPlanSavedData.get(server).put(plan);
            townstead$broadcastWeekPlanSync(server);
        });
    }

    private void handleWeekPlanDelete(WeekPlanDeletePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) return;
            MinecraftServer server = sp.getServer();
            if (server == null) return;
            if (!WeekPlan.USER_NAMESPACE.equals(payload.id().getNamespace())) return; // refuse built-ins
            if (WeekPlanSavedData.get(server).remove(payload.id())) townstead$broadcastWeekPlanSync(server);
        });
    }

    private void handleWeekPlanApply(WeekPlanApplyPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) return;
            MinecraftServer server = sp.getServer();
            if (server == null) return;
            WeekPlan plan = WeekPlanRegistry.resolve(server, payload.planId()).orElse(null);
            if (plan == null) {
                LOGGER.warn("Apply requested for unknown week plan {}", payload.planId());
                return;
            }
            java.util.List<String> days = plan.copyDays();
            for (java.util.UUID uuid : payload.villagerUuids()) {
                VillagerEntityMCA villager = townstead$findVillager(server, uuid);
                if (villager == null) continue;
                townstead$writeVillagerWeek(villager, ShiftData.MODE_WEEKLY, days, sp);
            }
        });
    }

    /** As {@link #townstead$findVillager}, and for a zombie villager the person they still are. */
    private static VillagerEntityMCA townstead$findPerson(MinecraftServer server, java.util.UUID uuid) {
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

    private static VillagerEntityMCA townstead$findVillager(MinecraftServer server, java.util.UUID uuid) {
        if (server == null) return null;
        for (net.minecraft.server.level.ServerLevel level : server.getAllLevels()) {
            Entity entity = level.getEntity(uuid);
            if (entity instanceof VillagerEntityMCA v) return v;
        }
        return null;
    }

    private static void townstead$writeVillagerWeek(VillagerEntityMCA villager, String mode,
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
        if (originator != null) PacketDistributor.sendToPlayer(originator, sync);
        PacketDistributor.sendToPlayersTrackingEntity(villager, sync);
    }

    private static WeekPlan townstead$buildUserWeekPlan(WeekPlanSavePayload payload) {
        String name = payload.name() != null && !payload.name().isBlank() ? payload.name().trim() : "Untitled";
        if (name.length() > 64) name = name.substring(0, 64);
        net.minecraft.resources.ResourceLocation id;
        String idStr = payload.id();
        if (idStr == null || idStr.isBlank() || !idStr.startsWith(WeekPlan.USER_NAMESPACE + ":")) {
            String slug = "u_" + java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 12);
            //? if >=1.21 {
            id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(WeekPlan.USER_NAMESPACE, slug);
            //?} else {
            /*id = new net.minecraft.resources.ResourceLocation(WeekPlan.USER_NAMESPACE, slug);
            *///?}
        } else {
            try {
                //? if >=1.21 {
                id = net.minecraft.resources.ResourceLocation.parse(idStr);
                //?} else {
                /*id = new net.minecraft.resources.ResourceLocation(idStr);
                *///?}
            } catch (Exception ex) { return null; }
            if (!WeekPlan.USER_NAMESPACE.equals(id.getNamespace())) return null;
        }
        try {
            return new WeekPlan(id, name, payload.days() == null ? java.util.List.of() : payload.days(), false);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private static void townstead$sendWeekPlanSync(ServerPlayer sp) {
        MinecraftServer server = sp.getServer();
        if (server == null) return;
        PacketDistributor.sendToPlayer(sp, new WeekPlanSyncPayload(WeekPlanRegistry.combinedFor(server)));
    }

    private static void townstead$broadcastWeekPlanSync(MinecraftServer server) {
        if (server == null) return;
        WeekPlanSyncPayload payload = new WeekPlanSyncPayload(WeekPlanRegistry.combinedFor(server));
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            PacketDistributor.sendToPlayer(sp, payload);
        }
    }

    private void handleProfessionQuery(ProfessionQueryPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) return;
            ProfessionScanner.ScanResult scan = ProfessionScanner.scanAvailableProfessions(sp);
            PacketDistributor.sendToPlayer(sp, ProfessionSyncPayload.of(scan));
            PacketDistributor.sendToPlayer(sp, new VillageResidentsSyncPayload(VillageResidentRoster.snapshot(sp)));
        });
    }

    private void handleProfessionSync(ProfessionSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ProfessionClientStore.set(payload.professionIds(), payload.usedSlots(), payload.maxSlots(), payload.roomSources()));
    }

    private void handleVillageResidentsSync(VillageResidentsSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            VillageResidentClientStore.set(payload.residents());
            for (VillageResidentClientStore.Resident resident : payload.residents()) {
                ShiftClientStore.set(resident.villagerUuid(), resident.shifts());
            }
        });
    }

    private void handleProfessionSet(ProfessionSetPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) return;

            VillagerEntityMCA villager = null;
            for (net.minecraft.server.level.ServerLevel level : sp.getServer().getAllLevels()) {
                Entity entity = level.getEntity(payload.villagerUuid());
                if (entity instanceof VillagerEntityMCA v) { villager = v; break; }
            }
            if (villager == null) return;

            //? if >=1.21 {
            net.minecraft.resources.ResourceLocation profId = net.minecraft.resources.ResourceLocation.parse(payload.professionId());
            //?} else {
            /*net.minecraft.resources.ResourceLocation profId = new net.minecraft.resources.ResourceLocation(payload.professionId());
            *///?}
            net.minecraft.world.entity.npc.VillagerProfession newProf =
                    net.minecraft.core.registries.BuiltInRegistries.VILLAGER_PROFESSION.get(profId);
            if (newProf == null) return;

            ProfessionScanner.ScanResult preScan = ProfessionScanner.scanAvailableProfessions(sp);
            String targetProfessionId = payload.professionId();
            String currentProfessionId = net.minecraft.core.registries.BuiltInRegistries.VILLAGER_PROFESSION
                    .getKey(villager.getVillagerData().getProfession()) != null
                    ? net.minecraft.core.registries.BuiltInRegistries.VILLAGER_PROFESSION
                    .getKey(villager.getVillagerData().getProfession()).toString()
                    : "minecraft:none";
            if (!targetProfessionId.equals(currentProfessionId)) {
                int targetIndex = preScan.professionIds().indexOf(targetProfessionId);
                if (targetIndex >= 0) {
                    int maxSlots = preScan.maxSlots().get(targetIndex);
                    int usedSlots = preScan.usedSlots().get(targetIndex);
                    if (maxSlots >= 0 && usedSlots >= maxSlots) {
                        townstead$tellNoJobSite(sp, newProf);
                        PacketDistributor.sendToPlayer(sp, ProfessionSyncPayload.of(preScan));
                        PacketDistributor.sendToPlayer(sp, new VillageResidentsSyncPayload(VillageResidentRoster.snapshot(sp)));
                        return;
                    }
                }
            }

            townstead$assignProfession(sp, villager, newProf);
            ProfessionScanner.ScanResult scan = ProfessionScanner.scanAvailableProfessions(sp);
            String finalProfessionId = net.minecraft.core.registries.BuiltInRegistries.VILLAGER_PROFESSION
                    .getKey(villager.getVillagerData().getProfession()) != null
                    ? net.minecraft.core.registries.BuiltInRegistries.VILLAGER_PROFESSION
                    .getKey(villager.getVillagerData().getProfession()).toString()
                    : "minecraft:none";
            PacketDistributor.sendToPlayer(sp, ProfessionSyncPayload.of(scan));
            PacketDistributor.sendToPlayer(sp, new VillageResidentsSyncPayload(VillageResidentRoster.snapshot(sp)));
        });
    }

    static void townstead$assignProfession(ServerPlayer sp, VillagerEntityMCA villager, VillagerProfession newProf) {
        if (!(villager.level() instanceof ServerLevel level)) return;
        if (com.aetherianartificer.townstead.persona.PersonaService.pinnedProfession(villager) != null) {
            sp.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.townstead.persona.fixed_job", villager.getName()), true);
            return;
        }

        VillagerProfession oldProf = villager.getVillagerData().getProfession();
        if (oldProf == newProf) {
            ProfessionTradeLedger.ensureCurrent(villager);
            townstead$broadcastProfessionTier(villager);
            return;
        }
        // The new job site is claimed before the current job is touched: with none free, the
        // villager keeps the job it has instead of losing its block and drifting to another.
        BlockPos claimedJobSite = null;
        if (townstead$requiresJobSite(newProf)) {
            claimedJobSite = townstead$claimJobSite(sp, villager, newProf);
            if (claimedJobSite == null) {
                LOGGER.debug(
                        "Manual profession assignment skipped: villager={} uuid={} target={} has no claimable job site",
                        villager.getName().getString(),
                        villager.getUUID(),
                        newProf
                );
                townstead$tellNoJobSite(sp, newProf);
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
        LOGGER.debug(
                "Manual profession assignment: villager={} uuid={} {} -> {} jobSite={}",
                villager.getName().getString(),
                villager.getUUID(),
                oldProf,
                newProf,
                claimedJobSite
        );
        townstead$broadcastProfessionTier(villager);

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
                                && villager.level() instanceof ServerLevel settledLevel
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
        if (!(villager.level() instanceof ServerLevel level)) return null;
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
            townstead$releaseStaleJobSites(sp, level, village, profession);
            closest = poiManager.findClosest(
                    profession.heldJobSite(),
                    pos -> village.isWithinBorder(pos, Village.BORDER_MARGIN),
                    center,
                    128,
                    PoiManager.Occupancy.HAS_SPACE
            ).orElse(null);
        }
        if (closest != null) {
            BlockPos targetJobSite = closest;
            return poiManager.take(
                    profession.heldJobSite(),
                    (holder, pos) -> pos.equals(targetJobSite),
                    targetJobSite,
                    1
            ).orElse(null);
        }

        // Some vanilla POIs describe world features rather than villager workstations. A
        // beehive, for example, is a real POI so bees can find it, but its maxTickets is zero.
        // Replacing that POI would break the original system. For these sites Townstead uses
        // the villager's JOB_SITE memory as the exclusive claim and leaves the vanilla POI
        // untouched.
        Set<BlockPos> assigned = new HashSet<>();
        for (VillagerEntityMCA resident : village.getResidents(level)) {
            if (!resident.isAlive() || resident == villager) continue;
            resident.getBrain().getMemory(MemoryModuleType.JOB_SITE)
                    .filter(globalPos -> globalPos.dimension().equals(level.dimension()))
                    .map(GlobalPos::pos)
                    .ifPresent(assigned::add);
        }
        return poiManager.findAllClosestFirstWithType(
                        profession.heldJobSite(),
                        pos -> village.isWithinBorder(pos, Village.BORDER_MARGIN),
                        center,
                        128,
                        PoiManager.Occupancy.ANY)
                .filter(pair -> pair.getFirst().value().maxTickets() == 0)
                .map(com.mojang.datafixers.util.Pair::getSecond)
                .filter(pos -> !assigned.contains(pos))
                .findFirst()
                .orElse(null);
    }

    private static void townstead$releaseStaleJobSites(ServerPlayer sp, ServerLevel level, Village village, VillagerProfession profession) {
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
            if (poiManager.getType(pos).map(holder -> holder.value().maxTickets() == 0)
                    .orElse(false)) return;
            if (poiManager.getFreeTickets(pos) > 0) return;
            if (poiManager.release(pos)) {
                LOGGER.debug("Released stale job-site ticket for {} at {}", profession, pos);
            }
        });
    }

    private static boolean townstead$professionOwnsJobSite(VillagerProfession holderProfession, VillagerProfession targetProfession) {
        if (holderProfession == null || targetProfession == null) return false;
        if (holderProfession == targetProfession) return true;
        return holderProfession.heldJobSite().equals(targetProfession.heldJobSite());
    }

    private static String professionKey(VillagerProfession profession) {
        if (profession == null) return "minecraft:none";
        var key = net.minecraft.core.registries.BuiltInRegistries.VILLAGER_PROFESSION.getKey(profession);
        return key != null ? key.toString() : "minecraft:none";
    }

    private void handleFatigueSync(FatigueSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> FatigueClientStore.set(
                payload.entityId(),
                payload.fatigue(),
                payload.collapsed()
        ));
    }

    private void handleFatigueSet(FatigueSetPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) return;
            Entity entity = sp.serverLevel().getEntity(payload.entityId());
            if (!(entity instanceof VillagerEntityMCA villager)) return;

            TownsteadVillager state = TownsteadVillagers.get(villager);
            int currentFatigue = state.needs().fatigue();

            if (payload.fatigue() == -1) {
                PacketDistributor.sendToPlayer(sp, townstead$fatigueSync(villager, state.needs().fatigueTag()));
                return;
            }

            int newFatigue = payload.fatigue();
            LOGGER.debug("FatigueSet packet: entityId={}, target={}", payload.entityId(), newFatigue);
            state.needs().setFatigue(newFatigue);
            // Clear collapse/gate flags when setting via editor
            if (newFatigue < FatigueData.COLLAPSE_THRESHOLD) {
                state.needs().setCollapsed(false);
            }
            if (newFatigue < FatigueData.RECOVERY_GATE) {
                state.needs().setGated(false);
            }
            TownsteadVillagers.flush(villager);
            FatigueSyncPayload sync = townstead$fatigueSync(villager, state.needs().fatigueTag());
            PacketDistributor.sendToPlayer(sp, sync);
            PacketDistributor.sendToPlayersTrackingEntity(villager, sync);
        });
    }

    private void handleTemperatureSync(TemperatureSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> TemperatureClientStore.set(
                payload.entityId(), payload.bodyTenths(), payload.ambientTenths(), payload.flags()));
    }

    private void handleTemperatureSet(TemperatureSetPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) return;
            Entity entity = sp.serverLevel().getEntity(payload.entityId());
            if (!(entity instanceof VillagerEntityMCA villager)) return;
            TownsteadVillager state = TownsteadVillagers.get(villager);
            if (payload.bodyTenths() == -1) {
                PacketDistributor.sendToPlayer(sp, townstead$temperatureSync(villager, state.needs().temperatureTag()));
                return;
            }
            state.needs().setBodyTempTenths(payload.bodyTenths());
            TownsteadVillagers.flush(villager);
            TemperatureSyncPayload sync = townstead$temperatureSync(villager, state.needs().temperatureTag());
            PacketDistributor.sendToPlayer(sp, sync);
            PacketDistributor.sendToPlayersTrackingEntity(villager, sync);
        });
    }

    private void handleFieldPostConfigSet(FieldPostConfigSetPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sp)) return;
            net.minecraft.world.level.block.entity.BlockEntity be =
                    sp.serverLevel().getBlockEntity(payload.pos());
            if (!(be instanceof com.aetherianartificer.townstead.block.FieldPostBlockEntity fieldPost)) return;
            if (sp.distanceToSqr(payload.pos().getX() + 0.5, payload.pos().getY() + 0.5, payload.pos().getZ() + 0.5) > 64.0) return;

            // Resolve CLAIM markers against the live world before applying.
            com.aetherianartificer.townstead.farming.cellplan.CellPlan resolvedPlan =
                    com.aetherianartificer.townstead.farming.cellplan.ClaimResolver.resolveAll(
                            sp.serverLevel(), payload.pos(), payload.config().cellPlan());
            com.aetherianartificer.townstead.farming.cellplan.FieldPostConfig resolvedConfig =
                    payload.config().withCellPlan(resolvedPlan);
            fieldPost.applyConfig(resolvedConfig);
            LOGGER.debug("Field Post config set at {} by {}", payload.pos(), sp.getName().getString());

            PacketDistributor.sendToPlayer(sp, new FieldPostConfigSyncPayload(
                    payload.pos(), fieldPost.toConfig(),
                    fieldPost.getEffectivePatternId(), 0, 0, 0, 0
            ));
        });
    }

    private void handleFieldPostConfigSync(FieldPostConfigSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
            if (mc.level == null) return;
            net.minecraft.world.level.block.entity.BlockEntity be = mc.level.getBlockEntity(payload.pos());
            if (be instanceof com.aetherianartificer.townstead.block.FieldPostBlockEntity fieldPost) {
                fieldPost.applyConfig(payload.config());
            }
        });
    }

    private void handleFieldPostGridSync(FieldPostGridSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
            if (mc.screen instanceof com.aetherianartificer.townstead.client.gui.fieldpost.FieldPostScreen screen
                    && screen.getPostPos().equals(payload.pos())) {
                screen.applyServerSnapshot(payload.snapshot(), payload.cropPalette(), payload.villageSeedCounts(),
                        payload.seedSoilCompat(),
                        payload.farmerCount(), payload.totalPlots(), payload.tilledPlots(), payload.hydrationPercent());
            }
        });
    }

    //?}

    private void onStartTracking(PlayerEvent.StartTracking event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        com.aetherianartificer.townstead.livery.LiverySync.onStartTracking(sp, event.getTarget());
        com.aetherianartificer.townstead.pheno.state.StateForms.syncTo(sp, event.getTarget());
        com.aetherianartificer.townstead.root.attachment.BodyValues.syncTo(sp, event.getTarget());
        com.aetherianartificer.townstead.root.attachment.BodyParts.syncTo(sp, event.getTarget());

        // Tracked player: send their origin keyed by network id so the observer's
        // skin-tint layer can paint their genetics model. Players don't receive the
        // villager life/needs syncs that follow.
        if (event.getTarget() instanceof ServerPlayer trackedPlayer) {
            com.aetherianartificer.townstead.naming.NameSyncTarget.syncPlayerTo(sp, trackedPlayer);
            com.aetherianartificer.townstead.root.RootSyncS2CPayload pSync =
                    new com.aetherianartificer.townstead.root.RootSyncS2CPayload(
                            trackedPlayer.getId(),
                            com.aetherianartificer.townstead.root.PlayerRoot.getRootId(trackedPlayer));
            com.aetherianartificer.townstead.root.ExpressedGenesS2CPayload pGenes =
                    com.aetherianartificer.townstead.root.ExpressedGenesS2CPayload.forEntity(trackedPlayer.getId(), trackedPlayer);
            //? if neoforge {
            PacketDistributor.sendToPlayer(sp, pSync);
            PacketDistributor.sendToPlayer(sp, pGenes);
            //?} else if forge {
            /*TownsteadNetwork.sendToPlayer(sp, pSync);
            TownsteadNetwork.sendToPlayer(sp, pGenes);
            *///?}
            com.aetherianartificer.townstead.root.ability.AbilityToggles.syncToWatcher(sp, trackedPlayer);
            com.aetherianartificer.townstead.pheno.cosmetic.CosmeticWear.syncToWatcher(sp, trackedPlayer);
            com.aetherianartificer.townstead.compat.cybernetics.FaceplateDisguise.syncTo(sp, trackedPlayer);
            return;
        }

        if (event.getTarget() instanceof net.minecraft.world.entity.Mob mob
                && com.aetherianartificer.townstead.replace.WildCostume.has(mob)) {
            com.aetherianartificer.townstead.replace.WildCostume.syncTo(sp, mob);
            return;
        }
        if (event.getTarget() instanceof net.minecraft.world.entity.Mob zombified
                && com.aetherianartificer.townstead.villager.ZombifiedVillagers.isZombified(zombified)) {
            com.aetherianartificer.townstead.villager.ZombifiedVillagers.syncTo(sp, zombified);
            return;
        }
        if (!(event.getTarget() instanceof VillagerEntityMCA villager)) return;
        townstead$syncVillagerTo(sp, villager);
    }

    /** Everything a player who starts seeing {@code villager} is told about them. */
    public static void townstead$syncVillagerTo(ServerPlayer sp, VillagerEntityMCA villager) {
        com.aetherianartificer.townstead.naming.NameSyncTarget.syncToPlayer(sp, villager);
        com.aetherianartificer.townstead.replace.MobReplacer.syncWildName(sp, villager);
        com.aetherianartificer.townstead.performance.CollapsePlayback.syncToWatcher(sp, villager);
        com.aetherianartificer.townstead.tick.TemperatureVillagerTicker.tick(villager);

        // Make sure stage durations are rolled and a birth is stamped before the
        // life sync below is built, so the client snapshot is never empty when the
        // player can reach the villager's editor.
        net.minecraft.server.MinecraftServer trackingServer = villager.getServer();
        if (trackingServer != null) {
            com.aetherianartificer.townstead.calendar.VillagerLifeStamper.ensureStamped(villager, trackingServer);
        }

        //? if neoforge {
        TownsteadVillager state = TownsteadVillagers.get(villager);
        CompoundTag hunger = state.needs().hungerTag();
        PacketDistributor.sendToPlayer(sp, townstead$hungerSync(villager, hunger));
        if (ThirstBridgeResolver.isActive()) {
            CompoundTag thirst = state.needs().thirstTag();
            PacketDistributor.sendToPlayer(sp, townstead$thirstSync(villager, thirst));
        }
        PacketDistributor.sendToPlayer(sp, new FarmStatusSyncPayload(
                villager.getId(),
                HungerData.getFarmBlockedReason(hunger).id()
        ));
        CompoundTag fatigue = state.needs().fatigueTag();
        PacketDistributor.sendToPlayer(sp, townstead$fatigueSync(villager, fatigue));
        PacketDistributor.sendToPlayer(sp, townstead$temperatureSync(villager, state.needs().temperatureTag()));
        CompoundTag shift = state.schedule().toTag();
        if (ShiftData.hasCustomShifts(shift)) {
            PacketDistributor.sendToPlayer(sp, new ShiftSyncPayload(
                    villager.getUUID(), ShiftData.getShifts(shift)));
        }
        com.aetherianartificer.townstead.calendar.VillagerLifeSyncPayload lifeSync = townstead$lifeSync(villager, sp);
        if (lifeSync != null) PacketDistributor.sendToPlayer(sp, lifeSync);
        // Root id, so bystander clients can resolve the villager's skin tint.
        PacketDistributor.sendToPlayer(sp, new com.aetherianartificer.townstead.root.RootSyncS2CPayload(
                villager.getId(), state.life().rootId()));
        PacketDistributor.sendToPlayer(sp,
                com.aetherianartificer.townstead.root.ExpressedGenesS2CPayload.forEntity(villager.getId(), villager));
        //?} else if forge {
        /*TownsteadVillager state = TownsteadVillagers.get(villager);
        CompoundTag hunger = state.needs().hungerTag();
        TownsteadNetwork.sendToPlayer(sp, townstead$hungerSync(villager, hunger));
        if (ThirstBridgeResolver.isActive()) {
            CompoundTag thirst = state.needs().thirstTag();
            TownsteadNetwork.sendToPlayer(sp, townstead$thirstSync(villager, thirst));
        }
        TownsteadNetwork.sendToPlayer(sp, new FarmStatusSyncPayload(
                villager.getId(),
                HungerData.getFarmBlockedReason(hunger).id()
        ));
        CompoundTag fatigue = state.needs().fatigueTag();
        TownsteadNetwork.sendToPlayer(sp, townstead$fatigueSync(villager, fatigue));
        TownsteadNetwork.sendToPlayer(sp, townstead$temperatureSync(villager, state.needs().temperatureTag()));
        CompoundTag shift = state.schedule().toTag();
        if (ShiftData.hasCustomShifts(shift)) {
            TownsteadNetwork.sendToPlayer(sp, new ShiftSyncPayload(
                    villager.getUUID(), ShiftData.getShifts(shift)));
        }
        com.aetherianartificer.townstead.calendar.VillagerLifeSyncPayload lifeSync = townstead$lifeSync(villager, sp);
        if (lifeSync != null) TownsteadNetwork.sendToPlayer(sp, lifeSync);
        // Root id, so bystander clients can resolve the villager's skin tint.
        TownsteadNetwork.sendToPlayer(sp, new com.aetherianartificer.townstead.root.RootSyncS2CPayload(
                villager.getId(), state.life().rootId()));
        TownsteadNetwork.sendToPlayer(sp,
                com.aetherianartificer.townstead.root.ExpressedGenesS2CPayload.forEntity(villager.getId(), villager));
        *///?}
        com.aetherianartificer.townstead.root.ability.AbilityToggles.syncToWatcher(sp, villager);
        com.aetherianartificer.townstead.pheno.cosmetic.CosmeticWear.syncToWatcher(sp, villager);
    }

    public static HungerSyncPayload townstead$hungerSync(VillagerEntityMCA villager, CompoundTag hunger) {
        TownsteadVillager.ProfessionMemory mem = TownsteadVillagers.get(villager).professionMemory();
        net.minecraft.resources.ResourceLocation currentCareer =
                net.minecraft.core.registries.BuiltInRegistries.VILLAGER_PROFESSION
                        .getKey(villager.getVillagerData().getProfession());
        currentCareer = com.aetherianartificer.townstead.profession.def.ProfessionDefs
                .canonicalId(currentCareer);
        int currentCareerTier = currentCareer == null
                || com.aetherianartificer.townstead.profession.def.ProfessionDefs.byId(currentCareer) == null
                ? 0
                : ProfessionProgress.getTier(mem, currentCareer);
        return new HungerSyncPayload(
                villager.getId(),
                HungerData.getHunger(hunger),
                ProfessionProgress.getTier(mem, com.aetherianartificer.townstead.profession.career.Careers.FARMER),
                ProfessionProgress.getXp(mem, com.aetherianartificer.townstead.profession.career.Careers.FARMER),
                ProfessionProgress.getXpToNextTier(mem, com.aetherianartificer.townstead.profession.career.Careers.FARMER),
                ProfessionProgress.getTier(mem, com.aetherianartificer.townstead.profession.career.Careers.COOK),
                ProfessionProgress.getXp(mem, com.aetherianartificer.townstead.profession.career.Careers.COOK),
                ProfessionProgress.getXpToNextTier(mem, com.aetherianartificer.townstead.profession.career.Careers.COOK),
                currentCareerTier
        );
    }

    //? if neoforge {
    private void handleNativePerformanceS2C(
            com.aetherianartificer.townstead.performance.NativePerformanceS2CPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() ->
                com.aetherianartificer.townstead.client.animation.nativeclip.NativePerformanceClientHandler.handle(payload));
    }
    //?}

    //? if neoforge {
    private void handleExpressionCueS2C(
            com.aetherianartificer.townstead.expression.ExpressionCueS2CPayload payload,
            IPayloadContext context
    ) {
        context.enqueueWork(() ->
                com.aetherianartificer.townstead.client.expression.ExpressionCueClientStore.accept(payload));
    }
    //?}

    /**
     * Refreshes the career tier shown by MCA's inspect panel after a server-side profession change.
     * The tier rides on the existing hunger payload, so clients already tracking the villager do
     * not have to wait for hunger to change or for the entity to leave and re-enter tracking range.
     */
    /** Tells the player a job could not be given: its job block, by name, has no free one. */
    static void townstead$tellNoJobSite(ServerPlayer sp, VillagerProfession profession) {
        net.minecraft.resources.ResourceLocation professionId =
                net.minecraft.core.registries.BuiltInRegistries.VILLAGER_PROFESSION.getKey(profession);
        net.minecraft.network.chat.Component job =
                com.aetherianartificer.townstead.profession.ProfessionDisplayNames.component(professionId);
        // A seated career is limited by its buildings' seats, not by its job block.
        net.minecraft.resources.ResourceLocation block =
                com.aetherianartificer.townstead.profession.ProfessionSlotRules.isTownsteadManaged(profession)
                        ? null : com.aetherianartificer.townstead.profession.JobRetention.workstation(profession);
        net.minecraft.network.chat.Component message = block == null
                ? net.minecraft.network.chat.Component.translatable("message.townstead.profession.no_workplace", job)
                : net.minecraft.network.chat.Component.translatable("message.townstead.profession.no_job_block", job,
                        net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(block).getName());
        sp.displayClientMessage(message, true);
    }

    public static void townstead$broadcastProfessionTier(VillagerEntityMCA villager) {
        if (villager == null || !(villager.level() instanceof ServerLevel)) return;
        TownsteadVillager state = TownsteadVillagers.get(villager);
        HungerSyncPayload sync = townstead$hungerSync(villager, state.needs().hungerTag());
        //? if neoforge {
        PacketDistributor.sendToPlayersTrackingEntity(villager, sync);
        //?} else if forge {
        /*TownsteadNetwork.sendToTrackingEntity(villager, sync);
        *///?}
    }

    public static ThirstSyncPayload townstead$thirstSync(VillagerEntityMCA villager, CompoundTag thirst) {
        return new ThirstSyncPayload(
                villager.getId(),
                ThirstData.getThirst(thirst),
                ThirstData.getQuenched(thirst)
        );
    }

    public static TemperatureSyncPayload townstead$temperatureSync(VillagerEntityMCA villager, CompoundTag temperature) {
        int body = TemperatureData.getBodyTemp(temperature);
        int flags = TemperatureSyncPayload.flags(TemperatureData.isWet(temperature),
                temperature.getBoolean("seekingRelief"), temperature.contains("tier") ? temperature.getInt("tier") : 3)
                | ((temperature.contains("coreTier") ? Math.max(0, Math.min(6, temperature.getInt("coreTier"))) : 3) << 5);
        return new TemperatureSyncPayload(villager.getId(),
                body == Integer.MIN_VALUE ? TemperatureData.tenths(TemperatureData.DEFAULT_NEUTRAL) : body,
                TemperatureData.getAmbient(temperature), flags | com.aetherianartificer.townstead.temperature.ThermalStatus.flags(
                        TemperatureData.celsius(body),
                        com.aetherianartificer.townstead.temperature.BodyHeat.target(temperature.getFloat("comfortLoad"), com.aetherianartificer.townstead.temperature.ThermalProfile.of(villager), villager.isSleeping()),
                        TemperatureData.getReliefDebug(temperature)));
    }

    public static FatigueSyncPayload townstead$fatigueSync(VillagerEntityMCA villager, CompoundTag fatigue) {
        return new FatigueSyncPayload(
                villager.getId(),
                FatigueData.getFatigue(fatigue),
                FatigueData.isCollapsed(fatigue)
        );
    }

    public static com.aetherianartificer.townstead.calendar.CalendarSyncPayload townstead$calendarSync(ServerPlayer player) {
        MinecraftServer server = player.serverLevel().getServer();
        String locale = townstead$playerLocale(player);
        com.aetherianartificer.townstead.calendar.WorldCalendarSavedData data =
                com.aetherianartificer.townstead.calendar.WorldCalendarSavedData.get(server);
        com.aetherianartificer.townstead.calendar.CalendarProfile profile =
                com.aetherianartificer.townstead.calendar.TownsteadCalendar.activeProfile(server);
        com.aetherianartificer.townstead.calendar.CalendarDate today =
                com.aetherianartificer.townstead.calendar.TownsteadCalendar.today(server);
        java.util.List<com.aetherianartificer.townstead.calendar.MonthDef> todayYearMonths =
                profile != null ? profile.monthsForYear(today.year()) : java.util.List.of();
        String[] month = (profile != null
                && today.monthIndex() >= 1
                && today.monthIndex() <= todayYearMonths.size())
                ? com.aetherianartificer.townstead.calendar.ComponentSync.extract(
                        todayYearMonths.get(today.monthIndex() - 1).commonName(), locale)
                : new String[] { "", "" };
        String[] prof = profile != null
                ? com.aetherianartificer.townstead.calendar.ComponentSync.extract(profile.displayName(), locale)
                : new String[] { "", "" };
        String seasonKey = today.season() != null ? today.season().translationKey() : "";

        // Profile shape — packed for the client calendar UI so it can render
        // arbitrary months/years without further round-trips.
        int dpw = profile != null ? profile.daysPerWeek() : 7;
        int epoch = data.epochYearOffset();
        String[] suffix = (profile != null && profile.yearSuffix() != null)
                ? com.aetherianartificer.townstead.calendar.ComponentSync.extract(profile.yearSuffix(), locale)
                : new String[] { "", "" };
        java.util.List<String> monthKeys = new java.util.ArrayList<>();
        java.util.List<String> monthFallbacks = new java.util.ArrayList<>();
        java.util.List<Integer> monthDays = new java.util.ArrayList<>();
        if (profile != null) {
            for (com.aetherianartificer.townstead.calendar.MonthDef m : profile.months()) {
                String[] mk = com.aetherianartificer.townstead.calendar.ComponentSync.extract(m.commonName(), locale);
                monthKeys.add(mk[0]);
                monthFallbacks.add(mk[1]);
                monthDays.add(m.days());
            }
        }

        java.util.List<String> wdLongKeys = new java.util.ArrayList<>();
        java.util.List<String> wdLongFallbacks = new java.util.ArrayList<>();
        java.util.List<String> wdShortKeys = new java.util.ArrayList<>();
        java.util.List<String> wdShortFallbacks = new java.util.ArrayList<>();
        if (profile != null && profile.weekdays() != null) {
            for (com.aetherianartificer.townstead.calendar.WeekdayDef w : profile.weekdays()) {
                String[] lk = com.aetherianartificer.townstead.calendar.ComponentSync.extract(w.longName(), locale);
                String[] sk = com.aetherianartificer.townstead.calendar.ComponentSync.extract(w.shortName(), locale);
                wdLongKeys.add(lk[0]);
                wdLongFallbacks.add(lk[1]);
                wdShortKeys.add(sk[0]);
                wdShortFallbacks.add(sk[1]);
            }
        }

        java.util.List<String> eraNameKeys = new java.util.ArrayList<>();
        java.util.List<String> eraNameFallbacks = new java.util.ArrayList<>();
        java.util.List<Integer> eraStartYears = new java.util.ArrayList<>();
        java.util.List<Integer> eraFirstYearDisplayedAs = new java.util.ArrayList<>();
        java.util.List<Integer> eraDirections = new java.util.ArrayList<>();
        if (profile != null && profile.eras() != null) {
            for (com.aetherianartificer.townstead.calendar.Era era : profile.eras()) {
                String[] nk = com.aetherianartificer.townstead.calendar.ComponentSync.extract(era.name(), locale);
                eraNameKeys.add(nk[0]);
                eraNameFallbacks.add(nk[1]);
                eraStartYears.add(era.startYear());
                eraFirstYearDisplayedAs.add(era.firstYearDisplayedAs());
                eraDirections.add(era.direction() == com.aetherianartificer.townstead.calendar.Era.Direction.DESCENDING ? 1 : 0);
            }
        }

        java.util.List<com.aetherianartificer.townstead.calendar.LeapRule> leapRules =
                profile != null && profile.leapRules() != null ? profile.leapRules() : java.util.List.of();

        return new com.aetherianartificer.townstead.calendar.CalendarSyncPayload(
                data.worldDayCounter(),
                today.year(), today.monthIndex(), today.dayOfMonth(),
                today.dayOfYear(), today.dayOfWeek(),
                month[0], month[1], prof[0], prof[1], seasonKey,
                dpw, epoch, suffix[0], suffix[1],
                monthKeys, monthFallbacks, monthDays,
                wdLongKeys, wdLongFallbacks, wdShortKeys, wdShortFallbacks,
                eraNameKeys, eraNameFallbacks, eraStartYears, eraFirstYearDisplayedAs, eraDirections,
                leapRules
        );
    }

    public static com.aetherianartificer.townstead.calendar.VillagerLifeSyncPayload townstead$lifeSync(VillagerEntityMCA villager) {
        return townstead$lifeSync(villager, null);
    }

    /**
     * Build the life sync with data-pack sidecar text (stage labels, birth month)
     * resolved for {@code forPlayer}'s locale — en_us when null, the
     * tracking-multicast case where no single locale fits. Data packs can't ship
     * client assets, so the fallback baked here is all such keys can render as.
     */
    public static com.aetherianartificer.townstead.calendar.VillagerLifeSyncPayload townstead$lifeSync(
            VillagerEntityMCA villager, @org.jetbrains.annotations.Nullable ServerPlayer forPlayer) {
        String locale = forPlayer != null ? townstead$playerLocale(forPlayer) : "en_us";
        MinecraftServer server = villager.getServer();
        if (server == null) return null;
        CompoundTag life = com.aetherianartificer.townstead.calendar.VillagerLifeStamper.peek(villager);
        if (life == null) return null;
        long birthDay = com.aetherianartificer.townstead.calendar.LifeData.getBirthWorldDay(life);
        boolean stamped = com.aetherianartificer.townstead.calendar.LifeData.isStamped(life);
        long lifeShift = com.aetherianartificer.townstead.calendar.TownsteadCalendar.lifeEpochShift(server);
        com.aetherianartificer.townstead.calendar.CalendarDate birth =
                com.aetherianartificer.townstead.calendar.TownsteadCalendar.dateOf(server, birthDay + lifeShift);
        int ageYears = com.aetherianartificer.townstead.calendar.TownsteadCalendar.ageYears(server, villager);
        com.aetherianartificer.townstead.calendar.CalendarProfile profile =
                com.aetherianartificer.townstead.calendar.TownsteadCalendar.activeProfile(server);
        java.util.List<com.aetherianartificer.townstead.calendar.MonthDef> birthYearMonths =
                profile != null ? profile.monthsForYear(birth.year()) : java.util.List.of();
        String[] month = (profile != null
                && birth.monthIndex() >= 1
                && birth.monthIndex() <= birthYearMonths.size())
                ? com.aetherianartificer.townstead.calendar.ComponentSync.extract(
                        birthYearMonths.get(birth.monthIndex() - 1).commonName(), locale)
                : new String[] { "", "" };
        com.aetherianartificer.townstead.villager.TownsteadVillager.Life lifeState =
                com.aetherianartificer.townstead.villager.TownsteadVillagers.get(villager).life();
        // Day used for apparent-age, stage, and senior-progress display. Frozen at the day
        // aging was disabled when "villagers do not age" is on, so the readouts stop climbing.
        long today = com.aetherianartificer.townstead.root.LifeStageProgression.agingDisplayDay(
                villager, lifeState, com.aetherianartificer.townstead.calendar.TownsteadCalendar.lifeDay(server));
        // Celebrated birthday (month/day) is decoupled from birthWorldDay/age: if set,
        // it overrides the age-derived month/day in the display. The year stays the
        // age-derived one (it's not shown anyway).
        int birthMonthIndex = birth.monthIndex();
        int birthDayOfMonth = birth.dayOfMonth();
        if (lifeState.hasCelebratedBirthday()) {
            birthMonthIndex = lifeState.birthMonth();
            birthDayOfMonth = lifeState.birthDay();
            java.util.List<com.aetherianartificer.townstead.calendar.MonthDef> yMonths =
                    profile != null ? profile.monthsForYear(birth.year()) : java.util.List.of();
            if (profile != null && birthMonthIndex >= 1 && birthMonthIndex <= yMonths.size()) {
                month = com.aetherianartificer.townstead.calendar.ComponentSync.extract(
                        yMonths.get(birthMonthIndex - 1).commonName(), locale);
            }
        }
        boolean isSenior = lifeState.isSenior();
        int seniorPermil = isSenior
                ? com.aetherianartificer.townstead.root.LifeStageProgression.seniorProgressPermil(villager)
                : 0;

        int bioAgeDays = (int) Math.max(0L, today - birthDay);
        boolean immortal = lifeState.immortal()
                || com.aetherianartificer.townstead.root.trait.TraitEffects.isImmortal(villager);
        boolean ageless = com.aetherianartificer.townstead.root.LifeStageProgression.isAgeless(villager, lifeState);

        net.minecraft.resources.ResourceLocation rootId =
                net.minecraft.resources.ResourceLocation.tryParse(lifeState.rootId());
        if (rootId == null) rootId = com.aetherianartificer.townstead.root.RootRegistry.DEFAULT_ID;
        com.aetherianartificer.townstead.root.LifeCycle cycle =
                com.aetherianartificer.townstead.root.RootRegistry.effectiveLifeCycle(rootId);

        int[] stageDays;
        String[] stageIds;
        String[] stageKeys;
        String[] stageFallbacks;
        float[] stageScales;
        int[] stageModelAges;
        float[] stageNarrativeMin;
        float[] stageNarrativeMax;
        int currentStageIndex = -1;
        int seniorStageIndex = -1;
        float narrativeAge = 0f;
        // Apparent-years per game-day. When a cycle has no explicit narrative_age,
        // apparent age derives as bioAgeDays * narrativeRate (the inverse of the
        // spawn-time aging scale). Synced so the client matches without bands.
        boolean derivesNarrative = cycle != null && !cycle.isEmpty() && cycle.derivesNarrative();
        float narrativeRate = derivesNarrative
                ? 1f / Math.max(0.0001f, com.aetherianartificer.townstead.root.RootSpawnHandler.agingScale(server))
                : 0f;
        if (cycle != null && !cycle.isEmpty()
                && lifeState.hasStageDays() && lifeState.stageDaysLength() == cycle.size()) {
            stageDays = lifeState.stageDays();
            int n = cycle.size();
            stageIds = new String[n];
            stageKeys = new String[n];
            stageFallbacks = new String[n];
            stageScales = new float[n];
            stageModelAges = new int[n];
            stageNarrativeMin = new float[n];
            stageNarrativeMax = new float[n];
            for (int i = 0; i < n; i++) {
                stageIds[i] = cycle.stageAt(i).id();
                String[] parts = com.aetherianartificer.townstead.calendar.ComponentSync.extract(
                        cycle.stageAt(i).label(), locale);
                stageKeys[i] = parts[0];
                stageFallbacks[i] = parts[1];
                stageScales[i] = cycle.stageAt(i).scale();
                stageModelAges[i] = com.aetherianartificer.townstead.root.LifeStageProgression
                        .representativeMcaAge(cycle.stageAt(i).presentsAs());
                stageNarrativeMin[i] = cycle.stageAt(i).narrativeStart();
                stageNarrativeMax[i] = cycle.stageAt(i).narrativeEnd();
                if (seniorStageIndex < 0
                        && cycle.stageAt(i).presentsAs() == com.aetherianartificer.townstead.root.CanonicalStage.SENIOR) {
                    seniorStageIndex = i;
                }
            }
            // Stage-frozen (ageless or immortal, both eternal-youth): report the held appearance stage
            // the body renders, not a calendar-resolved one.
            boolean stageFrozen = (immortal || ageless) && !lifeState.currentStageId().isEmpty();
            if (stageFrozen) {
                for (int i = 0; i < cycle.size(); i++) {
                    if (cycle.stageAt(i).id().equals(lifeState.currentStageId())) {
                        currentStageIndex = i;
                        break;
                    }
                }
            }
            // Stage + apparent age from the bio-age (frozen for ageless via agingDisplayDay), so the
            // editor's continuous slider and the inspect screen agree for everyone.
            com.aetherianartificer.townstead.root.LifeStageResolver.Resolved resolved =
                    com.aetherianartificer.townstead.root.LifeStageResolver.resolve(
                            cycle, stageDays, birthDay, today);
            if (resolved != null) {
                if (!stageFrozen) currentStageIndex = resolved.stageIndex();
                narrativeAge = derivesNarrative
                        ? bioAgeDays * narrativeRate
                        : resolved.stage().narrativeAgeAt(resolved.deltaInStage());
            }
        } else {
            stageDays = new int[0];
            stageIds = new String[0];
            stageKeys = new String[0];
            stageFallbacks = new String[0];
            stageScales = new float[0];
            stageModelAges = new int[0];
            stageNarrativeMin = new float[0];
            stageNarrativeMax = new float[0];
        }

        com.aetherianartificer.townstead.root.personality.PersonalityDef personality =
                com.aetherianartificer.townstead.root.personality.PersonalityRegistry.byId(
                        com.aetherianartificer.townstead.data.DataPackLang.parseId(life.getString("personalityId")));
        String personalityName = personality == null ? "" : personality.displayName().getString();
        String personalityDesc = personality == null ? "" : personality.description().getString();

        // The personalities this villager's origin allows, for the editor's dynamic picker. Custom
        // refs carry their resolved display name; a bare base-enum ref carries an empty name and the
        // client resolves it via MCA's own Personality.getName().
        java.util.List<String> poolList = com.aetherianartificer.townstead.root.personality.PersonalityResolver
                .poolRefs(com.aetherianartificer.townstead.data.DataPackLang.parseId(
                        life.contains("rootId") ? life.getString("rootId") : life.getString("originId"))); // legacy fallback
        String[] personalityPoolRefs = poolList.toArray(new String[0]);
        String[] personalityPoolNames = new String[personalityPoolRefs.length];
        for (int i = 0; i < personalityPoolRefs.length; i++) {
            com.aetherianartificer.townstead.root.personality.PersonalityDef d =
                    com.aetherianartificer.townstead.root.personality.PersonalityResolver.def(personalityPoolRefs[i]);
            personalityPoolNames[i] = d == null ? "" : d.displayName().getString();
        }

        return new com.aetherianartificer.townstead.calendar.VillagerLifeSyncPayload(
                villager.getId(),
                birth.year(), birthMonthIndex, birthDayOfMonth,
                month[0], month[1], ageYears, stamped,
                isSenior, seniorPermil,
                bioAgeDays, immortal, ageless, currentStageIndex,
                stageDays, stageIds, stageKeys, stageFallbacks, narrativeAge, stageScales, stageModelAges,
                stageNarrativeMin, stageNarrativeMax, narrativeRate, seniorStageIndex,
                personalityName, personalityDesc,
                personalityPoolRefs, personalityPoolNames
        );
    }

    public static void townstead$broadcastCalendarSync(MinecraftServer server) {
        if (server == null) return;
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            townstead$sendCalendarSync(sp);
        }
    }

    public static void townstead$sendCalendarSync(ServerPlayer player) {
        if (player == null) return;
        //? if neoforge {
        PacketDistributor.sendToPlayer(player, townstead$calendarSync(player));
        //?} else if forge {
        /*TownsteadNetwork.sendToPlayer(player, townstead$calendarSync(player));
        *///?}
    }

    private static String townstead$playerLocale(ServerPlayer player) {
        //? if >=1.21 {
        return player.clientInformation().language();
        //?} else {
        /*return player.getLanguage();
        *///?}
    }

    public static void townstead$broadcastStampSync(MinecraftServer server) {
        if (server == null) return;
        // Per-player: each gets their own private stamps plus all public ones.
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            com.aetherianartificer.townstead.calendar.CalendarStampSyncPayload payload =
                    com.aetherianartificer.townstead.calendar.CalendarStampServer.snapshotFor(server, sp);
            //? if neoforge {
            PacketDistributor.sendToPlayer(sp, payload);
            //?} else if forge {
            /*TownsteadNetwork.sendToPlayer(sp, payload);
            *///?}
        }
    }

    /**
     * Send the origin catalog and the player's own current origin to one player.
     * Fired on login and on datapack reload (via OnDatapackSyncEvent), so the
     * picker can list/label origins even on a client whose datapack registry is
     * empty.
     */
    public static void townstead$sendRootData(ServerPlayer sp) {
        if (sp == null) return;
        // Never let a cosmetic catalog/sync failure abort the player's login.
        try {
            com.aetherianartificer.townstead.root.RootCatalog.Snapshot originSnap =
                    com.aetherianartificer.townstead.root.RootCatalog.build();
            com.aetherianartificer.townstead.root.RootCatalogSyncPayload catalog =
                    new com.aetherianartificer.townstead.root.RootCatalogSyncPayload(
                            originSnap.origins(), originSnap.genes(), originSnap.traits(), originSnap.rigs(),
                            originSnap.entityGroups(), originSnap.looks(), originSnap.browse());
            // A root that gained genes since this player chose it (a pack update) catches them up here.
            com.aetherianartificer.townstead.root.PlayerRoot.fillMissingGenes(sp);
            String selfRootId = com.aetherianartificer.townstead.root.PlayerRoot.getRootId(sp);
            com.aetherianartificer.townstead.root.RootSyncS2CPayload self =
                    new com.aetherianartificer.townstead.root.RootSyncS2CPayload(
                            com.aetherianartificer.townstead.root.RootSetC2SPayload.SELF, selfRootId);
            // Also keyed by the player's network id so the skin-tint layer can paint their
            // own genetics model (the SELF entry is only used by the editor's picker).
            com.aetherianartificer.townstead.root.RootSyncS2CPayload selfEntity =
                    new com.aetherianartificer.townstead.root.RootSyncS2CPayload(sp.getId(), selfRootId);
            com.aetherianartificer.townstead.root.ExpressedGenesS2CPayload selfGenes =
                    com.aetherianartificer.townstead.root.ExpressedGenesS2CPayload.forEntity(sp.getId(), sp);
            com.aetherianartificer.townstead.client.catalog.CatalogSyncS2CPayload buildingCatalog =
                    com.aetherianartificer.townstead.client.catalog.CatalogSyncS2CPayload.snapshot();
            //? if neoforge {
            PacketDistributor.sendToPlayer(sp, catalog);
            PacketDistributor.sendToPlayer(sp, self);
            PacketDistributor.sendToPlayer(sp, selfEntity);
            PacketDistributor.sendToPlayer(sp, selfGenes);
            PacketDistributor.sendToPlayer(sp, buildingCatalog);
            //?} else if forge {
            /*TownsteadNetwork.sendToPlayer(sp, catalog);
            TownsteadNetwork.sendToPlayer(sp, self);
            TownsteadNetwork.sendToPlayer(sp, selfEntity);
            TownsteadNetwork.sendToPlayer(sp, selfGenes);
            TownsteadNetwork.sendToPlayer(sp, buildingCatalog);
            *///?}
            com.aetherianartificer.townstead.root.attachment.AttachmentSync.sendManifest(sp);
            //? if neoforge {
            PacketDistributor.sendToPlayer(sp,
                    com.aetherianartificer.townstead.pheno.particle.DataParticlesS2CPayload.snapshot());
            PacketDistributor.sendToPlayer(sp,
                    com.aetherianartificer.townstead.profession.ProfessionClothingSyncPayload.snapshot());
            //?} else if forge {
            /*TownsteadNetwork.sendToPlayer(sp,
                    com.aetherianartificer.townstead.pheno.particle.DataParticlesS2CPayload.snapshot());
            TownsteadNetwork.sendToPlayer(sp,
                    com.aetherianartificer.townstead.profession.ProfessionClothingSyncPayload.snapshot());
            *///?}
        } catch (Exception ex) {
            LOGGER.error("Failed to send origin data to {}", sp.getName().getString(), ex);
        }
    }

    /**
     * Re-broadcast {@link com.aetherianartificer.townstead.calendar.VillagerLifeSyncPayload}
     * for every loaded VillagerEntityMCA to its tracking players. Used when
     * the calendar profile or epoch changes — birth-date strings are
     * pre-resolved server-side, so without a re-broadcast clients keep
     * showing the previous calendar's date.
     *
     * Cost: O(loaded villagers × tracking players per villager). Profile
     * changes are rare, so the one-shot cost is fine.
     */
    public static void townstead$broadcastAllVillagerLifeSync(MinecraftServer server) {
        if (server == null) return;
        for (net.minecraft.server.level.ServerLevel level : server.getAllLevels()) {
            for (net.minecraft.world.entity.Entity entity : level.getAllEntities()) {
                if (!(entity instanceof VillagerEntityMCA villager)) continue;
                com.aetherianartificer.townstead.calendar.VillagerLifeSyncPayload payload =
                        townstead$lifeSync(villager);
                if (payload == null) continue;
                //? if neoforge {
                PacketDistributor.sendToPlayersTrackingEntity(villager, payload);
                //?} else if forge {
                /*TownsteadNetwork.sendToTrackingEntity(villager, payload);
                *///?}
            }
        }
    }

}

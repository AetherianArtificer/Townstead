package com.aetherianartificer.townstead;

import com.aetherianartificer.townstead.switchboard.Switchboard;

import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
//? if neoforge {
import net.neoforged.neoforge.common.ModConfigSpec;
//?} else if forge {
/*import net.minecraftforge.common.ForgeConfigSpec;
*///?}
import com.aetherianartificer.townstead.compat.ModCompat;
import com.aetherianartificer.townstead.compat.thirst.ThirstBridgeResolver;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.Collections;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.Set;

public final class TownsteadConfig {
    private TownsteadConfig() {}

    public enum ResourceHudAnchor {
        TOP_LEFT, TOP_CENTER, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_CENTER, BOTTOM_RIGHT, PACK_DECIDED
    }
    public enum ResourceHudVisibility { CONTEXTUAL, NOT_AT_REST, ALWAYS, NEVER }
    public enum ResourceHudStack { DOWN, RIGHT }
    public enum ResourceHudExitStyle { INSTANT, FADE, SLIDE, FLICKER }

    private static volatile ProtectedStorageRules protectedStorageRules = ProtectedStorageRules.empty();

    /** Every system a world can switch off, in the order the setup screen lists them. */
    public static final List<String> SYSTEM_NAMES = List.of("careers", "work", "farming", "fishing", "shepherding",
            "hospitality", "clothing", "shifts", "hangouts", "reactions", "roots", "cultures", "naming",
            "chronicles", "politics", "spirit", "calendar", "quests", "stories", "personas");
    public static final Map<String, Supplier<Boolean>> SYSTEMS;

    //? if neoforge {
    public static final ModConfigSpec SERVER_SPEC;
    public static final ModConfigSpec CLIENT_SPEC;

    public static final ModConfigSpec.BooleanValue ENABLE_SELF_INVENTORY_EATING;
    public static final ModConfigSpec.BooleanValue ENABLE_SELF_INVENTORY_DRINKING;
    public static final ModConfigSpec.BooleanValue ENABLE_GROUND_ITEM_SOURCING;
    public static final ModConfigSpec.BooleanValue ENABLE_GROUND_ITEM_THIRST_SOURCING;
    public static final ModConfigSpec.BooleanValue ENABLE_CONTAINER_SOURCING;
    public static final ModConfigSpec.BooleanValue ENABLE_CONTAINER_THIRST_SOURCING;
    public static final ModConfigSpec.BooleanValue ENABLE_CROP_SOURCING;
    public static final ModConfigSpec.BooleanValue PREFER_SERVED_FOOD;
    public static final ModConfigSpec.BooleanValue ENABLE_CHORUS_FRUIT_TELEPORT;
    public static final ModConfigSpec.BooleanValue ENABLE_EMPTY_CONTAINER_DROPOFF;
    public static final ModConfigSpec.BooleanValue ENABLE_CROP_THIRST_SOURCING;
    public static final ModConfigSpec.BooleanValue ENABLE_VILLAGER_HUNGER;
    public static final ModConfigSpec.DoubleValue NEEDS_PACE;
    public static final ModConfigSpec.BooleanValue NEEDS_CAN_KILL;
    public static final ModConfigSpec.BooleanValue TEENS_MAY_DRINK_ALCOHOL;
    public static final ModConfigSpec.BooleanValue ENABLE_VILLAGER_THIRST;
    public static final ModConfigSpec.BooleanValue THIRST_LETHAL_FALLBACK;
    public static final ModConfigSpec.BooleanValue ENABLE_COOK_WATER_PURIFICATION;
    public static final ModConfigSpec.BooleanValue PREFER_KITCHEN_STORAGE_FOR_EMPTY_BOTTLES;
    public static final ModConfigSpec.ConfigValue<String> PREFERRED_THIRST_BACKEND;
    public static final ModConfigSpec.BooleanValue ENABLE_FARM_ASSIST;
    public static final ModConfigSpec.BooleanValue ENABLE_WORK_SUPPLY_AUTOMATION;
    public static final ModConfigSpec.BooleanValue ENABLE_HARVEST_OUTPUT_STORAGE;
    public static final ModConfigSpec.IntValue FARMER_FARM_RADIUS;
    public static final ModConfigSpec.IntValue FARMER_CELL_COOLDOWN_TICKS;
    public static final ModConfigSpec.IntValue FARMER_PATHFAIL_MAX_RETRIES;
    public static final ModConfigSpec.IntValue FARMER_IDLE_BACKOFF_TICKS;
    public static final ModConfigSpec.BooleanValue ENABLE_FARMER_WATER_PLACEMENT;
    public static final ModConfigSpec.IntValue FARMER_WATER_SOURCE_SEARCH_RADIUS;
    public static final ModConfigSpec.IntValue FARMER_WATER_SOURCE_VERTICAL_RADIUS;
    public static final ModConfigSpec.IntValue FARMER_GROOM_RADIUS;
    public static final ModConfigSpec.IntValue FARMER_GROOM_SCAN_INTERVAL_TICKS;
    public static final ModConfigSpec.BooleanValue DEBUG_VILLAGER_AI;
    public static final ModConfigSpec.BooleanValue ENABLE_WORK_FEEDBACK;
    public static final ModConfigSpec.BooleanValue ENABLE_CONVERSATIONS;
    public static final ModConfigSpec.DoubleValue IDLE_CONVERSATION_CHANCE;
    public static final ModConfigSpec.BooleanValue ENABLE_REPEATED_WORK_REQUESTS;
    public static final ModConfigSpec.IntValue MINIMUM_WORK_REQUEST_INTERVAL_TICKS;
    public static final ModConfigSpec.IntValue FISHERMAN_WATER_SEARCH_RADIUS;
    public static final ModConfigSpec.IntValue FISHERMAN_INVENTORY_FULL_THRESHOLD;
    public static final ModConfigSpec.BooleanValue ALLOW_LETHAL_WORK;
    public static final ModConfigSpec.IntValue LETHAL_WORK_COOLDOWN_TICKS;
    public static final ModConfigSpec.BooleanValue PROCESS_TROPHY_OUTPUTS;
    public static final ModConfigSpec.EnumValue<com.aetherianartificer.townstead.hunger.CannibalismPolicy.Mode> CANNIBALISM_MODE;
    public static final ModConfigSpec.BooleanValue CANNIBALISM_PRODUCE;
    public static final ModConfigSpec.EnumValue<com.aetherianartificer.townstead.compat.vampirism.VampireFeeding> VAMPIRE_FEEDING;
    public static final ModConfigSpec.BooleanValue VAMPIRE_INFECTION;
    public static final ModConfigSpec.BooleanValue VAMPIRE_REPLACE_SPAWNS;
    public static final ModConfigSpec.BooleanValue WEREWOLF_REPLACE_SPAWNS;
    public static final ModConfigSpec.BooleanValue HUNTER_REPLACE_SPAWNS;
    public static final ModConfigSpec.BooleanValue ENABLE_FEEDING_YOUNG;
    public static final ModConfigSpec.BooleanValue ENABLE_HYDRATING_YOUNG;
    public static final ModConfigSpec.BooleanValue ENABLE_NON_PARENT_CAREGIVERS;
    public static final ModConfigSpec.BooleanValue RESPECT_PROTECTED_STORAGE;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> PROTECTED_STORAGE_BLOCKS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> PROTECTED_STORAGE_TAGS;
    public static final ModConfigSpec.BooleanValue MUTE_MOOD_VOCALIZATIONS;
    public static final ModConfigSpec.BooleanValue USE_TOWNSTEAD_CATALOG;
    public static final ModConfigSpec.BooleanValue SHOW_VILLAGER_AGE;
    public static final ModConfigSpec.BooleanValue USE_RPG_DIALOGUE;
    public static final ModConfigSpec.EnumValue<com.aetherianartificer.townstead.client.gui.dialogue.DialogueTextSpeed> DIALOGUE_TEXT_SPEED;
    public static final ModConfigSpec.ConfigValue<String> DIALOGUE_THEME;
    public static final ModConfigSpec.BooleanValue CHARACTER_DIALOGUE_THEMES;
    public static final ModConfigSpec.BooleanValue SHOW_STORY_MARKS;
    public static final ModConfigSpec.EnumValue<com.aetherianartificer.townstead.client.story.StoryMarkStyle> STORY_MARK_STYLE;
    public static final ModConfigSpec.EnumValue<ResourceHudAnchor> RESOURCE_HUD_ANCHOR;
    public static final ModConfigSpec.EnumValue<com.aetherianartificer.townstead.temperature.TemperatureData.Unit> TEMPERATURE_UNIT;
    public static final ModConfigSpec.EnumValue<ResourceHudVisibility> RESOURCE_HUD_VISIBILITY;
    public static final ModConfigSpec.EnumValue<ResourceHudStack> RESOURCE_HUD_STACK;
    public static final ModConfigSpec.EnumValue<ResourceHudExitStyle> RESOURCE_HUD_EXIT_STYLE;
    public static final ModConfigSpec.IntValue RESOURCE_HUD_OFFSET_X;
    public static final ModConfigSpec.IntValue RESOURCE_HUD_OFFSET_Y;
    public static final ModConfigSpec.DoubleValue RESOURCE_HUD_SCALE;
    public static final ModConfigSpec.IntValue RESOURCE_HUD_HOLD_TICKS;
    public static final ModConfigSpec.IntValue RESOURCE_HUD_FADE_TICKS;
    public static final ModConfigSpec.BooleanValue RESOURCE_HUD_SHOW_VALUES;
    public static final ModConfigSpec.BooleanValue REDUCE_MOTION;
    public static final ModConfigSpec.EnumValue<com.aetherianartificer.townstead.client.attachment.PhysicsQuality> ATTACHMENT_PHYSICS;
    public static final ModConfigSpec.BooleanValue SOFT_PART_PUSH;
    public static final ModConfigSpec.BooleanValue ENABLE_SEVERING;
    public static final ModConfigSpec.BooleanValue ENABLE_GORE;
    public static final ModConfigSpec.BooleanValue DIALOGUE_DISABLE_PARTICLES;
    public static final ModConfigSpec.BooleanValue DIALOGUE_DISABLE_CAMERA;
    public static final ModConfigSpec.BooleanValue SPIRIT_COLORBLIND_PATTERNS;
    public static final ModConfigSpec.BooleanValue SPIRIT_NARRATION;
    public static final ModConfigSpec.BooleanValue SPIRIT_LARGER_HIT_TARGETS;
    public static final ModConfigSpec.BooleanValue SPIRIT_HIGH_CONTRAST;
    public static final ModConfigSpec.DoubleValue SPIRIT_FONT_SCALE;
    public static final ModConfigSpec.BooleanValue ENABLE_TOWNSTEAD_COOK;
    public static final ModConfigSpec.BooleanValue ENABLE_VILLAGER_FATIGUE;
    public static final ModConfigSpec.BooleanValue ENABLE_VILLAGER_TEMPERATURE;
    public static final ModConfigSpec.ConfigValue<String> PREFERRED_TEMPERATURE_BACKEND;
    public static final ModConfigSpec.ConfigValue<String> CLIMATE_AUTHORITY;
    public static final ModConfigSpec.BooleanValue ENABLE_FATIGUE_ALERTS;
    public static final ModConfigSpec.ConfigValue<Double> FATIGUE_NOCTURNAL_MULTIPLIER;
    public static final ModConfigSpec.ConfigValue<Double> FATIGUE_MISALIGNED_MULTIPLIER;
    public static final ModConfigSpec.BooleanValue DEBUG_VILLAGER_SLEEP;
    public static final ModConfigSpec.BooleanValue DEBUG_LOGGING;
    public static final ModConfigSpec.BooleanValue FAR_VILLAGER_DETAIL;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> API_DENIED_WRITE_SOURCES;
    public static final ModConfigSpec.BooleanValue ENABLE_MCA_BUILDING_DISCOVERY;
    public static final ModConfigSpec.BooleanValue ENABLE_ENCLOSURE_RECOGNITION;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> BLOCKED_ROOTS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> BLOCKED_SPECIES;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> BLOCKED_ANCESTRIES;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> BLOCKED_LINEAGES;
    public static final ModConfigSpec.BooleanValue ALLOW_ROOT_CHOICE_IN_DESTINY;
    public static final ModConfigSpec.BooleanValue ALLOW_ASPECT_START;
    public static final ModConfigSpec.IntValue ROOT_DISCOVERY_HEARTS;
    public static final ModConfigSpec.BooleanValue ROOT_HOSTILITY;
    public static final ModConfigSpec.BooleanValue PEACEFUL_ROOTS_SHARE_VILLAGES;
    public static final ModConfigSpec.EnumValue<com.aetherianartificer.townstead.rebirth.RebirthMode> REBIRTH_MODE;
    public static final ModConfigSpec.IntValue REBIRTH_RELEARN_SPEED;
    public static final ModConfigSpec.BooleanValue PERSONA_PERMADEATH;
    public static final ModConfigSpec.EnumValue<com.aetherianartificer.townstead.downed.DownedRecovery> DOWNED_RECOVERY;
    public static final ModConfigSpec.EnumValue<com.aetherianartificer.townstead.naming.NameStyle> NAME_STYLE;
    public static final ModConfigSpec.EnumValue<com.aetherianartificer.townstead.naming.NameStyle> NAMEPLATE_NAME_STYLE;
    public static final ModConfigSpec.BooleanValue ENABLE_STABLE_NAMING_REGISTERS;
    public static final ModConfigSpec.ConfigValue<String> CALENDAR_PROFILE;
    public static final ModConfigSpec.BooleanValue CALENDAR_REAL_CLOCK;
    public static final ModConfigSpec.DoubleValue AGING_SCALE;
    public static final ModConfigSpec.BooleanValue DISABLE_VILLAGER_AGING;
    public static final ModConfigSpec.BooleanValue ENABLE_SENIORS;
    public static final ModConfigSpec.BooleanValue CALENDAR_RANDOMIZE_START;
    public static final ModConfigSpec.IntValue CALENDAR_START_YEAR_MIN;
    public static final ModConfigSpec.IntValue CALENDAR_START_YEAR_MAX;
    //?} else if forge {
    /*public static final ForgeConfigSpec SERVER_SPEC;
    public static final ForgeConfigSpec CLIENT_SPEC;

    public static final ForgeConfigSpec.BooleanValue ENABLE_SELF_INVENTORY_EATING;
    public static final ForgeConfigSpec.BooleanValue ENABLE_SELF_INVENTORY_DRINKING;
    public static final ForgeConfigSpec.BooleanValue ENABLE_GROUND_ITEM_SOURCING;
    public static final ForgeConfigSpec.BooleanValue ENABLE_GROUND_ITEM_THIRST_SOURCING;
    public static final ForgeConfigSpec.BooleanValue ENABLE_CONTAINER_SOURCING;
    public static final ForgeConfigSpec.BooleanValue ENABLE_CONTAINER_THIRST_SOURCING;
    public static final ForgeConfigSpec.BooleanValue ENABLE_CROP_SOURCING;
    public static final ForgeConfigSpec.BooleanValue PREFER_SERVED_FOOD;
    public static final ForgeConfigSpec.BooleanValue ENABLE_CHORUS_FRUIT_TELEPORT;
    public static final ForgeConfigSpec.BooleanValue ENABLE_EMPTY_CONTAINER_DROPOFF;
    public static final ForgeConfigSpec.BooleanValue ENABLE_CROP_THIRST_SOURCING;
    public static final ForgeConfigSpec.BooleanValue ENABLE_VILLAGER_HUNGER;
    public static final ForgeConfigSpec.DoubleValue NEEDS_PACE;
    public static final ForgeConfigSpec.BooleanValue NEEDS_CAN_KILL;
    public static final ForgeConfigSpec.BooleanValue TEENS_MAY_DRINK_ALCOHOL;
    public static final ForgeConfigSpec.BooleanValue ENABLE_VILLAGER_THIRST;
    public static final ForgeConfigSpec.BooleanValue THIRST_LETHAL_FALLBACK;
    public static final ForgeConfigSpec.BooleanValue ENABLE_COOK_WATER_PURIFICATION;
    public static final ForgeConfigSpec.BooleanValue PREFER_KITCHEN_STORAGE_FOR_EMPTY_BOTTLES;
    public static final ForgeConfigSpec.ConfigValue<String> PREFERRED_THIRST_BACKEND;
    public static final ForgeConfigSpec.BooleanValue ENABLE_FARM_ASSIST;
    public static final ForgeConfigSpec.BooleanValue ENABLE_WORK_SUPPLY_AUTOMATION;
    public static final ForgeConfigSpec.BooleanValue ENABLE_HARVEST_OUTPUT_STORAGE;
    public static final ForgeConfigSpec.IntValue FARMER_FARM_RADIUS;
    public static final ForgeConfigSpec.IntValue FARMER_CELL_COOLDOWN_TICKS;
    public static final ForgeConfigSpec.IntValue FARMER_PATHFAIL_MAX_RETRIES;
    public static final ForgeConfigSpec.IntValue FARMER_IDLE_BACKOFF_TICKS;
    public static final ForgeConfigSpec.BooleanValue ENABLE_FARMER_WATER_PLACEMENT;
    public static final ForgeConfigSpec.IntValue FARMER_WATER_SOURCE_SEARCH_RADIUS;
    public static final ForgeConfigSpec.IntValue FARMER_WATER_SOURCE_VERTICAL_RADIUS;
    public static final ForgeConfigSpec.IntValue FARMER_GROOM_RADIUS;
    public static final ForgeConfigSpec.IntValue FARMER_GROOM_SCAN_INTERVAL_TICKS;
    public static final ForgeConfigSpec.BooleanValue DEBUG_VILLAGER_AI;
    public static final ForgeConfigSpec.BooleanValue ENABLE_WORK_FEEDBACK;
    public static final ForgeConfigSpec.BooleanValue ENABLE_CONVERSATIONS;
    public static final ForgeConfigSpec.DoubleValue IDLE_CONVERSATION_CHANCE;
    public static final ForgeConfigSpec.BooleanValue ENABLE_REPEATED_WORK_REQUESTS;
    public static final ForgeConfigSpec.IntValue MINIMUM_WORK_REQUEST_INTERVAL_TICKS;
    public static final ForgeConfigSpec.IntValue FISHERMAN_WATER_SEARCH_RADIUS;
    public static final ForgeConfigSpec.IntValue FISHERMAN_INVENTORY_FULL_THRESHOLD;
    public static final ForgeConfigSpec.BooleanValue ALLOW_LETHAL_WORK;
    public static final ForgeConfigSpec.IntValue LETHAL_WORK_COOLDOWN_TICKS;
    public static final ForgeConfigSpec.BooleanValue PROCESS_TROPHY_OUTPUTS;
    public static final ForgeConfigSpec.EnumValue<com.aetherianartificer.townstead.hunger.CannibalismPolicy.Mode> CANNIBALISM_MODE;
    public static final ForgeConfigSpec.BooleanValue CANNIBALISM_PRODUCE;
    public static final ForgeConfigSpec.EnumValue<com.aetherianartificer.townstead.compat.vampirism.VampireFeeding> VAMPIRE_FEEDING;
    public static final ForgeConfigSpec.BooleanValue VAMPIRE_INFECTION;
    public static final ForgeConfigSpec.BooleanValue VAMPIRE_REPLACE_SPAWNS;
    public static final ForgeConfigSpec.BooleanValue WEREWOLF_REPLACE_SPAWNS;
    public static final ForgeConfigSpec.BooleanValue HUNTER_REPLACE_SPAWNS;
    public static final ForgeConfigSpec.BooleanValue ENABLE_FEEDING_YOUNG;
    public static final ForgeConfigSpec.BooleanValue ENABLE_HYDRATING_YOUNG;
    public static final ForgeConfigSpec.BooleanValue ENABLE_NON_PARENT_CAREGIVERS;
    public static final ForgeConfigSpec.BooleanValue RESPECT_PROTECTED_STORAGE;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> PROTECTED_STORAGE_BLOCKS;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> PROTECTED_STORAGE_TAGS;
    public static final ForgeConfigSpec.BooleanValue MUTE_MOOD_VOCALIZATIONS;
    public static final ForgeConfigSpec.BooleanValue USE_TOWNSTEAD_CATALOG;
    public static final ForgeConfigSpec.BooleanValue SHOW_VILLAGER_AGE;
    public static final ForgeConfigSpec.BooleanValue USE_RPG_DIALOGUE;
    public static final ForgeConfigSpec.EnumValue<com.aetherianartificer.townstead.client.gui.dialogue.DialogueTextSpeed> DIALOGUE_TEXT_SPEED;
    public static final ForgeConfigSpec.ConfigValue<String> DIALOGUE_THEME;
    public static final ForgeConfigSpec.BooleanValue CHARACTER_DIALOGUE_THEMES;
    public static final ForgeConfigSpec.BooleanValue SHOW_STORY_MARKS;
    public static final ForgeConfigSpec.EnumValue<com.aetherianartificer.townstead.client.story.StoryMarkStyle> STORY_MARK_STYLE;
    public static final ForgeConfigSpec.EnumValue<ResourceHudAnchor> RESOURCE_HUD_ANCHOR;
    public static final ForgeConfigSpec.EnumValue<com.aetherianartificer.townstead.temperature.TemperatureData.Unit> TEMPERATURE_UNIT;
    public static final ForgeConfigSpec.EnumValue<ResourceHudVisibility> RESOURCE_HUD_VISIBILITY;
    public static final ForgeConfigSpec.EnumValue<ResourceHudStack> RESOURCE_HUD_STACK;
    public static final ForgeConfigSpec.EnumValue<ResourceHudExitStyle> RESOURCE_HUD_EXIT_STYLE;
    public static final ForgeConfigSpec.IntValue RESOURCE_HUD_OFFSET_X;
    public static final ForgeConfigSpec.IntValue RESOURCE_HUD_OFFSET_Y;
    public static final ForgeConfigSpec.DoubleValue RESOURCE_HUD_SCALE;
    public static final ForgeConfigSpec.IntValue RESOURCE_HUD_HOLD_TICKS;
    public static final ForgeConfigSpec.IntValue RESOURCE_HUD_FADE_TICKS;
    public static final ForgeConfigSpec.BooleanValue RESOURCE_HUD_SHOW_VALUES;
    public static final ForgeConfigSpec.BooleanValue REDUCE_MOTION;
    public static final ForgeConfigSpec.EnumValue<com.aetherianartificer.townstead.client.attachment.PhysicsQuality> ATTACHMENT_PHYSICS;
    public static final ForgeConfigSpec.BooleanValue SOFT_PART_PUSH;
    public static final ForgeConfigSpec.BooleanValue ENABLE_SEVERING;
    public static final ForgeConfigSpec.BooleanValue ENABLE_GORE;
    public static final ForgeConfigSpec.BooleanValue DIALOGUE_DISABLE_PARTICLES;
    public static final ForgeConfigSpec.BooleanValue DIALOGUE_DISABLE_CAMERA;
    public static final ForgeConfigSpec.BooleanValue SPIRIT_COLORBLIND_PATTERNS;
    public static final ForgeConfigSpec.BooleanValue SPIRIT_NARRATION;
    public static final ForgeConfigSpec.BooleanValue SPIRIT_LARGER_HIT_TARGETS;
    public static final ForgeConfigSpec.BooleanValue SPIRIT_HIGH_CONTRAST;
    public static final ForgeConfigSpec.DoubleValue SPIRIT_FONT_SCALE;
    public static final ForgeConfigSpec.BooleanValue ENABLE_TOWNSTEAD_COOK;
    public static final ForgeConfigSpec.BooleanValue ENABLE_VILLAGER_FATIGUE;
    public static final ForgeConfigSpec.BooleanValue ENABLE_VILLAGER_TEMPERATURE;
    public static final ForgeConfigSpec.ConfigValue<String> PREFERRED_TEMPERATURE_BACKEND;
    public static final ForgeConfigSpec.ConfigValue<String> CLIMATE_AUTHORITY;
    public static final ForgeConfigSpec.BooleanValue ENABLE_FATIGUE_ALERTS;
    public static final ForgeConfigSpec.ConfigValue<Double> FATIGUE_NOCTURNAL_MULTIPLIER;
    public static final ForgeConfigSpec.ConfigValue<Double> FATIGUE_MISALIGNED_MULTIPLIER;
    public static final ForgeConfigSpec.BooleanValue DEBUG_VILLAGER_SLEEP;
    public static final ForgeConfigSpec.BooleanValue DEBUG_LOGGING;
    public static final ForgeConfigSpec.BooleanValue FAR_VILLAGER_DETAIL;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> API_DENIED_WRITE_SOURCES;
    public static final ForgeConfigSpec.BooleanValue ENABLE_MCA_BUILDING_DISCOVERY;
    public static final ForgeConfigSpec.BooleanValue ENABLE_ENCLOSURE_RECOGNITION;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> BLOCKED_ROOTS;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> BLOCKED_SPECIES;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> BLOCKED_ANCESTRIES;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> BLOCKED_LINEAGES;
    public static final ForgeConfigSpec.BooleanValue ALLOW_ROOT_CHOICE_IN_DESTINY;
    public static final ForgeConfigSpec.BooleanValue ALLOW_ASPECT_START;
    public static final ForgeConfigSpec.IntValue ROOT_DISCOVERY_HEARTS;
    public static final ForgeConfigSpec.BooleanValue ROOT_HOSTILITY;
    public static final ForgeConfigSpec.BooleanValue PEACEFUL_ROOTS_SHARE_VILLAGES;
    public static final ForgeConfigSpec.EnumValue<com.aetherianartificer.townstead.rebirth.RebirthMode> REBIRTH_MODE;
    public static final ForgeConfigSpec.IntValue REBIRTH_RELEARN_SPEED;
    public static final ForgeConfigSpec.BooleanValue PERSONA_PERMADEATH;
    public static final ForgeConfigSpec.EnumValue<com.aetherianartificer.townstead.downed.DownedRecovery> DOWNED_RECOVERY;
    public static final ForgeConfigSpec.EnumValue<com.aetherianartificer.townstead.naming.NameStyle> NAME_STYLE;
    public static final ForgeConfigSpec.EnumValue<com.aetherianartificer.townstead.naming.NameStyle> NAMEPLATE_NAME_STYLE;
    public static final ForgeConfigSpec.BooleanValue ENABLE_STABLE_NAMING_REGISTERS;
    public static final ForgeConfigSpec.ConfigValue<String> CALENDAR_PROFILE;
    public static final ForgeConfigSpec.BooleanValue CALENDAR_REAL_CLOCK;
    public static final ForgeConfigSpec.DoubleValue AGING_SCALE;
    public static final ForgeConfigSpec.BooleanValue DISABLE_VILLAGER_AGING;
    public static final ForgeConfigSpec.BooleanValue ENABLE_SENIORS;
    public static final ForgeConfigSpec.BooleanValue CALENDAR_RANDOMIZE_START;
    public static final ForgeConfigSpec.IntValue CALENDAR_START_YEAR_MIN;
    public static final ForgeConfigSpec.IntValue CALENDAR_START_YEAR_MAX;
    *///?}

    static {
        //? if neoforge {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        //?} else if forge {
        /*ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        *///?}

        // ── Systems ──
        b.translation("townstead.configuration.systems").push("systems");
        Map<String, Supplier<Boolean>> systems = new LinkedHashMap<>();
        for (String system : SYSTEM_NAMES) {
            systems.put(system, b.translation("townstead.configuration.systems." + system)
                    .comment("Run the " + system + " system in this world. When false it stops acting; its saved data is kept.")
                    .define(system, true));
        }
        SYSTEMS = Collections.unmodifiableMap(systems);
        b.pop();

        // ── Needs ──
        b.translation("townstead.configuration.needs").push("needs");
        NEEDS_PACE = b
                .translation("townstead.configuration.needs.pace")
                .comment("How fast hunger, thirst and tiredness build up. 1.0 is normal, 0.5 is half as fast.")
                .defineInRange("pace", 1.0, 0.25, 3.0);
        NEEDS_CAN_KILL = b
                .translation("townstead.configuration.needs.canKill")
                .comment("Villagers with no food or no water left take damage, like a starving player. Babies are spared.")
                .define("canKill", false);
        TEENS_MAY_DRINK_ALCOHOL = b
                .translation("townstead.configuration.needs.teensMayDrinkAlcohol")
                .comment("Teens may drink alcohol. Children and younger never do.")
                .define("teensMayDrinkAlcohol", false);
        b.translation("townstead.configuration.needs.hunger").push("hunger");
        ENABLE_VILLAGER_HUNGER = b
                .translation("townstead.configuration.needs.hunger.enableVillagerHunger")
                .comment("Enable villager hunger simulation. When disabled, villagers skip all hunger decay, eating behaviors, and hunger-driven mood drift.")
                .define("enableVillagerHunger", true);
        ENABLE_SELF_INVENTORY_EATING = b
                .translation("townstead.configuration.needs.hunger.enableSelfInventoryEating")
                .comment("Allow villagers to eat from their own inventory.")
                .define("enableSelfInventoryEating", true);
        ENABLE_GROUND_ITEM_SOURCING = b
                .translation("townstead.configuration.needs.hunger.enableGroundItemSourcing")
                .comment("Allow villagers to collect food from ground items.")
                .define("enableGroundItemSourcing", true);
        ENABLE_CONTAINER_SOURCING = b
                .translation("townstead.configuration.needs.hunger.enableContainerSourcing")
                .comment("Allow villagers to pull food from containers / item handlers.")
                .define("enableContainerSourcing", true);
        ENABLE_CROP_SOURCING = b
                .translation("townstead.configuration.needs.hunger.enableCropSourcing")
                .comment("Allow villagers to harvest mature crops for food as an emergency fallback. Disabled by default to avoid broad crop scans.")
                .define("enableCropSourcing", false);
        PREFER_SERVED_FOOD = b
                .translation("townstead.configuration.needs.hunger.preferServedFood")
                .comment("Rank plated meals and other served food alongside chests and dropped items, with a bonus, so a nearby laid table beats a far pantry. When false, villagers eat served food only once no stored or dropped food is reachable.")
                .define("preferServedFood", true);
        ENABLE_CHORUS_FRUIT_TELEPORT = b
                .translation("townstead.configuration.needs.hunger.enableChorusFruitTeleport")
                .comment("Let villagers teleport when they eat chorus fruit, just like players do.")
                .define("enableChorusFruitTeleport", true);
        ENABLE_EMPTY_CONTAINER_DROPOFF = b
                .translation("townstead.configuration.needs.hunger.enableEmptyContainerDropoff")
                .comment("Let villagers drop empty containers left from eating/drinking (bowls, bottles, buckets) into nearby storage, preferring kitchen storage. Skipped while actively working so tools aren't taken mid-task.")
                .define("enableEmptyContainerDropoff", true);
        b.pop();
        if (ThirstBridgeResolver.anyThirstModLoaded()) {
            b.translation("townstead.configuration.needs.thirst").push("thirst");
            ENABLE_SELF_INVENTORY_DRINKING = b
                    .translation("townstead.configuration.needs.thirst.enableSelfInventoryDrinking")
                    .comment("Allow villagers to drink thirst-restoring items from their own inventory.")
                    .define("enableSelfInventoryDrinking", true);
            ENABLE_GROUND_ITEM_THIRST_SOURCING = b
                    .translation("townstead.configuration.needs.thirst.enableGroundItemThirstSourcing")
                    .comment("Allow villagers to collect thirst-restoring items from ground items when Thirst Was Taken is installed.")
                    .define("enableGroundItemThirstSourcing", true);
            ENABLE_CONTAINER_THIRST_SOURCING = b
                    .translation("townstead.configuration.needs.thirst.enableContainerThirstSourcing")
                    .comment("Allow villagers to pull thirst-restoring items from containers / item handlers.")
                    .define("enableContainerThirstSourcing", true);
            ENABLE_CROP_THIRST_SOURCING = b
                    .translation("townstead.configuration.needs.thirst.enableCropThirstSourcing")
                    .comment("Allow villagers to harvest mature crops for thirst-restoring food/drink items as an emergency fallback. Disabled by default to avoid broad crop scans.")
                    .define("enableCropThirstSourcing", false);
            ENABLE_VILLAGER_THIRST = b
                    .translation("townstead.configuration.needs.thirst.enableVillagerThirst")
                    .comment("Enable villager thirst simulation when Thirst Was Taken is installed.")
                    .define("enableVillagerThirst", true);
            THIRST_LETHAL_FALLBACK = b
                    .translation("townstead.configuration.needs.thirst.thirstLethalFallback")
                    .comment("Allow dehydration to kill villagers when hardcore status cannot be detected.")
                    .define("thirstLethalFallback", false);
            ENABLE_COOK_WATER_PURIFICATION = b
                    .translation("townstead.configuration.needs.thirst.enableCookWaterPurification")
                    .comment("Allow cook villagers to opportunistically purify impure water bottles in available kitchen skillets.")
                    .define("enableCookWaterPurification", true);
            PREFER_KITCHEN_STORAGE_FOR_EMPTY_BOTTLES = b
                    .translation("townstead.configuration.needs.thirst.preferKitchenStorageForEmptyBottles")
                    .comment("When villagers drink from bottles, prefer depositing empty bottles into kitchen storage.")
                    .define("preferKitchenStorageForEmptyBottles", true);
            PREFERRED_THIRST_BACKEND = b
                    .translation("townstead.configuration.needs.thirst.preferredBackend")
                    .comment("Which thirst mod drives villager thirst when more than one is installed.",
                             "\"auto\" prefers Legendary Survival Overhaul, then Thirst Was Reclaimed / Thirst Was Taken, then ThirstWasTaken2, then Homeostatic, then Tough As Nails.",
                             "\"legendary_survival_overhaul\", \"thirst\", \"thirstwastaken2\", \"homeostatic\" or \"tough_as_nails\" pins that backend, falling back to an installed backend.")
                    // Arrays.asList, not List.of: correct() probes missing keys with null and List.of.contains(null) throws.
                    .defineInList("preferredBackend", "auto", Arrays.asList("auto", "legendary_survival_overhaul", "thirst", "thirstwastaken2", "homeostatic", "tough_as_nails"));
            b.pop();
        } else {
            ENABLE_SELF_INVENTORY_DRINKING = null;
            ENABLE_GROUND_ITEM_THIRST_SOURCING = null;
            ENABLE_CONTAINER_THIRST_SOURCING = null;
            ENABLE_CROP_THIRST_SOURCING = null;
            ENABLE_VILLAGER_THIRST = null;
            THIRST_LETHAL_FALLBACK = null;
            ENABLE_COOK_WATER_PURIFICATION = null;
            PREFER_KITCHEN_STORAGE_FOR_EMPTY_BOTTLES = null;
            PREFERRED_THIRST_BACKEND = null;
        }
        // ── Temperature ──
        b.translation("townstead.configuration.needs.temperature").push("temperature");
        ENABLE_VILLAGER_TEMPERATURE = b
                .translation("townstead.configuration.needs.temperature.enableVillagerTemperature")
                .comment("Enable villager body temperature. Villagers drift toward the climate at their own position, dress for it, and seek a hearth or shade when they cannot cope. Disable to keep every villager comfortable.")
                .define("enableVillagerTemperature", true);
        PREFERRED_TEMPERATURE_BACKEND = b
                .translation("townstead.configuration.needs.temperature.preferredBackend")
                .comment("Which mod reports the ambient temperature at a villager position.",
                         "\"auto\" prefers Legendary Survival Overhaul, then Cold Sweat, then Tough As Nails, then Homeostatic, then the built-in climate model.",
                         "Naming a mod pins it when installed; \"builtin\" ignores temperature mods entirely.")
                // Arrays.asList, not List.of: correct() probes missing keys with null and List.of.contains(null) throws.
                .defineInList("preferredBackend", "auto", Arrays.asList("auto", "legendary_survival_overhaul", "cold_sweat", "tough_as_nails", "homeostatic", "builtin"));
        CLIMATE_AUTHORITY = b
                .translation("townstead.configuration.needs.temperature.climateAuthority")
                .comment("Who decides the climate (seasons, biomes, day and night, weather, dimensions) when a temperature mod is installed.",
                         "\"townstead\": Townstead's climate model drives the temperature mod's world temperature, so every mod agrees. The temperature mod keeps body temperature, clothing and blocks.",
                         "\"backend\": the temperature mod's own climate stands; Townstead only adds what it lacks (seasons, snow, depth).")
                .defineInList("climateAuthority", "townstead", Arrays.asList("townstead", "backend"));
        b.pop();
        // ── Fatigue ──
        b.translation("townstead.configuration.needs.fatigue").push("fatigue");
        ENABLE_VILLAGER_FATIGUE = b
                .translation("townstead.configuration.needs.fatigue.enableVillagerFatigue")
                .comment("Enable villager fatigue simulation. Villagers accumulate fatigue during activity and recover through rest.")
                .define("enableVillagerFatigue", true);
        ENABLE_FATIGUE_ALERTS = b
                .translation("townstead.configuration.needs.fatigue.enableFatigueAlerts")
                .comment("Show local chat alerts when villagers collapse from exhaustion or recover.")
                .define("enableFatigueAlerts", true);
        FATIGUE_NOCTURNAL_MULTIPLIER = b
                .translation("townstead.configuration.needs.fatigue.fatigueNocturnalMultiplier")
                .comment("Fatigue accumulation multiplier when working during aligned cycle hours.")
                .define("fatigueNocturnalMultiplier", 0.75);
        FATIGUE_MISALIGNED_MULTIPLIER = b
                .translation("townstead.configuration.needs.fatigue.fatigueMisalignedMultiplier")
                .comment("Fatigue accumulation multiplier when working during misaligned cycle hours.")
                .define("fatigueMisalignedMultiplier", 1.25);
        b.pop();
        b.pop();

        b.translation("townstead.configuration.conversations").push("conversations");
        ENABLE_CONVERSATIONS = b
                .translation("townstead.configuration.conversations.enabled")
                .comment("Allow autonomous and Pheno villager conversations, including during hangouts. Operator previews remain available.")
                .define("enabled", true);
        IDLE_CONVERSATION_CHANCE = b
                .translation("townstead.configuration.conversations.idleStartChance")
                .comment("Chance per staggered ten-second idle check to invite a nearby available villager. Hangout and Pheno invitations use their own cadence.")
                .defineInRange("idleStartChance", 0.3, 0.0, 1.0);
        b.pop();

        // ── Work feedback ──
        b.translation("townstead.configuration.feedback").push("feedback");
        ENABLE_WORK_FEEDBACK = b
                .translation("townstead.configuration.feedback.enableWorkFeedback")
                .comment("Allow villagers to speak data-authored feedback about their work, including one-time events and repeated requests.")
                .define("enableWorkFeedback", true);
        ENABLE_REPEATED_WORK_REQUESTS = b
                .translation("townstead.configuration.feedback.enableRepeatedWorkRequests")
                .comment("Allow villagers to repeat feedback about blocked work, such as missing supplies, tools, targets, or worksites.")
                .define("enableRepeatedWorkRequests", true);
        MINIMUM_WORK_REQUEST_INTERVAL_TICKS = b
                .translation("townstead.configuration.feedback.minimumRequestIntervalTicks")
                .comment("Minimum ticks between repeated work-feedback messages from one villager. A profession may request a longer interval in its feedback data.")
                .defineInRange("minimumRequestIntervalTicks", 3600, 200, 24000);
        b.pop();

        // ── Farming ──
        b.translation("townstead.configuration.farming").push("farming");
        ENABLE_FARM_ASSIST = b
                .translation("townstead.configuration.farming.enableFarmAssist")
                .comment("Enable lightweight farming assist: anti-trample and idle unstuck nudges for harvest chore.")
                .define("enableFarmAssist", true);
        FARMER_FARM_RADIUS = b
                .translation("townstead.configuration.farming.farmerFarmRadius")
                .comment("Maximum horizontal farm radius around anchor used by farmer AI.")
                .defineInRange("farmerFarmRadius", 12, 4, 32);
        FARMER_CELL_COOLDOWN_TICKS = b
                .translation("townstead.configuration.farming.farmerCellCooldownTicks")
                .comment("Minimum ticks before reworking the same soil cell.")
                .defineInRange("farmerCellCooldownTicks", 120, 0, 2400);
        FARMER_PATHFAIL_MAX_RETRIES = b
                .translation("townstead.configuration.farming.farmerPathfailMaxRetries")
                .comment("How many times a target can fail pathing before temporary blacklist.")
                .defineInRange("farmerPathfailMaxRetries", 3, 1, 20);
        FARMER_IDLE_BACKOFF_TICKS = b
                .translation("townstead.configuration.farming.farmerIdleBackoffTicks")
                .comment("Ticks to wait before reacquiring work after no valid target.")
                .defineInRange("farmerIdleBackoffTicks", 60, 0, 1200);
        ENABLE_FARMER_WATER_PLACEMENT = b
                .translation("townstead.configuration.farming.enableFarmerWaterPlacement")
                .comment("Allow farmers to place water sources in cells painted Water in the plot planner.")
                .define("enableFarmerWaterPlacement", true);
        FARMER_WATER_SOURCE_SEARCH_RADIUS = b
                .translation("townstead.configuration.farming.farmerWaterSourceSearchRadius")
                .comment("Maximum horizontal distance farmers may travel to find water for bucket refills.")
                .defineInRange("farmerWaterSourceSearchRadius", 72, 8, 192);
        FARMER_WATER_SOURCE_VERTICAL_RADIUS = b
                .translation("townstead.configuration.farming.farmerWaterSourceVerticalRadius")
                .comment("Vertical search radius for nearby water sources when refilling buckets.")
                .defineInRange("farmerWaterSourceVerticalRadius", 8, 2, 32);
        FARMER_GROOM_RADIUS = b
                .translation("townstead.configuration.farming.farmerGroomRadius")
                .comment("Radius around planned farm cells where farmers may clear removable weeds.")
                .defineInRange("farmerGroomRadius", 1, 0, 4);
        FARMER_GROOM_SCAN_INTERVAL_TICKS = b
                .translation("townstead.configuration.farming.farmerGroomScanIntervalTicks")
                .comment("Ticks between farmer grooming target scans.")
                .defineInRange("farmerGroomScanIntervalTicks", 60, 20, 1200);
        b.pop();

        // ── Fishing ──
        b.translation("townstead.configuration.fishing").push("fishing");
        FISHERMAN_WATER_SEARCH_RADIUS = b
                .translation("townstead.configuration.fishing.fishermanWaterSearchRadius")
                .comment("How many blocks away from the barrel to look for water when fishing.")
                .defineInRange("fishermanWaterSearchRadius", 16, 4, 48);
        FISHERMAN_INVENTORY_FULL_THRESHOLD = b
                .translation("townstead.configuration.fishing.fishermanInventoryFullThreshold")
                .comment("Number of items the fisherman carries before returning to deposit.")
                .defineInRange("fishermanInventoryFullThreshold", 16, 1, 64);
        b.pop();

        // ── Profession work ──
        // These are universal policy seams. Job and feedback JSON decide which authored actions
        // consult them; the config never needs to know which profession or integration supplied
        // that work.
        b.translation("townstead.configuration.professionWork").push("professionWork");
        ALLOW_LETHAL_WORK = b
                .translation("townstead.configuration.professionWork.allowLethalWork")
                .comment("Allow data-authored villager jobs that deliberately kill a living target.")
                .define("allowLethalWork", true);
        LETHAL_WORK_COOLDOWN_TICKS = b
                .translation("townstead.configuration.professionWork.lethalWorkCooldownTicks")
                .comment("Default minimum ticks between lethal work actions by one villager.")
                .defineInRange("lethalWorkCooldownTicks", 2400, 200, 24000);
        PROCESS_TROPHY_OUTPUTS = b
                .translation("townstead.configuration.professionWork.processTrophyOutputs")
                .comment("Allow authored jobs to process rare display-worthy outputs instead of preserving them.")
                .define("processTrophyOutputs", false);
        b.pop();

        // ── Cannibalism ──
        // The cannibal_meats tag can name any mod's sapient meat, so these settings are universal.
        b.translation("townstead.configuration.cannibalism").push("cannibalism");
        CANNIBALISM_MODE = b
                .translation("townstead.configuration.cannibalism.mode")
                .comment("Who may eat sapient flesh (the townstead:cannibal_meats item tag). Each tier includes the ones below it:",
                         "OFF: nobody. PREDATORS: roots declaring eats_sapients may eat other kinds, never their own.",
                         "TRAIT: predators as above, and cannibals (born with the gene, or broken by starvation) may eat anything.",
                         "EVERYONE: anything goes. Starvation can only create cannibals at TRAIT or above.",
                         "At every tier, diets declaring eats_sapients (a vampire's) may eat other kinds.")
                .defineEnum("mode", com.aetherianartificer.townstead.hunger.CannibalismPolicy.Mode.OFF);
        CANNIBALISM_PRODUCE = b
                .translation("townstead.configuration.cannibalism.produce")
                .comment("Offer and work sapient meat at worksites: order sheets list it and eligible jobs may process it.",
                         "Separate from mode on purpose: a village can hunt without selling, or trade without eating.")
                .define("produce", false);
        b.pop();

        // ── Vampirism (shown on the Switchboard only with Vampirism installed) ──
        b.translation("townstead.configuration.vampirism").push("vampirism");
        VAMPIRE_FEEDING = b
                .translation("townstead.configuration.vampirism.feeding")
                .comment("Whom vampire villagers may drink from besides animals. Each tier includes the ones below it:",
                         "OFF: animals only. WILLING: also their spouse, who offers. ANYONE: any villager or player who is not a vampire.",
                         "Vampires never drink from vampires.")
                .defineEnum("feeding", com.aetherianartificer.townstead.compat.vampirism.VampireFeeding.WILLING);
        VAMPIRE_INFECTION = b
                .translation("townstead.configuration.vampirism.infection")
                .comment("A vampire villager's bite can pass on Sanguinare, as a Vampirism vampire's does.")
                .define("infection", true);
        VAMPIRE_REPLACE_SPAWNS = b
                .translation("townstead.configuration.vampirism.replaceSpawns")
                .comment("Vampirism's vampires spawn as wild vampire villagers of the region's Roots, who count as vampires for kills and loot.")
                .define("replaceSpawns", true);
        WEREWOLF_REPLACE_SPAWNS = b
                .translation("townstead.configuration.vampirism.replaceWerewolfSpawns")
                .comment("With Werewolves installed, its human werewolves spawn as wild werewolf villagers of the region's Roots. They still change into the beast at night.")
                .define("replaceWerewolfSpawns", true);
        HUNTER_REPLACE_SPAWNS = b
                .translation("townstead.configuration.vampirism.replaceHunterSpawns")
                .comment("Vampirism's vampire hunters spawn wearing a person of the region's Roots, in hunter gear. They keep their own behavior.")
                .define("replaceHunterSpawns", true);
        b.pop();

        // ── Caregiving ──
        b.translation("townstead.configuration.caregiving").push("caregiving");
        ENABLE_FEEDING_YOUNG = b
                .translation("townstead.configuration.caregiving.enableFeedingYoung")
                .comment("Allow adults to feed hungry babies/toddlers/children.")
                .define("enableFeedingYoung", true);
        if (ThirstBridgeResolver.anyThirstModLoaded()) {
            ENABLE_HYDRATING_YOUNG = b
                    .translation("townstead.configuration.caregiving.enableHydratingYoung")
                    .comment("Allow adults to bring drinks to thirsty babies/toddlers/children.")
                    .define("enableHydratingYoung", true);
        } else {
            ENABLE_HYDRATING_YOUNG = null;
        }
        ENABLE_NON_PARENT_CAREGIVERS = b
                .translation("townstead.configuration.caregiving.enableNonParentCaregivers")
                .comment("Allow non-parent villagers to help feed children when parents are absent.")
                .define("enableNonParentCaregivers", true);
        b.pop();

        // ── Storage ──
        b.translation("townstead.configuration.storage").push("storage");
        ENABLE_WORK_SUPPLY_AUTOMATION = b
                .translation("townstead.configuration.storage.enableWorkSupplyAutomation")
                .comment("Allow chore supply restocking and output storage automation from nearby containers.")
                .define("enableWorkSupplyAutomation", false);
        ENABLE_HARVEST_OUTPUT_STORAGE = b
                .translation("townstead.configuration.storage.enableHarvestOutputStorage")
                .comment("Allow harvesting villagers to store gathered output in nearby containers.")
                .define("enableHarvestOutputStorage", true);
        RESPECT_PROTECTED_STORAGE = b
                .translation("townstead.configuration.storage.respectProtectedStorage")
                .comment("If true, villagers will not take food from protected storage blocks/tags.")
                .define("respectProtectedStorage", true);
        PROTECTED_STORAGE_BLOCKS = b
                .translation("townstead.configuration.storage.protectedStorageBlocks")
                .comment("Block IDs that villagers must not take food from.")
                .defineListAllowEmpty("protectedStorageBlocks", List.of(), TownsteadConfig::isValidResourceLocationString);
        PROTECTED_STORAGE_TAGS = b
                .translation("townstead.configuration.storage.protectedStorageTags")
                .comment("Block tags (e.g. modid:tag_name) treated as protected storage.")
                .defineListAllowEmpty("protectedStorageTags", List.of("townstead:protected_food_storage"),
                        TownsteadConfig::isValidResourceLocationString);
        b.pop();

        // ── MCA building compatibility ──
        b.translation("townstead.configuration.mca_buildings").push("mca_buildings");
        ENABLE_MCA_BUILDING_DISCOVERY = b
                .translation("townstead.configuration.mca_buildings.enableDiscoveryBridge")
                .comment("Ask MCA to rescan a room after Townstead building-signature blocks change.",
                         "This fixes automatic discovery for modded appliances that are not vanilla POIs.")
                .define("enableDiscoveryBridge", true);
        ENABLE_ENCLOSURE_RECOGNITION = b
                .translation("townstead.configuration.mca_buildings.enableEnclosureRecognition")
                .comment("Add a pen to the village when its fence is closed, and track when it opens.",
                         "Villages with MCA's Auto Scan turned off are left alone.")
                .define("enableEnclosureRecognition", true);
        b.pop();

        // ── Chef's Delight ──
        if (ModCompat.isLoaded("chefsdelight")) {
            b.translation("townstead.configuration.chefsdelight_compat").push("chefsdelight_compat");
            ENABLE_TOWNSTEAD_COOK = b
                    .translation("townstead.configuration.chefsdelight_compat.enableTownsteadCook")
                    .comment("When enabled, Townstead handles cook AI and profession assignment.",
                             "When disabled, Chef's Delight handles cooking instead.")
                    .define("enableTownsteadCook", true);
            b.pop();
        } else {
            ENABLE_TOWNSTEAD_COOK = null;
        }

        // ── Roots ──
        b.translation("townstead.configuration.roots").push("roots");
        BLOCKED_ROOTS = b
                .translation("townstead.configuration.roots.blockedRoots")
                .comment("Root ids to disable on this server (e.g. townstead_roots:moon_elf; entries without a namespace assume townstead_roots).",
                         "Blocked roots are hidden from the picker and never rolled for naturally spawned villagers.",
                         "Not retroactive: villagers and players that already have a blocked root keep it.")
                .defineListAllowEmpty("blockedRoots", List.of(), TownsteadConfig::isValidResourceLocationString);
        BLOCKED_SPECIES = b
                .translation("townstead.configuration.roots.blockedSpecies")
                .comment("Species ids to disable. Blocks every root that resolves to a listed species.")
                .defineListAllowEmpty("blockedSpecies", List.of(), TownsteadConfig::isValidResourceLocationString);
        BLOCKED_ANCESTRIES = b
                .translation("townstead.configuration.roots.blockedAncestries")
                .comment("Ancestry ids to disable. Blocks every root whose ancestry (declared directly or through its lineage) is listed.")
                .defineListAllowEmpty("blockedAncestries", List.of(), TownsteadConfig::isValidResourceLocationString);
        BLOCKED_LINEAGES = b
                .translation("townstead.configuration.roots.blockedLineages")
                .comment("Lineage ids to disable. Blocks every root that selects a listed lineage.")
                .defineListAllowEmpty("blockedLineages", List.of(), TownsteadConfig::isValidResourceLocationString);
        ALLOW_ROOT_CHOICE_IN_DESTINY = b
                .translation("townstead.configuration.roots.allowRootChoiceInDestiny")
                .comment("Let players choose their own Root in Destiny. When false, players keep the default Root unless an operator changes it.")
                .define("allowRootChoiceInDestiny", true);
        ALLOW_ASPECT_START = b
                .translation("townstead.configuration.roots.allowAspectStart")
                .comment("Let players start as a vampire, werewolf or dhampir from the Aspects page, once, before they join any faction. Operators can always set aspects.")
                .define("allowAspectStart", true);
        ROOT_DISCOVERY_HEARTS = b
                .translation("townstead.configuration.roots.discoveryHearts")
                .comment("Hearts a player needs with a villager of a Discoverable Root to discover it for the whole server.")
                .defineInRange("discoveryHearts", 50, 1, 100);
        ROOT_HOSTILITY = b
                .translation("townstead.configuration.roots.hostility")
                .comment("Let Roots that are hostile to each other act on it: unarmed villagers flee, guards attack.",
                         "When false, villagers and players of every Root get along. Wild mobs stay hostile.")
                .define("hostility", true);
        PEACEFUL_ROOTS_SHARE_VILLAGES = b
                .translation("townstead.configuration.roots.peacefulShareVillages")
                .comment("Let Roots at peace spawn in the same village even if their packs make them enemies.")
                .define("peacefulShareVillages", true);
        b.pop();

        b.push("rebirth");
        REBIRTH_MODE = b
                .translation("townstead.configuration.rebirth.mode")
                .comment("OFF: death works as usual. OPTIONAL: the death screen offers to be reborn as a new person. FORCED: every death is a rebirth.")
                .defineEnum("mode", com.aetherianartificer.townstead.rebirth.RebirthMode.OPTIONAL);
        REBIRTH_RELEARN_SPEED = b
                .translation("townstead.configuration.rebirth.relearnSpeed")
                .comment("How many times faster a reborn player regains career XP, after reading their old journal, until they are back at their old level.")
                .defineInRange("relearnSpeed", 3, 1, 10);
        b.pop();

        b.translation("townstead.configuration.personas").push("personas");
        PERSONA_PERMADEATH = b
                .translation("townstead.configuration.personas.permadeath")
                .comment("When false, a Persona who would die is downed instead and gets up later. When true, Personas die like anyone else.")
                .define("permadeath", false);
        DOWNED_RECOVERY = b
                .translation("townstead.configuration.personas.downedRecovery")
                .comment("How long a downed villager stays down when nobody helps. MINUTES: about 5 minutes. DAWN: until the next dawn, at least half a day. DAY: a full day.")
                .defineEnum("downedRecovery", com.aetherianartificer.townstead.downed.DownedRecovery.DAWN);
        b.pop();

        // ── Naming ──
        b.translation("townstead.configuration.naming").push("naming");
        NAME_STYLE = b
                .translation("townstead.configuration.naming.nameStyle")
                .comment("How much of a villager's name screens show by default.",
                         "FULL: given and family name, in the order their naming tradition reads.",
                         "GIVEN: the given name alone, as it was before family names existed.",
                         "FAMILY: the family name alone.",
                         "Surfaces Townstead owns may override this; screens from other mods use it as it stands.")
                .defineEnum("nameStyle", com.aetherianartificer.townstead.naming.NameStyle.FULL);
        NAMEPLATE_NAME_STYLE = b
                .translation("townstead.configuration.naming.nameplateStyle")
                .comment("How much of a villager's name the nameplate above their head shows.",
                         "Separate from nameStyle because a world full of full names reads as clutter to some players",
                         "and as the whole point to others.")
                .defineEnum("nameplateStyle", com.aetherianartificer.townstead.naming.NameStyle.FULL);
        ENABLE_STABLE_NAMING_REGISTERS = b
                .translation("townstead.configuration.naming.stableNamingRegisters")
                .comment("Remember which naming tradition each villager and each map region uses.",
                         "MCA re-derives it from a list of the loaded name buckets every time it is asked, so any mod",
                         "or datapack that adds one re-rolls the naming of the whole world. Recording it stops that.",
                         "Turning this off does not undo what has already been recorded.")
                .define("stableNamingRegisters", true);
        b.pop();

        // ── Calendar ──
        b.translation("townstead.configuration.calendar").push("calendar");
        CALENDAR_PROFILE = b
                .translation("townstead.configuration.calendar.profile")
                .comment("Active calendar profile. Use \"auto\" to detect seasonal mods (TFC > Serene Seasons > Ecliptic Seasons > Gregorian).",
                         "Or pin a specific profile by id, e.g., townstead_calendar:default, townstead_calendar:serene, townstead_calendar:tfc, townstead_calendar:ecliptic, or any data-pack-supplied profile.",
                         "Profiles are defined in data packs at data/<ns>/calendar_profile/<name>.json so any pack can add a new one in its own namespace.",
                         "In-game: run /townstead calendar set-profile <id> for tab-completed picking.",
                         "Admin override via /townstead calendar set-profile takes precedence over this value at runtime.")
                .define("profile", "auto");
        CALENDAR_REAL_CLOCK = b
                .translation("townstead.configuration.calendar.realClockCalendar")
                .comment("When true, the calendar also advances by the real-world days that elapsed while",
                         "the game was off (added on world load). When false, it tracks Minecraft's day",
                         "counter only. Compatible with day-cycle mods either way.")
                .define("realClockCalendar", false);
        AGING_SCALE = b
                .translation("townstead.configuration.calendar.agingScale")
                .comment("Game-days per narrative (\"dog-years\") year — the single, species-neutral aging",
                         "rate. Every villager ages 1 narrative year per this many game-days; longer-lived",
                         "races simply author more narrative years in their life-cycle gene and so take",
                         "proportionally more game-days to live. Calendar-independent.",
                         "Default 8.0: a 90-narrative-year human life takes ~720 game-days (~2 years on the",
                         "default 365-day calendar). Raise it to slow all aging, lower it to speed all aging.")
                .defineInRange("agingScale", 8.0, 0.01, 100000.0);
        DISABLE_VILLAGER_AGING = b
                .translation("townstead.configuration.calendar.disableVillagerAging")
                .comment("When true, villagers hold their current life stage and apparent age, and the",
                         "away-time age catch-up is skipped. Animals still grow normally while loaded.")
                .define("disableVillagerAging", false);
        ENABLE_SENIORS = b
                .translation("townstead.configuration.calendar.enableSeniors")
                .comment("When false, villagers stay adults instead of becoming seniors, and current seniors",
                         "become adults again.")
                .define("enableSeniors", true);
        CALENDAR_RANDOMIZE_START = b
                .translation("townstead.configuration.calendar.randomizeStart")
                .comment("APPLIES ONLY TO NEW WORLDS. Editing this on an existing save has no effect.",
                         "When true and the world is freshly created (no admin/datapack set dayTime forward),",
                         "roll a random starting year and day-of-year. Disable to always start at",
                         "(start year minimum) day 1. Seasonal mods will still drive their own season.")
                .define("randomizeStart", true);
        CALENDAR_START_YEAR_MIN = b
                .translation("townstead.configuration.calendar.startYearMin")
                .comment("APPLIES ONLY TO NEW WORLDS. Lower bound (inclusive) for the rolled starting display year.")
                .defineInRange("startYearMin", 1500, 0, 100000);
        CALENDAR_START_YEAR_MAX = b
                .translation("townstead.configuration.calendar.startYearMax")
                .comment("APPLIES ONLY TO NEW WORLDS. Upper bound (inclusive) for the rolled starting display year.",
                         "If <= min, only min is used.")
                .defineInRange("startYearMax", 2200, 0, 100000);
        b.pop();

        // ── Performance ──
        b.translation("townstead.configuration.performance").push("performance");
        FAR_VILLAGER_DETAIL = b
                .translation("townstead.configuration.performance.farVillagerDetail")
                .comment("Villagers far from every player think and move less often. They return to full detail",
                        "when a player comes near, or when they are hurt, trading or in danger.")
                .define("farVillagerDetail", true);
        b.pop();

        // ── Debug ──
        b.translation("townstead.configuration.debug").push("debug");
        DEBUG_VILLAGER_AI = b
                .translation("townstead.configuration.debug.debugVillagerAI")
                .comment("Enable debug chat messages for villager AI (farmer, cook, etc.).")
                .define("debugVillagerAI", false);
        DEBUG_VILLAGER_SLEEP = b
                .translation("townstead.configuration.debug.debugVillagerSleep")
                .comment("Enable sleep/rest debug logs and villager debug state updates.")
                .define("debugVillagerSleep", false);
        DEBUG_LOGGING = b
                .translation("townstead.configuration.debug.debugLogging")
                .comment("Enable verbose Townstead diagnostic logging across subsystems (animation bridge, etc.).")
                .define("debugLogging", false);
        b.pop();

        // ── Attachments ──
        b.translation("townstead.configuration.attachments").push("attachments");
        ENABLE_SEVERING = b
                .translation("townstead.configuration.attachments.severing")
                .comment("Attachments can come off when they take enough damage. When disabled, they only get wounded.")
                .define("severing", true);
        ENABLE_GORE = b
                .translation("townstead.configuration.attachments.gore")
                .comment("Show blood and wounds in this world, with Bit of a Mess installed.")
                .define("gore", true);
        b.pop();

        // ── Public API ──
        b.translation("townstead.configuration.api").push("api");
        API_DENIED_WRITE_SOURCES = b
                .translation("townstead.configuration.api.deniedWriteSources")
                .comment("Mod namespaces whose writes through the Townstead API (need changes, XP awards, skills) are refused.",
                         "Reads and events are never affected. Example: [\"mcaquests\"].")
                .defineList("deniedWriteSources", Arrays.asList(), o -> o instanceof String);
        b.pop();

        SERVER_SPEC = b.build();

        // ── Client Settings ──

        //? if neoforge {
        ModConfigSpec.Builder clientBuilder = new ModConfigSpec.Builder();
        //?} else if forge {
        /*ForgeConfigSpec.Builder clientBuilder = new ForgeConfigSpec.Builder();
        *///?}

        clientBuilder.translation("townstead.configuration.mood_audio").push("mood_audio");
        MUTE_MOOD_VOCALIZATIONS = clientBuilder
                .translation("townstead.configuration.mood_audio.muteMoodVocalizations")
                .comment("Mute villager mood vocalizations tied to laughter/celebration and crying.")
                .define("muteMoodVocalizations", true);
        clientBuilder.pop();

        clientBuilder.translation("townstead.configuration.catalog").push("catalog");
        USE_TOWNSTEAD_CATALOG = clientBuilder
                .translation("townstead.configuration.catalog.useTownsteadCatalog")
                .comment("Use the Townstead extended catalog with kitchen building tiers. Disable to use MCA's original catalog.")
                .define("useTownsteadCatalog", true);
        clientBuilder.pop();

        clientBuilder.translation("townstead.configuration.dialogue").push("dialogue");
        USE_RPG_DIALOGUE = clientBuilder
                .translation("townstead.configuration.dialogue.useRpgDialogue")
                .comment("Show the Townstead visual overlay on MCA's talk screen. Set to false to use MCA's default talk screen.")
                .define("useRpgDialogue", true);
        DIALOGUE_TEXT_SPEED = clientBuilder
                .translation("townstead.configuration.dialogue.textSpeed")
                .comment("How fast dialogue text types out: SLOW, NORMAL, FAST, or INSTANT (each line shown whole).")
                .defineEnum("dialogueTextSpeed", com.aetherianartificer.townstead.client.gui.dialogue.DialogueTextSpeed.NORMAL);
        DIALOGUE_THEME = clientBuilder
                .translation("townstead.configuration.dialogue.theme")
                .comment("The dialogue theme to use, by id, or \"auto\" (townstead:stoneborn when the Stoneborn resource pack is on, else townstead:classic). Resource packs add themes under assets/<namespace>/dialogue_theme/, data packs under data/<namespace>/dialogue_theme/.")
                .define("dialogueTheme", "auto");
        CHARACTER_DIALOGUE_THEMES = clientBuilder
                .translation("townstead.configuration.dialogue.characterThemes")
                .comment("Let characters with their own dialogue theme restyle the dialogue screen while they speak.")
                .define("characterDialogueThemes", true);
        SHOW_STORY_MARKS = clientBuilder
                .translation("townstead.configuration.dialogue.storyMarks")
                .comment("Show a speech mark over villagers who have something for you: a scene, a quest to hand back, or one in progress.")
                .define("showStoryMarks", true);
        STORY_MARK_STYLE = clientBuilder
                .translation("townstead.configuration.dialogue.storyMarkStyle")
                .comment("How story marks look: AUTO (Stoneborn when that resource pack is on, else Bright), BRIGHT (a white bubble), PARCHMENT (Bookish, warm paper and ink), EMBER (a dark bubble with a glowing mark) or STONEBORN (a stone plaque).")
                .defineEnum("storyMarkStyle", com.aetherianartificer.townstead.client.story.StoryMarkStyle.AUTO);
        SHOW_VILLAGER_AGE = clientBuilder
                .translation("townstead.configuration.dialogue.showVillagerAge")
                .comment("Show a villager's age next to their birthday when you hover their name on the interact screen.")
                .define("showVillagerAge", true);
        clientBuilder.pop();

        clientBuilder.translation("townstead.configuration.needs_display").push("needs_display");
        TEMPERATURE_UNIT = clientBuilder
                .translation("townstead.configuration.needs_display.temperatureUnit")
                .comment("Unit for villager temperature readouts. Everything is Celsius underneath; this only changes what is shown.")
                .defineEnum("temperatureUnit", com.aetherianartificer.townstead.temperature.TemperatureData.Unit.CELSIUS);
        clientBuilder.pop();

        clientBuilder.translation("townstead.configuration.resource_hud").push("resource_hud");
        RESOURCE_HUD_ANCHOR = clientBuilder
                .translation("townstead.configuration.resource_hud.anchor")
                .comment("Screen anchor for resource meters, or PACK_DECIDED to use each resource's datapack anchor.")
                .defineEnum("anchor", ResourceHudAnchor.PACK_DECIDED);
        RESOURCE_HUD_OFFSET_X = clientBuilder
                .translation("townstead.configuration.resource_hud.offsetX")
                .comment("Horizontal pixel offset from the selected anchor, before HUD scale.")
                .defineInRange("offsetX", 4, -4096, 4096);
        RESOURCE_HUD_OFFSET_Y = clientBuilder
                .translation("townstead.configuration.resource_hud.offsetY")
                .comment("Vertical pixel offset from the selected anchor, before HUD scale.")
                .defineInRange("offsetY", 4, -4096, 4096);
        RESOURCE_HUD_SCALE = clientBuilder
                .translation("townstead.configuration.resource_hud.scale")
                .comment("Scale of Townstead resource meters, in addition to Minecraft's GUI scale.")
                .defineInRange("scale", 1.0, 0.5, 3.0);
        RESOURCE_HUD_STACK = clientBuilder
                .translation("townstead.configuration.resource_hud.stack")
                .comment("Direction used when more than one resource meter is visible.")
                .defineEnum("stack", ResourceHudStack.DOWN);
        RESOURCE_HUD_VISIBILITY = clientBuilder
                .translation("townstead.configuration.resource_hud.visibility")
                .comment("CONTEXTUAL leaves after activity using the selected exit style; NOT_AT_REST stays while away from its resting value; ALWAYS and NEVER are explicit overrides.")
                .defineEnum("visibility", ResourceHudVisibility.CONTEXTUAL);
        RESOURCE_HUD_EXIT_STYLE = clientBuilder
                .translation("townstead.configuration.resource_hud.exitStyle")
                .comment("Visual transition used when a contextual resource leaves the HUD. INSTANT disables the transition without forcing the meter to stay visible.")
                .defineEnum("exitStyle", ResourceHudExitStyle.FADE);
        RESOURCE_HUD_HOLD_TICKS = clientBuilder
                .translation("townstead.configuration.resource_hud.holdTicks")
                .comment("Ticks a contextual resource stays fully visible after its value or definition changes.")
                .defineInRange("holdTicks", 60, 0, 1200);
        RESOURCE_HUD_FADE_TICKS = clientBuilder
                .translation("townstead.configuration.resource_hud.fadeTicks")
                .comment("Ticks used by the selected contextual exit transition after the hold time.")
                .defineInRange("fadeTicks", 10, 0, 200);
        RESOURCE_HUD_SHOW_VALUES = clientBuilder
                .translation("townstead.configuration.resource_hud.showValues")
                .comment("Draw the current and maximum values beside resource meters.")
                .define("showValues", true);
        clientBuilder.pop();

        clientBuilder.translation("townstead.configuration.attachments").push("attachments");
        ATTACHMENT_PHYSICS = clientBuilder
                .translation("townstead.configuration.attachments.physics")
                .comment("Secondary motion on tails, ears, hair and other attachments: FULL, LOW (nearby bearers only, no wind) or OFF. Reduce Motion caps this at LOW.")
                .defineEnum("physics", com.aetherianartificer.townstead.client.attachment.PhysicsQuality.FULL);
        SOFT_PART_PUSH = clientBuilder
                .translation("townstead.configuration.attachments.softPush")
                .comment("Let a soft part you wear (a sac, a belly) nudge you gently away from walls it presses on.")
                .define("softPush", true);
        clientBuilder.pop();

        clientBuilder.translation("townstead.configuration.accessibility").push("accessibility");
        REDUCE_MOTION = clientBuilder
                .translation("townstead.configuration.accessibility.reduceMotion")
                .comment("Reduce non-essential motion across Townstead UI: dialogue text effects (wave, shake, bounce, scale), the calendar stamp drawer slide, and similar. Emotion colors still apply.")
                .define("reduceMotion", false);
        DIALOGUE_DISABLE_PARTICLES = clientBuilder
                .translation("townstead.configuration.accessibility.disableParticles")
                .comment("Disable screen-space and world-space particles during dialogue.")
                .define("disableParticles", false);
        DIALOGUE_DISABLE_CAMERA = clientBuilder
                .translation("townstead.configuration.accessibility.disableCameraMovement")
                .comment("Prevent the camera from rotating to face the villager during dialogue.")
                .define("disableCameraMovement", false);
        SPIRIT_COLORBLIND_PATTERNS = clientBuilder
                .translation("townstead.configuration.accessibility.spiritColorblindPatterns")
                .comment("Add distinct hatching patterns to Spirit page bars so they can be told apart without color.")
                .define("spiritColorblindPatterns", false);
        SPIRIT_NARRATION = clientBuilder
                .translation("townstead.configuration.accessibility.spiritNarration")
                .comment("Announce the hovered spirit row through the narrator (e.g., 'Nautical: 10 of 25 points, Dockside').")
                .define("spiritNarration", false);
        SPIRIT_LARGER_HIT_TARGETS = clientBuilder
                .translation("townstead.configuration.accessibility.spiritLargerHitTargets")
                .comment("Grow Spirit page row heights and bar thickness for easier clicking on touch or low-precision setups.")
                .define("spiritLargerHitTargets", false);
        SPIRIT_HIGH_CONTRAST = clientBuilder
                .translation("townstead.configuration.accessibility.spiritHighContrast")
                .comment("Use stronger borders and pure black/white text on the Spirit page.")
                .define("spiritHighContrast", false);
        SPIRIT_FONT_SCALE = clientBuilder
                .translation("townstead.configuration.accessibility.spiritFontScale")
                .comment("Text scale multiplier for the Spirit page (1.0 = default, 1.5 = 50% larger). Respects MC's overall GUI scale.")
                .defineInRange("spiritFontScale", 1.0, 1.0, 2.0);
        clientBuilder.pop();

        CLIENT_SPEC = clientBuilder.build();
    }

    public static boolean isTownsteadCookEnabled() {
        if (!ModCompat.hasKitchenProvider()) return false;
        if (ENABLE_TOWNSTEAD_COOK == null) return true;
        return Switchboard.get(ENABLE_TOWNSTEAD_COOK);
    }

    public static boolean isSelfInventoryDrinkingEnabled() {
        return ENABLE_SELF_INVENTORY_DRINKING != null && Switchboard.get(ENABLE_SELF_INVENTORY_DRINKING);
    }

    public static boolean isGroundItemThirstSourcingEnabled() {
        return ENABLE_GROUND_ITEM_THIRST_SOURCING != null && Switchboard.get(ENABLE_GROUND_ITEM_THIRST_SOURCING);
    }

    public static boolean isContainerThirstSourcingEnabled() {
        return ENABLE_CONTAINER_THIRST_SOURCING != null && Switchboard.get(ENABLE_CONTAINER_THIRST_SOURCING);
    }

    public static boolean isCropThirstSourcingEnabled() {
        return ENABLE_CROP_THIRST_SOURCING != null && Switchboard.get(ENABLE_CROP_THIRST_SOURCING);
    }

    public static boolean isVillagerHungerEnabled() {
        return Switchboard.get(ENABLE_VILLAGER_HUNGER);
    }

    public static boolean isVillagerThirstEnabled() {
        return ENABLE_VILLAGER_THIRST != null && Switchboard.get(ENABLE_VILLAGER_THIRST)
                && com.aetherianartificer.townstead.compat.thirst.ThirstBridgeResolver.isActive();
    }

    public static boolean isThirstLethalFallbackEnabled() {
        return THIRST_LETHAL_FALLBACK != null && Switchboard.get(THIRST_LETHAL_FALLBACK);
    }

    public static boolean isCookWaterPurificationEnabled() {
        return ENABLE_COOK_WATER_PURIFICATION != null && Switchboard.get(ENABLE_COOK_WATER_PURIFICATION);
    }

    /** Never throws: falls back to "auto" before the server config is loaded. */
    public static String preferredThirstBackend() {
        if (PREFERRED_THIRST_BACKEND == null) return "auto";
        try {
            return Switchboard.get(PREFERRED_THIRST_BACKEND);
        } catch (IllegalStateException e) {
            return "auto";
        }
    }

    public static boolean isPreferKitchenStorageForEmptyBottlesEnabled() {
        return PREFER_KITCHEN_STORAGE_FOR_EMPTY_BOTTLES != null && Switchboard.get(PREFER_KITCHEN_STORAGE_FOR_EMPTY_BOTTLES);
    }

    public static boolean isEmptyContainerDropoffEnabled() {
        if (ENABLE_EMPTY_CONTAINER_DROPOFF != null && !Switchboard.get(ENABLE_EMPTY_CONTAINER_DROPOFF)) return false;
        // Back-compat: honor the old thirst-scoped empty-bottle toggle if a user turned it off.
        if (PREFER_KITCHEN_STORAGE_FOR_EMPTY_BOTTLES != null && !Switchboard.get(PREFER_KITCHEN_STORAGE_FOR_EMPTY_BOTTLES)) return false;
        return true;
    }

    public static boolean isWorkFeedbackEnabled() {
        return Switchboard.get(ENABLE_WORK_FEEDBACK);
    }

    public static boolean isRepeatedWorkRequestsEnabled() {
        return Switchboard.get(ENABLE_REPEATED_WORK_REQUESTS);
    }

    public static int minimumWorkRequestIntervalTicks() {
        return Math.max(200, Switchboard.get(MINIMUM_WORK_REQUEST_INTERVAL_TICKS));
    }

    public static boolean isMoodVocalizationMuteEnabled() {
        return MUTE_MOOD_VOCALIZATIONS.get();
    }

    /**
     * Whether talking to a villager opens the Townstead RPG dialogue screen. When this is
     * false, MCA's own dialogue runs instead. Client config, so it defaults to true whenever
     * the value is not loaded.
     */
    public static String dialogueTheme() {
        try {
            return DIALOGUE_THEME == null ? "townstead:classic" : DIALOGUE_THEME.get();
        } catch (Exception e) {
            return "townstead:classic";
        }
    }

    public static com.aetherianartificer.townstead.client.story.StoryMarkStyle storyMarkStyle() {
        try {
            return STORY_MARK_STYLE == null ? com.aetherianartificer.townstead.client.story.StoryMarkStyle.BRIGHT : STORY_MARK_STYLE.get();
        } catch (Exception e) {
            return com.aetherianartificer.townstead.client.story.StoryMarkStyle.BRIGHT;
        }
    }

    public static boolean showStoryMarks() {
        try {
            return SHOW_STORY_MARKS == null || SHOW_STORY_MARKS.get();
        } catch (Exception e) {
            return true;
        }
    }

    public static boolean characterDialogueThemes() {
        try {
            return CHARACTER_DIALOGUE_THEMES == null || CHARACTER_DIALOGUE_THEMES.get();
        } catch (Exception e) {
            return true;
        }
    }

    public static com.aetherianartificer.townstead.client.gui.dialogue.DialogueTextSpeed dialogueTextSpeed() {
        try {
            return DIALOGUE_TEXT_SPEED == null ? com.aetherianartificer.townstead.client.gui.dialogue.DialogueTextSpeed.NORMAL
                    : DIALOGUE_TEXT_SPEED.get();
        } catch (Exception e) {
            return com.aetherianartificer.townstead.client.gui.dialogue.DialogueTextSpeed.NORMAL;
        }
    }

    public static boolean isRpgDialogueEnabled() {
        try {
            return USE_RPG_DIALOGUE == null || USE_RPG_DIALOGUE.get();
        } catch (Exception e) {
            return true;
        }
    }

    private static boolean isValidResourceLocationString(final @NotNull Object o) {
        return o instanceof String s && ResourceLocation.tryParse(s) != null;
    }

    public static boolean isHydratingYoungEnabled() {
        return ENABLE_HYDRATING_YOUNG != null && Switchboard.get(ENABLE_HYDRATING_YOUNG);
    }

    public static boolean isVillagerFatigueEnabled() {
        return Switchboard.get(ENABLE_VILLAGER_FATIGUE);
    }

    /** Whether API writes attributed to {@code namespace} are refused. Never throws. */
    public static boolean isApiSourceDenied(String namespace) {
        if (namespace == null || API_DENIED_WRITE_SOURCES == null) return false;
        try {
            for (String denied : Switchboard.get(API_DENIED_WRITE_SOURCES)) {
                if (namespace.equalsIgnoreCase(denied)) return true;
            }
        } catch (IllegalStateException e) {
            return false;
        }
        return false;
    }

    /**
     * Whether Townstead's temperature runs at all: the setting is on and a temperature mod (Cold
     * Sweat, Tough As Nails or Legendary Survival Overhaul) is installed. Without one, the villager
     * need, room heat, room sensors and crop climate are off, as if the setting were.
     */
    public static boolean temperatureActive() {
        return temperatureSwitchOn()
                && !com.aetherianartificer.townstead.compat.temperature.TemperatureBridgeResolver.installed().isEmpty();
    }

    public static boolean isVillagerTemperatureEnabled() {
        return temperatureActive();
    }

    /** The temperature setting itself, whether or not a temperature mod is installed. */
    public static boolean temperatureSwitchOn() {
        if (ENABLE_VILLAGER_TEMPERATURE == null) return false;
        try {
            return Switchboard.get(ENABLE_VILLAGER_TEMPERATURE);
        } catch (IllegalStateException e) {
            return false;
        }
    }

    /** True when Townstead's climate model drives the temperature mods. Never throws; defaults to true. */
    public static boolean townsteadClimateAuthority() {
        if (CLIMATE_AUTHORITY == null) return true;
        try {
            return !"backend".equals(Switchboard.get(CLIMATE_AUTHORITY));
        } catch (IllegalStateException e) {
            return true;
        }
    }

    /** Never throws: falls back to "auto" before the server config is loaded. */
    public static String preferredTemperatureBackend() {
        if (PREFERRED_TEMPERATURE_BACKEND == null) return "auto";
        try {
            return Switchboard.get(PREFERRED_TEMPERATURE_BACKEND);
        } catch (IllegalStateException e) {
            return "auto";
        }
    }

    /** Client display unit for villager temperature readouts. */
    public static boolean temperatureInFahrenheit() {
        if (TEMPERATURE_UNIT == null) return false;
        try {
            return TEMPERATURE_UNIT.get() == com.aetherianartificer.townstead.temperature.TemperatureData.Unit.FAHRENHEIT;
        } catch (IllegalStateException e) {
            return false;
        }
    }

    public static boolean isVillagerSleepDebugEnabled() {
        return Switchboard.get(DEBUG_VILLAGER_SLEEP);
    }

    /** Never throws: empty before the server config is loaded. */
    public static List<? extends String> blockedRootIds() {
        try {
            return Switchboard.get(BLOCKED_ROOTS);
        } catch (IllegalStateException | NullPointerException e) {
            return List.of();
        }
    }

    /** Never throws: empty before the server config is loaded. */
    public static List<? extends String> blockedSpeciesIds() {
        try {
            return Switchboard.get(BLOCKED_SPECIES);
        } catch (IllegalStateException | NullPointerException e) {
            return List.of();
        }
    }

    /** Never throws: empty before the server config is loaded. */
    public static List<? extends String> blockedAncestryIds() {
        try {
            return Switchboard.get(BLOCKED_ANCESTRIES);
        } catch (IllegalStateException | NullPointerException e) {
            return List.of();
        }
    }

    /** Never throws: empty before the server config is loaded. */
    public static List<? extends String> blockedLineageIds() {
        try {
            return Switchboard.get(BLOCKED_LINEAGES);
        } catch (IllegalStateException | NullPointerException e) {
            return List.of();
        }
    }

    public static String getCalendarProfile() {
        return Switchboard.get(CALENDAR_PROFILE);
    }

    public static String getCalendarTimeMode() {
        return Switchboard.get(CALENDAR_REAL_CLOCK) ? "real_clock" : "normal";
    }

    public static boolean isCalendarRealClockMode() {
        return Switchboard.get(CALENDAR_REAL_CLOCK);
    }

    /** Game-days per narrative year — the species-neutral aging rate (see agingScale config). */
    public static double getAgingScale() {
        return Switchboard.get(AGING_SCALE);
    }

    public static boolean areSeniorsEnabled() {
        return Switchboard.get(ENABLE_SENIORS);
    }

    /** True when villagers should never change life stage and away-time age catch-up is suppressed. */
    public static boolean isVillagerAgingDisabled() {
        return Switchboard.get(DISABLE_VILLAGER_AGING);
    }

    public static boolean isCalendarRandomizeStartEnabled() {
        return Switchboard.get(CALENDAR_RANDOMIZE_START);
    }

    public static int getCalendarStartYearMin() {
        return Switchboard.get(CALENDAR_START_YEAR_MIN);
    }

    public static int getCalendarStartYearMax() {
        return Switchboard.get(CALENDAR_START_YEAR_MAX);
    }

    public static boolean isProtectedStorage(BlockState state) {
        if (!Switchboard.get(RESPECT_PROTECTED_STORAGE)) return false;
        return protectedStorageRules().matches(state);
    }

    private static ProtectedStorageRules protectedStorageRules() {
        List<? extends String> blockIds = Switchboard.get(PROTECTED_STORAGE_BLOCKS);
        List<? extends String> tagIds = Switchboard.get(PROTECTED_STORAGE_TAGS);
        ProtectedStorageRules current = protectedStorageRules;
        if (current.matchesInputs(blockIds, tagIds)) return current;
        synchronized (TownsteadConfig.class) {
            current = protectedStorageRules;
            if (current.matchesInputs(blockIds, tagIds)) return current;
            current = ProtectedStorageRules.compile(blockIds, tagIds);
            protectedStorageRules = current;
            return current;
        }
    }

    private static final class ProtectedStorageRules {
        private final List<String> blockIds;
        private final List<String> tagIds;
        private final Set<ResourceLocation> blocks;
        private final TagKey<Block>[] tags;

        private ProtectedStorageRules(List<String> blockIds, List<String> tagIds,
                                      Set<ResourceLocation> blocks, TagKey<Block>[] tags) {
            this.blockIds = blockIds;
            this.tagIds = tagIds;
            this.blocks = blocks;
            this.tags = tags;
        }

        static ProtectedStorageRules empty() {
            return new ProtectedStorageRules(List.of(), List.of(), Set.of(), emptyTags());
        }

        static ProtectedStorageRules compile(List<? extends String> rawBlockIds, List<? extends String> rawTagIds) {
            List<String> blockIds = List.copyOf(rawBlockIds);
            List<String> tagIds = List.copyOf(rawTagIds);
            Set<ResourceLocation> blocks = new HashSet<>();
            for (String id : blockIds) {
                ResourceLocation rl = ResourceLocation.tryParse(id);
                if (rl != null) blocks.add(rl);
            }
            List<TagKey<Block>> tags = new ArrayList<>();
            for (String id : tagIds) {
                ResourceLocation rl = ResourceLocation.tryParse(id);
                if (rl != null) tags.add(TagKey.create(Registries.BLOCK, rl));
            }
            return new ProtectedStorageRules(
                    blockIds,
                    tagIds,
                    blocks,
                    tags.toArray(emptyTags())
            );
        }

        boolean matchesInputs(List<? extends String> rawBlockIds, List<? extends String> rawTagIds) {
            return blockIds.equals(rawBlockIds) && tagIds.equals(rawTagIds);
        }

        boolean matches(BlockState state) {
            ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock());
            if (blockId != null && blocks.contains(blockId)) return true;
            for (TagKey<Block> tag : tags) {
                if (state.is(tag)) return true;
            }
            return false;
        }

        @SuppressWarnings("unchecked")
        private static TagKey<Block>[] emptyTags() {
            return (TagKey<Block>[]) new TagKey<?>[0];
        }
    }
}

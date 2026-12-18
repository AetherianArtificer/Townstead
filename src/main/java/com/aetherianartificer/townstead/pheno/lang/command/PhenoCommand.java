package com.aetherianartificer.townstead.pheno.lang.command;

import com.aetherianartificer.townstead.root.gene.GeneRegistry;
import com.aetherianartificer.townstead.root.gene.types.AbilityGeneType;
import com.aetherianartificer.townstead.pheno.capability.Capabilities;
import com.aetherianartificer.townstead.pheno.capability.CapabilityContribution;
import com.aetherianartificer.townstead.pheno.capability.CapabilityView;
import com.aetherianartificer.townstead.pheno.capability.Resolved;
import com.aetherianartificer.townstead.pheno.capability.ValueKind;
import com.aetherianartificer.townstead.pheno.condition.ConditionContext;
import com.aetherianartificer.townstead.pheno.power.Power;
import com.aetherianartificer.townstead.pheno.power.Powers;
import com.aetherianartificer.townstead.profession.def.SkillDefs;
import com.aetherianartificer.townstead.profession.skill.LearnedSkills;
import com.aetherianartificer.townstead.pheno.lang.PhenoDiagnostics;
import com.aetherianartificer.townstead.pheno.lang.compile.Diagnostic;
import com.aetherianartificer.townstead.pheno.lang.compile.Severity;
import com.aetherianartificer.townstead.pheno.lang.normalize.PhenoNormalizer;
import com.aetherianartificer.townstead.pheno.lang.schema.SchemaGen;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

/**
 * {@code /pheno} authoring commands (op level 2). {@code /pheno validate} reports the
 * diagnostics from the most recent datapack compile, located by resource id and JSON path, so
 * authors can find unusable types without launching into the world and watching genes silently
 * disappear. {@code expand} and {@code explain} are added in later stages.
 */
public final class PhenoCommand {

    private static final int MAX_LINES = 60;
    private static final Gson PRETTY = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private static final SuggestionProvider<CommandSourceStack> SUGGEST_STATES = (c, builder) ->
            com.aetherianartificer.townstead.commands.QuotedSuggestions.suggest(com.aetherianartificer.townstead.pheno.state.EntityStates.definitions()
                    .keySet().stream().map(id -> "\"" + id + "\""), builder);

    private PhenoCommand() {}

    @FunctionalInterface
    private interface TargetResolver {
        Entity resolve(com.mojang.brigadier.context.CommandContext<CommandSourceStack> c) throws CommandSyntaxException;
    }

    private static com.mojang.brigadier.builder.ArgumentBuilder<CommandSourceStack, ?> stateTree(TargetResolver target) {
        return Commands.argument("state", StringArgumentType.string()).suggests(SUGGEST_STATES)
                .executes(c -> stateGet(c.getSource(), target.resolve(c), StringArgumentType.getString(c, "state")))
                .then(Commands.literal("clear").executes(c -> stateSet(c.getSource(), target.resolve(c),
                        StringArgumentType.getString(c, "state"), null, false)))
                .then(Commands.literal("set").then(Commands.argument("amount",
                        com.mojang.brigadier.arguments.DoubleArgumentType.doubleArg())
                        .executes(c -> stateSet(c.getSource(), target.resolve(c), StringArgumentType.getString(c, "state"),
                                com.mojang.brigadier.arguments.DoubleArgumentType.getDouble(c, "amount"), false))))
                .then(Commands.literal("add").then(Commands.argument("amount",
                        com.mojang.brigadier.arguments.DoubleArgumentType.doubleArg())
                        .executes(c -> stateSet(c.getSource(), target.resolve(c), StringArgumentType.getString(c, "state"),
                                com.mojang.brigadier.arguments.DoubleArgumentType.getDouble(c, "amount"), true))));
    }

    /** The villager the player is looking at, else the nearest one, as other Townstead commands pick. */
    private static Entity lookedAt(com.mojang.brigadier.context.CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        Entity villager = com.aetherianartificer.townstead.commands.CommandTargets.lookedAtOrNearest(
                c.getSource().getPlayerOrException(), null);
        if (villager == null) {
            throw new com.mojang.brigadier.exceptions.SimpleCommandExceptionType(
                    Component.translatable("command.pheno.state.no_target")).create();
        }
        return villager;
    }

    private static int stateGet(CommandSourceStack source, Entity target, String raw) {
        if (!(target instanceof LivingEntity living)) {
            source.sendFailure(Component.translatable("command.pheno.explain.invalid_target"));
            return 0;
        }
        ResourceLocation id = ResourceLocation.tryParse(raw);
        if (id == null || com.aetherianartificer.townstead.pheno.state.EntityStates.definition(id) == null) {
            source.sendFailure(Component.translatable("command.pheno.state.unknown", raw));
            return 0;
        }
        var resolved = com.aetherianartificer.townstead.pheno.state.EntityStates.resolve(living, id);
        if (!com.aetherianartificer.townstead.pheno.state.EntityStates.eligible(living, id)) {
            source.sendSuccess(() -> Component.translatable("command.pheno.state.ineligible",
                    target.getDisplayName(), id.toString()).withStyle(ChatFormatting.GRAY), false);
        } else if (!resolved.active()) {
            source.sendSuccess(() -> Component.translatable("command.pheno.state.inactive",
                    target.getDisplayName(), id.toString()).withStyle(ChatFormatting.GRAY), false);
        } else {
            source.sendSuccess(() -> Component.translatable("command.pheno.state.value",
                    target.getDisplayName(), id.toString(),
                    String.format(Locale.ROOT, "%.2f", resolved.amount()),
                    resolved.tier() == null ? "-" : resolved.tier(),
                    resolved.source() == null ? "-" : resolved.source().toString()), false);
        }
        return 1;
    }

    private static int stateSet(CommandSourceStack source, Entity target, String raw, Double amount, boolean add) {
        if (!(target instanceof LivingEntity living)) {
            source.sendFailure(Component.translatable("command.pheno.explain.invalid_target"));
            return 0;
        }
        ResourceLocation id = ResourceLocation.tryParse(raw);
        if (id == null || com.aetherianartificer.townstead.pheno.state.EntityStates.definition(id) == null) {
            source.sendFailure(Component.translatable("command.pheno.state.unknown", raw));
            return 0;
        }
        boolean done = amount == null
                ? com.aetherianartificer.townstead.pheno.state.EntityStates.clear(living, id, null)
                : add ? com.aetherianartificer.townstead.pheno.state.EntityStates.add(living, id, amount, 0, null)
                : com.aetherianartificer.townstead.pheno.state.EntityStates.set(living, id, amount, 0, null);
        if (!done) {
            source.sendFailure(Component.translatable("command.pheno.state.unwritable", id.toString(), target.getDisplayName()));
            return 0;
        }
        return stateGet(source, target, raw);
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext ctx) {
        dispatcher.register(Commands.literal("pheno")
                .requires(s -> s.hasPermission(2))
                .then(Commands.literal("validate").executes(c -> validate(c.getSource())))
                .then(Commands.literal("state")
                        .then(Commands.literal("looking").then(stateTree(PhenoCommand::lookedAt)))
                        .then(Commands.argument("target", EntityArgument.entity())
                                .then(stateTree(c -> EntityArgument.getEntity(c, "target")))))
                .then(Commands.literal("explain")
                        .then(Commands.argument("target", EntityArgument.entity())
                                .executes(c -> explain(c.getSource(), EntityArgument.getEntity(c, "target")))))
                .then(Commands.literal("expand")
                        .then(Commands.argument("gene", StringArgumentType.string())
                                .suggests(SUGGEST_GENES)
                                .executes(c -> expand(c.getSource(), StringArgumentType.getString(c, "gene")))))
                .then(Commands.literal("dump").executes(c -> dump(c.getSource())))
                .then(Commands.literal("patches").executes(c -> patches(c.getSource())))
                .then(Commands.literal("parity")
                        .then(Commands.argument("target", EntityArgument.entity())
                                .executes(c -> parity(c.getSource(), EntityArgument.getEntity(c, "target")))))
                .then(Commands.literal("skills")
                        .then(Commands.argument("target", EntityArgument.entity())
                                .executes(c -> skills(c.getSource(), EntityArgument.getEntity(c, "target")))))
                .then(Commands.literal("learn")
                        .then(Commands.argument("target", EntityArgument.entity())
                                .then(Commands.argument("skill", StringArgumentType.string()).suggests(SUGGEST_SKILLS)
                                        .executes(c -> learn(c.getSource(), EntityArgument.getEntity(c, "target"),
                                                StringArgumentType.getString(c, "skill"), false))
                                        .then(Commands.literal("force").executes(c -> learn(c.getSource(),
                                                EntityArgument.getEntity(c, "target"),
                                                StringArgumentType.getString(c, "skill"), true))))))
                .then(Commands.literal("forget")
                        .then(Commands.argument("target", EntityArgument.entity())
                                .then(Commands.argument("skill", StringArgumentType.string()).suggests(SUGGEST_SKILLS)
                                        .executes(c -> forget(c.getSource(), EntityArgument.getEntity(c, "target"),
                                                StringArgumentType.getString(c, "skill"), false))
                                        .then(Commands.literal("force").executes(c -> forget(c.getSource(),
                                                EntityArgument.getEntity(c, "target"),
                                                StringArgumentType.getString(c, "skill"), true)))))));
    }

    private static final SuggestionProvider<CommandSourceStack> SUGGEST_SKILLS = (c, b) ->
            com.aetherianartificer.townstead.commands.QuotedSuggestions.suggest(SkillDefs.all().keySet().stream().map(ResourceLocation::toString), b);

    private static int skills(CommandSourceStack source, Entity target) {
        if (!(target instanceof LivingEntity living)) {
            source.sendFailure(Component.translatable("command.pheno.skills.invalid_target"));
            return 0;
        }
        Set<ResourceLocation> learned = LearnedSkills.learned(living);
        if (learned.isEmpty()) {
            source.sendSuccess(() -> Component.translatable(
                    "command.pheno.skills.none", target.getDisplayName())
                    .withStyle(ChatFormatting.GRAY), false);
            return 1;
        }
        source.sendSuccess(() -> Component.translatable(
                "command.pheno.skills.heading", target.getDisplayName())
                .withStyle(ChatFormatting.GOLD), false);
        for (ResourceLocation id : learned) {
            source.sendSuccess(() -> Component.translatable("command.pheno.skills.entry", id.toString())
                    .withStyle(ChatFormatting.AQUA), false);
        }
        return 1;
    }

    private static int learn(CommandSourceStack source, Entity target, String skill, boolean force) {
        if (!(target instanceof LivingEntity living)) {
            source.sendFailure(Component.translatable("command.pheno.learn.invalid_target"));
            return 0;
        }
        ResourceLocation id = ResourceLocation.tryParse(skill);
        if (id == null) {
            source.sendFailure(Component.translatable("command.pheno.learn.invalid_id", skill));
            return 0;
        }
        LearnedSkills.Result result = force ? LearnedSkills.forceLearn(living, id) : LearnedSkills.learn(living, id);
        if (result.ok()) {
            // Admin learns also equip: a grouped skill left inactive expresses nothing, which
            // reads as the command silently failing.
            var def = SkillDefs.byId(id);
            if (def != null && def.skillGroup() != null) {
                com.aetherianartificer.townstead.profession.career.CareerChoices.activate(
                        living, def.skillGroup(), id);
            }
            source.sendSuccess(() -> Component.translatable(force
                            ? "command.pheno.learn.success.forced" : "command.pheno.learn.success",
                    target.getDisplayName(), id.toString()).withStyle(ChatFormatting.GREEN), false);
            return 1;
        }
        source.sendFailure(Component.translatable("command.pheno.learn.failed", id.toString(), result.error()));
        return 0;
    }

    private static int forget(CommandSourceStack source, Entity target, String skill, boolean force) {
        if (!(target instanceof LivingEntity living)) {
            source.sendFailure(Component.translatable("command.pheno.forget.invalid_target"));
            return 0;
        }
        ResourceLocation id = ResourceLocation.tryParse(skill);
        if (id == null) {
            source.sendFailure(Component.translatable("command.pheno.forget.invalid_id", skill));
            return 0;
        }
        LearnedSkills.ForgetResult result = force ? LearnedSkills.forceForget(living, id) : LearnedSkills.forget(living, id);
        if (!result.ok()) {
            source.sendFailure(Component.translatable("command.pheno.forget.failed", id.toString(), result.error()));
            return 0;
        }
        source.sendSuccess(() -> (result.removed().size() > 1
                ? Component.translatable("command.pheno.forget.success.cascade",
                        target.getDisplayName(), id.toString(), result.removed().toString())
                : Component.translatable("command.pheno.forget.success", target.getDisplayName(), id.toString()))
                .withStyle(ChatFormatting.GREEN), false);
        return 1;
    }

    /**
     * Cross-checks the additive capability layer against a direct legacy gene scan for ability
     * flags. This is the parity gate the plan calls for before any applier is made
     * capability-authoritative: it runs on demand (no hot-path cost) and confirms the mirrored
     * capabilities match what the genes actually express.
     */
    private static int parity(CommandSourceStack source, Entity target) {
        if (!(target instanceof LivingEntity living)) {
            source.sendFailure(Component.translatable("command.pheno.parity.invalid_target"));
            return 0;
        }
        ConditionContext ctx = new ConditionContext(living);

        // Modifier parity: the capability apply-to-base fold vs a direct sequential gene fold on a
        // unit base. They match for the common single-op case; a mismatch is the fold-order delta
        // (capability does all adds then all multiplies; the legacy applier folded in gene order).
        java.util.Map<com.aetherianartificer.townstead.pheno.capability.CapabilityKey, java.util.List<com.aetherianartificer.townstead.root.gene.types.ModifierGeneType.Instance>> byKey =
                new java.util.LinkedHashMap<>();
        for (Power power : Powers.active(living)) {
            if (power.component() instanceof com.aetherianartificer.townstead.root.gene.types.ModifierGeneType.Instance m) {
                if (m.condition() != null && !m.condition().test(ctx)) continue;
                com.aetherianartificer.townstead.pheno.capability.CapabilityKey key =
                        com.aetherianartificer.townstead.root.modifier.ModifierCapability.key(m.modifier(), m.discriminator());
                byKey.computeIfAbsent(key, k -> new java.util.ArrayList<>()).add(m);
            }
        }
        for (var entry : byKey.entrySet()) {
            double sequential = 1.0;
            for (var m : entry.getValue()) {
                for (var mod : m.mods()) {
                    sequential = switch (mod.op()) {
                        case ADD -> sequential + mod.value();
                        case SET -> mod.value();
                        case MIN -> Math.min(sequential, mod.value());
                        case MAX -> Math.max(sequential, mod.value());
                        case MULTIPLY -> sequential * mod.value();
                    };
                }
            }
            final double seq = sequential;
            final double cap = Capabilities.applyToBase(living, 1.0, entry.getKey());
            final String path = entry.getKey().id().getPath();
            if (Math.abs(seq - cap) < 1.0e-4) {
                source.sendSuccess(() -> Component.translatable(
                        "command.pheno.parity.modifier.ok", path, cap)
                        .withStyle(ChatFormatting.GREEN), false);
            } else {
                source.sendSuccess(() -> Component.translatable(
                        "command.pheno.parity.modifier.order_delta", path, seq, cap)
                        .withStyle(ChatFormatting.YELLOW), false);
            }
        }

        Set<String> legacy = new TreeSet<>();
        for (Power power : Powers.active(living)) {
            if (power.component() instanceof AbilityGeneType.Instance ability) {
                if (ability.condition() == null || ability.condition().test(ctx)) {
                    legacy.add(ability.ability().key());
                }
            }
        }
        Set<String> capability = new TreeSet<>();
        for (Resolved r : Capabilities.resolve(living).map().values()) {
            if (r.key().kind() == ValueKind.FLAG && r.flag()) {
                String id = r.key().id().toString();
                int marker = id.indexOf(":ability/");
                if (marker >= 0) capability.add(id.substring(marker + ":ability/".length()));
            }
        }
        if (legacy.equals(capability)) {
            source.sendSuccess(() -> Component.translatable(
                    "command.pheno.parity.ok", legacy.size()).withStyle(ChatFormatting.GREEN), false);
            return 1;
        }
        Set<String> onlyLegacy = new TreeSet<>(legacy);
        onlyLegacy.removeAll(capability);
        Set<String> onlyCapability = new TreeSet<>(capability);
        onlyCapability.removeAll(legacy);
        source.sendSuccess(() -> Component.translatable("command.pheno.parity.mismatch")
                .withStyle(ChatFormatting.RED), false);
        if (!onlyLegacy.isEmpty()) {
            source.sendSuccess(() -> Component.translatable(
                    "command.pheno.parity.only_genes", onlyLegacy.toString())
                    .withStyle(ChatFormatting.YELLOW), false);
        }
        if (!onlyCapability.isEmpty()) {
            source.sendSuccess(() -> Component.translatable(
                    "command.pheno.parity.only_capabilities", onlyCapability.toString())
                    .withStyle(ChatFormatting.YELLOW), false);
        }
        return 0;
    }

    /** Every data patch, what it targets, and what it actually changed in the latest reload. */
    private static int patches(CommandSourceStack source) {
        var targets = com.aetherianartificer.townstead.data.DataPatches.targets();
        var provenance = com.aetherianartificer.townstead.data.DataPatches.provenance();
        source.sendSuccess(() -> Component.translatable("command.pheno.patches.heading", targets.size(),
                com.aetherianartificer.townstead.data.DataNamespaces.all().size())
                .withStyle(ChatFormatting.GOLD), false);
        for (var patch : targets.entrySet()) {
            for (var kind : patch.getValue().entrySet()) {
                for (ResourceLocation target : kind.getValue()) {
                    List<ResourceLocation> applied = provenance.getOrDefault(kind.getKey() + " " + target, List.of());
                    boolean hit = applied.contains(patch.getKey());
                    source.sendSuccess(() -> Component.translatable(hit
                                    ? "command.pheno.patches.applied" : "command.pheno.patches.missing",
                            patch.getKey().toString(), kind.getKey(), target.toString())
                            .withStyle(hit ? ChatFormatting.AQUA : ChatFormatting.GRAY), false);
                }
            }
        }
        return targets.size();
    }

    private static int dump(CommandSourceStack source) {
        try {
            Path dir = phenoDir(source);
            Files.createDirectories(dir);
            Files.writeString(dir.resolve("types-manifest.json"),
                    PRETTY.toJson(SchemaGen.manifest()), StandardCharsets.UTF_8);
            Files.writeString(dir.resolve("reference.md"), SchemaGen.markdown(), StandardCharsets.UTF_8);
            Files.writeString(dir.resolve("gene.schema.json"),
                    PRETTY.toJson(SchemaGen.jsonSchema()), StandardCharsets.UTF_8);
            source.sendSuccess(() -> Component.translatable("command.pheno.dump.success", dir.toString())
                    .withStyle(ChatFormatting.GREEN), false);
            return 1;
        } catch (Exception ex) {
            source.sendFailure(Component.translatable("command.pheno.dump.failed", ex.getMessage()));
            return 0;
        }
    }

    private static Path phenoDir(CommandSourceStack source) {
        //? if >=1.21 {
        Path base = source.getServer().getServerDirectory();
        //?} else {
        /*Path base = source.getServer().getServerDirectory().toPath();
        *///?}
        return base.resolve("pheno");
    }

    private static final SuggestionProvider<CommandSourceStack> SUGGEST_GENES = (c, b) ->
            com.aetherianartificer.townstead.commands.QuotedSuggestions.suggest(GeneRegistry.all().stream().map(g -> g.id().toString()), b);

    private static int expand(CommandSourceStack source, String geneId) {
        ResourceLocation id = ResourceLocation.tryParse(geneId);
        if (id == null) {
            source.sendFailure(Component.translatable("command.pheno.expand.invalid_id", geneId));
            return 0;
        }
        ResourceLocation file = ResourceLocation.tryParse(id.getNamespace() + ":gene/" + id.getPath() + ".json");
        Optional<Resource> resource = file == null ? Optional.empty()
                : source.getServer().getResourceManager().getResource(file);
        if (resource.isEmpty()) {
            source.sendFailure(Component.translatable("command.pheno.expand.not_found", geneId));
            return 0;
        }
        try (Reader reader = new InputStreamReader(resource.get().open(), StandardCharsets.UTF_8)) {
            JsonObject raw = JsonParser.parseReader(reader).getAsJsonObject();
            JsonObject canonical = PhenoNormalizer.normalize(raw);
            source.sendSuccess(() -> Component.translatable("command.pheno.expand.heading", geneId)
                    .withStyle(ChatFormatting.GOLD), false);
            String[] lines = PRETTY.toJson(canonical).split("\n");
            int shown = 0;
            for (String l : lines) {
                if (shown++ >= MAX_LINES) {
                    source.sendSuccess(() -> Component.translatable("command.pheno.expand.truncated")
                            .withStyle(ChatFormatting.GRAY), false);
                    break;
                }
                String line = l;
                source.sendSuccess(() -> Component.literal(line).withStyle(ChatFormatting.WHITE), false);
            }
            return 1;
        } catch (Exception ex) {
            source.sendFailure(Component.translatable(
                    "command.pheno.expand.read_failed", geneId, ex.getMessage()));
            return 0;
        }
    }

    private static int explain(CommandSourceStack source, Entity target) throws CommandSyntaxException {
        if (!(target instanceof LivingEntity living)) {
            source.sendFailure(Component.translatable("command.pheno.explain.invalid_target"));
            return 0;
        }
        CapabilityView view = Capabilities.resolve(living);
        if (view.map().isEmpty()) {
            source.sendSuccess(() -> Component.translatable(
                    "command.pheno.explain.none", target.getDisplayName())
                    .withStyle(ChatFormatting.GRAY), false);
            return 1;
        }
        source.sendSuccess(() -> Component.translatable(
                "command.pheno.explain.heading", target.getDisplayName())
                .withStyle(ChatFormatting.GOLD), false);
        for (Resolved r : view.map().values()) {
            Component value = r.key().kind() == ValueKind.FLAG
                    ? Component.translatable(r.flag()
                            ? "command.pheno.explain.value.on" : "command.pheno.explain.value.off")
                            .withStyle(ChatFormatting.WHITE)
                    : Component.literal(String.format(Locale.ROOT, "%.3f", r.number()))
                            .withStyle(ChatFormatting.WHITE);
            source.sendSuccess(() -> Component.translatable(
                    "command.pheno.explain.capability", r.key().id().toString(), value)
                    .withStyle(ChatFormatting.AQUA), false);
            for (CapabilityContribution c : r.applied()) {
                source.sendSuccess(() -> Component.translatable(
                        "command.pheno.explain.contribution.applied", contribution(c))
                        .withStyle(ChatFormatting.GREEN), false);
            }
            for (CapabilityContribution c : r.ignored()) {
                Component why = Component.translatable(c.active()
                        ? "command.pheno.explain.reason.overridden"
                        : "command.pheno.explain.reason.inactive");
                source.sendSuccess(() -> Component.translatable(
                        "command.pheno.explain.contribution.ignored", contribution(c), why)
                        .withStyle(ChatFormatting.DARK_GRAY), false);
            }
        }
        return 1;
    }

    private static String contribution(CapabilityContribution c) {
        String op = c.op().name().toLowerCase(Locale.ROOT);
        String val = c.key().kind() == ValueKind.FLAG ? "" : " " + String.format(Locale.ROOT, "%.3f", c.value());
        return c.provenance().render() + "  [" + op + val + "]";
    }

    private static int validate(CommandSourceStack source) {
        List<Diagnostic> all = PhenoDiagnostics.all();
        if (all.isEmpty()) {
            source.sendSuccess(() -> Component.translatable("command.pheno.validate.clean")
                    .withStyle(ChatFormatting.GREEN), false);
            return 1;
        }
        int errors = PhenoDiagnostics.count(Severity.ERROR);
        int warnings = PhenoDiagnostics.count(Severity.WARNING);
        Component errorCount = Component.translatable(errors == 1
                ? "command.pheno.validate.error.one" : "command.pheno.validate.error.many", errors)
                .withStyle(ChatFormatting.RED);
        Component warningCount = Component.translatable(warnings == 1
                ? "command.pheno.validate.warning.one" : "command.pheno.validate.warning.many", warnings)
                .withStyle(ChatFormatting.YELLOW);
        source.sendSuccess(() -> Component.translatable(
                "command.pheno.validate.summary", errorCount, warningCount), false);
        int shown = 0;
        for (Diagnostic d : all) {
            if (shown++ >= MAX_LINES) {
                int remaining = all.size() - MAX_LINES;
                source.sendSuccess(() -> Component.translatable(
                        "command.pheno.validate.truncated", remaining)
                        .withStyle(ChatFormatting.GRAY), false);
                break;
            }
            source.sendSuccess(() -> line(d), false);
        }
        return errors > 0 ? 0 : 1;
    }

    private static Component line(Diagnostic d) {
        ChatFormatting colour = switch (d.severity()) {
            case ERROR -> ChatFormatting.RED;
            case WARNING -> ChatFormatting.YELLOW;
            case INFO -> ChatFormatting.AQUA;
            case HINT -> ChatFormatting.GRAY;
        };
        Component head = Component.literal(d.resource() + " " + d.jsonPath()).withStyle(ChatFormatting.GRAY);
        Component body = Component.literal(d.message()).withStyle(colour);
        Component out = Component.empty().append(head).append(Component.literal("  ")).append(body);
        if (d.suggestion() != null) {
            out = Component.empty().append(out)
                    .append(Component.literal("  " + d.suggestion()).withStyle(ChatFormatting.DARK_GRAY));
        }
        return out;
    }
}

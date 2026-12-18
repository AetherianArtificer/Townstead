package com.aetherianartificer.townstead.root;

import com.aetherianartificer.townstead.root.gene.Gene;
import com.aetherianartificer.townstead.root.gene.GeneRegistry;
import com.aetherianartificer.townstead.root.gene.InheritedGene;
import com.aetherianartificer.townstead.root.gene.types.BodyMetricGeneType;
import net.conczin.mca.entity.VillagerEntityMCA;
import net.conczin.mca.entity.ai.Genetics;
import net.minecraft.util.RandomSource;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Bridge between genome gene keys (JSON) and MCA's float {@link Genetics.GeneType}s.
 *
 * <p>MCA's {@code GeneType.key()} returns CamelCase ({@code "Size"},
 * {@code "VoiceTone"}, …). Authors reference genes by a forgiving normalized
 * form (lowercase, optional {@code mca:} prefix, underscores ignored), so
 * {@code "VoiceTone"}, {@code "voice_tone"}, and {@code "mca:voicetone"} all map
 * to the same gene.</p>
 *
 * <p>The only origin class that touches MCA's gene API. Genes live on MCA's own
 * {@code Genetics} (saved/synced by MCA), independent of Townstead's snapshot.</p>
 */
public final class RootGenes {

    /** The full MCA float-gene set, in a fixed order (used for snapshot/restore). */
    private static final Genetics.GeneType[] ORDERED = {
            Genetics.SIZE, Genetics.WIDTH, Genetics.BREAST,
            Genetics.MELANIN, Genetics.HEMOGLOBIN, Genetics.EUMELANIN, Genetics.PHEOMELANIN,
            //? if neoforge {
            Genetics.SKIN, Genetics.VOICE, Genetics.VOICE_TONE
            //?} else {
            /*Genetics.SKIN, Genetics.FACE, Genetics.VOICE, Genetics.VOICE_TONE
            *///?}
    };

    private static final Map<String, Genetics.GeneType> BY_KEY = buildIndex();

    private RootGenes() {}

    private static Map<String, Genetics.GeneType> buildIndex() {
        Map<String, Genetics.GeneType> index = new LinkedHashMap<>();
        for (Genetics.GeneType type : ORDERED) {
            index.put(mcaKey(type), type);
        }
        return Map.copyOf(index);
    }

    // MCA's GeneType.key() differs by version: 1.21 returns "Size", 1.20.1 returns
    // "gene_size". Drop the 1.20.1 "gene" prefix so both normalize to the author-facing
    // "size"/"voice_tone"/... that a gene's "target" uses.
    private static String mcaKey(Genetics.GeneType type) {
        String k = normalizeKey(type.key());
        return k.length() > 4 && k.startsWith("gene") ? k.substring(4) : k;
    }

    /** Capture all MCA float genes (fixed order) so a preview can be reverted. */
    public static float[] snapshot(VillagerEntityMCA villager) {
        Genetics genetics = villager.getGenetics();
        float[] out = new float[ORDERED.length];
        for (int i = 0; i < ORDERED.length; i++) out[i] = genetics.getGene(ORDERED[i]);
        return out;
    }

    /** Restore a {@link #snapshot}; no-op on a null/mismatched array. */
    public static void restore(VillagerEntityMCA villager, float[] snapshot) {
        if (snapshot == null || snapshot.length != ORDERED.length) return;
        Genetics genetics = villager.getGenetics();
        for (int i = 0; i < ORDERED.length; i++) genetics.setGene(ORDERED[i], snapshot[i]);
    }

    /** Number of MCA float genes a {@link #snapshot} carries. */
    public static int geneCount() {
        return ORDERED.length;
    }

    /** Read one MCA gene from a fixed-order editor snapshot; returns 0.5 for an invalid snapshot/type. */
    public static float readSnapshot(float[] snapshot, Genetics.GeneType type) {
        int index = indexOf(type);
        return snapshot != null && index >= 0 && index < snapshot.length ? snapshot[index] : 0.5f;
    }

    /** Write one MCA gene in a fixed-order editor snapshot; no-op for an invalid snapshot/type. */
    public static void writeSnapshot(float[] snapshot, Genetics.GeneType type, float value) {
        int index = indexOf(type);
        if (snapshot != null && index >= 0 && index < snapshot.length) snapshot[index] = value;
    }

    private static int indexOf(Genetics.GeneType type) {
        for (int i = 0; i < ORDERED.length; i++) if (ORDERED[i] == type) return i;
        return -1;
    }

    /**
     * Write a {@link #snapshot}'s floats into a player's stored MCA data under MCA's own gene
     * keys (the keys the dummy's save would use), leaving every other key untouched; no-op on
     * a null/mismatched array.
     */
    public static void writeToPlayerData(net.minecraft.nbt.CompoundTag entityData, float[] snapshot) {
        if (entityData == null || snapshot == null || snapshot.length != ORDERED.length) return;
        for (int i = 0; i < ORDERED.length; i++) {
            entityData.putFloat(playerDataKey(ORDERED[i]), snapshot[i]);
            // the bare number an older build wrote, which MCA never read; as text, "Skin" is MCA's skin texture
            if (entityData.contains(ORDERED[i].key(), net.minecraft.nbt.Tag.TAG_ANY_NUMERIC)) entityData.remove(ORDERED[i].key());
        }
    }

    /** Read a player's stored MCA floats into a {@link #snapshot}-ordered array; a missing key reads as 0.5. */
    public static float[] readFromPlayerData(net.minecraft.nbt.CompoundTag entityData) {
        float[] out = new float[ORDERED.length];
        for (int i = 0; i < ORDERED.length; i++) {
            String key = playerDataKey(ORDERED[i]);
            if (entityData != null && !entityData.contains(key)) key = ORDERED[i].key();
            out[i] = entityData != null && entityData.contains(key, net.minecraft.nbt.Tag.TAG_ANY_NUMERIC) ? entityData.getFloat(key) : 0.5f;
        }
        return out;
    }

    /**
     * The key MCA saves a float gene under in a villager or player's data: its data parameter's
     * name, {@code "Gene" + key()} on every supported MCA ({@code GeneSize}, {@code GeneWidth}...).
     * Writing the bare {@code key()} left a player's model scaled by the old values.
     */
    private static String playerDataKey(Genetics.GeneType type) {
        return "Gene" + type.key();
    }

    /**
     * A fresh {@link #snapshot}-ordered roll, as MCA's {@code Genetics.randomize} rolls a new villager
     * standing at {@code pos}: size and width centred, skin pigments from the biome's warmth and the
     * height above sea level (or, for an immigrant, from anywhere), everything else uniform.
     */
    public static float[] rollFresh(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos,
                                    RandomSource random) {
        float[] out = new float[ORDERED.length];
        for (int i = 0; i < ORDERED.length; i++) out[i] = random.nextFloat();
        writeSnapshot(out, Genetics.SIZE, centered(random));
        writeSnapshot(out, Genetics.WIDTH, centered(random));
        float temp = level.getBiome(pos).value().getBaseTemperature();
        if (random.nextFloat() < net.conczin.mca.Config.getInstance().geneticImmigrantChance) {
            temp = random.nextFloat() * 2 - 0.5F;
        }
        int seaLevel = level instanceof net.minecraft.server.level.ServerLevel server
                ? server.getChunkSource().getGenerator().getSeaLevel() : level.getSeaLevel();
        float height = (pos.getY() - seaLevel) / 128f;
        writeSnapshot(out, Genetics.MELANIN, net.minecraft.util.Mth.clamp(warmth(random, temp) - height * 0.2f, 0, 1));
        writeSnapshot(out, Genetics.HEMOGLOBIN, net.minecraft.util.Mth.clamp(warmth(random, temp) * 0.5f + height * 0.5f, 0, 1));
        return out;
    }

    private static float centered(RandomSource random) {
        return Math.min(1, Math.max(0, (random.nextFloat() - 0.5F) * (random.nextFloat() - 0.5F) + 0.5F));
    }

    private static float warmth(RandomSource random, float temp) {
        return (random.nextFloat() - 0.5F) * 0.35F + temp * 0.4F + 0.1F;
    }

    /**
     * The body ranges of a mix: each float's band blended across its roots by share, a root that
     * leaves a float free counting as the whole range, so partial ancestry widens the band.
     */
    public static Map<String, GeneRange> blendRanges(List<Map<String, GeneRange>> perRoot, List<Float> shares) {
        Map<String, float[]> bands = new LinkedHashMap<>();
        for (Map<String, GeneRange> ranges : perRoot) {
            for (String key : ranges.keySet()) bands.putIfAbsent(key, new float[2]);
        }
        for (int i = 0; i < perRoot.size(); i++) {
            float share = shares.get(i);
            for (Map.Entry<String, float[]> band : bands.entrySet()) {
                GeneRange r = perRoot.get(i).get(band.getKey());
                band.getValue()[0] += share * (r != null ? r.min() : 0f);
                band.getValue()[1] += share * (r != null ? r.max() : 1f);
            }
        }
        Map<String, GeneRange> out = new LinkedHashMap<>();
        bands.forEach((key, band) -> out.put(key, new GeneRange(band[0], band[1])));
        return out;
    }

    /** {@link #apply} onto a {@link #snapshot}-ordered array instead of a live villager. */
    public static void apply(float[] snapshot, Map<String, GeneRange> targetRanges, RandomSource random) {
        if (snapshot == null || targetRanges == null) return;
        for (Map.Entry<String, GeneRange> entry : targetRanges.entrySet()) {
            Genetics.GeneType type = BY_KEY.get(entry.getKey());
            if (type != null) writeSnapshot(snapshot, type, entry.getValue().sample(random));
        }
    }

    /** Normalize an author-supplied gene key to the form used as a map key. */
    public static String normalizeKey(String raw) {
        if (raw == null) return "";
        String k = raw.trim().toLowerCase(Locale.ROOT);
        int colon = k.indexOf(':');
        if (colon >= 0) k = k.substring(colon + 1);
        return k.replace("_", "");
    }

    public static boolean isKnown(String normalizedKey) {
        return BY_KEY.containsKey(normalizedKey);
    }

    /**
     * Resolve the body-metric genes in a (locus-collapsed) gene list to a
     * {@code target → range} map over MCA's float genes. The list should be the
     * effective, locus-collapsed grant list, so a lineage's size gene has already
     * replaced its ancestry's; here we just read each body-metric gene's range.
     */
    public static Map<String, GeneRange> resolveBodyMetrics(List<InheritedGene> genes) {
        if (genes == null || genes.isEmpty()) return Map.of();
        LinkedHashMap<String, GeneRange> out = new LinkedHashMap<>();
        for (InheritedGene ref : genes) {
            Gene gene = GeneRegistry.byId(ref.geneId());
            if (gene == null) continue;
            if (gene.instance() instanceof BodyMetricGeneType.Instance metric) {
                out.put(metric.target(), metric.range());
            } else if (gene.instance() instanceof
                    com.aetherianartificer.townstead.root.gene.types.ProportionsGeneType.Instance prop) {
                // A bundled "Proportions" gene carries several MCA floats; spread them in.
                out.putAll(prop.bodyMetrics());
            }
        }
        return out;
    }

    /**
     * Roll each constrained MCA float into its range and write it onto the
     * villager; floats not in the map are left as MCA rolled them. A full
     * {@code [0,1]} range reproduces MCA's own uniform roll (Overworlder's no-op).
     */
    public static void apply(VillagerEntityMCA villager, Map<String, GeneRange> targetRanges, RandomSource random) {
        if (targetRanges == null || targetRanges.isEmpty()) return;
        Genetics genetics = villager.getGenetics();
        for (Map.Entry<String, GeneRange> entry : targetRanges.entrySet()) {
            Genetics.GeneType type = BY_KEY.get(entry.getKey());
            if (type != null) {
                genetics.setGene(type, entry.getValue().sample(random));
            }
        }
    }

    /**
     * Pull each constrained MCA float into its range, preserving in-range values
     * (non-destructive). Used when assigning an origin to an existing villager and
     * when re-clamping a bred child's blended floats to its heritage.
     */
    public static void clamp(VillagerEntityMCA villager, Map<String, GeneRange> targetRanges) {
        if (targetRanges == null || targetRanges.isEmpty()) return;
        Genetics genetics = villager.getGenetics();
        for (Map.Entry<String, GeneRange> entry : targetRanges.entrySet()) {
            Genetics.GeneType type = BY_KEY.get(entry.getKey());
            if (type == null) continue;
            GeneRange range = entry.getValue();
            float current = genetics.getGene(type);
            float clamped = Math.max(range.min(), Math.min(range.max(), current));
            if (clamped != current) {
                genetics.setGene(type, clamped);
            }
        }
    }
}

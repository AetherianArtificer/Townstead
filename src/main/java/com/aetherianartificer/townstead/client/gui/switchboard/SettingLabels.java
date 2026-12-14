package com.aetherianartificer.townstead.client.gui.switchboard;

import com.aetherianartificer.townstead.switchboard.SettingIndex;
import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/** Names and tooltips for config settings, from the existing {@code townstead.configuration.*} lang. */
final class SettingLabels {
    private SettingLabels() {}

    private static final String LANG = "townstead.configuration.";

    static Component label(SettingIndex.Entry entry) {
        String key = LANG + entry.key();
        if (I18n.exists(key)) return Component.translatable(key);
        String translation = SettingIndex.translationKey(entry);
        if (translation != null && I18n.exists(translation)) return Component.translatable(translation);
        return Component.literal(pretty(entry.key().substring(entry.key().lastIndexOf('.') + 1)));
    }

    static Component groupLabel(String group) {
        String key = LANG + group;
        Component text = I18n.exists(key) ? Component.translatable(key)
                : Component.literal(pretty(group.substring(group.lastIndexOf('.') + 1)));
        return text.copy().withStyle(ChatFormatting.BOLD, ChatFormatting.YELLOW);
    }

    static @Nullable Component tooltip(SettingIndex.Entry entry, boolean locked) {
        return tooltip(entry, locked, null);
    }

    /** With {@code current}, a setting whose meaning depends on its value also says what the value does. */
    static @Nullable Component tooltip(SettingIndex.Entry entry, boolean locked, @Nullable Object current) {
        String key = LANG + entry.key() + ".tooltip";
        Component text = null;
        if (I18n.exists(key)) {
            text = Component.translatable(key);
        } else {
            String comment = SettingIndex.comment(entry);
            if (comment != null && !comment.isBlank()) text = Component.literal(comment.lines().findFirst().orElse(""));
        }
        Component now = valueNote(entry, current);
        if (now != null) text = text == null ? now : text.copy().append("\n").append(now);
        if (!locked) return text;
        Component lockedText = Component.translatable("townstead.switchboard.locked").withStyle(ChatFormatting.GOLD);
        return text == null ? lockedText : text.copy().append("\n").append(lockedText);
    }

    /** Apparent years a human spends growing up, and the age it becomes a senior at. */
    private static final int CHILDHOOD_YEARS = 18;
    private static final int SENIOR_AT_YEARS = 65;

    private static @Nullable Component valueNote(SettingIndex.Entry entry, @Nullable Object current) {
        if (!"calendar.agingScale".equals(entry.key()) || !(current instanceof Number pace)) return null;
        double daysPerYear = pace.doubleValue();
        return Component.translatableWithFallback(LANG + "calendar.agingScale.now",
                "At this pace, a child grows up in about %s game-days and becomes a senior after about %s.",
                Math.round(daysPerYear * CHILDHOOD_YEARS), Math.round(daysPerYear * SENIOR_AT_YEARS))
                .withStyle(ChatFormatting.GRAY);
    }

    /** "PACK_DECIDED" and "farmerFarmRadius" both read as words. */
    static String pretty(String raw) {
        String spaced = raw.replace('_', ' ').replaceAll("([a-z])([A-Z])", "$1 $2").toLowerCase(Locale.ROOT).trim();
        return spaced.isEmpty() ? raw : Character.toUpperCase(spaced.charAt(0)) + spaced.substring(1);
    }
}

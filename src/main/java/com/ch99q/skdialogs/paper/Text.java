package com.ch99q.skdialogs.paper;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.ChatColor;
import org.skriptlang.skript.bukkit.text.TextComponentParser;

/**
 * Turns a Skript string into an Adventure component through Skript's own chat parser, so dialog
 * text supports the same format as {@code send}: colour codes, hex, and tags like
 * {@code <translate:...>}. Falls back to plain legacy parsing if Skript's parser rejects a string.
 */
public final class Text {
    private Text() {}

    public static Component component(String text) {
        try {
            return TextComponentParser.instance().parse(text);
        } catch (RuntimeException e) {
            return legacy(text);
        }
    }

    @SuppressWarnings("deprecation") // translateAlternateColorCodes is legacy but the correct, stable way to honour &-codes.
    private static Component legacy(String text) {
        String normalised = ChatColor.translateAlternateColorCodes('&', text);
        return LegacyComponentSerializer.legacySection().deserialize(normalised);
    }
}

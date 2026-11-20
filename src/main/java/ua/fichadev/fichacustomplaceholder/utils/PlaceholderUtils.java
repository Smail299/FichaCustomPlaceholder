package ua.fichadev.fichacustomplaceholder.utils;

import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.OfflinePlayer;

public final class PlaceholderUtils {

    private PlaceholderUtils() {
    }

    public static boolean containsPlaceholder(String text) {
        if (text == null) return false;
        int first = text.indexOf('%');
        return first != -1 && text.indexOf('%', first + 1) != -1;
    }

    public static String apply(OfflinePlayer player, String text) {
        if (!containsPlaceholder(text)) return text;
        String parsed = PlaceholderAPI.setPlaceholders(player, text);
        if (parsed == null || parsed.equals(text)) return text;
        return ColorUtils.parse(parsed);
    }
}

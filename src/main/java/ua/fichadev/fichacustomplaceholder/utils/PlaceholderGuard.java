package ua.fichadev.fichacustomplaceholder.utils;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import org.bukkit.ChatColor;

public final class PlaceholderGuard {

    private static final long TTL_MILLIS = 60L * 60L * 1000L;
    private static final int MAX_ENTRIES = 10000;
    private static final char MASK = '\u0000';

    private static final Map<String, Long> BLOCKED = new LinkedHashMap<String, Long>(256, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Long> eldest) {
            return size() > MAX_ENTRIES;
        }
    };

    private PlaceholderGuard() {
    }

    public static void record(String text) {
        if (!PlaceholderUtils.containsPlaceholder(text)) return;
        long expiry = System.currentTimeMillis() + TTL_MILLIS;
        synchronized (BLOCKED) {
            purgeExpired();
            put(normalize(text), expiry);
            put(normalize(ColorUtils.parse(text)), expiry);
        }
    }

    public static String mask(String text) {
        if (!PlaceholderUtils.containsPlaceholder(text)) return text;
        synchronized (BLOCKED) {
            if (BLOCKED.isEmpty()) return text;
        }

        char[] chars = text.toCharArray();
        boolean changed = false;
        int start = text.indexOf('%');
        while (start != -1) {
            int end = text.indexOf('%', start + 1);
            if (end == -1) break;
            if (isBlocked(text.substring(start, end + 1))) {
                chars[start] = MASK;
                chars[end] = MASK;
                changed = true;
            }
            start = end;
        }
        return changed ? new String(chars) : text;
    }

    public static String unmask(String text) {
        if (text == null || text.indexOf(MASK) == -1) return text;
        return text.replace(MASK, '%');
    }

    private static boolean isBlocked(String token) {
        String key = normalize(token);
        synchronized (BLOCKED) {
            Long expiry = BLOCKED.get(key);
            if (expiry == null) return false;
            if (expiry < System.currentTimeMillis()) {
                BLOCKED.remove(key);
                return false;
            }
            return true;
        }
    }

    private static void put(String text, long expiry) {
        int start = text.indexOf('%');
        while (start != -1) {
            int end = text.indexOf('%', start + 1);
            if (end == -1) break;
            if (end > start + 1) {
                BLOCKED.put(text.substring(start, end + 1), expiry);
            }
            start = end;
        }
    }

    private static void purgeExpired() {
        long now = System.currentTimeMillis();
        Iterator<Long> it = BLOCKED.values().iterator();
        while (it.hasNext()) {
            if (it.next() < now) it.remove();
        }
    }

    private static String normalize(String text) {
        String stripped = ChatColor.stripColor(text);
        return stripped == null ? "" : stripped.toLowerCase();
    }
}

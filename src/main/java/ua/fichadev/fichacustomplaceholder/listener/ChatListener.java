package ua.fichadev.fichacustomplaceholder.listener;

import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import ua.fichadev.fichacustomplaceholder.utils.ColorUtils;
import ua.fichadev.fichacustomplaceholder.utils.PlaceholderGuard;

public class ChatListener implements Listener {

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        String message = event.getMessage();
        if (message != null && !message.isEmpty()) {
            PlaceholderGuard.record(message);
            event.setMessage(ColorUtils.parse(message));
        }

        String format = event.getFormat();
        if (format != null && !format.isEmpty()) {
            String parsedFormat = PlaceholderAPI.setPlaceholders(event.getPlayer(), format);
            event.setFormat(ColorUtils.parse(parsedFormat));
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        PlaceholderGuard.record(event.getMessage());
    }
}

package ua.fichadev.fichacustomplaceholder.listener;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import ua.fichadev.fichacustomplaceholder.utils.PlaceholderUtils;

public class KickListener implements Listener {

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onKick(PlayerKickEvent event) {
        String reason = event.getReason();
        String parsed = PlaceholderUtils.apply(event.getPlayer(), reason);
        if (parsed != reason) {
            event.setReason(parsed);
        }

        String leave = event.getLeaveMessage();
        String parsedLeave = PlaceholderUtils.apply(event.getPlayer(), leave);
        if (parsedLeave != leave) {
            event.setLeaveMessage(parsedLeave);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPreLogin(AsyncPlayerPreLoginEvent event) {
        if (event.getLoginResult() == AsyncPlayerPreLoginEvent.Result.ALLOWED) return;
        String message = event.getKickMessage();
        String parsed = PlaceholderUtils.apply(Bukkit.getOfflinePlayer(event.getUniqueId()), message);
        if (parsed != message) {
            event.setKickMessage(parsed);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onLogin(PlayerLoginEvent event) {
        if (event.getResult() == PlayerLoginEvent.Result.ALLOWED) return;
        String message = event.getKickMessage();
        String parsed = PlaceholderUtils.apply(event.getPlayer(), message);
        if (parsed != message) {
            event.setKickMessage(parsed);
        }
    }
}

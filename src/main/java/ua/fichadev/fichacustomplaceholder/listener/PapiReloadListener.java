package ua.fichadev.fichacustomplaceholder.listener;

import me.clip.placeholderapi.events.ExpansionUnregisterEvent;
import me.clip.placeholderapi.events.ExpansionsLoadedEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import ua.fichadev.fichacustomplaceholder.FichaCustomPlaceholder;
import ua.fichadev.fichacustomplaceholder.placeholder.FichaPlaceholder;

public class PapiReloadListener implements Listener {

    @EventHandler(priority = EventPriority.MONITOR)
    public void onExpansionsLoaded(ExpansionsLoadedEvent event) {
        FichaCustomPlaceholder.getInstance().reloadPlaceholders();
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onExpansionUnregister(ExpansionUnregisterEvent event) {
        if (!(event.getExpansion() instanceof FichaPlaceholder)) return;

        FichaCustomPlaceholder plugin = FichaCustomPlaceholder.getInstance();
        plugin.getServer().getScheduler().runTask(plugin, plugin::reloadPlaceholders);
    }
}

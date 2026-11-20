package ua.fichadev.fichacustomplaceholder;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.java.JavaPlugin;
import ua.fichadev.fichacustomplaceholder.listener.ChatListener;
import ua.fichadev.fichacustomplaceholder.listener.KickListener;
import ua.fichadev.fichacustomplaceholder.listener.OutgoingPacketListener;
import ua.fichadev.fichacustomplaceholder.listener.PapiReloadListener;
import ua.fichadev.fichacustomplaceholder.placeholder.FichaPlaceholder;

public final class FichaCustomPlaceholder extends JavaPlugin {
    private static FichaCustomPlaceholder instance;
    private FichaPlaceholder expansion;

    public void onEnable() {
        instance = this;
        this.saveDefaultConfig();

        this.expansion = new FichaPlaceholder();
        this.expansion.register();

        getServer().getPluginManager().registerEvents(new ChatListener(), this);
        getServer().getPluginManager().registerEvents(new PapiReloadListener(), this);
        getServer().getPluginManager().registerEvents(new KickListener(), this);

        if (getServer().getPluginManager().getPlugin("packetevents") != null) {
            try {
                OutgoingPacketListener.register();
                getLogger().info("Hooked into PacketEvents for outgoing chat, title, action bar and kick placeholder parsing.");
            } catch (Throwable t) {
                getLogger().warning("Failed to register PacketEvents chat listener: " + t.getMessage());
            }
        } else {
            getLogger().warning("PacketEvents not found — only kick/ban messages will have placeholders parsed, chat and titles from other plugins will NOT.");
        }
    }

    public void onDisable() {
        if (this.expansion != null && this.expansion.isRegistered()) {
            this.expansion.unregister();
        }
        this.expansion = null;
        instance = null;
    }

    public void reloadPlaceholders() {
        this.reloadConfig();

        if (this.expansion == null) {
            this.expansion = new FichaPlaceholder();
        }
        if (!this.expansion.isRegistered()) {
            this.expansion.register();
        }
    }

    public static FichaCustomPlaceholder getInstance() {
        return instance;
    }

    public static ConfigurationSection getPlaceholders() {
        FichaCustomPlaceholder plugin = instance;
        if (plugin == null) return null;
        return plugin.getConfig().getConfigurationSection("placeholders");
    }
}

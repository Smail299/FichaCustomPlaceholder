package ua.fichadev.fichacustomplaceholder.placeholder;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import ua.fichadev.fichacustomplaceholder.FichaCustomPlaceholder;
import ua.fichadev.fichacustomplaceholder.utils.ColorUtils;

public class FichaPlaceholder extends PlaceholderExpansion {

    @NotNull
    public String getIdentifier() {
        return "fichaplaceholder";
    }

    @NotNull
    public String getAuthor() {
        return "FichaDev";
    }

    @NotNull
    public String getVersion() {
        return FichaCustomPlaceholder.getInstance().getDescription().getVersion();
    }

    public boolean persist() {
        return true;
    }

    public boolean canRegister() {
        return true;
    }

    @Nullable
    public String onPlaceholderRequest(Player player, @NotNull String params) {
        if (params == null || params.isEmpty()) return null;

        ConfigurationSection placeholders = FichaCustomPlaceholder.getPlaceholders();
        if (placeholders == null) return null;

        String value = placeholders.getString(params);
        if (value == null) {
            value = placeholders.getString(params.toLowerCase());
        }
        if (value == null) return null;

        return ColorUtils.parse(value);
    }
}

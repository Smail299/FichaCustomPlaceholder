package ua.fichadev.fichacustomplaceholder.listener;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketTypeCommon;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.configuration.server.WrapperConfigServerDisconnect;
import com.github.retrooper.packetevents.wrapper.login.server.WrapperLoginServerDisconnect;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerActionBar;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerChatMessage;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerDisconnect;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerDisguisedChat;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSetTitleSubtitle;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSetTitleText;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSystemChatMessage;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerTitle;
import java.util.logging.Level;
import java.util.regex.Pattern;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextReplacementConfig;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;
import ua.fichadev.fichacustomplaceholder.FichaCustomPlaceholder;
import ua.fichadev.fichacustomplaceholder.utils.PlaceholderUtils;

public class OutgoingPacketListener extends PacketListenerAbstract {

    private static final Pattern PLACEHOLDER = Pattern.compile("%[^%\\s]+%");
    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacySection();

    private boolean errorLogged;

    public OutgoingPacketListener() {
        super(PacketListenerPriority.HIGH);
    }

    public static void register() {
        PacketEvents.getAPI().getEventManager().registerListener(new OutgoingPacketListener());
    }

    @Override
    public void onPacketSend(PacketSendEvent event) {
        PacketTypeCommon type = event.getPacketType();
        try {
            Object rawPlayer = event.getPlayer();
            Player player = rawPlayer instanceof Player ? (Player) rawPlayer : null;

            if (type == PacketType.Play.Server.CHAT_MESSAGE) {
                WrapperPlayServerChatMessage wrapper = new WrapperPlayServerChatMessage(event);
                Component msg = wrapper.getMessage().getChatContent();
                Component replaced = process(msg, player);
                if (replaced != msg) {
                    wrapper.getMessage().setChatContent(replaced);
                    event.markForReEncode(true);
                }
            } else if (type == PacketType.Play.Server.SYSTEM_CHAT_MESSAGE) {
                WrapperPlayServerSystemChatMessage wrapper = new WrapperPlayServerSystemChatMessage(event);
                Component msg = wrapper.getMessage();
                Component replaced = process(msg, player);
                if (replaced != msg) {
                    wrapper.setMessage(replaced);
                    event.markForReEncode(true);
                }
            } else if (type == PacketType.Play.Server.DISGUISED_CHAT) {
                WrapperPlayServerDisguisedChat wrapper = new WrapperPlayServerDisguisedChat(event);
                Component msg = wrapper.getMessage();
                Component replaced = process(msg, player);
                if (replaced != msg) {
                    wrapper.setMessage(replaced);
                    event.markForReEncode(true);
                }
            } else if (type == PacketType.Play.Server.DISCONNECT) {
                WrapperPlayServerDisconnect wrapper = new WrapperPlayServerDisconnect(event);
                Component msg = wrapper.getReason();
                Component replaced = process(msg, player);
                if (replaced != msg) {
                    wrapper.setReason(replaced);
                    event.markForReEncode(true);
                }
            } else if (type == PacketType.Login.Server.DISCONNECT) {
                WrapperLoginServerDisconnect wrapper = new WrapperLoginServerDisconnect(event);
                Component msg = wrapper.getReason();
                Component replaced = process(msg, player);
                if (replaced != msg) {
                    wrapper.setReason(replaced);
                    event.markForReEncode(true);
                }
            } else if (type == PacketType.Configuration.Server.DISCONNECT) {
                WrapperConfigServerDisconnect wrapper = new WrapperConfigServerDisconnect(event);
                Component msg = wrapper.getReason();
                Component replaced = process(msg, player);
                if (replaced != msg) {
                    wrapper.setReason(replaced);
                    event.markForReEncode(true);
                }
            } else if (type == PacketType.Play.Server.SET_TITLE_TEXT) {
                WrapperPlayServerSetTitleText wrapper = new WrapperPlayServerSetTitleText(event);
                Component msg = wrapper.getTitle();
                Component replaced = process(msg, player);
                if (replaced != msg) {
                    wrapper.setTitle(replaced);
                    event.markForReEncode(true);
                }
            } else if (type == PacketType.Play.Server.SET_TITLE_SUBTITLE) {
                WrapperPlayServerSetTitleSubtitle wrapper = new WrapperPlayServerSetTitleSubtitle(event);
                Component msg = wrapper.getSubtitle();
                Component replaced = process(msg, player);
                if (replaced != msg) {
                    wrapper.setSubtitle(replaced);
                    event.markForReEncode(true);
                }
            } else if (type == PacketType.Play.Server.ACTION_BAR) {
                WrapperPlayServerActionBar wrapper = new WrapperPlayServerActionBar(event);
                Component msg = wrapper.getActionBarText();
                Component replaced = process(msg, player);
                if (replaced != msg) {
                    wrapper.setActionBarText(replaced);
                    event.markForReEncode(true);
                }
            } else if (type == PacketType.Play.Server.TITLE) {
                WrapperPlayServerTitle wrapper = new WrapperPlayServerTitle(event);
                boolean changed = false;

                Component title = wrapper.getTitle();
                Component newTitle = process(title, player);
                if (newTitle != title) {
                    wrapper.setTitle(newTitle);
                    changed = true;
                }

                Component subtitle = wrapper.getSubtitle();
                Component newSubtitle = process(subtitle, player);
                if (newSubtitle != subtitle) {
                    wrapper.setSubtitle(newSubtitle);
                    changed = true;
                }

                Component actionBar = wrapper.getActionBar();
                Component newActionBar = process(actionBar, player);
                if (newActionBar != actionBar) {
                    wrapper.setActionBar(newActionBar);
                    changed = true;
                }

                if (changed) {
                    event.markForReEncode(true);
                }
            }
        } catch (Throwable t) {
            if (!errorLogged) {
                errorLogged = true;
                FichaCustomPlaceholder plugin = FichaCustomPlaceholder.getInstance();
                if (plugin != null) {
                    plugin.getLogger().log(Level.WARNING, "Failed to parse placeholders in packet " + type, t);
                }
            }
        }
    }

    private static Component process(Component component, Player player) {
        if (component == null) return null;

        String legacy = LEGACY.serialize(component);
        if (!PlaceholderUtils.containsPlaceholder(legacy)) return component;

        boolean[] changed = new boolean[1];
        TextReplacementConfig config = TextReplacementConfig.builder()
                .match(PLACEHOLDER)
                .replacement((match, builder) -> {
                    String raw = match.group();
                    String parsed = PlaceholderUtils.apply(player, raw);
                    if (parsed == raw) return builder;
                    changed[0] = true;
                    return LEGACY.deserialize(parsed);
                })
                .build();
        Component replaced = component.replaceText(config);
        if (changed[0]) return replaced;

        String parsed = PlaceholderUtils.apply(player, legacy);
        if (parsed == legacy) return component;
        return LEGACY.deserialize(parsed);
    }
}

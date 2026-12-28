package ua.fichadev.fichacustomplaceholder.listener;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.item.ItemStack;
import com.github.retrooper.packetevents.protocol.nbt.NBTCompound;
import com.github.retrooper.packetevents.protocol.nbt.NBTList;
import com.github.retrooper.packetevents.protocol.nbt.NBTString;
import com.github.retrooper.packetevents.protocol.packettype.PacketTypeCommon;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.util.adventure.AdventureSerializer;
import com.github.retrooper.packetevents.wrapper.PacketWrapper;
import com.github.retrooper.packetevents.wrapper.configuration.server.WrapperConfigServerDisconnect;
import com.github.retrooper.packetevents.wrapper.login.server.WrapperLoginServerDisconnect;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerActionBar;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerChatMessage;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerDisconnect;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerDisguisedChat;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSetSlot;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSetTitleSubtitle;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSetTitleText;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSystemChatMessage;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerTitle;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerWindowItems;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.regex.Pattern;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextReplacementConfig;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import ua.fichadev.fichacustomplaceholder.FichaCustomPlaceholder;
import ua.fichadev.fichacustomplaceholder.utils.PlaceholderUtils;

public class OutgoingPacketListener extends PacketListenerAbstract {

    private static final Pattern PLACEHOLDER = Pattern.compile("%[^%\\s]+%");
    private static final String ITEM_PREFIX = "%fichaplaceholder_";
    private static final Pattern ITEM_PLACEHOLDER = Pattern.compile("%fichaplaceholder_[^%\\s\"]+%");
    private static final Pattern URL_SCHEME = Pattern.compile("^[a-zA-Z][a-zA-Z0-9+.-]*://.*");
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
        PacketWrapper<?> previousWrapper = event.getLastUsedWrapper();
        boolean reEncode = false;
        try {
            Object rawPlayer = event.getPlayer();
            Player player = rawPlayer instanceof Player ? (Player) rawPlayer : null;

            if (type == PacketType.Play.Server.CHAT_MESSAGE) {
                WrapperPlayServerChatMessage wrapper = new WrapperPlayServerChatMessage(event);
                Component msg = wrapper.getMessage().getChatContent();
                Component replaced = process(msg, player);
                if (replaced != msg && isSerializable(replaced, wrapper)) {
                    wrapper.getMessage().setChatContent(replaced);
                    event.markForReEncode(true);
                    reEncode = true;
                }
            } else if (type == PacketType.Play.Server.SYSTEM_CHAT_MESSAGE) {
                WrapperPlayServerSystemChatMessage wrapper = new WrapperPlayServerSystemChatMessage(event);
                Component msg = wrapper.getMessage();
                Component replaced = process(msg, player);
                if (replaced != msg && isSerializable(replaced, wrapper)) {
                    wrapper.setMessage(replaced);
                    event.markForReEncode(true);
                    reEncode = true;
                }
            } else if (type == PacketType.Play.Server.DISGUISED_CHAT) {
                WrapperPlayServerDisguisedChat wrapper = new WrapperPlayServerDisguisedChat(event);
                Component msg = wrapper.getMessage();
                Component replaced = process(msg, player);
                if (replaced != msg && isSerializable(replaced, wrapper)) {
                    wrapper.setMessage(replaced);
                    event.markForReEncode(true);
                    reEncode = true;
                }
            } else if (type == PacketType.Play.Server.DISCONNECT) {
                WrapperPlayServerDisconnect wrapper = new WrapperPlayServerDisconnect(event);
                Component msg = wrapper.getReason();
                Component replaced = process(msg, player);
                if (replaced != msg) {
                    wrapper.setReason(replaced);
                    event.markForReEncode(true);
                    reEncode = true;
                }
            } else if (type == PacketType.Login.Server.DISCONNECT) {
                WrapperLoginServerDisconnect wrapper = new WrapperLoginServerDisconnect(event);
                Component msg = wrapper.getReason();
                Component replaced = process(msg, player);
                if (replaced != msg) {
                    wrapper.setReason(replaced);
                    event.markForReEncode(true);
                    reEncode = true;
                }
            } else if (type == PacketType.Configuration.Server.DISCONNECT) {
                WrapperConfigServerDisconnect wrapper = new WrapperConfigServerDisconnect(event);
                Component msg = wrapper.getReason();
                Component replaced = process(msg, player);
                if (replaced != msg) {
                    wrapper.setReason(replaced);
                    event.markForReEncode(true);
                    reEncode = true;
                }
            } else if (type == PacketType.Play.Server.SET_TITLE_TEXT) {
                WrapperPlayServerSetTitleText wrapper = new WrapperPlayServerSetTitleText(event);
                Component msg = wrapper.getTitle();
                Component replaced = process(msg, player);
                if (replaced != msg) {
                    wrapper.setTitle(replaced);
                    event.markForReEncode(true);
                    reEncode = true;
                }
            } else if (type == PacketType.Play.Server.SET_TITLE_SUBTITLE) {
                WrapperPlayServerSetTitleSubtitle wrapper = new WrapperPlayServerSetTitleSubtitle(event);
                Component msg = wrapper.getSubtitle();
                Component replaced = process(msg, player);
                if (replaced != msg) {
                    wrapper.setSubtitle(replaced);
                    event.markForReEncode(true);
                    reEncode = true;
                }
            } else if (type == PacketType.Play.Server.ACTION_BAR) {
                WrapperPlayServerActionBar wrapper = new WrapperPlayServerActionBar(event);
                Component msg = wrapper.getActionBarText();
                Component replaced = process(msg, player);
                if (replaced != msg) {
                    wrapper.setActionBarText(replaced);
                    event.markForReEncode(true);
                    reEncode = true;
                }
            } else if (type == PacketType.Play.Server.SET_SLOT) {
                WrapperPlayServerSetSlot wrapper = new WrapperPlayServerSetSlot(event);
                ItemStack item = wrapper.getItem();
                if (processItem(item, player, wrapper)) {
                    wrapper.setItem(item);
                    event.markForReEncode(true);
                    reEncode = true;
                }
            } else if (type == PacketType.Play.Server.WINDOW_ITEMS) {
                WrapperPlayServerWindowItems wrapper = new WrapperPlayServerWindowItems(event);
                boolean changed = false;
                List<ItemStack> items = wrapper.getItems();
                for (ItemStack item : items) {
                    if (processItem(item, player, wrapper)) changed = true;
                }
                Optional<ItemStack> carried = wrapper.getCarriedItem();
                if (carried.isPresent() && processItem(carried.get(), player, wrapper)) {
                    wrapper.setCarriedItem(carried.get());
                    changed = true;
                }
                if (changed) {
                    wrapper.setItems(items);
                    event.markForReEncode(true);
                    reEncode = true;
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
                    reEncode = true;
                }
            }
        } catch (Throwable t) {
            reEncode = false;
            if (!errorLogged) {
                errorLogged = true;
                FichaCustomPlaceholder plugin = FichaCustomPlaceholder.getInstance();
                if (plugin != null) {
                    plugin.getLogger().log(Level.WARNING, "Failed to parse placeholders in packet " + type, t);
                }
            }
        } finally {
            if (!reEncode) {
                event.setLastUsedWrapper(previousWrapper);
            }
        }
    }

    private static boolean isSerializable(Component component, PacketWrapper<?> wrapper) {
        try {
            AdventureSerializer.serializer(wrapper).asJson(component);
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }

    private static Component process(Component component, Player player) {
        if (component == null) return null;
        Component withEvents = processEvents(component, player);
        return processText(withEvents, player);
    }

    private static Component processText(Component component, Player player) {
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

    private static boolean processItem(ItemStack item, Player player, PacketWrapper<?> wrapper) {
        if (item == null || item.isEmpty()) return false;
        NBTCompound nbt = item.getNBT();
        if (nbt == null) return false;
        NBTCompound display = nbt.getCompoundTagOrNull("display");
        if (display == null) return false;

        boolean changed = false;
        NBTString name = display.getStringTagOrNull("Name");
        if (name != null) {
            String json = processItemJson(name.getValue(), player, wrapper);
            if (json != null) {
                display.setTag("Name", new NBTString(json));
                changed = true;
            }
        }

        NBTList<NBTString> lore = display.getStringListTagOrNull("Lore");
        if (lore != null) {
            for (int i = 0; i < lore.size(); i++) {
                String json = processItemJson(lore.getTag(i).getValue(), player, wrapper);
                if (json != null) {
                    lore.setTag(i, new NBTString(json));
                    changed = true;
                }
            }
        }
        return changed;
    }

    private static String processItemJson(String json, Player player, PacketWrapper<?> wrapper) {
        if (json == null || !json.contains(ITEM_PREFIX)) return null;
        AdventureSerializer serializer = AdventureSerializer.serializer(wrapper);
        Component component;
        try {
            component = serializer.fromJson(json);
        } catch (RuntimeException e) {
            return null;
        }
        boolean[] changed = new boolean[1];
        TextReplacementConfig config = TextReplacementConfig.builder()
                .match(ITEM_PLACEHOLDER)
                .replacement((match, builder) -> {
                    String raw = match.group();
                    String parsed = PlaceholderUtils.apply(player, raw);
                    if (parsed == raw) return builder;
                    changed[0] = true;
                    return LEGACY.deserialize(parsed);
                })
                .build();
        Component replaced = component.replaceText(config);
        if (!changed[0]) return null;
        return serializer.asJson(replaced);
    }

    private static Component processEvents(Component component, Player player) {
        Component result = component;

        ClickEvent click = component.clickEvent();
        if (click != null) {
            String value = click.value();
            String parsed = PlaceholderUtils.apply(player, value);
            if (parsed != value) {
                String clean = ChatColor.stripColor(parsed).trim();
                if (click.action() == ClickEvent.Action.OPEN_URL && !URL_SCHEME.matcher(clean).matches()) {
                    clean = "https://" + clean;
                }
                result = result.clickEvent(ClickEvent.clickEvent(click.action(), clean));
            }
        }

        HoverEvent<?> hover = component.hoverEvent();
        if (hover != null && hover.action() == HoverEvent.Action.SHOW_TEXT) {
            Component text = (Component) hover.value();
            Component parsed = process(text, player);
            if (parsed != text) {
                result = result.hoverEvent(HoverEvent.showText(parsed));
            }
        }

        List<Component> children = component.children();
        List<Component> updated = null;
        for (int i = 0; i < children.size(); i++) {
            Component child = children.get(i);
            Component parsed = processEvents(child, player);
            if (parsed != child) {
                if (updated == null) updated = new ArrayList<>(children);
                updated.set(i, parsed);
            }
        }
        if (updated != null) {
            result = result.children(updated);
        }
        return result;
    }
}

package net.mathias.vulcanoTrade;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import java.util.*;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;

public class TradeManager {

    private final VulcanoTradePlugin plugin;

    private final Map<UUID, TradeSession> sessions = new HashMap<>();
    private final Map<UUID, TradeRequest> requestsByTarget = new HashMap<>();

    public TradeManager(VulcanoTradePlugin plugin) {
        this.plugin = plugin;
    }

    public boolean hasActiveTrade(UUID uuid) {
        return sessions.containsKey(uuid);
    }

    public TradeSession getSession(UUID uuid) {
        return sessions.get(uuid);
    }

    void registerSession(TradeSession session) {
        sessions.put(session.getP1(), session);
        sessions.put(session.getP2(), session);
    }

    void removeSession(TradeSession session) {
        sessions.remove(session.getP1());
        sessions.remove(session.getP2());
    }

    public boolean hasPendingRequestFrom(UUID requester) {
        for (TradeRequest req : requestsByTarget.values()) {
            if (req.getRequester().equals(requester)) return true;
        }
        return false;
    }

    public TradeRequest getRequest(UUID target, UUID requester) {
        TradeRequest req = requestsByTarget.get(target);
        if (req == null) return null;
        if (!req.getRequester().equals(requester)) return null;
        return req;
    }

    public void sendRequest(Player from, Player to) {
        UUID fromId = from.getUniqueId();
        UUID toId = to.getUniqueId();

        if (hasActiveTrade(fromId) || hasActiveTrade(toId)) {
            from.sendMessage(VulcanoTradePlugin.PREFIX + "§cEiner von euch ist bereits im Handel.");
            return;
        }

        if (hasPendingRequestFrom(fromId)) {
            from.sendMessage(VulcanoTradePlugin.PREFIX + "§cDu hast bereits eine Handelsanfrage offen.");
            return;
        }

        TradeRequest existing = requestsByTarget.get(toId);
        if (existing != null) {
            from.sendMessage(VulcanoTradePlugin.PREFIX + "§cDieser Spieler hat bereits eine offene Anfrage.");
            return;
        }

        TradeRequest req = new TradeRequest(fromId, toId, System.currentTimeMillis());
        requestsByTarget.put(toId, req);

        from.sendMessage(VulcanoTradePlugin.PREFIX + "§aHandelsanfrage an §f" + to.getName() + " §agesendet.");
        to.sendMessage(VulcanoTradePlugin.PREFIX + "§e" + from.getName() + " §7möchte mit dir handeln.");

        sendClickableTradeLine(from, to);
    }

    private void sendClickableTradeLine(Player from, Player to) {
        String fromName = from.getName();

        TextComponent root = new TextComponent("");

        BaseComponent[] prefixPart = TextComponent.fromLegacyText(
                VulcanoTradePlugin.PREFIX + "§7Benutze "
        );
        for (BaseComponent c : prefixPart) {
            root.addExtra(c);
        }

        TextComponent accept = new TextComponent("§a[ACCEPT]");
        accept.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/trade accept " + fromName));
        accept.setHoverEvent(new HoverEvent(
                HoverEvent.Action.SHOW_TEXT,
                new ComponentBuilder("§7Klicke, um den Handel §aanzunehmen§7.").create()
        ));

        TextComponent space = new TextComponent(" ");

        TextComponent deny = new TextComponent("§c[DENY]");
        deny.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/trade deny " + fromName));
        deny.setHoverEvent(new HoverEvent(
                HoverEvent.Action.SHOW_TEXT,
                new ComponentBuilder("§7Klicke, um den Handel §cabzulehnen§7.").create()
        ));

        root.addExtra(accept);
        root.addExtra(space);
        root.addExtra(deny);

        to.spigot().sendMessage(root);
    }

    public void acceptRequest(Player target, Player requester) {
        TradeRequest req = getRequest(target.getUniqueId(), requester.getUniqueId());
        if (req == null) {
            target.sendMessage(VulcanoTradePlugin.PREFIX + "§cKeine passende Handelsanfrage von §f" + requester.getName() + "§c gefunden.");
            return;
        }

        requestsByTarget.remove(target.getUniqueId());

        TradeSession session = new TradeSession(this, requester.getUniqueId(), target.getUniqueId());
        registerSession(session);
        session.openOfferInventory();

        requester.sendMessage(VulcanoTradePlugin.PREFIX + "§a" + target.getName() + " §7hat deine Handelsanfrage §aakzeptiert§7.");
        target.sendMessage(VulcanoTradePlugin.PREFIX + "§aHandel mit §f" + requester.getName() + " §7gestartet.");
    }

    public void denyRequest(Player target, Player requester) {
        TradeRequest req = getRequest(target.getUniqueId(), requester.getUniqueId());
        if (req == null) {
            target.sendMessage(VulcanoTradePlugin.PREFIX + "§cKeine passende Handelsanfrage von §f" + requester.getName() + "§c gefunden.");
            return;
        }

        requestsByTarget.remove(target.getUniqueId());

        target.sendMessage(VulcanoTradePlugin.PREFIX + "§cDu hast die Handelsanfrage von §f" + requester.getName() + " §cabgelehnt.");
        requester.sendMessage(VulcanoTradePlugin.PREFIX + "§c" + target.getName() + " §7hat deine Handelsanfrage abgelehnt.");
    }

    public void cancelAll(String reason) {
        Set<TradeSession> allSessions = new HashSet<>(sessions.values());
        for (TradeSession s : allSessions) {
            s.cancel(reason);
        }
        sessions.clear();
        requestsByTarget.clear();
    }

    public void cleanupOffline(Player player) {
        UUID id = player.getUniqueId();
        TradeSession s = sessions.get(id);
        if (s != null) {
            s.cancel("Spieler offline.");
        }

        requestsByTarget.entrySet().removeIf(e -> {
            TradeRequest req = e.getValue();
            return req.getRequester().equals(id) || req.getTarget().equals(id);
        });
    }
}

package net.mathias.vulcanoTrade;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class TradeCommand implements CommandExecutor, TabCompleter {

    private final VulcanoTradePlugin pl;
    private final TradeManager manager;

    public TradeCommand(VulcanoTradePlugin pl, TradeManager manager) {
        this.pl = pl;
        this.manager = manager;
    }

    @Override
    public boolean onCommand(CommandSender s, Command cmd, String label, String[] a) {
        if (!(s instanceof Player p)) {
            s.sendMessage("Nur Spieler.");
            return true;
        }

        if (a.length == 0) {
            p.sendMessage(VulcanoTradePlugin.PREFIX + "§7Usage: §e/trade <spieler|accept|deny>");
            return true;
        }

        String sub = a[0].toLowerCase();

        if (sub.equals("accept") || sub.equals("deny")) {
            if (a.length < 2) {
                p.sendMessage(VulcanoTradePlugin.PREFIX + "§7Usage: §e/trade " + sub + " <spieler>");
                return true;
            }

            Player other = Bukkit.getPlayerExact(a[1]);
            if (other == null) {
                p.sendMessage(VulcanoTradePlugin.PREFIX + "§cSpieler nicht online.");
                return true;
            }

            if (sub.equals("accept")) {
                manager.acceptRequest(p, other);
            } else {
                manager.denyRequest(p, other);
            }
            return true;
        }

        Player target = Bukkit.getPlayerExact(a[0]);
        if (target == null) {
            p.sendMessage(VulcanoTradePlugin.PREFIX + "§cSpieler nicht online.");
            return true;
        }
        if (target.getUniqueId().equals(p.getUniqueId())) {
            p.sendMessage(VulcanoTradePlugin.PREFIX + "§cDu kannst nicht mit dir selbst handeln.");
            return true;
        }

        manager.sendRequest(p, target);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender s, Command cmd, String alias, String[] a) {
        List<String> list = new ArrayList<>();

        if (a.length == 1) {
            list.add("accept");
            list.add("deny");
            for (Player p : Bukkit.getOnlinePlayers()) {
                list.add(p.getName());
            }
            return filter(list, a[0]);
        }

        if (a.length == 2 && (a[0].equalsIgnoreCase("accept") || a[0].equalsIgnoreCase("deny"))) {
            for (Player p : Bukkit.getOnlinePlayers()) {
                list.add(p.getName());
            }
            return filter(list, a[1]);
        }

        return list;
    }

    private List<String> filter(List<String> input, String prefix) {
        String low = prefix.toLowerCase();
        List<String> out = new ArrayList<>();
        for (String s : input) {
            if (s.toLowerCase().startsWith(low)) out.add(s);
        }
        return out;
    }
}

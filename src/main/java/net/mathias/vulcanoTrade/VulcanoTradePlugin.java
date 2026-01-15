package net.mathias.vulcanoTrade;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class VulcanoTradePlugin extends JavaPlugin {

    public static final String PREFIX = "§7[§6§lVulcano§f§lSMP§7] §r";
    private static VulcanoTradePlugin instance;

    private TradeManager tradeManager;

    public static VulcanoTradePlugin getInstance() {
        return instance;
    }

    @Override
    public void onEnable() {
        instance = this;

        this.tradeManager = new TradeManager(this);

        TradeCommand cmd = new TradeCommand(this, tradeManager);
        if (getCommand("trade") != null) {
            getCommand("trade").setExecutor(cmd);
            getCommand("trade").setTabCompleter(cmd);
        }

        Bukkit.getPluginManager().registerEvents(new TradeListener(tradeManager), this);

        getLogger().info("VulcanoTrade enabled.");
    }

    @Override
    public void onDisable() {
        if (tradeManager != null) {
            tradeManager.cancelAll("Server stoppt, Handel abgebrochen.");
        }
        getLogger().info("VulcanoTrade disabled.");
    }

    public TradeManager getTradeManager() {
        return tradeManager;
    }
}

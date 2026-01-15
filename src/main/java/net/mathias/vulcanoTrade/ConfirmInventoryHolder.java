package net.mathias.vulcanoTrade;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public class ConfirmInventoryHolder implements InventoryHolder {

    private final TradeSession session;

    public ConfirmInventoryHolder(TradeSession session) {
        this.session = session;
    }

    public TradeSession getSession() {
        return session;
    }

    @Override
    public Inventory getInventory() {
        return null;
    }
}

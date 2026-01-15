package net.mathias.vulcanoTrade;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public class OfferInventoryHolder implements InventoryHolder {

    private final TradeSession session;

    public OfferInventoryHolder(TradeSession session) {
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

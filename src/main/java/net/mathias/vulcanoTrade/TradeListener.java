package net.mathias.vulcanoTrade;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;

public class TradeListener implements Listener {

    private final TradeManager manager;

    public TradeListener(TradeManager manager) {
        this.manager = manager;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        manager.cleanupOffline(e.getPlayer());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player p)) return;

        Inventory top = e.getView().getTopInventory();
        if (top == null) return;

        if (!(top.getHolder() instanceof OfferInventoryHolder || top.getHolder() instanceof ConfirmInventoryHolder)) {
            return;
        }

        TradeSession session;
        boolean isOffer;

        if (top.getHolder() instanceof OfferInventoryHolder oh) {
            session = oh.getSession();
            isOffer = true;
        } else {
            ConfirmInventoryHolder ch = (ConfirmInventoryHolder) top.getHolder();
            session = ch.getSession();
            isOffer = false;
        }

        if (session == null || session.isFinished()) {
            e.setCancelled(true);
            return;
        }

        if (e.getAction() == InventoryAction.MOVE_TO_OTHER_INVENTORY
                || e.getAction() == InventoryAction.HOTBAR_SWAP
                || e.getAction() == InventoryAction.COLLECT_TO_CURSOR) {
            e.setCancelled(true);
            return;
        }

        int raw = e.getRawSlot();
        if (raw < 0) return;

        int topSize = top.getSize();
        if (raw >= topSize) {
            if (e.isShiftClick()) {
                e.setCancelled(true);
            }
            return;
        }

        int slot = e.getSlot();

        if (isOffer) {
            if (session.isBorderSlot(slot)) {
                e.setCancelled(true);
                session.handleOfferButtonClick(p, slot);
                return;
            }

            if (!session.isOwnOfferSlot(p, slot)) {
                e.setCancelled(true);
                return;
            }

            InventoryAction action = e.getAction();
            if (action == InventoryAction.DROP_ALL_CURSOR
                    || action == InventoryAction.DROP_ONE_CURSOR
                    || action == InventoryAction.DROP_ALL_SLOT
                    || action == InventoryAction.DROP_ONE_SLOT) {
                e.setCancelled(true);
                return;
            }

            session.onOfferInventoryChanged(p);
            return;
        }

        e.setCancelled(true);
        session.handleConfirmButtonClick(p, slot);
    }

    @EventHandler
    public void onClose(InventoryCloseEvent e) {
        Inventory top = e.getView().getTopInventory();
        if (top == null) return;

        if (!(top.getHolder() instanceof OfferInventoryHolder || top.getHolder() instanceof ConfirmInventoryHolder)) {
            return;
        }

        Player p = (Player) e.getPlayer();

        TradeSession session;
        if (top.getHolder() instanceof OfferInventoryHolder oh) {
            session = oh.getSession();
        } else {
            ConfirmInventoryHolder ch = (ConfirmInventoryHolder) top.getHolder();
            session = ch.getSession();
        }

        if (session == null || session.isFinished()) return;

        session.handleInventoryClose(p);
    }
}

package net.mathias.vulcanoTrade;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

public class TradeSession {

    private final TradeManager manager;
    private final UUID p1;
    private final UUID p2;

    private final Inventory offerInventory;
    private Inventory confirmInventory;

    private boolean transitioning = false;
    private boolean p1Ready = false;
    private boolean p2Ready = false;
    private boolean p1Confirmed = false;
    private boolean p2Confirmed = false;
    private boolean finished = false;

    public TradeSession(TradeManager manager, UUID p1, UUID p2) {
        this.manager = manager;
        this.p1 = p1;
        this.p2 = p2;

        String title = "§8Handel: §f" + getName(p1) + " §7⇄ §f" + getName(p2);
        this.offerInventory = Bukkit.createInventory(new OfferInventoryHolder(this), 54, title);
        setupOfferLayout();
    }

    public UUID getP1() {
        return p1;
    }

    public UUID getP2() {
        return p2;
    }

    private String getName(UUID uuid) {
        Player p = Bukkit.getPlayer(uuid);
        return p != null ? p.getName() : "Unbekannt";
    }

    private ItemStack createPane() {
        ItemStack is = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta im = is.getItemMeta();
        im.setDisplayName(" ");
        is.setItemMeta(im);
        return is;
    }

    private ItemStack createDye(Material mat, String name, List<String> lore) {
        ItemStack is = new ItemStack(mat);
        ItemMeta im = is.getItemMeta();
        im.setDisplayName(name);
        if (lore != null && !lore.isEmpty()) {
            im.setLore(lore);
        }
        is.setItemMeta(im);
        return is;
    }

    private void setupOfferLayout() {
        ItemStack pane = createPane();

        for (int slot = 0; slot < 54; slot++) {
            int row = slot / 9;
            int col = slot % 9;

            if (row == 0 || row == 5 || col == 0 || col == 8 || col == 4) {
                offerInventory.setItem(slot, pane);
            }
        }

        updateOfferButtons();
    }

    public void openOfferInventory() {
        Player a = Bukkit.getPlayer(p1);
        Player b = Bukkit.getPlayer(p2);
        if (a != null) a.openInventory(offerInventory);
        if (b != null) b.openInventory(offerInventory);
    }

    public boolean isOfferInventory(Inventory inv) {
        return inv == offerInventory;
    }

    public boolean isConfirmInventory(Inventory inv) {
        return inv == confirmInventory;
    }

    private boolean isP1OfferSlot(int slot) {
        int row = slot / 9;
        int col = slot % 9;
        return row >= 1 && row <= 4 && col >= 1 && col <= 3;
    }

    private boolean isP2OfferSlot(int slot) {
        int row = slot / 9;
        int col = slot % 9;
        return row >= 1 && row <= 4 && col >= 5 && col <= 7;
    }

    public boolean isOwnOfferSlot(Player p, int slot) {
        if (p.getUniqueId().equals(p1)) return isP1OfferSlot(slot);
        if (p.getUniqueId().equals(p2)) return isP2OfferSlot(slot);
        return false;
    }

    public boolean isBorderSlot(int slot) {
        int row = slot / 9;
        int col = slot % 9;
        return row == 0 || row == 5 || col == 0 || col == 8 || col == 4;
    }

    private int readySlotP1() {
        return 5 * 9 + 1;
    }

    private int cancelSlotP1() {
        return 5 * 9 + 2;
    }

    private int readySlotP2() {
        return 5 * 9 + 7;
    }

    private int cancelSlotP2() {
        return 5 * 9 + 6;
    }

    private void updateOfferButtons() {
        List<String> loreReady = Arrays.asList("§7Wenn du bereit bist,", "§7klicke §aBestätigen§7.");
        List<String> loreCancel = Collections.singletonList("§7Handel abbrechen.");

        offerInventory.setItem(readySlotP1(), createDye(
                p1Ready ? Material.LIME_DYE : Material.GREEN_DYE,
                p1Ready ? "§aBereit" : "§aBestätigen",
                loreReady
        ));

        offerInventory.setItem(cancelSlotP1(), createDye(
                Material.RED_DYE,
                "§cAbbrechen",
                loreCancel
        ));

        offerInventory.setItem(readySlotP2(), createDye(
                p2Ready ? Material.LIME_DYE : Material.GREEN_DYE,
                p2Ready ? "§aBereit" : "§aBestätigen",
                loreReady
        ));

        offerInventory.setItem(cancelSlotP2(), createDye(
                Material.RED_DYE,
                "§cAbbrechen",
                loreCancel
        ));
    }

    public void handleOfferButtonClick(Player p, int slot) {
        if (finished) return;

        UUID id = p.getUniqueId();

        if (slot == readySlotP1() && id.equals(p1)) {
            p1Ready = !p1Ready;
            updateOfferButtons();
            sendBoth("§7" + p.getName() + " ist " + (p1Ready ? "§abereit" : "§cnicht mehr bereit") + "§7.");
            checkBothReady();
            return;
        }

        if (slot == readySlotP2() && id.equals(p2)) {
            p2Ready = !p2Ready;
            updateOfferButtons();
            sendBoth("§7" + p.getName() + " ist " + (p2Ready ? "§abereit" : "§cnicht mehr bereit") + "§7.");
            checkBothReady();
            return;
        }

        if (slot == cancelSlotP1() && id.equals(p1)) {
            cancel("§c" + p.getName() + " hat den Handel abgebrochen.");
            return;
        }

        if (slot == cancelSlotP2() && id.equals(p2)) {
            cancel("§c" + p.getName() + " hat den Handel abgebrochen.");
        }
    }

    public void onOfferInventoryChanged(Player p) {
        if (finished) return;
        if (p.getUniqueId().equals(p1) && p1Ready) {
            p1Ready = false;
            updateOfferButtons();
        }
        if (p.getUniqueId().equals(p2) && p2Ready) {
            p2Ready = false;
            updateOfferButtons();
        }
    }

    private void checkBothReady() {
        if (p1Ready && p2Ready) {
            openConfirmInventory();
        }
    }

    public void openConfirmInventory() {
        if (finished) return;

        transitioning = true;
        Bukkit.getScheduler().runTaskLater(VulcanoTradePlugin.getInstance(), () -> {
            transitioning = false;
        }, 5L);

        String title = "§8Bestätigen: §f" + getName(p1) + " §7⇄ §f" + getName(p2);
        confirmInventory = Bukkit.createInventory(new ConfirmInventoryHolder(this), 54, title);

        ItemStack pane = createPane();
        for (int slot = 0; slot < 54; slot++) {
            int row = slot / 9;
            int col = slot % 9;
            if (row == 0 || row == 5 || col == 0 || col == 8 || col == 4) {
                confirmInventory.setItem(slot, pane);
            }
        }

        for (int slot = 0; slot < 54; slot++) {
            if (isP1OfferSlot(slot) || isP2OfferSlot(slot)) {
                ItemStack it = offerInventory.getItem(slot);
                if (it != null && it.getType() != Material.AIR) {
                    confirmInventory.setItem(slot, it.clone());
                }
            }
        }

        p1Confirmed = false;
        p2Confirmed = false;
        updateConfirmButtons();

        Player a = Bukkit.getPlayer(p1);
        Player b = Bukkit.getPlayer(p2);
        if (a != null) a.openInventory(confirmInventory);
        if (b != null) b.openInventory(confirmInventory);
    }

    private int confirmSlotP1() {
        return 5 * 9 + 1;
    }

    private int declineSlotP1() {
        return 5 * 9 + 2;
    }

    private int confirmSlotP2() {
        return 5 * 9 + 7;
    }

    private int declineSlotP2() {
        return 5 * 9 + 6;
    }

    private void updateConfirmButtons() {
        if (confirmInventory == null) return;

        List<String> loreConfirm = Arrays.asList(
                "§7Prüfe beide Seiten.",
                "§7Wenn alles passt, §aBestätigen§7."
        );
        List<String> loreDecline = Collections.singletonList("§7Handel abbrechen.");

        confirmInventory.setItem(confirmSlotP1(), createDye(
                p1Confirmed ? Material.LIME_DYE : Material.GREEN_DYE,
                p1Confirmed ? "§aBestätigt" : "§aBestätigen",
                loreConfirm
        ));
        confirmInventory.setItem(declineSlotP1(), createDye(
                Material.RED_DYE, "§cAbbrechen", loreDecline
        ));

        confirmInventory.setItem(confirmSlotP2(), createDye(
                p2Confirmed ? Material.LIME_DYE : Material.GREEN_DYE,
                p2Confirmed ? "§aBestätigt" : "§aBestätigen",
                loreConfirm
        ));
        confirmInventory.setItem(declineSlotP2(), createDye(
                Material.RED_DYE, "§cAbbrechen", loreDecline
        ));
    }

    public void handleConfirmButtonClick(Player p, int slot) {
        if (finished || confirmInventory == null) return;

        UUID id = p.getUniqueId();

        if (slot == confirmSlotP1() && id.equals(p1)) {
            p1Confirmed = !p1Confirmed;
            updateConfirmButtons();
            sendBoth("§7" + p.getName() + " hat " + (p1Confirmed ? "§abestätigt" : "§cseine Bestätigung zurückgezogen") + "§7.");
            checkFinalConfirm();
            return;
        }

        if (slot == confirmSlotP2() && id.equals(p2)) {
            p2Confirmed = !p2Confirmed;
            updateConfirmButtons();
            sendBoth("§7" + p.getName() + " hat " + (p2Confirmed ? "§abestätigt" : "§cseine Bestätigung zurückgezogen") + "§7.");
            checkFinalConfirm();
            return;
        }

        if ((slot == declineSlotP1() && id.equals(p1)) ||
                (slot == declineSlotP2() && id.equals(p2))) {
            cancel("§c" + p.getName() + " hat den Handel abgebrochen.");
        }
    }

    private void checkFinalConfirm() {
        if (!p1Confirmed || !p2Confirmed) return;
        if (finished) return;
        completeTrade();
    }

    private void sendBoth(String msg) {
        Player a = Bukkit.getPlayer(p1);
        Player b = Bukkit.getPlayer(p2);
        if (a != null) a.sendMessage(VulcanoTradePlugin.PREFIX + msg);
        if (b != null) b.sendMessage(VulcanoTradePlugin.PREFIX + msg);
    }

    public void cancel(String reason) {
        if (finished) return;
        finished = true;

        returnAllItems();

        Player a = Bukkit.getPlayer(p1);
        Player b = Bukkit.getPlayer(p2);

        if (a != null) {
            a.sendMessage(VulcanoTradePlugin.PREFIX + reason);
            a.closeInventory();
        }
        if (b != null) {
            b.sendMessage(VulcanoTradePlugin.PREFIX + reason);
            b.closeInventory();
        }

        manager.removeSession(this);
    }

    private void completeTrade() {
        if (finished) return;
        finished = true;

        Player a = Bukkit.getPlayer(p1);
        Player b = Bukkit.getPlayer(p2);

        if (a == null || b == null) {
            returnAllItems();
            manager.removeSession(this);
            return;
        }

        List<ItemStack> fromP1 = new ArrayList<>();
        List<ItemStack> fromP2 = new ArrayList<>();

        for (int slot = 0; slot < offerInventory.getSize(); slot++) {
            ItemStack it = offerInventory.getItem(slot);
            if (it == null || it.getType() == Material.AIR) continue;

            if (isP1OfferSlot(slot)) {
                fromP1.add(it.clone());
            } else if (isP2OfferSlot(slot)) {
                fromP2.add(it.clone());
            }
        }

        for (int slot = 0; slot < offerInventory.getSize(); slot++) {
            if (isP1OfferSlot(slot) || isP2OfferSlot(slot)) {
                offerInventory.setItem(slot, null);
            }
        }

        for (ItemStack it : fromP1) {
            giveOrDrop(b, it);
        }
        for (ItemStack it : fromP2) {
            giveOrDrop(a, it);
        }

        a.sendMessage(VulcanoTradePlugin.PREFIX + "§aHandel erfolgreich abgeschlossen.");
        b.sendMessage(VulcanoTradePlugin.PREFIX + "§aHandel erfolgreich abgeschlossen.");

        if (a.getOpenInventory().getTopInventory().getHolder() instanceof OfferInventoryHolder
                || a.getOpenInventory().getTopInventory().getHolder() instanceof ConfirmInventoryHolder) {
            a.closeInventory();
        }
        if (b.getOpenInventory().getTopInventory().getHolder() instanceof OfferInventoryHolder
                || b.getOpenInventory().getTopInventory().getHolder() instanceof ConfirmInventoryHolder) {
            b.closeInventory();
        }

        manager.removeSession(this);
    }

    private void returnAllItems() {
        Player a = Bukkit.getPlayer(p1);
        Player b = Bukkit.getPlayer(p2);

        for (int slot = 0; slot < offerInventory.getSize(); slot++) {
            ItemStack it = offerInventory.getItem(slot);
            if (it == null || it.getType() == Material.AIR) continue;

            if (isP1OfferSlot(slot) && a != null) {
                giveOrDrop(a, it);
            } else if (isP2OfferSlot(slot) && b != null) {
                giveOrDrop(b, it);
            }
        }

        offerInventory.clear();
    }

    private void giveOrDrop(Player p, ItemStack it) {
        Map<Integer, ItemStack> left = p.getInventory().addItem(it);
        for (ItemStack rest : left.values()) {
            if (rest == null || rest.getType() == Material.AIR) continue;
            p.getWorld().dropItemNaturally(p.getLocation(), rest);
        }
    }

    public void handleInventoryClose(Player who) {
        if (finished || transitioning) return;
        cancel("§c" + who.getName() + " hat das Inventar geschlossen. Handel abgebrochen.");
    }

    public boolean isFinished() {
        return finished;
    }
}

package com.pinjol.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

/**
 * Penanda inventory khusus GUI admin (/pinjol edit), supaya klik di GUI ini
 * tidak ketuker sama GUI pinjam/bayar biasa (PinjolGUIHolder).
 */
public class AdminEditGUIHolder implements InventoryHolder {

    private Inventory inventory;

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }
}

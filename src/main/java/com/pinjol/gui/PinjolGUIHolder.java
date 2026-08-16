package com.pinjol.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

/**
 * Penanda supaya kita tahu inventory yang diklik adalah GUI pinjol,
 * bukan chest/inventory biasa punya player.
 */
public class PinjolGUIHolder implements InventoryHolder {

    private Inventory inventory;

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }
}

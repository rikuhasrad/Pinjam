package com.pinjol.gui;

import com.pinjol.PinjolPlugin;
import com.pinjol.commands.PinjolCommand;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class GUIListener implements Listener {

    private final PinjolPlugin plugin;
    private final PinjolCommand pinjolCommand;

    public GUIListener(PinjolPlugin plugin) {
        this.plugin = plugin;
        this.pinjolCommand = new PinjolCommand(plugin);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof PinjolGUIHolder)) return;

        event.setCancelled(true); // jangan biarkan item diambil dari GUI

        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || !clicked.hasItemMeta()) return;
        Player player = (Player) event.getWhoClicked();

        ItemMeta meta = clicked.getItemMeta();
        if (meta.getLore() == null) return;

        for (String line : meta.getLore()) {
            String stripped = org.bukkit.ChatColor.stripColor(line);

            if (stripped.startsWith("amount:")) {
                // format: amount:1000;days:7
                try {
                    String[] parts = stripped.split(";");
                    int amount = Integer.parseInt(parts[0].split(":")[1]);
                    int days = Integer.parseInt(parts[1].split(":")[1]);
                    pinjolCommand.createLoan(player, amount, days);
                    player.closeInventory();
                } catch (Exception ignored) {
                }
                return;
            }

            if (stripped.startsWith("pay:")) {
                try {
                    long amount = Long.parseLong(stripped.split(":")[1]);
                    pinjolCommand.payLoan(player, amount);
                    player.closeInventory();
                } catch (Exception ignored) {
                }
                return;
            }
        }
    }
}

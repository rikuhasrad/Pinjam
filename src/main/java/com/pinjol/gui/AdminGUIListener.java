package com.pinjol.gui;

import com.pinjol.PinjolPlugin;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class AdminGUIListener implements Listener {

    private final PinjolPlugin plugin;

    public AdminGUIListener(PinjolPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof AdminEditGUIHolder)) return;
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player)) return;
        Player admin = (Player) event.getWhoClicked();

        if (!admin.hasPermission("pinjol.admin")) {
            admin.closeInventory();
            admin.sendMessage(plugin.prefix() + plugin.msg("no-permission"));
            return;
        }

        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || !clicked.hasItemMeta()) return;
        ItemMeta meta = clicked.getItemMeta();
        if (meta.getLore() == null || meta.getLore().isEmpty()) return;

        String action = ChatColor.stripColor(meta.getLore().get(meta.getLore().size() - 1));
        if (!action.startsWith("adm:")) return;
        action = action.substring(4);

        int[] pending = AdminEditGUI.getSession(admin);
        if (pending == null) return;

        if (action.startsWith("amt")) {
            pending[0] += Integer.parseInt(action.substring(3));
            AdminEditGUI.clampSession(plugin, admin);
            AdminEditGUI.refresh(plugin, admin);
            return;
        }

        if (action.startsWith("day")) {
            pending[1] += Integer.parseInt(action.substring(3));
            AdminEditGUI.clampSession(plugin, admin);
            AdminEditGUI.refresh(plugin, admin);
            return;
        }

        if (action.equals("reset")) {
            AdminEditGUI.clearSession(admin);
            AdminEditGUI.refresh(plugin, admin);
            return;
        }

        if (action.equals("save")) {
            savePreset(admin, pending[0], pending[1]);
            AdminEditGUI.refresh(plugin, admin);
            return;
        }

        if (action.equals("close")) {
            admin.closeInventory();
            return;
        }

        if (action.startsWith("remove:")) {
            int idx = Integer.parseInt(action.substring(7));
            removePreset(admin, idx);
            AdminEditGUI.refresh(plugin, admin);
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (!(event.getInventory().getHolder() instanceof AdminEditGUIHolder)) return;
        if (event.getPlayer() instanceof Player) {
            AdminEditGUI.clearSession((Player) event.getPlayer());
        }
    }

    private void savePreset(Player admin, int amount, int days) {
        List<Integer> amounts = new ArrayList<>(plugin.getConfig().getIntegerList("gui-presets.amounts"));
        List<Integer> daysList = new ArrayList<>(plugin.getConfig().getIntegerList("gui-presets.days"));

        amounts.add(amount);
        daysList.add(days);

        plugin.getConfig().set("gui-presets.amounts", amounts);
        plugin.getConfig().set("gui-presets.days", daysList);
        plugin.saveConfig();

        admin.sendMessage(plugin.prefix() + PinjolPlugin.color(
                "&aPreset baru ditambahkan: &e" + amount + " &7/ &e" + days + " hari"));
    }

    private void removePreset(Player admin, int idx) {
        List<Integer> amounts = new ArrayList<>(plugin.getConfig().getIntegerList("gui-presets.amounts"));
        List<Integer> daysList = new ArrayList<>(plugin.getConfig().getIntegerList("gui-presets.days"));

        if (idx < 0 || idx >= amounts.size() || idx >= daysList.size()) return;

        int removedAmount = amounts.remove(idx);
        int removedDays = daysList.remove(idx);

        plugin.getConfig().set("gui-presets.amounts", amounts);
        plugin.getConfig().set("gui-presets.days", daysList);
        plugin.saveConfig();

        admin.sendMessage(plugin.prefix() + PinjolPlugin.color(
                "&cPreset dihapus: &e" + removedAmount + " &7/ &e" + removedDays + " hari"));
    }
}

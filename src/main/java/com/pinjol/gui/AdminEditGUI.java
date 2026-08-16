package com.pinjol.gui;

import com.pinjol.PinjolPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * GUI admin buat bikin/hapus preset paket pinjaman yang muncul di GUI /pinjol
 * biasa (contoh: pinjam 100.000 dalam 10 hari). Diakses lewat /pinjol edit
 * (butuh permission pinjol.admin).
 *
 * Nilai "amount" & "days" yang lagi diracik disimpan sementara per-admin di
 * sessions, baru di-commit ke config.yml pas klik tombol "Simpan Preset Baru".
 */
public class AdminEditGUI {

    public static final String TITLE = PinjolPlugin.color("&8Pinjol - Edit Preset (Admin)");

    // UUID admin -> {amount, days} yang lagi diedit di GUI
    private static final Map<UUID, int[]> sessions = new HashMap<>();

    public static void open(PinjolPlugin plugin, Player admin) {
        sessions.putIfAbsent(admin.getUniqueId(), new int[]{
                plugin.getConfig().getInt("loan.min-amount", 1000),
                Math.max(1, plugin.getConfig().getInt("loan.min-days", 1))
        });

        AdminEditGUIHolder holder = new AdminEditGUIHolder();
        Inventory inv = Bukkit.createInventory(holder, 36, TITLE);
        holder.setInventory(inv);

        renderExistingPresets(plugin, inv);
        renderBuilder(plugin, inv, admin);
        renderControls(inv);

        admin.openInventory(inv);
    }

    public static void refresh(PinjolPlugin plugin, Player admin) {
        open(plugin, admin);
    }

    private static void renderExistingPresets(PinjolPlugin plugin, Inventory inv) {
        List<Integer> amounts = plugin.getConfig().getIntegerList("gui-presets.amounts");
        List<Integer> days = plugin.getConfig().getIntegerList("gui-presets.days");
        int n = Math.min(amounts.size(), days.size());

        for (int i = 0; i < n && i < 9; i++) {
            ItemStack item = new ItemStack(Material.PAPER);
            ItemMeta meta = item.getItemMeta();
            meta.setDisplayName(PinjolPlugin.color("&e" + amounts.get(i) + " &7/ &e" + days.get(i) + " hari"));
            List<String> lore = new ArrayList<>();
            lore.add(PinjolPlugin.color("&cKlik untuk hapus preset ini"));
            lore.add(PinjolPlugin.color("&8adm:remove:" + i));
            meta.setLore(lore);
            item.setItemMeta(meta);
            inv.setItem(i, item);
        }

        if (n == 0) {
            ItemStack empty = new ItemStack(Material.GRAY_DYE);
            ItemMeta meta = empty.getItemMeta();
            meta.setDisplayName(PinjolPlugin.color("&7Belum ada preset"));
            empty.setItemMeta(meta);
            inv.setItem(4, empty);
        }
    }

    private static void renderBuilder(PinjolPlugin plugin, Inventory inv, Player admin) {
        int[] pending = sessions.get(admin.getUniqueId());
        int amount = pending[0];
        int days = pending[1];

        // --- baris jumlah ---
        inv.setItem(9, button(Material.RED_STAINED_GLASS_PANE, "&c-10.000", "adm:amt-10000"));
        inv.setItem(10, button(Material.RED_STAINED_GLASS_PANE, "&c-1.000", "adm:amt-1000"));
        inv.setItem(11, button(Material.RED_STAINED_GLASS_PANE, "&c-100", "adm:amt-100"));

        ItemStack amountDisplay = new ItemStack(Material.GOLD_INGOT);
        ItemMeta am = amountDisplay.getItemMeta();
        am.setDisplayName(PinjolPlugin.color("&6Jumlah: &e" + amount));
        List<String> amLore = new ArrayList<>();
        amLore.add(PinjolPlugin.color("&7Pakai tombol +/- di sekitar ini"));
        am.setLore(amLore);
        amountDisplay.setItemMeta(am);
        inv.setItem(13, amountDisplay);

        inv.setItem(15, button(Material.LIME_STAINED_GLASS_PANE, "&a+100", "adm:amt+100"));
        inv.setItem(16, button(Material.LIME_STAINED_GLASS_PANE, "&a+1.000", "adm:amt+1000"));
        inv.setItem(17, button(Material.LIME_STAINED_GLASS_PANE, "&a+10.000", "adm:amt+10000"));

        // --- baris hari ---
        inv.setItem(18, button(Material.RED_STAINED_GLASS_PANE, "&c-7 hari", "adm:day-7"));
        inv.setItem(19, button(Material.RED_STAINED_GLASS_PANE, "&c-1 hari", "adm:day-1"));

        ItemStack dayDisplay = new ItemStack(Material.CLOCK);
        ItemMeta dm = dayDisplay.getItemMeta();
        dm.setDisplayName(PinjolPlugin.color("&6Jangka waktu: &e" + days + " hari"));
        dayDisplay.setItemMeta(dm);
        inv.setItem(22, dayDisplay);

        inv.setItem(25, button(Material.LIME_STAINED_GLASS_PANE, "&a+1 hari", "adm:day+1"));
        inv.setItem(26, button(Material.LIME_STAINED_GLASS_PANE, "&a+7 hari", "adm:day+7"));
    }

    private static void renderControls(Inventory inv) {
        inv.setItem(27, button(Material.BARREL, "&7Reset builder", "adm:reset"));
        inv.setItem(31, button(Material.EMERALD_BLOCK, "&aSimpan Preset Baru", "adm:save"));
        inv.setItem(35, button(Material.BARRIER, "&cTutup", "adm:close"));
    }

    private static ItemStack button(Material mat, String name, String action) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(PinjolPlugin.color(name));
        List<String> lore = new ArrayList<>();
        lore.add(PinjolPlugin.color("&8" + action));
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    public static int[] getSession(Player admin) {
        return sessions.get(admin.getUniqueId());
    }

    public static void clearSession(Player admin) {
        sessions.remove(admin.getUniqueId());
    }

    public static void clampSession(PinjolPlugin plugin, Player admin) {
        int[] pending = sessions.get(admin.getUniqueId());
        int minA = plugin.getConfig().getInt("loan.min-amount", 100);
        int maxA = plugin.getConfig().getInt("loan.max-amount", Integer.MAX_VALUE);
        int minD = plugin.getConfig().getInt("loan.min-days", 1);
        int maxD = plugin.getConfig().getInt("loan.max-days", 365);

        pending[0] = Math.max(minA, Math.min(maxA, pending[0]));
        pending[1] = Math.max(minD, Math.min(maxD, pending[1]));
    }
}

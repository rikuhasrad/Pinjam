package com.pinjol.gui;

import com.pinjol.Loan;
import com.pinjol.PinjolPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PinjolGUI {

    public static final String TITLE = PinjolPlugin.color("&8Pinjol Online");

    public static void open(PinjolPlugin plugin, Player player) {
        PinjolGUIHolder holder = new PinjolGUIHolder();
        Inventory inv = Bukkit.createInventory(holder, 27, TITLE);
        holder.setInventory(inv);

        Loan loan = plugin.getLoanManager().getLoan(player.getUniqueId());

        if (loan == null) {
            fillBorrowMenu(plugin, inv);
        } else {
            fillLoanMenu(plugin, inv, loan);
        }

        player.openInventory(inv);
    }

    private static void fillBorrowMenu(PinjolPlugin plugin, Inventory inv) {
        List<Integer> amounts = plugin.getConfig().getIntegerList("gui-presets.amounts");
        List<Integer> days = plugin.getConfig().getIntegerList("gui-presets.days");

        int[] slots = {10, 11, 12, 13, 14, 15, 16};
        int n = Math.min(amounts.size(), days.size());
        n = Math.min(n, slots.length);

        for (int i = 0; i < n; i++) {
            int amount = amounts.get(i);
            int day = days.get(i);
            ItemStack item = new ItemStack(Material.EMERALD);
            ItemMeta meta = item.getItemMeta();
            meta.setDisplayName(PinjolPlugin.color("&aPinjam &e" + amount));
            List<String> lore = new ArrayList<>();
            lore.add(PinjolPlugin.color("&7Jangka waktu: &e" + day + " hari"));
            lore.add(PinjolPlugin.color("&7Klik untuk mengajukan pinjaman ini"));
            lore.add(PinjolPlugin.color("&8amount:" + amount + ";days:" + day));
            meta.setLore(lore);
            item.setItemMeta(meta);
            inv.setItem(slots[i], item);
        }

        ItemStack info = new ItemStack(Material.BOOK);
        ItemMeta infoMeta = info.getItemMeta();
        infoMeta.setDisplayName(PinjolPlugin.color("&6Pinjol Online"));
        List<String> lore = new ArrayList<>();
        lore.add(PinjolPlugin.color("&7Kamu belum punya pinjaman aktif."));
        lore.add(PinjolPlugin.color("&7Pilih salah satu paket di bawah,"));
        lore.add(PinjolPlugin.color("&7atau ketik &e/pinjol <jumlah> <hari>"));
        infoMeta.setLore(lore);
        info.setItemMeta(infoMeta);
        inv.setItem(4, info);
    }

    private static void fillLoanMenu(PinjolPlugin plugin, Inventory inv, Loan loan) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

        ItemStack info = new ItemStack(loan.isJailed() ? Material.IRON_BARS : Material.PAPER);
        ItemMeta infoMeta = info.getItemMeta();
        infoMeta.setDisplayName(PinjolPlugin.color("&6Status Pinjamanmu"));
        List<String> lore = new ArrayList<>();
        lore.add(PinjolPlugin.color("&7Total hutang: &e" + (long) loan.getTotalDue()));
        lore.add(PinjolPlugin.color("&7Sudah dibayar: &a" + (long) loan.getPaidSoFar()));
        lore.add(PinjolPlugin.color("&7Sisa: &c" + (long) loan.getRemaining()));
        lore.add(PinjolPlugin.color("&7Jatuh tempo: &e" + sdf.format(new Date(loan.getDueTimestamp()))));
        lore.add(PinjolPlugin.color("&7Status: " + (loan.isJailed() ? "&cDIPENJARA" : "&aAman")));
        infoMeta.setLore(lore);
        info.setItemMeta(infoMeta);
        inv.setItem(4, info);

        long remaining = (long) loan.getRemaining();

        addPayButton(inv, 11, Material.GOLD_NUGGET, "&eBayar 25%", (long) (remaining * 0.25));
        addPayButton(inv, 13, Material.GOLD_INGOT, "&6Bayar 50%", (long) (remaining * 0.5));
        addPayButton(inv, 15, Material.EMERALD_BLOCK, "&aLunasin Semua", remaining);
    }

    private static void addPayButton(Inventory inv, int slot, Material mat, String name, long amount) {
        if (amount <= 0) return;
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(PinjolPlugin.color(name + " &7(&e" + amount + "&7)"));
        List<String> lore = new ArrayList<>();
        lore.add(PinjolPlugin.color("&7Klik untuk membayar sejumlah ini"));
        lore.add(PinjolPlugin.color("&8pay:" + amount));
        meta.setLore(lore);
        item.setItemMeta(meta);
        inv.setItem(slot, item);
    }
}

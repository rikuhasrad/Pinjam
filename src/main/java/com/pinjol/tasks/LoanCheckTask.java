package com.pinjol.tasks;

import com.pinjol.Loan;
import com.pinjol.PinjolPlugin;
import com.pinjol.VaultHook;
import com.pinjol.jail.JailManager;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * Berjalan berkala. Untuk tiap pinjaman yang sudah lewat jatuh tempo dan belum
 * diproses (fineTaken == false), sistem akan coba, berurutan:
 *  1. Tarik saldo (sisa hutang x fine-multiplier) langsung dari balance
 *  2. Kalau saldo gak cukup, jual paksa barang berharga di inventory
 *  3. Kalau masih belum lunas juga, penjarakan player sampai bayar
 */
public class LoanCheckTask extends BukkitRunnable {

    private final PinjolPlugin plugin;

    public LoanCheckTask(PinjolPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        Economy econ = VaultHook.getEconomy();
        Iterator<Map.Entry<UUID, Loan>> it = plugin.getLoanManager().getAllLoans().entrySet().iterator();

        while (it.hasNext()) {
            Map.Entry<UUID, Loan> entry = it.next();
            Loan loan = entry.getValue();

            if (!loan.isOverdue() || loan.isFineTaken() || loan.isPaidOff()) continue;

            Player player = Bukkit.getPlayer(entry.getKey());
            loan.setFineTaken(true); // tandai sudah diproses biar ga diulang tiap cek

            if (player == null || !player.isOnline()) {
                // Player offline: langsung antre penjara, akan dieksekusi pas join (JailListener)
                loan.setJailed(true);
                continue;
            }

            double remaining = loan.getRemaining();
            double fineMultiplier = plugin.getConfig().getDouble("penalty.fine-multiplier", 1.5);
            double fineAmount = remaining * fineMultiplier;

            // 1) Coba tarik tunai
            if (econ.getBalance(player) >= fineAmount) {
                econ.withdrawPlayer(player, fineAmount);
                loan.addPayment(remaining); // lunas
                player.sendMessage(plugin.prefix() + plugin.msg("auto-fine-taken")
                        .replace("%amount%", String.valueOf((long) fineAmount)));
                player.sendMessage(plugin.prefix() + plugin.msg("loan-fully-paid"));
                plugin.getLoanManager().removeLoan(entry.getKey());
                continue;
            }

            // 2) Coba sita & jual barang berharga
            remaining = trySellValuables(player, loan, remaining);

            if (remaining <= 0.0001) {
                player.sendMessage(plugin.prefix() + plugin.msg("loan-fully-paid"));
                plugin.getLoanManager().removeLoan(entry.getKey());
                continue;
            }

            // 3) Masih belum lunas -> penjara
            JailManager.send(plugin, player, loan);
        }

        plugin.getLoanManager().saveAll();
    }

    private double trySellValuables(Player player, Loan loan, double remaining) {
        ConfigurationSection items = plugin.getConfig().getConfigurationSection("penalty.valuable-items");
        if (items == null) return remaining;

        PlayerInventory inv = player.getInventory();

        for (String matName : items.getKeys(false)) {
            if (remaining <= 0.0001) break;
            Material mat;
            try {
                mat = Material.valueOf(matName);
            } catch (IllegalArgumentException e) {
                continue;
            }
            double pricePerItem = items.getDouble(matName);
            if (pricePerItem <= 0) continue;

            for (ItemStack stack : inv.getContents()) {
                if (remaining <= 0.0001) break;
                if (stack == null || stack.getType() != mat) continue;

                int have = stack.getAmount();
                int neededCount = (int) Math.ceil(remaining / pricePerItem);
                int takeCount = Math.min(have, neededCount);

                double value = takeCount * pricePerItem;
                stack.setAmount(have - takeCount);
                remaining -= value;
                loan.addPayment(value);

                player.sendMessage(plugin.prefix() + plugin.msg("item-confiscated")
                        .replace("%item%", mat.name())
                        .replace("%count%", String.valueOf(takeCount))
                        .replace("%value%", String.valueOf((long) value)));
            }
        }
        return remaining;
    }
}

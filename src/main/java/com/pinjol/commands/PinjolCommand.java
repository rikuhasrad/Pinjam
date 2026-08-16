package com.pinjol.commands;

import com.pinjol.Loan;
import com.pinjol.LoanManager;
import com.pinjol.PinjolPlugin;
import com.pinjol.VaultHook;
import com.pinjol.gui.AdminEditGUI;
import com.pinjol.gui.PinjolGUI;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class PinjolCommand implements CommandExecutor {

    private final PinjolPlugin plugin;

    public PinjolCommand(PinjolPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Perintah ini cuma bisa dipakai in-game.");
            return true;
        }
        Player player = (Player) sender;

        if (!player.hasPermission("pinjol.use")) {
            player.sendMessage(plugin.prefix() + plugin.msg("no-permission"));
            return true;
        }

        // /pinjol -> buka GUI
        if (args.length == 0) {
            PinjolGUI.open(plugin, player);
            return true;
        }

        // /pinjol edit -> GUI admin buat kelola preset (khusus pinjol.admin)
        if (args[0].equalsIgnoreCase("edit")) {
            if (!player.hasPermission("pinjol.admin")) {
                player.sendMessage(plugin.prefix() + plugin.msg("no-permission"));
                return true;
            }
            AdminEditGUI.open(plugin, player);
            return true;
        }

        // /pinjol info
        if (args[0].equalsIgnoreCase("info")) {
            showInfo(player);
            return true;
        }

        // /pinjol bayar <jumlah>
        if (args[0].equalsIgnoreCase("bayar")) {
            if (args.length < 2) {
                player.sendMessage(plugin.prefix() + "&cGunakan: /pinjol bayar <jumlah>");
                return true;
            }
            double amount;
            try {
                amount = Double.parseDouble(args[1]);
            } catch (NumberFormatException e) {
                player.sendMessage(plugin.prefix() + "&cJumlah tidak valid.");
                return true;
            }
            payLoan(player, amount);
            return true;
        }

        // /pinjol <jumlah> <hari>
        if (args.length >= 2) {
            double amount;
            int days;
            try {
                amount = Double.parseDouble(args[0]);
                days = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                player.sendMessage(plugin.prefix() + "&cFormat: /pinjol <jumlah> <hari>");
                return true;
            }
            createLoan(player, amount, days);
            return true;
        }

        player.sendMessage(plugin.prefix() + "&cGunakan: /pinjol, /pinjol <jumlah> <hari>, /pinjol bayar <jumlah>, /pinjol info, /pinjol edit (admin)");
        return true;
    }

    public void createLoan(Player player, double amount, int days) {
        LoanManager lm = plugin.getLoanManager();

        if (plugin.getConfig().getBoolean("loan.only-one-active-loan", true) && lm.hasActiveLoan(player.getUniqueId())) {
            player.sendMessage(plugin.prefix() + plugin.msg("loan-already-active"));
            return;
        }

        double min = plugin.getConfig().getDouble("loan.min-amount");
        double max = plugin.getConfig().getDouble("loan.max-amount");
        if (amount < min || amount > max) {
            player.sendMessage(plugin.prefix() + plugin.msg("loan-invalid-amount")
                    .replace("%min%", String.valueOf((long) min))
                    .replace("%max%", String.valueOf((long) max)));
            return;
        }

        int minDays = plugin.getConfig().getInt("loan.min-days");
        int maxDays = plugin.getConfig().getInt("loan.max-days");
        if (days < minDays || days > maxDays) {
            player.sendMessage(plugin.prefix() + plugin.msg("loan-invalid-days")
                    .replace("%min%", String.valueOf(minDays))
                    .replace("%max%", String.valueOf(maxDays)));
            return;
        }

        double interestPercent = plugin.getConfig().getDouble("loan.interest-percent");
        double totalDue = amount + (amount * (interestPercent / 100.0));
        long dueTimestamp = System.currentTimeMillis() + (days * 24L * 60L * 60L * 1000L);

        Economy econ = VaultHook.getEconomy();
        econ.depositPlayer(player, amount);

        Loan loan = new Loan(player.getUniqueId(), amount, totalDue, dueTimestamp);
        lm.addLoan(loan);

        player.sendMessage(plugin.prefix() + plugin.msg("loan-created")
                .replace("%amount%", String.valueOf((long) amount))
                .replace("%total%", String.valueOf((long) totalDue))
                .replace("%days%", String.valueOf(days)));
    }

    public void payLoan(Player player, double amount) {
        LoanManager lm = plugin.getLoanManager();
        Loan loan = lm.getLoan(player.getUniqueId());
        if (loan == null) {
            player.sendMessage(plugin.prefix() + plugin.msg("loan-none"));
            return;
        }
        if (amount <= 0) {
            player.sendMessage(plugin.prefix() + "&cJumlah tidak valid.");
            return;
        }

        double toPay = Math.min(amount, loan.getRemaining());
        Economy econ = VaultHook.getEconomy();

        if (econ.getBalance(player) < toPay) {
            player.sendMessage(plugin.prefix() + plugin.msg("not-enough-balance"));
            return;
        }

        econ.withdrawPlayer(player, toPay);
        loan.addPayment(toPay);

        if (loan.isPaidOff()) {
            boolean wasJailed = loan.isJailed();
            lm.removeLoan(player.getUniqueId());
            player.sendMessage(plugin.prefix() + plugin.msg("loan-fully-paid"));
            if (wasJailed) {
                com.pinjol.jail.JailManager.release(plugin, player);
            }
        } else {
            lm.saveAll();
            player.sendMessage(plugin.prefix() + plugin.msg("loan-paid")
                    .replace("%amount%", String.valueOf((long) toPay))
                    .replace("%remaining%", String.valueOf((long) loan.getRemaining())));
        }
    }

    private void showInfo(Player player) {
        Loan loan = plugin.getLoanManager().getLoan(player.getUniqueId());
        if (loan == null) {
            player.sendMessage(plugin.prefix() + plugin.msg("loan-none"));
            return;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        player.sendMessage(PinjolPlugin.color("&6=== Info Pinjaman ==="));
        player.sendMessage(PinjolPlugin.color("&7Pokok pinjaman: &e" + (long) loan.getPrincipal()));
        player.sendMessage(PinjolPlugin.color("&7Total harus dibayar: &e" + (long) loan.getTotalDue()));
        player.sendMessage(PinjolPlugin.color("&7Sudah dibayar: &e" + (long) loan.getPaidSoFar()));
        player.sendMessage(PinjolPlugin.color("&7Sisa hutang: &c" + (long) loan.getRemaining()));
        player.sendMessage(PinjolPlugin.color("&7Jatuh tempo: &e" + sdf.format(new Date(loan.getDueTimestamp()))));
        player.sendMessage(PinjolPlugin.color("&7Status: " + (loan.isJailed() ? "&cDipenjara" : "&aAman")));
    }
}

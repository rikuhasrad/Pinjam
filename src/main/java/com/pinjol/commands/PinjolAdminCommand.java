package com.pinjol.commands;

import com.pinjol.Loan;
import com.pinjol.PinjolPlugin;
import com.pinjol.jail.JailManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class PinjolAdminCommand implements CommandExecutor {

    private final PinjolPlugin plugin;

    public PinjolAdminCommand(PinjolPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("pinjol.admin")) {
            sender.sendMessage(plugin.prefix() + plugin.msg("no-permission"));
            return true;
        }

        if (args.length == 0) {
            sender.sendMessage(plugin.prefix() + "&cGunakan: /pinjoladmin <bebaskan|setpenjara|reload> [player]");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "bebaskan": {
                if (args.length < 2) {
                    sender.sendMessage(plugin.prefix() + "&cGunakan: /pinjoladmin bebaskan <player>");
                    return true;
                }
                OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
                Loan loan = plugin.getLoanManager().getLoan(target.getUniqueId());
                if (loan == null) {
                    sender.sendMessage(plugin.prefix() + "&cPlayer itu tidak punya pinjaman aktif.");
                    return true;
                }
                plugin.getLoanManager().removeLoan(target.getUniqueId());
                if (target.isOnline() && loan.isJailed()) {
                    JailManager.release(plugin, (Player) target);
                }
                sender.sendMessage(plugin.prefix() + "&aPinjaman " + args[1] + " dihapus paksa & dibebaskan.");
                return true;
            }
            case "setpenjara": {
                if (!(sender instanceof Player)) {
                    sender.sendMessage("Perintah ini harus dijalankan in-game.");
                    return true;
                }
                Player p = (Player) sender;
                Location loc = p.getLocation();
                plugin.getConfig().set("penalty.jail.world", loc.getWorld().getName());
                plugin.getConfig().set("penalty.jail.x", loc.getX());
                plugin.getConfig().set("penalty.jail.y", loc.getY());
                plugin.getConfig().set("penalty.jail.z", loc.getZ());
                plugin.getConfig().set("penalty.jail.yaw", (double) loc.getYaw());
                plugin.getConfig().set("penalty.jail.pitch", (double) loc.getPitch());
                plugin.saveConfig();
                sender.sendMessage(plugin.prefix() + "&aLokasi penjara di-set ke posisimu sekarang.");
                return true;
            }
            case "reload": {
                plugin.reloadConfig();
                sender.sendMessage(plugin.prefix() + "&aConfig di-reload.");
                return true;
            }
            default:
                sender.sendMessage(plugin.prefix() + "&cGunakan: /pinjoladmin <bebaskan|setpenjara|reload> [player]");
                return true;
        }
    }
}

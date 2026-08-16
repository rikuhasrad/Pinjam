package com.pinjol;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.plugin.RegisteredServiceProvider;

/**
 * Menghubungkan plugin ke economy EssentialsX lewat Vault.
 * Pastikan plugin Vault + EssentialsX sudah terpasang di server.
 */
public class VaultHook {

    private static Economy economy;

    public static boolean setup(PinjolPlugin plugin) {
        if (plugin.getServer().getPluginManager().getPlugin("Vault") == null) {
            plugin.getLogger().severe("Plugin Vault tidak ditemukan! Pasang Vault + EssentialsX dulu.");
            return false;
        }
        RegisteredServiceProvider<Economy> rsp = plugin.getServer()
                .getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            plugin.getLogger().severe("Tidak ada economy plugin yang terdaftar di Vault (pasang EssentialsX).");
            return false;
        }
        economy = rsp.getProvider();
        return economy != null;
    }

    public static Economy getEconomy() {
        return economy;
    }
}

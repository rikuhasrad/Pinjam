package com.pinjol;

import com.pinjol.commands.PinjolAdminCommand;
import com.pinjol.commands.PinjolCommand;
import com.pinjol.gui.AdminGUIListener;
import com.pinjol.gui.GUIListener;
import com.pinjol.jail.JailListener;
import com.pinjol.tasks.LoanCheckTask;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public class PinjolPlugin extends JavaPlugin {

    private static PinjolPlugin instance;
    private LoanManager loanManager;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        if (!VaultHook.setup(this)) {
            getLogger().severe("Gagal hook ke Vault/EssentialsX. Plugin dimatikan.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        this.loanManager = new LoanManager(this);

        // Commands
        getCommand("pinjol").setExecutor(new PinjolCommand(this));
        getCommand("pinjoladmin").setExecutor(new PinjolAdminCommand(this));

        // Listeners
        getServer().getPluginManager().registerEvents(new GUIListener(this), this);
        getServer().getPluginManager().registerEvents(new AdminGUIListener(this), this);
        getServer().getPluginManager().registerEvents(new JailListener(this), this);

        // Task pengecekan jatuh tempo, jalan berkala
        long intervalTicks = getConfig().getLong("check-interval-minutes", 5) * 60L * 20L;
        new LoanCheckTask(this).runTaskTimer(this, 100L, intervalTicks);

        getLogger().info("PinjolPlugin aktif! Hook ke economy: " + VaultHook.getEconomy().getName());
    }

    @Override
    public void onDisable() {
        if (loanManager != null) {
            loanManager.saveAll();
        }
    }

    public static PinjolPlugin getInstance() {
        return instance;
    }

    public LoanManager getLoanManager() {
        return loanManager;
    }

    public String prefix() {
        return color(getConfig().getString("prefix", "&8[&6Pinjol&8]&r "));
    }

    public String msg(String key) {
        FileConfiguration cfg = getConfig();
        return color(cfg.getString("messages." + key, key));
    }

    public static String color(String s) {
        if (s == null) return "";
        return org.bukkit.ChatColor.translateAlternateColorCodes('&', s);
    }
}

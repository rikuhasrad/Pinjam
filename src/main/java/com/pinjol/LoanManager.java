package com.pinjol;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

/**
 * Menyimpan seluruh pinjaman aktif di memori + persist ke loans.yml
 */
public class LoanManager {

    private final PinjolPlugin plugin;
    private final Map<UUID, Loan> activeLoans = new HashMap<>();
    private File dataFile;
    private FileConfiguration dataConfig;

    public LoanManager(PinjolPlugin plugin) {
        this.plugin = plugin;
        setupFile();
        loadAll();
    }

    private void setupFile() {
        dataFile = new File(plugin.getDataFolder(), "loans.yml");
        if (!dataFile.exists()) {
            try {
                plugin.getDataFolder().mkdirs();
                dataFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().log(Level.SEVERE, "Gagal membuat loans.yml", e);
            }
        }
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
    }

    private void loadAll() {
        if (dataConfig.getConfigurationSection("loans") == null) return;
        for (String key : dataConfig.getConfigurationSection("loans").getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                String path = "loans." + key + ".";
                double principal = dataConfig.getDouble(path + "principal");
                double totalDue = dataConfig.getDouble(path + "totalDue");
                double paid = dataConfig.getDouble(path + "paid");
                long due = dataConfig.getLong(path + "due");
                boolean jailed = dataConfig.getBoolean(path + "jailed");
                boolean fineTaken = dataConfig.getBoolean(path + "fineTaken");

                Loan loan = new Loan(uuid, principal, totalDue, due);
                loan.addPayment(paid);
                loan.setJailed(jailed);
                loan.setFineTaken(fineTaken);
                activeLoans.put(uuid, loan);
            } catch (Exception ex) {
                plugin.getLogger().warning("Gagal load data pinjaman untuk key: " + key);
            }
        }
    }

    public void saveAll() {
        dataConfig.set("loans", null); // reset dulu biar yang lunas/dihapus ga nyangkut
        for (Map.Entry<UUID, Loan> entry : activeLoans.entrySet()) {
            Loan loan = entry.getValue();
            String path = "loans." + entry.getKey() + ".";
            dataConfig.set(path + "principal", loan.getPrincipal());
            dataConfig.set(path + "totalDue", loan.getTotalDue());
            dataConfig.set(path + "paid", loan.getPaidSoFar());
            dataConfig.set(path + "due", loan.getDueTimestamp());
            dataConfig.set(path + "jailed", loan.isJailed());
            dataConfig.set(path + "fineTaken", loan.isFineTaken());
        }
        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Gagal menyimpan loans.yml", e);
        }
    }

    public boolean hasActiveLoan(UUID uuid) {
        return activeLoans.containsKey(uuid);
    }

    public Loan getLoan(UUID uuid) {
        return activeLoans.get(uuid);
    }

    public void addLoan(Loan loan) {
        activeLoans.put(loan.getPlayerId(), loan);
        saveAll();
    }

    public void removeLoan(UUID uuid) {
        activeLoans.remove(uuid);
        saveAll();
    }

    public Map<UUID, Loan> getAllLoans() {
        return activeLoans;
    }
}

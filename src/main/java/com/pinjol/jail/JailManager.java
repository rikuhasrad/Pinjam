package com.pinjol.jail;

import com.pinjol.Loan;
import com.pinjol.PinjolPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class JailManager {

    // Menyimpan lokasi terakhir player sebelum dipenjara (buat dikembalikan kalau lunas)
    private static final Map<UUID, Location> returnLocations = new HashMap<>();

    public static Location getJailLocation(PinjolPlugin plugin) {
        String worldName = plugin.getConfig().getString("penalty.jail.world", "world");
        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            world = Bukkit.getWorlds().get(0);
        }
        double x = plugin.getConfig().getDouble("penalty.jail.x");
        double y = plugin.getConfig().getDouble("penalty.jail.y");
        double z = plugin.getConfig().getDouble("penalty.jail.z");
        float yaw = (float) plugin.getConfig().getDouble("penalty.jail.yaw");
        float pitch = (float) plugin.getConfig().getDouble("penalty.jail.pitch");
        return new Location(world, x, y, z, yaw, pitch);
    }

    public static void send(PinjolPlugin plugin, Player player, Loan loan) {
        if (plugin.getConfig().getBoolean("penalty.jail.teleport-back-after-paid", true)) {
            returnLocations.put(player.getUniqueId(), player.getLocation());
        }
        loan.setJailed(true);
        plugin.getLoanManager().saveAll();
        player.teleport(getJailLocation(plugin));
        player.sendMessage(plugin.prefix() + plugin.msg("jailed"));
    }

    public static void release(PinjolPlugin plugin, Player player) {
        Location back = returnLocations.remove(player.getUniqueId());
        if (back != null) {
            player.teleport(back);
        }
        player.sendMessage(plugin.prefix() + "&aKamu sudah bebas dari penjara pinjol!");
    }

    public static boolean isWithinJailRadius(PinjolPlugin plugin, Location loc) {
        Location jail = getJailLocation(plugin);
        if (!loc.getWorld().equals(jail.getWorld())) return false;
        double radius = plugin.getConfig().getDouble("penalty.jail.radius", 5);
        return loc.distanceSquared(jail) <= radius * radius;
    }
}

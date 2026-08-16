package com.pinjol.jail;

import com.pinjol.Loan;
import com.pinjol.PinjolPlugin;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;

public class JailListener implements Listener {

    private final PinjolPlugin plugin;

    public JailListener(PinjolPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Loan loan = plugin.getLoanManager().getLoan(event.getPlayer().getUniqueId());
        if (loan == null || !loan.isJailed()) return;

        if (!JailManager.isWithinJailRadius(plugin, event.getTo())) {
            event.setTo(JailManager.getJailLocation(plugin));
        }
    }

    @EventHandler
    public void onCommand(PlayerCommandPreprocessEvent event) {
        Loan loan = plugin.getLoanManager().getLoan(event.getPlayer().getUniqueId());
        if (loan == null || !loan.isJailed()) return;

        String cmd = event.getMessage().toLowerCase();
        // Player yang dipenjara cuma boleh pakai /pinjol untuk bayar
        if (!cmd.startsWith("/pinjol")) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(plugin.prefix() + plugin.msg("jail-escape-blocked"));
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Loan loan = plugin.getLoanManager().getLoan(event.getPlayer().getUniqueId());
        if (loan != null && loan.isJailed()) {
            event.getPlayer().teleport(JailManager.getJailLocation(plugin));
            event.getPlayer().sendMessage(plugin.prefix() + plugin.msg("jailed"));
        }
    }
}

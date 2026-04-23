package com.dailyrewardsplus.listener;

import com.dailyrewardsplus.manager.BossBarManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerJoinListener implements Listener {

    private final BossBarManager bossBarManager;

    public PlayerJoinListener(BossBarManager bossBarManager) {
        this.bossBarManager = bossBarManager;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        bossBarManager.attach(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        bossBarManager.detach(event.getPlayer());
    }
}

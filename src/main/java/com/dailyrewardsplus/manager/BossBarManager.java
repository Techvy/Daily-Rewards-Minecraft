package com.dailyrewardsplus.manager;

import com.dailyrewardsplus.DailyRewardsPlus;
import com.dailyrewardsplus.data.PlayerData;
import com.dailyrewardsplus.reward.RewardManager;
import com.dailyrewardsplus.util.TimeUtil;
import org.bukkit.Bukkit;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BossBarManager {

    private final DailyRewardsPlus plugin;
    private final RewardManager rewardManager;
    private final MessageManager messages;
    private final Map<UUID, BossBar> bars = new HashMap<>();

    private boolean enabled;
    private BarColor color;
    private BarStyle style;
    private boolean showWhenClaimable;
    private BukkitTask task;

    public BossBarManager(DailyRewardsPlus plugin, RewardManager rewardManager, MessageManager messages) {
        this.plugin = plugin;
        this.rewardManager = rewardManager;
        this.messages = messages;
        loadOptions();
    }

    private void loadOptions() {
        this.enabled = plugin.getConfig().getBoolean("bossbar.enabled", true);
        try {
            this.color = BarColor.valueOf(plugin.getConfig().getString("bossbar.color", "BLUE").toUpperCase());
        } catch (IllegalArgumentException e) {
            this.color = BarColor.BLUE;
        }
        try {
            this.style = BarStyle.valueOf(plugin.getConfig().getString("bossbar.style", "SOLID").toUpperCase());
        } catch (IllegalArgumentException e) {
            this.style = BarStyle.SOLID;
        }
        this.showWhenClaimable = plugin.getConfig().getBoolean("bossbar.show-when-claimable", true);
    }

    public void start() {
        if (!enabled) return;
        for (Player p : Bukkit.getOnlinePlayers()) attach(p);
        task = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 20L, 20L);
    }

    public void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }
        for (BossBar bar : bars.values()) bar.removeAll();
        bars.clear();
    }

    public void reload() {
        stop();
        loadOptions();
        start();
    }

    public void attach(Player player) {
        if (!enabled) return;
        BossBar bar = bars.computeIfAbsent(player.getUniqueId(),
                id -> Bukkit.createBossBar("Daily Rewards", color, style));
        bar.addPlayer(player);
        update(player, bar);
    }

    public void detach(Player player) {
        BossBar bar = bars.remove(player.getUniqueId());
        if (bar != null) bar.removeAll();
    }

    private void tick() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            BossBar bar = bars.get(player.getUniqueId());
            if (bar == null) {
                attach(player);
                continue;
            }
            update(player, bar);
        }
    }

    private void update(Player player, BossBar bar) {
        PlayerData data = rewardManager.getData(player);
        long remaining = rewardManager.getMillisUntilClaim(data);
        long cooldown = rewardManager.getCooldownMillis();
        if (remaining <= 0L) {
            if (!showWhenClaimable) {
                bar.setVisible(false);
                return;
            }
            bar.setVisible(true);
            bar.setColor(BarColor.GREEN);
            bar.setProgress(1.0D);
            bar.setTitle(messages.color("&aDaily Reward ready! &7/rewards"));
        } else {
            bar.setVisible(true);
            bar.setColor(color);
            double progress = 1.0D - Math.min(1.0D, Math.max(0.0D, (double) remaining / (double) cooldown));
            bar.setProgress(progress);
            bar.setTitle(messages.color("&bNext reward in &f" + TimeUtil.format(remaining)));
        }
    }
}

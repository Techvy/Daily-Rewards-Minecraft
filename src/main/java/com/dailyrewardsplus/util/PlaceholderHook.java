package com.dailyrewardsplus.util;

import com.dailyrewardsplus.DailyRewardsPlus;
import com.dailyrewardsplus.data.PlayerData;
import com.dailyrewardsplus.reward.RewardManager;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PlaceholderHook extends PlaceholderExpansion {

    private final DailyRewardsPlus plugin;
    private final RewardManager rewardManager;

    public PlaceholderHook(DailyRewardsPlus plugin, RewardManager rewardManager) {
        this.plugin = plugin;
        this.rewardManager = rewardManager;
    }

    @Override public @NotNull String getIdentifier() { return "dailyrewards"; }
    @Override public @NotNull String getAuthor() { return "DailyRewardsPlus"; }
    @Override public @NotNull String getVersion() { return plugin.getDescription().getVersion(); }
    @Override public boolean persist() { return true; }

    @Override
    public @Nullable String onRequest(OfflinePlayer player, @NotNull String params) {
        if (player == null) return "";
        PlayerData data = plugin.getPlayerDataManager().load(player.getUniqueId());
        return switch (params.toLowerCase()) {
            case "streak" -> String.valueOf(data.getStreak());
            case "next_streak" -> String.valueOf(rewardManager.computeNextStreak(data));
            case "time_remaining" -> data.hasEverClaimed()
                    ? TimeUtil.format(rewardManager.getMillisUntilClaim(data)) : "0s";
            case "can_claim" -> String.valueOf(rewardManager.getMillisUntilClaim(data) <= 0L);
            case "last_claim" -> String.valueOf(data.getLastClaim());
            default -> null;
        };
    }
}

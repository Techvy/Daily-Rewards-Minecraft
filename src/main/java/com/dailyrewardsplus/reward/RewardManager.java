package com.dailyrewardsplus.reward;

import com.dailyrewardsplus.DailyRewardsPlus;
import com.dailyrewardsplus.data.PlayerData;
import com.dailyrewardsplus.data.PlayerDataManager;
import com.dailyrewardsplus.manager.MessageManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.concurrent.TimeUnit;

public class RewardManager {

    public enum ClaimResult {
        SUCCESS,
        NOT_READY,
        NO_REWARDS_DEFINED
    }

    private final DailyRewardsPlus plugin;
    private final PlayerDataManager dataManager;
    private final MessageManager messages;

    private final NavigableMap<Integer, Reward> rewardsByDay = new TreeMap<>();
    private long cooldownMillis;
    private long graceMillis;
    private boolean resetOnMiss;
    private int maxStreak;
    private List<Integer> milestoneDays;
    private int previewDays;

    public RewardManager(DailyRewardsPlus plugin, PlayerDataManager dataManager, MessageManager messages) {
        this.plugin = plugin;
        this.dataManager = dataManager;
        this.messages = messages;
        reload();
    }

    public void reload() {
        rewardsByDay.clear();
        this.cooldownMillis = TimeUnit.HOURS.toMillis(Math.max(1, plugin.getConfig().getInt("claim-cooldown-hours", 24)));
        this.graceMillis = TimeUnit.HOURS.toMillis(Math.max(0, plugin.getConfig().getInt("streak-grace-hours", 24)));
        this.resetOnMiss = plugin.getConfig().getBoolean("streak-reset-on-miss", true);
        this.maxStreak = Math.max(0, plugin.getConfig().getInt("max-streak", 0));
        this.milestoneDays = plugin.getConfig().getIntegerList("milestone-days");
        this.previewDays = Math.max(1, Math.min(54, plugin.getConfig().getInt("preview-days", 14)));

        ConfigurationSection rewards = plugin.getConfig().getConfigurationSection("rewards");
        if (rewards == null) {
            plugin.getLogger().warning("No 'rewards' section in config.yml.");
            return;
        }
        for (String key : rewards.getKeys(false)) {
            int day;
            try {
                day = Integer.parseInt(key);
            } catch (NumberFormatException e) {
                plugin.getLogger().warning("Invalid reward day key: " + key);
                continue;
            }
            ConfigurationSection sec = rewards.getConfigurationSection(key);
            if (sec == null) continue;
            try {
                Reward r = parseReward(day, sec);
                rewardsByDay.put(day, r);
            } catch (Exception ex) {
                plugin.getLogger().warning("Failed to parse reward for day " + day + ": " + ex.getMessage());
            }
        }
        plugin.getLogger().info("Loaded " + rewardsByDay.size() + " reward tier(s).");
    }

    private Reward parseReward(int day, ConfigurationSection sec) {
        List<String> commands = sec.getStringList("commands");
        int xp = sec.getInt("xp", 0);
        String message = sec.getString("message", null);

        List<ItemStack> items = new ArrayList<>();
        List<Map<?, ?>> rawItems = sec.getMapList("items");
        for (Map<?, ?> map : rawItems) {
            Object matObj = map.get("material");
            if (matObj == null) continue;
            Material material = Material.matchMaterial(String.valueOf(matObj).toUpperCase());
            if (material == null) {
                plugin.getLogger().warning("Unknown material in day " + day + ": " + matObj);
                continue;
            }
            int amount = map.get("amount") instanceof Number n ? n.intValue() : 1;
            ItemStack stack = new ItemStack(material, Math.max(1, amount));
            ItemMeta meta = stack.getItemMeta();
            if (meta != null) {
                Object name = map.get("name");
                if (name != null) {
                    meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', String.valueOf(name)));
                }
                Object loreObj = map.get("lore");
                if (loreObj instanceof List<?> loreList) {
                    List<String> lore = new ArrayList<>();
                    for (Object line : loreList) {
                        lore.add(ChatColor.translateAlternateColorCodes('&', String.valueOf(line)));
                    }
                    meta.setLore(lore);
                }
                stack.setItemMeta(meta);
            }
            items.add(stack);
        }
        return new Reward(day, commands, items, xp, message);
    }

    public NavigableMap<Integer, Reward> getRewardsByDay() {
        return Collections.unmodifiableNavigableMap(rewardsByDay);
    }

    public Reward getRewardForStreak(int streak) {
        if (rewardsByDay.isEmpty()) return null;
        Map.Entry<Integer, Reward> entry = rewardsByDay.floorEntry(streak);
        if (entry == null) entry = rewardsByDay.firstEntry();
        return entry.getValue();
    }

    public boolean isMilestone(int day) {
        return milestoneDays != null && milestoneDays.contains(day);
    }

    public int getPreviewDays() { return previewDays; }
    public long getCooldownMillis() { return cooldownMillis; }

    public PlayerData getData(Player player) {
        return dataManager.load(player.getUniqueId());
    }

    public long getNextClaimAt(PlayerData data) {
        if (!data.hasEverClaimed()) return 0L;
        return data.getLastClaim() + cooldownMillis;
    }

    public long getMillisUntilClaim(PlayerData data) {
        long next = getNextClaimAt(data);
        return Math.max(0L, next - System.currentTimeMillis());
    }

    public boolean canClaim(Player player, PlayerData data) {
        if (player.hasPermission("dailyrewards.admin")) return true;
        return getMillisUntilClaim(data) == 0L;
    }

    /**
     * Computes the streak that WOULD apply if the player claimed right now.
     * This already factors in misses (reset/reduce) and the optional max cap.
     */
    public int computeNextStreak(PlayerData data) {
        if (!data.hasEverClaimed()) return 1;
        long elapsed = System.currentTimeMillis() - data.getLastClaim();
        int newStreak;
        if (elapsed < cooldownMillis) {
            newStreak = data.getStreak();
        } else if (elapsed <= cooldownMillis + graceMillis) {
            newStreak = data.getStreak() + 1;
        } else {
            if (resetOnMiss) {
                newStreak = 1;
            } else {
                newStreak = Math.max(1, data.getStreak() - 1);
            }
        }
        if (maxStreak > 0 && newStreak > maxStreak) newStreak = maxStreak;
        return newStreak;
    }

    public ClaimResult claim(Player player) {
        if (rewardsByDay.isEmpty()) return ClaimResult.NO_REWARDS_DEFINED;
        PlayerData data = getData(player);

        boolean bypass = player.hasPermission("dailyrewards.admin");
        long now = System.currentTimeMillis();

        if (!bypass && data.hasEverClaimed() && now < data.getLastClaim() + cooldownMillis) {
            messages.send(player, "not-ready", "time", com.dailyrewardsplus.util.TimeUtil.format(getMillisUntilClaim(data)));
            return ClaimResult.NOT_READY;
        }

        boolean missed = false;
        boolean wasReset = false;
        if (data.hasEverClaimed() && !bypass) {
            long elapsed = now - data.getLastClaim();
            if (elapsed > cooldownMillis + graceMillis) {
                missed = true;
                wasReset = resetOnMiss;
            }
        }

        int newStreak = computeNextStreak(data);
        Reward reward = getRewardForStreak(newStreak);

        deliver(player, reward);

        data.setStreak(newStreak);
        data.setLastClaim(now);
        dataManager.saveAsync(data);

        if (missed) {
            if (wasReset) {
                messages.send(player, "streak-reset");
            } else {
                messages.send(player, "streak-reduced", "streak", String.valueOf(newStreak));
            }
        }

        if (reward != null && reward.getCustomMessage() != null) {
            player.sendMessage(messages.color(reward.getCustomMessage())
                    .replace("%player%", player.getName())
                    .replace("%streak%", String.valueOf(newStreak)));
        } else {
            messages.send(player, "claimed", "streak", String.valueOf(newStreak));
        }
        return ClaimResult.SUCCESS;
    }

    private void deliver(Player player, Reward reward) {
        if (reward == null) return;
        for (String cmd : reward.getCommands()) {
            String parsed = cmd.replace("%player%", player.getName());
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), parsed);
        }
        if (!reward.getItems().isEmpty()) {
            for (ItemStack stack : reward.getItems()) {
                ItemStack copy = stack.clone();
                Map<Integer, ItemStack> overflow = player.getInventory().addItem(copy);
                for (ItemStack drop : overflow.values()) {
                    player.getWorld().dropItemNaturally(player.getLocation(), drop);
                }
            }
        }
        if (reward.getXp() > 0) {
            player.giveExp(reward.getXp());
        }
    }
}

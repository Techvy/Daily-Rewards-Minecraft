package com.dailyrewardsplus.gui;

import com.dailyrewardsplus.DailyRewardsPlus;
import com.dailyrewardsplus.data.PlayerData;
import com.dailyrewardsplus.manager.MessageManager;
import com.dailyrewardsplus.reward.Reward;
import com.dailyrewardsplus.reward.RewardManager;
import com.dailyrewardsplus.util.TimeUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class GUIManager {

    public static final String TITLE = ChatColor.DARK_AQUA + "Daily Rewards";

    public static final int CLAIM_SLOT = 22;
    public static final int INFO_SLOT = 4;

    private final DailyRewardsPlus plugin;
    private final RewardManager rewardManager;
    private final MessageManager messages;

    public GUIManager(DailyRewardsPlus plugin, RewardManager rewardManager, MessageManager messages) {
        this.plugin = plugin;
        this.rewardManager = rewardManager;
        this.messages = messages;
    }

    public void open(Player player) {
        Inventory inv = Bukkit.createInventory(new RewardsHolder(), 54, TITLE);
        render(player, inv);
        player.openInventory(inv);
    }

    public void render(Player player, Inventory inv) {
        inv.clear();
        PlayerData data = rewardManager.getData(player);
        boolean canClaim = rewardManager.canClaim(player, data);
        int currentStreak = data.getStreak();
        int nextStreak = rewardManager.computeNextStreak(data);

        ItemStack info = new ItemStack(Material.BOOK);
        ItemMeta infoMeta = info.getItemMeta();
        infoMeta.setDisplayName(ChatColor.AQUA + "Your Streak");
        List<String> infoLore = new ArrayList<>();
        infoLore.add(ChatColor.GRAY + "Current streak: " + ChatColor.YELLOW + currentStreak + ChatColor.GRAY + " day(s)");
        infoLore.add(ChatColor.GRAY + "Next reward: day " + ChatColor.YELLOW + nextStreak);
        if (!canClaim) {
            infoLore.add(ChatColor.GRAY + "Available in: " + ChatColor.WHITE + TimeUtil.format(rewardManager.getMillisUntilClaim(data)));
        } else {
            infoLore.add(ChatColor.GREEN + "Available now!");
        }
        infoMeta.setLore(infoLore);
        info.setItemMeta(infoMeta);
        inv.setItem(INFO_SLOT, info);

        ItemStack pane = pane(canClaim ? Material.LIME_STAINED_GLASS_PANE : Material.RED_STAINED_GLASS_PANE);
        for (int i : new int[]{0, 1, 2, 3, 5, 6, 7, 8, 9, 17, 36, 44, 45, 46, 47, 48, 50, 51, 52, 53}) {
            inv.setItem(i, pane);
        }

        ItemStack claim = new ItemStack(canClaim ? Material.EMERALD_BLOCK : Material.REDSTONE_BLOCK);
        ItemMeta claimMeta = claim.getItemMeta();
        if (canClaim) {
            claimMeta.setDisplayName(ChatColor.GREEN + "" + ChatColor.BOLD + "CLAIM REWARD");
            claimMeta.setLore(List.of(
                    ChatColor.GRAY + "Click to claim your day " + ChatColor.YELLOW + nextStreak + ChatColor.GRAY + " reward!"
            ));
        } else {
            claimMeta.setDisplayName(ChatColor.RED + "" + ChatColor.BOLD + "NOT READY");
            claimMeta.setLore(List.of(
                    ChatColor.GRAY + "Come back in " + ChatColor.WHITE + TimeUtil.format(rewardManager.getMillisUntilClaim(data))
            ));
        }
        claim.setItemMeta(claimMeta);
        inv.setItem(CLAIM_SLOT, claim);

        renderPreview(inv, currentStreak, nextStreak);
    }

    private void renderPreview(Inventory inv, int currentStreak, int nextStreak) {
        int previewDays = rewardManager.getPreviewDays();
        int[] slots = previewSlots();
        int firstDay = Math.max(1, currentStreak + 1 - 3);
        for (int i = 0; i < Math.min(previewDays, slots.length); i++) {
            int day = firstDay + i;
            Reward reward = rewardManager.getRewardForStreak(day);
            if (reward == null) continue;
            ItemStack icon;
            if (!reward.getItems().isEmpty()) {
                icon = reward.getItems().get(0).clone();
                icon.setAmount(1);
            } else if (reward.getXp() > 0) {
                icon = new ItemStack(Material.EXPERIENCE_BOTTLE);
            } else {
                icon = new ItemStack(Material.PAPER);
            }
            ItemMeta meta = icon.getItemMeta();
            String prefix;
            if (day == nextStreak) prefix = ChatColor.GREEN + "" + ChatColor.BOLD + "Next Reward";
            else if (rewardManager.isMilestone(day)) prefix = ChatColor.GOLD + "" + ChatColor.BOLD + "MILESTONE Day " + day;
            else prefix = ChatColor.YELLOW + "Day " + day;
            meta.setDisplayName(prefix);
            List<String> lore = new ArrayList<>();
            if (!reward.getCommands().isEmpty()) lore.add(ChatColor.GRAY + "+ " + reward.getCommands().size() + " command reward(s)");
            if (!reward.getItems().isEmpty()) lore.add(ChatColor.GRAY + "+ " + reward.getItems().size() + " item(s)");
            if (reward.getXp() > 0) lore.add(ChatColor.GRAY + "+ " + reward.getXp() + " XP");
            if (day < nextStreak) lore.add(ChatColor.DARK_GRAY + "Already claimed");
            else if (day == nextStreak) lore.add(ChatColor.GREEN + "Up next");
            else lore.add(ChatColor.GRAY + "In " + (day - nextStreak) + " day(s)");
            meta.setLore(lore);
            icon.setItemMeta(meta);
            inv.setItem(slots[i], icon);
        }
    }

    private int[] previewSlots() {
        return new int[]{
                10, 11, 12, 13, 14, 15, 16,
                19, 20, 21, 23, 24, 25,
                28, 29, 30, 31, 32, 33, 34,
                37, 38, 39, 40, 41, 42, 43
        };
    }

    private ItemStack pane(Material material) {
        ItemStack pane = new ItemStack(material);
        ItemMeta meta = pane.getItemMeta();
        meta.setDisplayName(" ");
        pane.setItemMeta(meta);
        return pane;
    }

    public static class RewardsHolder implements InventoryHolder {
        @Override
        public Inventory getInventory() { return null; }
    }
}

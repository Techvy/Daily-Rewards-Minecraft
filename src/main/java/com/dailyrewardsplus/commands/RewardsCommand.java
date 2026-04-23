package com.dailyrewardsplus.commands;

import com.dailyrewardsplus.DailyRewardsPlus;
import com.dailyrewardsplus.data.PlayerData;
import com.dailyrewardsplus.gui.GUIManager;
import com.dailyrewardsplus.manager.MessageManager;
import com.dailyrewardsplus.reward.RewardManager;
import com.dailyrewardsplus.util.TimeUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class RewardsCommand implements CommandExecutor, TabCompleter {

    private final DailyRewardsPlus plugin;
    private final RewardManager rewardManager;
    private final GUIManager guiManager;
    private final MessageManager messages;

    public RewardsCommand(DailyRewardsPlus plugin, RewardManager rewardManager,
                          GUIManager guiManager, MessageManager messages) {
        this.plugin = plugin;
        this.rewardManager = rewardManager;
        this.guiManager = guiManager;
        this.messages = messages;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (!(sender instanceof Player player)) {
                messages.send(sender, "player-only");
                return true;
            }
            if (!player.hasPermission("dailyrewards.use")) {
                messages.send(sender, "no-permission");
                return true;
            }
            guiManager.open(player);
            return true;
        }

        String sub = args[0].toLowerCase();
        switch (sub) {
            case "claim" -> {
                if (!(sender instanceof Player player)) {
                    messages.send(sender, "player-only");
                    return true;
                }
                if (!player.hasPermission("dailyrewards.use")) {
                    messages.send(sender, "no-permission");
                    return true;
                }
                rewardManager.claim(player);
            }
            case "streak" -> {
                if (!(sender instanceof Player player)) {
                    messages.send(sender, "player-only");
                    return true;
                }
                if (!player.hasPermission("dailyrewards.use")) {
                    messages.send(sender, "no-permission");
                    return true;
                }
                PlayerData data = rewardManager.getData(player);
                String time = data.hasEverClaimed()
                        ? TimeUtil.format(rewardManager.getMillisUntilClaim(data))
                        : "now";
                messages.send(player, "streak-info",
                        "streak", String.valueOf(data.getStreak()),
                        "time", time);
            }
            case "reload" -> {
                if (!sender.hasPermission("dailyrewards.admin")) {
                    messages.send(sender, "no-permission");
                    return true;
                }
                plugin.reloadAll();
                messages.send(sender, "reloaded");
            }
            default -> messages.send(sender, "unknown-subcommand");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> base = new ArrayList<>(Arrays.asList("claim", "streak"));
            if (sender.hasPermission("dailyrewards.admin")) base.add("reload");
            String prefix = args[0].toLowerCase();
            List<String> out = new ArrayList<>();
            for (String s : base) if (s.startsWith(prefix)) out.add(s);
            return out;
        }
        return Collections.emptyList();
    }
}

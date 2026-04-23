package com.dailyrewardsplus;

import com.dailyrewardsplus.commands.RewardsCommand;
import com.dailyrewardsplus.data.PlayerDataManager;
import com.dailyrewardsplus.data.YamlPlayerDataManager;
import com.dailyrewardsplus.gui.GUIManager;
import com.dailyrewardsplus.listener.GUIListener;
import com.dailyrewardsplus.listener.PlayerJoinListener;
import com.dailyrewardsplus.manager.BossBarManager;
import com.dailyrewardsplus.manager.MessageManager;
import com.dailyrewardsplus.reward.RewardManager;
import com.dailyrewardsplus.util.PlaceholderHook;
import org.bukkit.plugin.java.JavaPlugin;

public final class DailyRewardsPlus extends JavaPlugin {

    private PlayerDataManager playerDataManager;
    private RewardManager rewardManager;
    private MessageManager messageManager;
    private GUIManager guiManager;
    private BossBarManager bossBarManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.messageManager = new MessageManager(this);
        this.playerDataManager = new YamlPlayerDataManager(this);
        this.rewardManager = new RewardManager(this, playerDataManager, messageManager);
        this.guiManager = new GUIManager(this, rewardManager, messageManager);
        this.bossBarManager = new BossBarManager(this, rewardManager, messageManager);

        RewardsCommand command = new RewardsCommand(this, rewardManager, guiManager, messageManager);
        getCommand("rewards").setExecutor(command);
        getCommand("rewards").setTabCompleter(command);

        getServer().getPluginManager().registerEvents(new GUIListener(guiManager, rewardManager, messageManager), this);
        getServer().getPluginManager().registerEvents(new PlayerJoinListener(bossBarManager), this);

        bossBarManager.start();

        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new PlaceholderHook(this, rewardManager).register();
            getLogger().info("Hooked into PlaceholderAPI.");
        }

        getLogger().info("DailyRewardsPlus enabled.");
    }

    @Override
    public void onDisable() {
        if (bossBarManager != null) bossBarManager.stop();
        if (playerDataManager != null) playerDataManager.saveAll();
        getLogger().info("DailyRewardsPlus disabled.");
    }

    public void reloadAll() {
        reloadConfig();
        messageManager.reload();
        rewardManager.reload();
        bossBarManager.reload();
    }

    public PlayerDataManager getPlayerDataManager() { return playerDataManager; }
    public RewardManager getRewardManager() { return rewardManager; }
    public MessageManager getMessageManager() { return messageManager; }
    public GUIManager getGuiManager() { return guiManager; }
    public BossBarManager getBossBarManager() { return bossBarManager; }
}

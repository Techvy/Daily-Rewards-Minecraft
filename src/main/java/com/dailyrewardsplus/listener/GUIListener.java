package com.dailyrewardsplus.listener;

import com.dailyrewardsplus.gui.GUIManager;
import com.dailyrewardsplus.manager.MessageManager;
import com.dailyrewardsplus.reward.RewardManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

public class GUIListener implements Listener {

    private final GUIManager guiManager;
    private final RewardManager rewardManager;
    private final MessageManager messages;

    public GUIListener(GUIManager guiManager, RewardManager rewardManager, MessageManager messages) {
        this.guiManager = guiManager;
        this.rewardManager = rewardManager;
        this.messages = messages;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof GUIManager.RewardsHolder)) return;
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.getRawSlot() != GUIManager.CLAIM_SLOT) return;

        RewardManager.ClaimResult result = rewardManager.claim(player);
        if (result == RewardManager.ClaimResult.NO_REWARDS_DEFINED) {
            messages.send(player, "invalid-config", "entry", "rewards");
        }
        guiManager.render(player, event.getInventory());
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof GUIManager.RewardsHolder) {
            event.setCancelled(true);
        }
    }
}

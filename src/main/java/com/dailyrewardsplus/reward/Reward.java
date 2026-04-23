package com.dailyrewardsplus.reward;

import org.bukkit.inventory.ItemStack;

import java.util.List;

public class Reward {

    private final int day;
    private final List<String> commands;
    private final List<ItemStack> items;
    private final int xp;
    private final String customMessage;

    public Reward(int day, List<String> commands, List<ItemStack> items, int xp, String customMessage) {
        this.day = day;
        this.commands = commands;
        this.items = items;
        this.xp = xp;
        this.customMessage = customMessage;
    }

    public int getDay() { return day; }
    public List<String> getCommands() { return commands; }
    public List<ItemStack> getItems() { return items; }
    public int getXp() { return xp; }
    public String getCustomMessage() { return customMessage; }
}

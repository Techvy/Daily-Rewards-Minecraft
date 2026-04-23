package com.dailyrewardsplus.manager;

import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.Plugin;

public class MessageManager {

    private final Plugin plugin;
    private String prefix = "";

    public MessageManager(Plugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        ConfigurationSection section = plugin.getConfig().getConfigurationSection("messages");
        this.prefix = color(section != null ? section.getString("prefix", "") : "");
    }

    public String color(String input) {
        if (input == null) return "";
        return ChatColor.translateAlternateColorCodes('&', input);
    }

    public String raw(String key) {
        ConfigurationSection section = plugin.getConfig().getConfigurationSection("messages");
        if (section == null) return key;
        return color(section.getString(key, key));
    }

    public String get(String key) {
        return prefix + raw(key);
    }

    public String get(String key, String... replacements) {
        String msg = get(key);
        if (replacements.length % 2 != 0) return msg;
        for (int i = 0; i < replacements.length; i += 2) {
            msg = msg.replace("%" + replacements[i] + "%", replacements[i + 1]);
        }
        return msg;
    }

    public void send(CommandSender to, String key, String... replacements) {
        to.sendMessage(get(key, replacements));
    }
}

package com.dailyrewardsplus.data;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.io.File;
import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

public class YamlPlayerDataManager implements PlayerDataManager {

    private final Plugin plugin;
    private final File dataFolder;
    private final ConcurrentHashMap<UUID, PlayerData> cache = new ConcurrentHashMap<>();

    public YamlPlayerDataManager(Plugin plugin) {
        this.plugin = plugin;
        this.dataFolder = new File(plugin.getDataFolder(), "playerdata");
        if (!dataFolder.exists() && !dataFolder.mkdirs()) {
            plugin.getLogger().warning("Failed to create playerdata folder.");
        }
    }

    private File fileFor(UUID uuid) {
        return new File(dataFolder, uuid + ".yml");
    }

    @Override
    public PlayerData load(UUID uuid) {
        return cache.computeIfAbsent(uuid, this::readFromDisk);
    }

    private PlayerData readFromDisk(UUID uuid) {
        File file = fileFor(uuid);
        if (!file.exists()) {
            return new PlayerData(uuid);
        }
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
        long lastClaim = cfg.getLong("last-claim", 0L);
        int streak = cfg.getInt("streak", 0);
        return new PlayerData(uuid, lastClaim, streak);
    }

    @Override
    public void save(PlayerData data) {
        File file = fileFor(data.getUuid());
        YamlConfiguration cfg = new YamlConfiguration();
        cfg.set("last-claim", data.getLastClaim());
        cfg.set("streak", data.getStreak());
        try {
            cfg.save(file);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to save data for " + data.getUuid(), e);
        }
    }

    @Override
    public void saveAsync(PlayerData data) {
        new BukkitRunnable() {
            @Override
            public void run() {
                save(data);
            }
        }.runTaskAsynchronously(plugin);
    }

    @Override
    public void saveAll() {
        for (PlayerData data : cache.values()) {
            save(data);
        }
    }
}

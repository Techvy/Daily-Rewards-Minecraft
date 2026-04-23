package com.dailyrewardsplus.data;

import java.util.UUID;

public class PlayerData {

    private final UUID uuid;
    private long lastClaim;
    private int streak;

    public PlayerData(UUID uuid) {
        this(uuid, 0L, 0);
    }

    public PlayerData(UUID uuid, long lastClaim, int streak) {
        this.uuid = uuid;
        this.lastClaim = lastClaim;
        this.streak = streak;
    }

    public UUID getUuid() { return uuid; }

    public long getLastClaim() { return lastClaim; }
    public void setLastClaim(long lastClaim) { this.lastClaim = lastClaim; }

    public int getStreak() { return streak; }
    public void setStreak(int streak) { this.streak = streak; }

    public boolean hasEverClaimed() { return lastClaim > 0; }
}

package com.dailyrewardsplus.data;

import java.util.UUID;


public interface PlayerDataManager {

    PlayerData load(UUID uuid);

    void save(PlayerData data);

    void saveAsync(PlayerData data);

    void saveAll();
}

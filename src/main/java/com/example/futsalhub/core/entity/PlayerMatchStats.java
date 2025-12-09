package com.example.futsalhub.core.entity;

import org.bson.types.ObjectId;
import java.util.Map;

public class PlayerMatchStats {
    private ObjectId playerId;
    private Map<String, Integer> stats;

    public PlayerMatchStats(ObjectId playerId, Map<String, Integer> stats) {
        this.playerId = playerId;
        this.stats = stats;
    }

    public ObjectId getPlayerId() {
        return playerId;
    }

    public Map<String, Integer> getStats() {
        return stats;
    }

    public void setStat(String key, Integer value) {
        stats.put(key, value);
    }

    public int getStat(String key) {
        return stats.getOrDefault(key, 0);
    }
}


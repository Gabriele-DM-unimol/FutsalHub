package com.example.futsalhub.core.entity;

import java.util.List;

public class MatchTeam {
    private List<PlayerMatchStats> playersStats;
    private int score;

    public MatchTeam(List<PlayerMatchStats> playersStats, int score) {
        this.playersStats = playersStats;
        this.score = score;
    }

    public List<PlayerMatchStats> getPlayersStats() {
        return playersStats;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    // Trova PlayerMatchStats di uno specifico playerId
    public PlayerMatchStats getPlayerById(String playerId) {
        for (PlayerMatchStats p : playersStats) {
            if (p.getPlayerId().toHexString().equals(playerId)) {
                return p;
            }
        }
        return null; // Non trovato
    }
}

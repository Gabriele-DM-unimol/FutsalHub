package com.example.futsalhub.core.entity;

import com.example.futsalhub.core.repository.PlayersRepository;

import java.util.ArrayList;

public class Player {
    private String name;
    private final String id;
    private double score;
    private int goals;
    private int saves;
    private int assists;
    private int hardFouls;
    private int softFouls;
    private int matchesPlayed;
    private ArrayList<String> roles;

    public Player(String id, String name, double score, int goals, int saves, int assists, int hardFouls, int softFouls, int matchesPlayed, ArrayList<String> roles) {
        this.id = id;
        this.name = name;
        this.score = score;
        this.goals = goals;
        this.saves = saves;
        this.assists = assists;
        this.hardFouls = hardFouls;
        this.softFouls = softFouls;
        this.matchesPlayed = matchesPlayed;
        this.roles = roles;
    }
    // Getters and Setters
    public String getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public double getScore() {
        return this.score;
    }

    public int getGoals() {
        return this.goals;
    }

    public int getSaves() {
        return this.saves;
    }

    public int getAssists() {
        return this.assists;
    }

    public int getHardFouls() {
        return this.hardFouls;
    }

    public int getSoftFouls() {
        return this.softFouls;
    }

    public int getMatchesPlayed() {
        return this.matchesPlayed;
    }

    public ArrayList<String> getRoles() {
        return this.roles;
    }

    public void updateScore(double updateScore, PlayersRepository repository) {
        if (-updateScore > this.score || updateScore + this.score > 100) {
            throw new IllegalArgumentException("Lo score deve essere tra 0 e 100.");
        }
        this.score += updateScore; // Aggiorna in memoria
        repository.updatePlayerScore(this); // Aggiorna nel database
    }

    public void updateGoals(int updateGoals, PlayersRepository repository) {
        if (updateGoals < 0) {
            throw new IllegalArgumentException("Non puoi sottrarre goal.");
        }
        this.goals += updateGoals;
        repository.updatePlayerGoals(this); // Aggiorna nel database
    }

    public void updateSaves(int updateSaves, PlayersRepository repository) {
        if (updateSaves < 0) {
            throw new IllegalArgumentException("Non puoi sottrarre salvataggi.");
        }
        this.saves += updateSaves;
        repository.updatePlayerSaves(this); // Aggiorna nel database
    }

    public void updateAssists(int updateAssists, PlayersRepository repository) {
        if (updateAssists < 0) {
            throw new IllegalArgumentException("Non puoi sottrarre assist.");
        }
        this.assists += updateAssists;
        repository.updatePlayerAssists(this); // Aggiorna nel database
    }

    public void updateHardFouls(int updateHardFouls, PlayersRepository repository) {
        if (updateHardFouls < 0) {
            throw new IllegalArgumentException("Non puoi sottrarre falli duri.");
        }
        this.hardFouls += updateHardFouls;
        repository.updatePlayerHardFouls(this); // Aggiorna nel database
    }

    public void updateSoftFouls(int updateSoftFouls, PlayersRepository repository) {
        if (updateSoftFouls < 0) {
            throw new IllegalArgumentException("Non puoi sottrarre falli leggeri.");
        }
        this.softFouls += updateSoftFouls;
        repository.updatePlayerSoftFouls(this); // Aggiorna nel database
    }

    public void updateMatchesPlayed(int update) {
        this.matchesPlayed += update;
    }

}

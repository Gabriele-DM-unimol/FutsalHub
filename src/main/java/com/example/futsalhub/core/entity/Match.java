package com.example.futsalhub.core.entity;

import org.bson.types.ObjectId;

import java.util.Date;

public class Match {
    private ObjectId id;
    private MatchTeam matchTeam1;
    private MatchTeam matchTeam2;
    private Date date;
    private String notes;

    public Match(ObjectId id, Date date, MatchTeam team1, MatchTeam team2, String notes) {
        this.id = id;
        this.date = date;
        this.matchTeam1 = team1;
        this.matchTeam2 = team2;
        this.notes = notes;
    }

    public ObjectId getId() {
        return id;
    }

    public Date getDate() {
        return date;
    }

    public MatchTeam getTeam1() {
        return matchTeam1;
    }

    public MatchTeam getTeam2() {
        return matchTeam2;
    }

    public String getNotes() {
        return notes;
    }

}

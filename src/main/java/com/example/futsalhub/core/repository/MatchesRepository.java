package com.example.futsalhub.core.repository;

import com.example.futsalhub.core.entity.*;
import com.mongodb.client.MongoCollection;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static com.mongodb.client.model.Filters.eq;

public class MatchesRepository {
    private final MongoCollection<Document> matchesCollection;
    private final ObjectId groupId;

    public MatchesRepository(String groupId) {
        this.groupId = new ObjectId(groupId);
        Document query = new Document("groupId", this.groupId);
        this.matchesCollection = DbConfig.getInstance().getCollection("matches");
    }

    private ArrayList<PlayerMatchStats> getPlayersMatchStatsFromDocument(Document doc, String teamKey) {
        ArrayList<PlayerMatchStats> playersStats = new ArrayList<>();
        Document teamDoc = doc.get(teamKey, Document.class);

        if (teamDoc != null) {
            List<Document> playersList = (List<Document>) teamDoc.get("players");

            for (Document playerDoc : playersList) {
                ObjectId playerId = playerDoc.getObjectId("playerId");

                Map<String, Integer> stats = Map.of(
                        "goals", playerDoc.getInteger("goals", 0),
                        "assists", playerDoc.getInteger("assists", 0),
                        "softFouls", playerDoc.getInteger("softFouls", 0),
                        "hardFouls", playerDoc.getInteger("hardFouls", 0),
                        "saves", playerDoc.getInteger("saves", 0)
                );

                playersStats.add(new PlayerMatchStats(playerId, stats));
            }
        }

        return playersStats;
    }

    public List<Match> getAllMatches() {
        List<Match> allMatches = matchesCollection.find(new Document("groupId", this.groupId))
                .map(doc -> {
                    ObjectId id = doc.getObjectId("_id");
                    ArrayList<PlayerMatchStats> playersMatchStatsTeam1 = getPlayersMatchStatsFromDocument(doc, "team1");
                    ArrayList<PlayerMatchStats> playersMatchStatsTeam2 = getPlayersMatchStatsFromDocument(doc, "team2");
                    int team1Score = doc.get("team1", Document.class).getInteger("score", 0);
                    int team2Score = doc.get("team2", Document.class).getInteger("score", 0);
                    MatchTeam team1 = new MatchTeam(playersMatchStatsTeam1, team1Score);
                    MatchTeam team2 = new MatchTeam(playersMatchStatsTeam2, team2Score);
                    Date date = doc.getDate("date");
                    String notes = doc.getString("notes");
                    return new Match(id, date, team1, team2, notes);
                })
                .into(new ArrayList<>());

        return allMatches;
    }

    public void deleteMatch(ObjectId id) {
        Document query = new Document("_id", id).append("groupId", this.groupId);
        matchesCollection.deleteOne(query);
    }

    public void insertMatch(Match newMatch) {
        // Costruzione della lista dei player per il Team 1
        List<Document> team1Players = new ArrayList<>();
        for (PlayerMatchStats playerStats : newMatch.getTeam1().getPlayersStats()) {
            Document playerDoc = new Document("playerId", playerStats.getPlayerId())
                    .append("goals", playerStats.getStats().get("goals"))
                    .append("assists", playerStats.getStats().get("assists"))
                    .append("softFouls", playerStats.getStats().get("softFouls"))
                    .append("hardFouls", playerStats.getStats().get("hardFouls"))
                    .append("saves", playerStats.getStats().get("saves"));
            team1Players.add(playerDoc);
            aggiornaScoreGiocatore(playerStats);
        }

        Document team1Doc = new Document("players", team1Players)
                .append("score", newMatch.getTeam1().getScore());

        // Costruzione della lista dei player per il Team 2
        List<Document> team2Players = new ArrayList<>();
        for (PlayerMatchStats playerStats : newMatch.getTeam2().getPlayersStats()) {
            Document playerDoc = new Document("playerId", playerStats.getPlayerId())
                    .append("goals", playerStats.getStats().get("goals"))
                    .append("assists", playerStats.getStats().get("assists"))
                    .append("softFouls", playerStats.getStats().get("softFouls"))
                    .append("hardFouls", playerStats.getStats().get("hardFouls"))
                    .append("saves", playerStats.getStats().get("saves"));
            team2Players.add(playerDoc);
            aggiornaScoreGiocatore(playerStats);

        }

        Document team2Doc = new Document("players", team2Players)
                .append("score", newMatch.getTeam2().getScore());

        // Documento finale del match
        Document matchDoc = new Document("groupId", this.groupId)
                .append("team1", team1Doc)
                .append("team2", team2Doc)
                .append("date", newMatch.getDate())
                .append("notes", newMatch.getNotes());

        // Inserimento nel database
        matchesCollection.insertOne(matchDoc);
    }

    private void aggiornaScoreGiocatore(PlayerMatchStats stats) {
        ObjectId playerId = stats.getPlayerId();
        MongoCollection<Document> playersCollection = DbConfig.getInstance().getCollection("players");
        Document giocatoreDoc = playersCollection.find(eq("_id", playerId)).first();
        if (giocatoreDoc == null) {
            return;
        }

        double currentScore = giocatoreDoc.getDouble("score");
        List<String> roles = giocatoreDoc.getList("roles", String.class);
        boolean isDefender = roles.contains("difensore");

        Map<String, Integer> s = stats.getStats();

        // Statistiche
        int goals = s.getOrDefault("goals", 0);
        int assists = s.getOrDefault("assists", 0);
        int saves = s.getOrDefault("saves", 0);
        int softFouls = s.getOrDefault("softFouls", 0);
        int hardFouls = s.getOrDefault("hardFouls", 0);

        // Calcolo incremento score
        double increment = 0;
        increment += goals * 1.0;
        increment += assists * 0.5;
        increment += saves * 0.3;

        // Penalità
        increment -= softFouls * (isDefender ? 0.1 : 0.3);
        increment -= hardFouls * (isDefender ? 0.3 : 0.7);

        // Score finale (compreso tra 0 e 100)
        double nuovoScore = Math.max(0, Math.min(100, currentScore + increment));

        playersCollection.updateOne(
                eq("_id", playerId),
                new Document("$set", new Document("score", nuovoScore))
        );
    }
}

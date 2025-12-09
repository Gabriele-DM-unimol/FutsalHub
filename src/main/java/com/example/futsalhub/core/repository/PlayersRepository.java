package com.example.futsalhub.core.repository;

import com.mongodb.client.AggregateIterable;
import com.mongodb.client.MongoCollection;
import org.bson.Document;
import com.example.futsalhub.core.entity.*;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static com.mongodb.client.model.Accumulators.sum;
import static com.mongodb.client.model.Aggregates.*;
import static com.mongodb.client.model.Filters.eq;

public class PlayersRepository {
    private final MongoCollection<Document> playersCollection;
    private final ObjectId groupId;

    public PlayersRepository(String groupId) {
        this.groupId = new ObjectId(groupId);
        Document query = new Document("groupId", this.groupId);
        this.playersCollection = DbConfig.getInstance().getCollection("players");
    }

    // Recupera tutti i giocatori
    public List<Player> getAllPlayer() {
        List<Player> allPlayers = new ArrayList<>();
        Document query = new Document("groupId", this.groupId);
        for (Document doc : playersCollection.find(query)) {
            String id = doc.getObjectId("_id").toHexString();
            String name = doc.getString("name");
            double score = doc.getDouble("score");
            int goals = getTotalStatForPlayer(doc.getObjectId("_id"), "goals");
            int assists = getTotalStatForPlayer(doc.getObjectId("_id"), "assists");
            int saves = getTotalStatForPlayer(doc.getObjectId("_id"), "saves");
            int softFouls = getTotalStatForPlayer(doc.getObjectId("_id"), "softFouls");
            int hardFouls = getTotalStatForPlayer(doc.getObjectId("_id"), "hardFouls");
            int matchesPlayed = getMatchesPlayedForPlayer(doc.getObjectId("_id"));

            ArrayList<String> roles = (ArrayList<String>) doc.getList("roles", String.class);
            allPlayers.add(new Player(id, name, score, goals, saves, assists, hardFouls, softFouls, matchesPlayed, roles));
        }
        return allPlayers;
    }

    private int getTotalStatForPlayer(ObjectId playerId, String field) {
        List<Bson> pipeline = Arrays.asList(
                match(eq("groupId", this.groupId)),
                project(new Document("allPlayers",
                        new Document("$concatArrays", Arrays.asList("$team1.players", "$team2.players"))
                )),
                unwind("$allPlayers"),
                match(eq("allPlayers.playerId", playerId)),
                group("$allPlayers.playerId", sum("total", "$allPlayers." + field))
        );

        AggregateIterable<Document> result = DbConfig.getInstance()
                .getCollection("matches")
                .aggregate(pipeline);

        Document doc = result.first();
        return (doc != null) ? doc.getInteger("total") : 0;
    }

    // Metodo per contare le partite giocate
    private int getMatchesPlayedForPlayer(ObjectId playerId) {
        List<Bson> pipeline = Arrays.asList(
                match(eq("groupId", this.groupId)),
                project(new Document("allPlayers",
                        new Document("$concatArrays", Arrays.asList("$team1.players", "$team2.players"))
                )),
                unwind("$allPlayers"),
                match(eq("allPlayers.playerId", playerId)),
                group("$_id", sum("count", 1))
        );

        AggregateIterable<Document> result = DbConfig.getInstance()
                .getCollection("matches")
                .aggregate(pipeline);

        Document doc = result.first();
        return (doc != null) ? doc.getInteger("count") : 0;
    }

    public Player insertPlayer(String playerName, int score, ArrayList<String> roles) {
        Document newPlayerDoc = new Document("name", playerName)
                .append("roles", roles)
                .append("score", (double) score)
                .append("groupId", this.groupId);
        playersCollection.insertOne(newPlayerDoc);
        String id = newPlayerDoc.getObjectId("_id").toHexString();
        return new Player(id, playerName, (double) score, 0, 0, 0, 0, 0, 0, roles);
    }

    public void deletePlayer(Player playerToRemove) {
        if (playerToRemove == null) {
            throw new IllegalArgumentException("Player to remove cannot be null");
        }
        ObjectId objectId = new ObjectId(playerToRemove.getId());
        Document query = new Document("_id", objectId);
        playersCollection.deleteOne(query);
    }

    public void updatePlayerScore(Player player) {
        if (player == null) {
            throw new IllegalArgumentException("Player cannot be null");
        }
        Document updatedPlayer = new Document("score", player.getScore());
        playersCollection.updateOne(new Document("_id", new ObjectId(player.getId())), new Document("$set", updatedPlayer));
    }

    public void updatePlayerGoals(Player player) {
        if (player == null) {
            throw new IllegalArgumentException("Player cannot be null");
        }
        Document updatedPlayer = new Document("goals", player.getGoals());
        playersCollection.updateOne(new Document("_id", new ObjectId(player.getId())), new Document("$set", updatedPlayer));
    }

    public void updatePlayerSaves(Player player) {
        if (player == null) {
            throw new IllegalArgumentException("Player cannot be null");
        }
        Document updatedPlayer = new Document("saves", player.getSaves());
        playersCollection.updateOne(new Document("_id", new ObjectId(player.getId())), new Document("$set", updatedPlayer));
    }

    public void updatePlayerAssists(Player player) {
        if (player == null) {
            throw new IllegalArgumentException("Player cannot be null");
        }
        Document updatedPlayer = new Document("assists", player.getAssists());
        playersCollection.updateOne(new Document("_id", new ObjectId(player.getId())), new Document("$set", updatedPlayer));
    }


    public void updatePlayerHardFouls(Player player) {
        if (player == null) {
            throw new IllegalArgumentException("Player cannot be null");
        }
        Document updatedPlayer = new Document("hardFouls", player.getHardFouls());
        playersCollection.updateOne(new Document("_id", new ObjectId(player.getId())), new Document("$set", updatedPlayer));
    }

    public void updatePlayerSoftFouls(Player player) {
        if (player == null) {
            throw new IllegalArgumentException("Player cannot be null");
        }
        Document updatedPlayer = new Document("softFouls", player.getSoftFouls());
        playersCollection.updateOne(new Document("_id", new ObjectId(player.getId())), new Document("$set", updatedPlayer));
    }

}

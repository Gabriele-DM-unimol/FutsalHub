package com.example.futsalhub.core.repository;

import com.example.futsalhub.core.entity.User;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import org.bson.Document;
import java.security.MessageDigest;
import java.util.Base64;

public class UsersRepository {
    private final MongoCollection<Document> usersCollection;

    public UsersRepository() {
        // Sfruttiamo il tuo DbConfig per agganciarci alla collezione "users"
        this.usersCollection = DbConfig.getInstance().getCollection("users");
    }

    public void register(String username, String password) {
        String securePassword = hashPassword(password);

        Document doc = new Document("username", username)
                .append("password", securePassword);
        usersCollection.insertOne(doc);
    }

    public User login(String username, String password) {
        String securePassword = hashPassword(password);

        Document doc = usersCollection.find(Filters.and(
                Filters.eq("username", username),
                Filters.eq("password", securePassword)
        )).first();

        if (doc != null) {
            return new User(doc.getObjectId("_id").toString(), doc.getString("username"));
        }
        return null;
    }

    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("Errore durante l'hashing", e);
        }
    }
}
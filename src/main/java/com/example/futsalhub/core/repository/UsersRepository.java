package com.example.futsalhub.core.repository;

import com.example.futsalhub.core.entity.User;
import com.mongodb.client.MongoCollection;
import org.bson.Document;
import java.security.MessageDigest;
import java.util.Base64;

public class UsersRepository {
    private final MongoCollection<Document> usersCollection;

    public UsersRepository() {
        // Sfruttiamo il tuo DbConfig per agganciarci alla collezione "users"
        this.usersCollection = DbConfig.getInstance().getCollection("users");
    }

    /**
     * Crea un nuovo utente nel database.
     */
    public void register(String username, String password) {
        Document newUser = new Document("username", username)
                .append("password", password); // TODO: In futuro qui metteremo la crittografia
        usersCollection.insertOne(newUser);
    }

    /**
     * Verifica le credenziali e restituisce l'oggetto User se corrette.
     */
    public User login(String username, String password) {
        // Cerchiamo un documento che abbia sia lo username che la password corrispondenti
        Document query = new Document("username", username)
                .append("password", password);

        Document result = usersCollection.find(query).first();

        if (result != null) {
            String id = result.getObjectId("_id").toHexString();
            String foundUsername = result.getString("username");
            return new User(id, foundUsername);
        }

        return null; // Credenziali sbagliate o utente inesistente
    }

    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("Errore durante l'hashing", e);
        }
    }
}
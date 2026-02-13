package com.example.futsalhub.core.repository;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.MongoException;
import com.mongodb.ServerApi;
import com.mongodb.ServerApiVersion;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.util.logging.Level;
import java.util.logging.Logger;

public class DbConfig {
    private static final Logger MONGO_LOGGER = Logger.getLogger("org.mongodb.driver");
    private static DbConfig instance;
    private MongoClient mongoClient;
    private MongoDatabase database;

    // Nome database costante
    private static final String DATABASE_NAME = "futsal_hub";

    // Costruttore privato per Singleton
    private DbConfig() {
        MONGO_LOGGER.setLevel(Level.SEVERE);
        String connectionString = "mongodb+srv://App:aj73vvwGSesj7viQ@cluster0.ip91loh.mongodb.net/?retryWrites=true&w=majority&appName=Cluster0";

        ServerApi serverApi = ServerApi.builder()
                .version(ServerApiVersion.V1)
                .build();

        MongoClientSettings settings = MongoClientSettings.builder()
                .applyConnectionString(new ConnectionString(connectionString))
                .serverApi(serverApi)
                .build();

        mongoClient = MongoClients.create(settings);
        database = mongoClient.getDatabase(DATABASE_NAME);

        // Ping per verificare la connessione
        try {
            String name = database.getName();
            //System.out.println("Db:"+name+" You successfully connected to MongoDB!");
        } catch (MongoException e) {
            e.printStackTrace();
        }
    }

    // Metodo per ottenere l'istanza Singleton
    public static synchronized DbConfig getInstance() {
        if (instance == null) {
            instance = new DbConfig();
        }
        return instance;
    }

    // Metodo per ottenere una collezione specifica
    public MongoCollection<Document> getCollection(String collectionName) {
        return database.getCollection(collectionName);
    }

    // Metodo opzionale per chiudere il client
    public void close() {
        if (mongoClient != null) {
            mongoClient.close();
        }
    }
}

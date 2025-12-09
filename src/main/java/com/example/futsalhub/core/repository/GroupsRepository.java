package com.example.futsalhub.core.repository;
import com.example.futsalhub.core.entity.*;
import com.mongodb.client.MongoCollection;
import java.util.*;
import org.bson.Document;
import org.bson.types.ObjectId;

public class GroupsRepository {
    private final MongoCollection<Document> groupsCollection = DbConfig.getInstance().getCollection("groups");


    // Recupera tutti i gruppi
    public List<Group> getAllGroups() {
        List<Group> allGroups = new ArrayList<>();
        for (Document doc : groupsCollection.find()) {
            String id = doc.getObjectId("_id").toHexString();
            String name = doc.getString("name");
            allGroups.add(new Group(id, name));
        }
        return allGroups;
    }


    // Aggiorna nome gruppo
    public void updateGroup(Group group, String newName) {
        Document updatedGroup = new Document("name", newName);
        groupsCollection.updateOne(new Document("_id", new org.bson.types.ObjectId(group.getId())), new Document("$set", updatedGroup));
        group.setName(newName);
    }

    // Inserisce un nuovo gruppo
    public Group insertGroup(String groupName) {
        Document newGroupDoc = new Document("name", groupName);
        groupsCollection.insertOne(newGroupDoc);
        String id = newGroupDoc.getObjectId("_id").toHexString();
        return new Group(id, groupName);
    }

    // Elimina un gruppo per ID
    public void deleteGroup(String groupId) {
            ObjectId objectId = new ObjectId(groupId); // Converte l'ID in ObjectId
            Document query = new Document("_id", objectId);
            groupsCollection.deleteOne(query);

    }

}

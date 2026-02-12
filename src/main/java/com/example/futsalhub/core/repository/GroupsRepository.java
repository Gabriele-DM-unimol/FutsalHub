package com.example.futsalhub.core.repository;

import com.example.futsalhub.core.entity.*;
import com.mongodb.client.MongoCollection;
import java.util.*;
import org.bson.Document;
import org.bson.types.ObjectId;
import static com.mongodb.client.model.Filters.eq;

public class GroupsRepository {
    private final MongoCollection<Document> groupsCollection = DbConfig.getInstance().getCollection("groups");

    public List<Group> getAllGroups(String userId) {
        List<Group> userGroups = new ArrayList<>();
        for (Document doc : groupsCollection.find(eq("ownerId", userId))) {
            String id = doc.getObjectId("_id").toHexString();
            String name = doc.getString("name");
            String ownerId = doc.getString("ownerId");
            userGroups.add(new Group(id, name, ownerId));
        }
        return userGroups;
    }

    public Group insertGroup(String groupName, String userId) {
        Document newGroupDoc = new Document("name", groupName)
                .append("ownerId", userId);

        groupsCollection.insertOne(newGroupDoc);
        String id = newGroupDoc.getObjectId("_id").toHexString();
        return new Group(id, groupName, userId);
    }

    public void updateGroup(Group group, String newName) {
        Document updatedGroup = new Document("name", newName);
        groupsCollection.updateOne(new Document("_id", new ObjectId(group.getId())), new Document("$set", updatedGroup));
        group.setName(newName);
    }

    public void deleteGroup(String groupId) {
        ObjectId objectId = new ObjectId(groupId);
        groupsCollection.deleteOne(new Document("_id", objectId));
    }
}
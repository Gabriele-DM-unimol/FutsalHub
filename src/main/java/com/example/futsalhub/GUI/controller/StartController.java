package com.example.futsalhub.GUI.controller;

import com.example.futsalhub.GUI.SceneManager;
import com.example.futsalhub.core.entity.Group;
import com.example.futsalhub.core.entity.UserSession;
import com.example.futsalhub.core.repository.GroupsRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class StartController {

    private static final Logger log = LoggerFactory.getLogger(StartController.class);
    @FXML private VBox gruppiBox;
    private SceneManager sceneManager;
    private final GroupsRepository groupRepo = new GroupsRepository();

    public void setSceneManager(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
    }

    @FXML
    private void handleLogout() {
        UserSession.getInstance().setLoggedUser(null);
        try {
            sceneManager.showLoginScene();
        } catch (Exception e) {
            e.printStackTrace();

        }
    }

    @FXML
    public void initialize() {
        loadGroups();
    }

    private void loadGroups() {
        gruppiBox.getChildren().clear();

        String currentUserId = UserSession.getInstance().getLoggedUser().getId();
        List<Group> groups = groupRepo.getAllGroups(currentUserId);

        for (Group g : groups) {
            Button btn = new Button(g.getName());
            btn.setOnAction(evt -> {
                try {
                    sceneManager.showGroupMenu(g);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
            gruppiBox.getChildren().add(btn);
        }

        Button plus = new Button("➕ Nuovo gruppo");
        plus.setOnAction(evt -> {
            try {
                sceneManager.AddGroup();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        gruppiBox.getChildren().add(plus);
    }
}
package com.example.futsalhub.GUI.controller;

import com.example.futsalhub.GUI.SceneManager;
import com.example.futsalhub.core.entity.Group;
import com.example.futsalhub.core.repository.GroupsRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

public class StartController {

    private static final Logger log = LoggerFactory.getLogger(StartController.class);
    @FXML private VBox gruppiBox;
    private SceneManager sceneManager;

    public void setSceneManager(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
    }


    private final GroupsRepository groupRepo = new GroupsRepository();

    @FXML
    public void initialize() {
        loadGroups();
    }

    private void loadGroups() {
        gruppiBox.getChildren().clear();
        List<Group> groups = groupRepo.getAllGroups();

        for (Group g : groups) {
            Button btn = new Button(g.getName());
            btn.setOnAction(evt -> {
                log.info("Hai selezionato: {}", g.getName());
                try {
                    sceneManager.showGroupMenu(g); // Usa il SceneManager ricevuto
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

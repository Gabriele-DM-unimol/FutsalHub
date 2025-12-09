package com.example.futsalhub.GUI.controller;

import com.example.futsalhub.GUI.SceneManager;
import com.example.futsalhub.core.entity.Group;
import com.example.futsalhub.core.repository.GroupsRepository;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class GroupController {

    @FXML
    private Label lblGroupName;
    private Group group;
    private SceneManager sceneManager;

    public void setSceneManager(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
    }

    @FXML

    public void setGroup(Group group) {
        this.group = group;
        lblGroupName.setText(group.getName()); // Mostra il nome del gruppo
    }

    @FXML
    private TextField groupNameField;
    @FXML
    private Label successLabel;

    @FXML
    private void handleCreateGroup() {
        String groupName = groupNameField.getText().trim();

        if (groupName.isEmpty()) {
            successLabel.setText("❌ Inserisci un nome valido.");
            successLabel.setStyle("-fx-text-fill: red;");
            successLabel.setVisible(true);
            return;
        }

        GroupsRepository repo = new GroupsRepository();
        repo.insertGroup(groupName);
        successLabel.setText("✅ Gruppo "+ groupName + " creato con successo!");
        successLabel.setStyle("-fx-text-fill: #00C853;");
        successLabel.setVisible(true);

        groupNameField.clear();
    }

    @FXML
    private void TornaMenu() {

        try {
            // Torna al menu principale
            sceneManager.showStartMenu();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void gestisciGiocatori() {
        try {
            sceneManager.showPlayers(group);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void gestisciPartite() {
        try {
            sceneManager.showMatchManagement(group);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    @FXML
    public void eliminaGruppo(ActionEvent actionEvent) {
        if (group == null) {
            System.out.println("Nessun gruppo selezionato per l'eliminazione.");
            return;
        }

        String confirmationMessage = "Sei sicuro di voler eliminare il gruppo '" + group.getName() + "'? Questa azione non può essere annullata.";

        // Crea un'istanza di Alert
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.CONFIRMATION);
        alert.setTitle("Conferma eliminazione");
        alert.setHeaderText(null);
        alert.setContentText(confirmationMessage);

        // Mostra il dialogo e attendi la risposta
        boolean confirmed = alert.showAndWait().orElse(javafx.scene.control.ButtonType.CANCEL) == javafx.scene.control.ButtonType.OK;

        if (!confirmed) {
            return; // L'utente ha annullato l'operazione
        }

        GroupsRepository repo = new GroupsRepository();
        repo.deleteGroup(group.getId());

        // Torna al menu principale dopo l'eliminazione
        try {
            sceneManager.showStartMenu();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void visualizzaStatistiche(ActionEvent actionEvent) {
        try {
            sceneManager.showStatistics(group);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

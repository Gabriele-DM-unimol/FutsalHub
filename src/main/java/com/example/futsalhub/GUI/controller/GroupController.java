package com.example.futsalhub.GUI.controller;

import com.example.futsalhub.GUI.SceneManager;
import com.example.futsalhub.core.entity.Group;
import com.example.futsalhub.core.entity.UserSession; // IMPORTANTE: Aggiungi questo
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

    @SuppressWarnings("PMD.UnusedPrivateMethod")
    @FXML
    private void handleCreateGroup() {
        String groupName = groupNameField.getText().trim();

        if (groupName.isEmpty()) {
            successLabel.setText("❌ Inserisci un nome valido.");
            successLabel.setStyle("-fx-text-fill: red;");
            successLabel.setVisible(true);
            return;
        }

        // --- MODIFICA QUI ---
        // Recuperiamo l'ID dell'utente loggato dalla sessione
        String currentUserId = UserSession.getInstance().getLoggedUser().getId();

        GroupsRepository repo = new GroupsRepository();
        // Passiamo sia il nome del gruppo che l'ID dell'utente
        repo.insertGroup(groupName, currentUserId);

        successLabel.setText("✅ Gruppo " + groupName + " creato con successo!");
        successLabel.setStyle("-fx-text-fill: #00C853;");
        successLabel.setVisible(true);

        groupNameField.clear();
    }

    @SuppressWarnings("PMD.UnusedPrivateMethod")
    @FXML
    private void tornaMenu() {
        try {
            // Torna al menu principale
            sceneManager.showStartMenu();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("PMD.UnusedPrivateMethod")
    @FXML
    private void gestisciGiocatori() {
        try {
            sceneManager.showPlayers(group);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("PMD.UnusedPrivateMethod")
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

        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.CONFIRMATION);
        alert.setTitle("Conferma eliminazione");
        alert.setHeaderText(null);
        alert.setContentText(confirmationMessage);

        boolean confirmed = alert.showAndWait().orElse(javafx.scene.control.ButtonType.CANCEL) == javafx.scene.control.ButtonType.OK;

        if (!confirmed) {
            return;
        }

        GroupsRepository repo = new GroupsRepository();
        repo.deleteGroup(group.getId());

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
package com.example.futsalhub.GUI.controller;

import com.example.futsalhub.GUI.SceneManager;
import com.example.futsalhub.core.entity.Group;
import com.example.futsalhub.core.entity.Player;
import com.example.futsalhub.core.repository.PlayersRepository;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;

public class PlayerController {

    private Group group;
    private List<Player> players = new ArrayList<>();
    private SceneManager sceneManager;
    private PlayersRepository repo;
    private final List<String> availableRoles = List.of("portiere", "difensore", "ala", "regista", "pivot");
    @FXML
    private VBox rolesCheckboxContainer;
    @FXML
    private Label successLabel;
    @FXML
    private Label lblGroupName;
    @FXML
    private ListView<String> playerListView;
    @FXML
    private Button save;
    @FXML
    private FlowPane playersContainer;

    @FXML
    public void setSceneManager(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
    }

    @FXML
    public void setGroupAdd(Group group) {
        this.group = group;
        repo = new PlayersRepository(group.getId());
        if (lblGroupName != null && group != null) {
            lblGroupName.setText("➕👥 " + this.group.getName());
        } else {
            System.err.println("lblGroupName o group non inizializzati.");
            this.playerListView = new ListView<>();
        }
        mostraCardAggiunta();
    }

    private void mostraCardAggiunta() {
        playersContainer.getChildren().clear();
        VBox card = creaCardAggiunta();
        playersContainer.getChildren().add(card);
        this.save.onActionProperty().set(event -> {
            String nome = ((TextField) card.getChildren().get(0)).getText().trim();
            String scoreText = ((TextField) card.getChildren().get(1)).getText().trim();
            if (nome.isEmpty() || scoreText.isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Compila tutti i campi!", ButtonType.OK);
                alert.showAndWait();
                return;
            }
            int score = Integer.parseInt(scoreText);


            List<String> roles = new ArrayList<>();
            for (Node node : rolesCheckboxContainer.getChildren()) {
                if (node instanceof CheckBox cb && cb.isSelected()) {
                    roles.add(cb.getText());
                }
            }
            repo.insertPlayer(nome, score, new ArrayList<>(roles));
            //creo messaggio riuscita
            successLabel.setText("✅ " + nome + " aggiunto con successo!");
            successLabel.setStyle("-fx-text-fill: #00C853;");
            successLabel.setVisible(true);
            mostraCardAggiunta();
        });
    }

    private VBox creaCardAggiunta() {
        VBox card = new VBox();
        card.setPrefWidth(300);
        card.setPrefHeight(450);
        card.setPadding(new Insets(10));
        card.setSpacing(8);
        card.getStyleClass().add("player-card");
        TextField nomeField = new TextField();
        nomeField.setPadding(new Insets(10));
        nomeField.setPromptText("Nome giocatore");
        this.rolesCheckboxContainer = new VBox(5);
        for (String ruolo : availableRoles) {
            CheckBox cb = new CheckBox(ruolo);
            cb.setPadding(new Insets(5));
            rolesCheckboxContainer.getChildren().add(cb);
        }
        TextField scoreField = new TextField();
        UnaryOperator<TextFormatter.Change> filter = change -> {
            String newText = change.getControlNewText();
            if (newText.matches("\\d{0,3}")) { // solo numeri max 3 cifre
                try {
                    int value = Integer.parseInt(newText);
                    if (value >= 1 && value <= 100) {
                        return change;
                    }
                } catch (NumberFormatException e) {
                    // campo vuoto o non numerico
                    if (newText.isEmpty()) {
                        return change;
                    }
                }
            }
            return null;
        };

        TextFormatter<String> formatter = new TextFormatter<>(filter);
        scoreField.setTextFormatter(formatter);

        scoreField.setPadding(new Insets(10));
        scoreField.setPromptText("Score iniziale");
        VBox.setMargin(nomeField, new Insets(10, 0, 0, 0));
        VBox.setMargin(scoreField, new Insets(10, 0, 0, 0));
        VBox.setMargin(rolesCheckboxContainer, new Insets(10, 0, 0, 0));
        card.getChildren().addAll(nomeField, scoreField, rolesCheckboxContainer);
        return card;
    }

    public void setGroupShow(Group group) {
        this.group = group;
        repo = new PlayersRepository(group.getId());
        if (lblGroupName != null && group != null) {
            lblGroupName.setText("👥 " + this.group.getName());
        } else {
            System.err.println("lblGroupName o group non inizializzati.");
            this.playerListView = new ListView<>();
        }
        players = repo.getAllPlayer();
        mostraCardGiocatori();
    }

    @SuppressWarnings("PMD.UnusedPrivateMethod")
    @FXML
    private void tornaIndietro() {
        try {
            this.sceneManager.showGroupMenu(group);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("PMD.UnusedPrivateMethod")
    @FXML
    private void tornaGiocatori() {
        try {
            this.sceneManager.showPlayers(group);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private void mostraCardGiocatori() {
        playersContainer.getChildren().clear();
        //ordina i giocatori per punteggio decrescente;
        players.sort((p1, p2) -> Double.compare(p2.getScore(), p1.getScore()));
        for (Player p : players) {
            VBox card = creaCardGiocatore(p);
            playersContainer.getChildren().add(card);
        }
    }

    private VBox creaCardGiocatore(Player player) {
        VBox card = new VBox();
        card.setPrefWidth(180);  // fissa larghezza per 4 card a riga su 800 px wrap length
        card.setPrefHeight(220);
        card.setPadding(new Insets(10));
        card.setSpacing(8);
        card.getStyleClass().add("player-card");

        Text nameText = new Text(player.getName());
        nameText.setFill(Color.web("#00C853"));
        nameText.setWrappingWidth(160);
        nameText.setStyle("-fx-font-weight: bold; -fx-font-size: 1.7em;");
        Label rolesLabel = new Label("Ruoli: " + String.join(", ", player.getRoles()));
        Label goalsLabel = new Label("Goals: " + player.getGoals());
        Label assistsLabel = new Label("Assists: " + player.getAssists());
        Label savesLabel = new Label("Saves: " + player.getSaves());
        Label hardFoulsLabel = new Label("Falli gravi: " + player.getHardFouls());
        Label softFoulsLabel = new Label("Falli leggeri: " + player.getSoftFouls());
        Label scoreLabel = new Label("Score: " + (int) player.getScore());
        Label matchesLabel = new Label("Partite: " + player.getMatchesPlayed());
        card.getChildren().addAll(
                nameText,
                scoreLabel,
                rolesLabel,
                goalsLabel,
                assistsLabel,
                savesLabel,
                hardFoulsLabel,
                softFoulsLabel,
                matchesLabel
        );

        return card;
    }




    public void aggiungiGiocatore(ActionEvent actionEvent) {
        try {
            this.sceneManager.addPlayer(group);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}



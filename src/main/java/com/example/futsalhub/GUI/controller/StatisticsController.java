package com.example.futsalhub.GUI.controller;

import com.example.futsalhub.GUI.SceneManager;
import com.example.futsalhub.core.entity.Group;
import com.example.futsalhub.core.entity.Match;
import com.example.futsalhub.core.entity.Player;
import com.example.futsalhub.core.entity.PlayerMatchStats;
import com.example.futsalhub.core.repository.MatchesRepository;
import com.example.futsalhub.core.repository.PlayersRepository;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;

public class StatisticsController {
    private Group group;
    private SceneManager sceneManager;
    private List<Match> matches = new ArrayList<>();
    private List<Player> players = new ArrayList<>();
    private PlayersRepository playerRepo;
    private MatchesRepository matchesRepo;
    @FXML
    private Label lblGroupName;
    @FXML private VBox statsBox;

    @FXML
    public void setSceneManager(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
    }

    public void setGroupStatistics(Group group) {
        this.group = group;
        playerRepo = new PlayersRepository(group.getId());
        matchesRepo = new MatchesRepository(group.getId());

        players = playerRepo.getAllPlayer();
        matches = matchesRepo.getAllMatches();
        lblGroupName.setText("📊 " + group.getName());
        showStatistics();
    }

    private void showStatistics() {
        int totalMatches = matches.size();
        int totalGoals = 0;
        int totalAssists = 0;
        int totalSaves = 0;
        int totalSoftFouls = 0;
        int totalHardFouls = 0;

        for (Match match : matches) {
            List<PlayerMatchStats> allPlayers = new ArrayList<>();
            allPlayers.addAll(match.getTeam1().getPlayersStats());
            allPlayers.addAll(match.getTeam2().getPlayersStats());

            for (PlayerMatchStats stats : allPlayers) {
                totalGoals += stats.getStat("goals");
                totalAssists += stats.getStat("assists");
                totalSaves += stats.getStat("saves");
                totalSoftFouls += stats.getStat("softFouls");
                totalHardFouls += stats.getStat("hardFouls");
            }
        }

        double avgGoalsPerMatch = totalMatches > 0 ? (double) totalGoals / totalMatches : 0;

        Label lblPartite = createStatLabel("📅 Partite giocate: " + totalMatches);
        Label lblGoals = createStatLabel("⚽ Goal totali: " + totalGoals);
        Label lblAssists = createStatLabel("🎯 Assist totali: " + totalAssists);
        Label lblSaves = createStatLabel("\uD83D\uDD90 Parate totali: " + totalSaves);
        Label lblSoftFouls = createStatLabel("❗ Falli leggeri: " + totalSoftFouls);
        Label lblHardFouls = createStatLabel("❗ Falli gravi: " + totalHardFouls);
        Label lblAvgGoals = createStatLabel(String.format("📊 Media goal/partita: %.2f", avgGoalsPerMatch));

        VBox statsCard = new VBox(10, lblPartite, lblGoals, lblAssists, lblSaves, lblSoftFouls, lblHardFouls, lblAvgGoals);
        statsCard.setPadding(new Insets(20));
        statsCard.setAlignment(Pos.CENTER);
        //setto il massimo
        statsCard.setMaxWidth(600);
        statsCard.getStyleClass().add("stats-card");

        statsBox.getChildren().add(statsCard);
    }

    private Label createStatLabel(String text) {
        Label label = new Label(text);
        label.setTextFill(Color.web("#00C853"));
        label.setStyle("-fx-font-size: 3em; -fx-font-weight: bold;");
        return label;
    }


    public void tornaIndietro(ActionEvent actionEvent) {
        try {
            sceneManager.showGroupMenu(group);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

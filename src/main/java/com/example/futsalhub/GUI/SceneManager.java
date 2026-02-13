package com.example.futsalhub.GUI;

import com.example.futsalhub.GUI.controller.*;
import com.example.futsalhub.core.entity.Group;
import com.example.futsalhub.core.entity.Match;
import com.example.futsalhub.core.entity.Player;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;

import java.util.List;

public class SceneManager {

    private final StackPane rootContainer;

    public SceneManager(StackPane rootContainer) {
        this.rootContainer = rootContainer;
    }

    public void showLoginScene() throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/futsalhub/login.fxml"));
        Parent root = loader.load();

        LoginController controller = loader.getController();
        controller.setSceneManager(this);

        rootContainer.getChildren().setAll(root);
    }

    public void showStartMenu() throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/futsalhub/start.fxml"));
        Parent root = loader.load();

        StartController controller = loader.getController();
        controller.setSceneManager(this);

        rootContainer.getChildren().setAll(root);
    }

    public void showGroupMenu(Group group) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/futsalhub/group_menu.fxml"));
        Parent root = loader.load();

        GroupController controller = loader.getController();
        controller.setGroup(group);
        controller.setSceneManager(this);

        rootContainer.getChildren().setAll(root);
    }

    public void addGroup() throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/futsalhub/add_group.fxml"));
        Parent root = loader.load();
        GroupController controller = loader.getController();
        controller.setSceneManager(this);
        rootContainer.getChildren().setAll(root);
    }

    public void showMatchManagement(Group group) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/futsalhub/match_menu.fxml"));
        Parent root = loader.load();

        MatchController controller = loader.getController();
        controller.setGroup(group);
        controller.setSceneManager(this);

        rootContainer.getChildren().setAll(root);
    }

    public void addPlayer(Group group) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/futsalhub/add_player.fxml"));
        Parent root = loader.load();
        PlayerController controller = loader.getController();
        controller.setSceneManager(this);
        controller.setGroupAdd(group);
        rootContainer.getChildren().setAll(root);
    }

    public void showPlayers(Group group) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/futsalhub/player_management.fxml"));
            Parent root = loader.load();

            PlayerController controller = loader.getController();
            controller.setSceneManager(this);
            controller.setGroupShow(group);

            rootContainer.getChildren().setAll(root);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void showMatch(Match m, Group g) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/futsalhub/match_details.fxml"));
            Parent root = loader.load();

            MatchController controller = loader.getController();
            controller.setSceneManager(this);
            controller.setMatch(m, g);

            rootContainer.getChildren().setAll(root);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void showMatchStats(Match match, Group group) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/futsalhub/match_stats.fxml"));
            Parent root = loader.load();

            MatchController controller = loader.getController();
            controller.setSceneManager(this);
            controller.setMatchStats(match, group);

            rootContainer.getChildren().setAll(root);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void addMatch(Group group) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/futsalhub/add_match.fxml"));
            Parent root = loader.load();

            MatchController controller = loader.getController();
            controller.setSceneManager(this);
            controller.setGroupAdd(group);

            rootContainer.getChildren().setAll(root);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void addStatsMatch(Group group, List<Player> team1Selected, List<Player> team2Selected) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/futsalhub/add_stats_match.fxml"));
            Parent root = loader.load();

            MatchController controller = loader.getController();
            controller.setSceneManager(this);
            controller.setGroupAddStats(group, team1Selected, team2Selected);

            rootContainer.getChildren().setAll(root);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void showStatistics(Group group) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/futsalhub/statistics.fxml"));
            Parent root = loader.load();

            StatisticsController controller = loader.getController();
            controller.setSceneManager(this);
            controller.setGroupStatistics(group);

            rootContainer.getChildren().setAll(root);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
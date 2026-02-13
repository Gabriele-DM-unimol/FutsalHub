package com.example.futsalhub.GUI.controller;

import com.example.futsalhub.GUI.SceneManager;
import com.example.futsalhub.core.entity.*;
import com.example.futsalhub.core.repository.MatchesRepository;
import com.example.futsalhub.core.repository.PlayersRepository;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import org.bson.types.ObjectId;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

public class MatchController {

    private Group group;
    private SceneManager sceneManager;
    private List<Match> matches = new ArrayList<>();
    private List<Player> players = new ArrayList<>();
    private PlayersRepository playerRepo;
    private MatchesRepository matchesRepo;
    private Match match;
    private LocalDate dateMatch;
    private List<Player> team1Selected = new ArrayList<>();
    private List<Player> team2Selected = new ArrayList<>();
    @FXML private FlowPane team1StatsFlow, team2StatsFlow;
    @FXML private TextField matchNotesField;

    @FXML
    private Label lblDataMatch;
    @FXML
    private Label lblGroupName;
    @FXML
    private VBox partiteBox;
    @FXML
    private FlowPane matchContainer;
    @FXML
    private HBox matchStatsContainer;
    @FXML private VBox team1Container, team2Container;
    @FXML private VBox team1StatsContainer, team2StatsContainer;

    public void setGroup(Group group) {
        this.group = group;
        lblGroupName.setText("\uD83D\uDCC5 " + group.getName());
        playerRepo = new PlayersRepository(group.getId());
        matchesRepo = new MatchesRepository(group.getId());
        loadMatches();
    }

    public void setMatch(Match match, Group group) {
        this.group = group;
        playerRepo = new PlayersRepository(group.getId());
        matchesRepo = new MatchesRepository(group.getId());
        players = playerRepo.getAllPlayer();
        this.match = match;
        this.dateMatch = Instant.ofEpochMilli(match.getDate().getTime())
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
        lblGroupName.setText("👥 " + group.getName());

        lblDataMatch.setText("\uD83D\uDCC5 " + dateMatch.getDayOfMonth() + "/" + dateMatch.getMonthValue() + "/" + dateMatch.getYear());
        loadMatch();
    }

    public void setMatchStats(Match match, Group group) {
        this.group = group;
        playerRepo = new PlayersRepository(group.getId());
        matchesRepo = new MatchesRepository(group.getId());
        players = playerRepo.getAllPlayer();
        this.match = match;
        this.dateMatch = Instant.ofEpochMilli(match.getDate().getTime())
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
        lblGroupName.setText("👥 " + group.getName());
        lblDataMatch.setText("\uD83D\uDCC5 " + dateMatch.getDayOfMonth() + "/" + dateMatch.getMonthValue() + "/" + dateMatch.getYear());
        loadMatchStats();
    }
    public void setGroupAdd(Group group) {
        this.group = group;
        playerRepo = new PlayersRepository(group.getId());
        players = playerRepo.getAllPlayer();
        lblGroupName.setText("👥 " + group.getName());
        mostraCheckBoxGiocatori();
    }
    public void setGroupAddStats(Group group, List<Player> team1Selected, List<Player> team2Selected) {
        this.group = group;
        matchesRepo = new MatchesRepository(group.getId());
        playerRepo = new PlayersRepository(group.getId());
        players = playerRepo.getAllPlayer();
        this.team1Selected = team1Selected;
        this.team2Selected = team2Selected;
        lblGroupName.setText("👥 " + group.getName());
        setupStatCardsFlow();  // Usa FlowPane
    }
    private void setupStatCardsFlow() {
        team1StatsFlow.getChildren().clear();
        team2StatsFlow.getChildren().clear();

        for (Player p : team1Selected) {
            team1StatsFlow.getChildren().add(creaAddCardStat(p));
        }
        for (Player p : team2Selected) {
            team2StatsFlow.getChildren().add(creaAddCardStat(p));
        }
    }

    private void setupStatCards() {
        team1StatsContainer.getChildren().clear();
        team2StatsContainer.getChildren().clear();

        for (Player p : team1Selected) {
            team1StatsContainer.getChildren().add(creaAddCardStat(p));
            System.out.println("Aggiungo card per il giocatore: " + p.getName());
        }
        for (Player p : team2Selected) {
            team2StatsContainer.getChildren().add(creaAddCardStat(p));
        }
    }

    private VBox creaAddCardStat(Player p) {
        VBox card = new VBox(5);
        card.setPrefWidth(180);
        card.setPrefHeight(220);
        card.setPadding(new Insets(10));
        card.getStyleClass().add("player-card");

        Label name = new Label(p.getName());
        name.getStyleClass().add("player-add-name");

        TextField goals = new TextField("0");
        TextField assists = new TextField("0");
        TextField saves = new TextField("0");
        TextField hardFouls = new TextField("0");
        TextField softFouls = new TextField("0");

        card.getChildren().addAll(
                name,
                new Label("Goal:"), goals,
                new Label("Assist:"), assists,
                new Label("Parate:"), saves,
                new Label("Falli gravi:"), hardFouls,
                new Label("Falli leggeri:"), softFouls
        );
        return card;
    }
    @FXML
    private void salvaPartita() {
        try {
            List<PlayerMatchStats> statsTeam1 = new ArrayList<>();
            for (Node node : team1StatsFlow.getChildren()) {
                if (node instanceof VBox card) {
                    statsTeam1.add(estraiStatsDaCard(card));
                }
            }

            List<PlayerMatchStats> statsTeam2 = new ArrayList<>();
            for (Node node : team2StatsFlow.getChildren()) {
                if (node instanceof VBox card) {
                    statsTeam2.add(estraiStatsDaCard(card));
                }
            }

            int punteggio1 = statsTeam1.stream().mapToInt(p -> p.getStat("goals")).sum();
            int punteggio2 = statsTeam2.stream().mapToInt(p -> p.getStat("goals")).sum();

            MatchTeam team1 = new MatchTeam(statsTeam1, punteggio1);
            MatchTeam team2 = new MatchTeam(statsTeam2, punteggio2);

            String note = matchNotesField.getText().trim();

            Match match = new Match(null, new Date(), team1, team2, note);
            matchesRepo.insertMatch(match);

            sceneManager.showMatchManagement(group);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    private PlayerMatchStats estraiStatsDaCard(VBox card) {
        String playerName = ((Label) card.getChildren().get(0)).getText();

        Player player = players.stream()
                .filter(p -> p.getName().equals(playerName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Giocatore non trovato: " + playerName));

        Map<String, Integer> stats = new HashMap<>();
        stats.put("goals", parseStat(card, 2));
        stats.put("assists", parseStat(card, 4));
        stats.put("saves", parseStat(card, 6));
        stats.put("softFouls", parseStat(card, 8));
        stats.put("hardFouls", parseStat(card, 10));

        return new PlayerMatchStats(new ObjectId(player.getId()), stats);
    }

    private int parseStat(VBox card, int index) {
        try {
            TextField tf = (TextField) card.getChildren().get(index);
            return Integer.parseInt(tf.getText().trim());
        } catch (Exception e) {
            return 0; // default a 0 se campo vuoto o errore
        }
    }


    private void mostraCheckBoxGiocatori() {
        team1Container.getChildren().clear();
        team2Container.getChildren().clear();

        for (Player p : players) {
            CheckBox cb1 = new CheckBox(p.getName());
            System.out.println("Aggiungo checkbox per il giocatore: " + p.getName());
            CheckBox cb2 = new CheckBox(p.getName());

            cb1.selectedProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal) {
                    cb2.setDisable(true);
                    team1Selected.add(p);
                } else {
                    cb2.setDisable(false);
                    team1Selected.remove(p);
                }
            });

            cb2.selectedProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal) {
                    cb1.setDisable(true);
                    team2Selected.add(p);
                } else {
                    cb1.setDisable(false);
                    team2Selected.remove(p);
                }
            });

            team1Container.getChildren().add(cb1);
            team2Container.getChildren().add(cb2);
        }
    }
    private void loadMatchStats() {
        matchStatsContainer.getChildren().clear();

        VBox team1Box = new VBox(10);
        VBox team2Box = new VBox(10);
        team1Box.setAlignment(Pos.TOP_LEFT);
        team2Box.setAlignment(Pos.TOP_RIGHT);

        Label team1Label = new Label("Squadra 1");
        team1Label.getStyleClass().add("secundary-title-label");
        //prendo tutto lo spazio necessario per la scritta squadra 1
        team1Label.setMaxWidth(Double.MAX_VALUE);
        Label team2Label = new Label("Squadra 2");
        team2Label.getStyleClass().add("secundary-title-label");
        team2Label.setMaxWidth(Double.MAX_VALUE);
        FlowPane team1Flow = new FlowPane(10, 10);
        FlowPane team2Flow = new FlowPane(10, 10);
        team1Flow.setPrefWrapLength(800);
        team2Flow.setPrefWrapLength(800);
        team1Flow.setAlignment(Pos.CENTER);
        team2Flow.setAlignment(Pos.CENTER);

        // Popola Squadra 1
        for (PlayerMatchStats pms : match.getTeam1().getPlayersStats()) {
            Player player = trovaPlayerById(pms.getPlayerId());
            if (player != null) {
                VBox card = creaCardStat(player, pms);
                team1Flow.getChildren().add(card);
            }
        }

        // Popola Squadra 2
        for (PlayerMatchStats pms : match.getTeam2().getPlayersStats()) {
            Player player = trovaPlayerById(pms.getPlayerId());
            if (player != null) {
                VBox card = creaCardStat(player, pms);
                team2Flow.getChildren().add(card);
            }
        }

        team1Box.getChildren().addAll(team1Label, team1Flow);
        team2Box.getChildren().addAll(team2Label, team2Flow);

        matchStatsContainer.getChildren().addAll(team1Box, team2Box);
    }

    private Player trovaPlayerById(ObjectId id) {
        return players.stream()
                .filter(p -> p.getId().equals(id.toHexString()))
                .findFirst()
                .orElse(null);
    }


    private VBox creaCardStat(Player player, PlayerMatchStats stats) {
        VBox card = new VBox(5);
        card.setPrefWidth(180);
        card.setPrefHeight(220);
        card.setPadding(new Insets(10));
        card.getStyleClass().add("player-card");

        Text name = new Text(player.getName());
        name.setWrappingWidth(160);
        name.setStyle("-fx-font-weight: bold; -fx-font-size: 1.4em;");
        name.setFill(Color.web("#00C853"));

        Label goals = new Label("Goal: " + stats.getStat("goals"));
        Label assists = new Label("Assist: " + stats.getStat("assists"));
        Label saves = new Label("Parate: " + stats.getStat("saves"));
        Label falliGravi = new Label("Falli gravi: " + stats.getStat("hardFouls"));
        Label falliLeggeri = new Label("Falli leggeri: " + stats.getStat("softFouls"));

        card.getChildren().addAll(name, goals, assists, saves, falliGravi, falliLeggeri);
        return card;
    }


    private void loadMatch() {
        mostraCardSquadre();
    }

    private void mostraCardSquadre() {
        matchContainer.getChildren().clear();
        //ordina i giocatori per punteggio decrescente;
        players.sort((p1, p2) -> Double.compare(p2.getScore(), p1.getScore()));

        VBox cardTeam1 = creaCardTeam(match.getTeam1(), "1");
        VBox cardTeam2 = creaCardTeam(match.getTeam2(), "2");
        System.out.println("Creo card per team");
        matchContainer.getChildren().add(cardTeam1);
        matchContainer.getChildren().add(cardTeam2);
        //note partita sotto le cards
        Text notesText = new Text("Note: " + match.getNotes());
        notesText.setTextAlignment(TextAlignment.CENTER);
        notesText.setFill(Color.web("#B0BEC5"));
        notesText.setStyle("-fx-font-size: 2.5em; -fx-alignment: center;");
        notesText.setWrappingWidth(800); // Imposta la larghezza di wrapping per il testo
        matchContainer.getChildren().add(notesText);


    }

    private VBox creaCardTeam(MatchTeam team1, String numeroSquadra) {
        VBox card = new VBox();
        card.setAlignment(Pos.CENTER);
        card.setPrefWidth(380);  // fissa larghezza per 4 card a riga su 800 px wrap length
        card.setPrefHeight(450);
        card.setPadding(new Insets(10));
        card.setSpacing(8);
        card.getStyleClass().add("match-card");
        Text nameText = new Text("Squadra " + numeroSquadra);
        nameText.setTextAlignment(TextAlignment.CENTER);
        nameText.setFill(Color.web("#00C853"));
        nameText.setStyle("-fx-font-weight: bold; -fx-font-size: 3.5em; -fx-alignment: center;");
        Text scoreText = new Text("" + team1.getScore());
        scoreText.setTextAlignment(TextAlignment.CENTER);
        scoreText.setFill(Color.web("#EEEEEE"));
        scoreText.setStyle("-fx-font-weight: bold; -fx-font-size: 3em;-fx-alignment: center;");
        card.getChildren().add(nameText);
        card.getChildren().add(scoreText);
        // Aggiungi i giocatori della squadre come label
        for (PlayerMatchStats playerStats : team1.getPlayersStats()) {
            String playerIdHex = playerStats.getPlayerId().toHexString();

            Player player = players.stream()
                    .filter(p -> p.getId().equals(playerIdHex)) // confronta String con String
                    .findFirst()
                    .orElse(null);
            if (player != null) {
                Label playerLabel = new Label(player.getName() + " (" + (int) player.getScore() + ")");
                playerLabel.setTextFill(Color.web("#B0BEC5"));
                playerLabel.setStyle("-fx-font-size: 2.5em; -fx-alignment: center;");
                card.getChildren().add(playerLabel);
            } else {
                System.err.println("Giocatore con ID " + playerIdHex + " non trovato nella lista dei giocatori.");
            }
        }
        return card;
    }

    public void setSceneManager(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
    }

    private void loadMatches() {
        partiteBox.getChildren().clear();
        this.matches = matchesRepo.getAllMatches();

        for (Match m : matches) {
            //data in formato "dd/MM/yyyy"
            Date date = m.getDate();
            LocalDate localDate = Instant.ofEpochMilli(date.getTime())
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();
            Button btn = new Button(localDate.getDayOfMonth() + "/" + localDate.getMonthValue() + "/" + localDate.getYear());
            btn.setOnAction(evt -> {
                try {
                    sceneManager.showMatch(m, group); // Usa il SceneManager ricevuto
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });

            partiteBox.getChildren().add(btn);
        }
        Button plus = new Button("➕");
        plus.setOnAction(evt -> {
            try {
                aggiungiPartita(evt);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        Button back = new Button("⬅ Torna al gruppo");
        back.setOnAction(e -> {
            try {
                tornaIndietro();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        partiteBox.getChildren().add(plus);
        partiteBox.getChildren().add(back);
    }

    @FXML
    private void tornaIndietro() {
        try {
            sceneManager.showGroupMenu(group);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void tornaIndietroPartite() {
        try {
            sceneManager.showMatchManagement(group);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void aggiungiPartita(ActionEvent actionEvent) {
        try {
            sceneManager.addMatch(group);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void statistichePartita(ActionEvent actionEvent) {
        try {
            sceneManager.showMatchStats(match, group);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void tornaIndietroPartita(ActionEvent actionEvent) {
        try {
            sceneManager.showMatch(match, group);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public void aggiungiStatistichePartita(ActionEvent actionEvent) {
        try {
            sceneManager.addStatsMatch(group, team1Selected, team2Selected);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


}


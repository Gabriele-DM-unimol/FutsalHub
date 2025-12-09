package com.example.futsalhub;

import com.example.futsalhub.core.entity.*;
import com.example.futsalhub.core.repository.*;
import org.bson.types.ObjectId;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

public class MainCLI {
    private static void printPlayersForMatch(MatchTeam team, String numeroTeam, List<Player> players) {
        System.out.println("\nSquadra " + numeroTeam + ":");

        for (PlayerMatchStats playerStats : team.getPlayersStats()) {

            String playerIdHex = playerStats.getPlayerId().toHexString();

            Player player = players.stream()
                    .filter(p -> p.getId().equals(playerIdHex)) // confronta String con String
                    .findFirst()
                    .orElse(null);

            if (player != null) {
                System.out.println("\t" + player.getName());
            } else {
                System.out.println("Giocatore con ID " + playerIdHex + " non trovato.");
            }
        }
    }

    // Permette all'utente di scegliere i giocatori da una lista numerata
    private static List<Player> scegliGiocatori(Scanner scanner, List<Player> disponibili, String teamName) {
        System.out.println("\nSeleziona i giocatori per " + teamName + ":");

        for (int i = 0; i < disponibili.size(); i++) {
            Player p = disponibili.get(i);
            System.out.println((i + 1) + ". " + p.getName() + " - " + String.join("/", p.getRoles()) + " - Score: " + (int) p.getScore());
        }

        System.out.print("Inserisci i numeri dei giocatori separati da virgola: ");
        String input = scanner.nextLine();
        String[] parts = input.split(",");

        List<Player> selezionati = new ArrayList<>();
        Set<Integer> indiciGiaUsati = new HashSet<>();

        for (String part : parts) {
            try {
                int index = Integer.parseInt(part.trim()) - 1;
                if (index >= 0 && index < disponibili.size() && !indiciGiaUsati.contains(index)) {
                    selezionati.add(disponibili.get(index));
                    indiciGiaUsati.add(index);
                } else {
                    System.out.println("Indice fuori limite o duplicato: " + (index + 1));
                }
            } catch (NumberFormatException e) {
                System.out.println("Valore non valido: " + part);
            }
        }

        return selezionati;
    }

    // Permette di inserire le statistiche per ogni player scelto
    private static List<PlayerMatchStats> leggiStatistichePerTeam(Scanner scanner, List<Player> players, String teamNumber) {
        List<PlayerMatchStats> statsList = new ArrayList<>();

        for (Player player : players) {
            Map<String, Integer> stats = new HashMap<>();
            System.out.println("\nStatistiche per " + player.getName() + " (squadra " + teamNumber + "):");

            stats.put("goals", leggiInt(scanner, "Goals: "));
            stats.put("assists", leggiInt(scanner, "Assists: "));
            stats.put("softFouls", leggiInt(scanner, "Falli leggeri: "));
            stats.put("hardFouls", leggiInt(scanner, "Falli pesanti: "));
            stats.put("saves", leggiInt(scanner, "Salvataggi: "));

            statsList.add(new PlayerMatchStats(new ObjectId(player.getId()), stats));
        }

        return statsList;
    }

    // Permette inserimento int controllato
    private static int leggiInt(Scanner scanner, String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextInt()) {
            System.out.print("Numero non valido. Riprova: ");
            scanner.next();
        }
        int value = scanner.nextInt();
        scanner.nextLine(); // consuma newline
        return value;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("\n--- ⚽FutsalHub⚽ ---");
            System.out.println("\nSeleziona un gruppo per continuare:");
            GroupsRepository groupRepo = new GroupsRepository();
            //stampa tutti i gruppi
            int i = 1;
            for (Group group : groupRepo.getAllGroups()) {
                System.out.println(i + ". " + group.getName());
                i++;
            }
            System.out.println(i + ". ➕ Crea un nuovo gruppo");
            System.out.println("0. ❌ Esci");
            System.out.print("Scelta: ");
            int indiceScelto = scanner.nextInt();
            scanner.nextLine(); // Consuma il newline

            if (indiceScelto == 0) {
                System.out.println("Uscita dal programma...");
                return;
            } else {
                if (indiceScelto == i) { // Crea un nuovo gruppo
                    System.out.print("Inserisci il nome del nuovo gruppo: ");
                    String nomeNuovoGruppo = scanner.nextLine();
                    Group newGroup = groupRepo.insertGroup(nomeNuovoGruppo);
                    // Passa un oggetto Group
                    System.out.println("Gruppo " + newGroup.getName() + " creato con successo!");
                }
                if (indiceScelto > 0 && indiceScelto < i) {

                    Group selectedGroup = groupRepo.getAllGroups().get(indiceScelto - 1);

                    boolean inCycle = true;
                    while (inCycle) {
                        PlayersRepository playersRepo = new PlayersRepository(selectedGroup.getId());
                        MatchesRepository matchesRepo = new MatchesRepository(selectedGroup.getId());
                        List<Player> players = playersRepo.getAllPlayer();
                        List<Match> matches = matchesRepo.getAllMatches();
                        System.out.println("\n⚽" + selectedGroup.getName() + "⚽");
                        System.out.print("1. \t\uD83D\uDCDDCambia nome gruppo");
                        System.out.print("\n2. \t\uD83D\uDDD1\uFE0FElimina gruppo");
                        System.out.print("\n3. \t\uD83D\uDC65Visualizza giocatori");
                        System.out.print("\n4. \t\uD83E\uDDCD➕Aggiungi giocatore");
                        System.out.print("\n5. \t\uD83E\uDDCD❌Rimuovi giocatore");
                        System.out.print("\n6. \t\uD83D\uDCCAVisualizza statistiche gruppo");
                        System.out.print("\n7. \t\uD83C\uDFAENuova partita");
                        System.out.print("\n8. \t\uD83D\uDCC5Visualizza partite");
                        System.out.print("\n9. \t\uD83D\uDDD1\uFE0FElimina partita");
                        System.out.print("\n0. \t\uD83D\uDD19Torna al menu principale");
                        System.out.print("\n-1.\t❌Esci dal programma\n");
                        System.out.print("\nScegli un'opzione: ");
                        int indiceSceltoGruppo = scanner.nextInt();
                        switch (indiceSceltoGruppo) {
                            case 1:
                                scanner.nextLine(); // Consuma il newline
                                System.out.print("Inserisci il nuovo nome del gruppo: ");
                                String nuovoNome = scanner.nextLine();
                                groupRepo.updateGroup(selectedGroup, nuovoNome);
                                System.out.println("Nome del gruppo aggiornato con successo!");
                                break;
                            case 2:
                                groupRepo.deleteGroup(selectedGroup.getId());
                                System.out.println("Gruppo " + selectedGroup.getName() + " eliminato con successo!");
                                inCycle = false; // Esci dal ciclo dopo l'eliminazione
                                break;
                            case 3:
                                players.sort((p1, p2) -> Double.compare(p2.getScore(), p1.getScore())); // Ordina per punteggio decrescente
                                if (players.isEmpty()) {
                                    System.out.println("Nessun giocatore presente nel gruppo.");
                                } else {
                                    System.out.printf("%-30s %-15s %-15s %-15s %-15s %-15s %-15s %-15s %-125s\n",
                                            "Nome", "Goals", "Salvataggi", "Assists", "Falli gravi", "Falli leggeri", "Partite giocate", "Score", "Ruoli");
                                    System.out.println("------------------------------------------------------------------------------------------------------------------------------------------------------------");
                                    for (Player player : players) {
                                        System.out.printf("%-30s %-15d %-15d %-15d %-15d %-15d %-15d %-15d %-125s\n",
                                                player.getName(),
                                                player.getGoals(),
                                                player.getSaves(),
                                                player.getAssists(),
                                                player.getHardFouls(),
                                                player.getSoftFouls(),
                                                player.getMatchesPlayed(),
                                                (int) player.getScore(),
                                                String.join(", ", player.getRoles()));
                                    }
                                }
                                break;

                            case 4:
                                // Aggiungi giocatore
                                scanner.nextLine(); // Consuma il newline residuo
                                System.out.println("Inserisci il nome del nuovo giocatore: ");
                                String nomeGiocatore = scanner.nextLine();
                                String[] roles = {"portiere", "difensore", "regista", "ala", "pivot"};
                                System.out.println("Scegli il ruolo tra questi: \n1. Portiere\n2. Difensore\n3. Regista\n4. Ala\n5. Pivot");
                                System.out.println("Inserisci i ruoli del giocatore separati da una virgola: ");
                                String ruoliInput = scanner.nextLine();
                                if (!ruoliInput.matches("[1-5,]+")) {
                                    System.out.println("Input non valido. Operazione annullata.");
                                    break;
                                }
                                String[] ruoliArray = ruoliInput.split(",");
                                int[] ruoli = Arrays.stream(ruoliArray)
                                        .mapToInt(s -> Integer.parseInt(s.trim()))
                                        .distinct().toArray();
                                ArrayList<String> selectedRoles = new ArrayList<>();
                                for (int k : ruoli) {
                                    selectedRoles.add(roles[k - 1]);
                                }
                                System.out.println("Inserisci lo score base del nuovo giocatore: ");
                                if (!scanner.hasNextInt()) {
                                    System.out.println("Input non valido. Operazione annullata.");
                                    scanner.next(); // Consuma l'input non valido
                                    break;
                                }
                                int score = scanner.nextInt();
                                scanner.nextLine(); // Consuma il newline residuo
                                if (score < 0 || score > 100) {
                                    System.out.println("Input non valido. Operazione annullata.");
                                    break;
                                }
                                Player newPlayer = playersRepo.insertPlayer(nomeGiocatore, score, selectedRoles);
                                System.out.println("Giocatore " + newPlayer.getName() + " aggiunto con successo!");
                                break;

                            case 5:
                                // Rimuovi giocatore
                                if (players.isEmpty()) {
                                    System.out.println("Nessun giocatore presente nel gruppo.");
                                    break;
                                }
                                System.out.println("Seleziona il giocatore da rimuovere:");
                                for (int j = 0; j < players.size(); j++) {
                                    System.out.println((j + 1) + ". " + players.get(j).getName());
                                }
                                System.out.print("Inserisci il numero del giocatore da rimuovere: ");
                                int giocatoreDaRimuovere = scanner.nextInt();
                                if (giocatoreDaRimuovere < 1 || giocatoreDaRimuovere > players.size()) {
                                    System.out.println("Scelta non valida. Operazione annullata.");
                                    break;
                                }
                                playersRepo.deletePlayer(players.get(giocatoreDaRimuovere - 1));
                                System.out.println("Giocatore " + players.get(giocatoreDaRimuovere - 1).getName() + " rimosso con successo!");
                                break;
                            case 6:
                                // Visualizza statistiche gruppo
                                if (matches.isEmpty()) {
                                    System.out.println("Nessuna statistica disponibile: nessuna partita giocata.");
                                    break;
                                }
                                boolean loop = true;
                                while (loop) {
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

                                        for (PlayerMatchStats playerStats : allPlayers) {
                                            Map<String, Integer> stats = playerStats.getStats();
                                            totalGoals += stats.getOrDefault("goals", 0);
                                            totalAssists += stats.getOrDefault("assists", 0);
                                            totalSaves += stats.getOrDefault("saves", 0);
                                            totalSoftFouls += stats.getOrDefault("softFouls", 0);
                                            totalHardFouls += stats.getOrDefault("hardFouls", 0);
                                        }
                                    }

                                    double avgGoalsPerMatch = (double) totalGoals / totalMatches;

                                    System.out.println("\n📊 Statistiche del gruppo \"" + selectedGroup.getName() + "\":");
                                    System.out.println("--------------------------------------------------");
                                    System.out.println("📅 Partite giocate:     " + totalMatches);
                                    System.out.println("⚽ Goal totali:         " + totalGoals);
                                    System.out.println("🎯 Assist totali:       " + totalAssists);
                                    System.out.println("🧤 Parate totali:       " + totalSaves);
                                    System.out.println("❗ Falli leggeri totali:" + totalSoftFouls);
                                    System.out.println("❗ Falli gravi totali:  " + totalHardFouls);
                                    System.out.printf("📊 Media goal/partita:  %.2f\n", avgGoalsPerMatch);
                                    System.out.println("--------------------------------------------------");
                                    System.out.println("\nPremi invio per tornare al menu gruppo...");
                                    if (scanner.hasNextLine()) {
                                        scanner.nextLine(); // Consuma eventuali newline residui
                                    }
                                    scanner.nextLine(); // Attende l'input dell'utente
                                    loop = false; // Esce dal ciclo dopo l'input
                                }
                                break;

                            case 7:
                                // Aggiungi partita
                                scanner.nextLine(); // consuma newline

                                List<Player> team1Players = scegliGiocatori(scanner, players, "Team 1");

                                // Crea nuova lista rimuovendo quelli già scelti per team1
                                List<Player> disponibiliPerTeam2 = new ArrayList<>(players);
                                disponibiliPerTeam2.removeAll(team1Players);

                                List<Player> team2Players = scegliGiocatori(scanner, disponibiliPerTeam2, "Team 2");

                                List<PlayerMatchStats> team1Stats = leggiStatistichePerTeam(scanner, team1Players, "1");
                                List<PlayerMatchStats> team2Stats = leggiStatistichePerTeam(scanner, team2Players, "2");

                                int score1 = team1Stats.stream().mapToInt(p -> p.getStat("goals")).sum();
                                int score2 = team2Stats.stream().mapToInt(p -> p.getStat("goals")).sum();

                                System.out.print("Note partita: ");
                                String note = scanner.nextLine();

                                MatchTeam matchTeam1 = new MatchTeam(team1Stats, score1);
                                MatchTeam matchTeam2 = new MatchTeam(team2Stats, score2);
                                Match newMatch = new Match(null, new Date(), matchTeam1, matchTeam2, note);
                                matchesRepo.insertMatch(newMatch);
                                System.out.println("✅ Partita inserita con successo!");
                                break;


                            case 8:
                                // Visualizza partite
                                //Menù per selezionare una partita o mostrare un riassunto di tutte le partite
                                while (true) {
                                    if (matches.isEmpty()) {
                                        System.out.println("Nessuna partita giocata nel gruppo.");
                                        break;
                                    }
                                    System.out.println("Seleziona una partita per visualizzare i dettagli:");
                                    for (int j = 0; j < matches.size(); j++) {
                                        Match match = matches.get(j);
                                        Date date = match.getDate();
                                        LocalDate localDate = Instant.ofEpochMilli(date.getTime())
                                                .atZone(ZoneId.systemDefault())
                                                .toLocalDate();

                                        System.out.println((j + 1) + ". " + localDate.getDayOfMonth() + "/"
                                                + localDate.getMonthValue() + "/"
                                                + localDate.getYear());
                                    }
                                    System.out.println("0. Torna al menu gruppo");
                                    System.out.print("Inserisci numero della tua scelta: ");
                                    int partitaScelta = scanner.nextInt();
                                    scanner.nextLine(); // Consuma il newline residuo
                                    if (partitaScelta < 0 || partitaScelta > matches.size()) {
                                        System.out.println("Scelta non valida. Operazione annullata.");
                                        break;
                                    }
                                    if (partitaScelta == 0) {
                                        System.out.println("Tornando al menu gruppo...");
                                        break;
                                    }
                                    Match selectedMatch = matches.get(partitaScelta - 1);
                                    Date date = selectedMatch.getDate();
                                    LocalDate localDate = Instant.ofEpochMilli(date.getTime())
                                            .atZone(ZoneId.systemDefault())
                                            .toLocalDate();
                                    //mostro i dettagli della partita selezionata
                                    System.out.println("\nDettagli della partita del " + localDate.getDayOfMonth() + "/"
                                            + localDate.getMonthValue() + "/"
                                            + localDate.getYear());
                                    MatchTeam team1 = selectedMatch.getTeam1();
                                    MatchTeam team2 = selectedMatch.getTeam2();
                                    printPlayersForMatch(team1, "1", players);
                                    System.out.println("-------------------------");
                                    printPlayersForMatch(team2, "2", players);
                                    System.out.println("-------------------------");
                                    System.out.println("Punteggio: " + team1.getScore() + " - " + team2.getScore());
                                    System.out.println("Note: " + selectedMatch.getNotes());
                                    System.out.println("\n1.Statistiche di tutti i giocatori");
                                    System.out.println("0.Torna al menu partite");
                                    System.out.print("Inserisci numero della tua scelta: ");
                                    int sceltaDettagli = scanner.nextInt();
                                    scanner.nextLine(); // Consuma il newline residuo
                                    if (sceltaDettagli == 1) {
                                        System.out.println("\nStatistiche giocatori squadra 1:");
                                        System.out.printf("%-20s %-15s %-15s %-15s %-15s %-15s\n",
                                                "Nome", "Goals", "Salvataggi", "Assists", "Falli gravi", "Falli leggeri");
                                        System.out.println("-------------------------------------------------------------------------------------");
                                        for (PlayerMatchStats playerStats : team1.getPlayersStats()) {
                                            String playerIdHex = playerStats.getPlayerId().toHexString();
                                            Player player = players.stream()
                                                    .filter(p -> p.getId().equals(playerIdHex))
                                                    .findFirst()
                                                    .orElse(null);
                                            if (player != null) {
                                                System.out.printf("%-20s %-15d %-15d %-15d %-15d %-15d\n",
                                                        player.getName(),
                                                        playerStats.getStats().get("goals"),
                                                        playerStats.getStats().get("saves"),
                                                        playerStats.getStats().get("assists"),
                                                        playerStats.getStats().get("hardFouls"),
                                                        playerStats.getStats().get("softFouls"));
                                            }
                                        }
                                        System.out.println("\nStatistiche giocatori squadra 1:");
                                        System.out.printf("%-20s %-15s %-15s %-15s %-15s %-15s\n",
                                                "Nome", "Goals", "Salvataggi", "Assists", "Falli gravi", "Falli leggeri");
                                        System.out.println("-------------------------------------------------------------------------------------");

                                        for (PlayerMatchStats playerStats : team2.getPlayersStats()) {
                                            String playerIdHex = playerStats.getPlayerId().toHexString();
                                            Player player = players.stream()
                                                    .filter(p -> p.getId().equals(playerIdHex))
                                                    .findFirst()
                                                    .orElse(null);
                                            if (player != null) {
                                                System.out.printf("%-20s %-15d %-15d %-15d %-15d %-15d\n",
                                                        player.getName(),
                                                        playerStats.getStats().get("goals"),
                                                        playerStats.getStats().get("saves"),
                                                        playerStats.getStats().get("assists"),
                                                        playerStats.getStats().get("hardFouls"),
                                                        playerStats.getStats().get("softFouls"));

                                            }
                                        }
                                        System.out.println("\nPremi Invio per tornare al menu partite...");
                                        scanner.nextLine(); // Attende l'input dell'utente
                                    }

                                    System.out.println("Tornando al menu partite...");
                                }
                                break;
                            case 9:
                                // Elimina partita
                                if (matches.isEmpty()) {
                                    System.out.println("Nessuna partita giocata nel gruppo.");
                                    break;
                                }
                                System.out.println("Seleziona la partita da eliminare:");
                                for (int j = 0; j < matches.size(); j++) {
                                    Match match = matches.get(j);
                                    Date dateMatch = match.getDate();
                                    LocalDate localDateMatch = Instant.ofEpochMilli(dateMatch.getTime())
                                            .atZone(ZoneId.systemDefault())
                                            .toLocalDate();

                                    System.out.println((j + 1) + ". " + localDateMatch.getDayOfMonth() + "/"
                                            + localDateMatch.getMonthValue() + "/"
                                            + localDateMatch.getYear());
                                }
                                System.out.println("0. Torna al menu gruppo");
                                System.out.print("Inserisci numero della tua scelta: ");
                                int partitaDaEliminare = scanner.nextInt();
                                scanner.nextLine(); // Consuma il newline residuo
                                if (partitaDaEliminare < 0 || partitaDaEliminare > matches.size()) {
                                    System.out.println("Scelta non valida. Operazione annullata.");
                                    break;
                                }
                                if (partitaDaEliminare == 0) {
                                    System.out.println("Tornando al menu gruppo...");
                                    break;
                                }
                                Match matchToDelete = matches.get(partitaDaEliminare - 1);
                                matchesRepo.deleteMatch(matchToDelete.getId());
                                System.out.println("Partita del " + matchToDelete.getDate() + " eliminata con successo!");
                                // Rimuovo la partita dalla lista delle partite
                                matches.remove(matchToDelete);
                                break;

                            case 0:
                                System.out.println("Tornando al menu principale...");
                                inCycle = false;
                                break;
                            case -1:
                                System.out.println("Uscita dal programma...");
                                return;
                        }
                    }
                }
                if (indiceScelto < 0 || indiceScelto > i) {
                    System.out.println("Scelta non valida, riprova.");
                }
            }
        }
    }
}

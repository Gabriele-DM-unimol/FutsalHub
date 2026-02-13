package com.example.futsalhub.GUI.controller;

import com.example.futsalhub.GUI.SceneManager;
import com.example.futsalhub.core.entity.User;
import com.example.futsalhub.core.entity.UserSession;
import com.example.futsalhub.core.repository.UsersRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label feedbackLabel;

    private SceneManager sceneManager;
    private final UsersRepository userRepo = new UsersRepository();

    public void setSceneManager(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
    }

    @FXML
    private void showFeedback(String message, String color) {
        feedbackLabel.setText(message);
        feedbackLabel.setStyle("-fx-text-fill: " + color + ";");
        feedbackLabel.setVisible(true);
    }

    @FXML
    public void handleLogin() {
        String user = usernameField.getText();
        String pass = passwordField.getText();

        if (user.isEmpty() || pass.isEmpty()) {
            showFeedback("❗\u200B Inserisci tutti i dati", "#e67e22");
            return;
        }

        User loggedUser = userRepo.login(user, pass);
        if (loggedUser != null) {
            UserSession.getInstance().setLoggedUser(loggedUser);
            try {
                sceneManager.showStartMenu();
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            showFeedback("❌ Username o Password errati!", "#ff4444");
        }
    }

    @FXML
    public void handleRegister() {
        String user = usernameField.getText();
        String pass = passwordField.getText();

        if (user.isEmpty() || pass.isEmpty()) {
            showFeedback("❗\u200B Inserisci tutti i dati", "#e67e22");
            return;
        }

        userRepo.register(user, pass);
        showFeedback("✅ Registrazione ok! Ora accedi.", "#00C853");
    }
}
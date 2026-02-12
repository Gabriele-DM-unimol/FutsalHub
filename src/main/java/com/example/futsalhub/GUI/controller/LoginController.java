package com.example.futsalhub.GUI.controller;

import com.example.futsalhub.GUI.SceneManager;
import com.example.futsalhub.core.entity.User;
import com.example.futsalhub.core.entity.UserSession;
import com.example.futsalhub.core.repository.UsersRepository;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;

    private SceneManager sceneManager;
    private final UsersRepository userRepo = new UsersRepository();

    public void setSceneManager(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
    }

    @FXML
    public void handleLogin() {
        String user = usernameField.getText();
        String pass = passwordField.getText();

        User loggedUser = userRepo.login(user, pass);

        if (loggedUser != null) {
            UserSession.getInstance().setLoggedUser(loggedUser);
            try {
                sceneManager.showStartScene();
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            showError("Credenziali errate!");
        }
    }

    @FXML
    public void handleRegister() {
        String user = usernameField.getText();
        String pass = passwordField.getText();

        if (user.isEmpty() || pass.isEmpty()) {
            showError("Riempi tutti i campi!");
            return;
        }

        userRepo.register(user, pass);
        showInfo("Registrazione effettuata!");
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.show();
    }

    private void showInfo(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.show();
    }
}
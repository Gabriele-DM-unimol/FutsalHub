package com.example.futsalhub.GUI;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class MainGUI extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        StackPane rootContainer = new StackPane(); // contenitore fisso
        Scene scene = new Scene(rootContainer, 1280, 720);
        scene.getStylesheets().add(getClass().getResource("/css/GreenTheme.css").toExternalForm());

        stage.setScene(scene);
        stage.setTitle("FutsalHub");
        stage.setFullScreen(true);
        stage.setFullScreenExitHint("");
        stage.setFullScreenExitKeyCombination(null);
        stage.setMaximized(true);
        stage.show();

        SceneManager sceneManager = new SceneManager(rootContainer);
        try {
            sceneManager.showLoginScene();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}

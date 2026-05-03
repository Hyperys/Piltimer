package com.piltimer;

import com.piltimer.util.SceneManager;
import com.piltimer.views.HomeView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        SceneManager.setStage(primaryStage);
        
        primaryStage.setTitle("Piltimer - Control de Adherencia");
        primaryStage.setWidth(1024);
        primaryStage.setHeight(768);
        
        // Load custom fonts if any, for now relying on system fonts setup in CSS
        
        HomeView homeView = new HomeView();
        Scene scene = new Scene(homeView.getView(), 1024, 768);
        try {
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
        } catch (Exception e) {
            System.err.println("Could not load CSS: " + e.getMessage());
        }
        
        primaryStage.setScene(scene);
        primaryStage.show();

        // Inicializar el servicio de alarmas y bandeja del sistema
        com.piltimer.service.AlarmService.init();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

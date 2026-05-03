package com.piltimer.util;


import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class SceneManager {
    private static Stage primaryStage;

    public static void setStage(Stage stage) {
        primaryStage = stage;
    }

    public static Stage getStage() {
        return primaryStage;
    }

    /**
     * Switches the current view by replacing the root of the existing Scene.
     * This preserves the CSS stylesheet and avoids layout bugs when the window is maximized.
     * IMPORTANT: The 'newRoot' must NOT already belong to another Scene.
     */
    public static void switchView(Parent newRoot) {
        if (primaryStage != null && primaryStage.getScene() != null) {
            primaryStage.getScene().setRoot(newRoot);
        }
    }
}

package com.piltimer.components;

import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class NavigationBar {

    public static HBox createNavBar(String currentSection, String rightBtnText, Runnable rightBtnAction, boolean isPillButton) {
        HBox globalNav = new HBox();
        globalNav.getStyleClass().add("global-nav");
        globalNav.setAlignment(Pos.CENTER_LEFT);

        // Izquierda: Logo + Separador + Título Dinámico
        Label logo = new Label("PilTimer");
        logo.setStyle("-fx-text-fill: #111111; -fx-font-weight: bold; -fx-font-size: 20px;");
        
        Region verticalLine = new Region();
        verticalLine.setStyle("-fx-background-color: #e0e0e0;");
        verticalLine.setPrefWidth(2);
        verticalLine.setMinHeight(20);
        verticalLine.setMaxHeight(20);
        HBox.setMargin(verticalLine, new Insets(0, 15, 0, 15));

        Label title = new Label(currentSection);
        title.setStyle("-fx-font-size: 17px; -fx-text-fill: #7a7a7a; -fx-font-weight: bold;");

        HBox leftSection = new HBox(logo, verticalLine, title);
        leftSection.setAlignment(Pos.CENTER_LEFT);
        leftSection.setPrefWidth(250);

        Region spacer1 = new Region();
        HBox.setHgrow(spacer1, Priority.ALWAYS);

        // Centro: Enlaces con línea azul activa
        VBox btnInicioBox = createNavButton("Inicio", "Inicio".equals(currentSection), () -> {
            if (!"Inicio".equals(currentSection)) {
                com.piltimer.views.HomeView home = new com.piltimer.views.HomeView();
                com.piltimer.util.SceneManager.switchView(home.getView());
            }
        });
        
        VBox btnHistorialBox = createNavButton("Historial", "Historial".equals(currentSection) || "Historial de Salud".equals(currentSection), () -> {
            if (!"Historial".equals(currentSection) && !"Historial de Salud".equals(currentSection)) {
                com.piltimer.views.HistoryView history = new com.piltimer.views.HistoryView();
                com.piltimer.util.SceneManager.switchView(history.getView());
            }
        });
        
        VBox btnPerfilBox = createNavButton("Perfil", "Perfil".equals(currentSection), () -> {
            if (!"Perfil".equals(currentSection)) {
                com.piltimer.views.ProfileView profile = new com.piltimer.views.ProfileView();
                com.piltimer.util.SceneManager.switchView(profile.getView());
            }
        });

        HBox linksGroup = new HBox(30, btnInicioBox, btnHistorialBox, btnPerfilBox);
        linksGroup.setAlignment(Pos.CENTER);

        Region spacer2 = new Region();
        HBox.setHgrow(spacer2, Priority.ALWAYS);

        // Derecha: Botón rápido
        HBox rightSection = new HBox();
        rightSection.setAlignment(Pos.CENTER_RIGHT);
        rightSection.setPrefWidth(250);
        
        if (rightBtnText != null && rightBtnAction != null) {
            Button rightBtn = new Button(rightBtnText);
            if (isPillButton) {
                rightBtn.setStyle("-fx-background-color: #0066cc; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 20; -fx-padding: 8 20; -fx-cursor: hand;");
            } else {
                rightBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #0066cc; -fx-font-size: 16px; -fx-font-weight: bold; -fx-cursor: hand;");
            }
            rightBtn.setOnAction(e -> rightBtnAction.run());
            rightSection.getChildren().add(rightBtn);
        }

        globalNav.getChildren().addAll(leftSection, spacer1, linksGroup, spacer2, rightSection);
        return globalNav;
    }

    public static HBox createWizardNavBar(Runnable onCancel) {
        return createNavBar("Añadir Medicamento", "Cancelar", onCancel, false);
    }

    private static VBox createNavButton(String text, boolean isActive, Runnable action) {
        VBox container = new VBox(4);
        container.setAlignment(Pos.CENTER);
        
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #333333; -fx-font-size: 15px; -fx-font-weight: bold; -fx-cursor: hand; -fx-padding: 0;");
        btn.setOnAction(e -> action.run());

        Region underline = new Region();
        underline.setPrefHeight(2);
        underline.setMinHeight(2);
        underline.setMaxHeight(2);
        
        // El ancho de la linea sera aprox el 80% del texto.
        int w = text.length() * 8; 
        underline.setMaxWidth(w);
        underline.setStyle(isActive ? "-fx-background-color: #0066cc; -fx-background-radius: 2;" : "-fx-background-color: transparent;");

        container.getChildren().addAll(btn, underline);
        return container;
    }
}

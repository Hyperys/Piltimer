package com.piltimer.views;

import com.piltimer.components.NavigationBar;
import com.piltimer.db.MedicationDAO;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import java.time.YearMonth;

public class ProfileView {
    private VBox root;
    private MedicationDAO dao;

    // Datos mock del usuario
    private String userAge = "62";
    private String userWeight = "75";
    private String userGender = "Masculino";

    private boolean isEditing = false;
    private VBox dataCard;
    private Button btnEdit;

    public ProfileView() {
        try {
            dao = new MedicationDAO();
        } catch (Exception e) {
            e.printStackTrace();
        }
        buildView();
    }

    private void buildView() {
        root = new VBox();
        root.setStyle("-fx-background-color: #f5f5f7;");
        
        // Navigation Bar
        HBox navBar = NavigationBar.createNavBar("Perfil", null, null, false);

        // Centered Content Scrollable
        VBox content = new VBox(40);
        content.setPadding(new Insets(60, 20, 80, 20));
        content.setAlignment(Pos.TOP_CENTER);
        content.setMaxWidth(500);
        content.setMinWidth(400);

        // 1. Avatar Section (Identidad)
        VBox identity = new VBox(15);
        identity.setAlignment(Pos.CENTER);
        
        StackPane avatar = new StackPane();
        Circle circle = new Circle(40, Color.web("#e0e0e0"));
        Label initials = new Label("CD");
        initials.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #7a7a7a;");
        avatar.getChildren().addAll(circle, initials);
        
        Label name = new Label("Cristian Diaz");
        name.setStyle("-fx-font-size: 34px; -fx-font-weight: bold; -fx-text-fill: #1d1d1f;");
        
        identity.getChildren().addAll(avatar, name);

        // 2. Main Data Card (Datos Básicos)
        VBox cardContainer = new VBox(30);
        cardContainer.setAlignment(Pos.CENTER);

        dataCard = new VBox();
        dataCard.getStyleClass().add("card-perfil");
        
        btnEdit = new Button("Editar Datos");
        // Consistencia: Botón color azul letras en blanco
        btnEdit.getStyleClass().add("button-primary");
        btnEdit.setPrefWidth(200);
        btnEdit.setMinHeight(45);

        refreshDataCard();

        cardContainer.getChildren().addAll(dataCard, btnEdit);

        // 3. Adherence Card (El Valor de tu Tesis)
        int adherence = 0;
        try {
            adherence = dao.getMonthlyAdherencePct(YearMonth.now());
        } catch (Exception ignored) {}

        VBox adherenceCard = new VBox(20);
        adherenceCard.getStyleClass().add("card-perfil");
        adherenceCard.setPrefWidth(320);
        adherenceCard.setMaxWidth(320);
        adherenceCard.setAlignment(Pos.CENTER);
        VBox.setMargin(adherenceCard, new Insets(20, 0, 0, 0)); // Espacio extra

        Label adherenceTitle = new Label("Adherencia Global");
        adherenceTitle.setStyle("-fx-font-size: 15px; -fx-text-fill: #7a7a7a; -fx-font-weight: bold;");
        
        Label adherenceValue = new Label(adherence + "%");
        adherenceValue.setStyle("-fx-font-size: 56px; -fx-font-weight: bold; -fx-text-fill: #007aff;");
        
        adherenceCard.getChildren().addAll(adherenceTitle, adherenceValue);

        content.getChildren().addAll(identity, cardContainer, adherenceCard);

        // Wrapper for centering the content column
        StackPane centeredWrapper = new StackPane(content);
        centeredWrapper.setAlignment(Pos.TOP_CENTER);
        centeredWrapper.setMinWidth(1000);

        ScrollPane scroll = new ScrollPane(centeredWrapper);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background-insets: 0; -fx-padding: 0;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        root.getChildren().addAll(navBar, scroll);
    }

    private void toggleEditMode() {
        isEditing = !isEditing;
        if (isEditing) {
            btnEdit.setText("Guardar Cambios");
        } else {
            btnEdit.setText("Editar Datos");
        }
        refreshDataCard();
    }

    private void refreshDataCard() {
        dataCard.getChildren().clear();
        
        if (isEditing) {
            javafx.scene.control.TextField txtAge = new javafx.scene.control.TextField(userAge);
            txtAge.setStyle("-fx-font-size: 15px; -fx-pref-width: 60; -fx-alignment: center;");
            
            javafx.scene.control.TextField txtWeight = new javafx.scene.control.TextField(userWeight);
            txtWeight.setStyle("-fx-font-size: 15px; -fx-pref-width: 60; -fx-alignment: center;");
            
            javafx.scene.control.ComboBox<String> cmbGender = new javafx.scene.control.ComboBox<>();
            cmbGender.getItems().addAll("Masculino", "Femenino", "Otro");
            cmbGender.setValue(userGender);
            cmbGender.setStyle("-fx-font-size: 14px;");

            dataCard.getChildren().addAll(
                createEditRow("Edad", txtAge, "años"),
                createEditRow("Peso", txtWeight, "kg"),
                createEditRow("Sexo", cmbGender, "")
            );

            btnEdit.setOnAction(e -> {
                userAge = txtAge.getText();
                userWeight = txtWeight.getText();
                userGender = cmbGender.getValue();
                toggleEditMode();
            });
        } else {
            dataCard.getChildren().addAll(
                createDataRow("Edad", userAge + " años"),
                createDataRow("Peso", userWeight + " kg"),
                createDataRow("Sexo", userGender)
            );
            
            btnEdit.setOnAction(e -> toggleEditMode());
        }
    }

    private HBox createEditRow(String label, javafx.scene.Node inputNode, String suffixStr) {
        HBox row = new HBox(10);
        row.getStyleClass().add("data-row");
        row.setAlignment(Pos.CENTER_LEFT);
        
        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-size: 15px; -fx-text-fill: #7a7a7a;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        HBox inputContainer = new HBox(8);
        inputContainer.setAlignment(Pos.CENTER_RIGHT);
        inputContainer.getChildren().add(inputNode);
        
        if (!suffixStr.isEmpty()) {
            Label suffix = new Label(suffixStr);
            suffix.setStyle("-fx-font-size: 15px; -fx-text-fill: #1d1d1f;");
            inputContainer.getChildren().add(suffix);
        }
        
        row.getChildren().addAll(lbl, spacer, inputContainer);
        return row;
    }

    private HBox createDataRow(String label, String value) {
        HBox row = new HBox();
        row.getStyleClass().add("data-row");
        row.setAlignment(Pos.CENTER_LEFT);
        
        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-size: 15px; -fx-text-fill: #7a7a7a;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Label val = new Label(value);
        val.setStyle("-fx-font-size: 16px; -fx-text-fill: #1d1d1f; -fx-font-weight: bold;");
        
        row.getChildren().addAll(lbl, spacer, val);
        return row;
    }

    public VBox getView() {
        return root;
    }
}

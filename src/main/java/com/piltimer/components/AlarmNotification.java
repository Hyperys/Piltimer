package com.piltimer.components;

import com.piltimer.db.MedicationDAO;
import com.piltimer.models.Medication;
import com.piltimer.util.SceneManager;
import com.piltimer.views.HomeView;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Notificacion flotante estilo iOS para recordatorios de Piltimer.
 * Registra la accion del usuario (Tomar / Posponer) en la base de datos
 * y refresca HomeView si esta activa.
 */
public class AlarmNotification {

    private final Medication medication;
    private final String scheduleStr; // e.g. "08:00 AM"
    private final double width  = 380;
    private final double height = 120;

    public AlarmNotification(Medication medication, String scheduleStr) {
        this.medication  = medication;
        this.scheduleStr = scheduleStr;
    }

    public void show() {
        Platform.runLater(() -> {
            Stage popupStage = new Stage();
            popupStage.initStyle(StageStyle.TRANSPARENT);
            popupStage.setAlwaysOnTop(true);

            // --- Contenedor Principal ---
            VBox root = new VBox(6);
            root.setPadding(new Insets(16));
            root.setStyle(
                "-fx-background-color: rgba(255,255,255,0.97);" +
                "-fx-background-radius: 20;" +
                "-fx-border-radius: 20;" +
                "-fx-border-color: rgba(200,200,200,0.5);" +
                "-fx-border-width: 1;"
            );
            DropShadow shadow = new DropShadow();
            shadow.setColor(Color.rgb(0, 0, 0, 0.2));
            shadow.setRadius(24);
            shadow.setOffsetY(8);
            root.setEffect(shadow);

            // --- Encabezado ---
            Label lblApp = new Label("\uD83D\uDC8A Piltimer \u2014 Recordatorio");
            lblApp.setStyle("-fx-font-size: 11; -fx-text-fill: #8e8e93; -fx-font-weight: bold;");

            // --- Texto principal ---
            String dosisLabel = medication.getDoseAmount() + " " + medication.getPresentation()
                                + "  \u00b7  " + scheduleStr;
            Label lblTitulo = new Label(medication.getName());
            lblTitulo.setStyle("-fx-font-size: 17; -fx-font-weight: bold; -fx-text-fill: #1d1d1f;");
            Label lblDosis = new Label(dosisLabel);
            lblDosis.setStyle("-fx-font-size: 13; -fx-text-fill: #7a7a7a;");
            VBox textContainer = new VBox(2, lblTitulo, lblDosis);

            // --- Botones ---
            Button btnTomar = new Button("Tomar");
            btnTomar.setStyle("-fx-background-color: #0066cc; -fx-text-fill: white; " +
                              "-fx-background-radius: 12; -fx-font-weight: bold; " +
                              "-fx-padding: 5 18; -fx-cursor: hand;");
            btnTomar.setOnAction(e -> {
                logAndClose(popupStage, root, "TAKEN");
            });

            Button btnPosponer = new Button("Posponer");
            btnPosponer.setStyle("-fx-background-color: transparent; -fx-text-fill: #0066cc; " +
                                 "-fx-font-size: 13; -fx-cursor: hand; -fx-padding: 0;");
            btnPosponer.setOnAction(e -> {
                closeWithAnimation(popupStage, root); // Solo cierra, no registra
            });

            VBox actionButtons = new VBox(6, btnTomar, btnPosponer);
            actionButtons.setAlignment(Pos.CENTER_RIGHT);

            HBox mainLayout = new HBox(16, textContainer, actionButtons);
            mainLayout.setAlignment(Pos.CENTER_LEFT);
            HBox.setHgrow(textContainer, Priority.ALWAYS);

            root.getChildren().addAll(lblApp, mainLayout);

            // --- Escena y posicion ---
            Scene scene = new Scene(root, width, height);
            scene.setFill(Color.TRANSPARENT);
            popupStage.setScene(scene);

            Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
            double targetX = bounds.getMaxX() - width - 20;
            double targetY = 40;

            popupStage.setX(bounds.getMaxX());
            popupStage.setY(targetY);
            popupStage.show();

            // --- Animacion de entrada: ease-out ---
            final double startX = bounds.getMaxX();
            final double endX   = targetX;
            final int[] frame = {0};
            final int totalFrames = 30;
            Timeline slideIn = new Timeline(new KeyFrame(Duration.millis(12), ev -> {
                frame[0]++;
                double t      = (double) frame[0] / totalFrames;
                double eased  = Math.sin(t * Math.PI / 2);
                popupStage.setX(startX - (startX - endX) * eased);
            }));
            slideIn.setCycleCount(totalFrames);
            slideIn.setOnFinished(ev -> popupStage.setX(endX));
            slideIn.play();

            // --- Auto-dismiss despues de 15 segundos ---
            Timeline autoDismiss = new Timeline(
                new KeyFrame(Duration.seconds(15), e -> closeWithAnimation(popupStage, root))
            );
            autoDismiss.play();
        });
    }

    /**
     * Registra la toma en la BD y luego cierra con animacion.
     * La escritura en BD se hace en un hilo de background para no bloquear el FX thread.
     */
    private void logAndClose(Stage stage, VBox root, String status) {
        closeWithAnimation(stage, root); // Cierra visualmente de inmediato (mejor UX)
        new Thread(() -> {
            try {
                MedicationDAO dao = new MedicationDAO();
                dao.logTakenMedication(
                    medication.getId(),
                    scheduleStr,
                    LocalDate.now(),
                    LocalTime.now(),
                    status
                );
                System.out.println("[AlarmNotification] " + medication.getName()
                                   + " -> " + status + " @ " + scheduleStr);

                // Refrescar HomeView en el FX thread
                Platform.runLater(() -> {
                    try {
                        HomeView home = new HomeView();
                        SceneManager.switchView(home.getView());
                    } catch (Exception ex) {
                        System.err.println("[AlarmNotification] No se pudo refrescar HomeView: " + ex.getMessage());
                    }
                });
            } catch (Exception ex) {
                System.err.println("[AlarmNotification] Error al registrar: " + ex.getMessage());
                ex.printStackTrace();
            }
        }, "alarm-log").start();
    }

    private void closeWithAnimation(Stage stage, VBox root) {
        FadeTransition fade = new FadeTransition(Duration.millis(350), root);
        fade.setFromValue(1.0);
        fade.setToValue(0.0);
        fade.setOnFinished(e -> stage.close());
        fade.play();
    }
}

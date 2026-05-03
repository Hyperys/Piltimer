package com.piltimer.views;

import com.piltimer.components.NavigationBar;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Button;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.scene.Scene;
import javafx.scene.effect.DropShadow;
import javafx.geometry.Bounds;
import java.util.List;
import java.util.ArrayList;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import com.piltimer.db.MedicationDAO;
import com.piltimer.models.Medication;
import com.piltimer.models.MedicationLog;
import com.piltimer.util.SceneManager;

public class HistoryView {
    private VBox root;
    private YearMonth currentMonth = YearMonth.now();
    private GridPane calendarGrid;
    private Label calTitle;
    private MedicationDAO dao;
    private int totalDoses = 0;
    private ScrollPane scrollPane;

    public HistoryView() {
        buildView();
    }

    private Region createSvgIcon(String path, int size, String color) {
        Region icon = new Region();
        icon.setStyle("-fx-shape: '" + path + "'; -fx-background-color: " + color + ";");
        icon.setMinSize(size, size);
        icon.setMaxSize(size, size);
        return icon;
    }

    private void buildView() {
        root = new VBox();
        root.getStyleClass().add("root");
        
        List<Medication> activeMeds = new ArrayList<>();
        int adherencePct = 0;
        double[] weeklyRatios = new double[7];

        try {
            dao = new MedicationDAO();
            activeMeds = dao.findAllActive();
            for (Medication m : activeMeds) totalDoses += m.getScheduleTimes().size();
            adherencePct   = dao.getMonthlyAdherencePct(YearMonth.now());
            weeklyRatios   = dao.getWeeklyAdherence();
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Nav Bar
        HBox navBar = NavigationBar.createNavBar("Historial", null, null, false);

        // Content
        VBox content = new VBox(30);
        content.setPadding(new Insets(32, 60, 40, 60));
        content.setAlignment(Pos.TOP_CENTER);
        content.setMaxWidth(1050);
        content.setMinWidth(1050);

        // 1. Hero Card — porcentaje dinamico
        HBox heroCard = new HBox(20);
        heroCard.getStyleClass().add("card");
        heroCard.setPadding(new Insets(40));
        heroCard.setAlignment(Pos.CENTER_LEFT);
        
        VBox heroTexts = new VBox(10);
        String heroTitleText = adherencePct >= 80 ? "Tu constancia, recompensada"
                             : adherencePct >= 50  ? "Buen progreso, sigue adelante"
                             : activeMeds.isEmpty() ? "Bienvenido a Piltimer"
                             : "Puedes mejorar tu adherencia";
        String heroSubText  = adherencePct >= 80
            ? "Has mantenido un nivel excepcional de adherencia este mes. Sigue así para\nmejorar tu bienestar."
            : activeMeds.isEmpty()
            ? "Aun no tienes medicamentos registrados. Añade uno para empezar a registrar tu adherencia."
            : "Registra tus tomas diarias para mejorar tu puntaje de adherencia este mes.";

        Label heroTitle = new Label(heroTitleText);
        heroTitle.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #004d99;");
        Label heroSub = new Label(heroSubText);
        heroSub.setStyle("-fx-font-size: 16px; -fx-text-fill: #727272;");
        heroTexts.getChildren().addAll(heroTitle, heroSub);
        
        Region heroSpacer = new Region();
        HBox.setHgrow(heroSpacer, Priority.ALWAYS);
        
        // Color del porcentaje segun nivel
        String pctColor = adherencePct >= 80 ? "#0066cc" : adherencePct >= 50 ? "#ff9f43" : "#ea5455";
        Label percent = new Label(adherencePct + "%");
        percent.setStyle("-fx-font-size: 48px; -fx-font-weight: bold; -fx-text-fill: " + pctColor + ";");
        
        heroCard.getChildren().addAll(heroTexts, heroSpacer, percent);

        // 2. Info Cards
        FlowPane infoCards = new FlowPane(20, 20);
        infoCards.setAlignment(Pos.CENTER);

        // Card A: Cumplimiento Semanal — barras dinamicas
        VBox cardA = new VBox(20);
        cardA.getStyleClass().add("card");
        cardA.setPadding(new Insets(20));
        cardA.setPrefWidth(450);
        Label titleA = new Label("Cumplimiento Semanal");
        titleA.setStyle("-fx-font-weight: bold; -fx-text-fill: #86868b; -fx-font-size: 14px;");

        HBox weekColumns = new HBox();
        weekColumns.setAlignment(Pos.BOTTOM_CENTER);
        weekColumns.setPrefHeight(120);

        String[] dayLetters = {"L", "M", "M", "J", "V", "S", "D"};
        int todayIdx = LocalDate.now().getDayOfWeek().getValue() - 1; // 0=Mon, 6=Sun
        double maxH = 80.0;

        for (int i = 0; i < 7; i++) {
            double ratio = (weeklyRatios != null && i < weeklyRatios.length) ? weeklyRatios[i] : 0.0;
            double barH = Math.max(2, ratio * maxH);
            String color = (i == todayIdx) ? "#0066cc" : "#d2d2d7";

            Region bar = new Region();
            bar.setPrefSize(24, barH);
            bar.setMaxWidth(24);
            bar.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 6px 6px 0 0;");

            Label dl = new Label(dayLetters[i]);
            dl.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #86868b;");

            VBox col = new VBox(8);
            col.setAlignment(Pos.BOTTOM_CENTER);
            col.getChildren().addAll(bar, dl);
            
            HBox.setHgrow(col, Priority.ALWAYS);
            weekColumns.getChildren().add(col);
        }

        cardA.getChildren().addAll(titleA, weekColumns);

        // Card B: Medicamentos Frecuentes — lista dinamica de la BD
        VBox cardB = new VBox(15);
        cardB.getStyleClass().add("card");
        cardB.setPadding(new Insets(20));
        cardB.setPrefWidth(450);
        Label titleB = new Label("Medicamentos Activos");
        titleB.setStyle("-fx-font-weight: bold; -fx-text-fill: #727272;");
        VBox medList = new VBox(10);
        
        if (activeMeds.isEmpty()) {
             Label emptyLbl = new Label("No hay medicamentos registrados.");
             emptyLbl.setStyle("-fx-text-fill: #727272; -fx-font-size: 13px;");
             medList.getChildren().add(emptyLbl);
        } else {
             for (Medication m : activeMeds) {
                  medList.getChildren().add(createMedRow(m));
             }
        }
        
        cardB.getChildren().addAll(titleB, medList);

        infoCards.getChildren().addAll(cardA, cardB);


        // 3. Calendar
        VBox calendarCard = new VBox(30);
        calendarCard.getStyleClass().add("card");
        calendarCard.setPadding(new Insets(40));
        calendarCard.setAlignment(Pos.TOP_CENTER);
        
        HBox calHeader = new HBox(15);
        calHeader.setAlignment(Pos.CENTER_LEFT);

        calTitle = new Label();
        calTitle.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-cursor: hand;");
        
        Region calSpc = new Region();
        HBox.setHgrow(calSpc, Priority.ALWAYS);
        
        Button btnCalendar = new Button();
        btnCalendar.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
        Label calGlyph = new Label("📅");
        calGlyph.setStyle("-fx-font-size: 18px;");
        btnCalendar.setGraphic(calGlyph);
        btnCalendar.setOnAction(e -> showMonthPickerPopover(btnCalendar));
        calTitle.setOnMouseClicked(e -> showMonthPickerPopover(btnCalendar));

        Button btnPrev = new Button("<");
        btnPrev.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-background-color: transparent; -fx-cursor: hand;");
        btnPrev.setOnAction(e -> {
            currentMonth = currentMonth.minusMonths(1);
            refreshCalendar();
        });

        Button btnNext = new Button(">");
        btnNext.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-background-color: transparent; -fx-cursor: hand;");
        btnNext.setOnAction(e -> {
            currentMonth = currentMonth.plusMonths(1);
            refreshCalendar();
        });

        calHeader.getChildren().addAll(calTitle, calSpc, btnCalendar, btnPrev, btnNext);

        calendarGrid = new GridPane();
        calendarGrid.setAlignment(Pos.CENTER);
        calendarGrid.setHgap(15);
        calendarGrid.setVgap(15);

        refreshCalendar();

        // Legend
        HBox legend = new HBox(20);
        legend.setAlignment(Pos.CENTER);
        legend.setPadding(new Insets(20, 0, 0, 0));
        legend.setStyle("-fx-border-color: #eeeeee transparent transparent transparent; -fx-border-width: 1px;");
        legend.getChildren().addAll(
            createLegendItem("Completada", "#28c76f"),
            createLegendItem("Parcial", "#ff9f43"),
            createLegendItem("Omitida", "#ea5455")
        );

        calendarCard.getChildren().addAll(calHeader, calendarGrid, legend);

        content.getChildren().addAll(heroCard, infoCards, calendarCard);

        StackPane centerWrapper = new StackPane(content);
        centerWrapper.setAlignment(Pos.TOP_CENTER);
        centerWrapper.setPadding(new Insets(0, 0, 80, 0)); // Bottom padding to prevent cutoff
        
        scrollPane = new ScrollPane(centerWrapper);
        scrollPane.setFitToWidth(true);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.ALWAYS); // Force slider to appear
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background-insets: 0; -fx-padding: 0;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        root.getChildren().addAll(navBar, scrollPane);
    }

    private HBox createMedRow(Medication m) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        Region icon = createSvgIcon("M16,6 L8,14 C6.9,15.1 5.1,15.1 4,14 C2.9,12.9 2.9,11.1 4,10 L12,2 C13.1,0.9 14.9,0.9 16,2 C17.1,3.1 17.1,4.9 16,6 Z M6,12 L12,6", 16, "#0066cc");
        Label lblName = new Label(m.getName());
        lblName.setStyle("-fx-font-size: 14px;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label lblPct = new Label(m.getDoseAmount() + " " + m.getPresentation());
        lblPct.setStyle("-fx-font-weight: bold; -fx-text-fill: #0066cc;");

        row.getChildren().addAll(icon, lblName, spacer, lblPct);
        return row;
    }

    private StackPane createDayCircle(int day, String type, boolean highlight) {
        StackPane sp = new StackPane();
        sp.setMinSize(60, 60);
        sp.setMaxSize(60, 60);
        
        Circle circle = new Circle(30);
        Label lbl = new Label(String.valueOf(day));
        lbl.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        switch (type) {
            case "green":
            case "green-bordered":
                circle.setFill(Color.web("#28c76f"));
                lbl.setTextFill(Color.WHITE);
                break;
            case "yellow":
                circle.setFill(Color.web("#ffb822")); // Using a more solid yellow-orange from the image
                lbl.setTextFill(Color.WHITE);
                break;
            case "red":
                circle.setFill(Color.web("#ea5455"));
                lbl.setTextFill(Color.WHITE);
                break;
            case "faint":
                circle.setFill(Color.TRANSPARENT);
                lbl.setTextFill(Color.web("#dddddd"));
                break;
            case "faint-future":
                circle.setFill(Color.TRANSPARENT);
                lbl.setTextFill(Color.web("#555555"));
                break;
        }

        if (highlight) {
            circle.setStroke(Color.web("#0066cc"));
            circle.setStrokeWidth(3);
        }

        sp.getChildren().addAll(circle, lbl);
        
        // Hover State for UX
        sp.setCursor(javafx.scene.Cursor.HAND);
        sp.setOnMouseEntered(e -> circle.setOpacity(0.8));
        sp.setOnMouseExited(e -> circle.setOpacity(1.0));
        
        return sp;
    }

    private HBox createLegendItem(String text, String colorStr) {
        HBox hb = new HBox(5);
        hb.setAlignment(Pos.CENTER);
        Circle c = new Circle(4, Color.web(colorStr));
        Label l = new Label(text);
        l.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #111111;");
        hb.getChildren().addAll(c, l);
        return hb;
    }

    private void refreshCalendar() {
        calendarGrid.getChildren().clear();

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("MMMM yyyy", new Locale("es", "ES"));
        String monthTitle = dtf.format(currentMonth.atDay(1));
        monthTitle = Character.toUpperCase(monthTitle.charAt(0)) + monthTitle.substring(1);
        calTitle.setText(monthTitle);

        String[] daysOfWeek = {"DOM", "LUN", "MAR", "MIÉ", "JUE", "VIE", "SÁB"};
        for (int i = 0; i < 7; i++) {
            Label d = new Label(daysOfWeek[i]);
            d.setStyle("-fx-text-fill: #999999; -fx-font-weight: bold; -fx-font-size: 12px;");
            GridPane.setHalignment(d, javafx.geometry.HPos.CENTER);
            calendarGrid.add(d, i, 0);
        }

        LocalDate today = LocalDate.now();
        int daysInMonth = currentMonth.lengthOfMonth();
        LocalDate firstOfMonth = currentMonth.atDay(1);
        int offset = firstOfMonth.getDayOfWeek().getValue() % 7;

        LocalDate prevMonthLastDay = currentMonth.minusMonths(1).atEndOfMonth();
        for (int i = 0; i < offset; i++) {
            calendarGrid.add(createDayCircle(prevMonthLastDay.getDayOfMonth() - offset + 1 + i, "faint", false), i, 1);
        }

        for (int day = 1; day <= daysInMonth; day++) {
            LocalDate date = currentMonth.atDay(day);
            int idx = offset + day - 1;
            int col = idx % 7;
            int row = 1 + idx / 7;

            String colorType = "faint-future";
            if (!date.isAfter(today)) {
                if (totalDoses == 0) {
                    colorType = "faint";
                } else {
                    long taken = 0;
                    if (dao != null) {
                        try {
                            List<MedicationLog> logsForDay = dao.getLogsForDate(date);
                            taken = logsForDay.stream().filter(l -> "TAKEN".equals(l.getStatus())).count();
                        } catch(Exception ignored){}
                    }
                    if (taken >= totalDoses) colorType = "green";
                    else if (taken > 0) colorType = "yellow";
                    else if (date.isBefore(today)) colorType = "red";
                    else colorType = "faint";
                }
            }
            calendarGrid.add(createDayCircle(day, colorType, date.equals(today)), col, row);
        }

        int lastIdx = offset + daysInMonth;
        int nextDay = 1;
        while (lastIdx % 7 != 0) {
            calendarGrid.add(createDayCircle(nextDay++, "faint-future", false), lastIdx % 7, 1 + lastIdx / 7);
            lastIdx++;
        }
    }

    private void showMonthPickerPopover(Button trigger) {
        Stage owner = SceneManager.getStage();
        if (owner == null) return;

        Stage popover = new Stage();
        popover.initOwner(owner);
        popover.initStyle(StageStyle.TRANSPARENT);
        
        VBox rootModal = new VBox(20);
        rootModal.setPadding(new Insets(20));
        rootModal.setStyle(
            "-fx-background-color: #ffffff; " +
            "-fx-background-radius: 12; " +
            "-fx-border-radius: 12; " +
            "-fx-border-color: rgba(0, 0, 0, 0.1); " +
            "-fx-border-width: 1;"
        );
        rootModal.setAlignment(Pos.CENTER);

        // macOS Shadow
        DropShadow shadow = new DropShadow();
        shadow.setRadius(30);
        shadow.setOffsetY(10);
        shadow.setColor(Color.rgb(0, 0, 0, 0.15));
        rootModal.setEffect(shadow);

        HBox yearNav = new HBox(15);
        yearNav.setAlignment(Pos.CENTER);
        Button btnPrevYear = new Button("<");
        btnPrevYear.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-font-weight: bold; -fx-font-size: 16px;");
        Label lblYear = new Label(String.valueOf(currentMonth.getYear()));
        lblYear.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #1d1d1f;");
        Button btnNextYear = new Button(">");
        btnNextYear.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-font-weight: bold; -fx-font-size: 16px;");
        yearNav.getChildren().addAll(btnPrevYear, lblYear, btnNextYear);

        GridPane monthGrid = new GridPane();
        monthGrid.setHgap(10);
        monthGrid.setVgap(10);
        monthGrid.setAlignment(Pos.CENTER);

        String[] monthNames = {"Ene", "Feb", "Mar", "Abr", "May", "Jun", "Jul", "Ago", "Sep", "Oct", "Nov", "Dic"};
        int[] yearState = { currentMonth.getYear() };

        Runnable rebuildMonths = () -> {
            monthGrid.getChildren().clear();
            lblYear.setText(String.valueOf(yearState[0]));
            for (int i = 0; i < 12; i++) {
                int monthVal = i + 1;
                Button mBtn = new Button(monthNames[i]);
                mBtn.setMinSize(60, 40);
                
                String baseStyle = "-fx-cursor: hand; -fx-padding: 8 12; -fx-background-radius: 8; -fx-font-size: 14px; ";
                if (yearState[0] == currentMonth.getYear() && monthVal == currentMonth.getMonthValue()) {
                    mBtn.setStyle(baseStyle + "-fx-background-color: #0066cc; -fx-text-fill: white;");
                } else {
                    mBtn.setStyle(baseStyle + "-fx-background-color: transparent; -fx-text-fill: #1d1d1f;");
                    mBtn.setOnMouseEntered(e -> mBtn.setStyle(baseStyle + "-fx-background-color: #f0f0f0; -fx-text-fill: #1d1d1f;"));
                    mBtn.setOnMouseExited(e -> mBtn.setStyle(baseStyle + "-fx-background-color: transparent; -fx-text-fill: #1d1d1f;"));
                }
                
                mBtn.setOnAction(e -> {
                    currentMonth = YearMonth.of(yearState[0], monthVal);
                    refreshCalendar();
                    popover.hide();
                });
                monthGrid.add(mBtn, i % 4, i / 4);
            }
        };

        btnPrevYear.setOnAction(e -> { yearState[0]--; rebuildMonths.run(); });
        btnNextYear.setOnAction(e -> { yearState[0]++; rebuildMonths.run(); });

        rebuildMonths.run();

        rootModal.getChildren().addAll(yearNav, monthGrid);
        Scene scene = new Scene(rootModal);
        scene.setFill(Color.TRANSPARENT);
        popover.setScene(scene);

        // Position Popover below trigger
        Bounds bounds = trigger.localToScreen(trigger.getBoundsInLocal());
        popover.setX(bounds.getMinX() - 100); // Offset to center a bit
        popover.setY(bounds.getMaxY() + 5);

        // Light Dismiss
        popover.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
            if (!isNowFocused) {
                popover.hide();
            }
        });
        
        // Hide on scroll to prevent "orphaned" popover
        if (scrollPane != null) {
            javafx.beans.value.ChangeListener<Number> scrollHideListener = (obs, old, newVal) -> popover.hide();
            scrollPane.vvalueProperty().addListener(scrollHideListener);
            popover.setOnHidden(e -> scrollPane.vvalueProperty().removeListener(scrollHideListener));
        }

        popover.show();
    }

    public VBox getView() {
        return root;
    }
}

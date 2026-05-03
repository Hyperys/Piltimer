package com.piltimer.views;

import com.piltimer.components.NavigationBar;
import com.piltimer.db.MedicationDAO;
import com.piltimer.models.Medication;
import com.piltimer.util.SceneManager;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Cursor;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Duration;

public class WizardView {
    private StackPane root;
    private Label iosToast;
    private StackPane contentArea; // StackPane is bulletproof for centering
    private int currentStep = 1;
    private Medication draftMedication;

    // SVG Paths for icons
    private final String ICON_PILL = "M16,6 L8,14 C6.9,15.1 5.1,15.1 4,14 C2.9,12.9 2.9,11.1 4,10 L12,2 C13.1,0.9 14.9,0.9 16,2 C17.1,3.1 17.1,4.9 16,6 Z M6,12 L12,6";
    private final String ICON_CAPSULE = "M6,10 L14,18 C15.1,19.1 16.9,19.1 18,18 C19.1,16.9 19.1,15.1 18,14 L10,6 C8.9,4.9 7.1,4.9 6,6 C4.9,7.1 4.9,8.9 6,10 Z M8,12 L12,8";
    private final String ICON_DROPS = "M12,2 L12,2 C15,6 18,10 18,14 C18,17.3137 15.3137,20 12,20 C8.68629,20 6,17.3137 6,14 C6,10 9,6 12,2 Z";
    private final String ICON_SYRINGE = "M13,3H11V5H9V7H11V9L6,14L5,13L3,15L6,18L8,16L7,15L12,10V12H14V10H16V8H14V6H16V4H14V3H13ZM15,20V22H17V20H15Z";
    private final String ICON_INHALER = "M15,5 C15,3.34 13.66,2 12,2 C10.34,2 9,3.34 9,5 V10 H5 V22 H15 V10 H15 V5 Z";
    private final String ICON_OTHER = "M12,2A10,10 0 1,0 22,12A10,10 0 0,0 12,2M12,7A2,2 0 1,1 10,9A2,2 0 0,1 12,7M12,17A2,2 0 1,1 14,15A2,2 0 0,1 12,17";

    private int hour = 8;
    private int minute = 0;
    private boolean isAm = true;

    public WizardView() {
        draftMedication = new Medication();
        buildView();
    }

    public WizardView(Medication existingMed) {
        this.draftMedication = existingMed;
        buildView();
    }

    private Region createSvgIcon(String svgPath, int size, String color) {
        Region icon = new Region();
        icon.setStyle("-fx-shape: '" + svgPath + "'; -fx-background-color: " + color + ";");
        icon.setMinSize(size, size);
        icon.setMaxSize(size, size);
        return icon;
    }

    private void buildView() {
        root = new StackPane();
        root.getStyleClass().add("root");

        HBox navBar = NavigationBar.createWizardNavBar(this::goHome);

        contentArea = new StackPane();
        contentArea.setAlignment(Pos.TOP_CENTER);
        contentArea.setPadding(new Insets(40, 20, 40, 20));

        ScrollPane scrollPane = new ScrollPane(contentArea);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background-insets: 0; -fx-padding: 0;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        VBox mainColumn = new VBox();
        mainColumn.setMaxWidth(Double.MAX_VALUE);
        mainColumn.setMaxHeight(Double.MAX_VALUE);
        mainColumn.getChildren().addAll(navBar, scrollPane);

        iosToast = new Label();
        iosToast.getStyleClass().add("ios-toast");
        iosToast.setVisible(false);
        iosToast.setManaged(false);
        iosToast.setMouseTransparent(true);
        StackPane.setAlignment(iosToast, Pos.TOP_CENTER);
        StackPane.setMargin(iosToast, new Insets(112, 24, 0, 24));

        root.getChildren().addAll(mainColumn, iosToast);

        loadStep(currentStep);
    }

    /**
     * Banner tipo iOS: compacto, arriba centrado; al terminar ejecuta
     * {@code after}.
     */
    private void showIosToast(String message, Runnable after) {
        iosToast.setText(message);
        iosToast.setVisible(true);
        iosToast.setManaged(true);
        iosToast.setOpacity(0);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(220), iosToast);
        fadeIn.setToValue(1);
        fadeIn.setOnFinished(e -> {
            PauseTransition pause = new PauseTransition(Duration.seconds(2.2));
            pause.setOnFinished(ev -> {
                FadeTransition fadeOut = new FadeTransition(Duration.millis(280), iosToast);
                fadeOut.setFromValue(1);
                fadeOut.setToValue(0);
                fadeOut.setOnFinished(ev2 -> {
                    iosToast.setVisible(false);
                    iosToast.setManaged(false);
                    if (after != null) {
                        after.run();
                    }
                });
                fadeOut.play();
            });
            pause.play();
        });
        fadeIn.play();
    }

    private void loadStep(int step) {
        contentArea.getChildren().clear();
        currentStep = step;

        switch (step) {
            case 1:
                buildStep1();
                break;
            case 2:
                buildStep2();
                break;
            case 3:
                buildStep3();
                break;
            case 4:
                buildStep4();
                break;
            case 5:
                buildStep5();
                break;
        }
    }

    private final MedicationDAO medicationDAO = new MedicationDAO();

    private void nextStep() {
        if (currentStep < 5)
            loadStep(currentStep + 1);
    }

    private void goHome() {
        HomeView home = new HomeView();
        SceneManager.switchView(home.getView());
    }

    // --- STEP 1: Identificación ---
    private void buildStep1() {
        final int PAGE_SIZE = 10;

        VBox stepContainer = new VBox(28);
        stepContainer.setAlignment(Pos.TOP_CENTER);
        stepContainer.setMaxWidth(900);

        // --- Barra de búsqueda ---
        TextField searchField = new TextField();
        searchField.setPromptText("Buscar medicamento...");
        searchField.getStyleClass().add("search-field");
        searchField.setMaxWidth(700);

        Label lblSugerencias = new Label("CATÁLOGO DE MEDICAMENTOS");
        lblSugerencias.setStyle("-fx-font-weight: bold; -fx-text-fill: #727272; -fx-font-size: 14px;");

        // --- Grid de tarjetas ---
        FlowPane suggestions = new FlowPane(24, 18);
        suggestions.setAlignment(Pos.CENTER);
        suggestions.setMaxWidth(860);

        // --- Controles de paginación ---
        Button btnPrev = new Button("← Anterior");
        btnPrev.setStyle(
            "-fx-background-color: white; -fx-border-color: #e0e0e0; -fx-border-radius: 8;" +
            "-fx-background-radius: 8; -fx-font-size: 14px; -fx-padding: 8 20; -fx-cursor: hand;");

        Label lblPage = new Label();
        lblPage.setStyle("-fx-font-size: 14px; -fx-text-fill: #555; -fx-font-weight: 600;");

        Button btnNext = new Button("Siguiente →");
        btnNext.setStyle(
            "-fx-background-color: #0066cc; -fx-text-fill: white; -fx-border-radius: 8;" +
            "-fx-background-radius: 8; -fx-font-size: 14px; -fx-padding: 8 20; -fx-cursor: hand; -fx-font-weight: bold;");

        HBox pagination = new HBox(16, btnPrev, lblPage, btnNext);
        pagination.setAlignment(Pos.CENTER);

        // --- Estado de paginación (array para captura en lambda) ---
        final int[] currentPage = {0};

        // --- Función principal: renderiza la página actual ---
        Runnable render = () -> {
            suggestions.getChildren().clear();
            String filter = searchField.getText().trim();
            try {
                int total = medicationDAO.getCatalogCount(filter);
                int totalPages = Math.max(1, (int) Math.ceil((double) total / PAGE_SIZE));

                // Ajuste de página al cambiar el filtro
                if (currentPage[0] >= totalPages) currentPage[0] = 0;

                java.util.List<String> list = filter.isBlank()
                    ? medicationDAO.getCatalogPage(currentPage[0], PAGE_SIZE)
                    : medicationDAO.searchCatalogPage(filter, currentPage[0], PAGE_SIZE);

                // Actualizar label de página
                lblPage.setText("Página " + (currentPage[0] + 1) + " de " + totalPages);

                // Activar/desactivar botones
                btnPrev.setDisable(currentPage[0] == 0);
                btnNext.setDisable(currentPage[0] >= totalPages - 1);
                btnPrev.setOpacity(currentPage[0] == 0 ? 0.4 : 1.0);
                btnNext.setOpacity(currentPage[0] >= totalPages - 1 ? 0.4 : 1.0);

                // Renderizar tarjetas
                for (String med : list) {
                    HBox card = new HBox(16);
                    card.getStyleClass().add("card");
                    card.setPrefWidth(380);
                    card.setAlignment(Pos.CENTER_LEFT);
                    card.setPadding(new Insets(14, 18, 14, 18));
                    card.setStyle(
                        "-fx-cursor: hand; -fx-border-color: #e0e0e0; -fx-border-width: 1px;" +
                        "-fx-border-radius: 12px; -fx-background-color: white; -fx-background-radius: 12px;");

                    Region icon = createSvgIcon(ICON_PILL, 22, "#0066cc");
                    StackPane iconBg = new StackPane(icon);
                    iconBg.setStyle(
                        "-fx-background-color: #e6f0ff; -fx-min-width: 42px; -fx-min-height: 42px;" +
                        "-fx-max-width: 42px; -fx-max-height: 42px; -fx-background-radius: 21px;");

                    Label lblName = new Label(med);
                    lblName.setStyle("-fx-font-size: 15px; -fx-font-weight: 600; -fx-text-fill: #1d1d1f;");
                    Label lblType = new Label("Medicamento");
                    lblType.setStyle("-fx-font-size: 12px; -fx-text-fill: #8e8e93;");
                    VBox texts = new VBox(2, lblName, lblType);

                    card.getChildren().addAll(iconBg, texts);

                    // Hover azul estilo imagen 2
                    card.setOnMouseEntered(e -> card.setStyle(
                        "-fx-cursor: hand; -fx-border-color: #0066cc; -fx-border-width: 2px;" +
                        "-fx-border-radius: 12px; -fx-background-color: #f0f7ff; -fx-background-radius: 12px;"));
                    card.setOnMouseExited(e -> card.setStyle(
                        "-fx-cursor: hand; -fx-border-color: #e0e0e0; -fx-border-width: 1px;" +
                        "-fx-border-radius: 12px; -fx-background-color: white; -fx-background-radius: 12px;"));

                    card.setOnMouseClicked(e -> {
                        draftMedication.setName(med);
                        nextStep();
                    });
                    suggestions.getChildren().add(card);
                }

                // Mostrar controles solo si hay más de una página
                pagination.setVisible(totalPages > 1);
                pagination.setManaged(totalPages > 1);

            } catch (java.sql.SQLException ex) {
                ex.printStackTrace();
            }
        };

        // --- Listeners ---
        searchField.textProperty().addListener((obs, old, nv) -> {
            currentPage[0] = 0; // Resetear a página 1 al buscar
            render.run();
        });

        btnPrev.setOnAction(e -> { currentPage[0]--; render.run(); });
        btnNext.setOnAction(e -> { currentPage[0]++; render.run(); });

        render.run(); // Carga inicial

        stepContainer.getChildren().addAll(searchField, lblSugerencias, suggestions, pagination);
        contentArea.getChildren().add(stepContainer);
    }


    // --- STEP 2: Presentación ---
    private void buildStep2() {
        VBox stepContainer = new VBox(50);
        stepContainer.setAlignment(Pos.TOP_CENTER);
        stepContainer.setMaxWidth(900);

        Label title = new Label("¿Cómo se presenta?");
        title.getStyleClass().add("wizard-step-title");

        FlowPane grid = new FlowPane(30, 30);
        grid.setAlignment(Pos.CENTER);
        grid.setMaxWidth(800); // 3x2 grid perfectly centered

        String[] types = { "Pastilla", "Cápsula", "Gotas", "Inyección", "Inhalador", "Otro" };
        String[] icons = { ICON_PILL, ICON_CAPSULE, ICON_DROPS, ICON_SYRINGE, ICON_INHALER, ICON_OTHER };

        for (int i = 0; i < types.length; i++) {
            String type = types[i];
            String iconPath = icons[i];

            VBox card = new VBox(20);
            card.getStyleClass().add("card");
            card.setAlignment(Pos.CENTER);
            card.setMinSize(220, 220); // Larger cards
            card.setStyle(
                    "-fx-cursor: hand; -fx-border-color: #e0e0e0; -fx-border-width: 1px; -fx-border-radius: 12px;");

            Region icon = createSvgIcon(iconPath, 48, "#0066cc");

            Label name = new Label(type);
            name.getStyleClass().add("body-strong");
            name.setStyle("-fx-text-fill: #333333;");
            card.getChildren().addAll(icon, name);

            // Hover effect
            card.setOnMouseEntered(e -> {
                card.setStyle(
                        "-fx-cursor: hand; -fx-border-color: #0066cc; -fx-border-width: 2px; -fx-border-radius: 12px; -fx-background-color: #f0f7ff;");
            });
            card.setOnMouseExited(e -> {
                card.setStyle(
                        "-fx-cursor: hand; -fx-border-color: #e0e0e0; -fx-border-width: 1px; -fx-border-radius: 12px; -fx-background-color: white;");
            });

            card.setOnMouseClicked(e -> {
                draftMedication.setPresentation(type);
                nextStep();
            });
            grid.getChildren().add(card);
        }

        stepContainer.getChildren().addAll(title, grid);
        contentArea.getChildren().add(stepContainer);
    }

    // --- STEP 3: Frecuencia y Dosis ---
    private void buildStep3() {
        VBox stepContainer = new VBox(50);
        stepContainer.setAlignment(Pos.TOP_CENTER);
        stepContainer.setMaxWidth(800);

        Label title = new Label("Frecuencia y Dosis");
        title.getStyleClass().add("wizard-step-title");

        // Dose Stepper
        VBox doseBox = new VBox(25);
        doseBox.getStyleClass().add("card");
        doseBox.setAlignment(Pos.CENTER);
        doseBox.setPadding(new Insets(50));

        Label lblDosis = new Label("Dosis: ¿Cuántas tomas cada vez?");
        lblDosis.getStyleClass().add("body-strong");

        HBox stepper = new HBox(40);
        stepper.setAlignment(Pos.CENTER);
        Button btnMinus = new Button("-");
        btnMinus.getStyleClass().add("stepper-btn");
        Label lblAmount = new Label(String.valueOf(draftMedication.getDoseAmount()));
        lblAmount.getStyleClass().add("stepper-value");
        Button btnPlus = new Button("+");
        btnPlus.getStyleClass().add("stepper-btn");

        btnMinus.setOnAction(e -> {
            if (draftMedication.getDoseAmount() > 1) {
                draftMedication.setDoseAmount(draftMedication.getDoseAmount() - 1);
                lblAmount.setText(String.valueOf(draftMedication.getDoseAmount()));
            }
        });
        btnPlus.setOnAction(e -> {
            draftMedication.setDoseAmount(draftMedication.getDoseAmount() + 1);
            lblAmount.setText(String.valueOf(draftMedication.getDoseAmount()));
        });
        stepper.getChildren().addAll(btnMinus, lblAmount, btnPlus);
        doseBox.getChildren().addAll(lblDosis, stepper);

        // Frequency Section
        VBox freqSection = new VBox(16);
        freqSection.setAlignment(Pos.TOP_CENTER);
        freqSection.setPrefWidth(500);

        Label lblFreqTitle = new Label("¿Con qué frecuencia?");
        lblFreqTitle.setStyle("-fx-font-size: 21px; -fx-font-weight: 600; -fx-text-fill: #1d1d1f;");

        VBox cardsBox = new VBox(12);

        // --- State ---
        String[] options = { "Cada día", "Días específicos", "Intervalo de días" };
        // Parse previously saved selection
        String savedFreq = draftMedication.getFrequencyType();
        String initOpt = "Cada día";
        if (savedFreq != null) {
            if (savedFreq.startsWith("Días específicos")) initOpt = "Días específicos";
            else if (savedFreq.startsWith("Intervalo")) initOpt = "Intervalo de días";
            else initOpt = savedFreq;
        }
        final String[] selection = { initOpt };

        // Shared mutable state for sub-controls
        boolean[] dayActive = new boolean[7]; // L M M J V S D
        final int[] intervalDays = { 2 };

        // Pre-fill day selection if editing
        String[] DAY_KEYS = { "L", "Ma", "Mi", "J", "V", "S", "D" };
        if (savedFreq != null && savedFreq.startsWith("Días específicos:")) {
            String saved = savedFreq.substring("Días específicos:".length());
            String[] parts = saved.split(",");
            for (int i = 0; i < 7; i++) {
                for (String p : parts) if (DAY_KEYS[i].equals(p.trim())) dayActive[i] = true;
            }
        }
        if (savedFreq != null && savedFreq.startsWith("Intervalo:")) {
            try { intervalDays[0] = Integer.parseInt(savedFreq.substring("Intervalo:".length())); } catch (Exception ignored) {}
        }

        // Expandable panel
        VBox expandablePanel = new VBox(20);
        expandablePanel.setAlignment(Pos.CENTER);
        expandablePanel.setPadding(new Insets(10, 0, 0, 0));
        expandablePanel.setManaged(false);
        expandablePanel.setVisible(false);

        // References to sub-controls that btnNext needs to read
        StackPane[] circleRefs = new StackPane[7];
        TextField[] intervalRef = { null };

        Runnable updateExpandable = () -> {
            expandablePanel.getChildren().clear();
            if ("Días específicos".equals(selection[0])) {
                expandablePanel.setManaged(true);
                expandablePanel.setVisible(true);

                HBox dayPicker = new HBox(10);
                dayPicker.setAlignment(Pos.CENTER);
                dayPicker.setPadding(new Insets(10, 25, 10, 25));
                dayPicker.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 40; -fx-border-color: #e0e0e0; -fx-border-radius: 40; -fx-border-width: 1;");
                String[] dayLabels = { "L", "M", "M", "J", "V", "S", "D" };

                for (int i = 0; i < dayLabels.length; i++) {
                    final int idx = i;
                    StackPane circle = new StackPane();
                    circle.setMinSize(40, 40);
                    circle.setMaxSize(40, 40);
                    circle.setCursor(Cursor.HAND);
                    circleRefs[idx] = circle;

                    Label l = new Label(dayLabels[idx]);
                    l.setStyle("-fx-font-size: 17px; -fx-font-weight: bold;");

                    Runnable styleCircle = () -> {
                        if (dayActive[idx]) {
                            circle.setStyle("-fx-background-color: #0066cc; -fx-background-radius: 20;");
                            l.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: white;");
                        } else {
                            circle.setStyle("-fx-background-color: #f5f5f7; -fx-background-radius: 20;");
                            l.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #1d1d1f;");
                        }
                    };

                    circle.setOnMouseClicked(e -> {
                        dayActive[idx] = !dayActive[idx];
                        styleCircle.run();
                    });

                    styleCircle.run();
                    circle.getChildren().add(l);
                    dayPicker.getChildren().add(circle);
                }
                expandablePanel.getChildren().add(dayPicker);

            } else if ("Intervalo de días".equals(selection[0])) {
                expandablePanel.setManaged(true);
                expandablePanel.setVisible(true);

                HBox intervalStepper = new HBox(15);
                intervalStepper.setAlignment(Pos.CENTER);
                Label txt1 = new Label("Cada");
                txt1.getStyleClass().add("body-text");

                TextField intervalInput = new TextField(String.valueOf(intervalDays[0]));
                intervalInput.setPrefWidth(60);
                intervalInput.setStyle("-fx-alignment: center; -fx-font-size: 18px; -fx-background-radius: 8;");
                intervalInput.textProperty().addListener((obs, old, nv) -> {
                    try { intervalDays[0] = Integer.parseInt(nv); } catch (Exception ignored) {}
                });
                intervalRef[0] = intervalInput;

                Label txt2 = new Label("días");
                txt2.getStyleClass().add("body-text");

                intervalStepper.getChildren().addAll(txt1, intervalInput, txt2);
                expandablePanel.getChildren().add(intervalStepper);
            } else {
                expandablePanel.setManaged(false);
                expandablePanel.setVisible(false);
            }
        };

        // Collect per-card updater Runnables so we can refresh all cards on any click
        java.util.List<Runnable> cardUpdaters = new java.util.ArrayList<>();

        for (String opt : options) {
            VBox card = new VBox();
            card.getStyleClass().add("card");
            card.setPadding(new Insets(20));
            card.setCursor(Cursor.HAND);
            card.setAlignment(Pos.CENTER_LEFT);

            HBox layout = new HBox(15);
            layout.setAlignment(Pos.CENTER_LEFT);

            Label lbl = new Label(opt);
            lbl.setStyle("-fx-font-size: 17px; -fx-font-weight: 600;");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            StackPane check = new StackPane();
            check.setMinSize(24, 24);
            Region checkIcon = createSvgIcon("M9 16.17L4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41L9 16.17z", 18, "#0066cc");
            check.getChildren().add(checkIcon);

            layout.getChildren().addAll(lbl, spacer, check);
            card.getChildren().add(layout);

            Runnable updater = () -> {
                boolean isSel = opt.equals(selection[0]);
                if (isSel) {
                    card.setStyle("-fx-background-color: #f0f7ff; -fx-border-color: #0066cc; -fx-border-width: 2; -fx-border-radius: 12; -fx-background-radius: 12;");
                    check.setVisible(true);
                    check.setManaged(true);
                } else {
                    card.setStyle("-fx-background-color: white; -fx-border-color: #e0e0e0; -fx-border-width: 1; -fx-border-radius: 12; -fx-background-radius: 12;");
                    check.setVisible(false);
                    check.setManaged(false);
                }
            };
            cardUpdaters.add(updater);
            updater.run();

            card.setOnMouseClicked(e -> {
                selection[0] = opt;
                cardUpdaters.forEach(Runnable::run);
                updateExpandable.run();
            });

            cardsBox.getChildren().add(card);
        }

        updateExpandable.run();
        freqSection.getChildren().addAll(lblFreqTitle, cardsBox, expandablePanel);

        Button btnNext = new Button("Siguiente");
        btnNext.getStyleClass().add("button-primary");
        btnNext.setPrefWidth(400);
        btnNext.setOnAction(e -> {
            // Persist selection into draftMedication
            if ("Días específicos".equals(selection[0])) {
                StringBuilder sb = new StringBuilder("Días específicos:");
                for (int i = 0; i < 7; i++) {
                    if (dayActive[i]) {
                        if (sb.length() > "Días específicos:".length()) sb.append(",");
                        sb.append(DAY_KEYS[i]);
                    }
                }
                draftMedication.setFrequencyType(sb.toString());
            } else if ("Intervalo de días".equals(selection[0])) {
                draftMedication.setFrequencyType("Intervalo:" + intervalDays[0]);
            } else {
                draftMedication.setFrequencyType(selection[0]);
            }
            nextStep();
        });

        stepContainer.getChildren().addAll(title, doseBox, freqSection, btnNext);
        contentArea.getChildren().add(stepContainer);
    }


    // --- STEP 4: Selector de Horario (Android Style Editable) ---
    private void buildStep4() {
        VBox stepContainer = new VBox(50);
        stepContainer.setAlignment(Pos.TOP_CENTER);
        stepContainer.setMaxWidth(800);

        Label title = new Label("Selector de Horario");
        title.getStyleClass().add("wizard-step-title");

        VBox timeSelector = new VBox(30);
        timeSelector.getStyleClass().add("card");
        timeSelector.setAlignment(Pos.CENTER);
        timeSelector.setPadding(new Insets(50));

        Label inst = new Label("Selecciona la hora de la toma:");
        inst.getStyleClass().add("body-text");

        HBox digitalClock = new HBox(20);
        digitalClock.setAlignment(Pos.CENTER);

        TextField txtHour = new TextField(String.format("%02d", hour));
        txtHour.getStyleClass().add("time-input");
        txtHour.setPrefWidth(120); // wider text inputs

        Label colon = new Label(":");
        colon.setStyle("-fx-font-size: 50px; -fx-font-weight: bold;");

        TextField txtMin = new TextField(String.format("%02d", minute));
        txtMin.getStyleClass().add("time-input");
        txtMin.setPrefWidth(120);

        txtHour.textProperty().addListener((obs, oldV, newV) -> {
            if (!newV.matches("\\d*"))
                txtHour.setText(newV.replaceAll("[^\\d]", ""));
            if (txtHour.getText().length() > 2)
                txtHour.setText(txtHour.getText().substring(0, 2));
        });
        txtHour.focusedProperty().addListener((obs, oldV, newV) -> {
            if (!newV) {
                try {
                    int h = Integer.parseInt(txtHour.getText());
                    if (h < 1)
                        h = 12;
                    if (h > 12)
                        h = 12;
                    hour = h;
                    txtHour.setText(String.format("%02d", hour));
                } catch (Exception e) {
                    txtHour.setText(String.format("%02d", hour));
                }
            }
        });

        txtMin.textProperty().addListener((obs, oldV, newV) -> {
            if (!newV.matches("\\d*"))
                txtMin.setText(newV.replaceAll("[^\\d]", ""));
            if (txtMin.getText().length() > 2)
                txtMin.setText(txtMin.getText().substring(0, 2));
        });
        txtMin.focusedProperty().addListener((obs, oldV, newV) -> {
            if (!newV) {
                try {
                    int m = Integer.parseInt(txtMin.getText());
                    if (m < 0)
                        m = 0;
                    if (m > 59)
                        m = 59;
                    minute = m;
                    txtMin.setText(String.format("%02d", minute));
                } catch (Exception e) {
                    txtMin.setText(String.format("%02d", minute));
                }
            }
        });

        VBox ampmBox = new VBox(10);
        ampmBox.setAlignment(Pos.CENTER);
        Button btnAm = new Button("AM");
        Button btnPm = new Button("PM");
        String activeStyle = "-fx-background-color: #0066cc; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 10px; -fx-cursor: hand; -fx-padding: 8px 16px;";
        String inactiveStyle = "-fx-background-color: transparent; -fx-text-fill: #727272; -fx-font-weight: bold; -fx-cursor: hand; -fx-padding: 8px 16px;";

        Runnable updateAmPm = () -> {
            btnAm.setStyle(isAm ? activeStyle : inactiveStyle);
            btnPm.setStyle(!isAm ? activeStyle : inactiveStyle);
        };
        updateAmPm.run();

        btnAm.setOnAction(e -> {
            isAm = true;
            updateAmPm.run();
        });
        btnPm.setOnAction(e -> {
            isAm = false;
            updateAmPm.run();
        });
        ampmBox.getChildren().addAll(btnAm, btnPm);

        VBox hourCol = new VBox(5);
        hourCol.setAlignment(Pos.CENTER);
        Button hUp = new Button("▲");
        hUp.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #0066cc; -fx-font-size: 20px; -fx-cursor: hand;");
        Button hDn = new Button("▼");
        hDn.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #0066cc; -fx-font-size: 20px; -fx-cursor: hand;");
        hUp.setOnAction(e -> {
            hour = (hour % 12) + 1;
            txtHour.setText(String.format("%02d", hour));
        });
        hDn.setOnAction(e -> {
            hour = hour == 1 ? 12 : hour - 1;
            txtHour.setText(String.format("%02d", hour));
        });
        hourCol.getChildren().addAll(hUp, txtHour, hDn);

        VBox minCol = new VBox(5);
        minCol.setAlignment(Pos.CENTER);
        Button mUp = new Button("▲");
        mUp.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #0066cc; -fx-font-size: 20px; -fx-cursor: hand;");
        Button mDn = new Button("▼");
        mDn.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #0066cc; -fx-font-size: 20px; -fx-cursor: hand;");
        mUp.setOnAction(e -> {
            minute = (minute + 1) % 60;
            txtMin.setText(String.format("%02d", minute));
        });
        mDn.setOnAction(e -> {
            minute = minute == 0 ? 59 : minute - 1;
            txtMin.setText(String.format("%02d", minute));
        });
        minCol.getChildren().addAll(mUp, txtMin, mDn);

        digitalClock.getChildren().addAll(hourCol, colon, minCol, ampmBox);

        Button btnAddHour = new Button("+ Añadir Horario");
        btnAddHour.getStyleClass().add("button-secondary");

        FlowPane schedulesList = new FlowPane(10, 10);
        schedulesList.setAlignment(Pos.CENTER);

        class ScheduleRefresher implements Runnable {
            @Override
            public void run() {
                schedulesList.getChildren().clear();
                for (String t : new java.util.ArrayList<>(draftMedication.getScheduleTimes())) {
                    Button l = new Button("⏰ " + t + " ✕");
                    l.getStyleClass().add("time-pill");
                    l.setStyle(
                            "-fx-background-color: #f0f0f0; -fx-background-radius: 15; -fx-padding: 5 10; -fx-cursor: hand; -fx-text-fill: #333333;");
                    l.setOnAction(ev -> {
                        draftMedication.getScheduleTimes().remove(t);
                        this.run();
                    });
                    schedulesList.getChildren().add(l);
                }
            }
        }
        Runnable refreshSchedules = new ScheduleRefresher();
        refreshSchedules.run();

        btnAddHour.setOnAction(e -> {
            root.requestFocus();
            String timeStr = String.format("%02d", hour) + ":" + String.format("%02d", minute) + " "
                    + (isAm ? "AM" : "PM");
            if (!draftMedication.getScheduleTimes().contains(timeStr)) {
                draftMedication.addScheduleTime(timeStr);
            }
            refreshSchedules.run();
        });

        timeSelector.getChildren().addAll(inst, digitalClock, btnAddHour, schedulesList);

        Button btnNext = new Button("Revisar Datos");
        btnNext.getStyleClass().add("button-primary");
        btnNext.setPrefWidth(400);
        btnNext.setOnAction(e -> {
            if (draftMedication.getScheduleTimes().isEmpty()) {
                root.requestFocus();
                String timeStr = String.format("%02d", hour) + ":" + String.format("%02d", minute) + " "
                        + (isAm ? "AM" : "PM");
                draftMedication.addScheduleTime(timeStr);
            }
            nextStep();
        });

        stepContainer.getChildren().addAll(title, timeSelector, btnNext);
        contentArea.getChildren().add(stepContainer);
    }

    // --- STEP 5: Resumen ---
    private void buildStep5() {
        VBox stepContainer = new VBox(30);
        stepContainer.setAlignment(Pos.TOP_CENTER);
        stepContainer.setMaxWidth(900); // Wider summary

        Label title = new Label("Resumen del Tratamiento");
        title.getStyleClass().add("wizard-step-title");
        Label sub = new Label("Revisa los detalles antes de guardar el medicamento.");
        sub.getStyleClass().add("body-text");

        VBox summaryBox = new VBox(20);

        summaryBox.getChildren().add(createSummaryRow("Medicamento", draftMedication.getName(), 1, ICON_PILL));
        summaryBox.getChildren().add(createSummaryRow("Tipo", draftMedication.getPresentation(), 2, ICON_CAPSULE));
        summaryBox.getChildren()
                .add(createSummaryRow("Dosis", draftMedication.getDoseAmount() + " unidad(es)", 3, ICON_OTHER));
        summaryBox.getChildren()
                .add(createSummaryRow("Frecuencia", draftMedication.getFrequencyType(), 3, ICON_SYRINGE));

        String hours = String.join(", ", draftMedication.getScheduleTimes());
        summaryBox.getChildren().add(createSummaryRow("Horarios", hours, 4, null));

        Button btnSave = new Button("✔ Guardar Medicamento");
        btnSave.getStyleClass().add("button-primary");
        btnSave.setPrefWidth(400);

        // Wrap everything in a VBox with extra bottom margin to ensure scrolling leaves
        // space
        VBox finalContainer = new VBox(40);
        finalContainer.setAlignment(Pos.TOP_CENTER);
        finalContainer.setPadding(new Insets(0, 0, 80, 0)); // BIG bottom padding
        finalContainer.getChildren().addAll(title, sub, summaryBox, btnSave);

        btnSave.setOnAction(e -> {
            try {
                com.piltimer.db.MedicationDAO dao = new com.piltimer.db.MedicationDAO();
                if (draftMedication.getId() > 0) {
                    dao.update(draftMedication);
                    showIosToast("Medicamento actualizado ✔", this::goHome);
                } else {
                    dao.insert(draftMedication);
                    showIosToast("Medicamento guardado ✔", this::goHome);
                }
            } catch (Exception ex) {
                System.err.println("[WizardView] Error al guardar: " + ex.getMessage());
                ex.printStackTrace();
                showIosToast("Error al guardar: " + ex.getMessage(), null);
            }
        });

        stepContainer.getChildren().add(finalContainer);
        contentArea.getChildren().add(stepContainer);
    }

    private HBox createSummaryRow(String label, String value, int stepToEdit, String iconPath) {
        HBox row = new HBox(20);
        row.getStyleClass().add("card"); // Use card class for individual white rounded boxes
        row.setPadding(new Insets(20, 30, 20, 30));
        row.setAlignment(Pos.CENTER_LEFT);

        if (iconPath != null) {
            Region icon = createSvgIcon(iconPath, 20, "#0066cc");
            StackPane iconBg = new StackPane(icon);
            iconBg.getStyleClass().add("pill-icon-circle");
            iconBg.setStyle(
                    "-fx-background-color: #e6f0ff; -fx-min-width: 40px; -fx-min-height: 40px; -fx-max-width: 40px; -fx-max-height: 40px; -fx-background-radius: 20px;");
            row.getChildren().add(iconBg);
        }

        VBox texts = new VBox(5);
        Label lbl = new Label(label);
        lbl.getStyleClass().add("body-text");
        Label val = new Label(value != null ? value : "No definido");
        val.getStyleClass().add("body-strong");
        texts.getChildren().addAll(lbl, val);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnEdit = new Button("Editar");
        btnEdit.getStyleClass().add("summary-edit-btn");
        btnEdit.setOnAction(e -> loadStep(stepToEdit));

        row.getChildren().addAll(texts, spacer, btnEdit);
        return row;
    }

    public Parent getView() {
        return root;
    }
}

package com.piltimer.views;

import com.piltimer.components.NavigationBar;
import com.piltimer.util.SceneManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.scene.effect.DropShadow;
import javafx.geometry.Bounds;
import javafx.scene.paint.Color;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;

import com.piltimer.db.MedicationDAO;
import com.piltimer.models.Medication;
import com.piltimer.models.MedicationLog;

public class HomeView {
    private VBox root;

    private LocalDate weekStart;
    private LocalDate selectedDate;

    private Label lblMonthNav;
    private HBox weeklyDaysRow;
    private Label lblHeroTime;
    private Label lblHeroMed;
    private Label lblHeroDetail;
    private Label lblPendingTitle;
    private VBox pendingListBox;
    private List<Medication> activeMeds;
    private Button btnConfirmHero;
    private Button btnPostponeHero;
    private Button btnEditHero;
    private Button btnDeleteHero;
    private VBox heroCardNode;
    private ScrollPane scrollPane;

    private static class ScheduledMed {
        Medication med;
        String scheduleStr;
        LocalTime time;

        ScheduledMed(Medication med, String scheduleStr, LocalTime time) {
            this.med = med;
            this.scheduleStr = scheduleStr;
            this.time = time;
        }
    }

    /** Letras L-D por lun-dom; semana ISO desde lunes. */
    private static final String[] WEEK_LETTERS_ES = { "L", "M", "M", "J", "V", "S", "D" };

    private static final String ICON_PILL_PATH = "M16,6 L8,14 C6.9,15.1 5.1,15.1 4,14 C2.9,12.9 2.9,11.1 4,10 L12,2 C13.1,0.9 14.9,0.9 16,2 C17.1,3.1 17.1,4.9 16,6 Z M6,12 L12,6";
    private static final String ICON_SYRINGE_PATH = "M13,3H11V5H9V7H11V9L6,14L5,13L3,15L6,18L8,16L7,15L12,10V12H14V10H16V8H14V6H16V4H14V3H13ZM15,20V22H17V20H15Z";
    private static final String ICON_EDIT_PATH = "M200-120q-33 0-56.5-23.5T120-200v-560q0-33 23.5-56.5T200-840h357l-80 80H200v560h560v-278l80-80v358q0 33-23.5 56.5T760-120H200Zm280-360ZM360-360v-170l367-367q12-12 27-18t30-6q16 0 30.5 6t26.5 18l56 57q11 12 17 26.5t6 29.5q0 15-5.5 29.5T897-728L530-360H360Zm481-424-56-56 56 56ZM440-440h56l232-232-28-28-29-28-231 231v57Zm260-260-29-28 29 28 28 28-28-28Z";
    private static final String ICON_DELETE_PATH = "M280-120q-33 0-56.5-23.5T200-200v-520h-40v-80h200v-40h240v40h200v80h-40v520q0 33-23.5 56.5T680-120H280Zm400-600H280v520h400v-520ZM360-280h80v-360h-80v360Zm160 0h80v-360h-80v360ZM280-720v520-520Z";

    private static final Locale ES = new Locale("es", "ES");
    private static final DateTimeFormatter MONTH_YEAR_FMT = DateTimeFormatter.ofPattern("MMMM yyyy", ES);
    private static final DateTimeFormatter DAY_TITLE_FMT = DateTimeFormatter.ofPattern("d 'de' MMMM yyyy", ES);
    private static final DateTimeFormatter RANGE_DAY_FMT = DateTimeFormatter.ofPattern("d MMM yyyy", ES);

    public HomeView() {
        LocalDate now = LocalDate.now();
        selectedDate = now;
        weekStart = now.with(DayOfWeek.MONDAY);

        activeMeds = new ArrayList<>();
        try {
            MedicationDAO dao = new MedicationDAO();
            activeMeds = dao.findAllActive();
        } catch (Exception e) {
            e.printStackTrace();
        }

        buildView();
    }

    private void buildView() {
        root = new VBox();
        root.getStyleClass().add("root");

        HBox navBar = NavigationBar.createNavBar("Inicio", "+ Añadir", () -> {
            WizardView wizard = new WizardView();
            SceneManager.switchView(wizard.getView());
        }, true);

        VBox content = new VBox(32);
        content.setPadding(new Insets(32, 48, 48, 48));
        content.setSpacing(32);
        content.setAlignment(Pos.TOP_CENTER);
        content.setMaxWidth(Double.MAX_VALUE);
        content.getStyleClass().add("home-main-fill");

        heroCardNode = buildHeroCard();
        heroCardNode.setMaxWidth(800);

        VBox weeklyBlock = buildWeeklyStripBlock();

        VBox pendingSection = buildPendingSection();

        content.getChildren().addAll(heroCardNode, weeklyBlock, pendingSection);

        StackPane centerWrapper = new StackPane(content);
        centerWrapper.setAlignment(Pos.TOP_CENTER);
        centerWrapper.setPadding(new Insets(0, 0, 80, 0));
        centerWrapper.getStyleClass().add("home-scroll-root");

        scrollPane = new ScrollPane(centerWrapper);
        scrollPane.setFitToWidth(true);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.getStyleClass().add("home-scroll-pane");
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background-insets: 0; -fx-padding: 0;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        root.getChildren().addAll(navBar, scrollPane);

        refreshMonthNavLabel();
        refreshWeekStrip();
        refreshDayContent();
    }

    private VBox buildHeroCard() {
        VBox hero = new VBox(16);
        hero.getStyleClass().add("home-hero-card");
        hero.setAlignment(Pos.TOP_CENTER);

        Label lblProxima = new Label("PRÓXIMA TOMA");
        lblProxima.getStyleClass().add("caption-strong");

        lblHeroTime = new Label();
        lblHeroTime.getStyleClass().add("hero-display");

        lblHeroMed = new Label();
        lblHeroMed.getStyleClass().add("display-md");

        lblHeroDetail = new Label();
        lblHeroDetail.getStyleClass().add("home-body-muted");

        HBox heroHeader = new HBox();
        heroHeader.setAlignment(Pos.CENTER_RIGHT);
        btnEditHero = new Button();
        btnEditHero.setGraphic(createSvgIcon(ICON_EDIT_PATH, 20, "#ffffff"));
        btnEditHero.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
        btnDeleteHero = new Button();
        btnDeleteHero.setGraphic(createSvgIcon(ICON_DELETE_PATH, 20, "#ea5455"));
        btnDeleteHero.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
        heroHeader.getChildren().addAll(btnEditHero, btnDeleteHero);

        HBox actions = new HBox(16);
        actions.setAlignment(Pos.CENTER);
        actions.setPadding(new Insets(24, 0, 0, 0));
        btnConfirmHero = new Button("Confirmar Toma");
        btnConfirmHero.getStyleClass().addAll("button-primary", "button-hero-primary");
        btnPostponeHero = new Button("Omitir");
        btnPostponeHero.getStyleClass().add("button-posponer");
        actions.getChildren().addAll(btnConfirmHero, btnPostponeHero);

        hero.getChildren().addAll(heroHeader, lblProxima, lblHeroTime, lblHeroMed, lblHeroDetail, actions);
        return hero;
    }

    private VBox buildWeeklyStripBlock() {
        VBox block = new VBox(12);
        block.setMaxWidth(Double.MAX_VALUE);
        block.getStyleClass().add("weekly-strip-block");

        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("weekly-strip-nav");

        HBox left = new HBox(8);
        left.setAlignment(Pos.CENTER_LEFT);
        left.getStyleClass().add("weekly-strip-nav-left");

        Button btnPrev = new Button("‹");
        btnPrev.getStyleClass().addAll("weekly-nav-chevron", "weekly-nav-hit");
        btnPrev.setFocusTraversable(false);
        applyNavHitTarget(btnPrev);

        lblMonthNav = new Label();
        lblMonthNav.getStyleClass().add("weekly-strip-month-label");
        lblMonthNav.setMinWidth(Region.USE_PREF_SIZE);

        Button btnNext = new Button("›");
        btnNext.getStyleClass().addAll("weekly-nav-chevron", "weekly-nav-hit");
        btnNext.setFocusTraversable(false);
        applyNavHitTarget(btnNext);

        btnPrev.setOnAction(e -> shiftWeek(-1));
        btnNext.setOnAction(e -> shiftWeek(1));

        left.getChildren().addAll(btnPrev, lblMonthNav, btnNext);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnCalendar = new Button();
        btnCalendar.getStyleClass().addAll("weekly-nav-calendar-btn", "weekly-nav-hit");
        btnCalendar.setFocusTraversable(false);
        applyNavHitTarget(btnCalendar);
        Label calGlyph = new Label("📅");
        calGlyph.setStyle("-fx-font-size: 18px;");
        btnCalendar.setGraphic(calGlyph);
        btnCalendar.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        btnCalendar.setOnAction(e -> showMonthCalendarPopover(btnCalendar));

        header.getChildren().addAll(left, spacer, btnCalendar);

        weeklyDaysRow = new HBox(10);
        weeklyDaysRow.setAlignment(Pos.CENTER);
        weeklyDaysRow.setMaxWidth(Double.MAX_VALUE);
        weeklyDaysRow.getStyleClass().add("weekly-strip");

        block.getChildren().addAll(header, weeklyDaysRow);
        return block;
    }

    private static void applyNavHitTarget(Button b) {
        b.setMinSize(44, 44);
        b.setPrefSize(44, 44);
    }

    private void shiftWeek(int deltaWeeks) {
        weekStart = weekStart.plusWeeks(deltaWeeks);
        selectedDate = selectedDate.plusWeeks(deltaWeeks);
        refreshMonthNavLabel();
        refreshWeekStrip();
        refreshDayContent();
    }

    private void refreshMonthNavLabel() {
        LocalDate mon = weekStart;
        LocalDate sun = weekStart.plusDays(6);
        lblMonthNav.setText(formatWeekMonthTitle(mon, sun));
    }

    private static String formatWeekMonthTitle(LocalDate mon, LocalDate sun) {
        if (mon.getMonthValue() == sun.getMonthValue() && mon.getYear() == sun.getYear()) {
            return capitalize(MONTH_YEAR_FMT.format(mon));
        }
        return capitalize(RANGE_DAY_FMT.format(mon)) + " – " + capitalize(RANGE_DAY_FMT.format(sun));
    }

    private static String capitalize(String s) {
        if (s == null || s.isEmpty())
            return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private void refreshWeekStrip() {
        weeklyDaysRow.getChildren().clear();
        LocalDate today = LocalDate.now();

        for (int i = 0; i < 7; i++) {
            LocalDate d = weekStart.plusDays(i);
            VBox cell = new VBox(4);
            cell.setAlignment(Pos.CENTER);
            HBox.setHgrow(cell, Priority.ALWAYS);
            cell.getStyleClass().add("weekly-strip-cell-hit");
            cell.setCursor(Cursor.HAND);

            Label letter = new Label(WEEK_LETTERS_ES[i]);
            Label num = new Label(String.valueOf(d.getDayOfMonth()));

            Label check = new Label("✓");
            check.getStyleClass().add("weekly-strip-check");

            boolean isSelected = d.equals(selectedDate);
            boolean isToday = d.equals(today);
            boolean isPast = d.isBefore(today);

            if (isSelected) {
                cell.getStyleClass().add("weekly-strip-cell-selected");
                letter.getStyleClass().addAll("weekly-strip-letter", "weekly-strip-text-on-accent");
                num.getStyleClass().addAll("weekly-strip-num", "weekly-strip-text-on-accent");
                check.setVisible(false);
                check.setManaged(false);
                cell.getChildren().addAll(letter, num);
            } else if (isToday) {
                cell.getStyleClass().add("weekly-strip-cell-today-hint");
                letter.getStyleClass().addAll("weekly-strip-letter", "weekly-strip-letter-muted");
                num.getStyleClass().add("weekly-strip-num-future");
                check.setVisible(false);
                check.setManaged(false);
                cell.getChildren().addAll(letter, num);
            } else if (isPast) {
                cell.getStyleClass().add("weekly-strip-cell-done");
                letter.getStyleClass().addAll("weekly-strip-letter", "weekly-strip-letter-muted");
                num.getStyleClass().add("weekly-strip-num-done");
                cell.getChildren().addAll(letter, num, check);
            } else {
                cell.getStyleClass().add("weekly-strip-cell-future");
                letter.getStyleClass().addAll("weekly-strip-letter", "weekly-strip-letter-muted");
                num.getStyleClass().add("weekly-strip-num-future");
                check.setVisible(false);
                check.setManaged(false);
                cell.getChildren().addAll(letter, num);
            }

            LocalDate clickDay = d;
            cell.setOnMouseClicked(ev -> {
                selectedDate = clickDay;
                refreshWeekStrip();
                refreshDayContent();
            });

            weeklyDaysRow.getChildren().add(cell);
        }
    }

    private void refreshDayContent() {
        LocalDate d = selectedDate;

        List<MedicationLog> logs = new ArrayList<>();
        try {
            MedicationDAO dao = new MedicationDAO();
            logs = dao.getLogsForDate(d);
        } catch (Exception e) {
            e.printStackTrace();
        }

        List<ScheduledMed> allScheduled = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.US);

        for (Medication med : activeMeds) {
            for (String tStr : med.getScheduleTimes()) {
                // Check if already logged
                boolean isLogged = logs.stream()
                        .anyMatch(l -> l.getMedicationId() == med.getId() && l.getScheduleTime().equals(tStr));

                if (!isLogged) {
                    LocalTime time;
                    try {
                        time = LocalTime.parse(tStr, formatter);
                    } catch (Exception ex) {
                        time = LocalTime.MIN;
                    }
                    allScheduled.add(new ScheduledMed(med, tStr, time));
                }
            }
        }

        // Sort by time
        allScheduled.sort(Comparator.comparing(sm -> sm.time));

        ScheduledMed nextMed = allScheduled.isEmpty() ? null : allScheduled.get(0);

        if (nextMed != null) {
            heroCardNode.setVisible(true);
            heroCardNode.setManaged(true);
            lblHeroTime.setText(nextMed.scheduleStr);
            lblHeroMed.setText(nextMed.med.getName());
            lblHeroDetail.setText(nextMed.med.getDoseAmount() + " " + nextMed.med.getPresentation());

            btnConfirmHero.setOnAction(e -> logMedication(nextMed, "TAKEN"));
            btnPostponeHero.setOnAction(e -> logMedication(nextMed, "SKIPPED"));

            btnEditHero.setOnAction(e -> {
                WizardView wizard = new WizardView(nextMed.med);
                SceneManager.switchView(wizard.getView());
            });

            btnDeleteHero.setOnAction(e -> {
                try {
                    MedicationDAO dao = new MedicationDAO();
                    dao.deactivate(nextMed.med.getId());
                    SceneManager.switchView(new HomeView().getView());
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });
        } else {
            heroCardNode.setVisible(false);
            heroCardNode.setManaged(false);
        }

        if (d.equals(LocalDate.now())) {
            lblPendingTitle.setText("Pendientes de hoy");
        } else {
            lblPendingTitle.setText("Pendientes del " + capitalize(DAY_TITLE_FMT.format(d)));
        }

        pendingListBox.getChildren().clear();
        for (int i = 1; i < allScheduled.size(); i++) {
            ScheduledMed sm = allScheduled.get(i);
            pendingListBox.getChildren().add(createPendingItem(sm));
        }

        if (allScheduled.size() <= 1) {
            Label emptyLbl = new Label(activeMeds.isEmpty() ? "No hay medicamentos registrados."
                    : "¡Todo al día! No hay más tomas pendientes.");
            emptyLbl.getStyleClass().add("home-body-muted");
            pendingListBox.getChildren().add(emptyLbl);
        }
    }

    private void logMedication(ScheduledMed sm, String status) {
        try {
            MedicationDAO dao = new MedicationDAO();
            dao.logTakenMedication(sm.med.getId(), sm.scheduleStr, selectedDate, LocalTime.now(), status);
            refreshDayContent();
            refreshWeekStrip(); // To update the checkmarks
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void showMonthCalendarPopover(Button trigger) {
        Stage owner = SceneManager.getStage();
        if (owner == null)
            return;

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
                        "-fx-border-width: 1;");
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
        btnPrevYear.setStyle(
                "-fx-background-color: transparent; -fx-cursor: hand; -fx-font-weight: bold; -fx-font-size: 16px;");
        Label lblYear = new Label(String.valueOf(selectedDate.getYear()));
        lblYear.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #1d1d1f;");
        Button btnNextYear = new Button(">");
        btnNextYear.setStyle(
                "-fx-background-color: transparent; -fx-cursor: hand; -fx-font-weight: bold; -fx-font-size: 16px;");
        yearNav.getChildren().addAll(btnPrevYear, lblYear, btnNextYear);

        GridPane monthGrid = new GridPane();
        monthGrid.setHgap(10);
        monthGrid.setVgap(10);
        monthGrid.setAlignment(Pos.CENTER);

        String[] monthNames = { "Ene", "Feb", "Mar", "Abr", "May", "Jun", "Jul", "Ago", "Sep", "Oct", "Nov", "Dic" };
        int[] yearState = { selectedDate.getYear() };

        Runnable rebuildMonths = () -> {
            monthGrid.getChildren().clear();
            lblYear.setText(String.valueOf(yearState[0]));
            for (int i = 0; i < 12; i++) {
                int monthVal = i + 1;
                Button mBtn = new Button(monthNames[i]);
                mBtn.setMinSize(60, 40);

                String baseStyle = "-fx-cursor: hand; -fx-padding: 8 12; -fx-background-radius: 8; -fx-font-size: 14px; ";
                if (yearState[0] == selectedDate.getYear() && monthVal == selectedDate.getMonthValue()) {
                    mBtn.setStyle(baseStyle + "-fx-background-color: #0066cc; -fx-text-fill: white;");
                } else {
                    mBtn.setStyle(baseStyle + "-fx-background-color: transparent; -fx-text-fill: #1d1d1f;");
                    mBtn.setOnMouseEntered(
                            e -> mBtn.setStyle(baseStyle + "-fx-background-color: #f0f0f0; -fx-text-fill: #1d1d1f;"));
                    mBtn.setOnMouseExited(e -> mBtn
                            .setStyle(baseStyle + "-fx-background-color: transparent; -fx-text-fill: #1d1d1f;"));
                }

                mBtn.setOnAction(e -> {
                    LocalDate pick = LocalDate.of(yearState[0], monthVal, 1);
                    selectedDate = pick;
                    weekStart = pick.with(DayOfWeek.MONDAY);
                    popover.hide();
                    refreshMonthNavLabel();
                    refreshWeekStrip();
                    refreshDayContent();
                });
                monthGrid.add(mBtn, i % 4, i / 4);
            }
        };

        btnPrevYear.setOnAction(e -> {
            yearState[0]--;
            rebuildMonths.run();
        });
        btnNextYear.setOnAction(e -> {
            yearState[0]++;
            rebuildMonths.run();
        });

        rebuildMonths.run();

        rootModal.getChildren().addAll(yearNav, monthGrid);
        Scene scene = new Scene(rootModal);
        scene.setFill(Color.TRANSPARENT);
        popover.setScene(scene);

        // Position Popover below trigger
        Bounds bounds = trigger.localToScreen(trigger.getBoundsInLocal());
        popover.setX(bounds.getMaxX() - 350); // Align right with the button
        popover.setY(bounds.getMaxY() + 10);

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

    private VBox buildPendingSection() {
        VBox panel = new VBox(16);
        panel.getStyleClass().add("pending-section-panel");
        panel.setMaxWidth(Double.MAX_VALUE);

        lblPendingTitle = new Label();
        lblPendingTitle.getStyleClass().add("pending-section-title");

        pendingListBox = new VBox(0);
        pendingListBox.getStyleClass().add("pending-list-home");

        panel.getChildren().addAll(lblPendingTitle, pendingListBox);
        return panel;
    }

    private Region createHomeMedIcon(boolean syringe) {
        Region icon = new Region();
        String path = syringe ? ICON_SYRINGE_PATH : ICON_PILL_PATH;
        icon.setStyle("-fx-shape: '" + path + "'; -fx-background-color: rgba(0, 102, 204, 0.55);");
        icon.setMinSize(26, 26);
        icon.setMaxSize(26, 26);
        return icon;
    }

    private HBox createPendingItem(ScheduledMed sm) {
        HBox item = new HBox(16);
        item.getStyleClass().add("pending-item-home");
        item.setAlignment(Pos.CENTER_LEFT);

        boolean isSyringe = "Inyección".equalsIgnoreCase(sm.med.getPresentation());
        StackPane iconWell = new StackPane(createHomeMedIcon(isSyringe));
        iconWell.getStyleClass().add("pending-icon-well");

        VBox texts = new VBox(4);
        Label name = new Label(sm.med.getName());
        name.getStyleClass().add("pending-med-title");
        Label details = new Label(sm.scheduleStr + " • " + sm.med.getDoseAmount() + " " + sm.med.getPresentation());
        details.getStyleClass().add("pending-med-caption");
        texts.getChildren().addAll(name, details);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox actions = new HBox(8);
        actions.setAlignment(Pos.CENTER_RIGHT);

        Button btnEdit = new Button();
        btnEdit.setGraphic(createSvgIcon(ICON_EDIT_PATH, 18, "#0066cc"));
        btnEdit.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
        btnEdit.setOnAction(e -> {
            WizardView wizard = new WizardView(sm.med);
            SceneManager.switchView(wizard.getView());
        });

        Button btnDel = new Button();
        btnDel.setGraphic(createSvgIcon(ICON_DELETE_PATH, 18, "#ea5455"));
        btnDel.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
        btnDel.setOnAction(e -> {
            try {
                MedicationDAO dao = new MedicationDAO();
                dao.deactivate(sm.med.getId());
                // Refresh full view state
                HomeView home = new HomeView();
                SceneManager.switchView(home.getView());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        actions.getChildren().addAll(btnEdit, btnDel);

        item.getChildren().addAll(iconWell, texts, spacer, actions);
        return item;
    }

    private Region createSvgIcon(String path, int size, String color) {
        Region icon = new Region();
        icon.setStyle("-fx-shape: '" + path + "'; -fx-background-color: " + color + ";");
        icon.setMinSize(size, size);
        icon.setMaxSize(size, size);
        return icon;
    }

    public VBox getView() {
        return root;
    }
}

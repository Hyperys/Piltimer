package com.piltimer.service;

import com.piltimer.components.AlarmNotification;
import com.piltimer.db.MedicationDAO;
import com.piltimer.models.Medication;
import javafx.application.Platform;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class AlarmService {

    private static ScheduledExecutorService scheduler;
    private static MedicationDAO dao;

    public static void init() {
        // Evitar que la aplicacion se cierre cuando se ocultan las ventanas
        Platform.setImplicitExit(false);

        setupSystemTray();
        startScheduler();
    }

    private static void setupSystemTray() {
        if (!SystemTray.isSupported()) {
            System.out.println("SystemTray is not supported");
            return;
        }

        SystemTray tray = SystemTray.getSystemTray();
        
        // Crear un icono simple por defecto (si no tienes una imagen .png o .ico)
        Image iconImage = createFallbackIcon();
        
        PopupMenu popup = new PopupMenu();
        MenuItem showItem = new MenuItem("Abrir Piltimer");
        showItem.addActionListener(e -> Platform.runLater(() -> {
            // Logica para re-mostrar la ventana principal
            // Idealmente deberias tener una referencia a tu Stage principal
            if (com.piltimer.util.SceneManager.getStage() != null) {
                com.piltimer.util.SceneManager.getStage().show();
                com.piltimer.util.SceneManager.getStage().toFront();
            }
        }));

        MenuItem exitItem = new MenuItem("Salir");
        exitItem.addActionListener(e -> {
            if (scheduler != null) scheduler.shutdown();
            Platform.exit();
            System.exit(0);
        });

        popup.add(showItem);
        popup.addSeparator();
        popup.add(exitItem);

        TrayIcon trayIcon = new TrayIcon(iconImage, "Piltimer - Alarma Activa", popup);
        trayIcon.setImageAutoSize(true);
        trayIcon.addActionListener(e -> Platform.runLater(() -> {
            if (com.piltimer.util.SceneManager.getStage() != null) {
                com.piltimer.util.SceneManager.getStage().show();
                com.piltimer.util.SceneManager.getStage().toFront();
            }
        }));

        try {
            tray.add(trayIcon);
        } catch (AWTException e) {
            System.out.println("TrayIcon could not be added.");
        }
    }

    private static void startScheduler() {
        dao = new MedicationDAO();
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "piltimer-alarm");
            t.setDaemon(true);
            return t;
        });

        Runnable task = () -> {
            try {
                LocalTime now = LocalTime.now();
                int nowHour   = now.getHour();
                int nowMinute = now.getMinute();

                System.out.println("[AlarmService] Tick: " + now);

                List<Medication> activeMeds = dao.findAllActive();
                for (Medication med : activeMeds) {
                    List<String> schedules = med.getScheduleTimes();
                    if (schedules == null) continue;

                    for (String scheduleStr : schedules) {
                        LocalTime schedTime = parseScheduleTime(scheduleStr);
                        if (schedTime == null) continue;

                        if (schedTime.getHour() == nowHour && schedTime.getMinute() == nowMinute) {
                            System.out.println("[AlarmService] ¡Alarma! " + med.getName() + " a las " + scheduleStr);
                            AlarmNotification notification = new AlarmNotification(med, scheduleStr);
                            notification.show();
                            break;
                        }
                    }
                }
            } catch (Exception e) {
                System.err.println("[AlarmService] Error en tick: " + e.getMessage());
                e.printStackTrace();
            }
        };

        // Fire at the start of the next minute, then every 60s
        long currentSecond = LocalTime.now().getSecond();
        long delayToNextMinute = 60 - currentSecond;
        System.out.println("[AlarmService] Iniciando en " + delayToNextMinute + "s...");

        scheduler.scheduleAtFixedRate(task, delayToNextMinute, 60, TimeUnit.SECONDS);
    }

    /**
     * Parses schedule strings in any of these formats:
     *   "08:30 AM", "08:30 PM" (12h with AM/PM)
     *   "08:30"                 (24h, no AM/PM)
     */
    private static LocalTime parseScheduleTime(String s) {
        if (s == null || s.isBlank()) return null;
        s = s.trim();
        try {
            // Try 12h format first: "hh:mm a"
            if (s.toUpperCase().contains("AM") || s.toUpperCase().contains("PM")) {
                DateTimeFormatter fmt12 = DateTimeFormatter.ofPattern("hh:mm a", java.util.Locale.US);
                return LocalTime.parse(s.toUpperCase(), fmt12);
            }
            // Fallback to 24h "HH:mm"
            return LocalTime.parse(s, DateTimeFormatter.ofPattern("HH:mm"));
        } catch (Exception e) {
            System.err.println("[AlarmService] No se pudo parsear la hora: '" + s + "' — " + e.getMessage());
            return null;
        }
    }
    
    private static Image createFallbackIcon() {
        BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setColor(new java.awt.Color(0, 102, 204));
        g.fillOval(0, 0, 16, 16);
        g.setColor(java.awt.Color.WHITE);
        g.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 12));
        g.drawString("P", 4, 13);
        g.dispose();
        return image;
    }
}

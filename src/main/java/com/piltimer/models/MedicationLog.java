package com.piltimer.models;

import java.time.LocalDate;
import java.time.LocalTime;

public class MedicationLog {
    private int id;
    private int medicationId;
    private String scheduleTime;
    private LocalDate takenDate;
    private LocalTime takenTime;
    private String status;

    public MedicationLog() {}

    public MedicationLog(int medicationId, String scheduleTime, LocalDate takenDate, LocalTime takenTime, String status) {
        this.medicationId = medicationId;
        this.scheduleTime = scheduleTime;
        this.takenDate = takenDate;
        this.takenTime = takenTime;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getMedicationId() { return medicationId; }
    public void setMedicationId(int medicationId) { this.medicationId = medicationId; }

    public String getScheduleTime() { return scheduleTime; }
    public void setScheduleTime(String scheduleTime) { this.scheduleTime = scheduleTime; }

    public LocalDate getTakenDate() { return takenDate; }
    public void setTakenDate(LocalDate takenDate) { this.takenDate = takenDate; }

    public LocalTime getTakenTime() { return takenTime; }
    public void setTakenTime(LocalTime takenTime) { this.takenTime = takenTime; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}

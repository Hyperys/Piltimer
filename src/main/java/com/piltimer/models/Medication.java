package com.piltimer.models;

import java.util.ArrayList;
import java.util.List;

public class Medication {
    private int id;
    private String name;
    private String presentation; // Pastilla, Capsula, Gotas, etc.
    private int doseAmount;
    private String frequencyType; // Cada dia, Dias especificos, etc.
    private List<String> scheduleTimes;

    public Medication() {
        this.scheduleTimes = new ArrayList<>();
        this.doseAmount = 1;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPresentation() { return presentation; }
    public void setPresentation(String presentation) { this.presentation = presentation; }

    public int getDoseAmount() { return doseAmount; }
    public void setDoseAmount(int doseAmount) { this.doseAmount = doseAmount; }

    public String getFrequencyType() { return frequencyType; }
    public void setFrequencyType(String frequencyType) { this.frequencyType = frequencyType; }

    public List<String> getScheduleTimes() { return scheduleTimes; }
    public void setScheduleTimes(List<String> scheduleTimes) { this.scheduleTimes = scheduleTimes; }
    public void addScheduleTime(String time) { this.scheduleTimes.add(time); }

    @Override
    public String toString() {
        return "Medication{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", presentation='" + presentation + '\'' +
                ", doseAmount=" + doseAmount +
                ", frequencyType='" + frequencyType + '\'' +
                ", scheduleTimes=" + scheduleTimes +
                '}';
    }
}

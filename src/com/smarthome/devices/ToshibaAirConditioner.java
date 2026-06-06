package com.smarthome.devices;

public class ToshibaAirConditioner {
    private final String room;
    private boolean running = false;
    private double targetCelsius = 24.0;

    public ToshibaAirConditioner(String room) {
        this.room = room;
    }

    public void start() {
        running = true;
        System.out.println("    [Toshiba A/C @ " + room + "] start() -> " + targetCelsius + " C");
    }

    public void stop() {
        running = false;
        System.out.println("    [Toshiba A/C @ " + room + "] stop()");
    }

    public void changeTemperature(double celsius) {
        this.targetCelsius = celsius;
        System.out.println("    [Toshiba A/C @ " + room + "] changeTemperature(" + celsius + ")");
    }

    public double currentTemperature() {
        return targetCelsius;
    }

    public boolean isRunning() {
        return running;
    }

    public String getRoom() {
        return room;
    }
}

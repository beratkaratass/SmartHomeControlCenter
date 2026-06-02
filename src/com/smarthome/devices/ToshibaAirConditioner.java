package com.smarthome.devices;

/**
 * Vendor SDK for a Toshiba air conditioner.
 *
 * Another third-party device with a completely different protocol:
 * "start" / "stop" / "changeTemperature" instead of the lamp's
 * "switchOn" / "switchOff". An Adapter unifies it later.
 */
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

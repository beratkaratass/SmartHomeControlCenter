package com.smarthome.devices;

public class PhilipsHueLamp {
    private final String location;
    private boolean powered = false;
    private int brightness = 0;

    public PhilipsHueLamp(String location) {
        this.location = location;
    }

    public void switchOn() {
        powered = true;
        if (brightness == 0) {
            brightness = 100;
        }
        System.out.println("    [Philips Hue @ " + location + "] switchOn() -> brightness " + brightness + "%");
    }

    public void switchOff() {
        powered = false;
        System.out.println("    [Philips Hue @ " + location + "] switchOff()");
    }

    public void setBrightnessLevel(int level) {
        this.brightness = clamp(level);
        this.powered = this.brightness > 0;
        System.out.println("    [Philips Hue @ " + location + "] setBrightnessLevel(" + this.brightness + ")");
    }

    public int readBrightness() {
        return brightness;
    }

    public boolean isPowered() {
        return powered;
    }

    public String getLocation() {
        return location;
    }

    private int clamp(int value) {
        return Math.max(0, Math.min(100, value));
    }
}

package com.smarthome.devices;

/**
 * Vendor SDK for a Philips Hue smart lamp.
 *
 * NOTE: This is a third-party class. We do NOT control its API. Its method
 * names ("switchOn", "setBrightnessLevel", ...) are specific to this vendor
 * and are INCOMPATIBLE with the other devices. This incompatibility is the
 * exact problem the Adapter pattern solves in {@code com.smarthome.adapter}.
 */
public class PhilipsHueLamp {

    private final String location;
    private boolean powered = false;
    private int brightness = 0; // 0-100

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

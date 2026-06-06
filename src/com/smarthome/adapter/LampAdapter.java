package com.smarthome.adapter;

import com.smarthome.devices.PhilipsHueLamp;

public class LampAdapter implements Dimmable {
    private final PhilipsHueLamp lamp;
    private final String name;

    public LampAdapter(String name, PhilipsHueLamp lamp) {
        this.name = name;
        this.lamp = lamp;
    }

    @Override
    public void turnOn() {
        lamp.switchOn();
    }

    @Override
    public void turnOff() {
        lamp.switchOff();
    }

    @Override
    public boolean isOn() {
        return lamp.isPowered();
    }

    @Override
    public int getBrightness() {
        return lamp.readBrightness();
    }

    @Override
    public void setBrightness(int level) {
        lamp.setBrightnessLevel(level);
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String status() {
        return String.format("%-18s | %-3s | brightness = %3d%%",
                name, isOn() ? "ON" : "OFF", getBrightness());
    }
}

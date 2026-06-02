package com.smarthome.adapter;

import com.smarthome.devices.PhilipsHueLamp;

/**
 * ADAPTER. Translates the unified {@link SmartDevice} / {@link Dimmable}
 * protocol into the vendor-specific calls of {@link PhilipsHueLamp}.
 *
 * The client says {@code turnOn()}; the adapter calls {@code switchOn()}.
 * The vendor SDK is wrapped (object composition), not modified — so we obey
 * the Open/Closed Principle: a new vendor only needs a new adapter.
 */
public class LampAdapter implements Dimmable {

    private final PhilipsHueLamp lamp; // the adaptee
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

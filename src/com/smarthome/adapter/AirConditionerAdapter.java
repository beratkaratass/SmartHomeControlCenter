package com.smarthome.adapter;

import com.smarthome.devices.ToshibaAirConditioner;

/**
 * ADAPTER for the {@link ToshibaAirConditioner} vendor SDK.
 * Maps the common protocol onto "start/stop/changeTemperature".
 */
public class AirConditionerAdapter implements Climate {

    private final ToshibaAirConditioner ac; // the adaptee
    private final String name;

    public AirConditionerAdapter(String name, ToshibaAirConditioner ac) {
        this.name = name;
        this.ac = ac;
    }

    @Override
    public void turnOn() {
        ac.start();
    }

    @Override
    public void turnOff() {
        ac.stop();
    }

    @Override
    public boolean isOn() {
        return ac.isRunning();
    }

    @Override
    public double getTemperature() {
        return ac.currentTemperature();
    }

    @Override
    public void setTemperature(double celsius) {
        ac.changeTemperature(celsius);
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String status() {
        return String.format("%-18s | %-3s | temp      = %.1f C",
                name, isOn() ? "ON" : "OFF", getTemperature());
    }
}

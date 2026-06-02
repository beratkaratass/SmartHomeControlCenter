package com.smarthome.command;

import com.smarthome.adapter.Climate;

/**
 * Concrete Command: change the A/C target temperature.
 * Stores the previous temperature for an exact undo.
 */
public class SetTemperatureCommand implements Command {

    private final Climate ac;
    private final double newTemperature;
    private double previousTemperature;

    public SetTemperatureCommand(Climate ac, double newTemperature) {
        this.ac = ac;
        this.newTemperature = newTemperature;
    }

    @Override
    public void execute() {
        previousTemperature = ac.getTemperature();
        ac.setTemperature(newTemperature);
    }

    @Override
    public void undo() {
        ac.setTemperature(previousTemperature);
    }

    @Override
    public String description() {
        return String.format("Set %s temperature -> %.1f C", ac.getName(), newTemperature);
    }
}

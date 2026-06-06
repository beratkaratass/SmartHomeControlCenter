package com.smarthome.command;

import com.smarthome.adapter.Dimmable;
import com.smarthome.adapter.SmartDevice;

public class TurnOnCommand implements Command {
    private final SmartDevice device;
    private boolean wasOnBefore;
    private int previousBrightness;

    public TurnOnCommand(SmartDevice device) {
        this.device = device;
    }

    @Override
    public void execute() {
        wasOnBefore = device.isOn();
        if (device instanceof Dimmable) {
            previousBrightness = ((Dimmable) device).getBrightness();
        }
        device.turnOn();
    }

    @Override
    public void undo() {
        if (!wasOnBefore) {
            // turnOn() can auto-raise a dark device's brightness (e.g. a lamp at 0% -> 100%).
            // Restore the exact prior level first, then power off, so undo leaves no side effect.
            if (device instanceof Dimmable) {
                ((Dimmable) device).setBrightness(previousBrightness);
            }
            device.turnOff();
        }
    }

    @Override
    public String description() {
        return "Turn ON  " + device.getName();
    }
}

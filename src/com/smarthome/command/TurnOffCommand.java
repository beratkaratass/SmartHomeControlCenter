package com.smarthome.command;

import com.smarthome.adapter.SmartDevice;

/**
 * Concrete Command: switch a device OFF.
 * Symmetric to {@link TurnOnCommand}.
 */
public class TurnOffCommand implements Command {

    private final SmartDevice device;
    private boolean wasOnBefore;

    public TurnOffCommand(SmartDevice device) {
        this.device = device;
    }

    @Override
    public void execute() {
        wasOnBefore = device.isOn();
        device.turnOff();
    }

    @Override
    public void undo() {
        if (wasOnBefore) {
            device.turnOn();
        }
    }

    @Override
    public String description() {
        return "Turn OFF " + device.getName();
    }
}

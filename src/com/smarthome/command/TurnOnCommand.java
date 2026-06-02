package com.smarthome.command;

import com.smarthome.adapter.SmartDevice;

/**
 * Concrete Command: switch a device ON.
 * Remembers whether the device was already on so {@link #undo()} only
 * turns it back off when this command actually changed the state.
 */
public class TurnOnCommand implements Command {

    private final SmartDevice device;
    private boolean wasOnBefore;

    public TurnOnCommand(SmartDevice device) {
        this.device = device;
    }

    @Override
    public void execute() {
        wasOnBefore = device.isOn();
        device.turnOn();
    }

    @Override
    public void undo() {
        if (!wasOnBefore) {
            device.turnOff();
        }
    }

    @Override
    public String description() {
        return "Turn ON  " + device.getName();
    }
}

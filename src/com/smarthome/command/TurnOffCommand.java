package com.smarthome.command;

import com.smarthome.adapter.SmartDevice;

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

package com.smarthome.command;

import com.smarthome.adapter.Recordable;

public class SetRecordingCommand implements Command {
    private final Recordable camera;
    private final boolean target;
    private boolean previousRecording;
    private boolean previousPower;

    public SetRecordingCommand(Recordable camera, boolean target) {
        this.camera = camera;
        this.target = target;
    }

    @Override
    public void execute() {
        previousRecording = camera.isRecording();
        previousPower = camera.isOn();
        camera.setRecording(target);
    }

    @Override
    public void undo() {
        camera.setRecording(previousRecording);
        if (!previousPower) {
            camera.turnOff(); // enabling recording can auto-power the camera; restore the off state
        }
    }

    @Override
    public String description() {
        return (target ? "Start" : "Stop") + " recording on " + camera.getName();
    }
}

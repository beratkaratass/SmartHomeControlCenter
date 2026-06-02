package com.smarthome.command;

import com.smarthome.adapter.Recordable;

/**
 * Concrete Command: start or stop recording on a camera.
 * Remembers the previous recording state for undo.
 */
public class SetRecordingCommand implements Command {

    private final Recordable camera;
    private final boolean target;
    private boolean previous;

    public SetRecordingCommand(Recordable camera, boolean target) {
        this.camera = camera;
        this.target = target;
    }

    @Override
    public void execute() {
        previous = camera.isRecording();
        camera.setRecording(target);
    }

    @Override
    public void undo() {
        camera.setRecording(previous);
    }

    @Override
    public String description() {
        return (target ? "Start" : "Stop") + " recording on " + camera.getName();
    }
}

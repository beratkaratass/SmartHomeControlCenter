package com.smarthome.command;

import com.smarthome.adapter.Dimmable;

/**
 * Concrete Command: set lamp brightness to a new level.
 * Captures the previous level on execute so undo restores it exactly.
 * Depends on the narrow {@link Dimmable} capability, not on a concrete lamp.
 */
public class SetBrightnessCommand implements Command {

    private final Dimmable lamp;
    private final int newLevel;
    private int previousLevel;

    public SetBrightnessCommand(Dimmable lamp, int newLevel) {
        this.lamp = lamp;
        this.newLevel = newLevel;
    }

    @Override
    public void execute() {
        previousLevel = lamp.getBrightness();
        lamp.setBrightness(newLevel);
    }

    @Override
    public void undo() {
        lamp.setBrightness(previousLevel);
    }

    @Override
    public String description() {
        return "Set " + lamp.getName() + " brightness -> " + newLevel + "%";
    }
}

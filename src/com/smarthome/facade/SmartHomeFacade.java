package com.smarthome.facade;

import java.util.Arrays;

import com.smarthome.adapter.AirConditionerAdapter;
import com.smarthome.adapter.CameraAdapter;
import com.smarthome.adapter.LampAdapter;
import com.smarthome.command.MacroCommand;
import com.smarthome.command.SetBrightnessCommand;
import com.smarthome.command.SetRecordingCommand;
import com.smarthome.command.SetTemperatureCommand;
import com.smarthome.command.SmartHomeController;
import com.smarthome.command.TurnOffCommand;
import com.smarthome.command.TurnOnCommand;

/**
 * FACADE pattern.
 *
 * Behind the scenes a "scene" touches three vendor devices and half a dozen
 * commands. The home owner should not care about any of that. This Facade
 * offers one tiny, friendly method per scene ({@code arriveHome()},
 * {@code movieNight()} ...) and hides the whole subsystem behind it.
 *
 * Each scene is packaged as a {@link MacroCommand} and pushed through the
 * {@link SmartHomeController}, so even a complex scene can be undone in a
 * single step.
 */
public class SmartHomeFacade {

    private final LampAdapter lamp;
    private final AirConditionerAdapter ac;
    private final CameraAdapter camera;
    private final SmartHomeController controller;

    public SmartHomeFacade(LampAdapter lamp,
                           AirConditionerAdapter ac,
                           CameraAdapter camera,
                           SmartHomeController controller) {
        this.lamp = lamp;
        this.ac = ac;
        this.camera = camera;
        this.controller = controller;
    }

    /** Comfortable, lit, secure-off: the owner is home. */
    public void arriveHome() {
        controller.submit(new MacroCommand("Arrive Home", Arrays.asList(
                new TurnOnCommand(lamp),
                new SetBrightnessCommand(lamp, 80),
                new TurnOnCommand(ac),
                new SetTemperatureCommand(ac, 22.0),
                new SetRecordingCommand(camera, false),
                new TurnOffCommand(camera)
        )));
    }

    /** Everything off, camera armed and recording: the owner left. */
    public void leaveHome() {
        controller.submit(new MacroCommand("Leave Home", Arrays.asList(
                new TurnOffCommand(lamp),
                new TurnOffCommand(ac),
                new TurnOnCommand(camera),
                new SetRecordingCommand(camera, true)
        )));
    }

    /** Dim lights, cool room, camera off for privacy. */
    public void movieNight() {
        controller.submit(new MacroCommand("Movie Night", Arrays.asList(
                new TurnOnCommand(lamp),
                new SetBrightnessCommand(lamp, 20),
                new TurnOnCommand(ac),
                new SetTemperatureCommand(ac, 21.0),
                new TurnOffCommand(camera)
        )));
    }

    /** Lights and A/C off, camera recording for overnight security. */
    public void goodNight() {
        controller.submit(new MacroCommand("Good Night", Arrays.asList(
                new TurnOffCommand(lamp),
                new TurnOffCommand(ac),
                new TurnOnCommand(camera),
                new SetRecordingCommand(camera, true)
        )));
    }

    /** Undo the most recent scene (or single action) as a whole. */
    public void undoLastScene() {
        controller.undoLast();
    }
}

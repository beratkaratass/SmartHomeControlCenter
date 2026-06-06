package com.smarthome.facade;

import java.util.Arrays;

import com.smarthome.adapter.Climate;
import com.smarthome.adapter.Dimmable;
import com.smarthome.adapter.Recordable;
import com.smarthome.command.MacroCommand;
import com.smarthome.command.SetBrightnessCommand;
import com.smarthome.command.SetRecordingCommand;
import com.smarthome.command.SetTemperatureCommand;
import com.smarthome.command.SmartHomeController;
import com.smarthome.command.TurnOffCommand;
import com.smarthome.command.TurnOnCommand;

public class SmartHomeFacade {
    private final Dimmable lamp;
    private final Climate ac;
    private final Recordable camera;
    private final SmartHomeController controller;
    public SmartHomeFacade(Dimmable lamp,
                           Climate ac,
                           Recordable camera,
                           SmartHomeController controller) {
        this.lamp = lamp;
        this.ac = ac;
        this.camera = camera;
        this.controller = controller;
    }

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

    public void leaveHome() {
        controller.submit(new MacroCommand("Leave Home", Arrays.asList(
                new TurnOffCommand(lamp),
                new TurnOffCommand(ac),
                new TurnOnCommand(camera),
                new SetRecordingCommand(camera, true)
        )));
    }

    public void movieNight() {
        controller.submit(new MacroCommand("Movie Night", Arrays.asList(
                new TurnOnCommand(lamp),
                new SetBrightnessCommand(lamp, 20),
                new TurnOnCommand(ac),
                new SetTemperatureCommand(ac, 21.0),
                new TurnOffCommand(camera)
        )));
    }

    public void goodNight() {
        controller.submit(new MacroCommand("Good Night", Arrays.asList(
                new TurnOffCommand(lamp),
                new TurnOnCommand(ac),
                new SetTemperatureCommand(ac, 20.0),
                new TurnOnCommand(camera),
                new SetRecordingCommand(camera, true)
        )));
    }

    public void undoLastScene() {
        controller.undoLast();
    }
}

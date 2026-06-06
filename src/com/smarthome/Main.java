package com.smarthome;

import com.smarthome.adapter.AirConditionerAdapter;
import com.smarthome.adapter.CameraAdapter;
import com.smarthome.adapter.LampAdapter;
import com.smarthome.command.SetBrightnessCommand;
import com.smarthome.command.SetTemperatureCommand;
import com.smarthome.command.SmartHomeController;
import com.smarthome.command.TurnOnCommand;
import com.smarthome.devices.HikvisionCamera;
import com.smarthome.devices.PhilipsHueLamp;
import com.smarthome.devices.ToshibaAirConditioner;
import com.smarthome.facade.SmartHomeFacade;

public class Main {

    public static void main(String[] args) {
        PhilipsHueLamp livingRoomLamp = new PhilipsHueLamp("Living Room");
        ToshibaAirConditioner bedroomAc = new ToshibaAirConditioner("Bedroom");
        HikvisionCamera frontDoorCam = new HikvisionCamera("Front Door");

        LampAdapter lamp = new LampAdapter("Living Room Lamp", livingRoomLamp);
        AirConditionerAdapter ac = new AirConditionerAdapter("Bedroom A/C", bedroomAc);
        CameraAdapter camera = new CameraAdapter("Front Door Cam", frontDoorCam);

        SmartHomeController controller = new SmartHomeController();
        SmartHomeFacade home = new SmartHomeFacade(lamp, ac, camera, controller);

        banner("TEST 1  Adapter + Command: drive 3 different protocols alike");
        controller.submit(new TurnOnCommand(lamp));
        controller.submit(new SetBrightnessCommand(lamp, 60));
        controller.submit(new TurnOnCommand(ac));
        controller.submit(new SetTemperatureCommand(ac, 23.5));
        printStatus(lamp, ac, camera);

        banner("TEST 2  Command UNDO: roll back the last two actions");
        controller.undoLast();
        controller.undoLast();
        printStatus(lamp, ac, camera);
        check(!ac.isOn(), "TEST 2: A/C must be OFF after undo");
        check(ac.getTemperature() == 24.0, "TEST 2: A/C temp must restore to 24.0");
        check(lamp.isOn() && lamp.getBrightness() == 60, "TEST 2: lamp must stay ON at 60%");

        banner("TEST 3  Command REDO: replay the A/C-on action");
        controller.redoLast();
        printStatus(lamp, ac, camera);

        banner("TEST 4  Facade: one call fires the whole 'Leave Home' scene");
        home.leaveHome();
        printStatus(lamp, ac, camera);

        banner("TEST 5  Undo an ENTIRE scene in a single step");
        home.undoLastScene();
        printStatus(lamp, ac, camera);
        check(lamp.isOn() && lamp.getBrightness() == 60, "TEST 5: lamp restored to ON 60%");
        check(ac.isOn() && ac.getTemperature() == 24.0, "TEST 5: A/C restored to ON 24.0");
        check(!camera.isOn() && !camera.isRecording(), "TEST 5: camera restored to OFF/not recording");

        banner("TEST 6  Facade: chain 'Movie Night' then 'Good Night'");
        home.movieNight();
        printStatus(lamp, ac, camera);
        home.goodNight();
        printStatus(lamp, ac, camera);

        banner("DEMO COMPLETE  (undo history depth = " + controller.historySize() + ")");
    }

    private static void printStatus(LampAdapter lamp, AirConditionerAdapter ac, CameraAdapter camera) {
        System.out.println("   .--------------------- DEVICE STATUS ---------------------.");
        System.out.println("     " + lamp.status());
        System.out.println("     " + ac.status());
        System.out.println("     " + camera.status());
        System.out.println("   '---------------------------------------------------------'");
    }

    private static void check(boolean ok, String what) {
        if (!ok) {
            throw new IllegalStateException("SELF-CHECK FAILED -> " + what);
        }
    }

    private static void banner(String title) {
        System.out.println();
        System.out.println("============================================================");
        System.out.println("  " + title);
        System.out.println("============================================================");
    }
}

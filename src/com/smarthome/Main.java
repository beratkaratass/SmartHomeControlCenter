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

/**
 * Smart Home (IoT) Control Center — demonstration / test driver.
 *
 * Patterns shown:
 *   - ADAPTER : three vendor SDKs with incompatible protocols are driven
 *               through one common {@code SmartDevice} interface.
 *   - COMMAND : every action is an object; the controller supports undo + redo.
 *   - FACADE  : whole-home "scenes" are triggered with a single method call.
 *
 * Each TEST block below is a self-contained test scenario, exactly as required
 * for the in-person demonstration.
 */
public class Main {

    public static void main(String[] args) {

        // ----------------------------------------------------------------
        // SUBSYSTEM: three real devices, three INCOMPATIBLE vendor protocols
        // ----------------------------------------------------------------
        PhilipsHueLamp livingRoomLamp = new PhilipsHueLamp("Living Room");
        ToshibaAirConditioner bedroomAc = new ToshibaAirConditioner("Bedroom");
        HikvisionCamera frontDoorCam = new HikvisionCamera("Front Door");

        // ADAPTER: wrap each vendor SDK into the unified SmartDevice protocol
        LampAdapter lamp = new LampAdapter("Living Room Lamp", livingRoomLamp);
        AirConditionerAdapter ac = new AirConditionerAdapter("Bedroom A/C", bedroomAc);
        CameraAdapter camera = new CameraAdapter("Front Door Cam", frontDoorCam);

        // COMMAND: the invoker that records history for undo / redo
        SmartHomeController controller = new SmartHomeController();

        // FACADE: one simple entry point over the entire subsystem
        SmartHomeFacade home = new SmartHomeFacade(lamp, ac, camera, controller);

        // ================================================================
        banner("TEST 1  Adapter + Command: drive 3 different protocols alike");
        // ================================================================
        controller.submit(new TurnOnCommand(lamp));
        controller.submit(new SetBrightnessCommand(lamp, 60));
        controller.submit(new TurnOnCommand(ac));
        controller.submit(new SetTemperatureCommand(ac, 23.5));
        printStatus(lamp, ac, camera);

        // ================================================================
        banner("TEST 2  Command UNDO: roll back the last two actions");
        // ================================================================
        controller.undoLast(); // undo: temperature back to 24.0
        controller.undoLast(); // undo: A/C back OFF
        printStatus(lamp, ac, camera);

        // ================================================================
        banner("TEST 3  Command REDO: replay the A/C-on action");
        // ================================================================
        controller.redoLast();
        printStatus(lamp, ac, camera);

        // ================================================================
        banner("TEST 4  Facade: one call fires the whole 'Leave Home' scene");
        // ================================================================
        home.leaveHome();
        printStatus(lamp, ac, camera);

        // ================================================================
        banner("TEST 5  Undo an ENTIRE scene in a single step");
        // ================================================================
        home.undoLastScene();
        printStatus(lamp, ac, camera);

        // ================================================================
        banner("TEST 6  Facade: chain 'Movie Night' then 'Good Night'");
        // ================================================================
        home.movieNight();
        printStatus(lamp, ac, camera);
        home.goodNight();
        printStatus(lamp, ac, camera);

        banner("DEMO COMPLETE  (undo history depth = " + controller.historySize() + ")");
    }

    /** Print a uniform dashboard — works for every device thanks to Adapter. */
    private static void printStatus(LampAdapter lamp, AirConditionerAdapter ac, CameraAdapter camera) {
        System.out.println("   .--------------------- DEVICE STATUS ---------------------.");
        System.out.println("     " + lamp.status());
        System.out.println("     " + ac.status());
        System.out.println("     " + camera.status());
        System.out.println("   '---------------------------------------------------------'");
    }

    private static void banner(String title) {
        System.out.println();
        System.out.println("============================================================");
        System.out.println("  " + title);
        System.out.println("============================================================");
    }
}

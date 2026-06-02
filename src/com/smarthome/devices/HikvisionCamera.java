package com.smarthome.devices;

/**
 * Vendor SDK for a Hikvision security camera.
 *
 * A third device, a third protocol: "powerUp" / "powerDown" plus
 * "enableRecording" / "disableRecording". Notice it even has a capability
 * (recording) that the other devices do not. The Adapter exposes this through
 * a dedicated {@code Recordable} capability interface.
 */
public class HikvisionCamera {

    private final String zone;
    private boolean online = false;
    private boolean recording = false;

    public HikvisionCamera(String zone) {
        this.zone = zone;
    }

    public void powerUp() {
        online = true;
        System.out.println("    [Hikvision Cam @ " + zone + "] powerUp()");
    }

    public void powerDown() {
        online = false;
        recording = false;
        System.out.println("    [Hikvision Cam @ " + zone + "] powerDown()");
    }

    public void enableRecording() {
        if (!online) {
            powerUp();
        }
        recording = true;
        System.out.println("    [Hikvision Cam @ " + zone + "] enableRecording()");
    }

    public void disableRecording() {
        recording = false;
        System.out.println("    [Hikvision Cam @ " + zone + "] disableRecording()");
    }

    public boolean isOnline() {
        return online;
    }

    public boolean isRecording() {
        return recording;
    }

    public String getZone() {
        return zone;
    }
}

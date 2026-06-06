package com.smarthome.adapter;

import com.smarthome.devices.HikvisionCamera;

public class CameraAdapter implements Recordable {
    private final HikvisionCamera cam;
    private final String name;

    public CameraAdapter(String name, HikvisionCamera cam) {
        this.name = name;
        this.cam = cam;
    }

    @Override
    public void turnOn() {
        cam.powerUp();
    }

    @Override
    public void turnOff() {
        cam.powerDown();
    }

    @Override
    public boolean isOn() {
        return cam.isOnline();
    }

    @Override
    public boolean isRecording() {
        return cam.isRecording();
    }

    @Override
    public void setRecording(boolean on) {
        if (on) {
            cam.enableRecording();
        } else {
            cam.disableRecording();
        }
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String status() {
        return String.format("%-18s | %-3s | recording = %s",
                name, isOn() ? "ON" : "OFF", isRecording() ? "YES" : "no");
    }
}

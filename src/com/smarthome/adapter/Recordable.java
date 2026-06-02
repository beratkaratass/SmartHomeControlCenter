package com.smarthome.adapter;

/**
 * Capability interface for devices that can record (e.g. a security camera).
 * Segregated from {@link SmartDevice} so only camera-like devices expose it.
 */
public interface Recordable extends SmartDevice {

    boolean isRecording();

    void setRecording(boolean on);
}

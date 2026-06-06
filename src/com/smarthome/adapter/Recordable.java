package com.smarthome.adapter;

public interface Recordable extends SmartDevice {
    boolean isRecording();
    void setRecording(boolean on);
}

package com.smarthome.adapter;

public interface SmartDevice {
    void turnOn();
    void turnOff();
    boolean isOn();
    String getName();
    String status();
}

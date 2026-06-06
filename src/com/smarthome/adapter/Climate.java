package com.smarthome.adapter;

public interface Climate extends SmartDevice {
    double getTemperature();
    void setTemperature(double celsius);
}

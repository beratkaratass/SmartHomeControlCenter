package com.smarthome.adapter;

/**
 * Capability interface for devices that control temperature
 * (e.g. an air conditioner). Segregated from {@link SmartDevice}
 * so temperature logic never leaks into non-climate devices.
 */
public interface Climate extends SmartDevice {

    double getTemperature();

    void setTemperature(double celsius);
}

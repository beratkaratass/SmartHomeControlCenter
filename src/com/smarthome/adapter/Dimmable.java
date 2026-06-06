package com.smarthome.adapter;

public interface Dimmable extends SmartDevice {
    int getBrightness();
    void setBrightness(int level);
}

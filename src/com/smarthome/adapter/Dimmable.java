package com.smarthome.adapter;

/**
 * Capability interface for devices whose brightness can be adjusted.
 *
 * Kept separate from {@link SmartDevice} on purpose (Interface Segregation
 * Principle): a command that only dims a lamp depends on {@code Dimmable}
 * and is not forced to know about temperature or recording.
 */
public interface Dimmable extends SmartDevice {

    int getBrightness();

    void setBrightness(int level);
}

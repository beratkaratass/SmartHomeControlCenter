package com.smarthome.adapter;

/**
 * The unified "target" interface of the Adapter pattern.
 *
 * Every device in the home — no matter which vendor or protocol it speaks —
 * is controlled through this single, common abstraction. The rest of the
 * system (Commands, Facade, Controller) depends ONLY on this interface and
 * never on the concrete vendor SDKs. This is the Dependency Inversion
 * Principle in action.
 */
public interface SmartDevice {

    void turnOn();

    void turnOff();

    boolean isOn();

    String getName();

    /** Human-readable one-line status used by the demo dashboard. */
    String status();
}

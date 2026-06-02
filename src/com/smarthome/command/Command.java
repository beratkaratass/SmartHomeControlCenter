package com.smarthome.command;

/**
 * COMMAND pattern core abstraction.
 *
 * A Command turns a request ("turn the light on", "raise the temperature")
 * into a first-class object. Because every request becomes an object, the
 * invoker can store it, log it, queue it and — crucially for this project —
 * reverse it via {@link #undo()}.
 */
public interface Command {

    /** Perform the action. Implementations capture prior state for undo. */
    void execute();

    /** Reverse the effect of {@link #execute()} (the "Geri Al" feature). */
    void undo();

    /** Short label used for logging and history. */
    String description();
}

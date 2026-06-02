package com.smarthome.command;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * The INVOKER of the Command pattern.
 *
 * It does not know what any command does — it only executes commands and keeps
 * two stacks so the user can undo and redo. This decoupling is the whole point
 * of the pattern: new device actions can be added without ever touching this
 * class (Open/Closed Principle).
 */
public class SmartHomeController {

    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();

    /** Execute a command and remember it for a possible undo. */
    public void submit(Command command) {
        System.out.println(">> DO   : " + command.description());
        command.execute();
        undoStack.push(command);
        redoStack.clear(); // a fresh action invalidates the redo history
    }

    /** Reverse the most recent command. */
    public void undoLast() {
        if (undoStack.isEmpty()) {
            System.out.println(">> UNDO : (nothing to undo)");
            return;
        }
        Command command = undoStack.pop();
        System.out.println(">> UNDO : " + command.description());
        command.undo();
        redoStack.push(command);
    }

    /** Re-apply the most recently undone command. */
    public void redoLast() {
        if (redoStack.isEmpty()) {
            System.out.println(">> REDO : (nothing to redo)");
            return;
        }
        Command command = redoStack.pop();
        System.out.println(">> REDO : " + command.description());
        command.execute();
        undoStack.push(command);
    }

    public int historySize() {
        return undoStack.size();
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }
}

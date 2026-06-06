package com.smarthome.command;

import java.util.ArrayDeque;
import java.util.Deque;

public class SmartHomeController {
    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();

    public void submit(Command command) {
        System.out.println(">> DO   : " + command.description());
        command.execute();
        undoStack.push(command);
        redoStack.clear();
    }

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

package com.smarthome.command;

import java.util.ArrayList;
import java.util.List;

/**
 * A Command that groups several Commands into one (a "scene").
 *
 * This is a Command + Composite combination: the Facade builds scenes such as
 * "Leave Home" out of many small commands, yet the invoker still sees a single
 * Command. Undo runs the children in REVERSE order, so the whole scene rolls
 * back cleanly in one step.
 */
public class MacroCommand implements Command {

    private final String label;
    private final List<Command> commands;

    public MacroCommand(String label, List<Command> commands) {
        this.label = label;
        this.commands = new ArrayList<>(commands);
    }

    @Override
    public void execute() {
        for (Command command : commands) {
            command.execute();
        }
    }

    @Override
    public void undo() {
        for (int i = commands.size() - 1; i >= 0; i--) {
            commands.get(i).undo();
        }
    }

    @Override
    public String description() {
        return "Scene '" + label + "' (" + commands.size() + " actions)";
    }
}

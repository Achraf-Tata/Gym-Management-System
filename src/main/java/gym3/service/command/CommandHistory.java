package gym3.service.command;

import java.util.ArrayDeque;
import java.util.Deque;

public final class CommandHistory {
    private static final int MAX_HISTORY = 50;
    private final Deque<Command> commands = new ArrayDeque<>();

    public void execute(Command command) {
        command.execute();
        commands.push(command);
        while (commands.size() > MAX_HISTORY) {
            commands.removeLast();
        }
    }

    public boolean canUndo() {
        return !commands.isEmpty();
    }

    public void undo() {
        Command command = commands.peek();
        if (command != null) {
            command.undo();
            commands.pop();
        }
    }
}

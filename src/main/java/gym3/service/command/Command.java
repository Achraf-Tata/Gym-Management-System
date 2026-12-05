package gym3.service.command;

public interface Command {
    void execute();

    void undo();
}

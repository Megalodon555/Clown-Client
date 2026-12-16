package clownclient.command;

/** Port of JDAKkzxdja (base internal-command class). */
public abstract class Command {
    private final String command;

    protected Command(String command) { this.command = command; }

    public String getCommand() { return command; }
    public abstract String getSyntax();
    public abstract String getDescription();
    public abstract void runCommand(String[] args);
}

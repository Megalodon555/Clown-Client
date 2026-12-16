package clownclient.command.impl;

import clownclient.command.Command;
import clownclient.command.CommandManager;
import clownclient.util.ChatUtil;

public class HelpCommand extends Command {
    public HelpCommand() { super("help"); }
    @Override public String getSyntax() { return "help"; }
    @Override public String getDescription() { return "Lists all commands."; }
    @Override public void runCommand(String[] args) {
        for (Command c : CommandManager.getInstance().getCommands()) {
            ChatUtil.message("§8<§9." + c.getCommand() + "§8> §7- §f" + c.getDescription() + " §8<" + c.getSyntax() + "§8>");
        }
    }
}

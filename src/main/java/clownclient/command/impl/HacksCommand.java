package clownclient.command.impl;

import clownclient.command.Command;
import clownclient.manager.ModuleManager;
import clownclient.module.Module;
import clownclient.util.ChatUtil;

public class HacksCommand extends Command {
    public HacksCommand() { super("hacks"); }
    @Override public String getSyntax() { return "hacks"; }
    @Override public String getDescription() { return "Lists all hacks."; }
    @Override public void runCommand(String[] args) {
        ChatUtil.message("Loaded " + ModuleManager.getModules().size() + " Hacks.");
        StringBuilder sb = new StringBuilder();
        for (Module m : ModuleManager.getModules()) {
            sb.append(m.getName()).append(", ");
        }
        ChatUtil.message(sb.toString());
    }
}

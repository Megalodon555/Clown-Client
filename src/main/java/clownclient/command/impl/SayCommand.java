package clownclient.command.impl;

import clownclient.command.Command;
import clownclient.core.MinecraftAccess;
import clownclient.util.ChatUtil;

public class SayCommand extends Command {
    public SayCommand() { super("say"); }
    @Override public String getSyntax() { return "say <message>"; }
    @Override public String getDescription() { return "Send message to chat."; }
    @Override public void runCommand(String[] args) {
        if (args.length == 0) { ChatUtil.error("Usage: " + getSyntax()); return; }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < args.length; i++) { if (i > 0) sb.append(' '); sb.append(args[i]); }
        MinecraftAccess.INSTANCE.player().sendChatMessage(sb.toString());
    }
}

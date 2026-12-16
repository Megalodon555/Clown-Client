package clownclient.command.impl;

import clownclient.command.Command;
import clownclient.manager.ModuleManager;
import clownclient.module.Module;
import clownclient.util.ChatUtil;
import org.lwjgl.input.Keyboard;

public class KeyCommand extends Command {
    public KeyCommand() { super("key"); }
    @Override public String getSyntax() { return "key <hack> <key>"; }
    @Override public String getDescription() { return "Change key for hack."; }
    @Override public void runCommand(String[] args) {
        if (args.length < 2) { ChatUtil.error("Usage: " + getSyntax()); return; }
        Module target = null;
        int keyCode = Keyboard.getKeyIndex(args[1].toUpperCase());
        for (Module m : ModuleManager.getModules()) {
            if (m.getName().equalsIgnoreCase(args[0])) target = m;
        }
        // The original's syntax was ambiguous ('key <key> <hack>'); accept the reversed order too.
        if (target == null) {
            keyCode = Keyboard.getKeyIndex(args[0].toUpperCase());
            for (Module m : ModuleManager.getModules()) {
                if (m.getName().equalsIgnoreCase(args[1])) target = m;
            }
        }
        if (target == null) { ChatUtil.error("Hack not found: " + args[0]); return; }
        target.setKey(keyCode);
        ChatUtil.message("§f" + target.getName() + " key changed to §9" + args[1].toUpperCase());
    }
}

package clownclient.command.impl;

import clownclient.command.Command;
import clownclient.core.MinecraftAccess;
import clownclient.util.ChatUtil;
import net.minecraft.client.entity.EntityPlayerSP;

public class VClipCommand extends Command {
    public VClipCommand() { super("vclip"); }
    @Override public String getSyntax() { return "vclip <height>"; }
    @Override public String getDescription() { return "Teleports you up/down."; }
    @Override public void runCommand(String[] args) {
        EntityPlayerSP p = MinecraftAccess.INSTANCE.player();
        if (p == null || args.length == 0) { ChatUtil.error("Usage: " + getSyntax()); return; }
        try {
            double h = Double.parseDouble(args[0]);
            p.setPosition(p.posX, p.posY + h, p.posZ);
            ChatUtil.message("Height teleported to " + h);
        } catch (NumberFormatException e) {
            ChatUtil.error("Usage: " + getSyntax());
        }
    }
}

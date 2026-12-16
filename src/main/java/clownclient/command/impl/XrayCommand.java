package clownclient.command.impl;

import clownclient.command.Command;
import clownclient.manager.XRayManager;
import clownclient.util.ChatUtil;
import net.minecraft.block.Block;

public class XrayCommand extends Command {
    public XrayCommand() { super("xray"); }
    @Override public String getSyntax() { return "xray <add/remove/clear> <id> [meta]"; }
    @Override public String getDescription() { return "XRay manager."; }
    @Override public void runCommand(String[] args) {
        if (args.length == 0) { ChatUtil.error("Usage: " + getSyntax()); return; }
        if (args[0].equalsIgnoreCase("clear")) {
            XRayManager.clear();
            ChatUtil.message("§dXRay §7list clear.");
            return;
        }
        if (args.length < 2) { ChatUtil.error("Usage: " + getSyntax()); return; }
        try {
            int id = Integer.parseInt(args[1]);
            int meta = args.length > 2 ? Integer.parseInt(args[2]) : 0;
            if (Block.getBlockById(id) == null) { ChatUtil.error("Unknown block id: " + id); return; }
            if (args[0].equalsIgnoreCase("add")) {
                if (XRayManager.getDataByMeta(id, meta) == null) {
                    XRayManager.addData(new XRayManager.XRayBlockData(id, meta, 255, 0, 255));
                    ChatUtil.message("Added block " + id + ":" + meta + " to XRay list.");
                }
            } else if (args[0].equalsIgnoreCase("remove")) {
                XRayManager.XRayBlockData d = XRayManager.getDataByMeta(id, meta);
                if (d != null) XRayManager.removeData(d);
                ChatUtil.message("Removed block " + id + ":" + meta + " from XRay list.");
            } else {
                ChatUtil.error("Usage: " + getSyntax());
            }
        } catch (NumberFormatException e) {
            ChatUtil.error("Usage: " + getSyntax());
        }
    }
}

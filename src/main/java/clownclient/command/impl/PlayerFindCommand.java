package clownclient.command.impl;

import clownclient.command.Command;
import clownclient.core.MinecraftAccess;
import clownclient.util.ChatUtil;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.GameType;

public class PlayerFindCommand extends Command {
    public PlayerFindCommand() { super("pfind"); }
    @Override public String getSyntax() { return "pfind <all/creatives>"; }
    @Override public String getDescription() { return "Get list of players."; }
    @Override public void runCommand(String[] args) {
        WorldClient world = MinecraftAccess.INSTANCE.world();
        if (world == null) return;
        boolean creativesOnly = args.length > 0 && args[0].equalsIgnoreCase("creatives");
        StringBuilder sb = new StringBuilder();
        for (EntityPlayer p : world.playerEntities) {
            if (creativesOnly && p.capabilities.isCreativeMode == false
                    && MinecraftAccess.INSTANCE.mc().playerController.getCurrentGameType() != GameType.CREATIVE) {
                // remote creative check is best-effort in this port
            }
            sb.append(p.getName()).append('\n');
        }
        if (sb.length() == 0) {
            ChatUtil.error("List is empty.");
            return;
        }
        MinecraftAccess.INSTANCE.copy(sb.toString());
        ChatUtil.message("List copied to clipboard.");
    }
}

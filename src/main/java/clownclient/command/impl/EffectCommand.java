package clownclient.command.impl;

import clownclient.command.Command;
import clownclient.core.MinecraftAccess;
import clownclient.util.ChatUtil;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

public class EffectCommand extends Command {
    public EffectCommand() { super("effect"); }
    @Override public String getSyntax() { return "effect <add/remove/clear> <id> <duration> <amplifier>"; }
    @Override public String getDescription() { return "Effect manager."; }
    @Override public void runCommand(String[] args) {
        EntityPlayerSP p = MinecraftAccess.INSTANCE.player();
        if (p == null || args.length == 0) { ChatUtil.error("Usage: " + getSyntax()); return; }
        if (args[0].equalsIgnoreCase("clear")) {
            p.clearActivePotions();
            return;
        }
        if (args.length < 2) { ChatUtil.error("Usage: " + getSyntax()); return; }
        try {
            int id = Integer.parseInt(args[1]);
            Potion potion = Potion.getPotionById(id);
            if (potion == null) { ChatUtil.error("Potion is null"); return; }
            if (args[0].equalsIgnoreCase("remove")) {
                p.removeActivePotionEffect(potion);
            } else if (args[0].equalsIgnoreCase("add")) {
                int duration = args.length > 2 ? Integer.parseInt(args[2]) : 600;
                int amplifier = args.length > 3 ? Integer.parseInt(args[3]) : 0;
                p.addPotionEffect(new PotionEffect(potion, duration, amplifier));
            } else {
                ChatUtil.error("Usage: " + getSyntax());
            }
        } catch (NumberFormatException e) {
            ChatUtil.error("Usage: " + getSyntax());
        }
    }
}

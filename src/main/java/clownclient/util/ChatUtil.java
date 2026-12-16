package clownclient.util;

import clownclient.core.MinecraftAccess;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.text.TextComponentString;

/** Port of Kfjasdixd. Original prefixes: error = red [ERROR], warning = yellow [WARNING]. */
public final class ChatUtil {
    private ChatUtil() {}

    public static void message(String text) {
        EntityPlayerSP p = MinecraftAccess.INSTANCE.player();
        if (p != null) p.sendMessage(new TextComponentString(text));
    }

    public static void error(String text) { message("§8[§4ERROR§8]§c " + text); }
    public static void warning(String text) { message("§8[§eWARNING§8]§e " + text); }

    /** Generic client-tagged message (commands in the original used §8[§e§8] style prefixes). */
    public static void component(String text) { message("§8[§6Clown§8]§f " + text); }
}

package clownclient.core;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.network.Packet;

import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;

/** Port of UhasdyF (+ bd): thin Minecraft accessors used everywhere in the original. */
public class MinecraftAccess {
    public static final MinecraftAccess INSTANCE = new MinecraftAccess();

    public Minecraft mc() { return Minecraft.getMinecraft(); }
    public EntityPlayerSP player() { Minecraft m = mc(); return m == null ? null : m.player; }
    public WorldClient world() { Minecraft m = mc(); return m == null ? null : m.world; }
    public GameSettings mcSettings() { Minecraft m = mc(); return m == null ? null : m.gameSettings; }
    public FontRenderer fontRenderer() { Minecraft m = mc(); return m == null ? null : m.fontRenderer; }

    public void sendPacket(Packet<?> packet) {
        EntityPlayerSP p = player();
        if (p != null && p.connection != null) {
            p.connection.sendPacket(packet); // snapshot mapping name for SRG func_147297_a (addToSendQueue in newer MCP)
        }
    }

    public void copy(String text) {
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        clipboard.setContents(new StringSelection(text), null);
    }
}

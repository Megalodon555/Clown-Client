package clownclient.core;

import clownclient.manager.ModuleManager;
import clownclient.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Keyboard;

/**
 * Port of APdpafk (the original's eventsHandler), MINUS the HWID machinery:
 *  - REMOVED aafAZ(): periodic pastebin fetch + HWID whitelist check.
 *  - REMOVED FazAf(): the punishment routine run when HWID auth failed
 *    (it trashed game settings, teleported the player to y=505150 and disconnected).
 * What remains is the original's legitimate core: keybind toggling and packet dispatch.
 */
public class ClientCore {
    private final Minecraft mc = Minecraft.getMinecraft();
    /** Set by SelfDestruct; stops packet dispatch and keybind handling. */
    public boolean destroyed = false;

    @net.minecraftforge.fml.common.eventhandler.SubscribeEvent
    public void keyInput(InputEvent.KeyInputEvent event) {
        if (destroyed) return;
        if (mc.player == null || mc.world == null || !Keyboard.getEventKeyState()) return;
        int key = Keyboard.getEventKey();
        if (key == Keyboard.KEY_NONE) return;
        for (Module module : ModuleManager.getModules()) {
            if (module.getKey() == key) {
                module.setState(!module.getState());
            }
        }
    }

    /** Same AND-semantics as the original: packet passes only if no enabled module cancels it. */
    public boolean onPacket(Object packet, PacketChannelHandler.Side side) {
        if (destroyed) return true;
        boolean result = true;
        for (Module module : ModuleManager.getModules()) {
            if (module.getState() && MinecraftAccess.INSTANCE.world() != null) {
                result &= module.onPacket(packet, side);
            }
        }
        return result;
    }
}

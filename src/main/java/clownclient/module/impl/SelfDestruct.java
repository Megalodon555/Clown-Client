package clownclient.module.impl;

import clownclient.ClownClient;
import clownclient.manager.ModuleManager;
import clownclient.module.Module;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraftforge.common.MinecraftForge;

import java.util.ArrayList;

/**
 * Port of XdajFJAJZ (SelfDestruct): disables every module, clears the module list,
 * closes the ClickGUI and stops the core handler. Faithful quirk: it also blanks module names
 * (original called setName("") on enabled modules). Our extra fix vs original: the ClientCore
 * handler is unregistered and flagged destroyed, and the packet handler is removed from Netty.
 */
public class SelfDestruct extends Module {
    public SelfDestruct() {
        super("SelfDestruct", 0, Category.PLAYER);
    }

    @Override
    public void onEnable() {
        EntityPlayerSP p = mc.player;
        if (p != null) {
            if (ClownClient.getGui() != null && mc.currentScreen == ClownClient.getGui()) {
                mc.displayGuiScreen(null);
            }
            for (Module m : new ArrayList<>(ModuleManager.getModules())) {
                if (m != null && m.getState()) {
                    m.setName("");
                    m.setState(false);
                }
            }
            ModuleManager.getModules().clear();
            if (ClownClient.eventsHandler != null) {
                ClownClient.eventsHandler.destroyed = true;
                MinecraftForge.EVENT_BUS.unregister(ClownClient.eventsHandler);
                net.minecraftforge.fml.common.FMLCommonHandler.instance().bus().unregister(ClownClient.eventsHandler);
            }
            ClownClient.removePacketHandler();
        }
    }
}

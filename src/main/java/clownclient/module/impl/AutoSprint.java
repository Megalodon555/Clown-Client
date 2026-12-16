package clownclient.module.impl;

import clownclient.core.MinecraftAccess;
import clownclient.module.Module;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Port of KAFKkafjaKDA (AutoSprint): sprint whenever moving forward. */
public class AutoSprint extends Module {
    public AutoSprint() {
        super("AutoSprint", 0, Category.MOVEMENT);
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (mc.currentScreen != null) return;
        EntityPlayerSP p = MinecraftAccess.INSTANCE.player();
        if (p == null || mc.world == null) return;
        if (mc.gameSettings.keyBindForward.isKeyDown()) {
            p.setSprinting(true);
        }
    }
}

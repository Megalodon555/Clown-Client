package clownclient.module.impl;

import clownclient.core.MinecraftAccess;
import clownclient.module.Module;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Port of AdfJfJdk (BoatFly): accelerates whatever entity the player rides. */
public class BoatFly extends Module {
    public BoatFly() {
        super("BoatFly", 0, Category.MOVEMENT);
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        EntityPlayerSP p = MinecraftAccess.INSTANCE.player();
        if (p == null || MinecraftAccess.INSTANCE.world() == null) { setState(false); return; }
        Entity riding = p.getRidingEntity();
        if (riding == null || mc.currentScreen != null) return;
        riding.motionX *= 1.002f;
        riding.motionZ *= 1.002f;
        riding.motionY *= 0.5;
        if (mc.gameSettings.keyBindJump.isKeyDown()) riding.motionY += 0.1f;
    }
}

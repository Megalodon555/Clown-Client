package clownclient.module.impl;

import clownclient.core.MinecraftAccess;
import clownclient.module.Module;
import clownclient.setting.ModeSetting;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Port of AfkFAKjd (ElytraFly): modes Motion / Position / Speed+, only while actually elytra-flying. */
public class ElytraFly extends Module {
    private final ModeSetting mode = new ModeSetting("Mode",
            new String[]{"Motion", "Position", "Speed+"}, "Motion");

    public ElytraFly() {
        super("ElytraFly", 0, Category.MOVEMENT);
        addMode(mode);
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        EntityPlayerSP p = MinecraftAccess.INSTANCE.player();
        if (p == null || MinecraftAccess.INSTANCE.world() == null) { setState(false); return; }
        if (!p.isElytraFlying()) return;
        boolean jump = mc.gameSettings.keyBindJump.isKeyDown();
        switch (mode.getIndex()) {
            case 0: p.motionY = jump ? 0.2f : -0.1f; break;
            case 1: if (jump) p.setPosition(p.posX, p.posY + 1.0, p.posZ); break;
            case 2: p.motionX *= 1.03f; p.motionY = -0.05f; p.motionZ *= 1.03f; break;
        }
    }
}

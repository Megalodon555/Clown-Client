package clownclient.module.impl;

import clownclient.core.MinecraftAccess;
import clownclient.module.Module;
import clownclient.setting.ModeSetting;
import clownclient.util.GameTimerUtil;
import clownclient.util.TimerUtil;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Port of fl (Fly). NOTE: in the original this class exists but is NEVER registered in ModuleManager
 *  (dead code). Faithful port keeps it unregistered. Fixes: removed the System.out.println spam in CubeCraft#2. */
public class Fly extends Module {
    private final ModeSetting mode = new ModeSetting("Mode",
            new String[]{"CubeCraft#1", "CubeCraft#2"}, "CubeCraft");
    private final TimerUtil timer = new TimerUtil();

    public Fly() {
        super("Fly", 0, Category.MOVEMENT);
        addMode(mode);
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        EntityPlayerSP p = MinecraftAccess.INSTANCE.player();
        if (p == null || MinecraftAccess.INSTANCE.world() == null) return;
        int idx = mode.getIndex();
        if (idx == 0) {
            if (timer.hasReached(150)) {
                double rad = Math.toRadians(p.rotationYaw);
                p.setPosition(p.posX - Math.sin(rad) * 2.2, p.posY - 1.0E-10, p.posZ + Math.cos(rad) * 2.2);
                GameTimerUtil.updateTimer(0.22f);
                p.motionY -= 0.25;
                timer.reset();
            }
        } else {
            if (p.onGround) {
                GameTimerUtil.updateTimer(1.0f);
                return;
            }
            p.stepHeight = 0.0f;
            double yOff = -5.0E-6;
            if (p.ticksExisted % 2 == 0) yOff = -3.05E-4;
            if (p.ticksExisted % 7 == 0) yOff = 0.01315;
            if (timer.hasReached(25)) {
                double rad = Math.toRadians(p.rotationYaw);
                p.setPosition(p.posX - Math.sin(rad) * 0.145, p.posY + yOff, p.posZ + Math.cos(rad) * 0.145);
                timer.reset();
            }
            GameTimerUtil.updateTimer(0.08f);
        }
    }

    @Override
    public void onDisable() { GameTimerUtil.updateTimer(1.0f); }
}

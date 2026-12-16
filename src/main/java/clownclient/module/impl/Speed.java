package clownclient.module.impl;

import clownclient.core.MinecraftAccess;
import clownclient.module.Module;
import clownclient.setting.ModeSetting;
import clownclient.util.GameTimerUtil;
import clownclient.util.TimerUtil;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Port of cv (Speed). Modes CubeCraft#1-3 + Nexus preserved, incl. original quirks:
 *  - CubeCraft#2: collided/not-collided branches were identical in the original (kept).
 *  - Nexus: timer thresholds 250/500/750ms; speed value is reassigned AFTER use within the same tick (kept, noted). */
public class Speed extends Module {
    private final ModeSetting mode = new ModeSetting("Mode",
            new String[]{"CubeCraft#1", "CubeCraft#2", "CubeCraft#3", "Nexus"}, "CubeCraft");
    private final TimerUtil timer = new TimerUtil();
    private double nexusSpeed = 0.49;

    public Speed() {
        super("Speed", 0, Category.MOVEMENT);
        addMode(mode);
    }

    private boolean moving() {
        return mc.gameSettings.keyBindForward.isKeyDown() || mc.gameSettings.keyBindBack.isKeyDown()
                || mc.gameSettings.keyBindLeft.isKeyDown() || mc.gameSettings.keyBindRight.isKeyDown();
    }

    private void setMotion(EntityPlayerSP p, double speed) {
        float forward = p.movementInput.moveForward;
        float strafe = p.movementInput.moveStrafe;
        float yaw = p.rotationYaw;
        if (forward == 0 && strafe == 0) {
            p.motionX = 0;
            p.motionZ = 0;
            return;
        }
        if (forward != 0) {
            if (strafe > 0) yaw += (forward > 0 ? -45 : 45);
            else if (strafe < 0) yaw += (forward > 0 ? 45 : -45);
            strafe = 0;
            forward = forward > 0 ? 1 : -1;
        }
        double rad = Math.toRadians(yaw + 90);
        p.motionX = forward * speed * Math.cos(rad) + strafe * speed * Math.sin(rad);
        p.motionZ = forward * speed * Math.sin(rad) - strafe * speed * Math.cos(rad);
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        EntityPlayerSP p = MinecraftAccess.INSTANCE.player();
        if (p == null || MinecraftAccess.INSTANCE.world() == null) return;
        if (!moving()) return;
        int idx = mode.getIndex();

        if (p.onGround) {
            p.setSprinting(true);
            setMotion(p, 0.49);
            p.onGround = true;
            if (idx == 0) {
                p.motionY = p.collidedHorizontally ? 0.20140013098716736 : 0.4014001190662384;
            } else if (idx == 1) {
                p.motionY = 0.4014001190662384; // original: both collided branches identical
            } else if (idx == 2) {
                p.motionY = 0.4014001190662384;
            } else if (idx == 3) {
                setMotion(p, nexusSpeed);
                p.motionY = 0.4014001190662384;
            }
        } else if (idx == 2) {
            p.motionY = -0.5; // CubeCraft#3 airborne behaviour of the original
        }

        if (idx == 3) { // Nexus timing
            if (timer.hasReached(250)) { GameTimerUtil.updateTimer(1.15f); nexusSpeed = 0.59 + Math.random() * 0.10; }
            if (timer.hasReached(500)) { GameTimerUtil.updateTimer(0.95f); nexusSpeed = 0.79; }
            if (timer.hasReached(750)) { GameTimerUtil.updateTimer(1.0f); nexusSpeed = 0.49; timer.reset(); }
        }
    }

    @Override
    public void onDisable() {
        if (mode.getIndex() == 3) GameTimerUtil.updateTimer(1.0f);
    }
}

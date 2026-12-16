package clownclient.module.impl;

import clownclient.core.MinecraftAccess;
import clownclient.module.Module;
import clownclient.setting.ModeSetting;
import clownclient.util.TimerUtil;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Port of ADAFAZ (AntiAfk). Modes JetMine (spin) / SunRise (random rotation + key pulses).
 * Fixes: timers are instance fields reset on enable (original used shared statics, never reset);
 * onDisable now releases the forward/jump keys (original could leave them stuck pressed).
 */
public class AntiAfk extends Module {
    private final ModeSetting mode = new ModeSetting("Mode", new String[]{"JetMine", "SunRise"}, "JetMine");
    private final TimerUtil rotationTimer = new TimerUtil();
    private final TimerUtil forwardTimer = new TimerUtil();
    private final TimerUtil jumpTimer = new TimerUtil();

    public AntiAfk() {
        super("AntiAfk", 0, Category.PLAYER);
        addMode(mode);
    }

    @Override
    public void onEnable() {
        rotationTimer.reset(); forwardTimer.reset(); jumpTimer.reset();
    }

    @Override
    public void onDisable() {
        KeyBinding.setKeyBindState(mc.gameSettings.keyBindForward.getKeyCode(), false);
        KeyBinding.setKeyBindState(mc.gameSettings.keyBindJump.getKeyCode(), false);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        EntityPlayerSP p = MinecraftAccess.INSTANCE.player();
        if (p == null || MinecraftAccess.INSTANCE.world() == null) return;

        if (mode.getIndex() == 0) { // JetMine
            p.rotationYaw += 33.3f;
        } else { // SunRise
            if (rotationTimer.hasReached(255.8f)) {
                p.rotationYaw += (-5 + (int) (Math.random() * 5));
                p.rotationPitch += (-5 + (int) (Math.random() * 5));
                rotationTimer.reset();
            } else if (rotationTimer.hasReached(250)) {
                p.rotationYaw -= (-5 + (int) (Math.random() * 5));
                p.rotationPitch -= (-5 + (int) (Math.random() * 5));
            }
            if (forwardTimer.hasReached(200)) {
                KeyBinding.setKeyBindState(mc.gameSettings.keyBindForward.getKeyCode(), true);
                forwardTimer.reset();
            } else {
                KeyBinding.setKeyBindState(mc.gameSettings.keyBindForward.getKeyCode(), false);
            }
            if (jumpTimer.hasReached(300)) {
                KeyBinding.setKeyBindState(mc.gameSettings.keyBindJump.getKeyCode(), true);
                jumpTimer.reset();
            } else {
                KeyBinding.setKeyBindState(mc.gameSettings.keyBindJump.getKeyCode(), false);
            }
        }
    }
}

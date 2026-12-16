package clownclient.module.impl;

import clownclient.core.MinecraftAccess;
import clownclient.module.Module;
import clownclient.setting.NumberSetting;
import clownclient.util.GameTimerUtil;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Port of tm (Timer): Speed 1.0 (step 0.1, 0.1..5.0). Note: fights Speed-Nexus/Fly over the same timer if combined. */
public class TimerModule extends Module {
    private final NumberSetting speed = new NumberSetting("Speed", 1.0, 0.1, 0.1, 5.0);

    public TimerModule() {
        super("Timer", 0, Category.MOVEMENT);
        addValue(speed);
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (MinecraftAccess.INSTANCE.player() != null && mc.world != null) {
            GameTimerUtil.updateTimer((float) speed.getValue());
        }
    }

    @Override
    public void onDisable() { GameTimerUtil.updateTimer(1.0f); }
}

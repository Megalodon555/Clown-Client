package clownclient.module.impl;

import clownclient.module.Module;
import clownclient.util.GameTimerUtil;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Port of ba (FastPlace): rightClickDelayTimer := 0 every tick. */
public class FastPlace extends Module {
    public FastPlace() {
        super("FastPlace", 0, Category.PLAYER);
    }

    @SubscribeEvent
    public void onTick(TickEvent.RenderTickEvent event) {
        GameTimerUtil.rightClick(0);
    }
}

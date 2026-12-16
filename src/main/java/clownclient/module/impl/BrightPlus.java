package clownclient.module.impl;

import clownclient.module.Module;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Port of FjFAKfz (Bright+): gamma = 1000 while enabled, restored on disable.
 *  Fix: if re-enabled while gamma is already 1000, the original saved 1000 as the "original" and
 *  never restored properly - we only save when gamma < 999. */
public class BrightPlus extends Module {
    private float startGamma = 1.0f;

    public BrightPlus() {
        super("Bright+", 0, Category.RENDER);
    }

    @Override
    public void onEnable() {
        float g = mc.gameSettings.gammaSetting;
        if (g < 999.0f) startGamma = g;
    }

    @Override
    public void onDisable() { mc.gameSettings.gammaSetting = startGamma; }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        mc.gameSettings.gammaSetting = 1000.0f;
    }
}

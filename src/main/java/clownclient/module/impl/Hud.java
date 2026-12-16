package clownclient.module.impl;

import clownclient.core.MinecraftAccess;
import clownclient.module.Module;
import clownclient.setting.BooleanSetting;
import clownclient.setting.NumberSetting;
import clownclient.util.ColorUtil;
import net.minecraft.client.gui.Gui;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.awt.Color;

/** Port of FAGAZRFfaA (Hud). Fix: rainbow colour is sampled ONCE per frame (original sampled it
 *  2-3x per string, so R/G/B channels of one label had different hues). */
public class Hud extends Module {
    private final BooleanSetting rainbow = new BooleanSetting("Rainbow", true);
    private final NumberSetting red = new NumberSetting("Red", 255, 1, 1, 255);
    private final NumberSetting green = new NumberSetting("Green", 255, 1, 1, 255);
    private final NumberSetting blue = new NumberSetting("Blue", 255, 1, 1, 255);

    public Hud() {
        super("Hud", 0, Category.RENDER);
        addBoolean(rainbow);
        addValue(red); addValue(green); addValue(blue);
    }

    private void drawString(String s, int x, int y, int color) {
        Gui.drawRect(0, y - 2, mc.fontRenderer.getStringWidth(s) + 4, y + mc.fontRenderer.FONT_HEIGHT, 0x78000000);
        mc.fontRenderer.drawStringWithShadow(s, x, y, color);
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Text event) {
        if (MinecraftAccess.INSTANCE.player() == null || MinecraftAccess.INSTANCE.world() == null) return;
        Color frameColor = rainbow.getState() ? ColorUtil.rainbow()
                : new Color((int) red.getValue(), (int) green.getValue(), (int) blue.getValue());
        int color = frameColor.getRGB();
        drawString("ClownClient", 1, 1, color);
        int y = 10;
        for (Module m : clownclient.manager.ModuleManager.getModules()) {
            if (m != null && m.getState() && m != this) {
                drawString(m.getName(), 1, y, color);
                y += 10;
            }
        }
    }
}

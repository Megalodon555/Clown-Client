package clownclient.module.impl;

import clownclient.core.MinecraftAccess;
import clownclient.module.Module;
import clownclient.setting.BooleanSetting;
import clownclient.setting.ModeSetting;
import clownclient.setting.NumberSetting;
import clownclient.util.ColorUtil;
import clownclient.util.GlRenderUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.awt.Color;

/**
 * Port of FJKAFjaKDFJ (ESP), modes Box / Cylinder#1-4.
 * In the original all Cylinder modes called the same GLU-cylinder helper (with buggy axes);
 * here each mode is a visibly distinct cylinder (wireframe/filled, different radii).
 */
public class ESP extends Module {
    private final BooleanSetting rainbow = new BooleanSetting("Rainbow", false);
    private final ModeSetting mode = new ModeSetting("Mode",
            new String[]{"Box", "Cylinder#1", "Cylinder#2", "Cylinder#3", "Cylinder#4"}, "Box");
    private final NumberSetting red = new NumberSetting("Red", 255, 1, 1, 255);
    private final NumberSetting green = new NumberSetting("Green", 255, 1, 1, 255);
    private final NumberSetting blue = new NumberSetting("Blue", 255, 1, 1, 255);
    private final NumberSetting opacity = new NumberSetting("Opacity", 255, 1, 1, 255);

    public ESP() {
        super("ESP", 0, Category.RENDER);
        addBoolean(rainbow);
        addMode(mode);
        addValue(red); addValue(green); addValue(blue); addValue(opacity);
    }

    @SubscribeEvent
    public void onRenderWorld(RenderWorldLastEvent event) {
        if (mc.world == null || mc.player == null) return;
        Color color = rainbow.getState()
                ? new Color(ColorUtil.rainbow().getRed(), ColorUtil.rainbow().getGreen(), ColorUtil.rainbow().getBlue(),
                        (int) opacity.getValue())
                : new Color((int) red.getValue(), (int) green.getValue(), (int) blue.getValue(), (int) opacity.getValue());
        for (EntityPlayer p : mc.world.playerEntities) {
            if (p == mc.player || p == null) continue;
            if (mode.getIndex() != 0 && !p.isEntityAlive()) continue; // original Box mode had no alive check; cylinders did
            if (mode.getIndex() == 0) {
                GlRenderUtil.entityESPBox(p, color);
            } else {
                GlRenderUtil.cylinderESP(p, color, mode.getIndex());
            }
        }
    }
}

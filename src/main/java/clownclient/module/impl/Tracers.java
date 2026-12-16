package clownclient.module.impl;

import clownclient.core.MinecraftAccess;
import clownclient.module.Module;
import clownclient.setting.BooleanSetting;
import clownclient.setting.NumberSetting;
import clownclient.util.ColorUtil;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

/** Port of ZhdfahF (Tracers): lines from the crosshair to other players' centres.
 *  Deviations from the original (user-requested): perspective is no longer forced to
 *  first-person, and the line origin is the camera (0,0,0 in viewer space) instead of the
 *  original eyePos+lookVec reconstruction, so lines truly start at the crosshair. */
public class Tracers extends Module {
    private final BooleanSetting rainbow = new BooleanSetting("Rainbow", false);
    private final NumberSetting red = new NumberSetting("Red", 255, 1, 1, 255);
    private final NumberSetting green = new NumberSetting("Green", 255, 1, 1, 255);
    private final NumberSetting blue = new NumberSetting("Blue", 255, 1, 1, 255);
    private final NumberSetting opacity = new NumberSetting("Opacity", 255, 1, 1, 255);
    public Tracers() {
        super("Tracers", 0, Category.RENDER);
        addBoolean(rainbow);
        addValue(red); addValue(green); addValue(blue); addValue(opacity);
    }

    // NOTE: perspective is NOT forced any more. The original forced first-person every frame;
    // that made F5 useless while Tracers was on - and lines still started at the wrong place.
    // In RenderWorldLast the camera sits at the origin of the translated view space, so drawing
    // from (0,0,0) to the viewer-relative target starts every line exactly at the crosshair in
    // ANY perspective (first-person eye = camera; third-person the ray starts at the camera).

    @SubscribeEvent
    public void onRenderWorld(RenderWorldLastEvent event) {
        EntityPlayerSP player = MinecraftAccess.INSTANCE.player();
        if (player == null || mc.world == null) return;

        float partial = event.getPartialTicks();
        Vec3d origin = new Vec3d(0, 0, 0); // camera / crosshair in viewer-relative space

        GlStateManager.enableBlend();
        OpenGlHelper.glBlendFunc(770, 771, 1, 0);
        org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_LINE_SMOOTH);
        GL11.glLineWidth(2.0f);
        GlStateManager.disableTexture2D();
        GlStateManager.disableDepth();

        int r, g, b;
        if (rainbow.getState()) {
            java.awt.Color c = ColorUtil.rainbow();
            r = c.getRed(); g = c.getGreen(); b = c.getBlue();
        } else {
            r = (int) red.getValue(); g = (int) green.getValue(); b = (int) blue.getValue();
        }
        float a = (int) opacity.getValue() / 255f;

        Tessellator tess = Tessellator.getInstance();
        net.minecraft.client.renderer.BufferBuilder buf = tess.getBuffer();
        buf.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION_COLOR);
        for (EntityPlayer p : mc.world.playerEntities) {
            if (p == player) continue;
            double tx = p.lastTickPosX + (p.posX - p.lastTickPosX) * partial - mc.getRenderManager().viewerPosX;
            double ty = p.lastTickPosY + (p.posY - p.lastTickPosY) * partial - mc.getRenderManager().viewerPosY + p.getEyeHeight() * 0.5;
            double tz = p.lastTickPosZ + (p.posZ - p.lastTickPosZ) * partial - mc.getRenderManager().viewerPosZ;
            buf.pos(origin.x, origin.y, origin.z).color(r, g, b, a).endVertex();
            buf.pos(tx, ty, tz).color(r, g, b, a).endVertex();
        }
        tess.draw();

        GlStateManager.enableDepth();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_LINE_SMOOTH);
    }
}

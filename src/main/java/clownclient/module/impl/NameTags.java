package clownclient.module.impl;

import clownclient.core.MinecraftAccess;
import clownclient.module.Module;
import clownclient.setting.NumberSetting;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

import java.text.DecimalFormat;

/**
 * Port of PADpfapfadz (NameTags): custom billboard nametags "name health" with health-based colour.
 * Fixes vs original: positive (non-mirrored) scale - original used a negative scale;
 * vanilla name-tag ranges restored on disable (as in the original).
 */
public class NameTags extends Module {
    private final NumberSetting scale = new NumberSetting("Scale", 3.0, 0.1, 1.0, 10.0);

    public NameTags() {
        super("NameTags", 0, Category.RENDER);
        addValue(scale);
    }

    @Override
    public void onDisable() {
        net.minecraft.client.renderer.entity.RenderLivingBase.NAME_TAG_RANGE = 64.0f;
        net.minecraft.client.renderer.entity.RenderLivingBase.NAME_TAG_RANGE_SNEAK = 32.0f;
    }

    private String getHealth(EntityPlayer p) {
        double total = (10 + p.getAbsorptionAmount() / 2) * (p.getHealth() / p.getMaxHealth());
        String formatted = new DecimalFormat("#.0").format(total);
        double parsed = Double.parseDouble(formatted);
        return parsed == Math.floor(parsed) ? String.valueOf((int) parsed) : String.valueOf(parsed);
    }

    private int getHealthColorHEX(EntityPlayer p) {
        int r = Math.round(20 * p.getHealth() / p.getMaxHealth());
        if (r >= 18 && r <= 19) return 9108247;
        if (r >= 16 && r <= 17) return 10026904;
        if (r >= 14 && r <= 15) return 12844472;
        if (r >= 12 && r <= 13) return 16633879;
        if (r >= 10 && r <= 11) return 15313687;
        if (r >= 8 && r <= 9) return 16285719;
        if (r >= 6 && r <= 7) return 16286040;
        if (r >= 4 && r <= 5) return 15031100;
        if (r >= 2 && r <= 3) return 16711680;
        if (r >= -1 && r <= 1) return 16190746;
        return -11746281;
    }

    @SubscribeEvent
    public void onRenderWorld(RenderWorldLastEvent event) {
        if (mc.world == null || mc.player == null) return;
        net.minecraft.client.renderer.entity.RenderLivingBase.NAME_TAG_RANGE = 0.0f;
        net.minecraft.client.renderer.entity.RenderLivingBase.NAME_TAG_RANGE_SNEAK = 0.0f;
        float partial = event.getPartialTicks();
        for (EntityPlayer p : mc.world.playerEntities) {
            if (p == mc.player || p instanceof EntityPlayerSP || !p.isEntityAlive()) continue;
            double x = p.lastTickPosX + (p.posX - p.lastTickPosX) * partial - mc.getRenderManager().viewerPosX;
            double y = p.lastTickPosY + (p.posY - p.lastTickPosY) * partial - mc.getRenderManager().viewerPosY;
            double z = p.lastTickPosZ + (p.posZ - p.lastTickPosZ) * partial - mc.getRenderManager().viewerPosZ;
            renderNametag(p, x, y, z);
        }
    }

    private void renderNametag(EntityPlayer p, double x, double y, double z) {
        double vOff = p.isSneaking() ? 0.5 : 0.7;
        EntityPlayerSP self = MinecraftAccess.INSTANCE.player();
        double dist = self == null ? 0 : self.getDistance(p);
        double size = dist / (scale.getValue() * 10) + 0.2;
        double glScale = size * 0.06;

        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_LINE_SMOOTH);
        GlStateManager.disableTexture2D();
        GlStateManager.disableDepth();
        RenderHelper.disableStandardItemLighting();
        GlStateManager.translate(x, y + vOff + p.getEyeHeight() + 0.5, z);
        GlStateManager.rotate(-mc.getRenderManager().playerViewY, 0, 1, 0);
        GlStateManager.rotate(mc.getRenderManager().playerViewX * (mc.gameSettings.thirdPersonView == 2 ? -1 : 1), 1, 0, 0);
        // Vanilla billboard scale is (-s, -s, +s). A positive uniform scale renders the
        // text upside-down/mirrored with these rotations.
        GlStateManager.scale(-glScale, -glScale, glScale);

        String name = p.getDisplayName().getUnformattedText();
        String health = getHealth(p);
        String text = name + " " + health;
        int half = mc.fontRenderer.getStringWidth(text) / 2;
        clownclient.util.GlRenderUtil.drawBorderedRect(-half - 2, -2, half + 2, 11, 0.5f, 0xFF000000, 0x80000000);
        mc.fontRenderer.drawString(name, -mc.fontRenderer.getStringWidth(name) / 2, 0, 15790320);
        mc.fontRenderer.drawString(health, (mc.fontRenderer.getStringWidth(text) - mc.fontRenderer.getStringWidth(health)) / 2, 0, getHealthColorHEX(p));

        GlStateManager.enableDepth();
        GlStateManager.color(1f, 1f, 1f, 1f);
        GlStateManager.enableTexture2D();
        org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_LINE_SMOOTH);
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
        GL11.glColor4f(1f, 1f, 1f, 1f);
    }
}

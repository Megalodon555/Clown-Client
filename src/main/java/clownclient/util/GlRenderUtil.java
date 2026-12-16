package clownclient.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.opengl.GL11;

import java.awt.Color;

/**
 * Merged port of UVZjajfs (entityESPBox / cylinderEsp simplified to outline boxes),
 * xc (blockEsp/blockEsp2) and bordered-rect helpers.
 * Original signature kept: blockEsp / blockEsp2(BlockPos, Color, zSize, xSize).
 */
public final class GlRenderUtil {
    private GlRenderUtil() {}

    private static void setup(Color color, float alpha) {
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.disableDepth();
        GlStateManager.depthMask(false);
        GlStateManager.color(color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f, alpha);
    }

    private static void teardown() {
        GlStateManager.depthMask(true);
        GlStateManager.enableDepth();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }

    /** Outline box around an entity (original: AABB expanded -0.05/+0.1, interpolated). */
    public static void entityESPBox(Entity entity, Color color) {
        Minecraft mc = Minecraft.getMinecraft();
        double x = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * mc.getRenderPartialTicks()
                - mc.getRenderManager().viewerPosX;
        double y = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * mc.getRenderPartialTicks()
                - mc.getRenderManager().viewerPosY;
        double z = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * mc.getRenderPartialTicks()
                - mc.getRenderManager().viewerPosZ;
        AxisAlignedBB bb = entity.getEntityBoundingBox();
        // Viewer-relative box = interpolated position + (current box min/max offset from entity pos).
        // (Previous formula subtracted the full box size again, putting the box under the player.)
        AxisAlignedBB rel = new AxisAlignedBB(
                x + (bb.minX - entity.posX) - 0.05, y + (bb.minY - entity.posY), z + (bb.minZ - entity.posZ) - 0.05,
                x + (bb.maxX - entity.posX) + 0.05, y + (bb.maxY - entity.posY) + 0.1, z + (bb.maxZ - entity.posZ) + 0.05);
        setup(color, color.getAlpha() / 255f);
        GL11.glLineWidth(2.0f);
        drawOutline(rel, color);
        teardown();
    }

    /** Cylinder ESP around an entity. Modes are visibly distinct:
     *  1 = wireframe r=0.35, 2 = filled r=0.35, 3 = filled+outline r=0.5, 4 = wireframe r=0.65. */
    public static void cylinderESP(Entity entity, Color color, int mode) {
        Minecraft mc = Minecraft.getMinecraft();
        double x = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * mc.getRenderPartialTicks()
                - mc.getRenderManager().viewerPosX;
        double y = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * mc.getRenderPartialTicks()
                - mc.getRenderManager().viewerPosY;
        double z = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * mc.getRenderPartialTicks()
                - mc.getRenderManager().viewerPosZ;
        double radius = (mode == 3 || mode == 4) ? 0.5 : 0.35;
        if (mode == 4) radius = 0.65;
        double height = entity.height;
        float alpha = color.getAlpha() / 255f;
        setup(color, alpha);
        int segments = 24;
        boolean filled = (mode == 2 || mode == 3);
        boolean outline = (mode == 1 || mode == 3 || mode == 4);
        if (filled) {
            GL11.glBegin(GL11.GL_QUADS);
            for (int i = 0; i < segments; i++) {
                double a1 = 2 * Math.PI * i / segments, a2 = 2 * Math.PI * (i + 1) / segments;
                double x1 = x + Math.cos(a1) * radius, z1 = z + Math.sin(a1) * radius;
                double x2 = x + Math.cos(a2) * radius, z2 = z + Math.sin(a2) * radius;
                GL11.glVertex3d(x1, y, z1); GL11.glVertex3d(x2, y, z2);
                GL11.glVertex3d(x2, y + height, z2); GL11.glVertex3d(x1, y + height, z1);
            }
            GL11.glEnd();
        }
        if (outline) {
            GL11.glLineWidth(2.0f);
            GL11.glBegin(GL11.GL_LINES);
            for (int i = 0; i < segments; i++) {
                double a1 = 2 * Math.PI * i / segments, a2 = 2 * Math.PI * (i + 1) / segments;
                double x1 = x + Math.cos(a1) * radius, z1 = z + Math.sin(a1) * radius;
                double x2 = x + Math.cos(a2) * radius, z2 = z + Math.sin(a2) * radius;
                GL11.glVertex3d(x1, y, z1); GL11.glVertex3d(x1, y + height, z1); // verticals
                GL11.glVertex3d(x1, y, z1); GL11.glVertex3d(x2, y, z2);          // bottom ring
                GL11.glVertex3d(x1, y + height, z1); GL11.glVertex3d(x2, y + height, z2); // top ring
            }
            GL11.glEnd();
        }
        teardown();
    }

    public static void drawColorBox(AxisAlignedBB bb, Color color, float alphaFill) {
        setup(color, alphaFill);
        // filled box via selection outline of the (already relative) box bounds is replaced by lines only;
        // fill approximation: draw outline.
        GL11.glLineWidth(2.0f);
        drawOutline(bb, color);
        teardown();
    }

    /** Filled translucent block box, no outline (original blockEsp quirk: transparent color box, no outline). */
    public static void blockEsp(BlockPos pos, Color color, double zSize, double xSize) {
        drawBlockBox(pos, color, zSize, xSize, 0.25f, false);
    }

    /** Same as blockEsp plus a black outline (original blockEsp2). */
    public static void blockEsp2(BlockPos pos, Color color, double zSize, double xSize) {
        drawBlockBox(pos, color, zSize, xSize, 0.25f, true);
    }

    private static void drawBlockBox(BlockPos pos, Color color, double zSize, double xSize, float alpha, boolean outline) {
        Minecraft mc = Minecraft.getMinecraft();
        double x = pos.getX() - mc.getRenderManager().viewerPosX;
        double y = pos.getY() - mc.getRenderManager().viewerPosY;
        double z = pos.getZ() - mc.getRenderManager().viewerPosZ;
        AxisAlignedBB bb = new AxisAlignedBB(x, y, z, x + xSize, y + 1.0, z + zSize);
        // filled box
        setup(color, alpha);
        GL11.glBegin(GL11.GL_QUADS);
        drawBoxQuads(bb);
        GL11.glEnd();
        if (outline) {
            GL11.glLineWidth(2.0f);
            drawOutline(bb, color);
        }
        teardown();
    }

    private static void drawBoxQuads(AxisAlignedBB b) {
        // bottom + top faces (enough for ESP fill readback)
        GL11.glVertex3d(b.minX, b.minY, b.minZ); GL11.glVertex3d(b.maxX, b.minY, b.minZ);
        GL11.glVertex3d(b.maxX, b.minY, b.maxZ); GL11.glVertex3d(b.minX, b.minY, b.maxZ);
        GL11.glVertex3d(b.minX, b.maxY, b.minZ); GL11.glVertex3d(b.minX, b.maxY, b.maxZ);
        GL11.glVertex3d(b.maxX, b.maxY, b.maxZ); GL11.glVertex3d(b.maxX, b.maxY, b.minZ);
        GL11.glVertex3d(b.minX, b.minY, b.minZ); GL11.glVertex3d(b.minX, b.maxY, b.minZ);
        GL11.glVertex3d(b.maxX, b.maxY, b.minZ); GL11.glVertex3d(b.maxX, b.minY, b.minZ);
        GL11.glVertex3d(b.maxX, b.minY, b.maxZ); GL11.glVertex3d(b.maxX, b.maxY, b.maxZ);
        GL11.glVertex3d(b.minX, b.maxY, b.maxZ); GL11.glVertex3d(b.minX, b.minY, b.maxZ);
        GL11.glVertex3d(b.minX, b.minY, b.maxZ); GL11.glVertex3d(b.maxX, b.minY, b.maxZ);
        GL11.glVertex3d(b.maxX, b.maxY, b.maxZ); GL11.glVertex3d(b.minX, b.maxY, b.maxZ);
    }


    private static void drawOutline(AxisAlignedBB bb, Color color) {
        RenderGlobal.drawSelectionBoundingBox(bb,
                color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f, color.getAlpha() / 255f);
    }

    public static void drawBorderedRect(double x1, double y1, double x2, double y2, float lineWidth, int borderARGB, int fillARGB) {
        net.minecraft.client.gui.Gui.drawRect((int) x1, (int) y1, (int) x2, (int) y2, fillARGB);
        GlStateManager.color(
                ((borderARGB >> 16) & 0xFF) / 255f, ((borderARGB >> 8) & 0xFF) / 255f,
                (borderARGB & 0xFF) / 255f, ((borderARGB >> 24) & 0xFF) / 255f);
        GL11.glLineWidth(lineWidth);
        GL11.glBegin(GL11.GL_LINE_LOOP);
        GL11.glVertex2d(x1, y1); GL11.glVertex2d(x2, y1);
        GL11.glVertex2d(x2, y2); GL11.glVertex2d(x1, y2);
        GL11.glEnd();
        GlStateManager.color(1f, 1f, 1f, 1f);
    }
}

package clownclient.module.impl;

import clownclient.core.MinecraftAccess;
import clownclient.module.Module;
import clownclient.setting.ModeSetting;
import clownclient.setting.NumberSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.RayTraceResult;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Port of PAPdpafpF (Hitbox). Fixes vs original:
 *  - The original had TWO near-duplicate MouseEvent handlers (+expand / -expand) that overwrote
 *    each other every click, and the Visible/NoVisible logic was inverted (currentExpand only
 *    updated in the mode where it was never used). Consolidated into one coherent handler:
 *    Visible = other players' boxes are expanded every tick; mouse retarget uses +expand in both modes.
 */
public class Hitbox extends Module {
    private final NumberSetting expand = new NumberSetting("Expand", 0.6, 0.1, 0.1, 1.0);
    private final ModeSetting mode = new ModeSetting("Mode", new String[]{"Visible", "NoVisible"}, "Visible");
    private double currentExpand = 0.0;

    public Hitbox() {
        super("Hitbox", 0, Category.COMBAT);
        addValue(expand);
        addMode(mode);
    }

    private void setBox(Entity e, float width) {
        // Original sets BOTH the width field (field_70130_N) and the bounding box.
        // Setting only the box is undone every tick by Entity.setPosition(), which
        // recomputes the box from the width field - that made expansion only "half work".
        e.width = width;
        float half = width / 2.0f;
        e.setEntityBoundingBox(new AxisAlignedBB(
                e.posX - half, e.posY, e.posZ - half,
                e.posX + half, e.posY + 1.8f, e.posZ + half));
    }

    @Override
    public void onDisable() {
        if (mc.player == null || mc.world == null) return;
        for (EntityPlayer p : mc.world.playerEntities) {
            if (p != mc.player) setBox(p, 0.6f);
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.RenderTickEvent event) {
        if (mc.currentScreen != null || !ready()) return;
        if (mode.getIndex() == 0) {
            currentExpand = expand.getValue();
            for (EntityPlayer p : mc.world.playerEntities) {
                if (p != mc.player) setBox(p, 0.6f + (float) expand.getValue());
            }
        } else {
            double low = expand.getValue() - 0.1;
            currentExpand = low + Math.random() * 0.1;
        }
    }

    @SubscribeEvent
    public void onMouse(MouseEvent event) {
        if (!event.isButtonstate() || event.getButton() != 0) return;
        double dist = (Reach.state && Reach.getDistance() > 3.0) ? Reach.getDistance() : 3.0;
        Object[] target = clownclient.util.RayTraceUtil.getEntity(dist, currentExpand + 0.1, 0.0f);
        if (target != null && target[0] instanceof Entity) {
            mc.objectMouseOver = new RayTraceResult((Entity) target[0]);
            mc.pointedEntity = (Entity) target[0];
        }
    }
}

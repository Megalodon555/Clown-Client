package clownclient.module.impl;

import clownclient.core.MinecraftAccess;
import clownclient.module.Module;
import clownclient.setting.BooleanSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.play.client.CPacketUseEntity;
import net.minecraft.util.EnumHand;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Port of ZfjaksKZ (TriggerBot). Fixes: dropped the never-initialised 'crit' field;
 *  animals are no longer included (original OR-condition included them, likely inverted intent). */
public class TriggerBot extends Module {
    private final BooleanSetting disableOnDeath = new BooleanSetting("Disable on death", true);

    public TriggerBot() {
        super("TriggerBot", 0, Category.COMBAT);
        addBoolean(disableOnDeath);
    }

    private boolean attackable(Entity e) {
        return e instanceof EntityPlayer || e instanceof IMob;
    }

    private void attack(Entity e) {
        MinecraftAccess.INSTANCE.sendPacket(new CPacketUseEntity(e));
        mc.player.swingArm(EnumHand.MAIN_HAND);
        mc.player.resetCooldown();
    }

    private Entity getPointedEntity() {
        Entity e = mc.pointedEntity;
        if (e instanceof EntityLivingBase && attackable(e)) return e;
        return null;
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (mc.world == null || mc.player == null) return;
        try {
            Entity pointed = getPointedEntity();
            boolean cooldownReady = mc.player.getCooledAttackStrength(0.0f) >= 1.0f;
            if (pointed != null && cooldownReady && mc.objectMouseOver != null && mc.objectMouseOver.typeOfHit != null) {
                attack(pointed);
            } else if (Reach.state && cooldownReady && mc.objectMouseOver != null && mc.objectMouseOver.typeOfHit != null) {
                Object[] arr = Reach.findTarget(mc.getRenderPartialTicks(), Reach.getDistance(), false);
                if (arr != null && arr[0] instanceof Entity && attackable((Entity) arr[0])) {
                    attack((Entity) arr[0]);
                }
            }
        } catch (Exception ignored) {}
        if (disableOnDeath.getState() && (mc.player.getHealth() <= 0 || mc.player.isDead)) {
            setState(false);
        }
    }
}

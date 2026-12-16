package clownclient.module.impl;

import clownclient.core.MinecraftAccess;
import clownclient.module.Module;
import clownclient.setting.NumberSetting;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityAmbientCreature;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntityGolem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.List;

/** Port of AOFAPjassjdJF (Reach). Static distance/state are consumed by Hitbox and TriggerBot, as in the original.
 *  The original target filter was garbled by obfuscation; implemented as a straight exclusion filter. */
public class Reach extends Module {
    public static final NumberSetting distanceSetting = new NumberSetting("Distance", 4.1, 0.1, 3.0, 6.0);
    public static boolean state = false;

    public Reach() {
        super("Reach", 0, Category.COMBAT);
        addValue(distanceSetting);
    }

    @Override public void onEnable() { state = true; }
    @Override public void onDisable() { state = false; }

    public static double getDistance() { return distanceSetting.getValue(); }

    @SubscribeEvent
    public void onMouse(MouseEvent event) {
        if (mc.currentScreen != null) return;
        if (!event.isButtonstate() || event.getButton() != 0) return;
        // NOTE: no objectMouseOver guard here (the original has none). A previous port added one
        // checking typeOfHit != null, but that is true even for MISS - it disabled Reach entirely.
        Object[] arr = findTarget(mc.getRenderPartialTicks(), distanceSetting.getValue(), false);
        if (arr == null) return;
        Entity target = (Entity) arr[0];
        if (target instanceof EntityPlayer && target != mc.player && !isExcluded(target)) {
            mc.objectMouseOver = new RayTraceResult(target, (Vec3d) arr[1]);
            mc.pointedEntity = target;
        }
    }

    public static boolean isExcluded(Entity e) {
        return e instanceof IMob || e instanceof EntityWaterMob || e instanceof EntityPigZombie
                || e instanceof EntityEnderman || e instanceof EntityAnimal || e instanceof EntityAmbientCreature
                || e instanceof EntityVillager || e instanceof EntityGolem || e instanceof EntityTameable;
    }

    /** Faithful copy of the original findTarget used by Reach/TriggerBot/Hitbox. */
    public static Object[] findTarget(float partialTicks, double maxDist, boolean flag) {
        EntityPlayerSP player = MinecraftAccess.INSTANCE.player();
        WorldClient world = MinecraftAccess.INSTANCE.world();
        if (player == null || world == null) return null;
        Vec3d eyePos = player.getPositionEyes(partialTicks);
        Vec3d look = player.getLook(partialTicks);
        Vec3d end = eyePos.addVector(look.x * maxDist, look.y * maxDist, look.z * maxDist);
        AxisAlignedBB searchBox = player.getEntityBoundingBox()
                .expand(look.x * maxDist, look.y * maxDist, look.z * maxDist)
                .expand(1.0, 1.0, 1.0);
        List<Entity> candidates = world.getEntitiesWithinAABBExcludingEntity(player, searchBox);
        Entity nearest = null;
        Vec3d nearestVec = null;
        double nearestDist = maxDist;
        for (Entity e : candidates) {
            if (flag && !e.isDead) continue;
            if (e == null) continue;
            AxisAlignedBB expanded = e.getEntityBoundingBox().expand(e.getEyeHeight(), e.getEyeHeight(), e.getEyeHeight());
            RayTraceResult hit = expanded.calculateIntercept(eyePos, end);
            if (hit == null) continue;
            double d = eyePos.distanceTo(hit.hitVec);
            if (d < nearestDist) { nearestDist = d; nearest = e; nearestVec = hit.hitVec; }
        }
        return nearest == null ? null : new Object[]{nearest, nearestVec};
    }
}

package clownclient.util;

import clownclient.core.MinecraftAccess;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;

import java.util.List;

/** Port of HhadanFH.getEntity: nearest entity hit by expanding candidate AABBs along the look ray. */
public final class RayTraceUtil {
    private RayTraceUtil() {}

    public static Object[] getEntity(double distance) {
        return getEntity(distance, 0.0, 0.0f);
    }

    public static Object[] getEntity(double distance, double expand, float partialTicks) {
        EntityPlayerSP player = MinecraftAccess.INSTANCE.player();
        WorldClient world = MinecraftAccess.INSTANCE.world();
        if (player == null || world == null) return null;

        Vec3d eyePos = player.getPositionEyes(partialTicks);
        Vec3d look = player.getLook(partialTicks);
        Vec3d end = eyePos.addVector(look.x * distance, look.y * distance, look.z * distance);

        AxisAlignedBB searchBox = player.getEntityBoundingBox()
                .expand(look.x * distance, look.y * distance, look.z * distance)
                .expand(1.0, 1.0, 1.0);
        List<Entity> candidates = world.getEntitiesWithinAABBExcludingEntity(player, searchBox);

        Entity nearest = null;
        Vec3d nearestVec = null;
        double nearestDist = distance;
        for (Entity e : candidates) {
            if (e == null || e.isDead) continue;
            AxisAlignedBB expanded = e.getEntityBoundingBox().expand(expand, expand, expand);
            RayTraceResult hit = expanded.calculateIntercept(eyePos, end);
            if (hit == null) continue;
            double d = eyePos.distanceTo(hit.hitVec);
            if (d < nearestDist) {
                nearestDist = d;
                nearest = e;
                nearestVec = hit.hitVec;
            }
        }
        if (nearest == null) return null;
        return new Object[]{nearest, nearestVec};
    }
}

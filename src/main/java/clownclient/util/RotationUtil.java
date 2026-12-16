package clownclient.util;

import clownclient.core.MinecraftAccess;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;

/** Minimal port of the rotation helpers from NBhasdY (faceEntity / getRotationsNeeded). */
public final class RotationUtil {
    private RotationUtil() {}

    public static float[] getRotationsNeeded(Entity target) {
        EntityPlayerSP p = MinecraftAccess.INSTANCE.player();
        if (p == null || target == null) return new float[]{0f, 0f};
        Vec3d eye = p.getPositionEyes(1.0f);
        Vec3d center = new Vec3d(
                target.posX, target.posY + target.getEyeHeight() * 0.5, target.posZ);
        return getRotationsNeeded(eye, center);
    }

    public static float[] getRotationsNeeded(Vec3d from, Vec3d to) {
        double dx = to.x - from.x;
        double dy = to.y - from.y;
        double dz = to.z - from.z;
        double distXZ = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0f;
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, distXZ));
        return new float[]{yaw, pitch};
    }

    public static void faceEntity(Entity target) {
        EntityPlayerSP p = MinecraftAccess.INSTANCE.player();
        if (p == null || target == null) return;
        float[] rot = getRotationsNeeded(target);
        p.rotationYaw = rot[0];
        p.rotationPitch = rot[1];
    }

    public static Vec3d getEyesPos() {
        EntityPlayerSP p = MinecraftAccess.INSTANCE.player();
        return p == null ? Vec3d.ZERO : p.getPositionEyes(1.0f);
    }
}

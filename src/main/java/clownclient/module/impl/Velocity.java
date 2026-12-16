package clownclient.module.impl;

import clownclient.core.MinecraftAccess;
import clownclient.core.PacketChannelHandler;
import clownclient.module.Module;
import clownclient.setting.NumberSetting;
import java.lang.reflect.Field;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.network.play.server.SPacketEntityVelocity;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Velocity. Original: ClientTick scaling when hurtTime == const (lost in CFR, presumed 10).
 * That check is unreliable at END phase (hurtTime already decremented), so the primary path
 * scales the incoming SPacketEntityVelocity knockback packet itself (fields are int
 * thousandths). The tick check (START phase, once per hit) remains as a backup.
 */
public class Velocity extends Module {
    private final NumberSetting vertical = new NumberSetting("Vertical", 50.0, 1.0, 0.0, 100.0);
    private final NumberSetting horizontal = new NumberSetting("Horizontal", 10.0, 1.0, 0.0, 100.0);
    private boolean scaledThisHit;
    private static boolean warnedPacket;

    public Velocity() {
        super("Velocity", 0, Category.COMBAT);
        addValue(vertical);
        addValue(horizontal);
    }

    @Override
    public boolean onPacket(Object packet, PacketChannelHandler.Side side) {
        if (side == PacketChannelHandler.Side.IN && packet instanceof SPacketEntityVelocity) {
            SPacketEntityVelocity vel = (SPacketEntityVelocity) packet;
            EntityPlayerSP player = MinecraftAccess.INSTANCE.player();
            if (player != null && vel.getEntityID() == player.getEntityId()) {
                try {
                    setIntField(vel, new String[]{"motionX", "field_149415_b"}, (int) Math.round(vel.getMotionX() * horizontal.getValue() / 100.0));
                    setIntField(vel, new String[]{"motionY", "field_149416_c"}, (int) Math.round(vel.getMotionY() * vertical.getValue() / 100.0));
                    setIntField(vel, new String[]{"motionZ", "field_149414_d"}, (int) Math.round(vel.getMotionZ() * horizontal.getValue() / 100.0));
                } catch (Exception e) {
                    if (!warnedPacket) { warnedPacket = true; System.out.println("[ClownClient] Velocity packet scaling failed: " + e); }
                }
            }
        }
        return true;
    }

    private static void setIntField(Object target, String[] names, int value) throws Exception {
        for (String n : names) {
            try {
                Field f = target.getClass().getDeclaredField(n);
                f.setAccessible(true);
                f.setInt(target, value);
                return;
            } catch (NoSuchFieldException ignored) {}
        }
        throw new NoSuchFieldException(names[0]);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        EntityPlayerSP player = MinecraftAccess.INSTANCE.player();
        if (player == null || MinecraftAccess.INSTANCE.world() == null) return;
        if (player.hurtTime == 10 && !scaledThisHit) {
            scaledThisHit = true;
            player.motionX *= horizontal.getValue() / 100.0;
            player.motionY *= vertical.getValue() / 100.0;
            player.motionZ *= horizontal.getValue() / 100.0;
        }
        if (player.hurtTime != 10) scaledThisHit = false;
    }
}

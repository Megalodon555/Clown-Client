package clownclient.module.impl;

import clownclient.core.MinecraftAccess;
import clownclient.module.Module;
import clownclient.setting.NumberSetting;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Port of BjasdszfjS (Parkour): auto-jump at block edges. Boost default 0.73 (original step was 0.0,
 *  which made the GUI steppers useless - fixed to 0.01 here, value range kept 0.1..1.0). */
public class Parkour extends Module {
    private final NumberSetting boost = new NumberSetting("Boost", 0.73, 0.01, 0.1, 1.0);

    public Parkour() {
        super("Parkour", 0, Category.MOVEMENT);
        addValue(boost);
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        EntityPlayerSP p = MinecraftAccess.INSTANCE.player();
        if (p == null || mc.world == null) return;
        boolean noGroundAhead = mc.world.getCollisionBoxes(p,
                p.getEntityBoundingBox().offset(0, -0.5, 0).expand(-0.001, 0, -0.001)).isEmpty();
        if (noGroundAhead && p.onGround && !p.isSneaking()
                && !mc.gameSettings.keyBindJump.isKeyDown()
                && !mc.gameSettings.keyBindSneak.isKeyDown()) {
            p.jump();
            p.motionX *= boost.getValue();
            p.motionZ *= boost.getValue();
        }
    }
}

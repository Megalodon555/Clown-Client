package clownclient.module.impl;

import clownclient.core.MinecraftAccess;
import clownclient.module.Module;
import clownclient.setting.ModeSetting;
import clownclient.setting.NumberSetting;
import net.minecraft.block.BlockLiquid;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Port of FKkzFJZ (Jesus): walk-on-water modes Matrix(4.7.9) / Matrix#2 / Motion, Boost+ 1.0 (0.2 step, 0.1..2.0). */
public class Jesus extends Module {
    private final ModeSetting mode = new ModeSetting("Mode",
            new String[]{"Matrix(4.7.9)", "Matrix#2", "Motion"}, "Matrix(4.7.9)");
    private final NumberSetting boost = new NumberSetting("Boost+", 1.0, 0.2, 0.1, 2.0);
    private double starting = 0;
    private boolean start = false;

    public Jesus() {
        super("Jesus", 0, Category.MOVEMENT);
        addMode(mode);
        addValue(boost);
    }

    @Override public void onEnable() { start = true; }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        EntityPlayerSP p = MinecraftAccess.INSTANCE.player();
        if (p == null || MinecraftAccess.INSTANCE.world() == null) return;
        switch (mode.getIndex()) {
            case 0: {
                if (p.isInWater()) return;
                BlockPos below = new BlockPos(p.posX, p.posY - 1, p.posZ);
                if (mc.world.getBlockState(below).getBlock() instanceof BlockLiquid) {
                    starting = (int) p.posY + 0.05 + 1.0;
                    start = false;
                    if (p.posY < starting) {
                        p.setPosition(p.posX, starting, p.posZ);
                        if (p.onGround) {
                            p.motionY = -0.25;
                            p.stepHeight = 0.0f;
                        }
                    }
                }
                break;
            }
            case 1:
                if (p.isInWater()) p.setPosition(p.posX, p.posY + boost.getValue(), p.posZ);
                break;
            case 2:
                if (p.isInWater()) p.motionY = boost.getValue();
                break;
        }
    }
}

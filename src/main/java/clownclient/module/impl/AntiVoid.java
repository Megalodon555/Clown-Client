package clownclient.module.impl;

import clownclient.core.MinecraftAccess;
import clownclient.module.Module;
import clownclient.setting.ModeSetting;
import net.minecraft.block.BlockAir;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Port of KFxkfJX (AntiVoid), modes Back / Motion.
 * Fixes vs original: saved position starts empty - teleporting to (0,0,0) when falling before ever
 * touching ground is now impossible; fallDistance is reset after a Back teleport (original re-triggered every tick).
 */
public class AntiVoid extends Module {
    private final ModeSetting mode = new ModeSetting("Mode", new String[]{"Back", "Motion"}, "Back");
    private double savedX, savedY, savedZ;
    private boolean hasSaved = false;

    public AntiVoid() {
        super("AntiVoid", 0, Category.PLAYER);
        addMode(mode);
    }

    private boolean blockDown() {
        EntityPlayerSP p = MinecraftAccess.INSTANCE.player();
        BlockPos below = new BlockPos(p.posX, (int) p.posY - 1, p.posZ);
        return !(mc.world.getBlockState(below).getBlock() instanceof BlockAir);
    }

    private boolean blockCheck(int depth) {
        EntityPlayerSP p = MinecraftAccess.INSTANCE.player();
        for (int i = 0; i < depth; i++) {
            BlockPos pos = new BlockPos(p.posX, p.posY - i, p.posZ);
            if (!(mc.world.getBlockState(pos).getBlock() instanceof BlockAir)) return false;
        }
        return true;
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        EntityPlayerSP p = MinecraftAccess.INSTANCE.player();
        if (p == null || mc.world == null) return;
        if (p.onGround && blockDown()) {
            savedX = p.posX; savedY = p.posY; savedZ = p.posZ;
            hasSaved = true;
        }
        if (blockCheck(30) && !p.onGround && p.fallDistance > 2.0f) {
            if (mode.getIndex() == 0) {
                if (hasSaved) {
                    p.setPosition(savedX, savedY, savedZ);
                    p.onGround = true;
                    p.fallDistance = 0;
                }
            } else {
                p.motionY += 0.03;
                p.fallDistance = 0;
            }
        }
    }
}

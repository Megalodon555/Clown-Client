package clownclient.module.impl;

import clownclient.core.MinecraftAccess;
import clownclient.module.Module;
import net.minecraft.item.ItemBow;
import net.minecraft.network.play.client.CPacketPlayerDigging;
import net.minecraft.network.play.client.CPacketPlayerTryUseItem;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Port of AJfJASJDAd (BetterBow). HOW IT WORKS (original behaviour): hold RIGHT mouse to draw
 * the bow, then click LEFT mouse - the module instantly sends RELEASE_USE_ITEM + TryUseItem,
 * so the arrow is released immediately without letting go of RMB (you can keep aiming/drawing).
 * Arrow power depends on how long you drew before the left click (server-side draw time).
 * Extension vs original: also works with a bow in the offhand.
 */
public class BetterBow extends Module {
    public BetterBow() {
        super("BetterBow", 0, Category.COMBAT);
    }

    @SubscribeEvent
    public void onMouse(MouseEvent event) {
        if (mc.player == null || mc.world == null || mc.currentScreen != null) return;
        if (event.getButton() != 0 || !event.isButtonstate()) return;
        if (mc.player.isHandActive() && mc.player.getHeldItem(mc.player.getActiveHand()).getItem() instanceof ItemBow) {
            MinecraftAccess.INSTANCE.sendPacket(new CPacketPlayerDigging(
                    CPacketPlayerDigging.Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, mc.player.getHorizontalFacing()));
            MinecraftAccess.INSTANCE.sendPacket(new CPacketPlayerTryUseItem(mc.player.getActiveHand()));
        }
    }
}

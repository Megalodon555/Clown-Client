package clownclient.module.impl;

import clownclient.core.MinecraftAccess;
import clownclient.module.Module;
import clownclient.util.GlRenderUtil;
import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityMinecartChest;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityEnderChest;
import net.minecraft.tileentity.TileEntityShulkerBox;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.awt.Color;

/** Port of Pl (StorageEsp): yellow double/single chests (user-requested colour; original was orange),
 *  RED trapped chests, yellow chest minecarts (entities, not tile entities), magenta ender chests,
 *  dyed shulker boxes. Double-chest size detected by neighbouring chest blocks. */
public class StorageESP extends Module {
    public StorageESP() {
        super("StorageEsp", 0, Category.RENDER);
    }

    @SubscribeEvent
    public void onRenderWorld(RenderWorldLastEvent event) {
        if (MinecraftAccess.INSTANCE.world() == null) return;
        for (TileEntity te : mc.world.loadedTileEntityList) {
            BlockPos pos = te.getPos();
            if (te instanceof TileEntityChest) {
                TileEntityChest chest = (TileEntityChest) te;
                if (chest.getChestType() == net.minecraft.block.BlockChest.Type.TRAP) {
                    GlRenderUtil.blockEsp(pos, Color.RED, 1, 1);
                    continue;
                }
                boolean east = mc.world.getBlockState(pos.east()).getBlock() == Blocks.CHEST;
                boolean west = mc.world.getBlockState(pos.west()).getBlock() == Blocks.CHEST;
                boolean south = mc.world.getBlockState(pos.south()).getBlock() == Blocks.CHEST;
                boolean north = mc.world.getBlockState(pos.north()).getBlock() == Blocks.CHEST;
                if (east || west) GlRenderUtil.blockEsp(pos, Color.YELLOW, 1, 2);
                else if (south || north) GlRenderUtil.blockEsp(pos, Color.YELLOW, 2, 1);
                else GlRenderUtil.blockEsp(pos, Color.YELLOW, 1, 1);
            } else if (te instanceof TileEntityEnderChest) {
                GlRenderUtil.blockEsp(pos, Color.magenta, 1, 1);
            } else if (te instanceof TileEntityShulkerBox) {
                TileEntityShulkerBox shulker = (TileEntityShulkerBox) te;
                int rgb = shulker.getColor() != null ? shulker.getColor().getColorValue() : 0xFFFFFF;
                GlRenderUtil.blockEsp(pos, new Color(rgb), 1, 1);
            }
        }
        // Chest minecarts are entities, not tile entities - they were missing entirely.
        for (net.minecraft.entity.Entity e : mc.world.loadedEntityList) {
            if (e instanceof EntityMinecartChest) {
                GlRenderUtil.blockEsp(new BlockPos(e.posX, e.posY, e.posZ), Color.YELLOW, 1, 1);
            }
        }
    }
}

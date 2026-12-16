package clownclient.module.impl;

import clownclient.core.MinecraftAccess;
import clownclient.module.Module;
import clownclient.setting.BooleanSetting;
import clownclient.setting.NumberSetting;
import clownclient.util.GlRenderUtil;
import net.minecraft.block.Block;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Port of xb (XrayBypass): one-shot background scan around the enable position for ore blocks,
 * then render the found positions. Fixes vs original:
 *  - plain ArrayLists mutated by the scan thread while the render thread iterated (race/CME) -> synchronized lists.
 *  - stale-entry pruning skipped the element after each removal (index++ after remove) -> removeIf.
 *  - Range step was 0.0 (unchangeable in GUI) -> 1.0.
 */
public class XrayBypass extends Module {
    private final BooleanSetting diamond = new BooleanSetting("Diamond", true);
    private final BooleanSetting gold = new BooleanSetting("Gold", true);
    private final BooleanSetting iron = new BooleanSetting("Iron", false);
    private final BooleanSetting emerald = new BooleanSetting("Emerald", false);
    private final BooleanSetting lapis = new BooleanSetting("Lapis", false);
    private final BooleanSetting redstone = new BooleanSetting("Redstone", false);
    private final NumberSetting range = new NumberSetting("Range", 20, 1.0, 1, 100);

    private final List<BlockPos> d = Collections.synchronizedList(new ArrayList<>());
    private final List<BlockPos> g = Collections.synchronizedList(new ArrayList<>());
    private final List<BlockPos> i = Collections.synchronizedList(new ArrayList<>());
    private final List<BlockPos> e = Collections.synchronizedList(new ArrayList<>());
    private final List<BlockPos> l = Collections.synchronizedList(new ArrayList<>());
    private final List<BlockPos> r = Collections.synchronizedList(new ArrayList<>());
    private volatile boolean checking = false;
    private int lastRange = -1;
    private BlockPos scanCenter;

    public XrayBypass() {
        super("XrayBypass", 0, Category.RENDER);
        addBoolean(diamond); addBoolean(gold); addBoolean(iron);
        addBoolean(emerald); addBoolean(lapis); addBoolean(redstone);
        addValue(range);
    }

    @Override
    public void onEnable() {
        startScan();
    }

    /** (Re)scan around the player's current position with the current Range setting.
     *  Called on enable, when Range changes while enabled, and when the player walks away
     *  from the previous scan centre - previously Range was only read once on enable. */
    private void startScan() {
        EntityPlayerSP p = MinecraftAccess.INSTANCE.player();
        if (p == null) return;
        final int radius = (int) range.getValue();
        lastRange = radius;
        final int cx = (int) p.posX, cy = (int) p.posY, cz = (int) p.posZ;
        scanCenter = new BlockPos(cx, cy, cz);
        d.clear(); g.clear(); i.clear(); e.clear(); l.clear(); r.clear();
        checking = true;
        new Thread(() -> {
            World world = MinecraftAccess.INSTANCE.world();
            if (world == null) { checking = false; return; }
            for (int x = cx - radius; x <= cx + radius; x++) {
                for (int y = cy - radius; y <= cy + radius; y++) {
                    for (int z = cz - radius; z <= cz + radius; z++) {
                        if (!getState() || !checking) return;
                        BlockPos pos = new BlockPos(x, y, z);
                        Block b = world.getBlockState(pos).getBlock();
                        if (b == Blocks.DIAMOND_ORE) d.add(pos);
                        else if (b == Blocks.GOLD_ORE) g.add(pos);
                        else if (b == Blocks.IRON_ORE) i.add(pos);
                        else if (b == Blocks.EMERALD_ORE) e.add(pos);
                        else if (b == Blocks.LAPIS_ORE) l.add(pos);
                        else if (b == Blocks.REDSTONE_ORE) r.add(pos);
                    }
                }
            }
            checking = false;
        }, "XrayBypass-Scan").start();
    }

    private void prune(List<BlockPos> list, Block ore) {
        synchronized (list) {
            list.removeIf(pos -> MinecraftAccess.INSTANCE.world() == null
                    || MinecraftAccess.INSTANCE.world().getBlockState(pos).getBlock() != ore);
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.RenderTickEvent event) {
        EntityPlayerSP pl = MinecraftAccess.INSTANCE.player();
        if (pl == null || MinecraftAccess.INSTANCE.world() == null) { setState(false); return; }
        if (!checking) {
            int curRange = (int) range.getValue();
            boolean rangeChanged = curRange != lastRange;
            boolean movedAway = scanCenter != null && pl.getPosition().distanceSq(scanCenter.getX(), scanCenter.getY(), scanCenter.getZ()) > Math.pow(curRange / 2.0, 2);
            if (rangeChanged || movedAway) startScan();
        }
        if (diamond.getState()) prune(d, Blocks.DIAMOND_ORE);
        if (gold.getState()) prune(g, Blocks.GOLD_ORE);
        if (iron.getState()) prune(i, Blocks.IRON_ORE);
        if (emerald.getState()) prune(e, Blocks.EMERALD_ORE);
        if (lapis.getState()) prune(l, Blocks.LAPIS_ORE);
        if (redstone.getState()) prune(r, Blocks.REDSTONE_ORE);
    }

    private void draw(List<BlockPos> list, Color color) {
        synchronized (list) {
            for (BlockPos pos : list) GlRenderUtil.blockEsp2(pos, color, 1, 1);
        }
    }

    @SubscribeEvent
    public void onRenderWorld(RenderWorldLastEvent event) {
        if (MinecraftAccess.INSTANCE.player() == null || MinecraftAccess.INSTANCE.world() == null) { setState(false); return; }
        if (diamond.getState()) draw(d, Color.cyan);
        if (gold.getState()) draw(g, Color.yellow);
        if (iron.getState()) draw(i, Color.darkGray);
        if (emerald.getState()) draw(e, Color.green);
        if (lapis.getState()) draw(l, Color.blue);
        if (redstone.getState()) draw(r, Color.red);
    }
}

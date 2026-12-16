package clownclient.module.impl;

import clownclient.module.Module;
import clownclient.setting.ModeSetting;
import clownclient.setting.NumberSetting;
import clownclient.util.TimerUtil;
import net.minecraft.init.Items;
import net.minecraft.inventory.ClickType;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Port of AjfajAKkf (AutoTotem). Fixes vs original:
 *  - Nexus mode decremented 'bar' unbounded every tick (underflow crash) and printed to stdout every render tick -> clamped, silent.
 *  - The elaborate timer helpers existed but were never called -> a real 250ms delay now gates the clicks.
 *  - Runs on ClientTick END instead of RenderTick (no multi-click bursts).
 *  - Health step was 0.0 (GUI could never change it) -> 1.0.
 */
public class AutoTotem extends Module {
    private final NumberSetting health = new NumberSetting("Health", 20.0, 1.0, 1.0, 20.0);
    private final ModeSetting mode = new ModeSetting("Mode", new String[]{"Vanilla", "Nexus"}, "Vanilla");
    private final TimerUtil timer = new TimerUtil();
    private ItemStack totem = new ItemStack(Items.TOTEM_OF_UNDYING);
    private int bar = 44;

    public AutoTotem() {
        super("AutoTotem", 0, Category.PLAYER);
        addValue(health);
        addMode(mode);
    }

    private int totemsGet() {
        for (int i = 0; i <= 44; i++) {
            ItemStack s = mc.player.inventoryContainer.getSlot(i).getStack();
            if (!s.isEmpty() && s.getItem() == Items.TOTEM_OF_UNDYING) return i;
        }
        return -1;
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || mc.player == null || mc.world == null) return;
        if (!timer.hasReached(250)) return;

        boolean lowHealth = mc.player.getHealth() <= health.getValue();
        ItemStack offhand = mc.player.getHeldItemOffhand();
        boolean offhandIsTotem = !offhand.isEmpty() && offhand.getItem() == Items.TOTEM_OF_UNDYING;
        if (!lowHealth || offhandIsTotem) return;

        if (mode.getIndex() == 0) { // Vanilla
            int slot = totemsGet();
            if (slot != -1) {
                mc.playerController.windowClick(0, slot, 1, ClickType.PICKUP, mc.player);
                mc.playerController.windowClick(0, 45, 1, ClickType.PICKUP, mc.player);
                timer.reset();
            }
        } else { // Nexus: scan downward from bar=44 for a totem, clamped at 0
            if (bar < 0) bar = 0;
            int slot = -1;
            for (int i = bar; i >= 0; i--) {
                ItemStack s = mc.player.inventoryContainer.getSlot(i).getStack();
                if (!s.isEmpty() && s.getItem() == Items.TOTEM_OF_UNDYING) { slot = i; bar = i; break; }
            }
            if (slot == -1) { bar = 44; slot = totemsGet(); }
            if (slot != -1) {
                mc.playerController.windowClick(0, slot, 1, ClickType.PICKUP, mc.player);
                mc.playerController.windowClick(0, 45, 1, ClickType.PICKUP, mc.player);
                timer.reset();
            }
        }
    }
}

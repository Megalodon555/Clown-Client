package clownclient.gui.component;

import clownclient.gui.ClickGuiScreen;
import clownclient.module.Module;
import clownclient.setting.ModeSetting;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;

/** Port: mode value at fixed y=240 (original constructor arg), counter "(idx+1)/len" in
 *  colour 65407 above it. Left-click = next mode, right-click = previous (both wrap). */
public class ModeComponent extends GuiComponent {
    protected final Minecraft mc;
    protected final Module mod;
    protected final ModeSetting mods;

    public ModeComponent(int x, int y, int width, int height, ClickGuiScreen gui, Module mod, ModeSetting mods) {
        super(mods.getValue(), x, y, width, height, gui);
        this.mc = Minecraft.getMinecraft();
        this.mod = mod;
        this.mods = mods;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.width = mc.fontRenderer.getStringWidth(mods.getValue());
        boolean hovered = isHooured(mouseX - gui.x, mouseY - gui.y);
        Gui.drawRect(gui.x + x, gui.y + y + 8, gui.x + width + x, gui.y + y + height, -11206656);
        mc.fontRenderer.drawStringWithShadow(mods.getValue(), gui.x + x, gui.y + y, hovered ? 16711680 : 16777215);
        mc.fontRenderer.drawStringWithShadow((mods.getIndex() + 1) + "/" + mods.getModes().length, gui.x + x, gui.y + y - 10, 65407);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
        if (isHooured(mouseX - gui.x, mouseY - gui.y)) {
            if (button == 0) {
                mods.setIndex(mods.getIndex() >= mods.getModes().length - 1 ? 0 : mods.getIndex() + 1);
            } else if (button == 1) {
                mods.setIndex(mods.getIndex() <= 0 ? mods.getModes().length - 1 : mods.getIndex() - 1);
            }
        }
        super.mouseClicked(mouseX, mouseY, button);
    }
}

package clownclient.gui.component;

import clownclient.gui.ClickGuiScreen;
import clownclient.setting.NumberSetting;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.input.Mouse;

/** Port: 60x5 slider. Name+":" above-left, value at right of the track, white track,
 *  red (-65536) fill to `selected`. Dragging recomputes from real mouse X (scaled).
 *  Original quirk kept: initial selected = value/max (not normalised by min). */
public class NumberSliderComponent extends GuiComponent {
    protected final Minecraft mc;
    protected boolean dragging;
    protected double selected;
    protected final NumberSetting value;

    public NumberSliderComponent(String name, int x, int y, int width, int height, ClickGuiScreen gui, NumberSetting value) {
        super(name, x, y, width, height, gui);
        this.mc = Minecraft.getMinecraft();
        this.value = value;
        this.selected = value.getMax() != 0 ? value.getValue() / value.getMax() : 0;
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int button) {
        if (button == 0) dragging = false;
        super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
        if (isHooured(mouseX - gui.x, mouseY - gui.y) && button == 0) {
            dragging = true;
        }
        super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        ScaledResolution sr = new ScaledResolution(mc);
        double mouseRealX = (double) Mouse.getX() * sr.getScaledWidth() / mc.displayWidth;
        double range = value.getMax() - value.getMin();
        double pct = MathHelper.clamp((mouseRealX - x - gui.x) / width, 0.0, 1.0);
        if (dragging) {
            value.setValue(value.getMin() + pct * range);
            selected = pct;
        }
        mc.fontRenderer.drawStringWithShadow(String.valueOf(value.getValue()), gui.x + x + width, gui.y + y - height, -1);
        mc.fontRenderer.drawStringWithShadow(value.getName() + ":", gui.x + x, gui.y + y - height - 4, -1);
        Gui.drawRect(gui.x + x, gui.y + y, gui.x + x + width, gui.y + y + height, -1);
        Gui.drawRect(gui.x + x, gui.y + y, (int) (gui.x + x + selected * width), gui.y + y + height, -65536);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }
}

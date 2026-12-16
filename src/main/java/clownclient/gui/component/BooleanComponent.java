package clownclient.gui.component;

import clownclient.gui.ClickGuiScreen;
import clownclient.setting.BooleanSetting;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;

/** Port of ksdfasjf component: small checkbox (width = stringWidth("  ")), label at x+10,
 *  colour when ON: overlay rect 2029977600, label 8602771. Left-click toggles. */
public class BooleanComponent extends GuiComponent {
    protected final Minecraft mc;
    protected final BooleanSetting value;

    public BooleanComponent(String name, int x, int y, int width, int height, ClickGuiScreen gui, BooleanSetting value) {
        super(name, x, y, width, height, gui);
        this.mc = Minecraft.getMinecraft();
        this.value = value;
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
        if (isHooured(mouseX - gui.x, mouseY - gui.y) && button == 0) {
            value.setState(!value.getState());
        }
        super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        int x1 = gui.x + x, y1 = gui.y + y;
        if (value.getState()) {
            Gui.drawRect(x1, y1 - 1, x1 + width, y1 + height - 1, 2029977600);
        }
        Gui.drawRect(x1, y1 + 8, x1 + width, y1 + height, -16777216);
        Gui.drawRect(x1, y1 - 1, x1 + width, y1 + height - 9, -16777216);
        Gui.drawRect(x1 + 7, y1 - 1, x1 + width, y1 + height - 1, -16777216);
        Gui.drawRect(x1, y1 - 1, x1 + width - 7, y1 + height - 1, -16777216);
        mc.fontRenderer.drawStringWithShadow(name, x1 + 10, y1, 8602771);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }
}

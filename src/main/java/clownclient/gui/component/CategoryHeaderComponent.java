package clownclient.gui.component;

import clownclient.gui.ClickGuiScreen;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;

/** Port of HfhfadjF ("X" close element of the settings detail view).
 *  Original: bg 2013265920 (0x78000000), text white normally / red (16711680) when hovered,
 *  left-click clears the panel's current module (back to the module list). */
public class CategoryHeaderComponent extends GuiComponent {
    protected final Minecraft mc;
    protected final CategoryPanelComponent category;

    public CategoryHeaderComponent(String name, int x, int y, int width, int height, ClickGuiScreen gui, CategoryPanelComponent category) {
        super(name, x, y, width, height, gui);
        this.mc = Minecraft.getMinecraft();
        this.category = category;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        boolean hovered = isHooured(mouseX - gui.x, mouseY - gui.y);
        Gui.drawRect(gui.x + x, gui.y + y - 1, gui.x + width + x + 1, gui.y + y + height, 2013265920);
        mc.fontRenderer.drawStringWithShadow(name, gui.x + x + 1, gui.y + y, hovered ? 16711680 : 16777215);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
        if (isHooured(mouseX - gui.x, mouseY - gui.y) && button == 0) {
            category.current = null;
        }
        super.mouseClicked(mouseX, mouseY, button);
    }
}

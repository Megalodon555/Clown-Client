package clownclient.gui.component;

import clownclient.gui.ClickGuiScreen;
import clownclient.manager.ModuleManager;
import clownclient.module.Module;
import java.io.IOException;
import java.util.ArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;

/** Port: one category tab (99 wide, y=15 in the 400x250 window). Header = centred category
 *  name; clicking the header toggles `open` and closes the other panels. Modules are laid out
 *  in columns: x=10+col*75, rows every 15px from FONT_HEIGHT+25 while y<228, then next column.
 *  When a module's settings are open (`current`), the list is hidden, settings elements are
 *  drawn and the "X" closeElement (390,30) returns to the list. Open bg = 0xFF550000. */
public class CategoryPanelComponent extends GuiComponent {
    public Module.Category category;
    public boolean open;
    protected final CategoryHeaderComponent closeElement;
    public ModuleButtonComponent current;
    public Module mod;
    protected final Minecraft mc;
    public final ArrayList<GuiComponent> element = new ArrayList<>();

    public CategoryPanelComponent(String name, int x, int y, int width, int height, ClickGuiScreen gui, Module.Category category) {
        super(name, x, y, width, height, gui);
        this.mc = Minecraft.getMinecraft();
        this.category = category;
        this.closeElement = new CategoryHeaderComponent("X", 390, 30, mc.fontRenderer.getStringWidth("X"), mc.fontRenderer.FONT_HEIGHT, gui, this);
        int colX = 0;
        int rowY = mc.fontRenderer.FONT_HEIGHT + height + 15;
        int startY = rowY;
        for (Module m : ModuleManager.getModules()) {
            if (m.getCategory() != category) continue;
            ModuleButtonComponent b = new ModuleButtonComponent(m.getName(), 10 + colX, rowY, mc.fontRenderer.getStringWidth(m.getName()), mc.fontRenderer.FONT_HEIGHT, gui, m, this);
            element.add(b);
            if (rowY < 228) {
                rowY += 15;
            } else {
                colX += 75;
                rowY = startY;
            }
        }
    }

    private boolean isHooured2(int mx, int my) {
        return mx >= x && mx <= x + width && my >= y - 5 && my <= y + height;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        if (current != null && open) {
            for (GuiComponent c : current.elements) c.drawScreen(mouseX, mouseY, partialTicks);
        }
        int color = open ? -11206656 : Integer.MIN_VALUE;
        Gui.drawRect(gui.x + x, gui.y + y - 5, gui.x + width + x, gui.y + y + height, color);
        for (GuiComponent c : element) {
            if (current != null && open) closeElement.drawScreen(mouseX, mouseY, partialTicks);
            if (open) {
                if (c instanceof ModuleButtonComponent) {
                    if (current == null) c.drawScreen(mouseX, mouseY, partialTicks);
                } else {
                    c.drawScreen(mouseX, mouseY, partialTicks);
                }
            }
        }
        mc.fontRenderer.drawStringWithShadow(getName(), gui.x + x + width / 2 - mc.fontRenderer.getStringWidth(getName()) / 2, gui.y + y, 16777215);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int button) {
        if (current != null && open) {
            for (GuiComponent c : current.elements) c.mouseReleased(mouseX, mouseY, button);
            closeElement.mouseReleased(mouseX, mouseY, button);
        }
        for (GuiComponent c : element) {
            if (c instanceof ModuleButtonComponent) {
                if (current == null) c.mouseReleased(mouseX, mouseY, button);
            } else {
                c.mouseReleased(mouseX, mouseY, button);
            }
        }
        super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
        if (current != null && open) {
            for (GuiComponent c : current.elements) c.mouseClicked(mouseX, mouseY, button);
        }
        for (GuiComponent c : element) {
            if (current != null && open) closeElement.mouseClicked(mouseX, mouseY, button);
            if (c instanceof ModuleButtonComponent) {
                if (current == null) c.mouseClicked(mouseX, mouseY, button);
            } else {
                c.mouseClicked(mouseX, mouseY, button);
            }
        }
        if (isHooured2(mouseX - gui.x, mouseY - gui.y) && button == 0) {
            open = !open;
            for (GuiComponent c : gui.array) {
                if (c instanceof CategoryPanelComponent && c != this) {
                    ((CategoryPanelComponent) c).open = false;
                }
            }
        }
        super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void keyTyped(char typedChar, int keyCode) throws IOException {
        if (current != null && open) {
            for (GuiComponent c : current.elements) c.keyTyped(typedChar, keyCode);
        }
        for (GuiComponent c : element) c.keyTyped(typedChar, keyCode);
        super.keyTyped(typedChar, keyCode);
    }
}

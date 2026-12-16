package clownclient.gui.component;

import clownclient.gui.ClickGuiScreen;
import clownclient.module.Module;
import clownclient.setting.BooleanSetting;
import clownclient.setting.ModeSetting;
import clownclient.setting.NumberSetting;
import java.util.ArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import org.lwjgl.input.Keyboard;

/** Port: module row. Background rect from y+8; hovered = -11206656 (0xFF550000), else black.
 *  Text white when enabled, red (16711680) when disabled. Left-click toggles (only while no
 *  settings are open in this panel), right-click opens this module's settings (panel.current).
 *  Settings elements are built once: booleans from y=40, then sliders, then mode at y=240,
 *  keybind at y = 240 - 20*modes (all original constants). */
public class ModuleButtonComponent extends GuiComponent {
    protected final Minecraft mc;
    public final ArrayList<GuiComponent> elements = new ArrayList<>();
    protected final Module mod;
    protected final CategoryPanelComponent category;

    public ModuleButtonComponent(String name, int x, int y, int width, int height, ClickGuiScreen gui, Module mod, CategoryPanelComponent category) {
        super(name, x, y, width, height, gui);
        this.mc = Minecraft.getMinecraft();
        this.mod = mod;
        this.category = category;
        int ey = 40;
        for (BooleanSetting b : mod.getBoolean()) {
            BooleanComponent c = new BooleanComponent(b.getName(), 5, ey, mc.fontRenderer.getStringWidth("  "), mc.fontRenderer.FONT_HEIGHT + 2, gui, b);
            elements.add(c);
            ey += c.getHeight() + 14;
        }
        for (NumberSetting n : mod.getValue()) {
            NumberSliderComponent c = new NumberSliderComponent(n.getName(), 5, ey, 60, 5, gui, n);
            elements.add(c);
            ey += c.getHeight() + mc.fontRenderer.FONT_HEIGHT + 2;
        }
        int modeY = 240;
        for (ModeSetting m : mod.getModes()) {
            ModeComponent c = new ModeComponent(5, 240, 0, mc.fontRenderer.FONT_HEIGHT, gui, mod, m);
            elements.add(c);
            modeY -= 20;
        }
        String bindText = "Bind: " + Keyboard.getKeyName(mod.getKey());
        elements.add(new KeybindComponent(bindText, 5, modeY, mc.fontRenderer.getStringWidth(bindText), mc.fontRenderer.FONT_HEIGHT, gui, mod));
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        boolean hovered = isHooured(mouseX - gui.x, mouseY - gui.y);
        // Original colours (verified in bytecode): underline bar (rect from y+8) is
        // semi-transparent WHITE 0x7FFFFFFF (lllIIllI[11] = -1 & 0x7FFFFFFF), dark red
        // 0xFF550000 (-11206656) while hovered. Text: ENABLED = red 16711680,
        // DISABLED = white 16777215 (both branches of the original agree on this).
        int color = hovered ? -11206656 : 2147483647;
        Gui.drawRect(gui.x + x, gui.y + y + 8, gui.x + width + x, gui.y + y + height, color);
        mc.fontRenderer.drawStringWithShadow(mod.getName(), gui.x + x, gui.y + y, mod.getState() ? 16711680 : 16777215);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int button) throws java.io.IOException {
        boolean hovered = isHooured(mouseX - gui.x, mouseY - gui.y);
        if (hovered && button == 0 && category.current == null && category.open) {
            mod.setState(!mod.getState());
        }
        if (hovered && button == 1 && category.open) {
            category.current = this;
        }
        super.mouseClicked(mouseX, mouseY, button);
    }
}

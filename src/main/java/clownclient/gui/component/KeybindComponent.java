package clownclient.gui.component;

import clownclient.gui.ClickGuiScreen;
import clownclient.module.Module;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import org.lwjgl.input.Keyboard;

/** Port: "Bind: <key>" / "Press a key..." while binding. Left-click starts binding;
 *  ESC (key 1) cancels and KEEPS the old bind (original behaviour). */
public class KeybindComponent extends GuiComponent {
    protected final Minecraft mc;
    protected final Module mod;
    protected boolean binding;

    public KeybindComponent(String name, int x, int y, int width, int height, ClickGuiScreen gui, Module mod) {
        super(name, x, y, width, height, gui);
        this.mc = Minecraft.getMinecraft();
        this.binding = false;
        this.mod = mod;
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
        if (isHooured(mouseX - gui.x, mouseY - gui.y) && button == 0) {
            binding = true;
        }
        super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void keyTyped(char typedChar, int keyCode) throws IOException {
        if (binding && keyCode != 1) {
            mod.setKey(keyCode);
            binding = false;
        } else if (keyCode == 1) {
            binding = false;
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        String text = "Bind: " + Keyboard.getKeyName(mod.getKey());
        this.width = mc.fontRenderer.getStringWidth(text);
        mc.fontRenderer.drawStringWithShadow(binding ? "Press a key..." : text, gui.x + x, gui.y + y, 16777215);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }
}

package clownclient.gui;

import clownclient.gui.component.CategoryPanelComponent;
import clownclient.gui.component.GuiComponent;
import clownclient.module.Module;
import java.awt.Color;
import java.io.IOException;
import java.util.ArrayList;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/** Port of ASDJzkasd: 400x250 draggable window (drag by the top 10px strip), background
 *  alpha starts at 85 and oscillates 75..99 every 20ms, white strip at top (alpha 75),
 *  red separator (#B22222) at y+25..28. One CategoryPanelComponent per Category (99 wide),
 *  centred on first init; panels are de-duplicated by name across re-opens (original quirk:
 *  the component array is never cleared). */
public class ClickGuiScreen extends GuiScreen {
    // NOTE: own panel size fields - GuiScreen.width/height are overwritten by setWorldAndResolution
    public final int panelW = 400;
    public final int panelH = 250;
    public int x;
    public int y;
    boolean dragging;
    int dragX;
    int dragY;
    int backGround;
    int max = 99;
    int min = 75;
    boolean boost = true;
    public final ResourceLocation faction = new ResourceLocation("clownclient:textures/favicon.png");
    public final ArrayList<GuiComponent> array = new ArrayList<>();
    long lastMS;

    public ClickGuiScreen() {
        this.x = 0;
        this.y = 0;
        this.backGround = 85;
        this.boost = true;
        this.lastMS = 0;
    }

    public long getCurrentMS() { return System.nanoTime() / 1000000L; }
    public void reset() { lastMS = getCurrentMS(); }
    public boolean hasReached(long ms) { return getCurrentMS() - lastMS >= ms; }

    public static boolean isHooured(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private boolean panelNamed(String name) {
        for (GuiComponent c : array) {
            if (c instanceof CategoryPanelComponent && ((CategoryPanelComponent) c).getName().equalsIgnoreCase(name)) return true;
        }
        return false;
    }

    @Override
    public void initGui() {
        ScaledResolution sr = new ScaledResolution(mc);
        x = sr.getScaledWidth() / 2 - panelW / 2;
        y = sr.getScaledHeight() / 2 - panelH / 2;
        int offsetX = 0;
        for (Module.Category cat : Module.Category.values()) {
            if (!panelNamed(cat.name())) {
                array.add(new CategoryPanelComponent(cat.name(), offsetX, 15, 99, 10, this, cat));
            }
            offsetX += 99 + 1;
        }
        super.initGui();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        if (dragging) {
            x = mouseX + dragX;
            y = mouseY + dragY;
        }
        if (hasReached(20)) {
            if (backGround >= max) boost = false;
            if (!boost) {
                backGround--;
                if (backGround <= min) boost = true;
            }
            if (boost) {
                backGround++;
                if (backGround > max) boost = false;
            }
            reset();
        }
        drawRect(x, y, x + panelW, y + panelH, new Color(0, 0, 0, backGround).getRGB());
        drawRect(x, y, x + panelW, y + 10, new Color(255, 255, 255, 75).getRGB());
        drawRect(x, y + 25, x + panelW, y + 28, new Color(178, 34, 34, 255).getRGB());
        for (GuiComponent c : array) c.drawScreen(mouseX, mouseY, partialTicks);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
        for (GuiComponent c : array) c.mouseClicked(mouseX, mouseY, button);
        if (isHooured(mouseX, mouseY, x, y, panelW, 10) && button == 0) {
            dragging = true;
            dragX = x - mouseX;
            dragY = y - mouseY;
        }
        super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int button) {
        for (GuiComponent c : array) c.mouseReleased(mouseX, mouseY, button);
        if (button == 0) dragging = false;
        super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        for (GuiComponent c : array) c.keyTyped(typedChar, keyCode);
        super.keyTyped(typedChar, keyCode);
    }

    public static void setColor(Color color) {
        GL11.glColor4f(color.getRed() / 255.0f, color.getGreen() / 255.0f, color.getBlue() / 255.0f, color.getAlpha() / 255.0f);
    }

    @Override
    public boolean doesGuiPauseGame() { return false; }
}

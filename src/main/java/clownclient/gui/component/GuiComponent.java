package clownclient.gui.component;

import clownclient.gui.ClickGuiScreen;
import java.io.IOException;

/** Port of GPfdjafsd (base GUI component). isHooured = mouse-over test. */
public class GuiComponent {
    protected String name;
    protected int x;
    protected int y;
    protected int width;
    protected int height;
    protected ClickGuiScreen gui;

    public GuiComponent(String name, int x, int y, int width, int height, ClickGuiScreen gui) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.gui = gui;
    }

    public boolean isHooured(int mx, int my) {
        return mx >= x && mx <= x + width && my >= y && my <= y + height;
    }

    public void drawScreen(int mouseX, int mouseY, float partialTicks) {}
    public void mouseClicked(int mouseX, int mouseY, int button) throws IOException {}
    public void mouseReleased(int mouseX, int mouseY, int button) {}
    public void keyTyped(char typedChar, int keyCode) throws IOException {}

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getX() { return x; }
    public void setX(int x) { this.x = x; }
    public int getY() { return y; }
    public void setY(int y) { this.y = y; }
    public int getWidth() { return width; }
    public void setWidth(int width) { this.width = width; }
    public int getHeight() { return height; }
    public void setHeight(int height) { this.height = height; }
    public ClickGuiScreen getGui() { return gui; }
    public void setGui(ClickGuiScreen gui) { this.gui = gui; }
}

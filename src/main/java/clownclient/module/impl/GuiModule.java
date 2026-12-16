package clownclient.module.impl;

import clownclient.ClownClient;
import clownclient.module.Module;
import org.lwjgl.input.Keyboard;

/** Port of IoadkJFJa (GUI): momentary module - opens ClickGUI and immediately disables itself. Bind: RightShift (54). */
public class GuiModule extends Module {
    public GuiModule() {
        super("GUI", Keyboard.KEY_RSHIFT, Category.RENDER);
    }

    @Override
    public void onEnable() {
        mc.displayGuiScreen(ClownClient.getGui());
        setState(false);
    }
}

package clownclient.manager;

import clownclient.module.Module;
import clownclient.module.impl.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** Port of FkfakKZf. Registration order matches the original constructor exactly.
 *  Note: Fly exists in the original payload but was never registered there; registered at the end here (user decision). */
public class ModuleManager {
    public static ArrayList<Module> modList = new ArrayList<>();

    public ModuleManager() {
        modList.add(new GuiModule());
        modList.add(new BetterBow());
        modList.add(new Velocity());
        modList.add(new Hitbox());
        modList.add(new Reach());
        modList.add(new TriggerBot());
        modList.add(new ESP());
        modList.add(new NameTags());
        modList.add(new Tracers());
        modList.add(new Hud());
        modList.add(new AutoSprint());
        modList.add(new BoatFly());
        modList.add(new ElytraFly());
        modList.add(new AntiAfk());
        modList.add(new AutoTotem());
        modList.add(new SelfDestruct());
        modList.add(new BrightPlus());
        modList.add(new Jesus());
        modList.add(new Parkour());
        modList.add(new AntiVoid());
        modList.add(new StorageESP());
        modList.add(new Speed());
        modList.add(new XrayBypass());
        modList.add(new FastPlace());
        modList.add(new TimerModule());
        // Fly: present in the original payload but NEVER registered there (dead code).
        // Registered here on purpose (user decision) - documented deviation from the original.
        modList.add(new Fly());
    }

    public static List<Module> getModules() { return modList; }

    /** Port of comparete(): sort modules by rendered name width (used by HUD in the original postInit). */
    public static void sortByNameWidth() {
        Collections.sort(modList, Comparator.comparingInt(m ->
                net.minecraft.client.Minecraft.getMinecraft().fontRenderer.getStringWidth(m.getName())));
    }
}

package clownclient.module;

import clownclient.core.PacketChannelHandler;
import clownclient.core.MinecraftAccess;
import clownclient.setting.BooleanSetting;
import clownclient.setting.ModeSetting;
import clownclient.setting.NumberSetting;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;

import java.util.ArrayList;

/**
 * Port of OAofKZj (module base class).
 * Faithful behaviour: setState registers/unregisters this module on BOTH
 * MinecraftForge.EVENT_BUS and the FML bus, then fires onEnable/onDisable.
 * Module event handlers are @SubscribeEvent methods on the subclass itself,
 * so a module only receives events while enabled (registered), exactly like the original.
 */
public abstract class Module {
    public enum Category { COMBAT, RENDER, PLAYER, MOVEMENT }

    protected final Minecraft mc;
    protected String name;
    protected int key;
    protected final Category category;
    protected boolean state;
    protected final ArrayList<BooleanSetting> booleans = new ArrayList<>();
    protected final ArrayList<NumberSetting> values = new ArrayList<>();
    protected final ArrayList<ModeSetting> modes = new ArrayList<>();

    public Module(String name, int key, Category category) {
        this.mc = Minecraft.getMinecraft();
        this.name = name;
        this.key = key;
        this.category = category;
        this.state = false;
    }

    public void onEnable() {}
    public void onDisable() {}

    /** Return false to cancel the packet (see PacketChannelHandler). Default: allow. */
    public boolean onPacket(Object packet, PacketChannelHandler.Side side) {
        return true;
    }

    public void setState(boolean state) {
        if (this.state == state) return;
        this.state = state;
        if (state) {
            MinecraftForge.EVENT_BUS.register(this);
            FMLCommonHandler.instance().bus().register(this);
            onEnable();
        } else {
            MinecraftForge.EVENT_BUS.unregister(this);
            FMLCommonHandler.instance().bus().unregister(this);
            onDisable();
        }
    }

    /** Original setToggled only flipped the field (bypassing registration) - never used by modules; kept for parity. */
    public boolean setToggled(boolean state) {
        return this.state = state;
    }

    public void toggle() { setState(!state); }

    public void addBoolean(BooleanSetting b) { booleans.add(b); }
    public void addValue(NumberSetting v) { values.add(v); }
    public void addMode(ModeSetting m) { modes.add(m); }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getKey() { return key; }
    public void setKey(int key) { this.key = key; }
    public boolean getState() { return state; }
    public Category getCategory() { return category; }
    public ArrayList<BooleanSetting> getBoolean() { return booleans; }
    public ArrayList<NumberSetting> getValue() { return values; }
    public ArrayList<ModeSetting> getModes() { return modes; }

    protected boolean ready() {
        return MinecraftAccess.INSTANCE.player() != null && MinecraftAccess.INSTANCE.world() != null;
    }

    public static Module getHack(Class<? extends Module> clazz) {
        for (Module m : clownclient.manager.ModuleManager.getModules()) {
            if (m.getClass() == clazz) return m;
        }
        return null;
    }

    public static ArrayList<Module> getCategoryHacks(Category category) {
        ArrayList<Module> result = new ArrayList<>();
        for (Module m : clownclient.manager.ModuleManager.getModules()) {
            if (m.getCategory() == category) result.add(m);
        }
        return result;
    }
}

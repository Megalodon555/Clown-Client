package clownclient;

import clownclient.command.CommandManager;
import clownclient.core.ClientCore;
import clownclient.core.MinecraftAccess;
import clownclient.core.PacketChannelHandler;
import clownclient.gui.ClickGuiScreen;
import clownclient.manager.ModuleManager;
import clownclient.util.PacketCounter;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Port of i.gishreloaded.gishcode.Main.
 * Original: @Mod(modid="examplemod", acceptedMinecraftVersions="[1.12.2]") - version kept, modid changed to clownclient.
 * The constructor calls init(null) like the original (needed when classes are defined by the injector
 * instead of loaded by Forge); the initCount guard makes the double call harmless under a normal Forge jar.
 *
 * REMOVED vs original: all HWID authorisation (see ClientCore) and the APdpafk punishment routine.
 */
@Mod(modid = "clownclient", name = "ClownClient", version = "1.0-final", acceptedMinecraftVersions = "[1.12.2]")
public class ClownClient {
    public static int initCount = 0;
    public static ModuleManager hackManager;
    public static ClientCore eventsHandler;
    public static ClickGuiScreen gui;
    public static PacketCounter packetCounter = new PacketCounter();
    private static boolean packetHandlerInstalled = false;

    private final Minecraft mc;

    public ClownClient() {
        this.mc = Minecraft.getMinecraft();
        // NOTE: no self-init here. The original called init(null) from the constructor (injector
        // path), but under a normal Forge jar that registers handlers on the FML bus DURING mod
        // construction and crashes FML's own construction dispatch (NetworkRegistry NPE in
        // FMLContainer.modConstruction, observed in runClient). Forge calls init(event) itself,
        // and MagicTheInjecting (injector) calls init reflectively - both paths reach init().
    }

    public static ClickGuiScreen getGui() { return gui; }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        if (initCount++ > 0) return;
        hackManager = new ModuleManager();
        eventsHandler = new ClientCore();
        gui = new ClickGuiScreen();
        MinecraftForge.EVENT_BUS.register(eventsHandler);
        FMLCommonHandler.instance().bus().register(eventsHandler);
        MinecraftForge.EVENT_BUS.register(this);
        CommandManager.init();
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        ModuleManager.sortByNameWidth();
    }

    /** Original Main.tick: once player+world exist, install the Netty packet handler. */
    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!packetHandlerInstalled
                && MinecraftAccess.INSTANCE.player() != null
                && MinecraftAccess.INSTANCE.world() != null) {
            new PacketChannelHandler(eventsHandler);
            packetHandlerInstalled = true;
        }
    }

    public static void removePacketHandler() {
        try {
            if (Minecraft.getMinecraft().getConnection() != null
                    && Minecraft.getMinecraft().getConnection().getNetworkManager().channel().pipeline().get("PacketHandler") != null) {
                Minecraft.getMinecraft().getConnection().getNetworkManager().channel().pipeline().remove("PacketHandler");
            }
        } catch (Exception ignored) {}
        packetHandlerInstalled = false;
    }
}

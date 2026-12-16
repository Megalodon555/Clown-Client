package clownclient.core;

import clownclient.ClownClient;
import clownclient.util.ChatUtil;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import net.minecraft.client.Minecraft;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;

/** Port of FAKkzxFA: installs itself before "packet_handler" in the Netty pipeline and
 *  forwards every packet to ClientCore.onPacket (return false = drop the packet). */
public class PacketChannelHandler extends ChannelDuplexHandler {

    public enum Side { IN, OUT }

    private final ClientCore eventHandler;

    public PacketChannelHandler(ClientCore eventHandler) {
        this.eventHandler = eventHandler;
        try {
            NetworkManager manager = Minecraft.getMinecraft().getConnection() == null ? null : Minecraft.getMinecraft().getConnection().getNetworkManager();
            if (manager != null) {
                manager.channel().pipeline().addBefore("packet_handler", "PacketHandler", this);
            }
        } catch (Exception e) {
            ChatUtil.error("Connection: Error on attaching");
            e.printStackTrace();
        }
    }

    @Override
    public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception {
        if (msg instanceof Packet) {
            ClownClient.packetCounter.eventSend((Packet<?>) msg);
            if (!eventHandler.onPacket(msg, Side.OUT)) return; // cancelled by a module
        }
        super.write(ctx, msg, promise);
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        if (msg instanceof Packet) {
            ClownClient.packetCounter.eventRead((Packet<?>) msg);
            if (!eventHandler.onPacket(msg, Side.IN)) return; // cancelled by a module
        }
        super.channelRead(ctx, msg);
    }
}

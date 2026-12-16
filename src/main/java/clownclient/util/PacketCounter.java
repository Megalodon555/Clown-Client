package clownclient.util;

import net.minecraft.network.Packet;

import java.util.ArrayDeque;
import java.util.Iterator;

/** Port of FAjajFjz: counts packets in the last second (read/send), used by the original HUD. */
public class PacketCounter {
    private final ArrayDeque<Long> readTimes = new ArrayDeque<>();
    private final ArrayDeque<Long> sendTimes = new ArrayDeque<>();

    public void eventRead(Packet<?> packet) {
        if (net.minecraft.client.Minecraft.getMinecraft().isCallingFromMinecraftThread()) {
            synchronized (readTimes) { readTimes.add(System.currentTimeMillis()); }
        }
    }

    public void eventSend(Packet<?> packet) {
        synchronized (sendTimes) { sendTimes.add(System.currentTimeMillis()); }
    }

    public int getValueRead() { return countInLastSecond(readTimes); }
    public int getValueSend() { return countInLastSecond(sendTimes); }
    public int getValue() { return getValueRead(); }

    private int countInLastSecond(ArrayDeque<Long> times) {
        long cutoff = System.currentTimeMillis() - 1000L;
        synchronized (times) {
            Iterator<Long> it = times.iterator();
            while (it.hasNext()) {
                if (it.next() < cutoff) it.remove(); else break;
            }
            return times.size();
        }
    }
}

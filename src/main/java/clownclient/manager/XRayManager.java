package clownclient.manager;

import java.util.ArrayList;
import java.util.List;

/** Port of ZkfakFJz + ZoxAJcJF: registry of blocks (id/meta + RGB) shown by XrayBypass / .xray command. */
public class XRayManager {

    public static class XRayBlockData {
        private int id;
        private int meta;
        private int red, green, blue;

        public XRayBlockData(int id, int meta, int red, int green, int blue) {
            this.id = id; this.meta = meta; this.red = red; this.green = green; this.blue = blue;
        }
        public int getId() { return id; }
        public int getMeta() { return meta; }
        public int getRed() { return red; }
        public int getGreen() { return green; }
        public int getBlue() { return blue; }
        public void setRed(int red) { this.red = red; }
        public void setGreen(int green) { this.green = green; }
        public void setBlue(int blue) { this.blue = blue; }
        public void setId(int id) { this.id = id; }
        public void setMeta(int meta) { this.meta = meta; }
    }

    private static final ArrayList<XRayBlockData> DATA = new ArrayList<>();

    public static void addData(XRayBlockData data) { DATA.add(data); }
    public static boolean removeData(XRayBlockData data) { return DATA.remove(data); }
    public static void clear() { DATA.clear(); }
    public static List<XRayBlockData> getData() { return DATA; }

    public static XRayBlockData getDataById(int id) {
        for (XRayBlockData d : DATA) if (d.getId() == id) return d;
        return null;
    }

    public static XRayBlockData getDataByMeta(int id, int meta) {
        for (XRayBlockData d : DATA) if (d.getId() == id && d.getMeta() == meta) return d;
        return null;
    }
}

package clownclient.setting;

/** Port of CMfajFAn(options, default). Fix vs original: setValue(String) now also updates index
 *  (original left index stale, so index-based branches desynced from the displayed value). */
public class ModeSetting {
    private final String name;
    private final String[] modes;
    private String value;
    private int index;

    public ModeSetting(String name, String[] modes, String def) {
        this.name = name;
        this.modes = modes;
        this.value = def;
        this.index = getIn(def);
    }

    public String getName() { return name; }
    public String[] getModes() { return modes; }
    public String getValue() { return value; }
    public int getIndex() { return index; }

    public void setValue(String value) {
        this.value = value;
        this.index = getIn(value);
    }

    public void setIndex(int index) {
        if (index < 0) index = 0;
        if (index >= modes.length) index = modes.length - 1;
        this.index = index;
        this.value = modes[index];
    }

    public void cycle() { setIndex((index + 1) % modes.length); }

    private int getIn(String def) {
        for (int i = 0; i < modes.length; i++) {
            if (modes[i].equalsIgnoreCase(def)) return i;
        }
        return 0;
    }
}

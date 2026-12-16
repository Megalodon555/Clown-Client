package clownclient.setting;

/** Port of JFksadjF. */
public class BooleanSetting {
    private final String name;
    private boolean state;

    public BooleanSetting(String name, boolean def) {
        this.name = name;
        this.state = def;
    }

    public String getName() { return name; }
    public boolean getState() { return state; }
    public void setState(boolean state) { this.state = state; }
    public void toggle() { this.state = !this.state; }
}

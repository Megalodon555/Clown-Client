package clownclient.util;

/** Single replacement for the original's four duplicated timer classes (DAKdffJASD, GAhjfahY, JFAKuzj, OjznJFna).
 *  Original mixed System.currentTimeMillis()/nanoTime inconsistently; unified on nanoTime ms. */
public class TimerUtil {
    private long lastMS;

    public TimerUtil() { this.lastMS = 0L; }

    public long getCurrentMS() { return System.nanoTime() / 1000000L; }
    public void reset() { this.lastMS = getCurrentMS(); }
    public void setLastMS(long lastMS) { this.lastMS = lastMS; }
    public long getLastMS() { return lastMS; }

    public boolean hasReached(long ms) { return getCurrentMS() - lastMS >= ms; }
    public boolean hasReached(float ms) { return hasReached((long) ms); }
    public boolean isDelayComplete(long ms) { return hasReached(ms); }
    public double convertToMS(double cps) { return cps == 0 ? 0 : 1000.0 / cps; }
}

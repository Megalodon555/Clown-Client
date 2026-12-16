package clownclient.util;

import net.minecraft.client.Minecraft;

import java.lang.reflect.Field;

/** Port of rf: reflection into Minecraft.timer (tickLength) and rightClickDelayTimer.
 *  Tries MCP and SRG field names so it works in dev and in the reobfuscated production jar. */
public final class GameTimerUtil {
    private GameTimerUtil() {}

    private static boolean warnedTimer;

    public static void updateTimer(float speed) {
        try {
            Object timer = getField(Minecraft.getMinecraft(), "timer", "field_71428_T");
            if (timer == null) return;
            // SRG for Timer.tickLength in 1.12.2 is field_194149_e (verified in output.tsrg);
            // field_79961_b does not exist there - that was why Timer silently failed in prod.
            Field f = findField(timer.getClass(), "tickLength", "field_194149_e", "field_79961_b");
            if (f == null) {
                if (!warnedTimer) { warnedTimer = true; System.out.println("[ClownClient] GameTimerUtil: tickLength field not found"); }
                return;
            }
            f.setAccessible(true);
            f.setFloat(timer, 1000.0f / (speed * 20.0f));
        } catch (Exception e) {
            if (!warnedTimer) { warnedTimer = true; System.out.println("[ClownClient] GameTimerUtil.updateTimer failed: " + e); }
        }
    }

    public static void rightClick(int delay) {
        try {
            Field f = findField(Minecraft.class, "rightClickDelayTimer", "field_71467_ac");
            if (f == null) return;
            f.setAccessible(true);
            f.setInt(Minecraft.getMinecraft(), delay);
        } catch (Exception ignored) {}
    }

    private static Object getField(Object target, String... names) throws Exception {
        Field f = findField(target.getClass(), names);
        if (f == null) return null;
        f.setAccessible(true);
        return f.get(target);
    }

    private static Field findField(Class<?> clazz, String... names) {
        for (String n : names) {
            try { return clazz.getDeclaredField(n); } catch (NoSuchFieldException ignored) {}
            Class<?> c = clazz.getSuperclass();
            while (c != null) {
                try { return c.getDeclaredField(n); } catch (NoSuchFieldException ignored) { c = c.getSuperclass(); }
            }
        }
        return null;
    }
}

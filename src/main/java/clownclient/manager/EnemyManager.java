package clownclient.manager;

import java.util.ArrayList;
import java.util.List;

/** Port of PpfaKFAz (enemy list used by .enemy command; messages kept from original). */
public class EnemyManager {
    private static final ArrayList<String> ENEMIES = new ArrayList<>();

    public static boolean addEnemy(String name) {
        if (!ENEMIES.contains(name)) { ENEMIES.add(name); return true; }
        return false;
    }

    public static boolean removeEnemy(String name) { return ENEMIES.remove(name); }

    public static void clear() { ENEMIES.clear(); }

    public static List<String> getEnemies() { return ENEMIES; }
    public static boolean isEnemy(String name) { return ENEMIES.contains(name); }
}

package cookie;

import java.util.Arrays;

public final class BaseSignals {
    private static final boolean[] VISIBLE = new boolean[11];

    static {
        Arrays.fill(VISIBLE, true);
    }

    private BaseSignals() {}

    public static void toggle(int type) {
        VISIBLE[type] = !VISIBLE[type];
    }

    public static void toggleActivityAndCaves() {
        boolean enabled = !(VISIBLE[9] && VISIBLE[10]);
        VISIBLE[9] = enabled;
        VISIBLE[10] = enabled;
    }

    public static boolean isVisible(int type) {
        return type < 0 || type >= VISIBLE.length || VISIBLE[type];
    }

    public static boolean isOn(String module) {
        return switch (module) {
            case "Server Sus" -> VISIBLE[0];
            case "Server Storage" -> VISIBLE[1];
            case "Server Redstone" -> VISIBLE[2];
            case "Server Custom Blocks" -> VISIBLE[3];
            case "Server Prime" -> VISIBLE[4];
            case "Server Portals" -> VISIBLE[5];
            case "Server Beds / Anchors" -> VISIBLE[6];
            case "Server Beacons" -> VISIBLE[7];
            case "Server Player Builds" -> VISIBLE[8];
            case "Server Activity & Caves" -> VISIBLE[9] && VISIBLE[10];
            default -> false;
        };
    }
}

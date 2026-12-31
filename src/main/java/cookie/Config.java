package cookie;

public class Config {
    public static int radius = 6, susAt = 6, primeAt = 20, online = 67, balance = 4200, textColor = 0;
    public static float speed = 2f;
    public static float flySpeed = 0.8f, lookDistance = 4;
    public static final int[] TEXT = {0xFFFFE9C4, 0xFFFFFFFF, 0xFF9BE07A, 0xFFFF9EC4};
    public static final String[] TEXT_NAMES = {"Cream", "White", "Mint", "Pink"};

    static <T> T next(T now, T[] list) {
        for (int i = 0; i < list.length; i++)
            if (list[i].equals(now)) return list[(i + 1) % list.length];
        return list[0];
    }
}

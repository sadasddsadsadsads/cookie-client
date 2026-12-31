package cookie;

import net.minecraft.client.gui.DrawContext;

public final class CookieUi {
    public static final int TEXT = 0xFFFFE9C4;
    public static final int MUTED = 0xFFB99A7D;
    public static final int MINT = 0xFF9BE07A;
    public static final int GOLD = 0xFFFFD27F;

    private CookieUi() {}

    public static void drawBackdrop(DrawContext context, int width, int height) {
        context.fill(0, 0, width, height, 0xF50B0807);
        int count = Math.max(8, width / 42);
        for (int i = 0; i < count; i++) {
            int x = Math.floorMod(i * 137 + 31, Math.max(1, width - 3));
            int y = Math.floorMod(i * 83 + 19, Math.max(1, height - 3));
            context.fill(x, y, x + 3, y + 3, 0x287E512F);
        }
    }

    public static void drawPanel(DrawContext context, int x, int y, int width, int height) {
        CookieButton.round(context, x + 3, y + 5, x + width + 3, y + height + 5, 12, 0xB8000000);
        CookieButton.round(context, x, y, x + width, y + height, 12, 0xFF80502F);
        CookieButton.round(context, x + 1, y + 1, x + width - 1, y + height - 1, 11, 0xF51B130F);
    }

    public static void drawCookie(DrawContext context, int x, int y, int size) {
        int cell = Math.max(1, size / 5);
        int[][] pixels = {
                {0, 1, 1, 1, 0},
                {1, 1, 1, 2, 1},
                {1, 2, 1, 1, 1},
                {1, 1, 1, 2, 1},
                {0, 1, 1, 1, 0}
        };
        for (int row = 0; row < pixels.length; row++)
            for (int column = 0; column < pixels[row].length; column++) {
                int pixel = pixels[row][column];
                if (pixel == 0) continue;
                int color = pixel == 2 ? 0xFF4A2918 : 0xFFD99A50;
                context.fill(x + column * cell, y + row * cell,
                        x + (column + 1) * cell, y + (row + 1) * cell, color);
            }
    }
}

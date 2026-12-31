package cookie;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class CookieMenu extends Screen {
    private static final String[] TITLES = {"Base Finding", "Camera", "HUD", "Cookie"};
    private static final String[][] MODULES = {
        {"Player ESP", "Sus Chunk", "Prime Sus Chunk", "Redstone Chunk", "Block ESP"},
        {"Free Look", "Freecam", "Fullbright", "Auto Sprint"},
        {"SMP HUD", "Coordinates", "FPS Counter", "Armor Status", "Keystrokes"},
        {}
    };
    private float open; // fade-in and slide

    public CookieMenu() { super(Text.literal("Cookie Client")); }

    private int column(int i) { return width / 2 - 208 + i * 106; }

    @Override
    protected void init() {
        for (int i = 0; i < MODULES.length; i++)
            for (int row = 0; row < MODULES[i].length; row++)
                button(i, row, MODULES[i][row], Keys.MODULES.get(MODULES[i][row]));
        button(3, 0, "Wardrobe", () -> client.setScreen(new CustomizeMenu()));
        button(3, 1, "PvP Bots", () -> client.setScreen(new BotMenu()));
        button(3, 3, "No Anti-Cheat", () -> client.setScreen(new CheatsMenu()));
        button(3, 4, "More", () -> client.setScreen(new CheatsMenu("More Modules",
                "Zoom", "Step Up", "Always Day", "Clock", "Waypoints", "Save Spot")));
        button(3, 2, "Cookie Guard", () -> { CookieClient.warningTicks = 100; close(); });
    }

    private void button(int col, int row, String name, Runnable click) {
        addDrawableChild(CookieButton.builder(Text.literal(name), b -> click.run())
                .dimensions(column(col) + 2, height / 2 - 52 + row * 24, 98, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        open = Math.min(1, open + delta * 0.15f);
        ctx.fill(0, 0, width, height, (int) (open * 140) << 24);
        int top = height / 2 - 80;
        CookieButton.round(ctx, width / 2 - 60, top - 34, width / 2 + 60, top - 8, 13, 0xFFD99A50);
        ctx.drawText(textRenderer, "Cookie Client", width / 2 - textRenderer.getWidth("Cookie Client") / 2, top - 25, 0xFF3B2314, false);
        for (int i = 0; i < TITLES.length; i++) {
            int x = column(i);
            CookieButton.round(ctx, x - 1, top - 1, x + 103, top + 157, 11, 0xFFD99A50);
            CookieButton.round(ctx, x, top, x + 102, top + 156, 10, 0xF52B1A10);
            ctx.drawCenteredTextWithShadow(textRenderer, TITLES[i], x + 51, top + 9, 0xFFFFD27F);
            ctx.fill(x + 12, top + 21, x + 90, top + 22, 0xFF8A572C);
        }
        ctx.drawCenteredTextWithShadow(textRenderer, "Left-click: on/off   Right-click: settings and key",
                width / 2, top + 164, 0xFFFFE9C4);
        super.render(ctx, mouseX, mouseY, delta);
    }
}

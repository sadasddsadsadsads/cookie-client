package cookie;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

public class CustomizeMenu extends Screen {
    public static SkinTextures skin;
    public static int color;
    public static boolean trail;
    public static final int[] COLORS = {0xF05A3620, 0xF02B160A, 0xF01F5C4A, 0xF07A2F55};
    private static final String[] NAMES = {"Cookie", "Double Choc", "Mint", "Strawberry"};
    private TextFieldWidget box;

    public CustomizeMenu() { super(Text.literal("Cookie Customize")); }

    @Override
    protected void init() {
        int x = width / 2 - 90, y = height / 2 - 60;
        box = addDrawableChild(new TextFieldWidget(textRenderer, x, y, 180, 20, Text.literal("Username")));
        box.setMaxLength(16);
        box.setPlaceholder(Text.literal("Type a username"));
        add("Wear Skin", x, y + 25, () -> wear(box.getText().trim()));
        add("My Own Skin", x, y + 50, () -> skin = null);
        addDrawableChild(CookieButton.builder(Text.literal("Colour: " + NAMES[color]), b -> {
            color = (color + 1) % COLORS.length;
            b.setMessage(Text.literal("Colour: " + NAMES[color]));
        }).dimensions(x, y + 75, 180, 20).build());
        addDrawableChild(CookieButton.builder(Text.literal("Crumb Trail: " + (trail ? "ON" : "OFF")), b -> {
            trail = !trail;
            b.setMessage(Text.literal("Crumb Trail: " + (trail ? "ON" : "OFF")));
        }).dimensions(x, y + 100, 180, 20).build());
        int rx = width / 2 + 100;
        side(rx, y, () -> "Hat: " + CookieHats.HATS[CookieHats.hat], () -> CookieHats.hat = (CookieHats.hat + 1) % CookieHats.HATS.length);
        side(rx, y + 25, () -> "Cookie: " + (CookieHats.cookie ? "ON" : "OFF"), () -> CookieHats.cookie ^= true);
        side(rx, y + 50, () -> "Shades: " + (CookieHats.shades ? "ON" : "OFF"), () -> CookieHats.shades ^= true);
        add("Back", x, y + 125, () -> client.setScreen(new CookieMenu()));
    }

    @Override
    public void render(net.minecraft.client.gui.DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, COLORS[color]);
        // chocolate chips around the edges
        for (int i = 0; i < 24; i++) {
            int cx = i % 2 == 0 ? 20 + (i * 17) % 60 : width - 30 - (i * 23) % 60;
            int cy = 15 + (i * 37) % Math.max(1, height - 30);
            ctx.fill(cx, cy, cx + 8, cy + 6, 0xFFD99A50);
            ctx.fill(cx + 2, cy + 2, cx + 5, cy + 4, 0xFF2B160A);
        }
        ctx.drawCenteredTextWithShadow(textRenderer, "Cookie Wardrobe", width / 2, height / 2 - 85, 0xFFFFE9C4);
        // 3D you: turns to follow your mouse
        net.minecraft.client.gui.screen.ingame.InventoryScreen.drawEntity(ctx,
                width / 2 - 200, height / 2 - 70, width / 2 - 100, height / 2 + 90,
                60, 0.0625F, mouseX, mouseY, client.player);
        super.render(ctx, mouseX, mouseY, delta);
    }

    private void add(String name, int x, int y, Runnable action) {
        addDrawableChild(CookieButton.builder(Text.literal(name), b -> action.run()).dimensions(x, y, 180, 20).build());
    }

    private void side(int x, int y, java.util.function.Supplier<String> label, Runnable click) {
        addDrawableChild(CookieButton.builder(Text.literal(label.get()), b -> {
            click.run();
            b.setMessage(Text.literal(label.get()));
        }).dimensions(x, y, 100, 20).build());
    }

    private void wear(String name) {
        if (!name.matches("[A-Za-z0-9_]{1,16}")) return;
        var mc = client;
        Util.getIoWorkerExecutor().execute(() ->
            mc.getApiServices().profileResolver().getProfileByName(name).ifPresent(profile ->
                mc.getSkinProvider().fetchSkinTextures(profile)
                        .thenAccept(found -> mc.execute(() -> found.ifPresent(s -> skin = s)))));
    }
}

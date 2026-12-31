package cookie;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

public class CustomizeMenu extends Screen {
    public static SkinTextures skin;
    public static int color;
    public static boolean trail;
    public static final int[] COLORS = {0xF05A3620, 0xF02B160A, 0xF01F5C4A, 0xF07A2F55};
    private static final String[] NAMES = {"Cookie", "Double Choc", "Mint", "Strawberry"};
    private TextFieldWidget box;
    private String status = "";
    private int panelX;
    private int panelY;
    private int panelWidth;
    private int panelHeight;
    private int controlsX;
    private int controlsWidth;
    private final Screen back;

    public CustomizeMenu() {
        this(new CookieMenu());
    }

    public CustomizeMenu(Screen back) {
        super(Text.literal("Cookie Customize"));
        this.back = back;
    }

    @Override
    protected void init() {
        panelWidth = Math.min(720, width - 24);
        panelHeight = Math.min(420, height - 24);
        panelX = (width - panelWidth) / 2;
        panelY = (height - panelHeight) / 2;
        boolean showPreview = panelWidth >= 500;
        controlsX = panelX + (showPreview ? 200 : 18);
        controlsWidth = panelWidth - (showPreview ? 220 : 36);
        int buttonGap = 8;
        int halfWidth = (controlsWidth - buttonGap) / 2;
        int y = panelY + 62;

        box = addDrawableChild(new TextFieldWidget(textRenderer, controlsX, y,
                controlsWidth, 22, Text.literal("Username")));
        box.setMaxLength(16);
        box.setPlaceholder(Text.literal("Type a username"));

        add("Wear Skin", controlsX, y + 27, halfWidth, 24, () -> wear(box.getText().trim()));
        add("My Own Skin", controlsX + halfWidth + buttonGap, y + 27, halfWidth, 24, () -> {
            skin = null;
            status = "Using your own skin.";
        });
        addDrawableChild(CookieButton.builder(Text.literal("Colour: " + NAMES[color]), b -> {
            color = (color + 1) % COLORS.length;
            b.setMessage(Text.literal("Colour: " + NAMES[color]));
        }).dimensions(controlsX, y + 55, halfWidth, 24).build());
        addDrawableChild(CookieButton.builder(Text.literal("Crumb Trail: " + (trail ? "ON" : "OFF")), b -> {
            trail = !trail;
            b.setMessage(Text.literal("Crumb Trail: " + (trail ? "ON" : "OFF")));
        }).dimensions(controlsX + halfWidth + buttonGap, y + 55, halfWidth, 24).build());
        side(controlsX, y + 83, halfWidth, () -> "Hat: " + CookieHats.HATS[CookieHats.hat],
                () -> CookieHats.hat = (CookieHats.hat + 1) % CookieHats.HATS.length);
        side(controlsX + halfWidth + buttonGap, y + 83, halfWidth,
                () -> "Cookie: " + (CookieHats.cookie ? "ON" : "OFF"), () -> CookieHats.cookie ^= true);
        side(controlsX, y + 111, halfWidth, () -> "Shades: " + (CookieHats.shades ? "ON" : "OFF"),
                () -> CookieHats.shades ^= true);
        add("Back", controlsX + halfWidth + buttonGap, y + 111, halfWidth, 24,
                () -> client.setScreen(back));
    }

    @Override
    public void render(net.minecraft.client.gui.DrawContext ctx, int mouseX, int mouseY, float delta) {
        CookieUi.drawBackdrop(ctx, width, height);
        CookieUi.drawPanel(ctx, panelX, panelY, panelWidth, panelHeight);
        CookieUi.drawCookie(ctx, panelX + 18, panelY + 16, 20);
        ctx.drawTextWithShadow(textRenderer, "Cookie wardrobe", panelX + 50, panelY + 16, CookieUi.TEXT);
        ctx.drawTextWithShadow(textRenderer, "Make your character feel at home.", panelX + 50,
                panelY + 33, CookieUi.MUTED);
        ctx.fill(panelX + 16, panelY + 58, panelX + panelWidth - 16, panelY + 59, 0xFF49301F);
        if (panelWidth >= 500) {
            CookieButton.round(ctx, panelX + 18, panelY + 74, panelX + 180, panelY + panelHeight - 18,
                    8, 0xFF241912);
            ctx.drawCenteredTextWithShadow(textRenderer, "PREVIEW", panelX + 99, panelY + 83, CookieUi.GOLD);
            if (client.player != null) {
                net.minecraft.client.gui.screen.ingame.InventoryScreen.drawEntity(ctx,
                        panelX + 38, panelY + 105, panelX + 158, panelY + panelHeight - 36,
                        52, 0.0625F, mouseX, mouseY, client.player);
            } else {
                ctx.drawCenteredTextWithShadow(textRenderer, "Join a world to preview",
                        panelX + 99, panelY + 150, CookieUi.MUTED);
            }
        }
        if (!status.isEmpty())
            ctx.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(status, controlsWidth),
                    controlsX, panelY + panelHeight - 17, CookieUi.MUTED);
        super.render(ctx, mouseX, mouseY, delta);
    }

    private void add(String name, int x, int y, int buttonWidth, int buttonHeight, Runnable action) {
        addDrawableChild(CookieButton.builder(Text.literal(name), b -> action.run())
                .dimensions(x, y, buttonWidth, buttonHeight).build());
    }

    private void side(int x, int y, int buttonWidth,
                      java.util.function.Supplier<String> label, Runnable click) {
        addDrawableChild(CookieButton.builder(Text.literal(label.get()), b -> {
            click.run();
            b.setMessage(Text.literal(label.get()));
        }).dimensions(x, y, buttonWidth, 24).build());
    }

    private void wear(String name) {
        if (!name.matches("[A-Za-z0-9_]{1,16}")) {
            status = "Enter a valid Minecraft username.";
            return;
        }
        status = "Looking up " + name + "...";
        var mc = client;
        Util.getIoWorkerExecutor().execute(() -> {
            var profile = mc.getApiServices().profileResolver().getProfileByName(name);
            if (profile.isEmpty()) {
                mc.execute(() -> status = "Couldn't find that username.");
                return;
            }
            mc.getSkinProvider().fetchSkinTextures(profile.get()).thenAccept(found -> mc.execute(() -> {
                if (found.isPresent()) {
                    skin = found.get();
                    status = "Skin loaded for " + name + ".";
                } else {
                    status = "No skin was found for that username.";
                }
            })).exceptionally(exception -> {
                mc.execute(() -> status = "Skin lookup failed.");
                return null;
            });
        });
    }
}

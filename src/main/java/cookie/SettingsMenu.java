package cookie;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.*;
import java.util.function.Supplier;

public class SettingsMenu extends Screen {
    record Option(Supplier<String> label, Runnable change) {}
    private final Screen back;
    private final String name;
    private boolean waiting;
    private final List<Option> options;
    private int panelX;
    private int panelY;
    private int panelWidth;
    private int panelHeight;

    private SettingsMenu(Screen back, String name, List<Option> options) {
        super(Text.literal(name));
        this.name = name;
        this.back = back;
        this.options = options;
    }

    // called when a module button is right-clicked
    public static void openFor(String module) {
        List<Option> o = new ArrayList<>();
        Option range = new Option(() -> "Scan range: " + Config.radius + " chunks",
                () -> Config.radius = Config.next(Config.radius, new Integer[]{2, 4, 6, 8, 10}));
        if (module.startsWith("Player ESP") || module.startsWith("Redstone") || module.startsWith("Block ESP"))
            o.add(range);
        if (module.equals("Block ESP"))
            o.add(new Option(() -> "Configure block list", () -> {
                MinecraftClient c = MinecraftClient.getInstance();
                c.setScreen(new BlockEspMenu(c.currentScreen));
            }));
        if (module.startsWith("Sus Chunk")) {
            o.add(range);
            o.add(new Option(() -> "Sus at: " + Config.susAt + " blocks", () -> Config.susAt = Config.next(Config.susAt, new Integer[]{3, 6, 10, 15})));
        }
        if (module.startsWith("Prime")) {
            o.add(range);
            o.add(new Option(() -> "Prime at: " + Config.primeAt + " blocks", () -> Config.primeAt = Config.next(Config.primeAt, new Integer[]{20, 30, 50})));
        }
        if (module.startsWith("Freecam"))
            o.add(new Option(() -> "Fly speed: " + Config.flySpeed, () -> Config.flySpeed = Config.next(Config.flySpeed, new Float[]{0.3f, 0.8f, 1.5f, 3f})));
        if (module.startsWith("Free Look"))
            o.add(new Option(() -> "Camera distance: " + Config.lookDistance, () -> Config.lookDistance = Config.next(Config.lookDistance, new Float[]{2f, 4f, 6f, 10f})));
        if (module.startsWith("SMP HUD")) {
            o.add(new Option(() -> "Players online: " + Config.online, () -> Config.online = Config.next(Config.online, new Integer[]{12, 67, 250, 999})));
            o.add(new Option(() -> "Balance: $" + Config.balance + "K", () -> Config.balance = Config.next(Config.balance, new Integer[]{50, 4200, 25000, 999999})));
        }
        if (module.startsWith("SMP HUD") || module.startsWith("Coordinates") || module.startsWith("FPS")
                || module.startsWith("Armor") || module.startsWith("Keystrokes"))
            o.add(new Option(() -> "Text color: " + Config.TEXT_NAMES[Config.textColor], () -> Config.textColor = (Config.textColor + 1) % Config.TEXT.length));
        if (module.equals("Speed"))
            o.add(new Option(() -> "Speed: " + Config.speed + "x", () -> Config.speed = Config.next(Config.speed, new Float[]{1.5f, 2f, 3f, 5f})));
        String name = Keys.MODULES.keySet().stream().filter(module::startsWith).findFirst().orElse(null);
        if (name == null) return;
        MinecraftClient c = MinecraftClient.getInstance();
        c.setScreen(new SettingsMenu(c.currentScreen, name, o));
    }

    @Override
    protected void init() {
        panelWidth = Math.min(440, width - 24);
        panelHeight = Math.min(height - 24, Math.max(220, 150 + options.size() * 34));
        panelX = (width - panelWidth) / 2;
        panelY = (height - panelHeight) / 2;
        boolean compact = panelHeight < 260;
        int buttonWidth = panelWidth - 40;
        int buttonHeight = compact ? 20 : 25;
        int rowSpacing = compact ? 22 : 32;
        int y = panelY + (compact ? 66 : 75);
        for (Option option : options) {
            addDrawableChild(CookieButton.builder(Text.literal(option.label().get()), b -> {
                option.change().run();
                b.setMessage(Text.literal(option.label().get()));
            }).dimensions(panelX + 20, y, buttonWidth, buttonHeight).build());
            y += rowSpacing;
        }
        String key = waiting ? "Press a key (Esc = none)" : "Key: " + Keys.keyName(name);
        addDrawableChild(CookieButton.builder(Text.literal(key), b -> {
            waiting = true;
            clearAndInit();
        }).dimensions(panelX + 20, y, buttonWidth, buttonHeight).build());
        addDrawableChild(CookieButton.builder(Text.literal("Back"), b -> client.setScreen(back))
                .dimensions(panelX + 20, panelY + panelHeight - 35, buttonWidth, 23).build());
    }

    @Override
    public boolean keyPressed(net.minecraft.client.input.KeyInput input) {
        if (!waiting) return super.keyPressed(input);
        if (input.key() == 256) Keys.BOUND.remove(name); // Esc
        else Keys.BOUND.put(name, input.key());
        waiting = false;
        clearAndInit();
        return true;
    }

    @Override
    public void render(net.minecraft.client.gui.DrawContext ctx, int mouseX, int mouseY, float delta) {
        CookieUi.drawBackdrop(ctx, width, height);
        CookieUi.drawPanel(ctx, panelX, panelY, panelWidth, panelHeight);
        CookieUi.drawCookie(ctx, panelX + 18, panelY + 17, 20);
        ctx.drawTextWithShadow(textRenderer, name, panelX + 50, panelY + 17, CookieUi.TEXT);
        ctx.drawTextWithShadow(textRenderer, "Settings and key binding", panelX + 50, panelY + 34,
                CookieUi.MUTED);
        ctx.fill(panelX + 16, panelY + 60, panelX + panelWidth - 16, panelY + 61, 0xFF49301F);
        ctx.drawTextWithShadow(textRenderer, waiting ? "PRESS A KEY" : "OPTIONS",
                panelX + 20, panelY + 63, CookieUi.GOLD);
        if (options.isEmpty())
            ctx.drawCenteredTextWithShadow(textRenderer, "No extra options for this module.",
                    width / 2, panelY + 91, CookieUi.MUTED);
        super.render(ctx, mouseX, mouseY, delta);
    }
}

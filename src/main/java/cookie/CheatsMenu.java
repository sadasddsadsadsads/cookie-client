package cookie;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class CheatsMenu extends Screen {
    private final Screen back;
    private final String[] names;
    private int panelX;
    private int panelY;
    private int panelWidth;
    private int panelHeight;

    public CheatsMenu() {
        this(new CookieMenu(), "No Anti-Cheat", "Fly", "Boat Fly", "No Clip", "Speed");
    }

    public CheatsMenu(Screen back) {
        this(back, "No Anti-Cheat", "Fly", "Boat Fly", "No Clip", "Speed");
    }

    public CheatsMenu(Screen back, String title, String... names) {
        super(Text.literal(title));
        this.back = back;
        this.names = names;
    }

    @Override
    protected void init() {
        panelWidth = Math.min(460, width - 24);
        panelHeight = Math.min(height - 24, Math.max(230, 126 + names.length * 31));
        panelX = (width - panelWidth) / 2;
        panelY = (height - panelHeight) / 2;
        int buttonWidth = panelWidth - 40;
        int rowSpacing = Math.min(31, (panelHeight - 112) / Math.max(1, names.length));
        int rowHeight = Math.min(25, rowSpacing - 3);
        for (int i = 0; i < names.length; i++) {
            String name = names[i];
            addDrawableChild(CookieButton.builder(Text.literal(name), b -> Keys.MODULES.get(name).run())
                    .dimensions(panelX + 20, panelY + 72 + i * rowSpacing, buttonWidth, rowHeight).build());
        }
        addDrawableChild(CookieButton.builder(Text.literal("Back"), b -> client.setScreen(back))
                .dimensions(panelX + 20, panelY + panelHeight - 35, buttonWidth, 23).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        CookieUi.drawBackdrop(ctx, width, height);
        CookieUi.drawPanel(ctx, panelX, panelY, panelWidth, panelHeight);
        CookieUi.drawCookie(ctx, panelX + 18, panelY + 16, 20);
        ctx.drawTextWithShadow(textRenderer, title, panelX + 50, panelY + 16, CookieUi.TEXT);
        ctx.drawTextWithShadow(textRenderer, "Local tools and movement options", panelX + 50,
                panelY + 33, CookieUi.MUTED);
        ctx.fill(panelX + 16, panelY + 58, panelX + panelWidth - 16, panelY + 59, 0xFF49301F);
        if (panelHeight >= 250)
            ctx.drawTextWithShadow(textRenderer, "CLICK TO TOGGLE  •  RIGHT-CLICK FOR SETTINGS",
                    panelX + 20, panelY + panelHeight - 54, CookieUi.MUTED);
        super.render(ctx, mouseX, mouseY, delta);
    }
}

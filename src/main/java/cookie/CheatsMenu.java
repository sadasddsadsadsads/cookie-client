package cookie;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class CheatsMenu extends Screen {
    private final String[] names;

    public CheatsMenu() { this("No Anti-Cheat", "Fly", "Boat Fly", "No Clip", "Speed"); }

    public CheatsMenu(String title, String... names) {
        super(Text.literal(title));
        this.names = names;
    }

    @Override
    protected void init() {
        for (int i = 0; i < names.length; i++) {
            String name = names[i];
            addDrawableChild(CookieButton.builder(Text.literal(name), b -> Keys.MODULES.get(name).run())
                    .dimensions(width / 2 - 90, height / 2 - 60 + i * 24, 180, 20).build());
        }
        addDrawableChild(CookieButton.builder(Text.literal("Back"), b -> client.setScreen(new CookieMenu()))
                .dimensions(width / 2 - 90, height / 2 + 86, 180, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        CookieButton.round(ctx, width / 2 - 105, height / 2 - 95, width / 2 + 105, height / 2 + 112, 14, 0xF52B1A10);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 80, 0xFF9BE07A);
        super.render(ctx, mouseX, mouseY, delta);
    }
}

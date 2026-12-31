package cookie;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;
import java.util.function.Consumer;

public class CookieButton extends ClickableWidget {
    private final Consumer<CookieButton> action;

    private CookieButton(int x, int y, int w, int h, Text text, Consumer<CookieButton> action) {
        super(x, y, w, h, text);
        this.action = action;
    }

    public static Builder builder(Text text, Consumer<CookieButton> action) { return new Builder(text, action); }

    public static class Builder {
        private final Text text;
        private final Consumer<CookieButton> action;
        private int x, y, w, h;
        private Builder(Text text, Consumer<CookieButton> action) { this.text = text; this.action = action; }
        public Builder dimensions(int x, int y, int w, int h) { this.x = x; this.y = y; this.w = w; this.h = h; return this; }
        public CookieButton build() { return new CookieButton(x, y, w, h, text, action); }
    }

    // a rectangle with smooth rounded corners
    public static void round(DrawContext ctx, int x1, int y1, int x2, int y2, int r, int color) {
        for (int y = y1; y < y2; y++) {
            int edge = Math.min(y - y1, y2 - 1 - y);
            int cut = edge >= r ? 0 : r - (int) Math.round(Math.sqrt(r * r - (r - edge) * (r - edge)));
            ctx.fill(x1 + cut, y, x2 - cut, y + 1, color);
        }
    }

    @Override
    protected void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
        int x = getX(), y = getY();
        String name = getMessage().getString();
        boolean module = Keys.MODULES.containsKey(name), on = Keys.isOn(name);
        int back = on ? 0xFFD99A50 : module ? 0xFF4A2E1C : 0xFF8A572C;
        round(ctx, x, y, x + width, y + height, 7, isHovered() ? 0xFFFFE9C4 : back);
        round(ctx, x + 1, y + 1, x + width - 1, y + height - 1, 6, back);
        var font = MinecraftClient.getInstance().textRenderer;
        ctx.drawText(font, getMessage(), x + (width - font.getWidth(getMessage())) / 2, y + (height - 8) / 2,
                on ? 0xFF2B160A : 0xFFFFE9C4, false);
    }

    @Override
    public void onClick(Click click, boolean doubled) {
        if (click.button() == 1) SettingsMenu.openFor(getMessage().getString());
        else action.accept(this);
    }

    @Override
    protected boolean isValidClickButton(net.minecraft.client.input.MouseInput input) {
        return input.button() == 0 || input.button() == 1;
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) { appendDefaultNarrations(builder); }
}

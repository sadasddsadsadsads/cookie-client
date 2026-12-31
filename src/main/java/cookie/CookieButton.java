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
    private boolean selected;
    private final boolean alignLeft;

    private CookieButton(int x, int y, int w, int h, Text text, Consumer<CookieButton> action,
                         boolean selected, boolean alignLeft) {
        super(x, y, w, h, text);
        this.action = action;
        this.selected = selected;
        this.alignLeft = alignLeft;
    }

    public static Builder builder(Text text, Consumer<CookieButton> action) { return new Builder(text, action); }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    public static class Builder {
        private final Text text;
        private final Consumer<CookieButton> action;
        private int x, y, w, h;
        private boolean selected;
        private boolean alignLeft;
        private Builder(Text text, Consumer<CookieButton> action) { this.text = text; this.action = action; }
        public Builder dimensions(int x, int y, int w, int h) { this.x = x; this.y = y; this.w = w; this.h = h; return this; }
        public Builder selected(boolean selected) { this.selected = selected; return this; }
        public Builder alignLeft() { this.alignLeft = true; return this; }
        public CookieButton build() { return new CookieButton(x, y, w, h, text, action, selected, alignLeft); }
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
        boolean module = Keys.MODULES.containsKey(name);
        boolean on = module && Keys.isOn(name);
        int border = isHovered() ? 0xFFFFD27F : selected ? 0xFFD99A50 : 0xFF60402A;
        int back = selected ? 0xFF3D2819 : on ? 0xFF29321F : 0xFF211813;
        round(ctx, x, y, x + width, y + height, 7, border);
        round(ctx, x + 1, y + 1, x + width - 1, y + height - 1, 6, back);
        var font = MinecraftClient.getInstance().textRenderer;
        int textX = alignLeft ? x + 10 : x + (width - font.getWidth(getMessage())) / 2;
        if (module) textX = alignLeft ? x + 10 : x + (width - 28 - font.getWidth(getMessage())) / 2;
        ctx.drawText(font, getMessage(), textX, y + (height - 8) / 2, 0xFFFFE9C4, false);
        if (module) {
            String state = on ? "ON" : "OFF";
            int stateColor = on ? 0xFF9BE07A : 0xFFB99A7D;
            round(ctx, x + width - 29, y + (height - 14) / 2, x + width - 5, y + (height + 14) / 2,
                    5, on ? 0xFF445B35 : 0xFF3D3026);
            ctx.drawCenteredTextWithShadow(font, state, x + width - 17, y + (height - 8) / 2, stateColor);
        }
    }

    @Override
    public void onClick(Click click, boolean doubled) {
        if (click.button() == 1) {
            if (Keys.MODULES.containsKey(getMessage().getString()))
                SettingsMenu.openFor(getMessage().getString());
        } else {
            action.accept(this);
        }
    }

    @Override
    protected boolean isValidClickButton(net.minecraft.client.input.MouseInput input) {
        return input.button() == 0 || input.button() == 1;
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) { appendDefaultNarrations(builder); }
}

package cookie;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.List;

public class CookieMenu extends Screen {
    private static final String[] CATEGORIES = {"Base finding", "Camera", "HUD", "Extras"};
    private static final String[] NAV_LABELS = {"Find", "Camera", "HUD", "Extras"};
    private static final String[] CATEGORY_HINTS = {
            "Explore chunks and find points of interest.",
            "Tune movement and control how you look around.",
            "Choose the information shown on your screen.",
            "Personalize your cookie and open extra tools."
    };

    private int category;
    private int page;
    private int panelX;
    private int panelY;
    private int panelWidth;
    private int panelHeight;
    private int contentX;
    private int contentWidth;
    private int listTop;
    private int rowSpacing;
    private int visibleItems;
    private List<Entry> entries = List.of();
    private List<Entry> visibleEntries = List.of();

    private record Entry(String name, String description, Runnable action) {}

    public CookieMenu() {
        super(Text.literal("Cookie Client"));
    }

    @Override
    protected void init() {
        panelWidth = Math.min(780, width - 24);
        panelHeight = Math.min(440, height - 24);
        panelX = (width - panelWidth) / 2;
        panelY = (height - panelHeight) / 2;
        int sidebarWidth = Math.min(156, Math.max(84, panelWidth / 4));
        contentX = panelX + sidebarWidth + 25;
        contentWidth = panelX + panelWidth - 18 - contentX;

        int navSpacing = panelHeight < 300 ? 31 : 37;
        for (int i = 0; i < CATEGORIES.length; i++) {
            int index = i;
            addDrawableChild(CookieButton.builder(Text.literal(NAV_LABELS[i]),
                            button -> selectCategory(index))
                    .dimensions(panelX + 12, panelY + 78 + i * navSpacing, sidebarWidth - 20, 29)
                    .selected(i == category).alignLeft().build());
        }

        entries = entriesFor(category);
        listTop = panelY + 111;
        int listBottom = panelY + panelHeight - 55;
        visibleItems = Math.max(1, Math.min(5, (listBottom - listTop) / 48));
        rowSpacing = Math.max(35, (listBottom - listTop) / visibleItems);
        int pageCount = Math.max(1, (entries.size() + visibleItems - 1) / visibleItems);
        page = Math.min(page, pageCount - 1);
        int start = page * visibleItems;
        visibleEntries = entries.subList(start, Math.min(entries.size(), start + visibleItems));

        for (int i = 0; i < visibleEntries.size(); i++) {
            Entry entry = visibleEntries.get(i);
            int y = listTop + i * rowSpacing;
            addDrawableChild(CookieButton.builder(Text.literal(entry.name()), button -> entry.action().run())
                    .dimensions(contentX, y, contentWidth, 25).alignLeft().build());
        }

        if (page > 0) {
            addDrawableChild(CookieButton.builder(Text.literal("Previous"), button -> {
                        page--;
                        clearAndInit();
                    }).dimensions(contentX, panelY + panelHeight - 43, 82, 22).build());
        }
        if (page + 1 < pageCount) {
            addDrawableChild(CookieButton.builder(Text.literal("Next"), button -> {
                        page++;
                        clearAndInit();
                    }).dimensions(panelX + panelWidth - 100, panelY + panelHeight - 43, 82, 22).build());
        }
    }

    private void selectCategory(int index) {
        category = index;
        page = 0;
        clearAndInit();
    }

    private List<Entry> entriesFor(int index) {
        return switch (index) {
            case 0 -> List.of(
                    module("Player ESP", "Highlights players around you."),
                    module("Sus Chunk", "Flags chunks with underground block entities."),
                    module("Prime Sus Chunk", "Uses a higher threshold for chunk markers."),
                    module("Redstone Chunk", "Finds redstone components in scanned chunks."),
                    module("Block ESP", "Mark chosen blocks; right-click for settings.")
            );
            case 1 -> List.of(
                    module("Free Look", "Look around without turning your movement."),
                    module("Freecam", "Move the camera independently."),
                    module("Fullbright", "Make dark areas easier to see."),
                    module("Auto Sprint", "Keep sprint active while moving.")
            );
            case 2 -> List.of(
                    module("SMP HUD", "Show the configured server-style HUD."),
                    module("Coordinates", "Display your current coordinates."),
                    module("FPS Counter", "Show your current frame rate."),
                    module("Armor Status", "Keep armor durability in view."),
                    module("Keystrokes", "Show movement keys on screen.")
            );
            default -> List.of(
                    new Entry("Wardrobe", "Preview your character and change its style.",
                            () -> client.setScreen(new CustomizeMenu(this))),
                    new Entry("PvP Bots", "Spawn practice dummies in a local world.",
                                    () -> client.setScreen(new BotMenu(this))),
                    new Entry("Cookie Guard", "Show the Cookie Guard demo notification.", () -> {
                        CookieClient.warningTicks = 100;
                        close();
                    }),
                    new Entry("No Anti-Cheat", "Open the local movement tools.", () ->
                            client.setScreen(new CheatsMenu(this))),
                    new Entry("More Modules", "Open zoom, waypoints, time, and movement tools.", () ->
                            client.setScreen(new CheatsMenu(this, "More Modules",
                                    "Zoom", "Step Up", "Always Day", "Clock", "Waypoints", "Save Spot"))
                    )
            );
        };
    }

    private static Entry module(String name, String description) {
        return new Entry(name, description, Keys.MODULES.get(name));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        CookieUi.drawBackdrop(context, width, height);
        CookieUi.drawPanel(context, panelX, panelY, panelWidth, panelHeight);
        CookieUi.drawCookie(context, panelX + 18, panelY + 16, 20);
        context.drawTextWithShadow(textRenderer, "Cookie Client", panelX + 50, panelY + 16, CookieUi.TEXT);
        context.drawTextWithShadow(textRenderer, "A warm little control panel", panelX + 50, panelY + 32,
                CookieUi.MUTED);
        context.fill(panelX + 15, panelY + 59, panelX + panelWidth - 15, panelY + 60, 0xFF49301F);

        context.drawTextWithShadow(textRenderer, "CATEGORIES", panelX + 18, panelY + 67, CookieUi.MUTED);
        int active = (int) entries.stream().filter(entry -> Keys.MODULES.containsKey(entry.name())
                && Keys.isOn(entry.name())).count();
        context.drawTextWithShadow(textRenderer, CATEGORIES[category].toUpperCase(),
                contentX, panelY + 67, CookieUi.GOLD);
        String activeLabel = active + " ACTIVE";
        context.drawTextWithShadow(textRenderer, activeLabel,
                panelX + panelWidth - 18 - textRenderer.getWidth(activeLabel), panelY + 67, CookieUi.MINT);
        String hint = textRenderer.trimToWidth(CATEGORY_HINTS[category], contentWidth);
        context.drawTextWithShadow(textRenderer, hint, contentX, panelY + 84, CookieUi.MUTED);

        for (int i = 0; i < visibleEntries.size(); i++) {
            Entry entry = visibleEntries.get(i);
            int descriptionY = listTop + i * rowSpacing + 29;
            String description = textRenderer.trimToWidth(entry.description(), contentWidth - 4);
            context.drawTextWithShadow(textRenderer, description, contentX + 2, descriptionY, CookieUi.MUTED);
        }

        int pageCount = Math.max(1, (entries.size() + visibleItems - 1) / visibleItems);
        String pageText = (page + 1) + " / " + pageCount;
        context.drawTextWithShadow(textRenderer, pageText,
                panelX + panelWidth - 18 - textRenderer.getWidth(pageText), panelY + panelHeight - 37,
                CookieUi.MUTED);
        context.drawTextWithShadow(textRenderer, "Click to toggle  •  Right-click for settings",
                contentX, panelY + panelHeight - 19, CookieUi.MUTED);
        super.render(context, mouseX, mouseY, delta);
    }
}

package cookie;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.List;

public class CookieMenu extends Screen {
    private static final String[] CATEGORIES = {"Base finding", "Visuals", "PvP Coach", "Camera", "HUD", "Extras"};
    private static final String[] NAV_LABELS = {"Find", "Visuals", "PvP", "Camera", "HUD", "Extras"};
    private static final String[] CATEGORY_HINTS = {
            "Filter local and server-authorized underground signals.",
            "Tune your markers, labels, and HUD visuals.",
            "Practice and coaching readouts only; no automated combat.",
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
                    module("Sus Chunk", "Flags chunks with underground block entities."),
                    module("Prime Sus Chunk", "Uses a higher threshold for chunk markers."),
                    module("Redstone Chunk", "Finds redstone components in scanned chunks."),
                    module("Server Sus", "Show server-authorized Sus chunk markers."),
                    module("Server Prime", "Show high-signal server chunk markers."),
                    module("Server Redstone", "Show server redstone detections."),
                    module("Server Storage", "Show underground container detections."),
                    module("Server Custom Blocks", "Show your selected server block targets."),
                    module("Server Portals", "Show underground portal detections."),
                    module("Server Beds / Anchors", "Show beds and respawn anchors."),
                    module("Server Beacons", "Show underground beacons."),
                    module("Server Player Builds", "Show underground build-density estimates."),
                    module("Server Activity & Caves", "Show recent edits and cavity heuristics.")
            );
            case 1 -> List.of(
                    module("Player ESP", "Highlights local-world practice entities."),
                    module("Server Markers", "Show or hide server-provided markers."),
                    module("Dropped Item Labels", "Label nearby dropped items you can see."),
                    module("Block ESP", "Mark chosen blocks; right-click for settings."),
                    module("Chunk Marker Shapes", "Show or hide colored world marker shapes."),
                    module("Waypoints", "Pin saved local-world locations."),
                    module("Compass HUD", "Show your facing direction."),
                    module("Armor & Effects", "Show armor durability and active effects."),
                    module("Attack Cooldown", "Display your current attack cooldown."),
                    module("Keystrokes + CPS", "Show movement keys and recent attack rate.")
            );
            case 2 -> List.of(
                    module("Sword Coach", "Show sword-hand and timing information."),
                    module("Crystal Coach", "Count crystals and obsidian; never places them."),
                    module("Axe Coach", "Show your main-hand and offhand setup."),
                    module("Mace Coach", "Show fall distance for practice timing."),
                    module("Bow Coach", "Show bow draw state and held item."),
                    module("Attack Timing", "Show attack cooldown percentage."),
                    module("Combat Loadout", "Summarize armor and active effects.")
            );
            case 3 -> List.of(
                    module("Free Look", "Look around without turning your movement."),
                    module("Freecam", "Move the camera independently."),
                    module("Fullbright", "Make dark areas easier to see."),
                    module("Auto Sprint", "Keep sprint active while moving.")
            );
            case 4 -> List.of(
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

package cookie;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class BlockCatalogMenu extends Screen {
    private static final int MAX_ROWS = 10;
    private final Screen back;
    private final List<CookieButton> rows = new ArrayList<>();
    private List<Identifier> allBlocks = List.of();
    private List<Identifier> filtered = List.of();
    private TextFieldWidget search;
    private int page;
    private int visibleRows;
    private int panelX;
    private int panelY;
    private int panelWidth;
    private int panelHeight;
    private String status = "";

    public BlockCatalogMenu(Screen back) {
        super(Text.literal("Block ESP catalog"));
        this.back = back;
    }

    @Override
    protected void init() {
        rows.clear();
        panelWidth = Math.min(720, width - 24);
        panelHeight = Math.min(440, height - 20);
        panelX = (width - panelWidth) / 2;
        panelY = (height - panelHeight) / 2;
        allBlocks = Registries.BLOCK.getIds().stream()
                .filter(id -> !Registries.BLOCK.get(id).getDefaultState().isAir())
                .sorted(Comparator.comparing(Identifier::toString))
                .toList();

        int innerX = panelX + 18;
        int innerWidth = panelWidth - 36;
        search = addDrawableChild(new TextFieldWidget(textRenderer, innerX, panelY + 61,
                innerWidth, 22, Text.literal("Search blocks")));
        search.setMaxLength(64);
        search.setPlaceholder(Text.literal("Search by name or ID"));
        search.setChangedListener(value -> {
            page = 0;
            updateFilter();
            updateRows();
        });

        visibleRows = Math.max(1, Math.min(MAX_ROWS, (panelHeight - 175) / 25));
        int rowTop = panelY + 92;
        for (int i = 0; i < visibleRows; i++) {
            int row = i;
            CookieButton button = CookieButton.builder(Text.empty(), clicked -> toggleTarget(row))
                    .dimensions(innerX, rowTop + i * 25, innerWidth, 22).build();
            rows.add(addDrawableChild(button));
        }

        addDrawableChild(CookieButton.builder(Text.literal("Previous"), button -> changePage(-1))
                .dimensions(innerX, panelY + panelHeight - 61, 92, 22).build());
        addDrawableChild(CookieButton.builder(Text.literal("Next"), button -> changePage(1))
                .dimensions(panelX + panelWidth - 110, panelY + panelHeight - 61, 92, 22).build());
        addDrawableChild(CookieButton.builder(Text.literal("Back"), button -> client.setScreen(back))
                .dimensions(panelX + panelWidth / 2 - 70, panelY + panelHeight - 31, 140, 22).build());

        updateFilter();
        updateRows();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        CookieUi.drawBackdrop(context, width, height);
        CookieUi.drawPanel(context, panelX, panelY, panelWidth, panelHeight);
        CookieUi.drawCookie(context, panelX + 17, panelY + 16, 20);
        context.drawTextWithShadow(textRenderer, "Block registry", panelX + 49, panelY + 16, CookieUi.TEXT);
        context.drawTextWithShadow(textRenderer, "Search, then click a block to add or remove it.",
                panelX + 49, panelY + 33, CookieUi.MUTED);
        context.fill(panelX + 16, panelY + 53, panelX + panelWidth - 16, panelY + 54, 0xFF49301F);
        context.drawTextWithShadow(textRenderer, "SEARCH BLOCKS", panelX + 18, panelY + 56, CookieUi.GOLD);
        String selected = BlockEsp.targets().size() + " / 8 SELECTED";
        context.drawTextWithShadow(textRenderer, selected,
                panelX + panelWidth - 18 - textRenderer.getWidth(selected), panelY + 56, CookieUi.MUTED);

        int pageCount = Math.max(1, (filtered.size() + visibleRows - 1) / visibleRows);
        String pageLabel = filtered.isEmpty() ? "No matching blocks" : "Page " + (page + 1) + " / " + pageCount;
        context.drawTextWithShadow(textRenderer, pageLabel, panelX + 18, panelY + panelHeight - 82,
                CookieUi.MUTED);
        context.drawTextWithShadow(textRenderer, status,
                panelX + 18, panelY + panelHeight - 96,
                status.startsWith("Added") ? CookieUi.MINT : CookieUi.GOLD);
        super.render(context, mouseX, mouseY, delta);
    }

    private void updateFilter() {
        String query = search.getText().trim().toLowerCase(Locale.ROOT);
        filtered = allBlocks.stream().filter(id -> query.isEmpty()
                || id.toString().toLowerCase(Locale.ROOT).contains(query)
                || Registries.BLOCK.get(id).getName().getString().toLowerCase(Locale.ROOT).contains(query))
                .toList();
    }

    private void updateRows() {
        int pageCount = Math.max(1, (filtered.size() + visibleRows - 1) / visibleRows);
        page = Math.min(page, pageCount - 1);
        int first = page * visibleRows;
        for (int i = 0; i < rows.size(); i++) {
            int index = first + i;
            CookieButton row = rows.get(i);
            if (index >= filtered.size()) {
                row.visible = false;
                continue;
            }
            Identifier id = filtered.get(index);
            row.visible = true;
            boolean selected = BlockEsp.targets().contains(id);
            String label = (selected ? "[ON]  " : "[ADD]  ") + id + " - "
                    + Registries.BLOCK.get(id).getName().getString();
            row.setMessage(Text.literal(textRenderer.trimToWidth(label, panelWidth - 54)));
        }
        for (int i = 0; i < rows.size(); i++) {
            int index = first + i;
            rows.get(i).setSelected(index < filtered.size()
                    && BlockEsp.targets().contains(filtered.get(index)));
        }
    }

    private void toggleTarget(int row) {
        int index = page * visibleRows + row;
        if (index >= filtered.size()) return;
        Identifier id = filtered.get(index);
        if (BlockEsp.targets().contains(id)) {
            BlockEsp.removeTarget(id);
            status = "Removed " + id + ".";
        } else if (BlockEsp.addTarget(id)) {
            status = "Added " + id + ".";
        } else {
            status = "Already selected or the 8-block limit is reached.";
        }
        updateRows();
    }

    private void changePage(int amount) {
        int pageCount = Math.max(1, (filtered.size() + visibleRows - 1) / visibleRows);
        page = Math.max(0, Math.min(pageCount - 1, page + amount));
        updateRows();
    }
}

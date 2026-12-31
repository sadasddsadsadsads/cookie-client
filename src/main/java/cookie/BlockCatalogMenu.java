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
    private static final int PAGE_SIZE = 10;
    private final Screen back;
    private final List<CookieButton> rows = new ArrayList<>();
    private List<Identifier> allBlocks = List.of();
    private List<Identifier> filtered = List.of();
    private TextFieldWidget search;
    private int page;
    private String status = "";

    public BlockCatalogMenu(Screen back) {
        super(Text.literal("Block ESP catalog"));
        this.back = back;
    }

    @Override
    protected void init() {
        rows.clear();
        allBlocks = Registries.BLOCK.getIds().stream()
                .filter(id -> !Registries.BLOCK.get(id).getDefaultState().isAir())
                .sorted(Comparator.comparing(Identifier::toString))
                .toList();

        int center = width / 2;
        search = addDrawableChild(new TextFieldWidget(textRenderer, center - 210, height / 2 - 118,
                420, 20, Text.literal("Search blocks")));
        search.setMaxLength(64);
        search.setPlaceholder(Text.literal("Search by name or ID"));
        search.setChangedListener(value -> {
            page = 0;
            updateFilter();
            updateRows();
        });

        for (int i = 0; i < PAGE_SIZE; i++) {
            int row = i;
            CookieButton button = CookieButton.builder(Text.empty(), clicked -> toggleTarget(row))
                    .dimensions(center - 210, height / 2 - 92 + i * 20, 420, 18).build();
            rows.add(addDrawableChild(button));
        }

        addDrawableChild(CookieButton.builder(Text.literal("Previous"), button -> {
            if (page > 0) page--;
            updateRows();
        }).dimensions(center - 210, height / 2 + 143, 100, 20).build());
        addDrawableChild(CookieButton.builder(Text.literal("Next"), button -> {
            if ((page + 1) * PAGE_SIZE < filtered.size()) page++;
            updateRows();
        }).dimensions(center + 110, height / 2 + 143, 100, 20).build());
        addDrawableChild(CookieButton.builder(Text.literal("Back"), button -> client.setScreen(back))
                .dimensions(center - 70, height - 30, 140, 20).build());

        updateFilter();
        updateRows();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.drawCenteredTextWithShadow(textRenderer, "Select up to 8 blocks to mark",
                width / 2, height / 2 - 140, 0xFFFFE9C4);
        context.drawCenteredTextWithShadow(textRenderer, status, width / 2, height / 2 + 126, 0xFFFFD27F);
        int pages = Math.max(1, (filtered.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        context.drawCenteredTextWithShadow(textRenderer, "Page " + (page + 1) + " / " + pages,
                width / 2, height / 2 + 167, 0xFFFFE9C4);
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
        for (int i = 0; i < rows.size(); i++) {
            int index = page * PAGE_SIZE + i;
            CookieButton row = rows.get(i);
            if (index >= filtered.size()) {
                row.visible = false;
                continue;
            }
            Identifier id = filtered.get(index);
            row.visible = true;
            row.setMessage(Text.literal((BlockEsp.targets().contains(id) ? "Remove  " : "Add  ")
                    + id + " — " + Registries.BLOCK.get(id).getName().getString()));
        }
    }

    private void toggleTarget(int row) {
        int index = page * PAGE_SIZE + row;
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
}

package cookie;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.Comparator;

public class BlockEspMenu extends Screen {
    private final Screen back;
    private TextFieldWidget blockId;
    private String status = "";
    private int panelX;
    private int panelY;
    private int panelWidth;
    private int panelHeight;
    private boolean compact;

    public BlockEspMenu(Screen back) {
        super(Text.literal("Block ESP targets"));
        this.back = back;
    }

    @Override
    protected void init() {
        panelWidth = Math.min(560, width - 24);
        panelHeight = Math.min(410, height - 24);
        panelX = (width - panelWidth) / 2;
        panelY = (height - panelHeight) / 2;
        compact = panelHeight < 300;
        int innerX = panelX + 20;
        int innerWidth = panelWidth - 40;

        blockId = addDrawableChild(new TextFieldWidget(textRenderer, innerX, panelY + (compact ? 73 : 75),
                innerWidth, 22, Text.literal("Block ID")));
        blockId.setMaxLength(128);
        blockId.setPlaceholder(Text.literal("minecraft:diamond_ore"));

        int halfWidth = (innerWidth - 8) / 2;
        addDrawableChild(CookieButton.builder(Text.literal("Add target"), button -> addBlock())
                .dimensions(innerX, panelY + (compact ? 100 : 106), halfWidth, 23).build());
        addDrawableChild(CookieButton.builder(Text.literal("Remove target"), button -> removeBlock())
                .dimensions(innerX + halfWidth + 8, panelY + (compact ? 100 : 106), halfWidth, 23).build());
        addDrawableChild(CookieButton.builder(Text.literal("Browse all blocks"), button ->
                        client.setScreen(new BlockCatalogMenu(this)))
                .dimensions(innerX, panelY + (compact ? 127 : 135), innerWidth, 23).build());
        addDrawableChild(CookieButton.builder(Text.literal("Back"), button -> client.setScreen(back))
                .dimensions(panelX + panelWidth / 2 - 70, panelY + panelHeight - 34, 140, 22).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        CookieUi.drawBackdrop(context, width, height);
        CookieUi.drawPanel(context, panelX, panelY, panelWidth, panelHeight);
        CookieUi.drawCookie(context, panelX + 18, panelY + 17, 20);
        context.drawTextWithShadow(textRenderer, "Block ESP", panelX + 50, panelY + 17, CookieUi.TEXT);
        context.drawTextWithShadow(textRenderer, "Choose which blocks to mark in your world.",
                panelX + 50, panelY + 34, CookieUi.MUTED);
        context.fill(panelX + 16, panelY + 60, panelX + panelWidth - 16, panelY + 61, 0xFF49301F);
        context.drawTextWithShadow(textRenderer, "ADD BY BLOCK ID", panelX + 20, panelY + 63, CookieUi.GOLD);
        context.drawTextWithShadow(textRenderer, "Up to 8 targets", panelX + panelWidth - 110,
                panelY + 63, CookieUi.MUTED);
        int statusY = panelY + (compact ? 153 : 166);
        context.drawTextWithShadow(textRenderer, status,
                panelX + 20, statusY, status.startsWith("Added") ? CookieUi.MINT : CookieUi.GOLD);

        var targets = BlockEsp.targets().stream().sorted(Comparator.comparing(Identifier::toString)).toList();
        String selected = "SELECTED BLOCKS  " + targets.size() + " / 8";
        context.drawTextWithShadow(textRenderer, selected, panelX + 20,
                panelY + (compact ? 170 : 190), CookieUi.GOLD);
        if (compact) {
            super.render(context, mouseX, mouseY, delta);
            return;
        }
        int y = panelY + 211;
        if (targets.isEmpty()) {
            context.drawTextWithShadow(textRenderer, "No targets yet. Browse the registry to get started.",
                    panelX + 20, y, CookieUi.MUTED);
        } else {
            for (Identifier target : targets) {
                CookieButton.round(context, panelX + 20, y - 2, panelX + panelWidth - 20, y + 14,
                        5, 0xFF302117);
                context.drawTextWithShadow(textRenderer, target.toString(), panelX + 28, y + 2, CookieUi.TEXT);
                y += 19;
            }
        }
        super.render(context, mouseX, mouseY, delta);
    }

    private void addBlock() {
        String input = blockId.getText().trim();
        Identifier id = Identifier.tryParse(input, "minecraft");
        if (id == null || !Registries.BLOCK.containsId(id) || Registries.BLOCK.get(id).getDefaultState().isAir()) {
            status = "Invalid block ID.";
        } else if (BlockEsp.addTarget(id)) {
            status = "Added " + id + ".";
            blockId.setText("");
        } else if (BlockEsp.targets().contains(id)) {
            status = "That block is already in the list.";
        } else {
            status = "You can add up to 8 block types.";
        }
    }

    private void removeBlock() {
        Identifier id = Identifier.tryParse(blockId.getText().trim(), "minecraft");
        if (id != null && BlockEsp.removeTarget(id)) {
            status = "Removed " + id + ".";
            blockId.setText("");
        } else {
            status = "Enter a block ID from the list to remove it.";
        }
    }
}

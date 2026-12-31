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

    public BlockEspMenu(Screen back) {
        super(Text.literal("Block ESP targets"));
        this.back = back;
    }

    @Override
    protected void init() {
        int center = width / 2;
        blockId = addDrawableChild(new TextFieldWidget(textRenderer, center - 140, height / 2 - 65,
                280, 20, Text.literal("Block ID")));
        blockId.setMaxLength(128);
        blockId.setPlaceholder(Text.literal("minecraft:diamond_ore"));

        addDrawableChild(CookieButton.builder(Text.literal("Add block"), button -> addBlock())
                .dimensions(center - 140, height / 2 - 38, 135, 20).build());
        addDrawableChild(CookieButton.builder(Text.literal("Remove block"), button -> removeBlock())
                .dimensions(center + 5, height / 2 - 38, 135, 20).build());
        addDrawableChild(CookieButton.builder(Text.literal("Browse all blocks"), button ->
                        client.setScreen(new BlockCatalogMenu(this)))
                .dimensions(center - 90, height / 2 - 11, 180, 20).build());
        addDrawableChild(CookieButton.builder(Text.literal("Back"), button -> client.setScreen(back))
                .dimensions(center - 70, height - 35, 140, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.drawCenteredTextWithShadow(textRenderer, "Block ESP — custom block IDs",
                width / 2, height / 2 - 95, 0xFFFFE9C4);
        context.drawCenteredTextWithShadow(textRenderer, "Targets are marked through walls in local single-player only.",
                width / 2, height / 2 - 82, 0xFF9BE07A);
        context.drawCenteredTextWithShadow(textRenderer, status, width / 2, height / 2 + 12, 0xFFFFD27F);

        int y = height / 2 + 36;
        var targets = BlockEsp.targets().stream().sorted(Comparator.comparing(Identifier::toString)).toList();
        if (targets.isEmpty()) {
            context.drawCenteredTextWithShadow(textRenderer, "No block targets added.",
                    width / 2, y, 0xFFFFE9C4);
        } else {
            context.drawCenteredTextWithShadow(textRenderer, "Targets:", width / 2, y, 0xFFFFE9C4);
            y += 14;
            for (Identifier target : targets) {
                context.drawCenteredTextWithShadow(textRenderer, target.toString(), width / 2, y, 0xFFFFE9C4);
                y += 12;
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

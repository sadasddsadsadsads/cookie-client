package cookie;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.entity.*;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

public class BotMenu extends Screen {
    record Style(String name, EntityType<? extends MobEntity> type, Item weapon, Item off, Item helmet, Item chest, Item legs, Item boots) {}

    private static Style diamond(String name, EntityType<? extends MobEntity> type, Item weapon, Item off) {
        return new Style(name, type, weapon, off, Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS);
    }

    private static final Style[] STYLES = {
        diamond("Sword", EntityType.HUSK, Items.DIAMOND_SWORD, Items.AIR),
        diamond("Axe + Shield", EntityType.HUSK, Items.DIAMOND_AXE, Items.SHIELD),
        diamond("Mace", EntityType.HUSK, Items.MACE, Items.AIR),
        diamond("Spear", EntityType.HUSK, Items.DIAMOND_SPEAR, Items.AIR),
        diamond("Bow", EntityType.SKELETON, Items.BOW, Items.AIR),
        diamond("Crossbow", EntityType.PILLAGER, Items.CROSSBOW, Items.AIR),
        new Style("UHC", EntityType.HUSK, Items.IRON_SWORD, Items.SHIELD, Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS),
        new Style("Netherite", EntityType.HUSK, Items.NETHERITE_SWORD, Items.TOTEM_OF_UNDYING, Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS)
    };

    private final Screen back;
    private int panelX;
    private int panelY;
    private int panelWidth;
    private int panelHeight;
    private int page;
    private int itemsPerPage;
    private int pageCount;

    public BotMenu() {
        this(new CookieMenu());
    }

    public BotMenu(Screen back) {
        super(Text.literal("Cookie PvP Bots"));
        this.back = back;
    }

    @Override
    protected void init() {
        panelWidth = Math.min(560, width - 24);
        panelHeight = Math.min(height - 24, 340);
        panelX = (width - panelWidth) / 2;
        panelY = (height - panelHeight) / 2;
        int gap = 10;
        int columnWidth = (panelWidth - 40 - gap) / 2;
        int rowsPerPage = panelHeight < 300 ? 2 : 4;
        itemsPerPage = rowsPerPage * 2;
        pageCount = (STYLES.length + itemsPerPage - 1) / itemsPerPage;
        page = Math.min(page, pageCount - 1);
        int first = page * itemsPerPage;
        for (int index = first; index < Math.min(STYLES.length, first + itemsPerPage); index++) {
            Style s = STYLES[index];
            int row = index - first;
            int spacing = panelHeight < 300 ? 31 : 37;
            int buttonHeight = panelHeight < 300 ? 25 : 29;
            addDrawableChild(CookieButton.builder(Text.literal(s.name() + " Bot"), b -> spawn(s))
                    .dimensions(panelX + 20 + (row % 2) * (columnWidth + gap),
                            panelY + 82 + (row / 2) * spacing, columnWidth, buttonHeight).build());
        }
        if (page > 0)
            addDrawableChild(CookieButton.builder(Text.literal("Previous"), b -> {
                        page--;
                        clearAndInit();
                    }).dimensions(panelX + 20, panelY + panelHeight - 62, 88, 22).build());
        if (page + 1 < pageCount)
            addDrawableChild(CookieButton.builder(Text.literal("Next"), b -> {
                        page++;
                        clearAndInit();
                    }).dimensions(panelX + panelWidth - 108, panelY + panelHeight - 62, 88, 22).build());
        addDrawableChild(CookieButton.builder(Text.literal("Back"), b -> client.setScreen(back))
                .dimensions(panelX + panelWidth / 2 - 70, panelY + panelHeight - 35, 140, 23).build());
    }

    private void spawn(Style s) {
        if (!CookieClient.allowed(client)) return;
        var server = client.getServer();
        var key = client.world.getRegistryKey();
        var pos = client.player.getBlockPos().offset(client.player.getHorizontalFacing(), 4);
        server.execute(() -> {
            MobEntity bot = s.type().spawn(server.getWorld(key), pos, SpawnReason.COMMAND);
            if (bot == null) return;
            bot.equipStack(EquipmentSlot.MAINHAND, new ItemStack(s.weapon()));
            bot.equipStack(EquipmentSlot.OFFHAND, new ItemStack(s.off()));
            bot.equipStack(EquipmentSlot.HEAD, new ItemStack(s.helmet()));
            bot.equipStack(EquipmentSlot.CHEST, new ItemStack(s.chest()));
            bot.equipStack(EquipmentSlot.LEGS, new ItemStack(s.legs()));
            bot.equipStack(EquipmentSlot.FEET, new ItemStack(s.boots()));
            bot.setCustomName(Text.literal("Cookie " + s.name() + " Bot"));
        });
        close();
    }

    @Override
    public void render(net.minecraft.client.gui.DrawContext context, int mouseX, int mouseY, float delta) {
        CookieUi.drawBackdrop(context, width, height);
        CookieUi.drawPanel(context, panelX, panelY, panelWidth, panelHeight);
        CookieUi.drawCookie(context, panelX + 18, panelY + 16, 20);
        context.drawTextWithShadow(textRenderer, "Practice bots", panelX + 50, panelY + 16, CookieUi.TEXT);
        context.drawTextWithShadow(textRenderer, "Local-world training dummies only",
                panelX + 50, panelY + 33, CookieUi.MUTED);
        context.fill(panelX + 16, panelY + 58, panelX + panelWidth - 16, panelY + 59, 0xFF49301F);
        context.drawTextWithShadow(textRenderer, "Choose a loadout to spawn a nearby dummy.",
                panelX + 20, panelY + 64, CookieUi.GOLD);
        if (pageCount > 1) {
            String pageLabel = (page + 1) + " / " + pageCount;
            context.drawCenteredTextWithShadow(textRenderer, pageLabel, width / 2,
                    panelY + panelHeight - 55, CookieUi.MUTED);
        }
        super.render(context, mouseX, mouseY, delta);
    }
}

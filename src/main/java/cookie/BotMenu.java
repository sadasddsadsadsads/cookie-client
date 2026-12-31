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

    public BotMenu() { super(Text.literal("Cookie PvP Bots")); }

    @Override
    protected void init() {
        for (int i = 0; i < STYLES.length; i++) {
            Style s = STYLES[i];
            addDrawableChild(CookieButton.builder(Text.literal(s.name() + " Bot"), b -> spawn(s))
                    .dimensions(width / 2 - 90, height / 2 - 100 + i * 24, 180, 20).build());
        }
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
}

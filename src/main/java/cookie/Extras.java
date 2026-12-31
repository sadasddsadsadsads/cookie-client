package cookie;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

public class Extras {
    public static boolean smp = true, coords = true, fps, armor, keys, bright, sprint;

    public static void tick(MinecraftClient c) {
        if (!CookieClient.allowed(c)) return;
        if (bright) c.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
        if (sprint && c.options.forwardKey.isPressed() && !Cam.freecam) c.player.setSprinting(true);
    }

    public static void draw(DrawContext ctx) {
        MinecraftClient c = MinecraftClient.getInstance();
        int right = ctx.getScaledWindowWidth() - 6, y = 6;
        if (smp) {
            panel(ctx, "Cookie SMP | " + Config.online + " online", right, y); y += 16;
            panel(ctx, "Balance: $" + Config.balance + "K", right, y); y += 16;
        }
        if (coords) { panel(ctx, "XYZ " + c.player.getBlockX() + " " + c.player.getBlockY() + " " + c.player.getBlockZ(), right, y); y += 16; }
        if (fps) { panel(ctx, "FPS " + c.getCurrentFps(), right, y); y += 16; }
        if (keys) {
            var o = c.options;
            String s = (o.forwardKey.isPressed() ? "[W]" : " W ") + (o.leftKey.isPressed() ? "[A]" : " A ")
                    + (o.backKey.isPressed() ? "[S]" : " S ") + (o.rightKey.isPressed() ? "[D]" : " D ");
            panel(ctx, s, right, y); y += 16;
        }
        if (Moves.clock) {
            long t = (c.world.getTimeOfDay() + 6000) % 24000;
            panel(ctx, String.format("Time %02d:%02d", t / 1000, t % 1000 * 60 / 1000), right, y); y += 16;
        }
        if (Moves.spots)
            for (String spot : Moves.SAVED.stream().skip(Math.max(0, Moves.SAVED.size() - 5)).toList()) {
                panel(ctx, spot, right, y); y += 16;
            }
        if (armor) {
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND}) {
                var item = c.player.getEquippedStack(slot);
                if (item.isEmpty()) continue;
                ctx.drawItem(item, right - 16, y);
                if (item.isDamageable()) panel(ctx, String.valueOf(item.getMaxDamage() - item.getDamage()), right - 20, y + 4);
                y += 18;
            }
        }
    }

    private static void panel(DrawContext ctx, String text, int right, int y) {
        var font = MinecraftClient.getInstance().textRenderer;
        int x = right - font.getWidth(text) - 8;
        CookieButton.round(ctx, x, y, right, y + 14, 5, 0xCC3B2314);
        ctx.drawTextWithShadow(font, text, x + 4, y + 3, Config.TEXT[Config.textColor]);
    }
}

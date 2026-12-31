package cookie;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Items;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Direction;

import java.util.ArrayDeque;
import java.util.Deque;

public class Extras {
    public static boolean smp = true, coords = true, fps, armor, keys, bright, sprint;
    public static boolean droppedItems, compass, effects, cooldown, cps, totemStatus, targetDistance;
    public static boolean serverMarkers = true, chunkShapes = true;
    private static final Deque<Long> ATTACK_TIMES = new ArrayDeque<>();

    public static void tick(MinecraftClient c) {
        updateCps();
        if (!CookieClient.allowed(c)) return;
        if (bright) c.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
        if (sprint && c.options.forwardKey.isPressed() && !Cam.freecam) c.player.setSprinting(true);
    }

    public static void recordAttack() {
        ATTACK_TIMES.addLast(System.currentTimeMillis());
        updateCps();
    }

    public static void draw(DrawContext ctx) {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.player == null || c.world == null) return;
        int right = ctx.getScaledWindowWidth() - 6, y = 6;
        if (smp) {
            panel(ctx, "Cookie SMP | " + Config.online + " online", right, y); y += 16;
            panel(ctx, "Balance: $" + Config.balance + "K", right, y); y += 16;
        }
        if (coords) { panel(ctx, "XYZ " + c.player.getBlockX() + " " + c.player.getBlockY() + " " + c.player.getBlockZ(), right, y); y += 16; }
        if (compass) { panel(ctx, "Facing " + directionName(c.player.getHorizontalFacing()), right, y); y += 16; }
        if (fps) { panel(ctx, "FPS " + c.getCurrentFps(), right, y); y += 16; }
        if (cps) { panel(ctx, "CPS " + ATTACK_TIMES.size(), right, y); y += 16; }
        if (cooldown) {
            panel(ctx, "Attack cooldown " + Math.round(c.player.getAttackCooldownProgress(0.0f) * 100) + "%",
                    right, y);
            y += 16;
        }
        if (totemStatus) {
            int count = countTotems(c);
            panel(ctx, count == 0 ? "Totem warning: none carried" : "Totems carried: " + count, right, y);
            y += 16;
        }
        if (targetDistance) {
            String distance = c.crosshairTarget instanceof EntityHitResult hit
                    ? String.format(java.util.Locale.ROOT, "%.1f blocks",
                    c.player.distanceTo(hit.getEntity()))
                    : "no entity targeted";
            panel(ctx, "Vanilla target distance: " + distance, right, y);
            y += 16;
        }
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
        if (effects) {
            for (StatusEffectInstance effect : c.player.getStatusEffects().stream().limit(5).toList()) {
                String name = effect.getEffectType().value().getName().getString();
                panel(ctx, name + " " + (effect.getAmplifier() + 1) + " (" + effect.getDuration() / 20 + "s)",
                        right, y);
                y += 16;
            }
        }
        PvpCoach.draw(ctx, right, y);
    }

    static void panel(DrawContext ctx, String text, int right, int y) {
        var font = MinecraftClient.getInstance().textRenderer;
        int x = right - font.getWidth(text) - 8;
        CookieButton.round(ctx, x, y, right, y + 14, 5, 0xCC3B2314);
        ctx.drawTextWithShadow(font, text, x + 4, y + 3, Config.TEXT[Config.textColor]);
    }

    private static void updateCps() {
        long cutoff = System.currentTimeMillis() - 1000;
        while (!ATTACK_TIMES.isEmpty() && ATTACK_TIMES.peekFirst() < cutoff) ATTACK_TIMES.removeFirst();
    }

    private static int countTotems(MinecraftClient client) {
        int count = client.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)
                ? client.player.getOffHandStack().getCount() : 0;
        for (int slot = 0; slot < 36; slot++) {
            var stack = client.player.getInventory().getStack(slot);
            if (stack.isOf(Items.TOTEM_OF_UNDYING)) count += stack.getCount();
        }
        return count;
    }

    private static String directionName(Direction direction) {
        return switch (direction) {
            case NORTH -> "N";
            case SOUTH -> "S";
            case EAST -> "E";
            case WEST -> "W";
            default -> direction.asString();
        };
    }
}

package cookie;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

public final class PvpCoach {
    public static boolean sword;
    public static boolean crystal;
    public static boolean axe;
    public static boolean mace;
    public static boolean bow;
    public static boolean timing;
    public static boolean gear;

    private PvpCoach() {}

    public static void toggle(String module) {
        switch (module) {
            case "Sword Coach" -> sword = !sword;
            case "Crystal Coach" -> crystal = !crystal;
            case "Axe Coach" -> axe = !axe;
            case "Mace Coach" -> mace = !mace;
            case "Bow Coach" -> bow = !bow;
            case "Attack Timing" -> timing = !timing;
            case "Combat Loadout" -> gear = !gear;
            default -> throw new IllegalArgumentException("Unknown PvP coach module: " + module);
        }
    }

    public static boolean isOn(String module) {
        return switch (module) {
            case "Sword Coach" -> sword;
            case "Crystal Coach" -> crystal;
            case "Axe Coach" -> axe;
            case "Mace Coach" -> mace;
            case "Bow Coach" -> bow;
            case "Attack Timing" -> timing;
            case "Combat Loadout" -> gear;
            default -> false;
        };
    }

    public static void draw(DrawContext context, int right, int startY) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        int y = startY;
        if (sword) {
            Extras.panel(context, "Sword coach: " + client.player.getMainHandStack().getName().getString(),
                    right, y);
            y += 16;
        }
        if (crystal) {
            Extras.panel(context, "Crystal " + count(Items.END_CRYSTAL) + " | Obsidian "
                    + count(Items.OBSIDIAN), right, y);
            y += 16;
        }
        if (axe) {
            Extras.panel(context, "Main " + client.player.getMainHandStack().getName().getString()
                    + " | Offhand " + client.player.getOffHandStack().getName().getString(), right, y);
            y += 16;
        }
        if (mace) {
            Extras.panel(context, "Mace coach: fall " + Math.round(client.player.fallDistance) + " blocks",
                    right, y);
            y += 16;
        }
        if (bow) {
            String state = client.player.isUsingItem() ? "Drawing " : "Ready ";
            Extras.panel(context, "Bow coach: " + state + client.player.getMainHandStack().getName().getString(),
                    right, y);
            y += 16;
        }
        if (timing) {
            int cooldown = Math.round(client.player.getAttackCooldownProgress(0.0f) * 100);
            Extras.panel(context, "Attack timing: " + cooldown + "%", right, y);
            y += 16;
        }
        if (gear) {
            Extras.panel(context, "Combat loadout: armor " + client.player.getArmor()
                    + " | effects " + client.player.getStatusEffects().size(), right, y);
        }
    }

    private static int count(Item item) {
        var inventory = MinecraftClient.getInstance().player.getInventory();
        int count = 0;
        for (int i = 0; i < 36; i++) {
            var stack = inventory.getStack(i);
            if (stack.isOf(item)) count += stack.getCount();
        }
        return count;
    }
}

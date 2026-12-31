package cookie;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

public class Cam {
    public static boolean freeLook, freecam;
    public static float yaw, pitch;
    public static Vec3d pos = Vec3d.ZERO, last = Vec3d.ZERO;

    public static boolean active() {
        return (freeLook || freecam) && CookieClient.allowed(MinecraftClient.getInstance());
    }

    public static void toggle(boolean free) {
        MinecraftClient c = MinecraftClient.getInstance();
        if (!CookieClient.allowed(c)) return;
        boolean on = free ? !freecam : !freeLook;
        freecam = free && on;
        freeLook = !free && on;
        yaw = c.player.getYaw();
        pitch = c.player.getPitch();
        pos = last = c.player.getEyePos();
    }

    public static void tick(MinecraftClient c) {
        if (!CookieClient.allowed(c)) { freecam = freeLook = false; return; }
        last = pos;
        if (!freecam || c.currentScreen != null) return;
        var o = c.options;
        Vec3d f = Vec3d.fromPolar(0, yaw), r = Vec3d.fromPolar(0, yaw + 90);
        Vec3d move = Vec3d.ZERO;
        if (o.forwardKey.isPressed()) move = move.add(f);
        if (o.backKey.isPressed()) move = move.subtract(f);
        if (o.rightKey.isPressed()) move = move.add(r);
        if (o.leftKey.isPressed()) move = move.subtract(r);
        if (o.jumpKey.isPressed()) move = move.add(0, 1, 0);
        if (o.sneakKey.isPressed()) move = move.add(0, -1, 0);
        pos = pos.add(move.multiply(o.sprintKey.isPressed() ? Config.flySpeed * 2 : Config.flySpeed));
    }
}

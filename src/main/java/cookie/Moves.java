package cookie;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.vehicle.AbstractBoatEntity;
import net.minecraft.world.GameMode;

public class Moves {
    public static boolean fly, boat, noclip, speed, zoom, step, day, clock, spots;
    public static final java.util.List<String> SAVED = new java.util.ArrayList<>();
    public static final java.util.List<Waypoint> WAYPOINTS = new java.util.ArrayList<>();
    public record Waypoint(String name, String dimension, int x, int y, int z) {}
    private static int oldFov;
    private static boolean stepping;
    private static boolean flying, clipping, speeding;
    private static GameMode before = GameMode.SURVIVAL;

    public static void tick(MinecraftClient c) {
        var server = c.getServer();
        if (server == null || c.player == null) { // left the world
            fly = boat = noclip = speed = flying = clipping = speeding = false;
            zoom = step = day = stepping = false;
            SAVED.clear();
            WAYPOINTS.clear();
            zoomTick(c);
            return;
        }
        boolean ok = CookieClient.allowed(c); // false once opened to LAN, which switches these off
        zoomTick(c);
        boolean wantStep = ok && step, wantDay = ok && day;
        if (ok && boat && c.player.getVehicle() instanceof AbstractBoatEntity ride) {
            double up = c.options.jumpKey.isPressed() ? 0.4 : c.options.sprintKey.isPressed() ? -0.4 : 0.0;
            var v = ride.getVelocity();
            ride.setVelocity(v.x, up, v.z);
        }
        boolean wantFly = ok && fly, wantClip = ok && noclip, wantSpeed = ok && speed;
        var id = c.player.getUuid();
        server.execute(() -> {
            var p = server.getPlayerManager().getPlayer(id);
            if (p == null) return;
            if (wantClip != clipping) {
                if (wantClip) before = p.interactionManager.getGameMode();
                p.changeGameMode(wantClip ? GameMode.SPECTATOR : before);
                clipping = wantClip;
            }
            if (wantFly != flying || (wantFly && !p.getAbilities().allowFlying)) {
                boolean normal = p.isCreative() || p.isSpectator();
                p.getAbilities().allowFlying = wantFly || normal;
                if (!wantFly && !normal) p.getAbilities().flying = false;
                p.sendAbilitiesUpdate();
                flying = wantFly;
            }
            if (wantDay) server.getOverworld().setTimeOfDay(6000);
            if (wantStep || stepping) {
                p.getAttributeInstance(EntityAttributes.STEP_HEIGHT).setBaseValue(wantStep ? 1.0 : 0.6);
                stepping = wantStep;
            }
            if (wantSpeed || speeding) {
                p.getAttributeInstance(EntityAttributes.MOVEMENT_SPEED).setBaseValue(wantSpeed ? 0.1 * Config.speed : 0.1);
                speeding = wantSpeed;
            }
        });
    }

    private static void zoomTick(MinecraftClient c) {
        var fov = c.options.getFov();
        if (zoom && oldFov == 0) {
            oldFov = fov.getValue();
            fov.setValue(30);
        } else if (!zoom && oldFov != 0) {
            fov.setValue(oldFov);
            oldFov = 0;
        }
    }

    public static void saveSpot() {
        var client = MinecraftClient.getInstance();
        if (!CookieClient.allowed(client)) return;
        var p = client.player;
        String name = "Spot " + (SAVED.size() + 1);
        SAVED.add("Spot " + (SAVED.size() + 1) + ": " + p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ());
        WAYPOINTS.add(new Waypoint(name, client.world.getRegistryKey().getValue().toString(),
                p.getBlockX(), p.getBlockY(), p.getBlockZ()));
        spots = true;
    }
}

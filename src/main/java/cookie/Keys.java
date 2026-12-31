package cookie;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import java.util.*;

public class Keys {
    public static final Map<String, Runnable> MODULES = new LinkedHashMap<>();
    public static final Map<String, Integer> BOUND = new HashMap<>();
    private static final Set<String> held = new HashSet<>();

    static {
        MODULES.put("Player ESP", () -> CookieClient.esp ^= true);
        MODULES.put("Sus Chunk", () -> CookieClient.sus ^= true);
        MODULES.put("Prime Sus Chunk", () -> CookieClient.prime ^= true);
        MODULES.put("Redstone Chunk", () -> CookieClient.redstone ^= true);
        MODULES.put("Block ESP", BlockEsp::toggle);
        MODULES.put("Free Look", () -> Cam.toggle(false));
        MODULES.put("Freecam", () -> Cam.toggle(true));
        MODULES.put("Coordinates", () -> Extras.coords ^= true);
        MODULES.put("FPS Counter", () -> Extras.fps ^= true);
        MODULES.put("Armor Status", () -> Extras.armor ^= true);
        MODULES.put("Keystrokes", () -> Extras.keys ^= true);
        MODULES.put("Fullbright", () -> {
            Extras.bright ^= true;
            var player = MinecraftClient.getInstance().player;
            if (!Extras.bright) player.removeStatusEffect(net.minecraft.entity.effect.StatusEffects.NIGHT_VISION);
        });
        MODULES.put("Auto Sprint", () -> Extras.sprint ^= true);
        MODULES.put("SMP HUD", () -> Extras.smp ^= true);
        MODULES.put("Fly", () -> Moves.fly ^= true);
        MODULES.put("Boat Fly", () -> Moves.boat ^= true);
        MODULES.put("No Clip", () -> Moves.noclip ^= true);
        MODULES.put("Speed", () -> Moves.speed ^= true);
        MODULES.put("Zoom", () -> Moves.zoom ^= true);
        MODULES.put("Step Up", () -> Moves.step ^= true);
        MODULES.put("Always Day", () -> Moves.day ^= true);
        MODULES.put("Clock", () -> Moves.clock ^= true);
        MODULES.put("Waypoints", () -> Moves.spots ^= true);
        MODULES.put("Save Spot", Moves::saveSpot);
        MODULES.put("Server Sus", () -> BaseSignals.toggle(0));
        MODULES.put("Server Storage", () -> BaseSignals.toggle(1));
        MODULES.put("Server Redstone", () -> BaseSignals.toggle(2));
        MODULES.put("Server Custom Blocks", () -> BaseSignals.toggle(3));
        MODULES.put("Server Prime", () -> BaseSignals.toggle(4));
        MODULES.put("Server Portals", () -> BaseSignals.toggle(5));
        MODULES.put("Server Beds / Anchors", () -> BaseSignals.toggle(6));
        MODULES.put("Server Beacons", () -> BaseSignals.toggle(7));
        MODULES.put("Server Player Builds", () -> BaseSignals.toggle(8));
        MODULES.put("Server Activity & Caves", BaseSignals::toggleActivityAndCaves);
        MODULES.put("Server Markers", () -> Extras.serverMarkers ^= true);
        MODULES.put("Dropped Item Labels", () -> Extras.droppedItems ^= true);
        MODULES.put("Chunk Marker Shapes", () -> Extras.chunkShapes ^= true);
        MODULES.put("Compass HUD", () -> Extras.compass ^= true);
        MODULES.put("Armor & Effects", () -> {
            boolean enabled = !(Extras.armor && Extras.effects);
            Extras.armor = enabled;
            Extras.effects = enabled;
        });
        MODULES.put("Attack Cooldown", () -> Extras.cooldown ^= true);
        MODULES.put("Keystrokes + CPS", () -> {
            boolean enabled = !(Extras.keys && Extras.cps);
            Extras.keys = enabled;
            Extras.cps = enabled;
        });
        MODULES.put("Totem Status", () -> Extras.totemStatus ^= true);
        MODULES.put("Vanilla Target Distance", () -> Extras.targetDistance ^= true);
        MODULES.put("Sword Coach", () -> PvpCoach.toggle("Sword Coach"));
        MODULES.put("Crystal Coach", () -> PvpCoach.toggle("Crystal Coach"));
        MODULES.put("Axe Coach", () -> PvpCoach.toggle("Axe Coach"));
        MODULES.put("Mace Coach", () -> PvpCoach.toggle("Mace Coach"));
        MODULES.put("Bow Coach", () -> PvpCoach.toggle("Bow Coach"));
        MODULES.put("Attack Timing", () -> PvpCoach.toggle("Attack Timing"));
        MODULES.put("Combat Loadout", () -> PvpCoach.toggle("Combat Loadout"));
        BOUND.put("Zoom", GLFW.GLFW_KEY_C);
        BOUND.put("Free Look", GLFW.GLFW_KEY_V);
        BOUND.put("Freecam", GLFW.GLFW_KEY_G);
    }

    public static boolean isOn(String name) {
        return switch (name) {
            case "Player ESP" -> CookieClient.esp;
            case "Sus Chunk" -> CookieClient.sus;
            case "Prime Sus Chunk" -> CookieClient.prime;
            case "Redstone Chunk" -> CookieClient.redstone;
            case "Block ESP" -> BlockEsp.isEnabled();
            case "Free Look" -> Cam.freeLook;
            case "Freecam" -> Cam.freecam;
            case "Coordinates" -> Extras.coords;
            case "FPS Counter" -> Extras.fps;
            case "Armor Status" -> Extras.armor;
            case "Keystrokes" -> Extras.keys;
            case "Fullbright" -> Extras.bright;
            case "Auto Sprint" -> Extras.sprint;
            case "SMP HUD" -> Extras.smp;
            case "Fly" -> Moves.fly;
            case "Boat Fly" -> Moves.boat;
            case "No Clip" -> Moves.noclip;
            case "Speed" -> Moves.speed;
            case "Zoom" -> Moves.zoom;
            case "Step Up" -> Moves.step;
            case "Always Day" -> Moves.day;
            case "Clock" -> Moves.clock;
            case "Waypoints" -> Moves.spots;
            case "Server Sus", "Server Storage", "Server Redstone", "Server Custom Blocks", "Server Prime",
                    "Server Portals", "Server Beds / Anchors", "Server Beacons", "Server Player Builds",
                    "Server Activity & Caves" -> BaseSignals.isOn(name);
            case "Server Markers" -> Extras.serverMarkers;
            case "Dropped Item Labels" -> Extras.droppedItems;
            case "Chunk Marker Shapes" -> Extras.chunkShapes;
            case "Compass HUD" -> Extras.compass;
            case "Armor & Effects" -> Extras.armor && Extras.effects;
            case "Attack Cooldown" -> Extras.cooldown;
            case "Keystrokes + CPS" -> Extras.keys && Extras.cps;
            case "Totem Status" -> Extras.totemStatus;
            case "Vanilla Target Distance" -> Extras.targetDistance;
            case "Sword Coach", "Crystal Coach", "Axe Coach", "Mace Coach", "Bow Coach",
                    "Attack Timing", "Combat Loadout" -> PvpCoach.isOn(name);
            default -> false;
        };
    }

    public static void tick(MinecraftClient c) {
        if (!CookieClient.allowed(c)) return;
        BOUND.forEach((name, key) -> {
            boolean down = InputUtil.isKeyPressed(c.getWindow(), key);
            if (!down) held.remove(name);
            else if (held.add(name) && c.currentScreen == null) MODULES.get(name).run();
        });
    }

    public static String keyName(String module) {
        Integer key = BOUND.get(module);
        return key == null ? "none" : InputUtil.Type.KEYSYM.createFromCode(key).getLocalizedText().getString();
    }
}

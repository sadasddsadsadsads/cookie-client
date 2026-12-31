package cookie;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.world.Heightmap;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;
import org.lwjgl.glfw.GLFW;
import java.util.*;

public class CookieClient implements ClientModInitializer {
    public static boolean esp, sus, prime, redstone;
    public static int warningTicks;
    record Hit(ChunkPos pos, String type, int score) {}
    private static volatile List<Hit> hits = List.of();
    private int ticks;

    // Only your own world, and never once it is opened to LAN
    static boolean allowed(MinecraftClient c) {
        IntegratedServer s = c.getServer();
        return c.world != null && c.player != null && s != null && !s.isRemote();
    }

    @Override
    public void onInitializeClient() {
        net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback.EVENT.register(
                (type, renderer, helper, context) -> {
                    if (renderer instanceof net.minecraft.client.render.entity.PlayerEntityRenderer player)
                        helper.register(new CookieHats((net.minecraft.client.render.entity.feature.FeatureRendererContext) player));
                });
        ServerMarkerBridge.initialize();

        KeyBinding open = KeyBindingHelper.registerKeyBinding(new KeyBinding("Cookie Menu",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.create(Identifier.of("cookieclient", "main"))));

        ClientTickEvents.END_CLIENT_TICK.register(c -> {
            Keys.tick(c);
            Cam.tick(c);
            Extras.tick(c);
            Moves.tick(c);
        });

        ClientTickEvents.END_CLIENT_TICK.register(c -> {
            ServerMarkerBridge.tick(c);
            while (open.wasPressed()) c.setScreen(new CookieMenu());
            if (warningTicks > 0) warningTicks--;
            if (!allowed(c)) {
                hits = List.of();
                BlockEsp.clearMarkers();
                return;
            }
            if (CustomizeMenu.trail && c.player.age % 4 == 0)
                c.world.addParticleClient(ParticleTypes.WAX_ON, c.player.getX(), c.player.getY() + 0.2, c.player.getZ(), 0, 0, 0);
            if (++ticks % 20 != 0) return;
            scan(c);
            int y = c.player.getBlockY();
            for (Hit h : hits)
                for (int i = 0; i < 12; i++)
                    c.world.addParticleClient(h.type.equals("Redstone") ? ParticleTypes.FLAME : ParticleTypes.END_ROD,
                            h.pos.getStartX() + 8, y + i, h.pos.getStartZ() + 8, 0, 0, 0);
        });

        HudElementRegistry.addLast(Identifier.of("cookieclient", "hud"), (ctx, tick) -> {
            MinecraftClient c = MinecraftClient.getInstance();
            boolean localWorld = allowed(c);
            var font = c.textRenderer;
            String status = localWorld ? "Local world scan"
                    : ServerMarkerBridge.isConnected() ? "Cookie server markers connected"
                    : ServerMarkerBridge.hasServerChannel() ? "Cookie server plugin found; waiting for scan"
                    : "Cookie server plugin not detected";
            ctx.drawTextWithShadow(font, status, 6, ctx.getScaledWindowHeight() - 12, 0xFF9BE07A);
            Extras.draw(ctx);
            int row = 6;
            if (localWorld) {
                for (Hit h : hits.stream().limit(8).toList()) {
                    String score = h.type.equals("Redstone") ? "" : " " + h.score + "%";
                    ctx.drawTextWithShadow(font, h.type + score + " @ " + (h.pos.getStartX() + 8)
                            + ", " + (h.pos.getStartZ() + 8), 6, row, markerColor(h.type));
                    row += 10;
                }
            } else if (ServerMarkerBridge.isConnected()) {
                for (ServerMarkerBridge.RemoteMarker marker : ServerMarkerBridge.markers().stream().limit(8).toList()) {
                    ctx.drawTextWithShadow(font, remoteMarkerName(marker) + " @ " + marker.x() + ", " + marker.z(),
                            6, row, remoteMarkerColor(marker.type()));
                    row += 10;
                }
            }
            if (warningTicks > 0)
                ctx.drawCenteredTextWithShadow(font, "[Cookie Guard] Suspicious crumbs detected! (pretend)",
                        ctx.getScaledWindowWidth() / 2, 30, 0xFFFF6B4A);
        });

        WorldRenderEvents.BEFORE_ENTITIES.register(context -> {
            MinecraftClient c = MinecraftClient.getInstance();
            boolean localWorld = allowed(c);
            if (!localWorld && !ServerMarkerBridge.isConnected()) return;

            CameraRenderState camera = context.worldState().cameraRenderState;
            if (!camera.initialized) return;

            var matrices = context.matrices();
            if (localWorld) {
                for (Hit hit : hits.stream().limit(8).toList()) {
                    int x = hit.pos.getStartX() + 8;
                    int z = hit.pos.getStartZ() + 8;
                    int y = c.world.getTopY(Heightmap.Type.MOTION_BLOCKING, x, z);
                    Vec3d position = new Vec3d(x + 0.5, y + (hit.type.equals("Sus") ? 2.2 : 1.5), z + 0.5);
                    Vec3d relative = position.subtract(camera.pos);
                    Text label = markerLabel(hit);
                    matrices.push();
                    matrices.translate(relative.x, relative.y, relative.z);
                    context.commandQueue().submitLabel(matrices, Vec3d.ZERO, 0, label, false, 15728880,
                            camera.pos.squaredDistanceTo(position), camera);
                    matrices.pop();

                    if (hit.type.equals("Sus"))
                        renderCookieMarker(context, camera, new Vec3d(x + 0.5, y + 0.8, z + 0.5));
                }
                if (BlockEsp.isEnabled()) {
                    for (BlockEsp.Marker marker : BlockEsp.markers()) {
                        Vec3d position = new Vec3d(marker.pos().getX() + 0.5, marker.pos().getY() + 1.25,
                                marker.pos().getZ() + 0.5);
                        Vec3d relative = position.subtract(camera.pos);
                        Text label = Text.literal(marker.blockId().getPath())
                                .styled(style -> style.withColor(TextColor.fromRgb(0x55DDFF)));

                        matrices.push();
                        matrices.translate(relative.x, relative.y, relative.z);
                        context.commandQueue().submitLabel(matrices, Vec3d.ZERO, 0, label, true, 15728880,
                                camera.pos.squaredDistanceTo(position), camera);
                        matrices.pop();
                    }
                }
            } else {
                for (ServerMarkerBridge.RemoteMarker marker : ServerMarkerBridge.markers()) {
                    Vec3d position = new Vec3d(marker.x() + 0.5, marker.y() + 1.25, marker.z() + 0.5);
                    Vec3d relative = position.subtract(camera.pos);
                    Text label = remoteMarkerLabel(marker);
                    matrices.push();
                    matrices.translate(relative.x, relative.y, relative.z);
                    context.commandQueue().submitLabel(matrices, Vec3d.ZERO, 0, label, true,
                            15728880, camera.pos.squaredDistanceTo(position), camera);
                    matrices.pop();

                    if (marker.type() == 0)
                        renderCookieMarker(context, camera, new Vec3d(marker.x() + 0.5, marker.y(), marker.z() + 0.5));
                }
            }
        });
    }

    private static void renderCookieMarker(net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext context,
                                           CameraRenderState camera, Vec3d center) {
        String[] shape = {" ### ", "#####", "#####", "#####", " ### "};
        var matrices = context.matrices();
        for (int row = 0; row < shape.length; row++)
            for (int column = 0; column < shape[row].length(); column++) {
                if (shape[row].charAt(column) != '#') continue;

                boolean chip = (row == 1 && column == 1) || (row == 2 && column == 3)
                        || (row == 3 && column == 2);
                Vec3d pixel = new Vec3d(center.x + (column - 2) * 0.48 - camera.pos.x,
                        center.y - camera.pos.y, center.z + (row - 2) * 0.48 - camera.pos.z);
                matrices.push();
                matrices.translate(pixel.x, pixel.y, pixel.z);
                matrices.scale(0.42f, 0.12f, 0.42f);
                context.commandQueue().submitBlock(matrices,
                        (chip ? Blocks.BLACK_CONCRETE : Blocks.BROWN_CONCRETE).getDefaultState(),
                        15728880, OverlayTexture.DEFAULT_UV, 0);
                matrices.pop();
            }
    }

    private void scan(MinecraftClient c) {
        IntegratedServer server = c.getServer();
        var key = c.world.getRegistryKey();
        ChunkPos center = c.player.getChunkPos();
        List<UUID> stands = new ArrayList<>();
        for (Entity e : c.world.getEntities())
            if (e instanceof ArmorStandEntity) stands.add(e.getUuid());

        server.execute(() -> {
            ServerWorld world = server.getWorld(key);
            if (world == null) return;
            for (UUID id : stands) {
                Entity e = world.getEntity(id);
                if (e != null) e.setGlowing(esp); // pretend players
            }
            BlockEsp.scan(world, center, Config.radius);
            List<Hit> found = new ArrayList<>();
            for (int x = -Config.radius; x <= Config.radius; x++)
                for (int z = -Config.radius; z <= Config.radius; z++) {
                    WorldChunk chunk = world.getChunkManager().getWorldChunk(center.x + x, center.z + z);
                    if (chunk == null) continue;
                    int stuff = chunk.getBlockEntities().size();
                    int score = Math.min(100, stuff * 4);
                    if (redstone && hasRedstone(chunk)) found.add(new Hit(chunk.getPos(), "Redstone", score));
                    else if (prime && stuff >= Config.primeAt) found.add(new Hit(chunk.getPos(), "Prime Sus", score));
                    else if (sus && stuff >= Config.susAt) found.add(new Hit(chunk.getPos(), "Sus", score));
                }
            found.sort(Comparator.comparingInt(h -> Math.abs(h.pos.x - center.x) + Math.abs(h.pos.z - center.z)));
            hits = found;
        });
    }

    private static int markerColor(String type) {
        return switch (type) {
            case "Prime Sus" -> 0xFF55FF55;
            case "Redstone" -> 0xFF55AAFF;
            default -> 0xFFFF5555;
        };
    }

    private static Text markerLabel(Hit hit) {
        String message = switch (hit.type) {
            case "Sus" -> "[Cookie Client] :cookie: Sus chunk detected! Score " + hit.score
                    + "% (heuristic). Someone's been baking a base here...";
            case "Prime Sus" -> "[Cookie Client] Prime Sus chunk detected! Score " + hit.score + "% (heuristic).";
            case "Redstone" -> "[Cookie Client] Redstone detected in this chunk.";
            default -> "[Cookie Client] Chunk detected.";
        };
        return Text.literal(message).styled(style ->
                style.withColor(TextColor.fromRgb(markerColor(hit.type) & 0xFFFFFF)));
    }

    private static String remoteMarkerName(ServerMarkerBridge.RemoteMarker marker) {
        return switch (marker.type()) {
            case 0 -> "Sus " + marker.score() + "%";
            case 1 -> "Storage";
            case 2 -> "Redstone";
            case 3 -> marker.blockId();
            default -> "Marker";
        };
    }

    private static Text remoteMarkerLabel(ServerMarkerBridge.RemoteMarker marker) {
        String message = switch (marker.type()) {
            case 0 -> "[Cookie Client] :cookie: Sus chunk detected! Score " + marker.score() + "% (server).";
            case 1 -> "[Cookie Client] Underground storage detected.";
            case 2 -> "[Cookie Client] Underground redstone detected.";
            case 3 -> "[Cookie Client] " + marker.blockId() + " detected underground.";
            default -> "[Cookie Client] Underground marker.";
        };
        return Text.literal(message).styled(style ->
                style.withColor(TextColor.fromRgb(remoteMarkerColor(marker.type()) & 0xFFFFFF)));
    }

    private static int remoteMarkerColor(int type) {
        return switch (type) {
            case 1 -> 0xFFFFD27F;
            case 2 -> 0xFF55AAFF;
            case 3 -> 0xFF55DDFF;
            default -> 0xFFFF5555;
        };
    }

    private static boolean hasRedstone(WorldChunk chunk) {
        for (ChunkSection s : chunk.getSectionArray())
            if (s.hasAny(CookieClient::isRedstone)) return true;
        return false;
    }

    private static boolean isRedstone(BlockState s) {
        return s.isOf(Blocks.REDSTONE_WIRE) || s.isOf(Blocks.REPEATER) || s.isOf(Blocks.COMPARATOR)
                || s.isOf(Blocks.PISTON) || s.isOf(Blocks.STICKY_PISTON) || s.isOf(Blocks.OBSERVER);
    }
}

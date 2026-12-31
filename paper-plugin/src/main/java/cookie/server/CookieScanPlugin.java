package cookie.server;

import org.bukkit.Chunk;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.BlockState;
import org.bukkit.block.Container;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.messaging.PluginMessageListener;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;

public final class CookieScanPlugin extends JavaPlugin implements PluginMessageListener, Listener {
    private static final String TARGETS_CHANNEL = "cookieclient:targets";
    private static final String MARKERS_CHANNEL = "cookieclient:markers";
    private static final int PROTOCOL_VERSION = 2;
    private static final int MAX_TARGETS = 8;
    private static final int MAX_STRING_BYTES = 128;
    private static final Set<Material> REDSTONE = Set.of(
            Material.REDSTONE_WIRE, Material.REPEATER, Material.COMPARATOR,
            Material.PISTON, Material.STICKY_PISTON, Material.OBSERVER);

    private final Set<UUID> connectedClients = new HashSet<>();
    private final Map<UUID, Set<Material>> customTargets = new HashMap<>();
    private int scanRadius;
    private int scanInterval;
    private int scanDepth;
    private int markerLimit;
    private int susBlockEntityThreshold;
    private int primeBlockEntityThreshold;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        scanRadius = Math.max(1, Math.min(8, getConfig().getInt("scan-radius-chunks", 3)));
        scanInterval = Math.max(20, getConfig().getInt("scan-interval-ticks", 60));
        scanDepth = Math.max(16, Math.min(384, getConfig().getInt("scan-depth-below-surface", 128)));
        markerLimit = Math.max(8, Math.min(64, getConfig().getInt("max-markers-per-player", 64)));
        susBlockEntityThreshold = Math.max(1,
                Math.min(64, getConfig().getInt("sus-min-block-entities", 1)));
        primeBlockEntityThreshold = Math.max(susBlockEntityThreshold,
                Math.min(128, getConfig().getInt("prime-min-block-entities", 20)));

        getServer().getMessenger().registerIncomingPluginChannel(this, TARGETS_CHANNEL, this);
        getServer().getMessenger().registerOutgoingPluginChannel(this, MARKERS_CHANNEL);
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, this::scanPlayers, 20L, scanInterval);
        getLogger().info("Cookie Client bridge enabled; scan radius: " + scanRadius + " chunks.");
    }

    @Override
    public void onPluginMessageReceived(String channel, Player player, byte[] message) {
        if (!TARGETS_CHANNEL.equals(channel)) return;

        try (DataInputStream input = new DataInputStream(new ByteArrayInputStream(message))) {
            if (input.readUnsignedByte() != PROTOCOL_VERSION)
                throw new IOException("unsupported protocol version");

            int count = input.readUnsignedByte();
            if (count > MAX_TARGETS) throw new IOException("too many custom block targets");

            Set<Material> targets = new HashSet<>();
            for (int i = 0; i < count; i++) {
                String id = readString(input);
                Material material = Material.matchMaterial(id);
                if (material == null || !material.isBlock() || material.isAir())
                    throw new IOException("invalid block ID: " + id);
                targets.add(material);
            }
            if (input.available() != 0) throw new IOException("unexpected trailing bytes");

            UUID playerId = player.getUniqueId();
            connectedClients.add(playerId);
            customTargets.put(playerId, Set.copyOf(targets));
        } catch (IOException | IllegalArgumentException exception) {
            getLogger().log(Level.WARNING, "Rejected malformed Cookie Client settings from "
                    + player.getName() + ": " + exception.getMessage());
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        UUID playerId = event.getPlayer().getUniqueId();
        connectedClients.remove(playerId);
        customTargets.remove(playerId);
    }

    private void scanPlayers() {
        for (Player player : getServer().getOnlinePlayers()) {
            if (!connectedClients.contains(player.getUniqueId())) continue;
            List<Marker> markers = scanPlayer(player);
            sendMarkers(player, markers);
        }
    }

    private List<Marker> scanPlayer(Player player) {
        World world = player.getWorld();
        int centerX = player.getLocation().getChunk().getX();
        int centerZ = player.getLocation().getChunk().getZ();
        Set<Material> targets = customTargets.getOrDefault(player.getUniqueId(), Set.of());
        List<Chunk> chunks = new ArrayList<>();

        for (int x = -scanRadius; x <= scanRadius; x++)
            for (int z = -scanRadius; z <= scanRadius; z++) {
                int chunkX = centerX + x;
                int chunkZ = centerZ + z;
                if (world.isChunkLoaded(chunkX, chunkZ))
                    chunks.add(world.getChunkAt(chunkX, chunkZ));
            }
        chunks.sort(Comparator.comparingInt(chunk ->
                Math.abs(chunk.getX() - centerX) + Math.abs(chunk.getZ() - centerZ)));

        List<Marker> markers = new ArrayList<>();
        for (Chunk chunk : chunks) {
            scanChunk(world, chunk, targets, markers);
            if (markers.size() >= markerLimit) break;
        }
        return markers;
    }

    private void scanChunk(World world, Chunk chunk, Set<Material> targets, List<Marker> markers) {
        int chunkX = chunk.getX();
        int chunkZ = chunk.getZ();
        int undergroundBlockEntities = 0;
        boolean hasStorage = false;

        for (BlockState state : chunk.getTileEntities()) {
            int x = state.getBlock().getX();
            int y = state.getBlock().getY();
            int z = state.getBlock().getZ();
            if (!isUnderground(world, x, y, z)) continue;
            undergroundBlockEntities++;
            if (state instanceof Container) hasStorage = true;
        }

        boolean hasRedstone = false;
        Set<Material> foundTargets = new HashSet<>();
        List<Marker> chunkCustomMarkers = new ArrayList<>();
        int customMarkerCount = 0;
        if (!targets.isEmpty() || !REDSTONE.isEmpty()) {
            int minY = world.getMinHeight();
            int maxY = world.getMaxHeight();
            int[][] surface = new int[16][16];
            for (int x = 0; x < 16; x++)
                for (int z = 0; z < 16; z++)
                    surface[x][z] = world.getHighestBlockYAt(chunkX * 16 + x, chunkZ * 16 + z);

            scanBlocks:
            for (int x = 0; x < 16; x++)
                for (int z = 0; z < 16; z++)
                    for (int y = Math.max(minY, surface[x][z] - scanDepth);
                         y < Math.min(maxY, surface[x][z]); y++) {
                        Material material = chunk.getBlock(x, y, z).getType();
                        if (REDSTONE.contains(material)) hasRedstone = true;
                        if (targets.contains(material) && foundTargets.add(material)
                                && customMarkerCount < 32) {
                            chunkCustomMarkers.add(new Marker(MarkerType.CUSTOM, chunkX * 16 + x, y, chunkZ * 16 + z,
                                    0, material.getKey().toString()));
                            customMarkerCount++;
                        }
                        if (hasRedstone && foundTargets.containsAll(targets)) break scanBlocks;
                        if (markers.size() + chunkCustomMarkers.size() >= markerLimit) break scanBlocks;
                    }
        }

        int centerX = chunkX * 16 + 8;
        int centerZ = chunkZ * 16 + 8;
        int markerY = world.getHighestBlockYAt(centerX, centerZ) + 1;
        boolean hasUndergroundEvidence = undergroundBlockEntities >= susBlockEntityThreshold
                || hasRedstone || !chunkCustomMarkers.isEmpty();
        if (hasRedstone && markers.size() < markerLimit) {
            markers.add(new Marker(MarkerType.REDSTONE, centerX, markerY, centerZ, 0, ""));
        } else if (undergroundBlockEntities >= primeBlockEntityThreshold && markers.size() < markerLimit) {
            markers.add(new Marker(MarkerType.PRIME, centerX, markerY, centerZ,
                    Math.min(100, undergroundBlockEntities * 4), ""));
        } else if (hasUndergroundEvidence && markers.size() < markerLimit) {
            markers.add(new Marker(MarkerType.SUS, centerX, markerY, centerZ,
                    Math.min(100, Math.max(4, undergroundBlockEntities * 4)), ""));
        }
        if (hasStorage && markers.size() < markerLimit)
            markers.add(new Marker(MarkerType.STORAGE, centerX, markerY, centerZ, 0, ""));
        for (Marker marker : chunkCustomMarkers) {
            if (markers.size() >= markerLimit) break;
            markers.add(marker);
        }
    }

    private boolean isUnderground(World world, int x, int y, int z) {
        int surface = world.getHighestBlockYAt(x, z);
        return y < surface && y >= Math.max(world.getMinHeight(), surface - scanDepth);
    }

    private void sendMarkers(Player player, List<Marker> markers) {
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (DataOutputStream output = new DataOutputStream(bytes)) {
                output.writeByte(PROTOCOL_VERSION);
                output.writeByte(markers.size());
                for (Marker marker : markers) {
                    output.writeByte(marker.type().id);
                    output.writeInt(marker.x());
                    output.writeInt(marker.y());
                    output.writeInt(marker.z());
                    output.writeByte(marker.score());
                    writeString(output, marker.blockId());
                }
            }
            player.sendPluginMessage(this, MARKERS_CHANNEL, bytes.toByteArray());
        } catch (IOException exception) {
            getLogger().log(Level.SEVERE, "Could not encode markers for " + player.getName(), exception);
        }
    }

    private static String readString(DataInputStream input) throws IOException {
        int length = readVarInt(input);
        if (length < 0 || length > MAX_STRING_BYTES) throw new IOException("invalid string length");
        byte[] bytes = new byte[length];
        input.readFully(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private static void writeString(DataOutputStream output, String value) throws IOException {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        if (bytes.length > MAX_STRING_BYTES) throw new IOException("string exceeds protocol limit");
        writeVarInt(output, bytes.length);
        output.write(bytes);
    }

    private static int readVarInt(DataInputStream input) throws IOException {
        int value = 0;
        int position = 0;
        byte current;
        do {
            current = input.readByte();
            value |= (current & 0x7F) << position;
            position += 7;
            if (position > 35) throw new IOException("VarInt is too long");
        } while ((current & 0x80) != 0);
        return value;
    }

    private static void writeVarInt(DataOutputStream output, int value) throws IOException {
        while ((value & 0xFFFFFF80) != 0) {
            output.writeByte((value & 0x7F) | 0x80);
            value >>>= 7;
        }
        output.writeByte(value);
    }

    private enum MarkerType {
        SUS(0), STORAGE(1), REDSTONE(2), CUSTOM(3), PRIME(4);

        private final int id;

        MarkerType(int id) {
            this.id = id;
        }
    }

    private record Marker(MarkerType type, int x, int y, int z, int score, String blockId) {}
}

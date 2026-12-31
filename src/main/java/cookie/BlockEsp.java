package cookie;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class BlockEsp {
    private static final int MAX_TARGETS = 8;
    private static final int MAX_MARKERS = 64;
    private static volatile Set<Identifier> targetIds = Set.of();
    private static volatile List<Marker> markers = List.of();
    private static volatile boolean enabled;

    public record Marker(BlockPos pos, Identifier blockId) {}

    private BlockEsp() {}

    public static boolean isEnabled() {
        return enabled;
    }

    public static void toggle() {
        enabled = !enabled;
        if (!enabled) markers = List.of();
    }

    public static Set<Identifier> targets() {
        return targetIds;
    }

    public static List<Marker> markers() {
        return markers;
    }

    public static void clearMarkers() {
        markers = List.of();
    }

    public static boolean addTarget(Identifier id) {
        if (!Registries.BLOCK.containsId(id) || Registries.BLOCK.get(id).getDefaultState().isAir()) return false;
        if (targetIds.contains(id) || targetIds.size() >= MAX_TARGETS) return false;
        Set<Identifier> updated = new LinkedHashSet<>(targetIds);
        updated.add(id);
        targetIds = Set.copyOf(updated);
        enabled = true;
        ServerMarkerBridge.sendTargets();
        return true;
    }

    public static boolean removeTarget(Identifier id) {
        if (!targetIds.contains(id)) return false;
        Set<Identifier> updated = new LinkedHashSet<>(targetIds);
        updated.remove(id);
        targetIds = Set.copyOf(updated);
        ServerMarkerBridge.sendTargets();
        return true;
    }

    static void scan(ServerWorld world, ChunkPos center, int radius) {
        Set<Identifier> ids = targetIds;
        if (!enabled || ids.isEmpty()) {
            markers = List.of();
            return;
        }

        Set<Block> blocks = new LinkedHashSet<>();
        for (Identifier id : ids) blocks.add(Registries.BLOCK.get(id));

        List<ChunkPos> chunks = new ArrayList<>();
        for (int x = -radius; x <= radius; x++)
            for (int z = -radius; z <= radius; z++)
                chunks.add(new ChunkPos(center.x + x, center.z + z));
        chunks.sort(Comparator.comparingInt(pos ->
                Math.abs(pos.x - center.x) + Math.abs(pos.z - center.z)));

        List<Marker> found = new ArrayList<>();
        outer:
        for (ChunkPos pos : chunks) {
            WorldChunk chunk = world.getChunkManager().getWorldChunk(pos.x, pos.z);
            if (chunk == null) continue;

            ChunkSection[] sections = chunk.getSectionArray();
            for (int sectionIndex = 0; sectionIndex < sections.length; sectionIndex++) {
                ChunkSection section = sections[sectionIndex];
                if (!section.hasAny(state -> blocks.contains(state.getBlock()))) continue;

                int sectionY = world.getBottomY() + sectionIndex * 16;
                for (int y = 0; y < 16; y++)
                    for (int x = 0; x < 16; x++)
                        for (int z = 0; z < 16; z++) {
                            BlockState state = section.getBlockState(x, y, z);
                            if (blocks.contains(state.getBlock())) {
                                Identifier id = Registries.BLOCK.getId(state.getBlock());
                                found.add(new Marker(new BlockPos(pos.getStartX() + x, sectionY + y,
                                        pos.getStartZ() + z), id));
                                if (found.size() >= MAX_MARKERS) break outer;
                            }
                        }
            }
        }
        markers = List.copyOf(found);
    }
}

package cookie;

import io.netty.handler.codec.DecoderException;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

public final class ServerMarkerBridge {
    private static final int PROTOCOL_VERSION = 3;
    private static final int MAX_TARGETS = 8;
    private static final int MAX_MARKERS = 64;
    private static volatile List<RemoteMarker> markers = List.of();
    private static volatile boolean connected;
    private static boolean sentTargets;

    public record RemoteMarker(int type, int x, int y, int z, int score, String blockId) {}

    private ServerMarkerBridge() {}

    public static void initialize() {
        PayloadTypeRegistry.playC2S().register(TargetsPayload.ID, TargetsPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(MarkersPayload.ID, MarkersPayload.CODEC);

        ClientPlayNetworking.registerGlobalReceiver(MarkersPayload.ID, (payload, context) -> {
            markers = payload.markers();
            connected = true;
        });
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> clear());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> clear());
    }

    public static void tick(MinecraftClient client) {
        if (client.getNetworkHandler() == null) {
            clear();
            return;
        }
        if (!sentTargets && ClientPlayNetworking.canSend(TargetsPayload.ID))
            sendTargets();
    }

    public static void sendTargets() {
        if (!ClientPlayNetworking.canSend(TargetsPayload.ID)) return;
        List<String> targets = BlockEsp.targets().stream().map(Identifier::toString).toList();
        ClientPlayNetworking.send(new TargetsPayload(targets));
        sentTargets = true;
    }

    public static List<RemoteMarker> markers() {
        if (!Extras.serverMarkers) return List.of();
        return markers.stream().filter(marker -> BaseSignals.isVisible(marker.type())).toList();
    }

    public static boolean isConnected() {
        return connected;
    }

    public static boolean hasServerChannel() {
        return ClientPlayNetworking.canSend(TargetsPayload.ID);
    }

    private static void clear() {
        markers = List.of();
        connected = false;
        sentTargets = false;
    }

    private record TargetsPayload(List<String> targets) implements CustomPayload {
        private static final Id<TargetsPayload> ID =
                new Id<>(Identifier.of("cookieclient", "targets"));
        private static final PacketCodec<RegistryByteBuf, TargetsPayload> CODEC =
                PacketCodec.ofStatic(TargetsPayload::encode, TargetsPayload::decode);

        private TargetsPayload {
            targets = List.copyOf(targets);
        }

        private static void encode(RegistryByteBuf buf, TargetsPayload payload) {
            if (payload.targets().size() > MAX_TARGETS) throw new IllegalArgumentException("Too many block targets");
            buf.writeByte(PROTOCOL_VERSION);
            buf.writeByte(payload.targets().size());
            for (String target : payload.targets()) buf.writeString(target, 128);
        }

        private static TargetsPayload decode(RegistryByteBuf buf) {
            if (buf.readUnsignedByte() != PROTOCOL_VERSION) throw new DecoderException("Unsupported protocol version");
            int count = buf.readUnsignedByte();
            if (count > MAX_TARGETS) throw new DecoderException("Too many block targets");
            List<String> targets = new ArrayList<>(count);
            for (int i = 0; i < count; i++) targets.add(buf.readString(128));
            return new TargetsPayload(targets);
        }

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    private record MarkersPayload(List<RemoteMarker> markers) implements CustomPayload {
        private static final Id<MarkersPayload> ID =
                new Id<>(Identifier.of("cookieclient", "markers"));
        private static final PacketCodec<RegistryByteBuf, MarkersPayload> CODEC =
                PacketCodec.ofStatic(MarkersPayload::encode, MarkersPayload::decode);

        private MarkersPayload {
            markers = List.copyOf(markers);
        }

        private static void encode(RegistryByteBuf buf, MarkersPayload payload) {
            if (payload.markers().size() > MAX_MARKERS) throw new IllegalArgumentException("Too many markers");
            buf.writeByte(PROTOCOL_VERSION);
            buf.writeByte(payload.markers().size());
            for (RemoteMarker marker : payload.markers()) {
                buf.writeByte(marker.type());
                buf.writeInt(marker.x());
                buf.writeInt(marker.y());
                buf.writeInt(marker.z());
                buf.writeByte(marker.score());
                buf.writeString(marker.blockId(), 128);
            }
        }

        private static MarkersPayload decode(RegistryByteBuf buf) {
            if (buf.readUnsignedByte() != PROTOCOL_VERSION) throw new DecoderException("Unsupported protocol version");
            int count = buf.readUnsignedByte();
            if (count > MAX_MARKERS) throw new DecoderException("Too many markers");
            List<RemoteMarker> markers = new ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                int type = buf.readUnsignedByte();
                if (type > 10) throw new DecoderException("Unknown marker type");
                markers.add(new RemoteMarker(type, buf.readInt(), buf.readInt(), buf.readInt(),
                        buf.readUnsignedByte(), buf.readString(128)));
            }
            return new MarkersPayload(markers);
        }

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }
}

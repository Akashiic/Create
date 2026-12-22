package createdev;

import java.util.Arrays;

import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.WorldServer;

import com.akashic.modern.neoforge.common.ModConfigSpec;
import com.akashic.modern.neoforge.network.PacketDistributor;
import com.akashic.modern.neoforge.network.event.RegisterPayloadHandlersEvent;
import com.akashic.modern.neoforge.network.handling.IPayloadContext;
import com.akashic.modern.neoforged.bus.api.IEventBus;
import com.akashic.modern.neoforged.fml.ModContainer;
import com.akashic.modern.neoforged.fml.common.Mod;
import com.akashic.modern.neoforged.fml.config.ModConfig;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.network.protocol.common.custom.CustomPacketPayload;
import com.akashic.modern.world.level.ChunkPos;

/** Os pacotes e a configuração que o {@link NetworkCheck} usa, e o que o servidor faz a pedido dele. */
@Mod("createdevnet")
public final class NetworkProbe {

    record Ask(String what, byte[] data) implements CustomPacketPayload {

        static final Type<Ask> TYPE = new Type<>(new ResourceLocation("createdev", "ask"));
        static final StreamCodec<RegistryFriendlyByteBuf, Ask> CODEC = StreamCodec
            .composite(ByteBufCodecs.STRING_UTF8, Ask::what, ByteBufCodecs.BYTE_ARRAY, Ask::data, Ask::new);

        @Override
        public Type<Ask> type() {
            return TYPE;
        }
    }

    record Answer(String what, byte[] data) implements CustomPacketPayload {

        static final Type<Answer> TYPE = new Type<>(new ResourceLocation("createdev", "answer"));
        static final StreamCodec<RegistryFriendlyByteBuf, Answer> CODEC = StreamCodec
            .composite(ByteBufCodecs.STRING_UTF8, Answer::what, ByteBufCodecs.BYTE_ARRAY, Answer::data, Answer::new);

        @Override
        public Type<Answer> type() {
            return TYPE;
        }

        static Answer of(String what) {
            return new Answer(what, new byte[0]);
        }
    }

    static final ModConfigSpec.IntValue VALUE;
    private static final ModConfigSpec SPEC;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        VALUE = builder.defineInRange("value", 1, 0, 100);
        SPEC = builder.build();
    }

    static final int AT_START = 7;
    static final int CHANGED = 42;
    static final int BIG = 3_000_000;

    private static EntityCow cow;

    public NetworkProbe(IEventBus bus, ModContainer container) {
        if (!CreateDev.NETWORK) return;
        container.registerConfig(ModConfig.Type.SERVER, SPEC, "createdev-server.toml");
        bus.addListener(
            (RegisterPayloadHandlersEvent event) -> event.registrar("1")
                .playToServer(Ask.TYPE, Ask.CODEC, NetworkProbe::asked)
                .playToClient(Answer.TYPE, Answer.CODEC, (answer, context) -> NetworkCheck.received(answer, context)));
    }

    static void serverStarted() {
        VALUE.set(AT_START);
        VALUE.save();
    }

    /** Conteúdo que denuncia pedaços trocados, repetidos ou faltando. */
    static byte[] pattern(int length) {
        byte[] data = new byte[length];
        for (int i = 0; i < length; i++) data[i] = (byte) (i * 31 + (i >> 8) * 7 + (i >> 16));
        return data;
    }

    private static void asked(Ask ask, IPayloadContext context) {
        EntityPlayerMP player = (EntityPlayerMP) context.player();
        WorldServer level = (WorldServer) player.worldObj;
        switch (ask.what()) {
            case "echo" -> context.reply(new Answer("echo", ask.data()));
            case "big" -> {
                boolean whole = Arrays.equals(ask.data(), pattern(ask.data().length));
                PacketDistributor
                    .sendToPlayer(player, new Answer("big " + whole, pattern(BIG)), Answer.of("after big"));
            }
            case "fail" -> throw new IllegalStateException("erro de propósito, para ver se a conexão continua");
            case "spread" -> {
                double x = player.posX + 30, y = player.posY, z = player.posZ;
                PacketDistributor.sendToPlayersNear(level, null, x, y, z, 31, Answer.of("near"));
                PacketDistributor.sendToPlayersNear(level, null, x, y, z, 29, Answer.of("WRONG far"));
                PacketDistributor.sendToPlayersNear(level, player, x, y, z, 31, Answer.of("WRONG excluded"));
                PacketDistributor.sendToPlayersInDimension(level, Answer.of("dimension"));
                PacketDistributor.sendToPlayersInDimension(
                    MinecraftServer.getServer()
                        .worldServerForDimension(-1),
                    Answer.of("WRONG dimension"));
                PacketDistributor.sendToAllPlayers(Answer.of("all"));
                ChunkPos chunk = new ChunkPos(player.chunkCoordX, player.chunkCoordZ);
                PacketDistributor.sendToPlayersTrackingChunk(level, chunk, Answer.of("chunk"));
                PacketDistributor
                    .sendToPlayersTrackingChunk(level, new ChunkPos(chunk.x + 100, chunk.z), Answer.of("WRONG chunk"));
                PacketDistributor.sendToPlayersTrackingEntity(player, Answer.of("WRONG self"));
                PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, Answer.of("self"));
            }
            case "cow" -> {
                cow = new EntityCow(level);
                cow.setPosition(player.posX + 2, player.posY, player.posZ);
                level.spawnEntityInWorld(cow);
            }
            case "seen" -> {
                PacketDistributor.sendToPlayersTrackingEntity(cow, Answer.of("cow"));
                cow.setDead();
            }
            case "config" -> {
                VALUE.set(CHANGED);
                VALUE.save();
            }
            default -> throw new IllegalArgumentException(ask.what());
        }
    }
}

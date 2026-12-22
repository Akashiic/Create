package createdev;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiDisconnected;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.multiplayer.GuiConnecting;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;

import com.akashic.modern.core.Registry;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.neoforge.client.event.ClientPlayerNetworkEvent;
import com.akashic.modern.neoforge.network.PacketDistributor;
import com.akashic.modern.neoforge.network.handling.IPayloadContext;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.network.internal.FMLProxyPacket;
import io.netty.buffer.Unpooled;

/**
 * Confere os pacotes e a configuração do servidor, primeiro em um mundo local e depois em um servidor dedicado nesta
 * máquina. Uso: {@code dev/rede.sh}.
 */
public class NetworkCheck extends EventScript {

    private static final List<String> ANSWERS = new ArrayList<>();
    private static byte[] echoed;
    private static byte[] big;
    private static Object receiver;

    private final Minecraft mc = Minecraft.getMinecraft();
    private boolean started;
    private Integer valueOnJoin;

    public NetworkCheck() {
        probe(ClientPlayerNetworkEvent.LoggingIn.class, e -> valueOnJoin = NetworkProbe.VALUE.get());
    }

    static void received(NetworkProbe.Answer answer, IPayloadContext context) {
        ANSWERS.add(answer.what());
        receiver = context.player();
        if (answer.what()
            .equals("echo")) echoed = answer.data();
        if (answer.what()
            .startsWith("big")) big = answer.data();
    }

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!started) {
            if (!(mc.currentScreen instanceof GuiMainMenu)) return;
            started = true;
            mc.gameSettings.pauseOnLostFocus = false;
            mc.gameSettings.renderDistanceChunks = 4;
            step(100, () -> {
                WorldSettings settings = new WorldSettings(
                    1,
                    WorldSettings.GameType.CREATIVE,
                    false,
                    false,
                    WorldType.FLAT);
                mc.launchIntegratedServer("rede" + System.currentTimeMillis(), "rede", settings);
            });
            inWorld("local");
            step(40, () -> {
                mc.theWorld.sendQuittingDisconnectingPacket();
                mc.loadWorld((WorldClient) null);
                mc.displayGuiScreen(new GuiMainMenu());
                valueOnJoin = null;
            });
            step(200, () -> {
                check("sem mundo a configuração do servidor fica fechada", closed());
                mc.displayGuiScreen(new GuiConnecting(new GuiMainMenu(), mc, "localhost", 25565));
            });
            inWorld("dedicado");
            step(40, () -> mc.getNetHandler()
                .addToSendQueue(
                    new FMLProxyPacket(Unpooled.wrappedBuffer(new byte[] { 0, 3, 'a', ':', 'b' }), "create|payload")));
            step(1, () -> {
                check("um pacote desconhecido derruba a conexão", mc.currentScreen instanceof GuiDisconnected);
                check("e a configuração daquele servidor é esquecida", closed());
            });
        }
        tick();
    }

    private static boolean closed() {
        try {
            NetworkProbe.VALUE.get();
            return false;
        } catch (IllegalStateException e) {
            return true;
        }
    }

    private static void ask(String what) {
        ask(what, new byte[0]);
    }

    private static void ask(String what, byte[] data) {
        PacketDistributor.sendToServer(new NetworkProbe.Ask(what, data));
    }

    private void inWorld(String where) {
        step(10, () -> {
            check(where + ": entrou", mc.thePlayer != null);
            same(where + ": configuração antes de entrar", NetworkProbe.AT_START, valueOnJoin);
            ANSWERS.clear();
            ask("fail");
            ask("echo", NetworkProbe.pattern(300));
        });
        step(40, () -> {
            same(where + ": ida e volta depois de um erro", List.of("echo"), ANSWERS);
            check(where + ": conteúdo", Arrays.equals(echoed, NetworkProbe.pattern(300)));
            check(where + ": jogador do pacote", receiver == mc.thePlayer);
            ANSWERS.clear();
            ask("big", NetworkProbe.pattern(200_000));
            ask("echo", new byte[] { 9 });
            boolean refused = false;
            try {
                PacketDistributor.sendToServer(NetworkProbe.Answer.of("echo"));
            } catch (UnsupportedOperationException e) {
                refused = true;
            }
            check(where + ": lado errado recusado", refused);
        });
        step(20, () -> {
            same(where + ": ordem com pacotes grandes", List.of("big true", "after big", "echo"), ANSWERS);
            check(where + ": pacote grande inteiro", Arrays.equals(big, NetworkProbe.pattern(NetworkProbe.BIG)));
            ANSWERS.clear();
            ask("spread");
            ask("cow");
        });
        step(20, () -> {
            same(where + ": quem recebe", List.of("near", "dimension", "all", "chunk", "self"), ANSWERS);
            ANSWERS.clear();
            ask("seen");
            ask("config");
        });
        step(1, () -> {
            for (Registry<?> registry : List.<Registry<?>>of(
                BuiltInRegistries.ITEM,
                BuiltInRegistries.BLOCK,
                BuiltInRegistries.FLUID,
                BuiltInRegistries.MOB_EFFECT,
                BuiltInRegistries.ENTITY_TYPE,
                BuiltInRegistries.PARTICLE_TYPE,
                BuiltInRegistries.DATA_COMPONENT_TYPE))
                same(where + ": registro " + registry.key()
                    .location(), null, roundTrip(registry));
        });
        step(1, () -> {
            same(where + ": quem vê a vaca", List.of("cow"), ANSWERS);
            same(where + ": configuração mudada", NetworkProbe.CHANGED, NetworkProbe.VALUE.get());
        });
    }

    /** @return o primeiro objeto que volta diferente, ou {@code null} se todos voltam iguais */
    private static <T> Object roundTrip(Registry<T> registry) {
        StreamCodec<RegistryFriendlyByteBuf, T> codec = ByteBufCodecs.registry(registry.key());
        if (registry.size() == 0) return "vazio";
        for (T value : registry) {
            RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer());
            codec.encode(buffer, value);
            if (codec.decode(buffer) != value || buffer.isReadable()) return registry.getKey(value);
        }
        return null;
    }

    @Override
    void finished() {
        FMLCommonHandler.instance()
            .exitJava(0, false);
    }
}

package createdev;

import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.gui.inventory.GuiCrafting;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.item.EntityEnderPearl;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.BufferUtils;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import com.akashic.modern.blaze3d.platform.InputConstants;
import com.akashic.modern.client.Camera;
import com.akashic.modern.neoforge.client.event.ClientPlayerNetworkEvent;
import com.akashic.modern.neoforge.client.event.ClientTickEvent;
import com.akashic.modern.neoforge.client.event.InputEvent;
import com.akashic.modern.neoforge.client.event.RenderArmEvent;
import com.akashic.modern.neoforge.client.event.RenderFrameEvent;
import com.akashic.modern.neoforge.client.event.RenderHandEvent;
import com.akashic.modern.neoforge.client.event.RenderHighlightEvent;
import com.akashic.modern.neoforge.client.event.RenderLevelStageEvent;
import com.akashic.modern.neoforge.client.event.RenderPlayerEvent;
import com.akashic.modern.neoforge.client.event.ViewportEvent;
import com.akashic.modern.neoforge.common.util.TriState;
import com.akashic.modern.neoforge.event.entity.EntityEvent;
import com.akashic.modern.neoforge.event.entity.player.PlayerInteractEvent;
import com.akashic.modern.neoforge.event.tick.LevelTickEvent;
import com.akashic.modern.neoforge.internal.ForgeBridge;
import com.akashic.modern.server.packs.resources.ClientResourceManager;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.entity.EntityDimensions;
import com.akashic.modern.world.item.Hands;
import com.akashic.modern.world.phys.Vec3;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Joga sozinho em um mundo local e confere cada evento do cliente. Os cliques e as teclas entram pela fila do LWJGL,
 * como se viessem do mouse e do teclado. Uso: {@code dev/cena.sh -Dcreatedev.events=true}.
 */
public class ClientEventCheck extends EventScript {

    private static final int FLOOR = 100;
    private static final int LEFT = 0;
    private static final int RIGHT = 1;
    private static final int MIDDLE = 2;
    private static final float DOWN = 90;
    private static final float UP = -90;

    private final Minecraft mc = Minecraft.getMinecraft();
    private final Probe<ClientPlayerNetworkEvent.LoggingIn> joined;
    private final Probe<ClientPlayerNetworkEvent.LoggingOut> left;
    private boolean started;
    private boolean planned;
    /** Se o braço balançou no último clique. */
    private boolean swung;
    private int x;
    private int z;

    public ClientEventCheck() {
        ForgeBridge.init();
        joined = probe(ClientPlayerNetworkEvent.LoggingIn.class, e -> {});
        left = probe(ClientPlayerNetworkEvent.LoggingOut.class, e -> {});
    }

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!started) {
            if (!(mc.currentScreen instanceof GuiMainMenu)) return;
            started = true;
            mc.gameSettings.pauseOnLostFocus = false;
            mc.gameSettings.renderDistanceChunks = 4;
            mc.gameSettings.viewBobbing = false;
            WorldSettings settings = new WorldSettings(1, WorldSettings.GameType.CREATIVE, false, false, WorldType.FLAT);
            settings.enableCommands();
            mc.launchIntegratedServer("eventos" + System.currentTimeMillis(), "eventos", settings);
            return;
        }
        if (!planned) {
            if (mc.theWorld == null || mc.thePlayer == null || mc.currentScreen != null) return;
            planned = true;
            plan();
        }
        tick();
    }

    // Peças do roteiro

    private final Queue<Runnable> serverWork = new ConcurrentLinkedQueue<>();

    @SubscribeEvent
    public void serverTick(TickEvent.ServerTickEvent event) {
        for (Runnable work; (work = serverWork.poll()) != null;) work.run();
    }

    /** Faz algo na linha de execução do servidor e espera terminar. */
    private <T> T onServer(Supplier<T> action) {
        CompletableFuture<T> done = new CompletableFuture<>();
        serverWork.add(() -> {
            try {
                done.complete(action.get());
            } catch (Throwable e) {
                done.completeExceptionally(e);
            }
        });
        return done.orTimeout(10, TimeUnit.SECONDS)
            .join();
    }

    private void doOnServer(Runnable action) {
        onServer(() -> {
            action.run();
            return null;
        });
    }

    private boolean emptyOnBothSides(int x, int y, int z) {
        return mc.theWorld.isAirBlock(x, y, z) && onServer(() -> server().isAirBlock(x, y, z));
    }

    private WorldServer server() {
        return MinecraftServer.getServer().worldServers[0];
    }

    private EntityPlayerMP serverPlayer() {
        return (EntityPlayerMP) server().playerEntities.get(0);
    }

    private void look(float yaw, float pitch) {
        mc.thePlayer.rotationYaw = mc.thePlayer.prevRotationYaw = yaw;
        mc.thePlayer.rotationPitch = mc.thePlayer.prevRotationPitch = pitch;
    }

    private void hold(ItemStack stack) {
        doOnServer(() -> {
            serverPlayer().inventory.setInventorySlotContents(0, stack);
            serverPlayer().inventoryContainer.detectAndSendChanges();
        });
    }

    private void mode(WorldSettings.GameType type) {
        doOnServer(() -> {
            serverPlayer().setGameType(type);
            if (type.isCreative()) {
                serverPlayer().capabilities.isFlying = false;
                serverPlayer().sendPlayerAbilities();
            }
        });
    }

    /** De volta ao centro do piso, olhando para baixo. */
    private void backToCenter() {
        doOnServer(() -> serverPlayer().playerNetServerHandler.setPlayerLocation(x + 0.5, FLOOR + 1, z + 0.5, 0, DOWN));
    }

    /** O bloco embaixo do jogador, que é o que ele acerta olhando para baixo. */
    private void under(Block block) {
        doOnServer(() -> server().setBlock(x, FLOOR, z, block, 0, 3));
    }

    private static Object lwjgl(String type, String method, Object... args) {
        try {
            for (var m : Class.forName("org.lwjglx.input." + type)
                .getMethods()) if (m.getName()
                    .equals(method) && m.getParameterCount() == args.length) return m.invoke(null, args);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        throw new IllegalStateException(method);
    }

    private static void button(int button, boolean down) {
        lwjgl("Mouse", "addButtonEvent", button, down);
    }

    private static void wheel(double clicks) {
        lwjgl("Mouse", "addWheelEvent", clicks);
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static void key(int key, boolean down) {
        try {
            Class state = Class.forName("org.lwjglx.input.Keyboard$KeyState");
            lwjgl(
                "Keyboard",
                "addRawKeyEvent",
                Class.forName("org.lwjglx.input.Keyboard$KeyEvent")
                    .getConstructor(int.class, int.class, int.class, state, long.class)
                    .newInstance(key, key, 0, Enum.valueOf(state, down ? "PRESS" : "RELEASE"), System.nanoTime()));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Aperta e solta, e espera o servidor responder. */
    private void click(int button) {
        step(2, () -> {
            mc.inGameHasFocus = true;
            mc.thePlayer.isSwingInProgress = false;
            button(button, true);
        });
        step(8, () -> {
            swung = mc.thePlayer.isSwingInProgress;
            button(button, false);
        });
    }

    /** Conta um evento em cada lado; os dois chegam pelo mesmo barramento, em linhas de execução diferentes. */
    private static final class Sides {

        final AtomicInteger client = new AtomicInteger();
        final AtomicInteger server = new AtomicInteger();

        void count(PlayerInteractEvent e) {
            (e.getLevel().isRemote ? client : server).incrementAndGet();
        }

        @Override
        public String toString() {
            return "cliente " + (client.get() > 0) + ", servidor " + (server.get() > 0);
        }
    }

    private static final String BOTH = "cliente true, servidor true";
    private static final String NONE = "cliente false, servidor false";

    // Roteiro

    private void plan() {
        step(20, () -> {
            check("entrada no mundo", joined.calls == 1 && joined.last.getPlayer() == mc.thePlayer);
            check("conexão na entrada", joined.last.getConnection() != null);
            x = (int) Math.floor(mc.thePlayer.posX);
            z = (int) Math.floor(mc.thePlayer.posZ);
            doOnServer(() -> {
                for (int dx = -6; dx <= 6; dx++)
                    for (int dz = -6; dz <= 6; dz++) server().setBlock(x + dx, FLOOR, z + dz, Blocks.stone, 0, 3);
                server().setWorldTime(6000);
            });
            mode(WorldSettings.GameType.CREATIVE);
            backToCenter();
        });
        cycle();
        input();
        useBlocks();
        useItems();
        if (Loader.isModLoaded("backhand")) offhand();
        attack();
        pick();
        entities();
        hands();
        world();
        camera();
        fog();
        resources();
        step(20, () -> {
            mc.theWorld.sendQuittingDisconnectingPacket();
            mc.loadWorld((WorldClient) null);
            mc.displayGuiScreen(new GuiMainMenu());
        });
        step(1, () -> same("saída do mundo", 1, left.calls));
    }

    @Override
    void finished() {
        FMLCommonHandler.instance()
            .exitJava(0, false);
    }

    private void cycle() {
        Probe<?>[] p = new Probe<?>[6];
        int[] world = new int[1];
        step(10, () -> {
            p[0] = probe(ClientTickEvent.Pre.class, e -> {});
            p[1] = probe(ClientTickEvent.Post.class, e -> {});
            p[2] = probe(RenderFrameEvent.Pre.class, e -> {});
            p[3] = probe(RenderFrameEvent.Post.class, e -> {});
            p[4] = probe(LevelTickEvent.Pre.class, e -> { if (e.getLevel() == mc.theWorld) world[0]++; });
            p[5] = probe(LevelTickEvent.Post.class, e -> { if (e.getLevel() == mc.theWorld) world[0]++; });
        });
        step(0, () -> {
            check("tiques do cliente: " + p[0].calls + " e " + p[1].calls, Math.abs(p[0].calls - 11) <= 1
                && Math.abs(p[1].calls - 11) <= 1);
            check("quadros: " + p[2].calls + " e " + p[3].calls, p[2].calls > 0
                && Math.abs(p[2].calls - p[3].calls) <= 1);
            check("tiques do mundo do cliente: " + world[0], Math.abs(world[0] - 22) <= 2);
            for (Probe<?> probe : p) probe.close();
        });
    }

    private void input() {
        Probe<?>[] p = new Probe<?>[4];
        boolean[] cancel = new boolean[1];
        step(3, () -> {
            p[0] = probe(InputEvent.Key.class, e -> {});
            p[1] = probe(InputEvent.MouseButton.Pre.class, e -> e.setCanceled(cancel[0]));
            p[2] = probe(InputEvent.MouseButton.Post.class, e -> {});
            p[3] = probe(InputEvent.MouseScrollingEvent.class, e -> e.setCanceled(cancel[0]));
            key(Keyboard.KEY_J, true);
        });
        step(3, () -> {
            var e = (InputEvent.Key) p[0].last;
            check("tecla apertada", e != null && e.getKey() == InputConstants.KEY_J && e.getAction() == InputConstants.PRESS);
            key(Keyboard.KEY_J, false);
        });
        step(3, () -> {
            var e = (InputEvent.Key) p[0].last;
            check("tecla solta", e != null && e.getAction() == InputConstants.RELEASE);
            same("teclas avisadas uma vez cada", 2, p[0].calls);
            mc.thePlayer.inventory.currentItem = 4;
            wheel(-1);
        });
        step(3, () -> {
            var e = (InputEvent.MouseScrollingEvent) p[3].last;
            same("giro da roda", -1.0, e == null ? null : e.getScrollDeltaY());
            same("a roda troca o item", 5, mc.thePlayer.inventory.currentItem);
            cancel[0] = true;
            wheel(-1);
        });
        step(3, () -> {
            same("a roda cancelada não troca", 5, mc.thePlayer.inventory.currentItem);
            mc.thePlayer.inventory.currentItem = 0;
            p[1].calls = p[2].calls = 0;
            look(0, UP);
            button(LEFT, true);
        });
        step(3, () -> {
            check("botão cancelado não vira ação", !mc.gameSettings.keyBindAttack.getIsKeyPressed());
            same("botão avisado antes", 1, p[1].calls);
            button(LEFT, false);
        });
        step(5, () -> {
            cancel[0] = false;
            mc.displayGuiScreen(new GuiInventory(mc.thePlayer));
        });
        step(3, () -> {
            p[0].calls = p[1].calls = p[2].calls = 0;
            check("tela aberta", mc.currentScreen instanceof GuiContainerCreative || mc.currentScreen instanceof GuiInventory);
            button(MIDDLE, true);
            button(MIDDLE, false);
            key(Keyboard.KEY_J, true);
            key(Keyboard.KEY_J, false);
        });
        step(3, () -> {
            same("botões em uma tela, antes", 2, p[1].calls);
            same("botões em uma tela, depois", 2, p[2].calls);
            same("teclas em uma tela", 2, p[0].calls);
            for (Probe<?> probe : p) probe.close();
            mc.displayGuiScreen(null);
        });
    }

    private void useBlocks() {
        Sides[] block = new Sides[1], item = new Sides[1];
        Probe<?>[] p = new Probe<?>[3];
        InteractionResult[] answer = { InteractionResult.SUCCESS };
        boolean[] cancel = { true }, keyCancel = { false }, swing = { true };
        TriState[] use = { TriState.DEFAULT, TriState.DEFAULT };
        Vec3[] where = new Vec3[1];
        Runnable reset = () -> {
            block[0] = new Sides();
            item[0] = new Sides();
        };
        step(10, () -> {
            hold(new ItemStack(Items.stick));
            under(Blocks.crafting_table);
            look(0, DOWN);
            reset.run();
            p[0] = probe(PlayerInteractEvent.RightClickBlock.class, e -> {
                block[0].count(e);
                if (e.getLevel().isRemote) where[0] = e.getHitVec()
                    .getLocation();
                e.setUseBlock(use[0]);
                e.setUseItem(use[1]);
                if (cancel[0]) {
                    e.setCanceled(true);
                    e.setCancellationResult(answer[0]);
                }
            });
            p[1] = probe(PlayerInteractEvent.RightClickItem.class, e -> item[0].count(e));
            p[2] = probe(InputEvent.InteractionKeyMappingTriggered.class, e -> {
                if (!e.isUseItem()) return;
                e.setCanceled(keyCancel[0]);
                e.setSwingHand(swing[0]);
            });
        });
        click(RIGHT);
        step(5, () -> {
            same("bloco resolvido com sucesso", BOTH, block[0].toString());
            same("e o item não é usado", NONE, item[0].toString());
            check("e o braço balança", swung);
            check("e a bancada não abre", mc.currentScreen == null);
            check("ponto exato do clique: " + where[0], where[0] != null && Math.abs(where[0].y - (FLOOR + 1)) < 0.01
                && Math.abs(where[0].x - (x + 0.5)) < 0.01);
            reset.run();
            answer[0] = InteractionResult.FAIL;
        });
        click(RIGHT);
        step(5, () -> {
            same("bloco recusado", BOTH, block[0].toString());
            same("e o item também não é usado", NONE, item[0].toString());
            check("e o braço fica parado", !swung);
            reset.run();
            answer[0] = InteractionResult.PASS;
        });
        click(RIGHT);
        step(5, () -> {
            same("bloco ignorado", BOTH, block[0].toString());
            same("passa a vez ao item", BOTH, item[0].toString());
            check("e a bancada continua fechada", mc.currentScreen == null);
            reset.run();
            keyCancel[0] = true;
        });
        click(RIGHT);
        step(5, () -> {
            same("clique barrado na tecla", NONE, block[0].toString());
            check("balança o braço", swung);
            swing[0] = false;
        });
        step(10, () -> {});
        click(RIGHT);
        step(5, () -> {
            check("barrado sem balançar", !swung);
            reset.run();
            keyCancel[0] = false;
            swing[0] = true;
            cancel[0] = false;
            use[0] = TriState.FALSE;
        });
        click(RIGHT);
        step(5, () -> {
            check("bloco proibido não abre", mc.currentScreen == null);
            same("mas o item é usado depois", BOTH, item[0].toString());
            use[0] = TriState.DEFAULT;
        });
        click(RIGHT);
        step(5, () -> {
            check("sem resposta a bancada abre", mc.currentScreen instanceof GuiCrafting);
            mc.thePlayer.closeScreen();
        });
        step(5, () -> key(Keyboard.KEY_LSHIFT, true));
        click(RIGHT);
        step(2, () -> {
            check("agachado", mc.thePlayer.isSneaking());
            check("agachado com item a bancada não abre", mc.currentScreen == null);
            use[0] = TriState.TRUE;
        });
        click(RIGHT);
        step(5, () -> {
            check("agachado, mas com o bloco permitido, abre", mc.currentScreen instanceof GuiCrafting);
            mc.thePlayer.closeScreen();
            key(Keyboard.KEY_LSHIFT, false);
            for (Probe<?> probe : p) probe.close();
            under(Blocks.stone);
        });
        step(5, () -> hold(new ItemStack(Blocks.stone)));
        step(2, () -> {
            p[0] = probe(PlayerInteractEvent.RightClickBlock.class, e -> e.setUseItem(TriState.FALSE));
            look(0, 50);
        });
        click(RIGHT);
        step(2, () -> {
            check("item proibido não é colocado", emptyOnBothSides(x, FLOOR + 1, z + 1));
            p[0].close();
        });
    }

    private void useItems() {
        List<InteractionHand> hands = new ArrayList<>();
        Sides[] item = new Sides[1];
        Probe<?>[] p = new Probe<?>[2];
        step(10, () -> {
            hold(new ItemStack(Items.ender_pearl));
            look(0, UP);
            item[0] = new Sides();
            p[0] = probe(PlayerInteractEvent.RightClickItem.class, e -> {
                item[0].count(e);
                e.setCanceled(true);
                e.setCancellationResult(InteractionResult.SUCCESS);
            });
            p[1] = probe(PlayerInteractEvent.RightClickEmpty.class, e -> hands.add(e.getHand()));
        });
        click(RIGHT);
        step(10, () -> {
            same("item no ar", BOTH, item[0].toString());
            check("balança o braço ao usar", swung);
            same("com item não é clique vazio", 0, p[1].calls);
            item[0] = new Sides();
            hold(null);
        });
        click(RIGHT);
        step(2, () -> {
            same(
                "clique direito vazio, por mão",
                Loader.isModLoaded("backhand") ? List.of(InteractionHand.MAIN_HAND, InteractionHand.OFF_HAND)
                    : List.of(InteractionHand.MAIN_HAND),
                hands);
            same("de mão vazia não há item", NONE, item[0].toString());
            for (Probe<?> probe : p) probe.close();
        });
    }

    /** Com o Backhand: um graveto na principal, que não faz nada, e uma pérola na segunda. */
    private void offhand() {
        Probe<?>[] p = new Probe<?>[2];
        List<String> asked = Collections.synchronizedList(new ArrayList<>());
        boolean[] cancel = { true };
        step(10, () -> {
            hold(new ItemStack(Items.stick));
            doOnServer(() -> {
                Hands.get()
                    .setOffhand(serverPlayer(), new ItemStack(Items.ender_pearl));
                serverPlayer().inventoryContainer.detectAndSendChanges();
            });
            look(0, UP);
        });
        step(2, () -> {
            check("pérola na segunda mão", mc.thePlayer.getOffhandItem()
                .getItem() == Items.ender_pearl);
            p[0] = probe(PlayerInteractEvent.RightClickItem.class, e -> {
                EntityPlayer player = e.getEntity();
                asked.add(
                    (e.getLevel().isRemote ? "cliente " : "servidor ") + e.getHand()
                        + " "
                        + e.getItemStack()
                            .getItem()
                            .getUnlocalizedName()
                        + (player.getMainHandItem()
                            .getItem() == Items.stick ? "" : ", mas a principal mudou"));
                if (cancel[0] && e.getHand() == InteractionHand.OFF_HAND) {
                    e.setCanceled(true);
                    e.setCancellationResult(InteractionResult.SUCCESS);
                }
            });
            p[1] = probe(InputEvent.InteractionKeyMappingTriggered.class, e -> asked.add("tecla " + e.getHand()));
        });
        click(RIGHT);
        step(5, () -> {
            asked.removeIf(line -> line.startsWith("servidor MAIN_HAND"));
            check(
                "ordem das duas mãos: " + asked,
                asked.size() == 5 && asked.subList(0, 4)
                    .equals(
                        List.of("tecla MAIN_HAND", "cliente MAIN_HAND item.stick", "tecla OFF_HAND",
                            "cliente OFF_HAND item.enderPearl"))
                    && asked.get(4)
                        .equals("servidor OFF_HAND item.enderPearl"));
            check("a pérola não foi jogada", mc.theWorld.getLoadedEntityList()
                .stream()
                .noneMatch(o -> o instanceof EntityEnderPearl));
            for (Probe<?> probe : p) probe.close();
            doOnServer(() -> {
                Hands.get()
                    .setOffhand(serverPlayer(), null);
                serverPlayer().inventoryContainer.detectAndSendChanges();
            });
        });
    }

    private void attack() {
        Probe<?>[] p = new Probe<?>[3];
        boolean[] keyCancel = new boolean[1], denyItem = new boolean[1], cancel = new boolean[1];
        AtomicInteger start = new AtomicInteger(), held = new AtomicInteger();
        step(10, () -> {
            look(0, UP);
            p[0] = probe(PlayerInteractEvent.LeftClickEmpty.class, e -> {});
            p[1] = probe(InputEvent.InteractionKeyMappingTriggered.class, e -> {
                if (e.isAttack()) e.setCanceled(keyCancel[0]);
            });
        });
        click(LEFT);
        step(10, () -> {
            same("clique esquerdo vazio", 1, p[0].calls);
            keyCancel[0] = true;
        });
        click(LEFT);
        step(5, () -> {
            same("ataque barrado na tecla", 1, p[0].calls);
            keyCancel[0] = false;
            look(0, DOWN);
            cancel[0] = true;
            p[2] = probe(PlayerInteractEvent.LeftClickBlock.class, e -> {
                if (e.getLevel().isRemote) {
                    if (e.getAction() == PlayerInteractEvent.LeftClickBlock.Action.START) start.incrementAndGet();
                    if (e.getAction() == PlayerInteractEvent.LeftClickBlock.Action.CLIENT_HOLD) held.incrementAndGet();
                }
                if (cancel[0]) e.setCanceled(true);
                else if (denyItem[0]) e.setUseItem(TriState.FALSE);
            });
        });
        click(LEFT);
        step(5, () -> {
            check("clique esquerdo avisado: " + start, start.get() >= 1);
            check("bloco protegido no criativo", mc.theWorld.getBlock(x, FLOOR, z) == Blocks.stone);
            cancel[0] = false;
        });
        click(LEFT);
        step(5, () -> {
            check("e sem proteção some", emptyOnBothSides(x, FLOOR, z));
            under(Blocks.dirt);
            backToCenter();
            mode(WorldSettings.GameType.SURVIVAL);
        });
        step(5, () -> {
            start.set(0);
            held.set(0);
            denyItem[0] = true;
            look(0, DOWN);
            mc.inGameHasFocus = true;
            button(LEFT, true);
        });
        step(5, () -> {});
        step(30, () -> check("proibido de quebrar: " + start + " e " + held, start.get() > 0 && held.get() == 0));
        step(3, () -> {
            check("o bloco continua lá", mc.theWorld.getBlock(x, FLOOR, z) == Blocks.dirt);
            button(LEFT, false);
            denyItem[0] = false;
        });
        step(30, () -> {
            start.set(0);
            mc.inGameHasFocus = true;
            button(LEFT, true);
        });
        step(5, () -> {
            check("começo e continuação avisados: " + start + " e " + held, start.get() >= 1 && held.get() > 3);
            check("e o bloco quebra", mc.theWorld.getBlock(x, FLOOR, z) != Blocks.dirt);
            button(LEFT, false);
            for (Probe<?> probe : p) probe.close();
            mode(WorldSettings.GameType.CREATIVE);
            under(Blocks.stone);
            backToCenter();
        });
    }

    private void pick() {
        Probe<?>[] p = new Probe<?>[1];
        boolean[] cancel = { true };
        step(10, () -> {
            doOnServer(() -> {
                serverPlayer().inventory.clearInventory(null, -1);
                serverPlayer().inventoryContainer.detectAndSendChanges();
            });
            look(0, DOWN);
            p[0] = probe(InputEvent.InteractionKeyMappingTriggered.class, e -> {
                if (e.isPickBlock()) e.setCanceled(cancel[0]);
            });
        });
        click(MIDDLE);
        step(2, () -> {
            check("escolha barrada", mc.thePlayer.getHeldItem() == null);
            cancel[0] = false;
        });
        click(MIDDLE);
        step(2, () -> {
            check("escolha feita", mc.thePlayer.getHeldItem() != null);
            p[0].close();
        });
    }

    private void entities() {
        Probe<?>[] p = new Probe<?>[2];
        Sides[] cow = new Sides[1], item = new Sides[1];
        step(10, () -> {
            hold(new ItemStack(Items.bucket));
            doOnServer(() -> {
                EntityCow e = new EntityCow(server());
                e.setPosition(x + 0.5, FLOOR + 1, z + 2.5);
                e.getEntityAttribute(SharedMonsterAttributes.movementSpeed)
                    .setBaseValue(0);
                server().spawnEntityInWorld(e);
            });
            look(0, 25);
            cow[0] = new Sides();
            item[0] = new Sides();
            p[0] = probe(PlayerInteractEvent.EntityInteract.class, ev -> {
                cow[0].count(ev);
                ev.setCanceled(true);
                ev.setCancellationResult(InteractionResult.SUCCESS);
            });
            p[1] = probe(PlayerInteractEvent.RightClickItem.class, ev -> item[0].count(ev));
        });
        List<Vec3> points = Collections.synchronizedList(new ArrayList<>());
        boolean[] exact = new boolean[1];
        Probe<?>[] at = new Probe<?>[1];
        step(1, () -> {
            exact[0] = true;
            at[0] = probe(PlayerInteractEvent.EntityInteractSpecific.class, ev -> {
                points.add(ev.getLocalPos());
                ev.setCanceled(exact[0]);
                ev.setCancellationResult(InteractionResult.SUCCESS);
            });
        });
        click(RIGHT);
        step(5, () -> {
            same("ponto exato nos dois lados", 2, points.size());
            Vec3 seen = points.get(0), told = points.get(points.size() - 1);
            check("é o mesmo ponto, na frente da vaca", seen.distanceTo(told) < 1e-4 && seen.y > 0.2 && seen.z < -0.4);
            same("e resolvido nele, o clique comum não vem", NONE, cow[0].toString());
            check("e o braço balança no ponto exato", swung);
            points.clear();
            exact[0] = false;
        });
        click(RIGHT);
        step(5, () -> {
            same("clique na vaca", BOTH, cow[0].toString());
            same("e o ponto exato veio antes, nos dois lados", 2, points.size());
            at[0].close();
            same("e o balde não é usado", NONE, item[0].toString());
            check("e o braço balança na vaca", swung);
            check("e a vaca não dá leite", mc.thePlayer.getHeldItem()
                .getItem() == Items.bucket);
            for (Probe<?> probe : p) probe.close();
            doOnServer(() -> { for (Object o : server().loadedEntityList) if (o instanceof EntityCow c) c.setDead(); });
        });
    }

    private void hands() {
        Probe<?>[] p = new Probe<?>[2];
        boolean[] cancel = new boolean[1];
        ItemStack[] shown = new ItemStack[1];
        int[] main = new int[1];
        step(20, () -> {
            look(0, 0);
            hold(new ItemStack(Items.stick));
            p[0] = probe(RenderHandEvent.class, e -> {
                if (e.getHand() == InteractionHand.MAIN_HAND) {
                    main[0]++;
                    shown[0] = e.getItemStack();
                }
                e.setCanceled(cancel[0]);
            });
            p[1] = probe(RenderArmEvent.class, e -> {});
        });
        step(20, () -> {
            check("mão desenhada", main[0] > 0 && shown[0].getItem() == Items.stick);
            same("com item não há braço", 0, p[1].calls);
            hold(null);
        });
        step(5, () -> {
            check("braço desenhado", p[1].calls > 0);
            cancel[0] = true;
        });
        step(10, () -> p[1].calls = 0);
        step(2, () -> {
            same("mão cancelada não desenha o braço", 0, p[1].calls);
            for (Probe<?> probe : p) probe.close();
        });
    }

    private static final FloatBuffer BUFFER = BufferUtils.createFloatBuffer(16);

    private static Matrix4f modelView() {
        BUFFER.clear();
        GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, BUFFER);
        return new Matrix4f(BUFFER);
    }

    private static String state() {
        return GL11.glIsEnabled(GL11.GL_LIGHTING) + " "
            + GL11.glIsEnabled(GL11.GL_BLEND)
            + " "
            + GL11.glIsEnabled(GL11.GL_TEXTURE_2D)
            + " "
            + GL11.glGetInteger(GL11.GL_MODELVIEW_STACK_DEPTH)
            + " "
            + GL11.glGetInteger(GL11.GL_ATTRIB_STACK_DEPTH);
    }

    private void world() {
        Probe<?>[] p = new Probe<?>[5];
        Vector3f[] eye = new Vector3f[1];
        float[] turned = new float[1];
        String[] states = new String[2];
        Vec3[] feet = new Vec3[1];
        int[] depth = new int[2];
        step(10, () -> {
            look(30, 60);
            hold(new ItemStack(Items.stick));
            p[0] = probe(RenderLevelStageEvent.class, e -> {
                Matrix4f view = modelView();
                eye[0] = view.getTranslation(new Vector3f());
                Vector3f ahead = view.transformDirection(new Vector3f(e.getCamera()
                    .getLookVector()));
                turned[0] = ahead.z;
                states[0] = state();
            });
            p[1] = probe(RenderHighlightEvent.Block.class, e -> depth[0]++);
        });
        step(10, () -> {
            check("desenho no mundo", p[0].calls > 0);
            check("contado a partir da câmera: " + eye[0], eye[0] != null && eye[0].length() < 0.01F);
            check("com a frente da câmera em -Z: " + turned[0], turned[0] < -0.999F);
            check("contorno do bloco", depth[0] > 0);
            same(
                "bloco do contorno",
                Blocks.stone,
                mc.theWorld.getBlock(
                    ((RenderHighlightEvent.Block) p[1].last).getTarget()
                        .getBlockPos()
                        .getX(),
                    FLOOR,
                    z));
            mc.gameSettings.thirdPersonView = 1;
            boolean[] once = new boolean[1];
            p[2] = probe(RenderPlayerEvent.Pre.class, e -> {
                if (e.getEntity() != mc.thePlayer) return;
                Vector3f at = e.getPoseStack()
                    .last()
                    .pose()
                    .getTranslation(new Vector3f());
                feet[0] = new Vec3(at.x, at.y, at.z);
                e.setCanceled(once[0]);
            });
            p[3] = probe(RenderPlayerEvent.Post.class, e -> depth[1]++);
        });
        step(10, () -> {
            check("contado a partir da câmera em terceira pessoa: " + eye[0], eye[0].length() < 0.01F);
            // O jogador está parado, então os pés ficam na origem do desenho, abaixo dos olhos.
            check("pés do jogador: " + feet[0], feet[0] != null && Math.abs(feet[0].x) < 0.01
                && Math.abs(feet[0].y + 1.62) < 0.02
                && Math.abs(feet[0].z) < 0.01);
            check("jogador desenhado", depth[1] > 0);
            p[4] = probe(RenderPlayerEvent.Pre.class, e -> e.setCanceled(true));
        });
        step(5, () -> depth[1] = 0);
        step(5, () -> {
            same("jogador cancelado", 0, depth[1]);
            for (Probe<?> probe : p) probe.close();
            mc.gameSettings.thirdPersonView = 0;
        });
    }

    private static float difference(float a, float b) {
        float d = Math.abs(a - b) % 360;
        return Math.min(d, 360 - d);
    }

    private void camera() {
        Probe<?>[] p = new Probe<?>[2];
        Vec3[] before = new Vec3[1];
        float[] asked = new float[2];
        for (int view = 0; view < 3; view++) {
            int mode = view;
            step(10, () -> {
                mc.gameSettings.thirdPersonView = mode;
                look(30, -20);
            });
            step(5, () -> {
                before[0] = Camera.main()
                    .getPosition();
                same("direção da câmera " + mode, true, difference(Camera.main()
                    .getYRot(), mode == 2 ? 210 : 30) < 0.1F
                    && difference(Camera.main()
                        .getXRot(), mode == 2 ? 20 : -20) < 0.1F);
                p[0] = probe(ViewportEvent.ComputeCameraAngles.class, e -> {
                    asked[0] = e.getYaw() + 40;
                    asked[1] = e.getPitch() + 15;
                    e.setYaw(asked[0]);
                    e.setPitch(asked[1]);
                });
            });
            step(5, () -> {
                Camera camera = Camera.main();
                check(
                    "câmera girada " + mode + ": " + camera.getYRot() + " " + camera.getXRot(),
                    difference(camera.getYRot(), asked[0]) < 0.1F && difference(camera.getXRot(), asked[1]) < 0.1F);
                double moved = camera.getPosition()
                    .distanceTo(before[0]);
                // Em primeira pessoa a câmera fica um décimo atrás dos olhos, e gira em volta deles.
                check("sem sair do lugar " + mode + ": " + moved, moved < (mode == 0 ? 0.1 : 0.01));
                p[0].close();
            });
        }
        step(10, () -> {
            mc.gameSettings.thirdPersonView = 0;
            look(0, 0);
        });
        step(20, () -> {
            before[0] = Camera.main()
                .getPosition();
            p[1] = probe(EntityEvent.Size.class, e -> e.setNewSize(EntityDimensions.fixed(0.6F, 0.8F)));
            key(Keyboard.KEY_LSHIFT, true);
        });
        step(20, () -> {
            double lower = before[0].y - Camera.main()
                .getPosition().y;
            check("olhos mais baixos: " + lower, lower > 0.7 && lower < 1.2);
            p[1].close();
            key(Keyboard.KEY_LSHIFT, false);
        });
        step(5, () -> check(
            "olhos de volta ao lugar",
            Math.abs(
                before[0].y - Camera.main()
                    .getPosition().y)
                < 0.02));
    }

    private void fog() {
        Probe<?>[] p = new Probe<?>[2];
        float[] seen = new float[4];
        step(40, () -> {
            doOnServer(() -> {
                for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int dy = 1; dy <= 4; dy++)
                    server()
                        .setBlock(x + dx, FLOOR + dy, z + dz, dx == 0 && dz == 0 ? Blocks.water : Blocks.glass, 0, 2);
            });
            look(0, 0);
        });
        step(5, () -> {
            p[0] = probe(ViewportEvent.RenderFog.class, e -> {
                seen[0] = e.getNearPlaneDistance();
                seen[1] = e.getFarPlaneDistance();
                e.scaleFarPlaneDistance(6.25F);
                e.setCanceled(true);
            });
            p[1] = probe(RenderLevelStageEvent.class, e -> {
                seen[2] = GL11.glGetFloat(GL11.GL_FOG_END);
                seen[3] = GL11.glGetFloat(GL11.GL_FOG_START);
            });
        });
        step(5, () -> {
            check("neblina na água: " + seen[0] + " a " + seen[1], seen[0] == -8 && seen[1] >= 24 && seen[1] <= 64);
            check("neblina trocada: " + seen[3] + " a " + seen[2], Math.abs(seen[2] - seen[1] * 6.25F) < 10
                && seen[3] == -8);
            for (Probe<?> probe : p) probe.close();
        });
    }

    private void resources() {
        step(0, () -> {
            ClientResourceManager manager = new ClientResourceManager(mc.getResourceManager());
            check("arquivo do Create", manager.getResource(new ResourceLocation("create", "models/block/shaft/block.json"))
                .isPresent()
                || manager.getResource(new ResourceLocation("create", "models/block/shaft.json"))
                    .isPresent());
            check("arquivo que não existe", manager.getResource(new ResourceLocation("create", "nada.json"))
                .isEmpty());
            int hats = manager.listResources(
                "train_hat_info",
                name -> name.getResourcePath()
                    .endsWith(".json"))
                .size();
            check("chapéus de trem listados: " + hats, hats > 5);
        });
    }
}

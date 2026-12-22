package createdev;

import static createdev.ServerChecks.say;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Pattern;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ChatLine;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraftforge.client.ClientCommandHandler;

import com.akashic.modern.commands.ClientCommands;
import com.mojang.brigadier.CommandDispatcher;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.ReflectionHelper;

/**
 * Conferências que precisam do cliente: {@code dev/cliente.sh 110 -Dcreatedev.client=commands}, que digita comandos no
 * chat, ou {@code world}, que fotografa um corte da geração de mundo.
 */
public class ClientChecks {

    static final String WANTED = System.getProperty("createdev.client", "");
    private static final int PAUSE = 12;

    /** O que é digitado e o que o chat precisa mostrar. Os que começam com "Tab" param no texto completado. */
    private static final String[][] LINES = {
        { "/create rainbowDebug true", "enabled Rainbow Debug Utility" },
        { "/create rainbowDebug", "currently: enabled" },
        { "/create overlay reset", "has been reset to default position" },
        { "/create dismissFabulousWarning", "Disabled Fabulous graphics warning" },
        { "/create fixLighting", "Redrew the world" },
        { "/create rainbowDebug talvez", "<--\\[HERE\\]" },
        { "/create clone", "Clones all blocks" },
        { "/create clone ~ ~-1 ~ ~2 ~-1 ~2 ~5 ~3 ~5", "cloned 9 Blocks" },
        { "/create highlight", "Try looking at a Block" },
        { "/create debuginfo", "" },
        { "/create naoexiste", "<--\\[HERE\\]" },
        { "/c clone", "Clones all blocks" },
        { "Tab /create ov", "^/create overlay" },
        { "Tab /create cl", "^/create clone" },
        { "Tab /create util rep", "^/create util replaceInCommandBlocks" },
    };

    private int ticks = -1, passed, failed;
    private TypingChat typing;

    /** Deixa apertar Tab e ler a linha digitada. */
    private static final class TypingChat extends GuiChat {

        TypingChat(String text) {
            super(text);
        }

        void tab() {
            keyTyped('\t', 15);
        }

        String text() {
            return inputField.getText();
        }
    }

    static void register() {
        FMLCommonHandler.instance()
            .bus()
            .register(new ClientChecks());
        if (WANTED.equals("commands") && !ClientCommandHandler.instance.getCommands()
            .containsKey("create")) ClientCommands.start(dispatcher -> {
                try {
                    Class.forName("com.simibubi.create.infrastructure.command.AllCommands")
                        .getMethod("registerClient", CommandDispatcher.class)
                        .invoke(null, dispatcher);
                } catch (ReflectiveOperationException e) {
                    throw new IllegalStateException(e);
                }
            });
    }

    /** O que o servidor do mundo aberto deve fazer no próximo tick dele. */
    private volatile Runnable onServer;

    @SubscribeEvent
    public void serverTick(TickEvent.ServerTickEvent event) {
        Runnable work = onServer;
        onServer = null;
        if (work != null) work.run();
    }

    private static EntityPlayerMP player() {
        return (EntityPlayerMP) MinecraftServer.getServer().worldServers[0].playerEntities.get(0);
    }

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        boolean commands = WANTED.equals("commands");
        if (ticks < 0) {
            if (!(mc.currentScreen instanceof GuiMainMenu)) return;
            ticks = 0;
            mc.gameSettings.pauseOnLostFocus = false;
            mc.gameSettings.renderDistanceChunks = 6;
            mc.gameSettings.gammaSetting = 1;
            WorldSettings settings = new WorldSettings(
                4242,
                WorldSettings.GameType.CREATIVE,
                false,
                false,
                commands ? WorldType.FLAT : WorldType.DEFAULT);
            settings.enableCommands();
            mc.launchIntegratedServer("dev" + System.currentTimeMillis(), "dev", settings);
            return;
        }
        if (mc.theWorld == null || mc.thePlayer == null) return;
        ticks++;
        if (commands) commands(mc);
        else cut(mc);
    }

    private void commands(Minecraft mc) {
        int step = ticks / PAUSE - 5, line = step / 2;
        if (ticks % PAUSE != 0 || step < 0) return;
        if (line >= LINES.length) {
            if (step == LINES.length * 2) photo(mc, "comandos");
            if (step == LINES.length * 2 + 1) {
                say("comandos no cliente: %d certos, %d errados", passed, failed);
                say("fim");
                FMLCommonHandler.instance()
                    .exitJava(0, false);
            }
            return;
        }
        String typed = LINES[line][0], wanted = LINES[line][1];
        GuiNewChat chat = mc.ingameGUI.getChatGUI();
        boolean tab = typed.startsWith("Tab ");
        if (step % 2 == 0) {
            if (tab) {
                mc.displayGuiScreen(typing = new TypingChat(typed.substring(4)));
                typing.tab();
            } else {
                chat.clearChatMessages();
                // O mesmo caminho da tela de chat.
                if (ClientCommandHandler.instance.executeCommand(mc.thePlayer, typed) == 0)
                    mc.thePlayer.sendChatMessage(typed);
            }
            return;
        }
        String got = tab ? typing.text() : heard(chat);
        boolean ok = Pattern.compile(wanted)
            .matcher(got)
            .find();
        if (ok) passed++;
        else failed++;
        say("%s %s mostrou: %s", ok ? "ok" : "ERRADO", typed, got);
    }

    private static String heard(GuiNewChat chat) {
        List<ChatLine> lines = ReflectionHelper.getPrivateValue(GuiNewChat.class, chat, "chatLines", "field_146252_h");
        StringBuilder text = new StringBuilder();
        for (ChatLine line : lines) text.insert(
            0,
            EnumChatFormatting.getTextWithoutFormattingCodes(
                line.func_151461_a()
                    .getUnformattedText()) + " / ");
        return text.toString();
    }

    /** Abre um corredor até o fundo do mundo e fotografa a parede. */
    private void cut(Minecraft mc) {
        int x = Integer.getInteger("createdev.x", 0), z = Integer.getInteger("createdev.z", 0), y = 30;
        // Os chunks em volta precisam estar prontos antes do corte, ou a geração do vizinho encheria o buraco.
        if (ticks == 20) onServer = () -> player().playerNetServerHandler.setPlayerLocation(x + 0.5, 250, z + 0.5, 180, 0);
        if (ticks == 260) onServer = () -> {
            WorldServer world = MinecraftServer.getServer().worldServers[0];
            for (int bx = x - 40; bx <= x + 40; bx++) for (int bz = z - 24; bz <= z + 2; bz++)
                for (int by = 1; by < 62; by++) world.setBlock(bx, by, bz, Blocks.air, 0, 2);
            EntityPlayerMP player = player();
            player.capabilities.isFlying = true;
            player.sendPlayerAbilities();
            player.addPotionEffect(new PotionEffect(Potion.nightVision.id, 99999, 0));
            player.playerNetServerHandler.setPlayerLocation(x + 0.5, y, z + 1.5, 180, 0);
        };
        if (ticks == 460) {
            photo(mc, "geracao");
            Map<String, Integer> wall = new TreeMap<>();
            for (int bx = x - 32; bx <= x + 32; bx++) for (int by = y - 17; by < y + 20; by++) wall
                .merge(Block.blockRegistry.getNameForObject(mc.theWorld.getBlock(bx, by, z - 25)), 1, Integer::sum);
            say("na parede da foto: %s", wall);
        }
        if (ticks == 480) {
            say("fim");
            FMLCommonHandler.instance()
                .exitJava(0, false);
        }
    }

    private static void photo(Minecraft mc, String name) {
        ScreenShotHelper
            .saveScreenshot(new File("."), name + ".png", mc.displayWidth, mc.displayHeight, mc.getFramebuffer());
        say("foto %s", name);
    }
}

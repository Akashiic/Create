package createdev;

import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.util.function.BooleanSupplier;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SoundCategory;
import net.minecraft.client.audio.SoundEventAccessorComposite;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;

import com.akashic.modern.client.ModernClient;
import com.akashic.modern.client.resources.sounds.AbstractTickableSoundInstance;
import com.akashic.modern.client.resources.sounds.SimpleSoundInstance;
import com.akashic.modern.client.resources.sounds.SoundInstance;
import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.sounds.SoundEvents;
import com.akashic.modern.sounds.SoundSource;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Toca sons do port um de cada vez e fecha o jogo. Com o OpenAL gravando em arquivo (veja dev/sons.sh), diz em que ponto
 * da gravação cada um começou, para dar para medir o que saiu de cada lado.
 */
public class SoundScene {

    private static final int GAP = 30;
    private static final File RECORDING = new File(System.getProperty("createdev.recording", "som.wav"));

    private final Minecraft mc = Minecraft.getMinecraft();
    private int ticks = -1;
    private Loop loop;

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (ticks < 0) {
            if (!(mc.currentScreen instanceof GuiMainMenu)) return;
            ticks = 0;
            mc.gameSettings.pauseOnLostFocus = false;
            mc.gameSettings.setSoundLevel(SoundCategory.MUSIC, 0);
            WorldSettings settings = new WorldSettings(1, WorldSettings.GameType.CREATIVE, false, false, WorldType.FLAT);
            mc.launchIntegratedServer("som" + System.currentTimeMillis(), "som", settings);
            return;
        }
        if (mc.theWorld == null || mc.thePlayer == null) return;
        ticks++;
        if (ticks == 60) {
            // De frente para o norte: leste é a direita.
            mc.thePlayer.rotationYaw = 180;
            mc.thePlayer.rotationPitch = 0;
            list();
        }
        if (ticks % GAP != 0 || ticks < 90) return;
        double x = mc.thePlayer.posX, y = mc.thePlayer.posY, z = mc.thePlayer.posZ;
        WorldServer server = MinecraftServer.getServer().worldServers[0];
        SoundEvent bell = create("desk_bell");
        switch (ticks / GAP - 3) {
            case 0 -> play("silencio", () -> true);
            case 1 -> play("servidor, direita, 6 blocos", () -> {
                server.playSound(null, x + 6, y, z, bell, SoundSource.BLOCKS, 1, 1);
                return true;
            });
            case 2 -> play("servidor, esquerda, 6 blocos", () -> {
                server.playSound(null, x - 6, y, z, bell, SoundSource.BLOCKS, 1, 1);
                return true;
            });
            case 3 -> play("cliente, 40 blocos, alcance 64", () -> local(bell, x + 40, y, z, SoundSource.BLOCKS));
            case 4 -> play("cliente, 40 blocos, alcance 16", () -> local(create("confirm"), x + 40, y, z, SoundSource.BLOCKS));
            case 5 -> play("tela", () -> {
                mc.getSoundManager()
                    .play(SimpleSoundInstance.forUI(bell, 1, 1));
                return true;
            });
            case 6 -> play("blocos sem volume, categoria blocos", () -> {
                mc.gameSettings.setSoundLevel(SoundCategory.BLOCKS, 0);
                return local(bell, x, y, z, SoundSource.BLOCKS);
            });
            case 7 -> play("blocos sem volume, categoria discos", () -> local(bell, x, y, z, SoundSource.RECORDS));
            case 8 -> play("laço crescendo", () -> {
                mc.gameSettings.setSoundLevel(SoundCategory.BLOCKS, 1);
                mc.getSoundManager()
                    .play(loop = new Loop(create("train")));
                return true;
            });
            case 9 -> play("laço parado", () -> {
                loop.end();
                return true;
            });
            case 10 -> play("porco à direita", () -> {
                EntityPig pig = new EntityPig(server);
                pig.setLocationAndAngles(x + 4, y, z, 0, 0);
                server.spawnEntityInWorld(pig);
                return true;
            });
            case 11 -> play("som preso ao porco", () -> {
                for (Object o : server.loadedEntityList) if (o instanceof EntityPig pig)
                    server.playSound(null, pig, SoundEvents.ANVIL_LAND, SoundSource.NEUTRAL, 1, 1);
                return true;
            });
            case 12 -> play("fim", () -> true);
            default -> FMLCommonHandler.instance()
                .exitJava(0, false);
        }
    }

    private boolean local(SoundEvent sound, double x, double y, double z, SoundSource source) {
        mc.theWorld.playLocalSound(x, y, z, sound, source, 1, 1, false);
        return true;
    }

    private static SoundEvent create(String name) {
        return new SoundEvent(new ResourceLocation("create", name));
    }

    private static void play(String what, BooleanSupplier action) {
        System.out.println("CREATEDEV som " + RECORDING.length() + " " + what);
        action.getAsBoolean();
    }

    /** Confere se todo som do Create tem o que tocar e mostra o que o jogo toca no lugar dos sons modernos. */
    private void list() {
        SoundHandler sounds = mc.getSoundHandler();
        JsonObject all;
        try (Reader in = new InputStreamReader(
            ModernClient.officialJar()
                .open("assets/create/sounds.json"))) {
            all = new JsonParser().parse(in)
                .getAsJsonObject();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        int silent = 0;
        for (var entry : all.entrySet()) {
            ResourceLocation name = new ResourceLocation("create", entry.getKey());
            SoundEventAccessorComposite pool = sounds.getSound(name);
            if (pool == null || pool.func_148721_a() == 0 || pool.func_148720_g() == SoundHandler.missing_sound) {
                silent++;
                System.out.println("CREATEDEV sem som: " + name + " " + entry.getValue());
            }
            for (JsonElement sound : entry.getValue()
                .getAsJsonObject()
                .getAsJsonArray("sounds"))
                if (sound.isJsonObject() && sound.getAsJsonObject()
                    .has("type") && sound.getAsJsonObject()
                        .get("type")
                        .getAsString()
                        .equals("event")) {
                            ResourceLocation target = new ResourceLocation(
                                sound.getAsJsonObject()
                                    .get("name")
                                    .getAsString());
                            SoundEventAccessorComposite found = sounds.getSound(target);
                            System.out.println(
                                "CREATEDEV troca " + target
                                    + " por "
                                    + (found == null ? null : found.getSoundEventLocation()));
                        }
        }
        System.out.println(
            "CREATEDEV sons do Create: " + all.entrySet()
                .size() + ", sem som: " + silent);
    }

    /** Laço que cresce a cada tick e anda junto com o ouvinte. */
    private static final class Loop extends AbstractTickableSoundInstance {

        Loop(SoundEvent event) {
            super(event, SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
            volume = 0.02F;
            looping = true;
            relative = true;
        }

        @Override
        public void tick() {
            volume = Math.min(1, volume + 0.02F);
        }

        void end() {
            stop();
        }
    }
}

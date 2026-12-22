package createdev;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;

import org.joml.Vector3f;

import com.akashic.modern.client.particle.ParticleEngine;
import com.akashic.modern.client.particle.ParticleRenderType;
import com.akashic.modern.client.particle.SpriteSet;
import com.akashic.modern.client.particle.TextureSheetParticle;
import com.akashic.modern.core.Registry;
import com.akashic.modern.core.particles.BlockParticleOption;
import com.akashic.modern.core.particles.ColorParticleOption;
import com.akashic.modern.core.particles.DustParticleOptions;
import com.akashic.modern.core.particles.ItemParticleOption;
import com.akashic.modern.core.particles.ParticleOptions;
import com.akashic.modern.core.particles.ParticleType;
import com.akashic.modern.core.particles.ParticleTypes;
import com.akashic.modern.core.particles.SimpleParticleType;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Solta todas as partículas registradas, cada uma no seu lugar de um painel escuro, e tira fotos. As da primeira foto
 * são criadas pelo cliente; as da segunda vêm do servidor pela rede.
 */
public class ParticleScene {

    private static final int COLUMNS = 10;
    private static final double GAP = 1.5;

    private final Minecraft mc = Minecraft.getMinecraft();
    private final List<ParticleOptions> options = new ArrayList<>();
    private int ticks = -1;
    private double x0;
    private double z0;

    /**
     * As partículas do Create cujos desenhos são lidos do jar oficial, com um comportamento qualquer. As outras quatro
     * (cube e as de fluido) têm o arquivo vazio e usam a textura do fluido ou do bloco.
     */
    private static final String[] CREATE = { "air", "air_flow", "rotation_indicator", "soul", "soul_base",
        "soul_expanding_perimeter", "soul_perimeter", "steam_jet", "wifi" };

    /** Enquanto as classes do Create não compilam, a cena registra as partículas dele no lugar delas. */
    static void registerCreateSprites() {
        for (String name : CREATE) {
            ResourceLocation id = new ResourceLocation("create", name);
            if (BuiltInRegistries.PARTICLE_TYPE.containsKey(id)) continue;
            SimpleParticleType type = new SimpleParticleType(false);
            Registry.register(BuiltInRegistries.PARTICLE_TYPE, id, type);
            ParticleEngine.INSTANCE.registerSpriteSet(
                type,
                sprites -> (options, level, x, y, z, xSpeed, ySpeed, zSpeed) -> new Still(level, x, y, z, sprites));
        }
    }

    /** Parada no lugar, mostra os desenhos um atrás do outro. */
    private static class Still extends TextureSheetParticle {

        private final SpriteSet sprites;

        Still(WorldClient level, double x, double y, double z, SpriteSet sprites) {
            super(level, x, y, z);
            this.sprites = sprites;
            quadSize = 0.5F;
            lifetime = 20;
            hasPhysics = false;
            setSpriteFromAge(sprites);
        }

        @Override
        public void tick() {
            super.tick();
            setSpriteFromAge(sprites);
        }

        @Override
        public ParticleRenderType getRenderType() {
            return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
        }
    }

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (ticks < 0) {
            if (!(mc.currentScreen instanceof GuiMainMenu)) return;
            ticks = 0;
            mc.gameSettings.pauseOnLostFocus = false;
            mc.gameSettings.renderDistanceChunks = 4;
            mc.gameSettings.hideGUI = true;
            WorldSettings settings = new WorldSettings(1, WorldSettings.GameType.CREATIVE, false, false, WorldType.FLAT);
            mc.launchIntegratedServer("pt" + System.currentTimeMillis(), "pt", settings);
            return;
        }
        if (mc.theWorld == null || mc.thePlayer == null) return;
        ticks++;
        if (ticks == 20) build();
        if (ticks == 60) collect();
        if (ticks > 80 && ticks < 160 && ticks % 5 == 0) emit(false);
        if (ticks == 160) shot("particulas-cliente");
        // Tempo para as da primeira foto sumirem.
        if (ticks > 260 && ticks < 340 && ticks % 5 == 0) emit(true);
        if (ticks == 340) shot("particulas-servidor");
        if (ticks == 345) FMLCommonHandler.instance()
            .exitJava(0, false);
    }

    private void build() {
        WorldServer world = MinecraftServer.getServer().worldServers[0];
        EntityPlayerMP player = (EntityPlayerMP) world.playerEntities.get(0);
        world.setWorldTime(6000);
        int x = (int) player.posX, z = (int) player.posZ - 10;
        for (int dx = -2; dx < 19; dx++) for (int y = 4; y < 18; y++) world.setBlock(x + dx, y, z - 1, Blocks.wool, 15, 3);
        x0 = x + 1.5;
        z0 = z + 1;
        player.capabilities.isFlying = true;
        player.sendPlayerAbilities();
        player.playerNetServerHandler.setPlayerLocation(x + 8.3, 9.5, z + 9.5, 180, 0);
    }

    private void collect() {
        for (ParticleType<?> type : BuiltInRegistries.PARTICLE_TYPE) {
            ParticleOptions option = example(type);
            ResourceLocation name = BuiltInRegistries.PARTICLE_TYPE.getKey(type);
            if (option == null) {
                System.out.println("CREATEDEV partícula sem exemplo: " + name);
                continue;
            }
            System.out.println("CREATEDEV partícula " + options.size() + ": " + name);
            options.add(option);
        }
    }

    private static ParticleOptions example(ParticleType<?> type) {
        if (type instanceof SimpleParticleType simple) return simple;
        if (type == ParticleTypes.BLOCK) return new BlockParticleOption(
            ParticleTypes.BLOCK,
            com.akashic.modern.world.level.block.Blocks.GRASS_BLOCK.defaultBlockState());
        if (type == ParticleTypes.FALLING_DUST) return new BlockParticleOption(
            ParticleTypes.FALLING_DUST,
            com.akashic.modern.world.level.block.Blocks.REDSTONE_BLOCK.defaultBlockState());
        if (type == ParticleTypes.ITEM) return new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.apple));
        if (type == ParticleTypes.DUST) return new DustParticleOptions(new Vector3f(1, 0.2F, 0.1F), 1.5F);
        if (type == ParticleTypes.ENTITY_EFFECT)
            return ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0xFF40C0FF);
        // As do Create descrevem os próprios dados; estes servem para todas.
        return type.codec()
            .codec()
            .parse(
                JsonOps.INSTANCE,
                new JsonParser().parse(
                    "{\"color\":16744448,\"radius\":0.5,\"radius1\":0.5,\"radius2\":0.7,\"speed\":1,\"lifeSpan\":40,"
                        + "\"life_span\":40,\"axis\":\"y\",\"r\":1,\"g\":0.6,\"b\":0.2,\"scale\":0.2,\"avg_age\":40,"
                        + "\"hot\":true,\"drag\":0.1,\"x\":0,\"y\":0,\"z\":0,"
                        + "\"fluid\":{\"id\":\"minecraft:water\",\"amount\":1000}}"))
            .resultOrPartial(error -> System.out.println("CREATEDEV " + error))
            .orElse(null);
    }

    private void emit(boolean fromServer) {
        for (int i = 0; i < options.size(); i++) {
            double x = x0 + i % COLUMNS * GAP, y = 15.5 - i / COLUMNS * GAP;
            ParticleOptions option = options.get(i);
            // Os explosivos cobririam a foto inteira.
            if (option == ParticleTypes.EXPLOSION_EMITTER || option == ParticleTypes.FLASH && ticks % 20 != 0) continue;
            if (fromServer) MinecraftServer.getServer().worldServers[0]
                .sendParticles(option, x, y, z0, 2, 0.1, 0.1, 0.1, 0.01);
            else mc.theWorld.addParticle(option, x, y, z0, 0, 0, 0);
        }
    }

    private void shot(String name) {
        System.out.println("CREATEDEV " + ParticleEngine.INSTANCE.count() + " partículas na foto " + name);
        ScreenShotHelper.saveScreenshot(new File("."), name + ".png", mc.displayWidth, mc.displayHeight, mc.getFramebuffer());
    }
}

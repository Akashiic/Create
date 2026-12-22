package com.akashic.modern.client.particle;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResource;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.util.ReportedException;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.TextureStitchEvent;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

import com.akashic.modern.blaze3d.systems.RenderSystem;
import com.akashic.modern.blaze3d.vertex.BufferBuilder;
import com.akashic.modern.blaze3d.vertex.BufferUploader;
import com.akashic.modern.blaze3d.vertex.MeshData;
import com.akashic.modern.blaze3d.vertex.Tesselator;
import com.akashic.modern.client.Camera;
import com.akashic.modern.core.particles.ParticleOptions;
import com.akashic.modern.core.particles.ParticleType;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.neoforge.client.event.RegisterParticleProvidersEvent;
import com.akashic.modern.neoforged.fml.ModLoader;
import com.akashic.modern.world.phys.Vec3;
import com.google.common.collect.EvictingQueue;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Cria, move e desenha as partículas do jogo moderno, ao lado das do 1.7.10. */
public final class ParticleEngine {

    public static final ParticleEngine INSTANCE = new ParticleEngine();

    static final Logger LOG = LogManager.getLogger("Create");

    private static final int MAX_PER_TYPE = 16384;

    private final Map<ResourceLocation, ParticleProvider<?>> providers = new HashMap<>();
    private final Map<ResourceLocation, ParticleSprites.Set> spriteSets = new LinkedHashMap<>();
    private final Map<ResourceLocation, List<ResourceLocation>> descriptions = new HashMap<>();
    private final ParticleSprites sprites = new ParticleSprites();
    /** Na ordem em que são desenhadas; os tipos que os mods inventam vêm depois. */
    private final Map<ParticleRenderType, Queue<Particle>> particles = new LinkedHashMap<>();
    private final Queue<Particle> toAdd = new ArrayDeque<>();
    private boolean registered;

    private ParticleEngine() {
        for (ParticleRenderType type : new ParticleRenderType[] { ParticleRenderType.TERRAIN_SHEET,
            ParticleRenderType.ITEM_SHEET, ParticleRenderType.PARTICLE_SHEET_OPAQUE,
            ParticleRenderType.PARTICLE_SHEET_LIT, ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT,
            ParticleRenderType.CUSTOM }) particles.put(type, newQueue());
    }

    private static Queue<Particle> newQueue() {
        return EvictingQueue.create(MAX_PER_TYPE);
    }

    // Registro

    public <T extends ParticleOptions> void register(ParticleType<T> type, ParticleProvider<T> provider) {
        providers.put(name(type), provider);
    }

    public <T extends ParticleOptions> void registerSprite(ParticleType<T> type, ParticleProvider.Sprite<T> provider) {
        registerSpriteSet(type, sprites -> (options, level, x, y, z, xSpeed, ySpeed, zSpeed) -> {
            TextureSheetParticle particle = provider.createParticle(options, level, x, y, z, xSpeed, ySpeed, zSpeed);
            if (particle != null) particle.pickSprite(sprites);
            return particle;
        });
    }

    public <T extends ParticleOptions> void registerSpriteSet(ParticleType<T> type,
        SpriteParticleRegistration<T> registration) {
        ParticleSprites.Set set = new ParticleSprites.Set();
        spriteSets.put(name(type), set);
        providers.put(name(type), registration.create(set));
    }

    /** As partículas do jogo não têm arquivo aqui, então a lista de desenhos vem do código. */
    void describe(ParticleType<?> type, List<ResourceLocation> textures) {
        descriptions.put(name(type), textures);
    }

    private static ResourceLocation name(ParticleType<?> type) {
        return BuiltInRegistries.PARTICLE_TYPE.getKey(type);
    }

    /** Quem cria cada tipo, pelo nome. O Ponder tem partículas só dele e as cria por aqui. */
    public Map<ResourceLocation, ParticleProvider<?>> providers() {
        return Collections.unmodifiableMap(providers);
    }

    @SubscribeEvent
    public void beforeStitch(TextureStitchEvent.Pre event) {
        if (event.map.getTextureType() != 0) return;
        if (!registered) {
            registered = true;
            VanillaParticles.register(this);
            ModLoader.postEvent(new RegisterParticleProvidersEvent(this));
        }
        Set<ResourceLocation> wanted = new LinkedHashSet<>();
        for (ResourceLocation type : spriteSets.keySet()) wanted.addAll(textures(type));
        sprites.stitch(event.map, wanted);
    }

    @SubscribeEvent
    public void afterStitch(TextureStitchEvent.Post event) {
        if (event.map.getTextureType() != 0) return;
        clear();
        TextureAtlasSprite missing = event.map.getAtlasSprite("missingno");
        spriteSets.forEach((type, set) -> {
            List<TextureAtlasSprite> found = new ArrayList<>();
            for (ResourceLocation texture : textures(type)) found.add(sprites.get(texture));
            set.bind(found.isEmpty() ? List.of(missing) : found);
        });
    }

    private List<ResourceLocation> textures(ResourceLocation type) {
        ResourceLocation file = new ResourceLocation(
            type.getResourceDomain(),
            "particles/" + type.getResourcePath() + ".json");
        List<ResourceLocation> found = new ArrayList<>();
        try {
            IResource resource = Minecraft.getMinecraft()
                .getResourceManager()
                .getResource(file);
            try (Reader in = new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8)) {
                JsonObject json = new JsonParser().parse(in)
                    .getAsJsonObject();
                if (json.has("textures")) for (JsonElement texture : json.getAsJsonArray("textures"))
                    found.add(new ResourceLocation(texture.getAsString()));
            }
            return found;
        } catch (IOException e) {
            return descriptions.getOrDefault(type, List.of());
        }
    }

    // Vida

    /** @return a partícula criada, ou {@code null} se o tipo dela não cria nenhuma aqui */
    public Particle createParticle(ParticleOptions options, double x, double y, double z, double xSpeed, double ySpeed,
        double zSpeed) {
        WorldClient level = Minecraft.getMinecraft().theWorld;
        Particle particle = level == null ? null : make(options, level, x, y, z, xSpeed, ySpeed, zSpeed);
        if (particle != null) add(particle);
        return particle;
    }

    @SuppressWarnings("unchecked")
    private <T extends ParticleOptions> Particle make(T options, WorldClient level, double x, double y, double z,
        double xSpeed, double ySpeed, double zSpeed) {
        ParticleProvider<T> provider = (ParticleProvider<T>) providers.get(name(options.getType()));
        return provider == null ? null : provider.createParticle(options, level, x, y, z, xSpeed, ySpeed, zSpeed);
    }

    public void add(Particle particle) {
        toAdd.add(particle);
    }

    public void tick() {
        for (Queue<Particle> queue : particles.values()) tick(queue);
        for (Particle particle; (particle = toAdd.poll()) != null;)
            particles.computeIfAbsent(particle.getRenderType(), type -> newQueue())
                .add(particle);
    }

    private static void tick(Collection<Particle> queue) {
        for (Iterator<Particle> it = queue.iterator(); it.hasNext();) {
            Particle particle = it.next();
            try {
                particle.tick();
            } catch (Throwable e) {
                throw crash(e, "Ticking Particle", particle);
            }
            if (!particle.isAlive()) it.remove();
        }
    }

    public void clear() {
        particles.values()
            .forEach(Queue::clear);
        toAdd.clear();
    }

    public int count() {
        int count = 0;
        for (Queue<Particle> queue : particles.values()) count += queue.size();
        return count;
    }

    // Desenho

    /** Desenha todas. A luz do mundo e a neblina já estão ligadas. */
    public void render(Entity viewer, float partialTicks) {
        if (count() == 0) return;
        Camera camera = Camera.main();
        // As partículas se escrevem a partir do olho; o jogo desenha a partir da posição da entidade.
        Vec3 eye = camera.getPosition();
        GL11.glPushMatrix();
        GL11.glTranslated(
            eye.x - (viewer.lastTickPosX + (viewer.posX - viewer.lastTickPosX) * partialTicks),
            eye.y - (viewer.lastTickPosY + (viewer.posY - viewer.lastTickPosY) * partialTicks),
            eye.z - (viewer.lastTickPosZ + (viewer.posZ - viewer.lastTickPosZ) * partialTicks));
        GL11.glColor4f(1, 1, 1, 1);
        RenderSystem.enableDepthTest();
        particles.forEach((type, queue) -> {
            if (!queue.isEmpty()) render(type, queue, camera, partialTicks);
        });
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
        GL11.glPopMatrix();
    }

    private static void render(ParticleRenderType type, Queue<Particle> queue, Camera camera, float partialTicks) {
        BufferBuilder buffer = type.begin(
            Tesselator.getInstance(),
            Minecraft.getMinecraft()
                .getTextureManager());
        if (buffer == null) return;
        for (Particle particle : queue) try {
            particle.render(buffer, camera, partialTicks);
        } catch (Throwable e) {
            throw crash(e, "Rendering Particle", particle);
        }
        MeshData mesh = buffer.build();
        if (mesh == null) return;
        // A imagem própria das partículas, no jogo moderno, não tem mipmaps.
        boolean sharp = type == ParticleRenderType.PARTICLE_SHEET_OPAQUE || type == ParticleRenderType.PARTICLE_SHEET_LIT
            || type == ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
        if (sharp) {
            Minecraft.getMinecraft()
                .getTextureManager()
                .bindTexture(ParticleSprites.ATLAS);
            TextureUtil.func_152777_a(false, false, 1);
        }
        BufferUploader.drawWithShader(mesh);
        if (sharp) {
            Minecraft.getMinecraft()
                .getTextureManager()
                .bindTexture(ParticleSprites.ATLAS);
            TextureUtil.func_147945_b();
        }
    }

    private static ReportedException crash(Throwable e, String doing, Particle particle) {
        CrashReport report = CrashReport.makeCrashReport(e, doing);
        CrashReportCategory category = report.makeCategory("Particle");
        category.addCrashSection("Particle", particle.toString());
        category.addCrashSection("Particle Type", particle.getRenderType().toString());
        return new ReportedException(report);
    }

    /** Recebe os desenhos da partícula e devolve quem a cria. */
    @FunctionalInterface
    public interface SpriteParticleRegistration<T extends ParticleOptions> {

        ParticleProvider<T> create(SpriteSet sprites);
    }
}

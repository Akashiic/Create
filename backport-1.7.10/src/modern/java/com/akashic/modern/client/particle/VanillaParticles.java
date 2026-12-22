package com.akashic.modern.client.particle;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;

import org.joml.Vector3f;

import com.akashic.modern.blaze3d.vertex.VertexConsumer;
import com.akashic.modern.client.Camera;
import com.akashic.modern.client.color.block.BlockColors;
import com.akashic.modern.client.model.ModelManager;
import com.akashic.modern.client.renderer.LightTexture;
import com.akashic.modern.client.resources.model.BakedModel;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.particles.BlockParticleOption;
import com.akashic.modern.core.particles.DustParticleOptions;
import com.akashic.modern.core.particles.ParticleOptions;
import com.akashic.modern.core.particles.ParticleTypes;
import com.akashic.modern.core.particles.SimpleParticleType;
import com.akashic.modern.tags.FluidTags;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.level.material.Fluids;

/**
 * As partículas do jogo que o Create e o Ponder soltam, com o movimento, o tamanho e o tempo de vida que têm no jogo
 * moderno. As que o próprio 1.7.10 solta continuam sendo as dele.
 */
final class VanillaParticles {

    private VanillaParticles() {}

    static void register(ParticleEngine engine) {
        List<ResourceLocation> puffs = down("generic", 7), swirls = down("effect", 7), stars = down("spell", 7);

        // Fumaça e fogo
        set(engine, ParticleTypes.SMOKE, puffs, s -> (o, l, x, y, z, a, b, c) -> new Smoke(l, x, y, z, a, b, c, 1, s));
        set(
            engine,
            ParticleTypes.LARGE_SMOKE,
            puffs,
            s -> (o, l, x, y, z, a, b, c) -> new Smoke(l, x, y, z, a, b, c, 2.5F, s));
        set(
            engine,
            ParticleTypes.POOF,
            puffs,
            s -> (o, l, x, y, z, a, b, c) -> new Burst(l, x, y, z, a, b, c, -0.1F, s));
        set(
            engine,
            ParticleTypes.SPIT,
            puffs,
            s -> (o, l, x, y, z, a, b, c) -> new Burst(l, x, y, z, a, b, c, 0.5F, s));
        set(engine, ParticleTypes.CLOUD, puffs, s -> (o, l, x, y, z, a, b, c) -> new Cloud(l, x, y, z, a, b, c, s));
        one(engine, ParticleTypes.FLAME, List.of(mc("flame")), Flame::new);
        one(engine, ParticleTypes.SOUL_FIRE_FLAME, List.of(mc("soul_fire_flame")), Flame::new);
        set(engine, ParticleTypes.SOUL, up("soul", 10), s -> (o, l, x, y, z, a, b, c) -> new Soul(l, x, y, z, a, b, c, s));
        one(
            engine,
            ParticleTypes.CAMPFIRE_COSY_SMOKE,
            up("big_smoke", 11),
            (l, x, y, z, a, b, c) -> new Campfire(l, x, y, z, a, b, c, 80, 0.9F));
        one(
            engine,
            ParticleTypes.CAMPFIRE_SIGNAL_SMOKE,
            up("big_smoke", 11),
            (l, x, y, z, a, b, c) -> new Campfire(l, x, y, z, a, b, c, 280, 0.95F));
        one(engine, ParticleTypes.LAVA, List.of(mc("lava")), (l, x, y, z, a, b, c) -> new Lava(l, x, y, z));
        set(
            engine,
            ParticleTypes.EXPLOSION,
            up("explosion", 15),
            s -> (o, l, x, y, z, a, b, c) -> new Explosion(l, x, y, z, a, s));
        engine.register(ParticleTypes.EXPLOSION_EMITTER, (o, l, x, y, z, a, b, c) -> new ExplosionEmitter(l, x, y, z));

        // Golpes e magia
        one(engine, ParticleTypes.CRIT, List.of(mc("critical_hit")), Crit::new);
        one(engine, ParticleTypes.ENCHANTED_HIT, List.of(mc("enchanted_hit")), (l, x, y, z, a, b, c) -> {
            Crit crit = new Crit(l, x, y, z, a, b, c);
            crit.rCol *= 0.3F;
            crit.gCol *= 0.8F;
            return crit;
        });
        set(engine, ParticleTypes.EFFECT, swirls, s -> (o, l, x, y, z, a, b, c) -> new Spell(l, x, y, z, a, b, c, s));
        set(
            engine,
            ParticleTypes.INSTANT_EFFECT,
            stars,
            s -> (o, l, x, y, z, a, b, c) -> new Spell(l, x, y, z, a, b, c, s));
        set(engine, ParticleTypes.WITCH, stars, s -> (o, l, x, y, z, a, b, c) -> {
            Spell spell = new Spell(l, x, y, z, a, b, c, s);
            float bright = l.rand.nextFloat() * 0.5F + 0.35F;
            spell.setColor(bright, 0, bright);
            return spell;
        });
        engine.describe(ParticleTypes.ENTITY_EFFECT, swirls);
        engine.registerSpriteSet(ParticleTypes.ENTITY_EFFECT, s -> (o, l, x, y, z, a, b, c) -> {
            Spell spell = new Spell(l, x, y, z, a, b, c, s);
            spell.setColor(o.getRed(), o.getGreen(), o.getBlue());
            spell.setAlpha(o.getAlpha());
            return spell;
        });
        one(engine, ParticleTypes.PORTAL, up("generic", 7), Portal::new);
        List<ResourceLocation> letters = new ArrayList<>();
        for (char c = 'a'; c <= 'z'; c++) letters.add(mc("sga_" + c));
        one(engine, ParticleTypes.ENCHANT, letters, Letter::new);
        set(
            engine,
            ParticleTypes.END_ROD,
            down("glitter", 7),
            s -> (o, l, x, y, z, a, b, c) -> new EndRod(l, x, y, z, a, b, c, s));
        set(
            engine,
            ParticleTypes.FIREWORK,
            down("spark", 7),
            s -> (o, l, x, y, z, a, b, c) -> new Spark(l, x, y, z, a, b, c, s));
        one(engine, ParticleTypes.FLASH, List.of(mc("flash")), (l, x, y, z, a, b, c) -> new Flash(l, x, y, z));
        set(
            engine,
            ParticleTypes.WAX_OFF,
            List.of(mc("glow")),
            s -> (o, l, x, y, z, a, b, c) -> new Glow(l, x, y, z, a / 2, b, c / 2, s, 0xFFE6FF));
        set(
            engine,
            ParticleTypes.SCRAPE,
            List.of(mc("glow")),
            s -> (o, l, x, y, z, a, b, c) -> new Glow(l, x, y, z, a, b, c, s, l.rand.nextBoolean() ? 0x4A9482 : 0x6EC49E));

        // Humor e ambiente
        one(engine, ParticleTypes.HEART, List.of(mc("heart")), (l, x, y, z, a, b, c) -> new Heart(l, x, y, z));
        one(
            engine,
            ParticleTypes.ANGRY_VILLAGER,
            List.of(mc("angry")),
            (l, x, y, z, a, b, c) -> new Heart(l, x, y + 0.5, z));
        one(engine, ParticleTypes.HAPPY_VILLAGER, List.of(mc("glint")), (l, x, y, z, a, b, c) -> {
            Mote mote = new Mote(l, x, y, z, a, b, c);
            mote.setColor(1, 1, 1);
            return mote;
        });
        one(engine, ParticleTypes.MYCELIUM, List.of(mc("generic_0")), Mote::new);
        one(engine, ParticleTypes.NOTE, List.of(mc("note")), (l, x, y, z, a, b, c) -> new Note(l, x, y, z, a));

        // Água
        one(engine, ParticleTypes.BUBBLE, List.of(mc("bubble")), Bubble::new);
        one(engine, ParticleTypes.BUBBLE_COLUMN_UP, List.of(mc("bubble")), RisingBubble::new);
        set(
            engine,
            ParticleTypes.BUBBLE_POP,
            up("bubble_pop", 4),
            s -> (o, l, x, y, z, a, b, c) -> new BubblePop(l, x, y, z, a, b, c, s));
        one(engine, ParticleTypes.SPLASH, up("splash", 3), Splash::new);
        set(engine, ParticleTypes.FISHING, up("splash", 3), s -> (o, l, x, y, z, a, b, c) -> new Wake(l, x, y, z, a, b, c, s));
        drip(engine, ParticleTypes.DRIPPING_WATER, "drip_hang", Fluids.WATER, 0x334DFF, Drip.HANG, ParticleTypes.FALLING_WATER);
        drip(engine, ParticleTypes.FALLING_WATER, "drip_fall", Fluids.WATER, 0x334DFF, Drip.FALL, ParticleTypes.SPLASH);
        drip(engine, ParticleTypes.DRIPPING_LAVA, "drip_hang", Fluids.LAVA, 0xFF4915, Drip.HANG, ParticleTypes.FALLING_LAVA);
        drip(engine, ParticleTypes.FALLING_LAVA, "drip_fall", Fluids.LAVA, 0xFF4915, Drip.FALL, ParticleTypes.LANDING_LAVA);
        drip(engine, ParticleTypes.LANDING_LAVA, "drip_land", Fluids.LAVA, 0xFF4915, Drip.LAND, null);

        // Cacos e pó
        engine.register(ParticleTypes.BLOCK, (o, l, x, y, z, a, b, c) -> {
            BlockState state = o.getState();
            if (state.isAir()) return null;
            BlockPos from = o.getPos();
            return from == null ? new TerrainParticle(l, x, y, z, a, b, c, state)
                : new TerrainParticle(l, x, y, z, a, b, c, state, from).updateSprite(state, from);
        });
        engine.register(ParticleTypes.ITEM, (o, l, x, y, z, a, b, c) -> new ItemPiece(l, x, y, z, a, b, c, o.getItem()));
        engine.register(
            ParticleTypes.ITEM_SLIME,
            (o, l, x, y, z, a, b, c) -> new ItemPiece(l, x, y, z, 0, 0, 0, new ItemStack(Items.slime_ball)));
        engine.register(
            ParticleTypes.ITEM_SNOWBALL,
            (o, l, x, y, z, a, b, c) -> new ItemPiece(l, x, y, z, 0, 0, 0, new ItemStack(Items.snowball)));
        engine.describe(ParticleTypes.FALLING_DUST, puffs);
        engine.registerSpriteSet(ParticleTypes.FALLING_DUST, s -> (o, l, x, y, z, a, b, c) -> fallingDust(o, l, x, y, z, s));
        engine.describe(ParticleTypes.DUST, puffs);
        engine.registerSpriteSet(
            ParticleTypes.DUST,
            s -> (o, l, x, y, z, a, b, c) -> new Dust(l, x, y, z, a, b, c, o, s));
    }

    // Atalhos de registro

    @FunctionalInterface
    private interface Maker {

        TextureSheetParticle make(WorldClient level, double x, double y, double z, double xSpeed, double ySpeed,
            double zSpeed);
    }

    private static void one(ParticleEngine engine, SimpleParticleType type, List<ResourceLocation> textures,
        Maker maker) {
        engine.describe(type, textures);
        engine.registerSprite(type, (o, l, x, y, z, a, b, c) -> maker.make(l, x, y, z, a, b, c));
    }

    private static void set(ParticleEngine engine, SimpleParticleType type, List<ResourceLocation> textures,
        Function<SpriteSet, ParticleProvider<SimpleParticleType>> provider) {
        engine.describe(type, textures);
        engine.registerSpriteSet(type, provider::apply);
    }

    private static void drip(ParticleEngine engine, SimpleParticleType type, String texture, Fluid fluid, int color,
        int stage, ParticleOptions next) {
        one(engine, type, List.of(mc(texture)), (l, x, y, z, a, b, c) -> new Drip(l, x, y, z, fluid, color, stage, next));
    }

    private static ResourceLocation mc(String name) {
        return new ResourceLocation(name);
    }

    private static List<ResourceLocation> up(String series, int last) {
        List<ResourceLocation> names = new ArrayList<>();
        for (int i = 0; i <= last; i++) names.add(mc(series + "_" + i));
        return names;
    }

    private static List<ResourceLocation> down(String series, int last) {
        List<ResourceLocation> names = new ArrayList<>(up(series, last));
        java.util.Collections.reverse(names);
        return names;
    }

    private static Particle fallingDust(BlockParticleOption option, WorldClient level, double x, double y, double z,
        SpriteSet sprites) {
        BlockState state = option.getState();
        if (state.isAir()) return null;
        int color = BlockColors.INSTANCE.getColor(state, level, BlockPos.containing(x, y, z), 0);
        // Sem uma cor de tinta, a do bloco no mapa é a que mais se parece com a dele.
        if ((color & 0xFFFFFF) == 0xFFFFFF) color = state.getBlock()
            .getMapColor(state.getMeta()).colorValue;
        return new FallingDust(level, x, y, z, color, sprites);
    }

    /** Quantos ticks: {@code ticks} dividido por um sorteio entre {@code low} e {@code high}. */
    private static int life(double ticks, double low, double high) {
        return (int) (ticks / (Math.random() * (high - low) + low));
    }

    private static boolean inWater(WorldClient level, double x, double y, double z) {
        return level.getFluidState(BlockPos.containing(x, y, z))
            .is(FluidTags.WATER);
    }

    /** Base das que nascem quase paradas, com o que é comum a muitas delas. */
    private abstract static class Simple extends TextureSheetParticle {

        /** Os desenhos pelos quais passa com a idade, ou {@code null}. */
        SpriteSet frames;
        /** Cresce do nada até o tamanho dela no começo da vida. */
        boolean popsIn;
        ParticleRenderType sheet = ParticleRenderType.PARTICLE_SHEET_OPAQUE;

        Simple(WorldClient level, double x, double y, double z) {
            super(level, x, y, z);
        }

        Simple(WorldClient level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            super(level, x, y, z, xSpeed, ySpeed, zSpeed);
        }

        final void animate(SpriteSet frames) {
            this.frames = frames;
            setSpriteFromAge(frames);
        }

        final void gray(float bright) {
            setColor(bright, bright, bright);
        }

        final void speed(double kept, double x, double y, double z) {
            xd = xd * kept + x;
            yd = yd * kept + y;
            zd = zd * kept + z;
        }

        @Override
        public ParticleRenderType getRenderType() {
            return sheet;
        }

        @Override
        public float getQuadSize(float partialTicks) {
            return popsIn ? quadSize * Mth.clamp(ageFraction(partialTicks) * 32, 0, 1) : quadSize;
        }

        @Override
        public void tick() {
            super.tick();
            if (frames != null) setSpriteFromAge(frames);
        }

        /** Clareia com a idade, de {@code from} (0 a 1) até a luz toda do bloco. */
        final int brighten(int light, float from) {
            int block = Math.min((light & 255) + (int) (Mth.clamp(from, 0, 1) * 240), 240);
            return block | light & 0xFF0000;
        }

        final int brightenSky(int light, float from) {
            int sky = Math.min((light >> 16 & 255) + (int) (from * 240), 240);
            return light & 255 | sky << 16;
        }
    }

    private static final class Smoke extends Simple {

        Smoke(WorldClient level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, float scale,
            SpriteSet sprites) {
            super(level, x, y, z, 0, 0, 0);
            friction = 0.96F;
            gravity = -0.1F;
            speedUpWhenYMotionIsBlocked = true;
            popsIn = true;
            speed(0.1F, xSpeed, ySpeed, zSpeed);
            gray(level.rand.nextFloat() * 0.3F);
            quadSize *= 0.75F * scale;
            lifetime = Math.max((int) (8 / (level.rand.nextFloat() * 0.8 + 0.2) * scale), 1);
            animate(sprites);
        }
    }

    /** Estouro de fumaça; também a cusparada, que cai. */
    private static final class Burst extends Simple {

        Burst(WorldClient level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed,
            float gravity, SpriteSet sprites) {
            super(level, x, y, z);
            this.gravity = gravity;
            friction = 0.9F;
            setParticleSpeed(xSpeed + jitter(0.05F), ySpeed + jitter(0.05F), zSpeed + jitter(0.05F));
            gray(rand.nextFloat() * 0.3F + 0.7F);
            quadSize = 0.1F * (rand.nextFloat() * rand.nextFloat() * 6 + 1);
            lifetime = life(16, 0.2, 1) + 2;
            animate(sprites);
        }
    }

    private static final class Cloud extends Simple {

        Cloud(WorldClient level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed,
            SpriteSet sprites) {
            super(level, x, y, z, 0, 0, 0);
            sheet = ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
            friction = 0.96F;
            hasPhysics = false;
            popsIn = true;
            speed(0.1F, xSpeed, ySpeed, zSpeed);
            gray(1 - (float) (Math.random() * 0.3F));
            quadSize *= 1.875F;
            lifetime = (int) Math.max(life(8, 0.3, 1.1) * 2.5F, 1);
            animate(sprites);
        }

        /** Perto de um jogador, desce com ele. */
        @Override
        public void tick() {
            super.tick();
            if (removed) return;
            EntityPlayer player = level.getClosestPlayer(x, y, z, 2);
            if (player == null) return;
            double feet = player.boundingBox.minY;
            if (y <= feet) return;
            yd += (player.motionY - yd) * 0.2;
            setPos(x, y + (feet - y) * 0.2, z);
        }
    }

    /** Sobem na velocidade dada, quase sem se espalhar. */
    private abstract static class Rising extends Simple {

        Rising(WorldClient level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            super(level, x, y, z, xSpeed, ySpeed, zSpeed);
            friction = 0.96F;
            speed(0.01F, xSpeed, ySpeed, zSpeed);
            this.x += (rand.nextFloat() - rand.nextFloat()) * 0.05F;
            this.y += (rand.nextFloat() - rand.nextFloat()) * 0.05F;
            this.z += (rand.nextFloat() - rand.nextFloat()) * 0.05F;
            lifetime = life(8, 0.2, 1) + 4;
        }
    }

    private static final class Flame extends Rising {

        Flame(WorldClient level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            super(level, x, y, z, xSpeed, ySpeed, zSpeed);
        }

        @Override
        public void move(double dx, double dy, double dz) {
            moveFreely(dx, dy, dz);
        }

        @Override
        public float getQuadSize(float partialTicks) {
            float age = ageFraction(partialTicks);
            return quadSize * (1 - age * age * 0.5F);
        }

        @Override
        public int getLightColor(float partialTicks) {
            return brighten(super.getLightColor(partialTicks), ageFraction(partialTicks));
        }
    }

    private static final class Soul extends Rising {

        Soul(WorldClient level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed,
            SpriteSet sprites) {
            super(level, x, y, z, xSpeed, ySpeed, zSpeed);
            sheet = ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
            scale(1.5F);
            animate(sprites);
        }
    }

    private static final class Campfire extends Simple {

        Campfire(WorldClient level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed,
            int lifetime, float alpha) {
            super(level, x, y, z);
            sheet = ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
            scale(3);
            setSize(0.25F, 0.25F);
            this.lifetime = rand.nextInt(50) + lifetime;
            gravity = 3E-6F;
            setParticleSpeed(xSpeed, ySpeed + rand.nextFloat() / 500, zSpeed);
            setAlpha(alpha);
        }

        @Override
        public void tick() {
            rememberPosition();
            if (age++ >= lifetime || alpha <= 0) {
                remove();
                return;
            }
            xd += rand.nextFloat() / 5000 * (rand.nextBoolean() ? 1 : -1);
            zd += rand.nextFloat() / 5000 * (rand.nextBoolean() ? 1 : -1);
            yd -= gravity;
            move(xd, yd, zd);
            if (age >= lifetime - 60 && alpha > 0.01F) alpha -= 0.015F;
        }
    }

    private static final class Lava extends Simple {

        Lava(WorldClient level, double x, double y, double z) {
            super(level, x, y, z, 0, 0, 0);
            gravity = 0.75F;
            friction = 0.999F;
            speed(0.8F, 0, 0, 0);
            yd = rand.nextFloat() * 0.4F + 0.05F;
            quadSize *= rand.nextFloat() * 2 + 0.2F;
            lifetime = life(16, 0.2, 1);
        }

        @Override
        public int getLightColor(float partialTicks) {
            return super.getLightColor(partialTicks) & 0xFF0000 | 240;
        }

        @Override
        public float getQuadSize(float partialTicks) {
            float age = ageFraction(partialTicks);
            return quadSize * (1 - age * age);
        }

        @Override
        public void tick() {
            super.tick();
            if (!removed && rand.nextFloat() > ageFraction(0))
                level.addParticle(ParticleTypes.SMOKE, x, y, z, xd, yd, zd);
        }
    }

    private static final class Explosion extends Simple {

        Explosion(WorldClient level, double x, double y, double z, double shrink, SpriteSet sprites) {
            super(level, x, y, z, 0, 0, 0);
            sheet = ParticleRenderType.PARTICLE_SHEET_LIT;
            lifetime = 6 + rand.nextInt(4);
            gray(rand.nextFloat() * 0.6F + 0.4F);
            quadSize = 2 * (1 - (float) shrink * 0.5F);
            animate(sprites);
        }

        @Override
        public int getLightColor(float partialTicks) {
            return LightTexture.FULL_BRIGHT;
        }

        @Override
        public void move(double dx, double dy, double dz) {}
    }

    private static final class ExplosionEmitter extends NoRenderParticle {

        ExplosionEmitter(WorldClient level, double x, double y, double z) {
            super(level, x, y, z);
            lifetime = 8;
        }

        @Override
        public void tick() {
            for (int i = 0; i < 6; i++) level.addParticle(
                ParticleTypes.EXPLOSION,
                x + (rand.nextDouble() - rand.nextDouble()) * 4,
                y + (rand.nextDouble() - rand.nextDouble()) * 4,
                z + (rand.nextDouble() - rand.nextDouble()) * 4,
                (float) age / lifetime,
                0,
                0);
            if (++age == lifetime) remove();
        }
    }

    private static final class Crit extends Simple {

        Crit(WorldClient level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            super(level, x, y, z, 0, 0, 0);
            friction = 0.7F;
            gravity = 0.5F;
            hasPhysics = false;
            popsIn = true;
            speed(0.1F, xSpeed * 0.4, ySpeed * 0.4, zSpeed * 0.4);
            gray((float) (Math.random() * 0.3F + 0.6F));
            quadSize *= 0.75F;
            lifetime = Math.max(life(6, 0.6, 1.4), 1);
            tick();
        }

        @Override
        public void tick() {
            super.tick();
            gCol *= 0.96F;
            bCol *= 0.9F;
        }
    }

    private static final class Spell extends Simple {

        Spell(WorldClient level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed,
            SpriteSet sprites) {
            super(level, x, y, z, 0.5 - Math.random(), ySpeed, 0.5 - Math.random());
            sheet = ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
            friction = 0.96F;
            gravity = -0.1F;
            speedUpWhenYMotionIsBlocked = true;
            hasPhysics = false;
            yd *= 0.2F;
            if (xSpeed == 0 && zSpeed == 0) {
                xd *= 0.1F;
                zd *= 0.1F;
            }
            quadSize *= 0.75F;
            lifetime = life(8, 0.2, 1);
            animate(sprites);
        }
    }

    /** Nasce longe e chega ao ponto dado. */
    private static final class Portal extends Simple {

        private final double startX;
        private final double startY;
        private final double startZ;

        Portal(WorldClient level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            super(level, x, y, z);
            setParticleSpeed(xSpeed, ySpeed, zSpeed);
            startX = x;
            startY = y;
            startZ = z;
            quadSize = 0.1F * (rand.nextFloat() * 0.2F + 0.5F);
            float bright = rand.nextFloat() * 0.6F + 0.4F;
            setColor(bright * 0.9F, bright * 0.3F, bright);
            lifetime = (int) (Math.random() * 10) + 40;
        }

        @Override
        public float getQuadSize(float partialTicks) {
            float left = 1 - ageFraction(partialTicks);
            return quadSize * (1 - left * left);
        }

        @Override
        public int getLightColor(float partialTicks) {
            return brightenSky(super.getLightColor(partialTicks), (float) Math.pow(ageFraction(0), 4));
        }

        @Override
        public void tick() {
            rememberPosition();
            if (age++ >= lifetime) {
                remove();
                return;
            }
            float age = ageFraction(0);
            float away = 1 + age - age * age * 2;
            x = startX + xd * away;
            y = startY + yd * away + (1 - age);
            z = startZ + zd * away;
        }
    }

    /** Letra que voa da estante até a mesa de encantamentos. */
    private static final class Letter extends Simple {

        private final double toX;
        private final double toY;
        private final double toZ;

        Letter(WorldClient level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            super(level, x, y, z);
            setParticleSpeed(xSpeed, ySpeed, zSpeed);
            toX = x;
            toY = y;
            toZ = z;
            this.x = prevPosX = x + xSpeed;
            this.y = prevPosY = y + ySpeed;
            this.z = prevPosZ = z + zSpeed;
            quadSize = 0.1F * (rand.nextFloat() * 0.5F + 0.2F);
            float bright = rand.nextFloat() * 0.6F + 0.4F;
            setColor(0.9F * bright, 0.9F * bright, bright);
            hasPhysics = false;
            lifetime = (int) (Math.random() * 10) + 30;
        }

        @Override
        public int getLightColor(float partialTicks) {
            return brightenSky(super.getLightColor(partialTicks), (float) Math.pow(ageFraction(0), 4));
        }

        @Override
        public void tick() {
            rememberPosition();
            if (age++ >= lifetime) {
                remove();
                return;
            }
            float age = ageFraction(0);
            x = toX + xd * (1 - age);
            y = toY + yd * (1 - age) - Math.pow(age, 4) * 1.2F;
            z = toZ + zd * (1 - age);
        }
    }

    private static final class EndRod extends SimpleAnimatedParticle {

        EndRod(WorldClient level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed,
            SpriteSet sprites) {
            super(level, x, y, z, sprites, 0.0125F);
            setParticleSpeed(xSpeed, ySpeed, zSpeed);
            quadSize *= 0.75F;
            lifetime = 60 + rand.nextInt(12);
            setFadeColor(0xF2DEC9);
            setSpriteFromAge(sprites);
        }

        @Override
        public void move(double dx, double dy, double dz) {
            moveFreely(dx, dy, dz);
        }
    }

    private static final class Spark extends SimpleAnimatedParticle {

        Spark(WorldClient level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed,
            SpriteSet sprites) {
            super(level, x, y, z, sprites, 0.1F);
            setParticleSpeed(xSpeed, ySpeed, zSpeed);
            quadSize *= 0.75F;
            lifetime = 48 + rand.nextInt(12);
            setAlpha(0.99F);
            setSpriteFromAge(sprites);
        }
    }

    private static final class Flash extends Simple {

        Flash(WorldClient level, double x, double y, double z) {
            super(level, x, y, z);
            sheet = ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
            lifetime = 4;
        }

        @Override
        public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
            setAlpha(0.6F - (age + partialTicks - 1) * 0.125F);
            super.render(buffer, camera, partialTicks);
        }

        @Override
        public float getQuadSize(float partialTicks) {
            return 7.1F * Mth.sin((age + partialTicks - 1) * 0.25F * (float) Math.PI);
        }
    }

    private static final class Glow extends Simple {

        Glow(WorldClient level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed,
            SpriteSet sprites, int color) {
            super(level, x, y, z, 0, 0, 0);
            sheet = ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
            friction = 0.96F;
            speedUpWhenYMotionIsBlocked = true;
            hasPhysics = false;
            quadSize *= 0.75F;
            setColor((color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F);
            setParticleSpeed(xSpeed * 0.01, ySpeed * 0.01, zSpeed * 0.01);
            lifetime = level.rand.nextInt(30) + 10;
            animate(sprites);
        }

        @Override
        public int getLightColor(float partialTicks) {
            return brighten(super.getLightColor(partialTicks), ageFraction(partialTicks));
        }
    }

    private static final class Heart extends Simple {

        Heart(WorldClient level, double x, double y, double z) {
            super(level, x, y, z, 0, 0, 0);
            speedUpWhenYMotionIsBlocked = true;
            friction = 0.86F;
            hasPhysics = false;
            popsIn = true;
            speed(0.01F, 0, 0.1, 0);
            quadSize *= 1.5F;
            lifetime = 16;
        }
    }

    /** Pontinho que flutua quase parado. */
    private static final class Mote extends Simple {

        Mote(WorldClient level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            super(level, x, y, z, xSpeed, ySpeed, zSpeed);
            gray(rand.nextFloat() * 0.1F + 0.2F);
            setSize(0.02F, 0.02F);
            quadSize *= rand.nextFloat() * 0.6F + 0.5F;
            speed(0.02F, 0, 0, 0);
            lifetime = life(20, 0.2, 1);
            friction = 0.99F;
        }

        @Override
        public void move(double dx, double dy, double dz) {
            moveFreely(dx, dy, dz);
        }
    }

    private static final class Note extends Simple {

        Note(WorldClient level, double x, double y, double z, double pitch) {
            super(level, x, y, z, 0, 0, 0);
            friction = 0.66F;
            speedUpWhenYMotionIsBlocked = true;
            popsIn = true;
            speed(0.01F, 0, 0.2, 0);
            setColor(wave(pitch), wave(pitch + 1 / 3D), wave(pitch + 2 / 3D));
            quadSize *= 1.5F;
            lifetime = 6;
        }

        private static float wave(double turn) {
            return Math.max(0, Mth.sin((float) (turn * Math.PI * 2)) * 0.65F + 0.35F);
        }
    }

    private static final class Bubble extends Simple {

        Bubble(WorldClient level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            super(level, x, y, z);
            setSize(0.02F, 0.02F);
            quadSize *= rand.nextFloat() * 0.6F + 0.2F;
            setParticleSpeed(
                xSpeed * 0.2F + jitter(0.02F),
                ySpeed * 0.2F + jitter(0.02F),
                zSpeed * 0.2F + jitter(0.02F));
            lifetime = life(8, 0.2, 1);
        }

        @Override
        public void tick() {
            rememberPosition();
            if (age++ >= lifetime) {
                remove();
                return;
            }
            yd += 0.002;
            move(xd, yd, zd);
            slowDown(0.85F);
            if (!inWater(level, x, y, z)) remove();
        }
    }

    private static final class RisingBubble extends Simple {

        RisingBubble(WorldClient level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            super(level, x, y, z);
            gravity = -0.125F;
            friction = 0.85F;
            setSize(0.02F, 0.02F);
            quadSize *= rand.nextFloat() * 0.6F + 0.2F;
            setParticleSpeed(
                xSpeed * 0.2F + jitter(0.02F),
                ySpeed * 0.2F + jitter(0.02F),
                zSpeed * 0.2F + jitter(0.02F));
            lifetime = life(40, 0.2, 1);
        }

        @Override
        public void tick() {
            super.tick();
            if (!inWater(level, x, y, z)) remove();
        }
    }

    private static final class BubblePop extends Simple {

        BubblePop(WorldClient level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed,
            SpriteSet sprites) {
            super(level, x, y, z);
            lifetime = 4;
            setParticleSpeed(xSpeed, ySpeed, zSpeed);
            animate(sprites);
        }

        @Override
        public void tick() {
            rememberPosition();
            if (age++ >= lifetime) {
                remove();
                return;
            }
            yd -= 0.008;
            move(xd, yd, zd);
            setSpriteFromAge(frames);
        }
    }

    private static final class Splash extends Simple {

        Splash(WorldClient level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            super(level, x, y, z, 0, 0, 0);
            setSize(0.01F, 0.01F);
            if (ySpeed == 0 && (xSpeed != 0 || zSpeed != 0)) setParticleSpeed(xSpeed, 0.1, zSpeed);
            else setParticleSpeed(xd * 0.3F, Math.random() * 0.2F + 0.1F, zd * 0.3F);
            lifetime = life(8, 0.2, 1);
        }

        @Override
        public void tick() {
            rememberPosition();
            if (age++ >= lifetime) {
                remove();
                return;
            }
            yd -= 0.04;
            move(xd, yd, zd);
            slowDown(0.98F);
            if (onGround) {
                if (Math.random() < 0.5) remove();
                xd *= 0.7F;
                zd *= 0.7F;
            }
            BlockPos pos = BlockPos.containing(x, y, z);
            FluidState fluid = level.getFluidState(pos);
            if (!fluid.isEmpty() && y < pos.getY() + fluid.getHeight(level, pos)) remove();
        }
    }

    private static final class Wake extends Simple {

        private final SpriteSet sprites;

        Wake(WorldClient level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed,
            SpriteSet sprites) {
            super(level, x, y, z);
            this.sprites = sprites;
            setSize(0.01F, 0.01F);
            setParticleSpeed(xSpeed, ySpeed, zSpeed);
            lifetime = life(8, 0.2, 1);
            setSprite(sprites.get(0, 4));
        }

        /** O tamanho e o desenho contam de trás para a frente, a partir de 60. */
        @Override
        public void tick() {
            rememberPosition();
            int count = 60 - lifetime;
            if (lifetime-- <= 0) {
                remove();
                return;
            }
            move(xd, yd, zd);
            slowDown(0.98F);
            setSize(count * 0.001F, count * 0.001F);
            setSprite(sprites.get(count % 4, 4));
        }
    }

    /** Gota: pendurada, caindo ou no chão. Ao mudar de fase, some e solta a próxima. */
    private static final class Drip extends Simple {

        static final int HANG = 0;
        static final int FALL = 1;
        static final int LAND = 2;

        private final Fluid fluid;
        private final int stage;
        private final ParticleOptions next;

        Drip(WorldClient level, double x, double y, double z, Fluid fluid, int color, int stage,
            ParticleOptions next) {
            super(level, x, y, z);
            this.fluid = fluid;
            this.stage = stage;
            this.next = next;
            setSize(0.01F, 0.01F);
            gravity = stage == HANG ? 0.0012F : 0.06F;
            lifetime = stage == HANG ? 40 : life(stage == FALL ? 64 : 16, 0.2, 1);
            setColor((color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F);
        }

        @Override
        public void tick() {
            rememberPosition();
            // A lava pendurada esfria do amarelo ao vermelho.
            if (stage == HANG && fluid == Fluids.LAVA) setColor(1, 16F / (age + 16), 4F / (age + 8));
            if (age++ >= lifetime) {
                remove();
                if (stage == HANG) level.addParticle(next, x, y, z, xd, yd, zd);
                return;
            }
            yd -= gravity;
            move(xd, yd, zd);
            if (stage == HANG) slowDown(0.02F);
            else if (stage == FALL && onGround) {
                remove();
                level.addParticle(next, x, y, z, 0, 0, 0);
                return;
            }
            slowDown(0.98F);
            BlockPos pos = BlockPos.containing(x, y, z);
            FluidState here = level.getFluidState(pos);
            if (here.getType() == fluid && y < pos.getY() + here.getHeight(level, pos)) remove();
        }
    }

    private static final class ItemPiece extends PieceParticle {

        private final ParticleRenderType sheet;

        ItemPiece(WorldClient level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed,
            ItemStack stack) {
            super(level, x, y, z, 0, 0, 0);
            setParticleSpeed(xd * 0.1F + xSpeed, yd * 0.1F + ySpeed, zd * 0.1F + zSpeed);
            BakedModel model = ModelManager.INSTANCE.getItemModel(stack);
            if (model != null) {
                setSprite(model.getParticleIcon());
                sheet = ParticleRenderType.TERRAIN_SHEET;
            } else {
                setSprite(sprite(stack.getIconIndex()));
                sheet = stack.getItemSpriteNumber() == 0 ? ParticleRenderType.TERRAIN_SHEET
                    : ParticleRenderType.ITEM_SHEET;
            }
        }

        @Override
        public ParticleRenderType getRenderType() {
            return sheet;
        }
    }

    private static final class FallingDust extends Simple {

        private final float turn = ((float) Math.random() - 0.5F) * 0.1F;

        FallingDust(WorldClient level, double x, double y, double z, int color, SpriteSet sprites) {
            super(level, x, y, z);
            setColor((color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F);
            popsIn = true;
            quadSize *= 0.675F;
            lifetime = (int) Math.max(life(32, 0.2, 1) * 0.9F, 1);
            roll = (float) Math.random() * Mth.TWO_PI;
            animate(sprites);
        }

        @Override
        public void tick() {
            rememberPosition();
            if (age++ >= lifetime) {
                remove();
                return;
            }
            setSpriteFromAge(frames);
            oRoll = roll;
            roll += Mth.TWO_PI * turn;
            if (onGround) oRoll = roll = 0;
            move(xd, yd, zd);
            yd = Math.max(yd - 0.003F, -0.14F);
        }
    }

    private static final class Dust extends Simple {

        Dust(WorldClient level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed,
            DustParticleOptions options, SpriteSet sprites) {
            super(level, x, y, z, xSpeed, ySpeed, zSpeed);
            friction = 0.96F;
            speedUpWhenYMotionIsBlocked = true;
            popsIn = true;
            speed(0.1F, 0, 0, 0);
            quadSize *= 0.75F * options.getScale();
            lifetime = (int) Math.max(life(8, 0.2, 1) * options.getScale(), 1);
            float bright = rand.nextFloat() * 0.4F + 0.6F;
            Vector3f color = options.getColor();
            setColor(vary(color.x, bright), vary(color.y, bright), vary(color.z, bright));
            animate(sprites);
        }

        private float vary(float color, float bright) {
            return (rand.nextFloat() * 0.2F + 0.8F) * color * bright;
        }
    }
}

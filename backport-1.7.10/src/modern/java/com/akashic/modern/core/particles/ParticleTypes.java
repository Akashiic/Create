package com.akashic.modern.core.particles;

import java.util.function.Function;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Registry;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;

/** Partículas do jogo. No cliente, {@code VanillaParticles} diz como cada uma anda e se desenha. */
public final class ParticleTypes {

    public static final SimpleParticleType ANGRY_VILLAGER = simple("angry_villager", false);
    public static final SimpleParticleType BUBBLE = simple("bubble", false);
    public static final SimpleParticleType CLOUD = simple("cloud", false);
    public static final SimpleParticleType CRIT = simple("crit", false);
    public static final SimpleParticleType DRIPPING_LAVA = simple("dripping_lava", false);
    public static final SimpleParticleType DRIPPING_WATER = simple("dripping_water", false);
    public static final SimpleParticleType FALLING_LAVA = simple("falling_lava", false);
    public static final SimpleParticleType FALLING_WATER = simple("falling_water", false);
    public static final SimpleParticleType LANDING_LAVA = simple("landing_lava", false);
    public static final SimpleParticleType EFFECT = simple("effect", false);
    public static final SimpleParticleType ENCHANTED_HIT = simple("enchanted_hit", false);
    public static final SimpleParticleType ENCHANT = simple("enchant", false);
    public static final SimpleParticleType END_ROD = simple("end_rod", false);
    public static final SimpleParticleType EXPLOSION_EMITTER = simple("explosion_emitter", true);
    public static final SimpleParticleType EXPLOSION = simple("explosion", true);
    public static final SimpleParticleType FIREWORK = simple("firework", false);
    public static final SimpleParticleType FISHING = simple("fishing", false);
    public static final SimpleParticleType FLAME = simple("flame", false);
    public static final SimpleParticleType SOUL_FIRE_FLAME = simple("soul_fire_flame", false);
    public static final SimpleParticleType SOUL = simple("soul", false);
    public static final SimpleParticleType FLASH = simple("flash", false);
    public static final SimpleParticleType HAPPY_VILLAGER = simple("happy_villager", false);
    public static final SimpleParticleType HEART = simple("heart", false);
    public static final SimpleParticleType INSTANT_EFFECT = simple("instant_effect", false);
    public static final SimpleParticleType ITEM_SLIME = simple("item_slime", false);
    public static final SimpleParticleType ITEM_SNOWBALL = simple("item_snowball", false);
    public static final SimpleParticleType LARGE_SMOKE = simple("large_smoke", false);
    public static final SimpleParticleType LAVA = simple("lava", false);
    public static final SimpleParticleType MYCELIUM = simple("mycelium", false);
    public static final SimpleParticleType NOTE = simple("note", false);
    public static final SimpleParticleType POOF = simple("poof", true);
    public static final SimpleParticleType PORTAL = simple("portal", false);
    public static final SimpleParticleType SMOKE = simple("smoke", false);
    public static final SimpleParticleType SPIT = simple("spit", true);
    public static final SimpleParticleType SPLASH = simple("splash", false);
    public static final SimpleParticleType WITCH = simple("witch", false);
    public static final SimpleParticleType BUBBLE_POP = simple("bubble_pop", false);
    public static final SimpleParticleType BUBBLE_COLUMN_UP = simple("bubble_column_up", false);
    public static final SimpleParticleType WAX_ON = simple("wax_on", true);
    public static final SimpleParticleType WAX_OFF = simple("wax_off", true);
    public static final SimpleParticleType SCRAPE = simple("scrape", true);
    public static final SimpleParticleType CAMPFIRE_COSY_SMOKE = simple("campfire_cosy_smoke", true);
    public static final SimpleParticleType CAMPFIRE_SIGNAL_SMOKE = simple("campfire_signal_smoke", true);
    public static final ParticleType<BlockParticleOption> BLOCK = withData(
        "block",
        BlockParticleOption::codec,
        BlockParticleOption::streamCodec);
    public static final ParticleType<BlockParticleOption> FALLING_DUST = withData(
        "falling_dust",
        BlockParticleOption::codec,
        BlockParticleOption::streamCodec);
    public static final ParticleType<ItemParticleOption> ITEM = withData(
        "item",
        ItemParticleOption::codec,
        ItemParticleOption::streamCodec);
    public static final ParticleType<DustParticleOptions> DUST = withData(
        "dust",
        type -> DustParticleOptions.CODEC,
        type -> DustParticleOptions.STREAM_CODEC);
    public static final ParticleType<ColorParticleOption> ENTITY_EFFECT = withData(
        "entity_effect",
        ColorParticleOption::codec,
        ColorParticleOption::streamCodec);

    private ParticleTypes() {}

    /** Carrega a classe, e com ela os registros. */
    public static void init() {}

    private static SimpleParticleType simple(String name, boolean always) {
        return register(name, new SimpleParticleType(always));
    }

    private static <T extends ParticleOptions> ParticleType<T> withData(String name,
        Function<ParticleType<T>, MapCodec<T>> codec,
        Function<ParticleType<T>, StreamCodec<? super RegistryFriendlyByteBuf, T>> streamCodec) {
        return register(name, new ParticleType<T>(false) {

            @Override
            public MapCodec<T> codec() {
                return codec.apply(this);
            }

            @Override
            public StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec() {
                return streamCodec.apply(this);
            }
        });
    }

    private static <T extends ParticleType<?>> T register(String name, T type) {
        return Registry.register(BuiltInRegistries.PARTICLE_TYPE, new ResourceLocation(name), type);
    }
}

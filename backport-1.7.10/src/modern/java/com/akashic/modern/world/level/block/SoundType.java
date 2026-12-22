package com.akashic.modern.world.level.block;

import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.sounds.SoundEvent;

/** Sons de um bloco com os cinco eventos do jogo moderno, que o 1.7.10 toca pelos três nomes que conhece. */
public class SoundType extends Block.SoundType {

    private static final Map<Block.SoundType, SoundType> WRAPPED = new IdentityHashMap<>();

    public static final SoundType WOOD = of(Block.soundTypeWood);
    public static final SoundType STONE = of(Block.soundTypeStone);
    public static final SoundType METAL = of(Block.soundTypeMetal);
    public static final SoundType GLASS = of(Block.soundTypeGlass);
    public static final SoundType WOOL = of(Block.soundTypeCloth);
    public static final SoundType GRAVEL = of(Block.soundTypeGravel);
    public static final SoundType GRASS = of(Block.soundTypeGrass);
    public static final SoundType SAND = of(Block.soundTypeSand);
    public static final SoundType SNOW = of(Block.soundTypeSnow);
    public static final SoundType LADDER = of(Block.soundTypeLadder);
    public static final SoundType ANVIL = of(Block.soundTypeAnvil);
    public static final SoundType NETHERITE_BLOCK = named("netherite_block");
    public static final SoundType COPPER = named("copper");
    public static final SoundType DEEPSLATE = named("deepslate");
    public static final SoundType CALCITE = named("calcite");
    public static final SoundType TUFF = named("tuff");
    public static final SoundType DRIPSTONE_BLOCK = named("dripstone_block");
    public static final SoundType SCAFFOLDING = named("scaffolding");
    public static final SoundType CHISELED_BOOKSHELF = named("chiseled_bookshelf");
    public static final SoundType AMETHYST = named("amethyst_block");

    private final SoundEvent breakSound;
    private final SoundEvent stepSound;
    private final SoundEvent placeSound;
    private final SoundEvent hitSound;
    private final SoundEvent fallSound;

    public SoundType(float volume, float pitch, SoundEvent breakSound, SoundEvent stepSound, SoundEvent placeSound,
        SoundEvent hitSound, SoundEvent fallSound) {
        super("", volume, pitch);
        this.breakSound = breakSound;
        this.stepSound = stepSound;
        this.placeSound = placeSound;
        this.hitSound = hitSound;
        this.fallSound = fallSound;
    }

    private static SoundType named(String block) {
        return new SoundType(
            1,
            1,
            event("block." + block + ".break"),
            event("block." + block + ".step"),
            event("block." + block + ".place"),
            event("block." + block + ".hit"),
            event("block." + block + ".fall"));
    }

    private static SoundEvent event(String name) {
        return new SoundEvent(new ResourceLocation(name));
    }

    /** Os sons de um bloco do 1.7.10, que usa o de passo também para bater e cair. */
    public static synchronized SoundType of(Block.SoundType legacy) {
        if (legacy instanceof SoundType modern) return modern;
        return WRAPPED.computeIfAbsent(legacy, Wrapped::new);
    }

    /** O objeto a guardar em {@link Block#stepSound}, que outros mods comparam com os do jogo. */
    public Block.SoundType legacy() {
        return this;
    }

    /** Os métodos do 1.7.10 já ocupam o nome {@code getBreakSound}, então o conversor chama este. */
    public SoundEvent breakSound() {
        return breakSound;
    }

    public SoundEvent getStepSound() {
        return stepSound;
    }

    public SoundEvent getPlaceSound() {
        return placeSound;
    }

    public SoundEvent getHitSound() {
        return hitSound;
    }

    public SoundEvent getFallSound() {
        return fallSound;
    }

    @Override
    public final String getBreakSound() {
        return breakSound().id();
    }

    @Override
    public final String getStepResourcePath() {
        return getStepSound().id();
    }

    @Override
    public final String func_150496_b() {
        return getPlaceSound().id();
    }

    private static final class Wrapped extends SoundType {

        private final Block.SoundType legacy;

        Wrapped(Block.SoundType legacy) {
            super(
                legacy.getVolume(),
                legacy.getPitch(),
                event(legacy.getBreakSound()),
                event(legacy.getStepResourcePath()),
                event(legacy.func_150496_b()),
                event(legacy.getStepResourcePath()),
                event(legacy.getStepResourcePath()));
            this.legacy = legacy;
        }

        @Override
        public Block.SoundType legacy() {
            return legacy;
        }
    }
}

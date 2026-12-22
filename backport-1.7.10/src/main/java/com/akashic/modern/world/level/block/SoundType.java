package com.akashic.modern.world.level.block;

import net.minecraft.block.Block;

/**
 * Sons de um bloco com os nomes do jogo moderno. Os que o 1.7.10 não tem usam o que ele tem de mais parecido, até o
 * port registrar os sons próprios.
 */
public class SoundType extends Block.SoundType {

    public static final Block.SoundType WOOD = Block.soundTypeWood;
    public static final Block.SoundType STONE = Block.soundTypeStone;
    public static final Block.SoundType METAL = Block.soundTypeMetal;
    public static final Block.SoundType GLASS = Block.soundTypeGlass;
    public static final Block.SoundType WOOL = Block.soundTypeCloth;
    public static final Block.SoundType GRAVEL = Block.soundTypeGravel;
    public static final Block.SoundType GRASS = Block.soundTypeGrass;
    public static final Block.SoundType SAND = Block.soundTypeSand;
    public static final Block.SoundType SNOW = Block.soundTypeSnow;
    public static final Block.SoundType LADDER = Block.soundTypeLadder;
    public static final Block.SoundType ANVIL = Block.soundTypeAnvil;
    public static final Block.SoundType NETHERITE_BLOCK = new SoundType(1, 1, "dig.stone", "step.stone", "dig.stone");
    public static final Block.SoundType COPPER = new SoundType(1, 1, "dig.stone", "step.stone", "dig.stone");
    public static final Block.SoundType DEEPSLATE = new SoundType(1, 1, "dig.stone", "step.stone", "dig.stone");
    public static final Block.SoundType SCAFFOLDING = new SoundType(1, 1, "dig.wood", "step.wood", "dig.wood");
    public static final Block.SoundType CHISELED_BOOKSHELF = new SoundType(1, 1, "dig.wood", "step.wood", "dig.wood");

    private final String breakSound;
    private final String stepSound;
    private final String placeSound;

    public SoundType(float volume, float pitch, String breakSound, String stepSound, String placeSound) {
        super(breakSound, volume, pitch);
        this.breakSound = breakSound;
        this.stepSound = stepSound;
        this.placeSound = placeSound;
    }

    @Override
    public String getBreakSound() {
        return breakSound;
    }

    @Override
    public String getStepResourcePath() {
        return stepSound;
    }

    @Override
    public String func_150496_b() {
        return placeSound;
    }
}

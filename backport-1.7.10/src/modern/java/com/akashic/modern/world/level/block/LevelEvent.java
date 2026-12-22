package com.akashic.modern.world.level.block;

/** Números de {@code World.playAuxSFX}. Os acima de 2006 não existem no 1.7.10 e o port os desenha por conta própria. */
public final class LevelEvent {

    public static final int SOUND_DISPENSER_DISPENSE = 1000;
    public static final int SOUND_DISPENSER_FAIL = 1001;
    public static final int SOUND_DISPENSER_PROJECTILE_LAUNCH = 1002;
    public static final int SOUND_EXTINGUISH_FIRE = 1004;
    public static final int SOUND_BLAZE_FIREBALL = 1009;
    public static final int SOUND_FIREWORK_SHOOT = 1002;
    public static final int LAVA_FIZZ = 1501;
    public static final int PARTICLES_SHOOT_SMOKE = 2000;
    public static final int PARTICLES_DESTROY_BLOCK = 2001;
    public static final int PARTICLES_AND_SOUND_WAX_ON = 3003;
    public static final int PARTICLES_WAX_OFF = 3004;
    public static final int PARTICLES_SCRAPE = 3005;

    /**
     * Quebra de bloco com o estado inteiro nos dados. O evento 2001 do 1.7.10 só leva 8 bits do metadata, e muitos blocos
     * do Create passam disso.
     */
    public static final int DESTROY_BLOCK_STATE = 1_002_001;
    /** Fumaça de ejetor com um {@code Direction} nos dados; a do 1.7.10 não sabe apontar para cima nem para baixo. */
    public static final int SHOOT_SMOKE_DIRECTION = 1_002_000;

    private LevelEvent() {}
}

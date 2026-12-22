package com.akashic.modern.neoforged.fml.common;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import cpw.mods.fml.relauncher.Side;

/**
 * Inscreve os métodos estáticos com {@code @SubscribeEvent} da classe quando o mod inicia. Cada método vai para o
 * barramento do mod ou do jogo conforme o evento que recebe, então {@link #bus()} só existe por compatibilidade.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface EventBusSubscriber {

    enum Bus {
        GAME,
        MOD,
        BOTH
    }

    /** Lados em que a classe é carregada. */
    Side[] value() default { Side.CLIENT, Side.SERVER };

    /** Mod dono da classe. Vazio quer dizer o mod do pacote mais próximo. */
    String modid() default "";

    Bus bus() default Bus.BOTH;
}

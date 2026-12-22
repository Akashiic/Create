package com.akashic.modern.neoforged.fml.common;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import cpw.mods.fml.relauncher.Side;

/**
 * Marca a classe que inicia um mod. O construtor pode receber o barramento do mod, o container dele e o lado, em
 * qualquer ordem. Várias classes podem iniciar o mesmo mod, por exemplo uma só para o cliente.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Mod {

    String value();

    /** Lados em que a classe é carregada. */
    Side[] dist() default { Side.CLIENT, Side.SERVER };
}

package com.akashic.modern.world.level.block.state;

/**
 * Estado de um bloco ou de um fluido.
 *
 * @param <O> de quem é o estado
 */
public interface StateHolder<O, S> {

    O getOwner();
}

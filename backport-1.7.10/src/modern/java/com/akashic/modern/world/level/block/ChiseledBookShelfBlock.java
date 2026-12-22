package com.akashic.modern.world.level.block;

import java.util.List;
import java.util.stream.IntStream;

import com.akashic.modern.world.level.block.state.properties.BooleanProperty;

/** Estante entalhada. Nem o 1.7.10 nem o Et Futurum têm; é o nome que o Create procura. */
public interface ChiseledBookShelfBlock {

    List<BooleanProperty> SLOT_OCCUPIED_PROPERTIES = IntStream.range(0, 6)
        .mapToObj(slot -> BooleanProperty.create("slot_" + slot + "_occupied"))
        .toList();
}

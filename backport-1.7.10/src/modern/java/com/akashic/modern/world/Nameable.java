package com.akashic.modern.world;

import com.akashic.modern.network.chat.Component;

public interface Nameable {

    Component getName();

    default boolean hasCustomName() {
        return getCustomName() != null;
    }

    default Component getDisplayName() {
        return getName();
    }

    default Component getCustomName() {
        return null;
    }
}

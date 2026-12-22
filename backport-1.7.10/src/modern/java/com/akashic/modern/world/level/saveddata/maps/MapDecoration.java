package com.akashic.modern.world.level.saveddata.maps;

import java.util.Optional;

import com.akashic.modern.core.Holder;
import com.akashic.modern.network.chat.Component;

/** Um ícone num mapa. A posição vai de -128 a 127 e a rotação tem 16 passos. */
public record MapDecoration(Holder<MapDecorationType> type, byte x, byte y, byte rot, Optional<Component> name) {}

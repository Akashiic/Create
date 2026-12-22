package com.akashic.modern.world.level.portal;

import net.minecraft.world.WorldServer;

import com.akashic.modern.world.phys.Vec3;

/**
 * Onde alguém sai ao atravessar um portal.
 *
 * @param pos   ponto de chegada, dentro do portal do outro lado
 * @param speed movimento que quem atravessa passa a ter
 */
public record DimensionTransition(WorldServer newLevel, Vec3 pos, Vec3 speed, float yRot, float xRot) {}

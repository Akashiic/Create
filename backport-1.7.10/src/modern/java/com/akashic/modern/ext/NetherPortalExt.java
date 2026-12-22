package com.akashic.modern.ext;

import net.minecraft.block.BlockPortal;
import net.minecraft.entity.Entity;
import net.minecraft.world.WorldServer;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.Portal;
import com.akashic.modern.world.level.portal.DimensionTransition;
import com.akashic.modern.world.level.portal.NetherPortals;

/** O papel de {@link Portal} acrescentado ao {@link BlockPortal}. */
public interface NetherPortalExt extends Portal {

    @Override
    default DimensionTransition getPortalDestination(WorldServer level, Entity entity, BlockPos pos) {
        return NetherPortals.destination(level, entity, pos, (BlockPortal) this);
    }
}

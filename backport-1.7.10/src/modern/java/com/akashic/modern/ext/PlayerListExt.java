package com.akashic.modern.ext;

import java.util.List;
import java.util.UUID;

import javax.annotation.Nullable;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.management.ServerConfigurationManager;

/** Métodos do jogo moderno acrescentados a {@link ServerConfigurationManager}. */
public interface PlayerListExt {

    @SuppressWarnings("unchecked")
    default List<EntityPlayerMP> getPlayers() {
        return ((ServerConfigurationManager) this).playerEntityList;
    }

    /** @return {@code null} se ele não está no servidor */
    @Nullable
    default EntityPlayerMP getPlayer(UUID id) {
        for (EntityPlayerMP player : getPlayers()) if (player.getUUID()
            .equals(id)) return player;
        return null;
    }
}

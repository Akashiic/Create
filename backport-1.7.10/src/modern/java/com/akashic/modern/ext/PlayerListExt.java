package com.akashic.modern.ext;

import java.util.List;
import java.util.UUID;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.management.ServerConfigurationManager;

/** Métodos modernos da lista de jogadores do servidor. */
public interface PlayerListExt {

    @SuppressWarnings("unchecked")
    default List<EntityPlayerMP> getPlayers() {
        return ((ServerConfigurationManager) this).playerEntityList;
    }

    /** @return o jogador, ou {@code null} se não está conectado */
    default EntityPlayerMP getPlayer(UUID id) {
        for (EntityPlayerMP player : getPlayers()) if (player.getUniqueID()
            .equals(id)) return player;
        return null;
    }
}

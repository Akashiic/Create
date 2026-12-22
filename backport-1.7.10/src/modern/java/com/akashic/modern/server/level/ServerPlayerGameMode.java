package com.akashic.modern.server.level;

import net.minecraft.entity.player.EntityPlayerMP;

import com.akashic.modern.world.level.GameType;

/** Vista do modo de jogo de um jogador no servidor. */
public final class ServerPlayerGameMode {

    private final EntityPlayerMP player;

    public ServerPlayerGameMode(EntityPlayerMP player) {
        this.player = player;
    }

    public GameType getGameModeForPlayer() {
        return GameType.of(player.theItemInWorldManager.getGameType());
    }

    public boolean isCreative() {
        return getGameModeForPlayer() == GameType.CREATIVE;
    }

    public boolean isSurvival() {
        GameType type = getGameModeForPlayer();
        return type == GameType.SURVIVAL || type == GameType.ADVENTURE;
    }
}

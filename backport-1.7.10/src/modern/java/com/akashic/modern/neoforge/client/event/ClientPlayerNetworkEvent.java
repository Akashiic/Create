package com.akashic.modern.neoforge.client.event;

import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.network.NetworkManager;

import org.jetbrains.annotations.Nullable;

import com.akashic.modern.neoforged.bus.api.Event;

/** O jogador deste cliente entrou em um servidor ou saiu dele. O mundo local também conta como servidor. */
public abstract class ClientPlayerNetworkEvent extends Event {

    @Nullable
    private final PlayerControllerMP multiPlayerGameMode;
    @Nullable
    private final EntityClientPlayerMP player;
    @Nullable
    private final NetworkManager connection;

    protected ClientPlayerNetworkEvent(@Nullable PlayerControllerMP multiPlayerGameMode,
        @Nullable EntityClientPlayerMP player, @Nullable NetworkManager connection) {
        this.multiPlayerGameMode = multiPlayerGameMode;
        this.player = player;
        this.connection = connection;
    }

    @Nullable
    public PlayerControllerMP getMultiPlayerGameMode() {
        return multiPlayerGameMode;
    }

    @Nullable
    public EntityClientPlayerMP getPlayer() {
        return player;
    }

    @Nullable
    public NetworkManager getConnection() {
        return connection;
    }

    /** O mundo e o jogador acabaram de existir. */
    public static class LoggingIn extends ClientPlayerNetworkEvent {

        public LoggingIn(PlayerControllerMP multiPlayerGameMode, EntityClientPlayerMP player,
            NetworkManager connection) {
            super(multiPlayerGameMode, player, connection);
        }
    }

    /** O mundo e o jogador ainda existem, mas por pouco tempo. */
    public static class LoggingOut extends ClientPlayerNetworkEvent {

        public LoggingOut(@Nullable PlayerControllerMP multiPlayerGameMode, @Nullable EntityClientPlayerMP player,
            @Nullable NetworkManager connection) {
            super(multiPlayerGameMode, player, connection);
        }
    }
}

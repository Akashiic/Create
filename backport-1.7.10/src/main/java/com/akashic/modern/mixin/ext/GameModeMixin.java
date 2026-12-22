package com.akashic.modern.mixin.ext;

import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.world.WorldSettings;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.akashic.modern.ext.GameModeExt;
import com.akashic.modern.world.level.GameType;

/** Acrescenta {@link GameModeExt} à classe do jogo. */
@Mixin(PlayerControllerMP.class)
public abstract class GameModeMixin implements GameModeExt {

    @Shadow
    private WorldSettings.GameType currentGameType;

    @Override
    public GameType getPlayerMode() {
        return GameType.of(currentGameType);
    }
}

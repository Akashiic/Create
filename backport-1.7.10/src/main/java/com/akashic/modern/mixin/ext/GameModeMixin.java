package com.akashic.modern.mixin.ext;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.akashic.modern.world.entity.PlayerRange;
import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.client.Minecraft;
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

    /** A mira vai até onde o atributo do alcance deixa. O servidor o manda para o cliente. */
    @ModifyReturnValue(method = "getBlockReachDistance", at = @At("RETURN"))
    private float create$range(float normal) {
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        return player == null ? normal : normal + (float) PlayerRange.extra(player);
    }
}

package com.akashic.modern.mixin.neostates;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.management.PlayerManager;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;

/**
 * A NeoStates conta a mudança da água só a quem está a menos de 192 blocos dela, contando a altura. Quem voa alto ou
 * enxerga mais de 12 chunks tem o chunk carregado e ficaria vendo a água antiga. Aqui vai a todos que têm o chunk, como o
 * jogo faz com os blocos. Se a NeoStates mudar esse envio, isto deixa de valer sozinho.
 */
@Pseudo
@Mixin(targets = "com.akashic.neostates.net.WaterNet", remap = false)
public abstract class WaterRangeMixin {

    @Redirect(
        method = "sendBlock",
        require = 0,
        at = @At(
            value = "INVOKE",
            target = "Lcpw/mods/fml/common/network/simpleimpl/SimpleNetworkWrapper;sendToAllAround(Lcpw/mods/fml/common/network/simpleimpl/IMessage;Lcpw/mods/fml/common/network/NetworkRegistry$TargetPoint;)V"))
    private static void create$sendToWatchers(SimpleNetworkWrapper channel, IMessage message, TargetPoint point) {
        WorldServer world = DimensionManager.getWorld(point.dimension);
        if (world == null) return;
        PlayerManager chunks = world.getPlayerManager();
        int chunkX = (int) Math.floor(point.x) >> 4, chunkZ = (int) Math.floor(point.z) >> 4;
        for (Object each : world.playerEntities) if (each instanceof EntityPlayerMP player
            && chunks.isPlayerWatchingChunk(player, chunkX, chunkZ)) channel.sendTo(message, player);
    }
}

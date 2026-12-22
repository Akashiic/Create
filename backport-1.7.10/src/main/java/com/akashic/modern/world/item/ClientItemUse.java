package com.akashic.modern.world.item;

import net.minecraft.client.Minecraft;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.item.context.UseOnContext;

/** Só para o cliente: conta ao servidor um uso de item resolvido antes de o jogo mandar o pacote dele. */
final class ClientItemUse {

    private ClientItemUse() {}

    static void send(UseOnContext context) {
        BlockPos pos = context.getClickedPos();
        Minecraft.getMinecraft()
            .getNetHandler()
            .addToSendQueue(
                new C08PacketPlayerBlockPlacement(
                    pos.getX(),
                    pos.getY(),
                    pos.getZ(),
                    context.getClickedFace()
                        .get3DDataValue(),
                    ItemStacks.unwrap(context.getItemInHand()),
                    (float) (context.getClickLocation().x - pos.getX()),
                    (float) (context.getClickLocation().y - pos.getY()),
                    (float) (context.getClickLocation().z - pos.getZ())));
    }
}

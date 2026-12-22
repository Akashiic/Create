package com.akashic.modern.neoforge.internal;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.neoforge.common.CommonHooks;
import com.akashic.modern.neoforge.network.event.RegisterPayloadHandlersEvent;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.network.protocol.common.custom.CustomPacketPayload;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.item.Hands;
import com.akashic.modern.world.phys.Vec3;

/**
 * Primeira metade do clique direito numa entidade, a que diz o ponto em que ele acertou. O 1.7.10 só tem a segunda, sem o
 * ponto, então esta usa um pacote próprio, mandado antes do pacote do jogo.
 */
public final class EntityClicks {

    /** @param point a partir da posição da entidade */
    record InteractAtPayload(int entity, Vec3 point) implements CustomPacketPayload {

        static final Type<InteractAtPayload> TYPE = new Type<>(new ResourceLocation("create_layer", "interact_at"));
        static final StreamCodec<RegistryFriendlyByteBuf, InteractAtPayload> CODEC = StreamCodec
            .of((buffer, payload) -> {
                buffer.writeVarInt(payload.entity);
                buffer.writeFloat((float) payload.point.x);
                buffer.writeFloat((float) payload.point.y);
                buffer.writeFloat((float) payload.point.z);
            }, buffer -> new InteractAtPayload(
                buffer.readVarInt(),
                new Vec3(buffer.readFloat(), buffer.readFloat(), buffer.readFloat())));

        @Override
        public Type<InteractAtPayload> type() {
            return TYPE;
        }
    }

    private EntityClicks() {}

    static void registerPayload(RegisterPayloadHandlersEvent event) {
        event.registrar("1")
            .playToServer(
                InteractAtPayload.TYPE,
                InteractAtPayload.CODEC,
                (payload, context) -> clicked((EntityPlayerMP) context.player(), payload));
    }

    /** Com o mesmo alcance que o 1.7.10 exige no pacote dele. */
    private static void clicked(EntityPlayerMP player, InteractAtPayload payload) {
        Entity target = player.worldObj.getEntityByID(payload.entity);
        player.func_143004_u();
        if (target == null) return;
        double reach = player.canEntityBeSeen(target) ? 36 : 9;
        if (player.getDistanceSqToEntity(target) >= reach) return;
        interactAt(player, target, payload.point);
    }

    /** Pergunta aos ouvintes e depois à entidade, e balança o braço se for o caso. */
    static InteractionResult interactAt(EntityPlayer player, Entity target, Vec3 point) {
        InteractionHand hand = Hands.acting(player);
        InteractionResult result = CommonHooks.onInteractEntityAt(player, target, point, hand);
        if (result == null) result = target.interactAt(player, point, hand);
        if (result.shouldSwing()) player.swing(hand, !player.worldObj.isRemote);
        return result;
    }
}

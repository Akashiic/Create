package com.akashic.modern.neoforge.event.entity.player;

import java.util.Objects;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.jetbrains.annotations.Nullable;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.neoforge.common.util.TriState;
import com.akashic.modern.neoforged.bus.api.ICancellableEvent;
import com.akashic.modern.neoforged.fml.LogicalSide;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.Vec3;

/** O jogador clicou em alguma coisa, ou em nada. */
public abstract class PlayerInteractEvent extends PlayerEvent {

    private final InteractionHand hand;
    private final BlockPos pos;
    @Nullable
    private final Direction face;

    protected PlayerInteractEvent(EntityPlayer player, InteractionHand hand, BlockPos pos, @Nullable Direction face) {
        super(Objects.requireNonNull(player));
        this.hand = Objects.requireNonNull(hand);
        this.pos = Objects.requireNonNull(pos);
        this.face = face;
    }

    public InteractionHand getHand() {
        return hand;
    }

    public ItemStack getItemStack() {
        return getEntity().getItemInHand(hand);
    }

    /** Bloco ou entidade em que ele clicou; se em nada, o lugar do jogador. */
    public BlockPos getPos() {
        return pos;
    }

    @Nullable
    public Direction getFace() {
        return face;
    }

    public World getLevel() {
        return getEntity().level();
    }

    public LogicalSide getSide() {
        return getLevel().isRemote ? LogicalSide.CLIENT : LogicalSide.SERVER;
    }

    /** O clique cujo resultado, quando cancelado, é o que o evento disser. */
    private abstract static class WithResult extends PlayerInteractEvent implements ICancellableEvent {

        private InteractionResult cancellationResult = InteractionResult.PASS;

        WithResult(EntityPlayer player, InteractionHand hand, BlockPos pos, @Nullable Direction face) {
            super(player, hand, pos, face);
        }

        public InteractionResult getCancellationResult() {
            return cancellationResult;
        }

        public void setCancellationResult(InteractionResult result) {
            cancellationResult = result;
        }
    }

    /**
     * Clique direito numa entidade, com o ponto exato em que acertou. Vem antes do {@link EntityInteract}, que só dispara
     * se este não resolver o clique.
     */
    public static class EntityInteractSpecific extends WithResult {

        private final Vec3 localPos;
        private final Entity target;

        public EntityInteractSpecific(EntityPlayer player, InteractionHand hand, Entity target, Vec3 localPos) {
            super(player, hand, target.blockPosition(), null);
            this.localPos = localPos;
            this.target = target;
        }

        /** Ponto do clique a partir da posição da entidade. */
        public Vec3 getLocalPos() {
            return localPos;
        }

        public Entity getTarget() {
            return target;
        }
    }

    /** Clique direito numa entidade. */
    public static class EntityInteract extends WithResult {

        private final Entity target;

        public EntityInteract(EntityPlayer player, InteractionHand hand, Entity target) {
            super(player, hand, target.blockPosition(), null);
            this.target = target;
        }

        public Entity getTarget() {
            return target;
        }
    }

    /** Clique direito num bloco. Dá para proibir ou obrigar, em separado, o uso do bloco e o do item. */
    public static class RightClickBlock extends WithResult {

        private TriState useBlock = TriState.DEFAULT;
        private TriState useItem = TriState.DEFAULT;
        private final BlockHitResult hitVec;

        public RightClickBlock(EntityPlayer player, InteractionHand hand, BlockPos pos, BlockHitResult hitVec) {
            super(player, hand, pos, hitVec.getDirection());
            this.hitVec = hitVec;
        }

        /** {@code TRUE} usa o bloco mesmo com o jogador agachado. */
        public TriState getUseBlock() {
            return useBlock;
        }

        public TriState getUseItem() {
            return useItem;
        }

        public BlockHitResult getHitVec() {
            return hitVec;
        }

        public void setUseBlock(TriState triggerBlock) {
            useBlock = triggerBlock;
        }

        public void setUseItem(TriState triggerItem) {
            useItem = triggerItem;
        }

        @Override
        public void setCanceled(boolean canceled) {
            super.setCanceled(canceled);
            if (canceled) {
                useBlock = TriState.FALSE;
                useItem = TriState.FALSE;
            }
        }
    }

    /** O item da mão vai ser usado no ar, ou depois de o bloco não querer nada. */
    public static class RightClickItem extends WithResult {

        public RightClickItem(EntityPlayer player, InteractionHand hand) {
            super(player, hand, player.blockPosition(), null);
        }
    }

    /** Clique direito em nada, de mão vazia. Só no cliente: o servidor não fica sabendo. */
    public static class RightClickEmpty extends PlayerInteractEvent {

        public RightClickEmpty(EntityPlayer player, InteractionHand hand) {
            super(player, hand, player.blockPosition(), null);
        }
    }

    /** Cada etapa de quebrar um bloco. */
    public static class LeftClickBlock extends PlayerInteractEvent implements ICancellableEvent {

        public enum Action {
            /** Começou a bater. Dispara nos dois lados. */
            START,
            /** Terminou de quebrar. Só no servidor. */
            STOP,
            /** Desistiu. Só no servidor. */
            ABORT,
            /** Continua segurando o botão. Só no cliente. */
            CLIENT_HOLD
        }

        private TriState useBlock = TriState.DEFAULT;
        private TriState useItem = TriState.DEFAULT;
        private final Action action;

        public LeftClickBlock(EntityPlayer player, BlockPos pos, Direction face, Action action) {
            super(player, InteractionHand.MAIN_HAND, pos, face);
            this.action = action;
        }

        /** Se o bloco reage à batida. */
        public TriState getUseBlock() {
            return useBlock;
        }

        /** Se o item bate no bloco. */
        public TriState getUseItem() {
            return useItem;
        }

        public Action getAction() {
            return action;
        }

        public void setUseBlock(TriState triggerBlock) {
            useBlock = triggerBlock;
        }

        public void setUseItem(TriState triggerItem) {
            useItem = triggerItem;
        }

        @Override
        public void setCanceled(boolean canceled) {
            ICancellableEvent.super.setCanceled(canceled);
            if (canceled) {
                useBlock = TriState.FALSE;
                useItem = TriState.FALSE;
            }
        }
    }

    /** Clique esquerdo em nada. Só no cliente: o servidor não fica sabendo. */
    public static class LeftClickEmpty extends PlayerInteractEvent {

        public LeftClickEmpty(EntityPlayer player) {
            super(player, InteractionHand.MAIN_HAND, player.blockPosition(), null);
        }
    }
}

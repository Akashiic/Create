package com.akashic.modern.neoforge.internal;

import net.minecraft.entity.player.EntityPlayer;

import org.jetbrains.annotations.Nullable;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.neoforge.common.util.TriState;
import com.akashic.modern.neoforge.event.entity.player.PlayerInteractEvent;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.item.Hands;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.Vec3;

import cpw.mods.fml.common.eventhandler.Event.Result;

/**
 * Cliques. O evento do Forge 1.7.10 não diz onde o clique acertou nem em que o cancelamento deve resultar, então os
 * mixins que cercam o disparo abrem um {@link Click} antes e leem dele o resultado depois.
 */
public final class Clicks {

    /** Um clique e o que os ouvintes do port decidiram sobre ele. O que outro mod decidiu fica só no evento do Forge. */
    public static final class Click {

        private final InteractionHand hand;
        @Nullable
        private final BlockHitResult hit;
        private boolean canceled;
        private InteractionResult result = InteractionResult.PASS;
        private TriState useBlock = TriState.DEFAULT;
        private TriState useItem = TriState.DEFAULT;

        private Click(InteractionHand hand, @Nullable BlockHitResult hit) {
            this.hand = hand;
            this.hit = hit;
        }

        public InteractionHand getHand() {
            return hand;
        }

        /** Se foi o port que cancelou. Cancelado por outro mod, o 1.7.10 faz o que sempre fez. */
        public boolean isCanceled() {
            return canceled;
        }

        /** Resultado do clique cancelado pelo port. */
        public InteractionResult getResult() {
            return result;
        }

        public boolean forcesBlock() {
            return useBlock.isTrue();
        }

        public boolean deniesBlock() {
            return useBlock.isFalse();
        }

        public boolean deniesItem() {
            return useItem.isFalse();
        }
    }

    private static final ThreadLocal<Click> NEXT = new ThreadLocal<>();

    private Clicks() {}

    /** O próximo clique que esta linha de execução disparar é este. */
    public static Click begin(InteractionHand hand, @Nullable BlockHitResult hit) {
        Click click = new Click(hand, hit);
        NEXT.set(click);
        return click;
    }

    /** Chame em um {@code finally}, para o caso de o evento não ter chegado a ser disparado. */
    public static void end() {
        NEXT.remove();
    }

    private static Click take(EntityPlayer player, @Nullable BlockPos pos) {
        Click click = NEXT.get();
        if (click != null) {
            NEXT.remove();
            return click;
        }
        return new Click(
            Hands.acting(player),
            pos != null && player.worldObj.isRemote ? ClientClicks.aimedAt(pos) : null);
    }

    /** Lado do bloco em que o clique acertou. O 1.7.10 usa outros números quando não sabe. */
    public static Direction face(int side) {
        return side >= 0 && side < 6 ? Direction.from3DDataValue(side) : Direction.DOWN;
    }

    /** Sem saber o ponto exato, vale o meio do lado clicado. */
    private static BlockHitResult center(BlockPos pos, Direction face) {
        Vec3 middle = new Vec3(
            pos.getX() + 0.5 + face.getStepX() * 0.5,
            pos.getY() + 0.5 + face.getStepY() * 0.5,
            pos.getZ() + 0.5 + face.getStepZ() * 0.5);
        return new BlockHitResult(middle, face, pos, false);
    }

    static LegacyEvents.Pair<?, ?> incoming(net.minecraftforge.event.entity.player.PlayerInteractEvent legacy) {
        EntityPlayer player = legacy.entityPlayer;
        if (player == null) return null;
        if (player.worldObj.isRemote && ClientClicks.isOver(player)) {
            legacy.setCanceled(true);
            return null;
        }
        BlockPos pos = new BlockPos(legacy.x, legacy.y, legacy.z);
        Click click = take(
            player,
            legacy.action == net.minecraftforge.event.entity.player.PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK ? pos
                : null);
        Direction face = face(legacy.face);
        return switch (legacy.action) {
            case RIGHT_CLICK_BLOCK -> new RightBlockPair(
                legacy,
                new PlayerInteractEvent.RightClickBlock(
                    player,
                    click.hand,
                    pos,
                    click.hit == null ? center(pos, face) : click.hit),
                click);
            case LEFT_CLICK_BLOCK -> new LeftBlockPair(
                legacy,
                new PlayerInteractEvent.LeftClickBlock(
                    player,
                    pos,
                    face,
                    PlayerInteractEvent.LeftClickBlock.Action.START),
                click);
            case RIGHT_CLICK_AIR -> {
                if (!player.getItemInHand(click.hand)
                    .isEmpty()) yield new RightItemPair(
                        legacy,
                        new PlayerInteractEvent.RightClickItem(player, click.hand),
                        click);
                // De mão vazia o jogo moderno não avisa o servidor, e no cliente dispara outro evento.
                if (player.worldObj.isRemote) ClientClicks.emptyHand(player, click.hand);
                yield null;
            }
        };
    }

    static LegacyEvents.Pair<?, ?> outgoing(PlayerInteractEvent.RightClickBlock modern) {
        return new RightBlockPair(
            legacy(modern, net.minecraftforge.event.entity.player.PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK),
            modern,
            new Click(modern.getHand(), modern.getHitVec()));
    }

    /** No cliente e nas outras etapas o Forge 1.7.10 não avisa ninguém, e avisar agora confundiria os outros mods. */
    static LegacyEvents.Pair<?, ?> outgoing(PlayerInteractEvent.LeftClickBlock modern) {
        if (modern.getLevel().isRemote || modern.getAction() != PlayerInteractEvent.LeftClickBlock.Action.START)
            return null;
        return new LeftBlockPair(
            legacy(modern, net.minecraftforge.event.entity.player.PlayerInteractEvent.Action.LEFT_CLICK_BLOCK),
            modern,
            new Click(modern.getHand(), null));
    }

    static LegacyEvents.Pair<?, ?> outgoing(PlayerInteractEvent.RightClickItem modern) {
        var legacy = new net.minecraftforge.event.entity.player.PlayerInteractEvent(
            modern.getEntity(),
            net.minecraftforge.event.entity.player.PlayerInteractEvent.Action.RIGHT_CLICK_AIR,
            0,
            0,
            0,
            -1,
            modern.getLevel());
        return new RightItemPair(legacy, modern, new Click(modern.getHand(), null));
    }

    private static net.minecraftforge.event.entity.player.PlayerInteractEvent legacy(PlayerInteractEvent modern,
        net.minecraftforge.event.entity.player.PlayerInteractEvent.Action action) {
        BlockPos pos = modern.getPos();
        return new net.minecraftforge.event.entity.player.PlayerInteractEvent(
            modern.getEntity(),
            action,
            pos.getX(),
            pos.getY(),
            pos.getZ(),
            modern.getFace()
                .get3DDataValue(),
            modern.getLevel());
    }

    static LegacyEvents.Pair<?, ?> incoming(net.minecraftforge.event.entity.player.EntityInteractEvent legacy) {
        EntityPlayer player = legacy.entityPlayer;
        if (player == null) return null;
        if (player.worldObj.isRemote && ClientClicks.isOver(player)) {
            legacy.setCanceled(true);
            return null;
        }
        Click click = take(player, null);
        return new Pair<>(
            legacy,
            new PlayerInteractEvent.EntityInteract(player, click.hand, legacy.target),
            click);
    }

    static LegacyEvents.Pair<?, ?> outgoing(PlayerInteractEvent.EntityInteract modern) {
        return new Pair<>(
            new net.minecraftforge.event.entity.player.EntityInteractEvent(modern.getEntity(), modern.getTarget()),
            modern,
            new Click(modern.getHand(), null));
    }

    /** Anota no clique quem cancelou. */
    private static class Pair<L extends cpw.mods.fml.common.eventhandler.Event, M extends PlayerInteractEvent>
        extends LegacyEvents.Pair<L, M> {

        final Click click;
        private boolean canceledBefore;

        Pair(L legacy, M modern, Click click) {
            super(legacy, modern);
            this.click = click;
        }

        @Override
        void push() {
            canceledBefore = legacy.isCanceled();
        }

        @Override
        void pull() {
            if (!legacy.isCanceled()) click.canceled = false;
            else if (!canceledBefore) click.canceled = true;
            click.result = result();
        }

        private InteractionResult result() {
            PlayerInteractEvent event = modern;
            if (event instanceof PlayerInteractEvent.RightClickBlock e) return e.getCancellationResult();
            if (event instanceof PlayerInteractEvent.RightClickItem e) return e.getCancellationResult();
            if (event instanceof PlayerInteractEvent.EntityInteract e) return e.getCancellationResult();
            return InteractionResult.PASS;
        }
    }

    /** Copia também as permissões de usar o bloco e o item. */
    private abstract static class BlockPair<M extends PlayerInteractEvent>
        extends Pair<net.minecraftforge.event.entity.player.PlayerInteractEvent, M> {

        private TriState blockBefore = TriState.DEFAULT;
        private TriState itemBefore = TriState.DEFAULT;

        BlockPair(net.minecraftforge.event.entity.player.PlayerInteractEvent legacy, M modern, Click click) {
            super(legacy, modern, click);
        }

        abstract TriState useBlock();

        abstract TriState useItem();

        abstract void set(TriState block, TriState item);

        @Override
        void push() {
            super.push();
            TriState block = of(legacy.useBlock);
            TriState item = of(legacy.useItem);
            // Se mudou desde a última vez, foi outro mod, e a decisão do port deixou de valer.
            if (block != blockBefore) click.useBlock = TriState.DEFAULT;
            if (item != itemBefore) click.useItem = TriState.DEFAULT;
            blockBefore = block;
            itemBefore = item;
            set(block, item);
        }

        @Override
        void pull() {
            super.pull();
            if (useBlock() != blockBefore) click.useBlock = blockBefore = useBlock();
            if (useItem() != itemBefore) click.useItem = itemBefore = useItem();
            legacy.useBlock = of(blockBefore);
            legacy.useItem = of(itemBefore);
        }

        private static TriState of(Result result) {
            return switch (result) {
                case DENY -> TriState.FALSE;
                case DEFAULT -> TriState.DEFAULT;
                case ALLOW -> TriState.TRUE;
            };
        }

        private static Result of(TriState state) {
            return switch (state) {
                case FALSE -> Result.DENY;
                case DEFAULT -> Result.DEFAULT;
                case TRUE -> Result.ALLOW;
            };
        }
    }

    private static final class RightBlockPair extends BlockPair<PlayerInteractEvent.RightClickBlock> {

        RightBlockPair(net.minecraftforge.event.entity.player.PlayerInteractEvent legacy,
            PlayerInteractEvent.RightClickBlock modern, Click click) {
            super(legacy, modern, click);
        }

        @Override
        TriState useBlock() {
            return modern.getUseBlock();
        }

        @Override
        TriState useItem() {
            return modern.getUseItem();
        }

        @Override
        void set(TriState block, TriState item) {
            modern.setUseBlock(block);
            modern.setUseItem(item);
        }

        /** No servidor 1.7.10, proibir o bloco também impede o item de ser usado, a não ser que ele seja permitido. */
        @Override
        void finish() {
            if (click.deniesBlock() && legacy.useItem == Result.DEFAULT) legacy.useItem = Result.ALLOW;
            if (legacy.world.isRemote) ClientClicks.blockAnswered(legacy, click);
        }
    }

    private static final class RightItemPair
        extends Pair<net.minecraftforge.event.entity.player.PlayerInteractEvent, PlayerInteractEvent.RightClickItem> {

        RightItemPair(net.minecraftforge.event.entity.player.PlayerInteractEvent legacy,
            PlayerInteractEvent.RightClickItem modern, Click click) {
            super(legacy, modern, click);
        }

        @Override
        void finish() {
            if (!click.canceled) return;
            EntityPlayer player = modern.getEntity();
            if (player.worldObj.isRemote) ClientClicks.itemCanceled(click);
            else if (click.result.shouldSwing()) player.swing(click.hand, true);
        }
    }

    private static final class LeftBlockPair extends BlockPair<PlayerInteractEvent.LeftClickBlock> {

        LeftBlockPair(net.minecraftforge.event.entity.player.PlayerInteractEvent legacy,
            PlayerInteractEvent.LeftClickBlock modern, Click click) {
            super(legacy, modern, click);
        }

        @Override
        TriState useBlock() {
            return modern.getUseBlock();
        }

        @Override
        TriState useItem() {
            return modern.getUseItem();
        }

        @Override
        void set(TriState block, TriState item) {
            modern.setUseBlock(block);
            modern.setUseItem(item);
        }
    }
}

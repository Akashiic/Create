package com.akashic.modern.neoforge.common;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.AttackEntityEvent;

import org.jetbrains.annotations.Nullable;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.neoforge.event.entity.player.PlayerInteractEvent;
import com.akashic.modern.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock;
import com.akashic.modern.neoforge.event.level.BlockEvent;
import com.akashic.modern.network.protocol.game.ServerboundPlayerActionPacket;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.level.GameType;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.Vec3;

/** Perguntas que o jogo faz aos mods, para quem imita uma ação de jogador. */
public final class CommonHooks {

    private static final ThreadLocal<EntityPlayer> CRAFTING_PLAYER = new ThreadLocal<>();

    private CommonHooks() {}

    /** @return {@code false} se alguém impediu o golpe */
    public static boolean onPlayerAttackTarget(EntityPlayer player, Entity target) {
        if (MinecraftForge.EVENT_BUS.post(new AttackEntityEvent(player, target))) return false;
        ItemStack held = player.getCurrentEquippedItem();
        return held == null || !held.getItem()
            .onLeftClickEntity(held, player, target);
    }

    /**
     * @param point a partir da posição da entidade
     * @return o resultado, se alguém cancelou; {@code null} se é para seguir em frente
     */
    @Nullable
    public static InteractionResult onInteractEntityAt(EntityPlayer player, Entity entity, Vec3 point,
        InteractionHand hand) {
        var event = NeoForge.EVENT_BUS
            .post(new PlayerInteractEvent.EntityInteractSpecific(player, hand, entity, point));
        return event.isCanceled() ? event.getCancellationResult() : null;
    }

    /** @return o resultado, se alguém cancelou; {@code null} se é para seguir em frente */
    @Nullable
    public static InteractionResult onInteractEntity(EntityPlayer player, Entity entity, InteractionHand hand) {
        var event = NeoForge.EVENT_BUS.post(new PlayerInteractEvent.EntityInteract(player, hand, entity));
        return event.isCanceled() ? event.getCancellationResult() : null;
    }

    /** @return o resultado, se alguém cancelou; {@code null} se é para seguir em frente */
    @Nullable
    public static InteractionResult onItemRightClick(EntityPlayer player, InteractionHand hand) {
        var event = NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickItem(player, hand));
        return event.isCanceled() ? event.getCancellationResult() : null;
    }

    public static LeftClickBlock onLeftClickBlock(EntityPlayer player, BlockPos pos, Direction face,
        ServerboundPlayerActionPacket.Action action) {
        return NeoForge.EVENT_BUS.post(new LeftClickBlock(player, pos, face, switch (action) {
            case STOP_DESTROY_BLOCK -> LeftClickBlock.Action.STOP;
            case ABORT_DESTROY_BLOCK -> LeftClickBlock.Action.ABORT;
            default -> LeftClickBlock.Action.START;
        }));
    }

    /** O jogador continua segurando o botão de quebrar. Só no cliente. */
    public static LeftClickBlock onClientMineHold(EntityPlayer player, BlockPos pos, Direction face) {
        return NeoForge.EVENT_BUS.post(new LeftClickBlock(player, pos, face, LeftClickBlock.Action.CLIENT_HOLD));
    }

    public static PlayerInteractEvent.RightClickBlock onRightClickBlock(EntityPlayer player, InteractionHand hand,
        BlockPos pos, BlockHitResult hitVec) {
        return NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(player, hand, pos, hitVec));
    }

    /** Pergunta se o jogador pode quebrar este bloco, e se não puder, mostra a ele que o bloco continua lá. */
    public static BlockEvent.BreakEvent fireBlockBreak(World level, GameType gameType, EntityPlayerMP player,
        BlockPos pos, BlockState state) {
        var asked = ForgeHooks
            .onBlockBreakEvent(level, legacy(gameType), player, pos.getX(), pos.getY(), pos.getZ());
        BlockEvent.BreakEvent event = new BlockEvent.BreakEvent(level, pos, state, player);
        event.setCanceled(asked.isCanceled());
        return event;
    }

    /** Os números dos modos são os mesmos nas duas versões. */
    private static WorldSettings.GameType legacy(GameType type) {
        return WorldSettings.GameType.getByID(type.ordinal());
    }

    /** Quem está fabricando agora, para os itens que só se gastam na mão de um jogador. */
    public static void setCraftingPlayer(@Nullable EntityPlayer player) {
        if (player == null) CRAFTING_PLAYER.remove();
        else CRAFTING_PLAYER.set(player);
    }

    @Nullable
    public static EntityPlayer getCraftingPlayer() {
        return CRAFTING_PLAYER.get();
    }
}

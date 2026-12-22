package com.akashic.modern.neoforge.internal;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import org.jetbrains.annotations.Nullable;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.neoforge.client.ClientHooks;
import com.akashic.modern.neoforge.client.event.InputEvent.InteractionKeyMappingTriggered;
import com.akashic.modern.neoforge.network.PacketDistributor;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.item.Hands;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.Vec3;

/**
 * Cliques do jogador deste cliente. O jogo moderno pergunta primeiro se o clique pode acontecer, avisa o servidor mesmo
 * quando um ouvinte o resolve, e para assim que algo o consome. O 1.7.10, e o Backhand no lugar dele, não fazem nada
 * disso, então este objeto acompanha o clique do começo ao fim. Só a linha de execução do cliente passa por aqui.
 */
public final class ClientClicks {

    private static boolean active;
    private static boolean over;
    private static boolean offhandAsked;
    @Nullable
    private static Clicks.Click block;

    private ClientClicks() {}

    /** O botão de usar foi apertado. @return se o jogo deve seguir com o clique */
    public static boolean beginUse() {
        endUse();
        active = asks(1, Minecraft.getMinecraft().gameSettings.keyBindUseItem, InteractionHand.MAIN_HAND);
        return active;
    }

    public static void endUse() {
        active = over = offhandAsked = false;
        block = null;
    }

    /** O botão de atacar foi apertado ou continua apertado. */
    public static InteractionKeyMappingTriggered askToAttack() {
        return ClientHooks
            .onClickInput(0, Minecraft.getMinecraft().gameSettings.keyBindAttack, InteractionHand.MAIN_HAND);
    }

    /** O botão de escolher o bloco foi apertado. @return se o jogo deve escolher */
    public static boolean askToPick() {
        MovingObjectPosition hit = Minecraft.getMinecraft().objectMouseOver;
        return hit == null || hit.typeOfHit == MovingObjectPosition.MovingObjectType.MISS
            || !ClientHooks
                .onClickInput(2, Minecraft.getMinecraft().gameSettings.keyBindPickBlock, InteractionHand.MAIN_HAND)
                .isCanceled();
    }

    private static boolean asks(int button, KeyBinding key, InteractionHand hand) {
        InteractionKeyMappingTriggered event = ClientHooks.onClickInput(button, key, hand);
        if (!event.isCanceled()) return true;
        if (event.shouldSwingHand()) swing();
        return false;
    }

    private static void swing() {
        Minecraft.getMinecraft().thePlayer.swingItem();
    }

    /** O que os ouvintes responderam sobre o bloco clicado, enquanto o clique durar. */
    @Nullable
    public static Clicks.Click block() {
        return block;
    }

    /** Se algo já resolveu este clique, e o que ainda vier dele deve ser ignorado. */
    public static boolean isOver() {
        return active && over;
    }

    /** Como {@link #isOver()}, e antes pergunta se a segunda mão pode agir, se for a vez dela. */
    public static boolean isOver(EntityPlayer player) {
        if (!active || over) return over;
        if (!offhandAsked && Hands.get()
            .usingOffhand(player)) {
            offhandAsked = true;
            over = !asks(1, Minecraft.getMinecraft().gameSettings.keyBindUseItem, InteractionHand.OFF_HAND);
        }
        return over;
    }

    /**
     * O jogo vai clicar numa entidade. Avisa o servidor do ponto exato e tenta resolver o clique com ele.
     *
     * @return se o clique acabou aqui
     */
    public static boolean entityAt(EntityPlayer player, Entity target) {
        MovingObjectPosition hit = Minecraft.getMinecraft().objectMouseOver;
        Vec3 point = hit != null && hit.entityHit == target && hit.hitVec != null
            ? new Vec3(hit.hitVec.xCoord, hit.hitVec.yCoord, hit.hitVec.zCoord).subtract(target.position())
            : Vec3.ZERO;
        PacketDistributor.sendToServer(new EntityClicks.InteractAtPayload(target.getEntityId(), point));
        return EntityClicks.interactAt(player, target, point)
            .consumesAction();
    }

    /** Onde a mira acertou este bloco, ou {@code null} se ela está em outra coisa. */
    @Nullable
    static BlockHitResult aimedAt(BlockPos pos) {
        MovingObjectPosition hit = Minecraft.getMinecraft().objectMouseOver;
        if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return null;
        BlockHitResult aimed = BlockHitResult.of(hit);
        return aimed.getBlockPos()
            .equals(pos) ? aimed : null;
    }

    static void emptyHand(EntityPlayer player, InteractionHand hand) {
        MovingObjectPosition hit = Minecraft.getMinecraft().objectMouseOver;
        if (active && (hit == null || hit.typeOfHit == MovingObjectPosition.MovingObjectType.MISS))
            ClientHooks.onEmptyClick(player, hand);
    }

    static void blockAnswered(PlayerInteractEvent legacy, Clicks.Click click) {
        if (!active) return;
        block = click;
        if (!click.isCanceled()) return;
        BlockHitResult hit = aimedAt(new BlockPos(legacy.x, legacy.y, legacy.z));
        float x = hit == null ? 0.5F : (float) (hit.getLocation().x - legacy.x);
        float y = hit == null ? 0.5F : (float) (hit.getLocation().y - legacy.y);
        float z = hit == null ? 0.5F : (float) (hit.getLocation().z - legacy.z);
        tellServer(legacy.x, legacy.y, legacy.z, legacy.face, x, y, z);
        if (click.getResult() == InteractionResult.FAIL) over = true;
        else settle(click);
    }

    static void itemCanceled(Clicks.Click click) {
        if (!active) return;
        tellServer(-1, -1, -1, 255, 0, 0, 0);
        settle(click);
        if (over && click.getHand() == InteractionHand.MAIN_HAND) Minecraft.getMinecraft().entityRenderer.itemRenderer
            .resetEquippedProgress2();
    }

    private static void settle(Clicks.Click click) {
        if (click.getResult()
            .shouldSwing()) swing();
        if (click.getResult()
            .consumesAction()) over = true;
    }

    private static void tellServer(int x, int y, int z, int face, float hitX, float hitY, float hitZ) {
        Minecraft mc = Minecraft.getMinecraft();
        ((ClientGameMode) mc.playerController).create$syncHeldItem();
        mc.getNetHandler()
            .addToSendQueue(
                new C08PacketPlayerBlockPlacement(
                    x,
                    y,
                    z,
                    face,
                    mc.thePlayer.inventory.getCurrentItem(),
                    hitX,
                    hitY,
                    hitZ));
    }
}

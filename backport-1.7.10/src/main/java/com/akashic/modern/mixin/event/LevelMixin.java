package com.akashic.modern.mixin.event;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.core.SectionPos;
import com.akashic.modern.neoforge.common.NeoForge;
import com.akashic.modern.neoforge.event.entity.EntityEvent;
import com.akashic.modern.neoforge.event.entity.EntityLeaveLevelEvent;
import com.akashic.modern.neoforge.event.tick.EntityTickEvent;
import com.akashic.modern.neoforge.internal.EntityHooks;
import com.akashic.modern.neoforge.internal.ForgeBridge;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalDoubleRef;
import com.llamalad7.mixinextras.sugar.ref.LocalLongRef;

/** Eventos de entidades que dependem do mundo: tique, entrada, saída, troca de pedaço e quem é visto. */
@Mixin(World.class)
public abstract class LevelMixin {


    /** Quem procura o jogador mais próximo, porque a busca só recebe a posição. */
    @Unique
    private Entity create$looking;

    @WrapOperation(
        method = { "updateEntityWithOptionalForce", "updateEntities" },
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;onUpdate()V"))
    private void create$tick(Entity entity, Operation<Void> original) {
        if (NeoForge.EVENT_BUS.post(new EntityTickEvent.Pre(entity))
            .isCanceled()) return;
        original.call(entity);
        NeoForge.EVENT_BUS.post(new EntityTickEvent.Post(entity));
    }

    @WrapMethod(method = "addLoadedEntities")
    private void create$load(List<Entity> entities, Operation<Void> original) {
        ForgeBridge.beginLoading();
        try {
            original.call(entities);
        } finally {
            ForgeBridge.endLoading();
        }
    }

    @Inject(method = "onEntityRemoved", at = @At("RETURN"))
    private void create$leave(Entity entity, CallbackInfo ci) {
        NeoForge.EVENT_BUS.post(new EntityLeaveLevelEvent(entity, (World) (Object) this));
    }

    @Inject(
        method = "updateEntityWithOptionalForce",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/entity/Entity;addedToChunk:Z",
            opcode = Opcodes.PUTFIELD))
    private void create$rememberSection(Entity entity, boolean tick, CallbackInfo ci,
        @Share("moved") LocalBooleanRef moved, @Share("section") LocalLongRef section) {
        if (!entity.addedToChunk) return;
        moved.set(true);
        section.set(create$section(entity));
    }

    /** Quem saiu para um lugar não carregado também mudou de pedaço, e é assim que um trem descobre que deve parar. */
    @Inject(
        method = "updateEntityWithOptionalForce",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/profiler/Profiler;endSection()V", ordinal = 0))
    private void create$enterSection(Entity entity, boolean tick, CallbackInfo ci,
        @Share("moved") LocalBooleanRef moved, @Share("section") LocalLongRef section) {
        if (!moved.get()) return;
        long now = entity.addedToChunk ? create$section(entity)
            : SectionPos.asLong(
                SectionPos.blockToSectionCoord(entity.posX),
                SectionPos.blockToSectionCoord(entity.posY),
                SectionPos.blockToSectionCoord(entity.posZ));
        // Acima do teto o 1.7.10 refaz a conta a cada tique e chega ao mesmo pedaço.
        if (now != section.get()) NeoForge.EVENT_BUS.post(new EntityEvent.EnteringSection(entity, section.get(), now));
    }

    @Unique
    private static long create$section(Entity entity) {
        return SectionPos.asLong(entity.chunkCoordX, entity.chunkCoordY, entity.chunkCoordZ);
    }

    @WrapMethod(method = "getClosestVulnerablePlayerToEntity")
    private EntityPlayer create$rememberLooking(Entity looking, double range, Operation<EntityPlayer> original) {
        Entity before = create$looking;
        create$looking = looking;
        try {
            return original.call(looking, range);
        } finally {
            create$looking = before;
        }
    }

    /** O zero é o da comparação entre a distância e o alcance, feita depois de o jogo calcular os dois. */
    @ModifyExpressionValue(
        method = "getClosestVulnerablePlayer(DDDD)Lnet/minecraft/entity/player/EntityPlayer;",
        at = @At(value = "CONSTANT", args = "doubleValue=0.0"))
    private double create$changeVisibility(double zero, @Local(argsOnly = true, ordinal = 3) double limit,
        @Local(ordinal = 1) EntityPlayer player, @Local(ordinal = 6) LocalDoubleRef range) {
        if (limit >= 0) range.set(EntityHooks.sightRange(player, create$looking, range.get()));
        return zero;
    }
}

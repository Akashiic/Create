package com.akashic.modern.mixin.event;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.neoforge.common.NeoForge;
import com.akashic.modern.neoforge.event.entity.EntityEvent;
import com.akashic.modern.neoforge.internal.Clicks;
import com.akashic.modern.neoforge.internal.EntityHooks;
import com.akashic.modern.neoforge.internal.PlayerEyes;
import com.akashic.modern.world.entity.EntityDimensions;
import com.akashic.modern.world.entity.PortEntity;
import com.akashic.modern.world.entity.Pose;
import com.akashic.modern.world.item.Hands;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.EventBus;

/** Eventos de tamanho e de descer, que o jogador do 1.7.10 não tem ou faz à sua maneira, e o resultado do clique direito em entidades. */
@Mixin(EntityPlayer.class)
public abstract class PlayerMixin extends EntityLivingBase implements PlayerEyes {

    @Unique
    private static final EntityDimensions create$STANDING = EntityDimensions.scalable(0.6F, 1.8F)
        .withEyeHeight(1.62F);
    @Unique
    private static final EntityDimensions create$SLEEPING = EntityDimensions.fixed(0.2F, 0.2F)
        .withEyeHeight(0.2F);

    @Shadow
    public InventoryPlayer inventory;
    @Shadow(remap = false)
    public float eyeHeight;

    @Unique
    private Pose create$pose;
    /** A armadura de quando o tamanho foi decidido, porque trocar de armadura também o decide de novo. */
    @Unique
    private Item[] create$armor;
    /** Tamanho que alguém deu ao jogador, ou {@code null} se ele tem o comum. */
    @Unique
    private EntityDimensions create$size;
    /** Se o jogador deve crescer assim que couber. */
    @Unique
    private boolean create$cramped;

    private PlayerMixin(World world) {
        super(world);
    }

    @Shadow
    public abstract float getDefaultEyeHeight();

    // Tamanho

    @Inject(method = "<init>", at = @At("RETURN"))
    private void create$firstSize(CallbackInfo ci) {
        create$pose = Pose.STANDING;
        create$armor = new Item[inventory.armorInventory.length];
        create$chooseSize();
    }

    @Inject(method = "onUpdate", at = @At("RETURN"))
    private void create$watchSize(CallbackInfo ci) {
        Pose pose = getPose();
        boolean armorChanged = create$rememberArmor();
        if (pose != create$pose || armorChanged || create$cramped) {
            create$pose = pose;
            create$chooseSize();
        }
        if (create$size != null) create$placeEyes();
    }

    @Unique
    private boolean create$rememberArmor() {
        boolean changed = false;
        for (int i = 0; i < create$armor.length; i++) {
            ItemStack piece = inventory.armorInventory[i];
            Item item = piece == null ? null : piece.getItem();
            changed |= item != create$armor[i];
            create$armor[i] = item;
        }
        return changed;
    }

    @Unique
    private void create$chooseSize() {
        EntityDimensions common = create$pose == Pose.SLEEPING ? create$SLEEPING : create$STANDING;
        EntityDimensions old = create$size == null ? common : create$size;
        EntityDimensions chosen = NeoForge.EVENT_BUS.post(new EntityEvent.Size(this, create$pose, old, common))
            .getNewSize();
        // Se ninguém mexe no tamanho, quem manda nele continua sendo o jogo ou outro mod.
        if (chosen.equals(common) && create$size == null) return;
        create$cramped = chosen.height() > height && !create$fits(chosen);
        if (create$cramped) return;
        setSize(chosen.width(), chosen.height());
        if (chosen.equals(common)) {
            create$size = null;
            eyeHeight = getDefaultEyeHeight();
        } else {
            create$size = chosen;
            create$placeEyes();
        }
    }

    @Unique
    private boolean create$fits(EntityDimensions size) {
        AxisAlignedBB box = boundingBox.copy();
        box.maxY = box.minY + size.height();
        return worldObj.getCollidingBoundingBoxes(this, box.contract(1e-3, 1e-3, 1e-3))
            .isEmpty();
    }

    /**
     * No 1.7.10 a posição do próprio jogador já é a dos olhos dele, abaixada quando ele se agacha, e a dos outros é a
     * dos pés. A conta serve para os dois.
     */
    @Unique
    private void create$placeEyes() {
        eyeHeight = getDefaultEyeHeight() - create$STANDING.eyeHeight() + create$size.eyeHeight() + ySize;
    }

    @Override
    public float port$eyeOffset() {
        return create$size == null ? 0 : eyeHeight - getDefaultEyeHeight();
    }

    // Descer

    /** O jogador desce sem passar por {@code Entity.mountEntity}. Dos veículos do port cuida o mixin de montaria. */
    @Inject(method = "mountEntity", at = @At("HEAD"), cancellable = true)
    private void create$askToDismount(Entity vehicle, CallbackInfo ci) {
        if (vehicle != null || ridingEntity == null || ridingEntity instanceof PortEntity) return;
        if (!EntityHooks.mayRide(this, null)) ci.cancel();
    }

    // Clique direito em entidades

    @WrapOperation(
        method = "interactWith",
        at = @At(
            value = "INVOKE",
            target = "Lcpw/mods/fml/common/eventhandler/EventBus;post(Lcpw/mods/fml/common/eventhandler/Event;)Z",
            remap = false))
    private boolean create$askToInteract(EventBus bus, Event event, Operation<Boolean> original,
        @Share("click") LocalRef<Clicks.Click> click) {
        click.set(Clicks.begin(Hands.acting((EntityPlayer) (Object) this), null));
        try {
            return original.call(bus, event);
        } finally {
            Clicks.end();
        }
    }

    /** O clique que o port cancelou com sucesso impede o item na mão de ser usado em seguida, e balança o braço. */
    @ModifyReturnValue(method = "interactWith", at = @At("RETURN"))
    private boolean create$interactionResult(boolean original, Entity target,
        @Share("click") LocalRef<Clicks.Click> shared) {
        Clicks.Click click = shared.get();
        if (click == null || !click.isCanceled()) return original;
        if (click.getResult()
            .shouldSwing()) ((EntityPlayer) (Object) this).swing(click.getHand(), !worldObj.isRemote);
        return click.getResult()
            .consumesAction();
    }
}

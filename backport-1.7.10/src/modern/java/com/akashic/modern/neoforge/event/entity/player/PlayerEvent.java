package com.akashic.modern.neoforge.event.entity.player;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.akashic.modern.neoforge.event.entity.living.LivingEvent;
import com.akashic.modern.resources.ResourceKey;

/** Acontecimento de um jogador. */
public abstract class PlayerEvent extends LivingEvent {

    private final EntityPlayer player;

    public PlayerEvent(EntityPlayer player) {
        super(player);
        this.player = player;
    }

    @Override
    public EntityPlayer getEntity() {
        return player;
    }

    /** O cliente deste jogador passou a receber os dados de uma entidade. Só no servidor. */
    public static class StartTracking extends PlayerEvent {

        private final Entity target;

        public StartTracking(EntityPlayer player, Entity target) {
            super(player);
            this.target = target;
        }

        public Entity getTarget() {
            return target;
        }
    }

    /** O cliente deste jogador deixou de receber os dados de uma entidade. Só no servidor. */
    public static class StopTracking extends PlayerEvent {

        private final Entity target;

        public StopTracking(EntityPlayer player, Entity target) {
            super(player);
            this.target = target;
        }

        public Entity getTarget() {
            return target;
        }
    }

    /** O jogador renasceu ou voltou do End, e o jogo criou outra entidade para ele. */
    public static class Clone extends PlayerEvent {

        private final EntityPlayer original;
        private final boolean wasDeath;

        public Clone(EntityPlayer player, EntityPlayer original, boolean wasDeath) {
            super(player);
            this.original = original;
            this.wasDeath = wasDeath;
        }

        public EntityPlayer getOriginal() {
            return original;
        }

        /** @return {@code false} se ele só voltou do End */
        public boolean isWasDeath() {
            return wasDeath;
        }
    }

    public static class PlayerLoggedInEvent extends PlayerEvent {

        public PlayerLoggedInEvent(EntityPlayer player) {
            super(player);
        }
    }

    public static class PlayerLoggedOutEvent extends PlayerEvent {

        public PlayerLoggedOutEvent(EntityPlayer player) {
            super(player);
        }
    }

    public static class PlayerRespawnEvent extends PlayerEvent {

        private final boolean endConquered;

        public PlayerRespawnEvent(EntityPlayer player, boolean endConquered) {
            super(player);
            this.endConquered = endConquered;
        }

        /** @return se ele voltou pelo portal do End, sem ter morrido */
        public boolean isEndConquered() {
            return endConquered;
        }
    }

    public static class PlayerChangedDimensionEvent extends PlayerEvent {

        private final ResourceKey<World> from;
        private final ResourceKey<World> to;

        public PlayerChangedDimensionEvent(EntityPlayer player, ResourceKey<World> from, ResourceKey<World> to) {
            super(player);
            this.from = from;
            this.to = to;
        }

        public ResourceKey<World> getFrom() {
            return from;
        }

        public ResourceKey<World> getTo() {
            return to;
        }
    }

    /** O jogador tirou o resultado de uma mesa de trabalho. */
    public static class ItemCraftedEvent extends PlayerEvent {

        private final ItemStack crafting;
        private final IInventory inventory;

        public ItemCraftedEvent(EntityPlayer player, ItemStack crafting, IInventory inventory) {
            super(player);
            this.crafting = crafting;
            this.inventory = inventory;
        }

        public ItemStack getCrafting() {
            return crafting;
        }

        public IInventory getInventory() {
            return inventory;
        }
    }
}

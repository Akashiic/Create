package com.akashic.modern.ext;

import com.akashic.modern.world.item.ItemStacks;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;

/** Métodos do jogo moderno acrescentados a {@link EntityItem}. */
public interface ItemEntityExt extends EntityExt {

    private EntityItem self() {
        return (EntityItem) this;
    }

    default ItemStack getItem() {
        return ItemStacks.wrap(self().getEntityItem());
    }

    default void setItem(ItemStack stack) {
        // O 1.7.10 não aceita uma entidade sem pilha; quem esvazia a pilha está tirando o item do mundo.
        if (stack.isEmpty()) self().setDead();
        else self().setEntityItemStack(stack);
    }

    default void setDefaultPickUpDelay() {
        self().delayBeforeCanPickup = 10;
    }

    default void setPickUpDelay(int ticks) {
        self().delayBeforeCanPickup = ticks;
    }

    default void setNoPickUpDelay() {
        self().delayBeforeCanPickup = 0;
    }

    default boolean hasPickUpDelay() {
        return self().delayBeforeCanPickup > 0;
    }

    default int getAge() {
        return self().age;
    }

    /** Não some com o tempo. */
    default void setUnlimitedLifetime() {
        self().lifespan = Integer.MAX_VALUE;
    }

    default void setExtendedLifetime() {
        self().age = -6000;
    }
}

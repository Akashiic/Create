package com.akashic.modern.ext;

import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.akashic.modern.world.item.ItemStacks;

/** Métodos modernos dos cavalos, que no 1.7.10 são todos da mesma classe. */
public interface HorseExt {

    int SKELETON = 4;

    private EntityHorse horse() {
        return (EntityHorse) this;
    }

    /** Se é um cavalo comum, e não burro, mula, zumbi ou esqueleto. */
    default boolean isPlainHorse() {
        return horse().getHorseType() == 0;
    }

    /** A armadura vestida. O baú do cavalo é privado, então ela sai dos dados salvos. */
    default ItemStack getBodyArmorItem() {
        NBTTagCompound tag = horse().saveWithoutId(new NBTTagCompound());
        return ItemStacks.wrap(ItemStack.loadItemStackFromNBT(tag.getCompoundTag("ArmorItem")));
    }

    /** Prepara os dados salvos de um cavalo para virarem os de um esqueleto novo. */
    static NBTTagCompound asSkeleton(NBTTagCompound tag) {
        tag.setInteger("Type", SKELETON);
        tag.removeTag("UUIDMost");
        tag.removeTag("UUIDLeast");
        // A armadura cai no chão; se ficasse também no esqueleto, seriam duas.
        tag.removeTag("ArmorItem");
        return tag;
    }
}

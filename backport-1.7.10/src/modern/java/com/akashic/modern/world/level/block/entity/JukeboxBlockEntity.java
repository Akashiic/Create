package com.akashic.modern.world.level.block.entity;

import net.minecraft.block.BlockJukebox;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.akashic.modern.world.item.ItemStacks;

/** A caixa de som do 1.7.10. */
public interface JukeboxBlockEntity {

    /** Evento que faz o cliente tocar o disco de certo item, ou parar se o item for nenhum. */
    int PLAY_RECORD = 1005;

    private BlockJukebox.TileEntityJukebox self() {
        return (BlockJukebox.TileEntityJukebox) (Object) this;
    }

    default ItemStack getTheItem() {
        ItemStack record = self().func_145856_a();
        return record == null ? ItemStacks.EMPTY : record;
    }

    /** Troca o disco e o faz tocar. */
    default void setTheItem(ItemStack record) {
        BlockJukebox.TileEntityJukebox box = self();
        box.func_145857_a(record.isEmpty() ? null : record);
        World level = box.getWorldObj();
        if (level == null) return;
        level.setBlockMetadataWithNotify(box.xCoord, box.yCoord, box.zCoord, record.isEmpty() ? 0 : 1, 3);
        level.playAuxSFX(
            PLAY_RECORD,
            box.xCoord,
            box.yCoord,
            box.zCoord,
            record.isEmpty() ? 0 : Item.getIdFromItem(record.getItem()));
    }

    /** Tira o disco inteiro: só cabe um. */
    default ItemStack removeItem(int slot, int amount) {
        ItemStack record = getTheItem();
        if (!record.isEmpty()) setTheItem(ItemStacks.EMPTY);
        return record;
    }
}

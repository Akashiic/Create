package com.akashic.modern.neoforge.event.entity.player;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import com.akashic.modern.network.chat.Component;

/** Montagem da descrição de um item. A lista pode ser mudada. Só no cliente. */
public class ItemTooltipEvent extends PlayerEvent {

    private final ItemStack itemStack;
    private final List<Component> toolTip;

    /** @param player {@code null} quando o jogo monta o índice de busca, antes de haver um mundo */
    public ItemTooltipEvent(ItemStack itemStack, @Nullable EntityPlayer player, List<Component> toolTip) {
        super(player);
        this.itemStack = itemStack;
        this.toolTip = toolTip;
    }

    public ItemStack getItemStack() {
        return itemStack;
    }

    public List<Component> getToolTip() {
        return toolTip;
    }

    @Override
    @Nullable
    public EntityPlayer getEntity() {
        return super.getEntity();
    }
}

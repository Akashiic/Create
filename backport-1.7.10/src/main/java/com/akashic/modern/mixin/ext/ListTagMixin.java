package com.akashic.modern.mixin.ext;

import java.util.List;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagList;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.akashic.modern.ext.ListAccess;
import com.akashic.modern.ext.ListTagExt;

/** Acrescenta {@link ListTagExt} à classe do jogo e abre a lista que ela guarda. */
@Mixin(NBTTagList.class)
public abstract class ListTagMixin implements ListTagExt, ListAccess {

    @Shadow
    private List<NBTBase> tagList;

    @Shadow
    private byte tagType;

    @Override
    public List<NBTBase> modern$values() {
        return tagList;
    }

    @Override
    public void modern$setType(byte type) {
        tagType = type;
    }
}

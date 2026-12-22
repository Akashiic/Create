package com.akashic.modern.neoforge.event.tick;

import net.minecraft.entity.player.EntityPlayer;

import com.akashic.modern.neoforge.event.entity.player.PlayerEvent;

/** Antes e depois do tique de cada jogador, nos dois lados. */
public abstract class PlayerTickEvent extends PlayerEvent {

    protected PlayerTickEvent(EntityPlayer player) {
        super(player);
    }

    public static class Pre extends PlayerTickEvent {

        public Pre(EntityPlayer player) {
            super(player);
        }
    }

    public static class Post extends PlayerTickEvent {

        public Post(EntityPlayer player) {
            super(player);
        }
    }
}

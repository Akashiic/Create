package com.akashic.modern.world.item;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;

/** Tempo de espera entre usos de um item, por jogador. Cada lado conta o seu, a partir do uso que ele mesmo simulou. */
public final class ItemCooldowns {

    private record Span(int start, int end) {}

    private static final Map<EntityPlayer, ItemCooldowns> ALL = new WeakHashMap<>();

    private final java.lang.ref.WeakReference<EntityPlayer> player;
    private final Map<Item, Span> spans = new IdentityHashMap<>();

    private ItemCooldowns(EntityPlayer player) {
        this.player = new java.lang.ref.WeakReference<>(player);
    }

    public static ItemCooldowns of(EntityPlayer player) {
        synchronized (ALL) {
            return ALL.computeIfAbsent(player, ItemCooldowns::new);
        }
    }

    private int now() {
        EntityPlayer p = player.get();
        return p == null ? Integer.MAX_VALUE : p.ticksExisted;
    }

    public boolean isOnCooldown(Item item) {
        return getCooldownPercent(item, 0) > 0;
    }

    /** Parte da espera que ainda falta, de 1 a 0. */
    public float getCooldownPercent(Item item, float partialTicks) {
        Span span = spans.get(item);
        if (span == null) return 0;
        float left = span.end - (now() + partialTicks);
        if (left <= 0) {
            if (now() >= span.end) spans.remove(item);
            return 0;
        }
        return Math.min(left / (span.end - span.start), 1);
    }

    public void addCooldown(Item item, int ticks) {
        spans.put(item, new Span(now(), now() + ticks));
    }

    public void removeCooldown(Item item) {
        spans.remove(item);
    }
}

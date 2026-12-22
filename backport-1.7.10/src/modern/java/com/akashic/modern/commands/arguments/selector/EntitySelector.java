package com.akashic.modern.commands.arguments.selector;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.WorldServer;

import com.akashic.modern.commands.CommandSourceStack;
import com.akashic.modern.commands.arguments.EntityArgument;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.Vec3;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

/** Entidades escolhidas em um comando: por nome, por UUID ou por um seletor como {@code @e[type=minecart]}. */
public final class EntitySelector {

    enum Order {
        ARBITRARY,
        NEAREST,
        FURTHEST,
        RANDOM
    }

    // Preenchidos pelo EntitySelectorParser.
    int limit = Integer.MAX_VALUE;
    boolean playersOnly;
    boolean self;
    boolean selector;
    /** Se só vale o mundo de quem manda, o que acontece quando o seletor fala de posição. */
    boolean sameWorld;
    String playerName;
    UUID id;
    Double x, y, z;
    Double dx, dy, dz;
    Range distance;
    Order order = Order.ARBITRARY;
    final List<Predicate<Entity>> filters = new ArrayList<>();

    EntitySelector() {}

    public int getMaxResults() {
        return limit;
    }

    public boolean includesEntities() {
        return !playersOnly;
    }

    public boolean isSelfSelector() {
        return self;
    }

    public boolean usesSelector() {
        return selector;
    }

    @SuppressWarnings("unchecked")
    public List<Entity> findEntities(CommandSourceStack source) throws CommandSyntaxException {
        if (selector && !source.hasPermission(2)) throw EntityArgument.ERROR_SELECTORS_NOT_ALLOWED.create();
        List<EntityPlayerMP> players = source.getServer()
            .getConfigurationManager().playerEntityList;
        if (playerName != null) {
            for (EntityPlayerMP p : players) if (p.getCommandSenderName()
                .equalsIgnoreCase(playerName)) return List.of(p);
            return List.of();
        }
        Vec3 from = source.getPosition();
        Vec3 origin = new Vec3(x == null ? from.x : x, y == null ? from.y : y, z == null ? from.z : z);
        List<Entity> candidates = new ArrayList<>();
        if (self) {
            if (source.getEntity() != null) candidates.add(source.getEntity());
        } else if (playersOnly) candidates.addAll(players);
        else for (WorldServer level : source.getServer().worldServers) candidates.addAll(level.loadedEntityList);

        List<Entity> found = new ArrayList<>();
        for (Entity e : candidates) if (matches(e, source, origin)) found.add(e);
        sort(found, origin);
        return found.size() > limit ? new ArrayList<>(found.subList(0, limit)) : found;
    }

    public List<EntityPlayerMP> findPlayers(CommandSourceStack source) throws CommandSyntaxException {
        List<EntityPlayerMP> players = new ArrayList<>();
        for (Entity e : findEntities(source)) if (e instanceof EntityPlayerMP p) players.add(p);
        return players;
    }

    private boolean matches(Entity e, CommandSourceStack source, Vec3 origin) {
        if (id != null) return id.equals(e.getUniqueID());
        if (sameWorld && e.worldObj != source.getLevel()) return false;
        double ox = e.posX - origin.x, oy = e.boundingBox.minY - origin.y, oz = e.posZ - origin.z;
        if (distance != null && !distance.matchesSquared(ox * ox + oy * oy + oz * oz)) return false;
        if (dx != null || dy != null || dz != null) {
            AABB box = side(origin);
            if (!(e.boundingBox.minX < box.maxX && e.boundingBox.maxX > box.minX
                && e.boundingBox.minY < box.maxY
                && e.boundingBox.maxY > box.minY
                && e.boundingBox.minZ < box.maxZ
                && e.boundingBox.maxZ > box.minZ)) return false;
        }
        for (Predicate<Entity> filter : filters) if (!filter.test(e)) return false;
        return true;
    }

    private AABB side(Vec3 o) {
        double sx = dx == null ? 0 : dx, sy = dy == null ? 0 : dy, sz = dz == null ? 0 : dz;
        return new AABB(
            o.x + Math.min(sx, 0),
            o.y + Math.min(sy, 0),
            o.z + Math.min(sz, 0),
            o.x + Math.max(sx, 0) + 1,
            o.y + Math.max(sy, 0) + 1,
            o.z + Math.max(sz, 0) + 1);
    }

    private void sort(List<Entity> found, Vec3 o) {
        Comparator<Entity> near = Comparator.comparingDouble(e -> {
            double ox = e.posX - o.x, oy = e.boundingBox.minY - o.y, oz = e.posZ - o.z;
            return ox * ox + oy * oy + oz * oz;
        });
        switch (order) {
            case NEAREST -> found.sort(near);
            case FURTHEST -> found.sort(near.reversed());
            case RANDOM -> Collections.shuffle(found);
            case ARBITRARY -> {}
        }
    }
}

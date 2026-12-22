package com.akashic.modern.server.level;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.Teleporter;
import net.minecraft.world.WorldServer;

/** Leva um jogador a um ponto de outro mundo, sem procurar nem construir portal. */
public final class PlayerTeleporter extends Teleporter {

    private static final int THE_END = 1;

    private final double x, y, z;
    private final float yaw, pitch;

    private PlayerTeleporter(WorldServer level, double x, double y, double z, float yaw, float pitch) {
        super(level);
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public static void teleport(EntityPlayerMP player, WorldServer level, double x, double y, double z, float yaw,
        float pitch) {
        player.mountEntity(null);
        if (level != player.worldObj) {
            int from = player.dimension;
            PlayerTeleporter teleporter = new PlayerTeleporter(level, x, y, z, yaw, pitch);
            player.mcServer.getConfigurationManager()
                .transferPlayerToDimension(player, level.provider.dimensionId, teleporter);
            if (from == THE_END && player.isEntityAlive()) {
                // Quem sai do End renasce em vez de viajar, então o 1.7.10 não o põe no mundo de destino.
                teleporter.place(player);
                level.spawnEntityInWorld(player);
                level.updateEntityWithOptionalForce(player, false);
            }
        }
        player.playerNetServerHandler.setPlayerLocation(x, y, z, yaw, pitch);
    }

    private void place(Entity entity) {
        entity.setLocationAndAngles(x, y, z, yaw, pitch);
        entity.motionX = entity.motionY = entity.motionZ = 0;
    }

    @Override
    public void placeInPortal(Entity entity, double px, double py, double pz, float portalYaw) {
        place(entity);
    }

    @Override
    public boolean placeInExistingPortal(Entity entity, double px, double py, double pz, float portalYaw) {
        place(entity);
        return true;
    }

    @Override
    public boolean makePortal(Entity entity) {
        return true;
    }

    @Override
    public void removeStalePortalLocations(long time) {}
}

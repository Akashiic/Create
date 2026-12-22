package com.akashic.modern.commands;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;

import com.akashic.modern.core.BlockPos;

/**
 * O que um jogador está mirando, para completar com Tab. No jogo moderno quem responde é o cliente; no 1.7.10 o Tab é
 * respondido pelo servidor.
 */
public final class Crosshair {

    private Crosshair() {}

    private static Vec3 eye(EntityPlayerMP player) {
        return Vec3.createVectorHelper(player.posX, player.boundingBox.minY + player.getEyeHeight(), player.posZ);
    }

    private static Vec3 end(EntityPlayerMP player, Vec3 eye) {
        Vec3 look = player.getLookVec();
        double reach = player.theItemInWorldManager.getBlockReachDistance();
        return eye.addVector(look.xCoord * reach, look.yCoord * reach, look.zCoord * reach);
    }

    private static MovingObjectPosition trace(EntityPlayerMP player) {
        // O método muda o primeiro ponto que recebe.
        Vec3 eye = eye(player);
        return player.worldObj.rayTraceBlocks(eye, end(player, eye));
    }

    /** O bloco mirado, ou {@code null}. */
    public static BlockPos block(EntityPlayerMP player) {
        MovingObjectPosition hit = trace(player);
        return hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK ? null
            : new BlockPos(hit.blockX, hit.blockY, hit.blockZ);
    }

    /** A entidade mirada, sem nenhum bloco na frente, ou {@code null}. */
    public static Entity entity(EntityPlayerMP player) {
        Vec3 eye = eye(player), end = end(player, eye);
        MovingObjectPosition block = trace(player);
        double best = block == null ? eye.squareDistanceTo(end) : eye.squareDistanceTo(block.hitVec);
        AxisAlignedBB path = player.boundingBox
            .addCoord(end.xCoord - eye.xCoord, end.yCoord - eye.yCoord, end.zCoord - eye.zCoord)
            .expand(1, 1, 1);
        Entity found = null;
        List<?> near = player.worldObj.getEntitiesWithinAABBExcludingEntity(player, path);
        for (Object o : near) {
            Entity e = (Entity) o;
            if (!e.canBeCollidedWith()) continue;
            float border = e.getCollisionBorderSize();
            AxisAlignedBB box = e.boundingBox.expand(border, border, border);
            MovingObjectPosition hit = box.calculateIntercept(eye, end);
            double distance = box.isVecInside(eye) ? 0 : hit == null ? Double.MAX_VALUE : eye.squareDistanceTo(hit.hitVec);
            if (distance < best) {
                best = distance;
                found = e;
            }
        }
        return found;
    }
}
